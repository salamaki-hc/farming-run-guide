package com.salamaki.farmingrunguide.guide;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/** Outlines the next item to use in the inventory: the teleport away from a stop, the seed at it. */
public class NextItemOverlay extends WidgetItemOverlay
{
	private static final Color COLOR = new Color(0, 255, 120);
	private final RunGuide guide;
	private final ItemManager itemManager;

	@Inject
	NextItemOverlay(RunGuide guide, ItemManager itemManager)
	{
		this.guide = guide;
		this.itemManager = itemManager;
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		if (guide.getProgress() == null || !guide.getHighlightItems().contains(itemManager.canonicalize(itemId)))
		{
			return;
		}
		Rectangle bounds = widgetItem.getCanvasBounds();
		BufferedImage outline = itemManager.getItemOutline(itemId, widgetItem.getQuantity(), COLOR);
		graphics.drawImage(outline, (int) bounds.getX(), (int) bounds.getY(), null);
	}
}
