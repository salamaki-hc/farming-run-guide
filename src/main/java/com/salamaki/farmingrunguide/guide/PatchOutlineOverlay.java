package com.salamaki.farmingrunguide.guide;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.api.GameObject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Outlines the patch to do next. */
public class PatchOutlineOverlay extends Overlay
{
	private static final Color COLOR = new Color(0, 255, 120);
	private final RunGuide guide;

	@Inject
	PatchOutlineOverlay(RunGuide guide)
	{
		this.guide = guide;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		GameObject object = guide.getPatchObject();
		if (guide.getProgress() == null || object == null)
		{
			return null;
		}
		Shape hull = object.getConvexHull();
		if (hull == null)
		{
			return null;
		}
		graphics.setStroke(new BasicStroke(2));
		graphics.setColor(COLOR);
		graphics.draw(hull);
		graphics.setColor(new Color(COLOR.getRed(), COLOR.getGreen(), COLOR.getBlue(), 40));
		graphics.fill(hull);
		return null;
	}
}
