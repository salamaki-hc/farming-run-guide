package com.salamaki.farmingrunguide.ui;

import static org.junit.Assert.assertTrue;

import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.run.RunMode;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import net.runelite.client.ui.PluginPanel;
import org.junit.Test;

public class FarmRunPanelTest
{
	private static final int TEXT_WIDTH = PluginPanel.PANEL_WIDTH - 2 * PluginPanel.BORDER_OFFSET;

	@Test
	public void longLinesWrapWithinThePanelWidth()
	{
		PanelView.PatchRow patch = new PanelView.PatchRow("p", "Fruit tree: ready, Pineapple sapling, then a long tail of words", false, true);
		PanelView view = new PanelView(
			List.of("A notice long enough that it has to wrap onto a second line in the panel"),
			RunMode.ANCHORS, "Three stops, eight patches, a summary that runs on", true, false, "",
			List.of(new PanelView.StopRow("s", "Hosidius", "Kharedst's memoirs (Hosidius)", List.of(patch))),
			List.of(patch), List.of(patch), List.of("Somewhere"),
			List.of("Hosidius allotment (north east): ready in 19 h 0 min"),
			List.of("Ardougne cloak 4 or Ardougne cloak 3, Tome of the farming guild, Magic secateurs"),
			List.of("A warning long enough that it has to wrap onto a second line"),
			List.of(),
			List.of(new PanelView.SeedChoiceRow(PatchType.FRUIT_TREE, "Fruit tree", false, List.of(), 0)),
			"Spade, seed dibber, rake, magic secateurs, bottomless compost bucket");

		FarmRunPanel panel = new FarmRunPanel(new NoActions());
		panel.update(view);

		List<JComponent> wrapped = new ArrayList<>();
		collectWrapped(panel, wrapped);
		assertTrue("expected wrapped labels and checkboxes", wrapped.size() > 5);
		for (JComponent c : wrapped)
		{
			int width = c.getPreferredSize().width;
			assertTrue(text(c) + " is " + width + " wide, the panel has " + TEXT_WIDTH, width <= TEXT_WIDTH);
		}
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
		public void moveStop(String stopId, boolean up)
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
