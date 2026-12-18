package com.salamaki.farmrunplanner.ui;

import com.salamaki.farmrunplanner.bank.FarmRunBankTab;
import com.salamaki.farmrunplanner.items.LayoutBuilder;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Setter;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/** In the "farm run" bank tab: the withdraw number on each slot, and how many to take of stacking items. */
@Singleton
public class WithdrawOrderOverlay extends WidgetItemOverlay
{
	private static final Color AMOUNT = new Color(0, 220, 255);
	private static final Color DONE = new Color(0, 230, 0);

	private final FarmRunBankTab bankTab;
	/** The tab as laid out; positions match the bank item widgets' indexes. */
	@Setter
	private volatile LayoutBuilder.Tab tab;
	/** Inventory counts by canonical item id, kept current by the plugin. */
	@Setter
	private volatile Map<Integer, Integer> inventory = Map.of();

	@Inject
	WithdrawOrderOverlay(FarmRunBankTab bankTab)
	{
		this.bankTab = bankTab;
		drawAfterLayer(InterfaceID.Bankmain.ITEMS);
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		LayoutBuilder.Tab current = tab;
		if (current == null || widgetItem.getWidget().getId() != InterfaceID.Bankmain.ITEMS)
		{
			return;
		}
		int pos = widgetItem.getWidget().getIndex();
		Rectangle bounds = widgetItem.getCanvasBounds();
		if (pos < 0 || pos >= current.getNumbers().length || current.getNumbers()[pos] == 0 || bounds == null || !bankTab.isOpen())
		{
			return;
		}
		graphics.setFont(FontManager.getRunescapeSmallFont());
		FontMetrics fm = graphics.getFontMetrics();
		int y = bounds.y + bounds.height - 1;

		String number = String.valueOf(current.getNumbers()[pos]);
		outlined(graphics, number, bounds.x + bounds.width - fm.stringWidth(number) - 1, y, Color.YELLOW);

		int amount = current.getAmounts()[pos];
		if (amount > 0)
		{
			int have = inventory.getOrDefault(current.getIds()[pos], 0);
			String text = Math.min(have, amount) + "/" + amount;
			// A dark backing keeps the count readable over the item sprite.
			graphics.setColor(new Color(0, 0, 0, 170));
			graphics.fillRect(bounds.x, y - fm.getAscent(), fm.stringWidth(text) + 3, fm.getAscent() + 2);
			outlined(graphics, text, bounds.x + 1, y, have >= amount ? DONE : AMOUNT);
		}
	}

	private static void outlined(Graphics2D g, String text, int x, int y, Color color)
	{
		g.setColor(Color.BLACK);
		g.drawString(text, x + 1, y + 1);
		g.setColor(color);
		g.drawString(text, x, y);
	}
}
