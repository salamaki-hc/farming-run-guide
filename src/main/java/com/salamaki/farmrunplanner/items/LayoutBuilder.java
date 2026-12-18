package com.salamaki.farmrunplanner.items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The bank tab layout: worn kit, kit inventory row, teleports, seeds; each section starts on a new 8-wide row. */
public final class LayoutBuilder
{
	static final int COLUMNS = 8;

	private LayoutBuilder()
	{
	}

	public static int[] layout(ItemPlan plan)
	{
		List<List<Integer>> sections = sections(plan);
		int rows = 0;
		for (List<Integer> s : sections)
		{
			rows += (s.size() + COLUMNS - 1) / COLUMNS;
		}
		int[] layout = new int[rows * COLUMNS];
		Arrays.fill(layout, -1);
		int pos = 0;
		for (List<Integer> s : sections)
		{
			if (s.isEmpty())
			{
				continue;
			}
			for (int i = 0; i < s.size(); i++)
			{
				layout[pos + i] = s.get(i);
			}
			pos += ((s.size() + COLUMNS - 1) / COLUMNS) * COLUMNS;
		}
		return layout;
	}

	/** Every item to withdraw, in withdraw order. */
	public static List<Integer> itemsInOrder(ItemPlan plan)
	{
		List<Integer> all = new ArrayList<>();
		sections(plan).forEach(all::addAll);
		return all;
	}

	private static List<List<Integer>> sections(ItemPlan plan)
	{
		List<Integer> teleports = new ArrayList<>();
		plan.getTeleports().forEach(l -> teleports.add(l.getItemId()));
		List<Integer> seeds = new ArrayList<>();
		plan.getSeeds().forEach(l -> seeds.add(l.getItemId()));
		return List.of(plan.getWorn(), plan.getKitInventory(), teleports, seeds);
	}
}
