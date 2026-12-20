package com.salamaki.farmingrunguide.items;

import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class InventoryCheckTest
{
	private final ItemPlan plan = new ItemPlan(List.of(1, 2), List.of(11, 12), List.of(new ItemLine(21, 1, false)),
		List.of(new ItemLine(31, 6, true), new ItemLine(32, 3, false)));

	@Test
	public void reportsMissingAndShortQuantity()
	{
		Map<Integer, Integer> inventory = Map.of(11, 1, 31, 4, 32, 3, 2, 1);

		List<ItemLine> missing = InventoryCheck.missing(plan, inventory, Set.of(1));

		assertEquals(List.of(new ItemLine(12, 1, false), new ItemLine(21, 1, false), new ItemLine(31, 2, true)), missing);
	}

	@Test
	public void wornKitItemCarriedInInventoryCounts()
	{
		Map<Integer, Integer> inventory = Map.of(1, 1, 2, 1, 11, 1, 12, 1, 21, 1, 31, 6, 32, 3);
		assertTrue(InventoryCheck.missing(plan, inventory, Set.of()).isEmpty());
	}
}
