package com.salamaki.farmingrunguide.items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** What the plan still needs that isn't in the inventory or worn. */
public final class InventoryCheck
{
	private InventoryCheck()
	{
	}

	public static List<ItemLine> missing(ItemPlan plan, Map<Integer, Integer> inventory, Set<Integer> worn)
	{
		List<ItemLine> missing = new ArrayList<>();
		for (int id : plan.getWorn())
		{
			if (!worn.contains(id) && inventory.getOrDefault(id, 0) < 1)
			{
				missing.add(new ItemLine(id, 1, false));
			}
		}
		for (int id : plan.getKitInventory())
		{
			if (inventory.getOrDefault(id, 0) < 1)
			{
				missing.add(new ItemLine(id, 1, false));
			}
		}
		List<ItemLine> needed = new ArrayList<>(plan.getTeleports());
		needed.addAll(plan.getSeeds());
		for (ItemLine line : needed)
		{
			int have = inventory.getOrDefault(line.getItemId(), 0);
			if (have < line.getQuantity())
			{
				missing.add(new ItemLine(line.getItemId(), line.getQuantity() - have, line.isStacks()));
			}
		}
		return missing;
	}
}
