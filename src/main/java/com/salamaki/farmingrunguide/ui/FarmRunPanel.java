package com.salamaki.farmingrunguide.ui;

import com.salamaki.farmingrunguide.run.RunMode;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicArrowButton;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/** The sidebar panel. Rebuilt from a {@link PanelView} on every update. Swing thread only. */
public class FarmRunPanel extends PluginPanel
{
	private static final Color NOTICE = new Color(255, 170, 60);
	private static final Color MUTED = ColorScheme.LIGHT_GRAY_COLOR;
	/** Width left for content inside the sidebar's padding, in pixels. */
	private static final int TEXT_WIDTH = PluginPanel.PANEL_WIDTH - 2 * PluginPanel.BORDER_OFFSET;
	/** How far patch rows sit in under their type in the Anchors list. */
	private static final int ANCHOR_INDENT = 12;

	private final PanelActions actions;
	private final JPanel content = new JPanel();

	public FarmRunPanel(PanelActions actions)
	{
		this.actions = actions;
		setLayout(new BorderLayout());
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		add(content, BorderLayout.NORTH);
		update(PanelView.message("Log in to plan a farm run."));
	}

	public void update(PanelView view)
	{
		content.removeAll();
		put(title("Farming Run Guide"));
		view.getNotices().forEach(n -> put(wrap(n, NOTICE)));

		if (!view.getSummary().isEmpty() || view.isRunActive())
		{
			put(modeSwitch(view.getMode()));
			content.add(Box.createVerticalStrut(6));
			put(wrap(view.getSummary(), Color.WHITE));
			if (view.isRunActive())
			{
				put(wrap(view.getRunProgress(), Color.GREEN));
				JPanel controls = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
				controls.setOpaque(false);
				controls.add(button("Skip patch", actions::skipPatch));
				controls.add(button("Skip stop", actions::skipStop));
				controls.add(button("End run", actions::endRun));
				put(controls);
			}
			else
			{
				JButton start = button("Start run", actions::startRun);
				start.setEnabled(view.isBankOpen() && !view.getStops().isEmpty());
				start.setToolTipText(view.isBankOpen() ? "Open the farm run bank tab and start" : "Open your bank first");
				put(buttons(start));
			}
		}

		if (!view.getStops().isEmpty())
		{
			put(heading("Route"));
			int n = 1;
			for (PanelView.StopRow stop : view.getStops())
			{
				put(stopHeader(n++, stop, !view.isRunActive()));
				// Patch order is fixed once a run starts, and a lone patch has nowhere to move.
				boolean movable = !view.isRunActive() && stop.getPatches().size() > 1;
				for (PanelView.PatchRow patch : stop.getPatches())
				{
					put(patchRow(patch, movable));
				}
			}
			if (view.isCustomOrder() && !view.isRunActive())
			{
				JButton reset = button("Reset order", actions::resetOrder);
				reset.setToolTipText("Put the stops and patches back in their default order");
				put(buttons(reset));
			}
		}
		if (view.getMode() == RunMode.ANCHORS && !view.getAnchorGroups().isEmpty())
		{
			put(heading("Anchors"));
			put(wrap("Tick the patches this run is for, or a whole type. Nearby ready patches are added for you.", MUTED));
			for (PanelView.AnchorGroup g : view.getAnchorGroups())
			{
				put(anchorGroup(g));
				for (PanelView.PatchRow p : g.getPatches())
				{
					JCheckBox box = checkBox(p.getText(), p.isAnchor() || g.isAnchored(), TEXT_WIDTH - ANCHOR_INDENT);
					// Under an anchored type every patch is an anchor; leave one out from the route instead.
					box.setEnabled(!g.isAnchored());
					box.addActionListener(e -> actions.setAnchor(p.getPatchId(), box.isSelected()));
					JPanel indented = new JPanel(new BorderLayout());
					indented.setOpaque(false);
					indented.setBorder(BorderFactory.createEmptyBorder(0, ANCHOR_INDENT, 0, 0));
					indented.add(box, BorderLayout.CENTER);
					put(indented);
				}
			}
		}
		if (!view.getExcluded().isEmpty())
		{
			put(heading("Left out"));
			for (PanelView.PatchRow p : view.getExcluded())
			{
				JCheckBox box = checkBox(p.getText(), false);
				box.addActionListener(e -> actions.setExcluded(p.getPatchId(), !box.isSelected()));
				put(box);
			}
		}
		if (!view.getItems().isEmpty() || !view.getWarnings().isEmpty())
		{
			put(heading("Take from the bank"));
			view.getWarnings().forEach(w -> put(wrap(w, NOTICE)));
			view.getItems().forEach(i -> put(wrap(i, Color.WHITE)));
			if (!view.getMissingFromInventory().isEmpty())
			{
				put(heading("Ready to leave?"));
				view.getMissingFromInventory().forEach(m -> put(wrap(m, NOTICE)));
			}
		}
		if (!view.getSeedChoices().isEmpty())
		{
			put(heading("Seeds"));
			for (PanelView.SeedChoiceRow row : view.getSeedChoices())
			{
				put(seedChoice(row));
			}
		}
		if (!view.getGrowing().isEmpty())
		{
			put(heading("Growing"));
			view.getGrowing().forEach(g -> put(wrap(g, MUTED)));
		}
		if (!view.getNotSeen().isEmpty())
		{
			put(heading("Not seen yet"));
			put(wrap("Visit these once so Time Tracking knows their state: " + String.join(", ", view.getNotSeen()), MUTED));
		}
		if (!view.getKitSummary().isEmpty())
		{
			put(heading("Base kit"));
			put(wrap(view.getKitSummary(), MUTED));
			put(buttons(button("Use my current setup", actions::captureKit)));
		}
		content.revalidate();
		content.repaint();
	}

	private void put(JComponent c)
	{
		c.setAlignmentX(Component.LEFT_ALIGNMENT);
		content.add(c);
	}

	private JComponent modeSwitch(RunMode mode)
	{
		JRadioButton ready = new JRadioButton("Everything ready", mode == RunMode.EVERYTHING_READY);
		JRadioButton anchors = new JRadioButton("Anchors", mode == RunMode.ANCHORS);
		ButtonGroup group = new ButtonGroup();
		group.add(ready);
		group.add(anchors);
		ready.addActionListener(e -> actions.setMode(RunMode.EVERYTHING_READY));
		anchors.addActionListener(e -> actions.setMode(RunMode.ANCHORS));
		JPanel p = row();
		p.add(ready);
		p.add(anchors);
		return p;
	}

	private JComponent anchorGroup(PanelView.AnchorGroup g)
	{
		JCheckBox box = checkBox(g.getLabel() + (g.getPatches().isEmpty() ? " (none ready)" : ""), g.isAnchored());
		box.setFont(FontManager.getRunescapeBoldFont());
		box.setToolTipText("Anchor every " + g.getLabel().toLowerCase() + " patch whenever it is ready, in this run and later ones");
		box.addActionListener(e -> actions.setAnchorType(g.getType(), box.isSelected()));
		return box;
	}

	private JComponent stopHeader(int n, PanelView.StopRow stop, boolean movable)
	{
		JPanel p = new JPanel(new BorderLayout());
		p.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
		JLabel label = new JLabel("<html><b>" + n + ". " + esc(stop.getTitle()) + "</b><br>" + esc(stop.getArrival()) + "</html>");
		label.setForeground(Color.WHITE);
		p.add(label, BorderLayout.CENTER);
		if (movable)
		{
			JPanel arrows = row();
			arrows.add(arrowButton(SwingConstants.NORTH, "Move earlier in the route", () -> actions.moveStop(stop.getStopId(), true)));
			arrows.add(arrowButton(SwingConstants.SOUTH, "Move later in the route", () -> actions.moveStop(stop.getStopId(), false)));
			p.add(arrows, BorderLayout.EAST);
		}
		return p;
	}

	private JComponent patchRow(PanelView.PatchRow patch, boolean movable)
	{
		String text = patch.getText() + (patch.isAddOn() ? " (add-on)" : "") + (patch.isAnchor() ? " (anchor)" : "");
		JPanel arrows = null;
		if (movable)
		{
			arrows = row();
			arrows.add(arrowButton(SwingConstants.NORTH, "Visit earlier at this stop", () -> actions.movePatch(patch.getPatchId(), true)));
			arrows.add(arrowButton(SwingConstants.SOUTH, "Visit later at this stop", () -> actions.movePatch(patch.getPatchId(), false)));
		}
		JCheckBox box = checkBox(text, true, TEXT_WIDTH - (arrows == null ? 0 : arrows.getPreferredSize().width));
		box.setToolTipText("Untick to leave this patch out");
		box.addActionListener(e -> actions.setExcluded(patch.getPatchId(), !box.isSelected()));
		if (arrows == null)
		{
			return box;
		}
		JPanel p = new JPanel(new BorderLayout());
		p.setOpaque(false);
		p.add(box, BorderLayout.CENTER);
		p.add(arrows, BorderLayout.EAST);
		return p;
	}

	private JComponent seedChoice(PanelView.SeedChoiceRow row)
	{
		JPanel p = new JPanel(new BorderLayout());
		JLabel label = new JLabel(row.getLabel());
		label.setForeground(MUTED);
		p.add(label, BorderLayout.NORTH);
		JComboBox<PanelView.SeedOption> combo = new JComboBox<>(row.getOptions().toArray(new PanelView.SeedOption[0]));
		for (PanelView.SeedOption o : row.getOptions())
		{
			if (o.getItemId() == row.getSelected())
			{
				combo.setSelectedItem(o);
			}
		}
		combo.addActionListener(e ->
		{
			PanelView.SeedOption o = (PanelView.SeedOption) combo.getSelectedItem();
			if (o != null && o.getItemId() != row.getSelected())
			{
				actions.setSeedChoice(row.getType(), row.isProtectedGroup(), o.getItemId());
			}
		});
		p.add(combo, BorderLayout.CENTER);
		return p;
	}

	private static JLabel title(String text)
	{
		JLabel l = new JLabel(text);
		l.setFont(FontManager.getRunescapeBoldFont());
		l.setForeground(Color.WHITE);
		l.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
		return l;
	}

	private static JLabel heading(String text)
	{
		JLabel l = new JLabel(text);
		l.setFont(FontManager.getRunescapeBoldFont());
		l.setForeground(ColorScheme.BRAND_ORANGE);
		l.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
		return l;
	}

	private static JLabel wrap(String text, Color color)
	{
		JLabel l = new JLabel(html(text, TEXT_WIDTH));
		l.setForeground(color);
		l.setFont(l.getFont().deriveFont(Font.PLAIN));
		return l;
	}

	private static JPanel row()
	{
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
		p.setOpaque(false);
		return p;
	}

	private static JPanel buttons(JButton... buttons)
	{
		JPanel p = row();
		for (JButton b : buttons)
		{
			p.add(b);
		}
		return p;
	}

	private static JButton button(String text, Runnable action)
	{
		JButton b = new JButton(text);
		b.addActionListener(e -> action.run());
		return b;
	}

	private static JButton arrowButton(int direction, String tooltip, Runnable action)
	{
		BasicArrowButton b = new BasicArrowButton(direction, ColorScheme.DARKER_GRAY_COLOR, ColorScheme.MEDIUM_GRAY_COLOR,
			Color.WHITE, ColorScheme.MEDIUM_GRAY_COLOR);
		b.setPreferredSize(new java.awt.Dimension(18, 18));
		b.setToolTipText(tooltip);
		b.addActionListener(e -> action.run());
		return b;
	}

	/** A checkbox whose text wraps inside the panel instead of being cut off. */
	private static JCheckBox checkBox(String text, boolean selected)
	{
		return checkBox(text, selected, TEXT_WIDTH);
	}

	private static JCheckBox checkBox(String text, boolean selected, int width)
	{
		JCheckBox box = new JCheckBox(html("", width), selected);
		// What the box takes beside its text (icon, gap, insets) depends on the look and feel, so measure it.
		int iconAndGaps = box.getPreferredSize().width - width;
		box.setText(html(text, width - iconAndGaps));
		return box;
	}

	/**
	 * HTML that wraps at word boundaries within {@code width} pixels. The width is given in pt because
	 * Swing's HTML renderer scales CSS px by 1.3, which made lines run past the panel edge.
	 */
	private static String html(String text, int width)
	{
		return "<html><body style='width:" + width + "pt'>" + esc(text) + "</body></html>";
	}

	private static String esc(String s)
	{
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
