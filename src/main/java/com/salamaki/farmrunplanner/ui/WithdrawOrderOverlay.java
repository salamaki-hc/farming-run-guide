package com.salamaki.farmrunplanner.ui;

import com.salamaki.farmrunplanner.bank.FarmRunBankTab;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Setter;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemVariationMapping;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/** Numbers each item in the "farm run" bank tab in withdraw order. */
@Singleton
public class WithdrawOrderOverlay extends WidgetItemOverlay
{
	private final FarmRunBankTab bankTab;
	private final ItemManager itemManager;
	@Setter
	private volatile List<Integer> order = List.of();

	@Inject
	WithdrawOrderOverlay(FarmRunBankTab bankTab, ItemManager itemManager)
	{
		this.bankTab = bankTab;
		this.itemManager = itemManager;
		drawAfterLayer(InterfaceID.Bankmain.ITEMS);
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		if (widgetItem.getWidget().getId() != InterfaceID.Bankmain.ITEMS || order.isEmpty() || !bankTab.isOpen())
		{
			return;
		}
		int key = ItemVariationMapping.map(itemManager.canonicalize(itemId));
		int index = -1;
		List<Integer> current = order;
		for (int i = 0; i < current.size(); i++)
		{
			if (ItemVariationMapping.map(current.get(i)) == key)
			{
				index = i;
				break;
			}
		}
		Rectangle bounds = widgetItem.getCanvasBounds();
		if (index < 0 || bounds == null)
		{
			return;
		}
		String text = String.valueOf(index + 1);
		graphics.setFont(FontManager.getRunescapeSmallFont());
		int x = bounds.x + bounds.width - graphics.getFontMetrics().stringWidth(text) - 1;
		int y = bounds.y + bounds.height - 1;
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, x + 1, y + 1);
		graphics.setColor(Color.YELLOW);
		graphics.drawString(text, x, y);
	}
}
