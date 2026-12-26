package com.salamaki.farmingrunguide.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.run.RunMode;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicArrowButton;
import net.runelite.client.ui.PluginPanel;
import org.junit.Test;

public class FarmRunPanelTest
{
	private static final int TEXT_WIDTH = PluginPanel.PANEL_WIDTH - 2 * PluginPanel.BORDER_OFFSET;

	private static final PanelView.PatchRow PATCH = new PanelView.PatchRow("p", "Fruit tree: ready, Pineapple sapling, then a long tail of words", false, true);
	private static final PanelView.PatchRow OTHER = new PanelView.PatchRow("q", "Calquat: ready, Calquat sapling, and another long tail of words", false, false);

	private static PanelView view(boolean runActive, List<PanelView.PatchRow> stopPatches, boolean customOrder)
	{
		return view(runActive, stopPatches, customOrder, false);
	}

	private static PanelView view(boolean runActive, List<PanelView.PatchRow> stopPatches, boolean customOrder, boolean anchored)
	{
		return new PanelView(
			List.of("A notice long enough that it has to wrap onto a second line in the panel"),
			RunMode.ANCHORS, "Three stops, eight patches, a summary that runs on", true, runActive, "",
			List.of(new PanelView.StopRow("s", "Hosidius", "Kharedst's memoirs (Hosidius)", stopPatches)),
			List.of(PATCH), List.of(new PanelView.AnchorGroup(PatchType.HOPS, "Hops", anchored, List.of(PATCH))), List.of("Somewhere"),
			List.of("Hosidius allotment (north east): ready in 19 h 0 min"),
			List.of("Ardougne cloak 4 or Ardougne cloak 3, Tome of the farming guild, Magic secateurs"),
			List.of("A warning long enough that it has to wrap onto a second line"),
			List.of(),
			List.of(new PanelView.SeedChoiceRow(PatchType.FRUIT_TREE, "Fruit tree", false, List.of(), 0)),
			"Spade, seed dibber, rake, magic secateurs, bottomless compost bucket", customOrder);
	}

	@Test
	public void longLinesWrapWithinThePanelWidth()
	{
		FarmRunPanel panel = new FarmRunPanel(new NoActions());
		panel.update(view(false, List.of(PATCH), false));

		List<JComponent> wrapped = new ArrayList<>();
		collectWrapped(panel, wrapped);
		assertTrue("expected wrapped labels and checkboxes", wrapped.size() > 5);
		for (JComponent c : wrapped)
		{
			int width = c.getPreferredSize().width;
			assertTrue(text(c) + " is " + width + " wide, the panel has " + TEXT_WIDTH, width <= TEXT_WIDTH);
		}
	}

	@Test
	public void patchRowsWithArrowsFitThePanelWidth()
	{
		FarmRunPanel panel = new FarmRunPanel(new NoActions());
		panel.update(view(false, List.of(PATCH, OTHER), true));

		List<Container> rows = new ArrayList<>();
		collectPatchRows(panel, rows);
		assertEquals(2, rows.size());
		for (Container row : rows)
		{
			int width = row.getPreferredSize().width;
			assertTrue("patch row is " + width + " wide, the panel has " + TEXT_WIDTH, width <= TEXT_WIDTH);
		}
		assertTrue(hasButton(panel, "Reset order"));
	}

	@Test
	public void orderIsLockedDuringARun()
	{
		FarmRunPanel panel = new FarmRunPanel(new NoActions());
		panel.update(view(true, List.of(PATCH, OTHER), true));

		assertEquals(0, count(panel, BasicArrowButton.class));
		assertFalse(hasButton(panel, "Reset order"));
	}

	@Test
	public void anchoredTypeLocksItsPatchBoxes()
	{
		FarmRunPanel panel = new FarmRunPanel(new NoActions());
		panel.update(view(false, List.of(PATCH), false, true));

		JCheckBox type = checkBoxStarting(panel, "Hops");
		assertTrue(type.isSelected());
		List<JCheckBox> boxes = new ArrayList<>();
		collect(panel, JCheckBox.class, boxes);
		// The anchor list's patch row is the only disabled box; the route's copy of the patch stays enabled.
		assertEquals(1, boxes.stream().filter(b -> !b.isEnabled()).count());
		assertTrue(boxes.stream().filter(b -> !b.isEnabled()).allMatch(JCheckBox::isSelected));
	}

	@Test
	public void aLonePatchHasNoArrows()
	{
		FarmRunPanel panel = new FarmRunPanel(new NoActions());
		panel.update(view(false, List.of(PATCH), false));

		// Only the stop's own two arrows.
		assertEquals(2, count(panel, BasicArrowButton.class));
		assertFalse(hasButton(panel, "Reset order"));
	}

	/** Containers holding a patch checkbox beside its arrows. */
	private static void collectPatchRows(Container parent, List<Container> out)
	{
		for (Component c : parent.getComponents())
		{
			if (c instanceof Container && !(c instanceof JCheckBox))
			{
				Container k = (Container) c;
				boolean box = false;
				boolean arrows = false;
				for (Component child : k.getComponents())
				{
					box |= child instanceof JCheckBox;
					arrows |= child instanceof Container && !(child instanceof BasicArrowButton)
						&& java.util.Arrays.stream(((Container) child).getComponents()).anyMatch(a -> a instanceof BasicArrowButton);
				}
				if (box && arrows)
				{
					out.add(k);
				}
				collectPatchRows(k, out);
			}
		}
	}

	private static int count(Container parent, Class<?> type)
	{
		int n = 0;
		for (Component c : parent.getComponents())
		{
			if (type.isInstance(c))
			{
				n++;
			}
			if (c instanceof Container)
			{
				n += count((Container) c, type);
			}
		}
		return n;
	}

	private static JCheckBox checkBoxStarting(Container parent, String text)
	{
		List<JCheckBox> boxes = new ArrayList<>();
		collect(parent, JCheckBox.class, boxes);
		return boxes.stream().filter(b -> b.getText().replaceAll("<[^>]*>", "").startsWith(text)).findFirst().orElseThrow();
	}

	private static <T> void collect(Container parent, Class<T> type, List<T> out)
	{
		for (Component c : parent.getComponents())
		{
			if (type.isInstance(c))
			{
				out.add(type.cast(c));
			}
			if (c instanceof Container)
			{
				collect((Container) c, type, out);
			}
		}
	}

	private static boolean hasButton(Container parent, String text)
	{
		for (Component c : parent.getComponents())
		{
			if (c instanceof JButton && text.equals(((JButton) c).getText()))
			{
				return true;
			}
			if (c instanceof Container && hasButton((Container) c, text))
			{
				return true;
			}
		}
		return false;
	}

	private static void collectWrapped(Container parent, List<JComponent> out)
	{
		for (Component c : parent.getComponents())
		{
			String text = c instanceof JLabel ? ((JLabel) c).getText() : c instanceof AbstractButton ? ((AbstractButton) c).getText() : null;
			if (text != null && text.startsWith("<html><body style='width:"))
			{
				out.add((JComponent) c);
			}
			if (c instanceof Container)
			{
				collectWrapped((Container) c, out);
			}
		}
	}

	private static String text(JComponent c)
	{
		return c instanceof JLabel ? ((JLabel) c).getText() : ((AbstractButton) c).getText();
	}

	private static class NoActions implements PanelActions
	{
		@Override
		public void setMode(RunMode mode)
		{
		}

		@Override
		public void setExcluded(String patchId, boolean excluded)
		{
		}

		@Override
		public void setAnchor(String patchId, boolean anchor)
		{
		}

		@Override
		public void setAnchorType(PatchType type, boolean anchor)
		{
		}

		@Override
		public void moveStop(String stopId, boolean up)
		{
		}

		@Override
		public void movePatch(String patchId, boolean up)
		{
		}

		@Override
		public void resetOrder()
		{
		}

		@Override
		public void setSeedChoice(PatchType type, boolean protectedGroup, int itemId)
		{
		}

		@Override
		public void captureKit()
		{
		}

		@Override
		public void startRun()
		{
		}

		@Override
		public void endRun()
		{
		}

		@Override
		public void skipPatch()
		{
		}

		@Override
		public void skipStop()
		{
		}
	}
}
