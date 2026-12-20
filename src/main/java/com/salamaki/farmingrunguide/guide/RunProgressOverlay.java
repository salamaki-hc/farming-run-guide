package com.salamaki.farmingrunguide.guide;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** A small box with the stop counter and what to do next. */
public class RunProgressOverlay extends OverlayPanel
{
	private final RunGuide guide;

	@Inject
	RunProgressOverlay(RunGuide guide)
	{
		this.guide = guide;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		String[] lines = guide.getLines();
		if (guide.getProgress() == null || lines.length == 0)
		{
			return null;
		}
		panelComponent.getChildren().add(TitleComponent.builder().text(lines[0]).color(Color.GREEN).build());
		for (int i = 1; i < lines.length; i++)
		{
			panelComponent.getChildren().add(LineComponent.builder().left(lines[i]).build());
		}
		return super.render(graphics);
	}
}
