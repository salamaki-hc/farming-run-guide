package com.salamaki.farmingrunguide.items;

import com.salamaki.farmingrunguide.account.AccountState;
import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.run.PlannedPatch;
import com.salamaki.farmingrunguide.run.PlannedStop;
import com.salamaki.farmingrunguide.run.RunPlan;
import com.salamaki.farmingrunguide.seeds.SeedCatalog;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Value;

/** What to take: base kit, then teleport items in route order, then seeds in order of first use. */
@Value
public class ItemPlan
{
	static final int INVENTORY_SIZE = 28;

	List<Integer> worn;
	List<Integer> kitInventory;
	List<ItemLine> teleports;
	List<ItemLine> seeds;

	public static ItemPlan of(RunPlan plan, BaseKit kit, AccountState account)
	{
		Set<Integer> kitItems = new HashSet<>(kit.getWorn());
		kitItems.addAll(kit.getInventory());

		Map<Integer, Integer> teleports = new LinkedHashMap<>();
		// Stacking seeds: one line at first use. Saplings: one line at every use, so the bank tab
		// gives one click per inventory slot in the order they are planted.
		List<ItemLine> seedLines = new ArrayList<>();
		Map<Integer, Integer> stackIndex = new LinkedHashMap<>();
		for (PlannedStop stop : plan.getStops())
		{
			ArrivalMethod arrival = stop.getArrival();
			if (arrival != null && arrival.getKind() == ArrivalKind.ITEM
				&& arrival.getItemIds().stream().noneMatch(kitItems::contains))
			{
				int id = arrival.getItemIds().stream().filter(i -> account.count(i) > 0).findFirst()
					.orElse(arrival.getItemIds().get(0));
				if (TeleportItems.isConsumable(id))
				{
					teleports.merge(id, 1, Integer::sum);
				}
				else
				{
					teleports.putIfAbsent(id, 1);
				}
			}
			for (PlannedPatch patch : stop.getPatches())
			{
				Integer seed = patch.getSeedItemId();
				if (seed == null)
				{
					continue;
				}
				int per = SeedCatalog.perPlanting(seed);
				if (!seedStacks(seed))
				{
					for (int i = 0; i < per; i++)
					{
						seedLines.add(new ItemLine(seed, 1, false));
					}
				}
				else if (stackIndex.containsKey(seed))
				{
					int at = stackIndex.get(seed);
					seedLines.set(at, new ItemLine(seed, seedLines.get(at).getQuantity() + per, true));
				}
				else
				{
					stackIndex.put(seed, seedLines.size());
					seedLines.add(new ItemLine(seed, per, true));
				}
			}
		}

		List<ItemLine> teleportLines = new ArrayList<>();
		teleports.forEach((id, qty) -> teleportLines.add(new ItemLine(id, qty, TeleportItems.isConsumable(id))));
		return new ItemPlan(kit.getWorn(), kit.getInventory(), teleportLines, seedLines);
	}

	/** Seeds stack in the inventory; saplings don't. */
	private static boolean seedStacks(int itemId)
	{
		return SeedCatalog.byItemId(itemId)
			.map(s -> s.getType() == PatchType.HERB || s.getType() == PatchType.ALLOTMENT || s.getType() == PatchType.FLOWER
				|| s.getType() == PatchType.HOPS)
			.orElse(true);
	}

	public int inventorySlots()
	{
		return kitInventory.size()
			+ teleports.stream().mapToInt(ItemLine::slots).sum()
			+ seeds.stream().mapToInt(ItemLine::slots).sum();
	}

	public boolean fitsInventory()
	{
		return inventorySlots() <= INVENTORY_SIZE;
	}
}
