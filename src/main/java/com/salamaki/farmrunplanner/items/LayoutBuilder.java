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

	public static int[] layout(ItemPlan plan, LayoutStyle style)
	{
		return style == LayoutStyle.ZIGZAG ? zigZag(plan) : layout(plan);
	}

	/**
	 * Worn items fill a two-row block top, bottom, top, bottom left to right; everything else
	 * continues the same way from the next block, carrying into further blocks when one is full.
	 */
	static int[] zigZag(ItemPlan plan)
	{
		List<List<Integer>> sections = sections(plan);
		List<Integer> worn = sections.get(0);
		List<Integer> inventory = new ArrayList<>();
		sections.subList(1, sections.size()).forEach(inventory::addAll);
		int block = 2 * COLUMNS;
		int wornBlocks = (worn.size() + block - 1) / block;
		int inventoryBlocks = (inventory.size() + block - 1) / block;
		int[] layout = new int[(wornBlocks + inventoryBlocks) * block];
		Arrays.fill(layout, -1);
		place(layout, worn, 0);
		place(layout, inventory, wornBlocks * block);
		return layout;
	}

	private static void place(int[] layout, List<Integer> items, int base)
	{
		int block = 2 * COLUMNS;
		for (int i = 0; i < items.size(); i++)
		{
			int j = i % block;
			layout[base + (i / block) * block + (j % 2) * COLUMNS + j / 2] = items.get(i);
		}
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
