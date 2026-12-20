package com.salamaki.farmingrunguide.items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.Value;

/**
 * The bank tab layout: worn kit, kit inventory row, teleports, seeds, in withdraw order. Every slot is one
 * click: a sapling used at three stops takes three slots, each where it is used.
 */
public final class LayoutBuilder
{
	static final int COLUMNS = 8;
	private static final int BLOCK = 2 * COLUMNS;

	private LayoutBuilder()
	{
	}

	/** One tab: per position the item id (-1 empty), withdraw number (0 none) and amount to take (0: just one). */
	@Value
	public static class Tab
	{
		int[] ids;
		int[] numbers;
		int[] amounts;
	}

	@Value
	private static class Entry
	{
		int itemId;
		int amount;
	}

	public static int[] layout(ItemPlan plan)
	{
		return tab(plan, LayoutStyle.ROWS).getIds();
	}

	public static int[] layout(ItemPlan plan, LayoutStyle style)
	{
		return tab(plan, style).getIds();
	}

	public static Tab tab(ItemPlan plan, LayoutStyle style)
	{
		List<List<Entry>> sections = sections(plan);
		List<List<Entry>> groups = new ArrayList<>();
		if (style == LayoutStyle.ZIGZAG)
		{
			// Worn items in one block, everything else zig-zags from the next block.
			groups.add(sections.get(0));
			List<Entry> inventory = new ArrayList<>();
			sections.subList(1, sections.size()).forEach(inventory::addAll);
			groups.add(inventory);
		}
		else
		{
			groups.addAll(sections);
		}

		int unit = style == LayoutStyle.ZIGZAG ? BLOCK : COLUMNS;
		int size = 0;
		for (List<Entry> g : groups)
		{
			size += (g.size() + unit - 1) / unit * unit;
		}
		int[] ids = new int[size];
		int[] numbers = new int[size];
		int[] amounts = new int[size];
		Arrays.fill(ids, -1);

		int base = 0;
		int number = 1;
		for (List<Entry> g : groups)
		{
			for (int i = 0; i < g.size(); i++)
			{
				int pos = style == LayoutStyle.ZIGZAG ? base + zigZag(i) : base + i;
				ids[pos] = g.get(i).getItemId();
				numbers[pos] = number++;
				amounts[pos] = g.get(i).getAmount();
			}
			base += (g.size() + unit - 1) / unit * unit;
		}
		return new Tab(ids, numbers, amounts);
	}

	/** Top, bottom, top, bottom, left to right, in two-row blocks. */
	private static int zigZag(int i)
	{
		int j = i % BLOCK;
		return (i / BLOCK) * BLOCK + (j % 2) * COLUMNS + j / 2;
	}

	/** Every slot to withdraw, in withdraw order; an item used at several stops appears once per slot. */
	public static List<Integer> itemsInOrder(ItemPlan plan)
	{
		List<Integer> all = new ArrayList<>();
		sections(plan).forEach(s -> s.forEach(e -> all.add(e.getItemId())));
		return all;
	}

	private static List<List<Entry>> sections(ItemPlan plan)
	{
		List<Entry> worn = new ArrayList<>();
		plan.getWorn().forEach(id -> worn.add(new Entry(id, 0)));
		List<Entry> kit = new ArrayList<>();
		plan.getKitInventory().forEach(id -> kit.add(new Entry(id, 0)));
		return List.of(worn, kit, lines(plan.getTeleports()), lines(plan.getSeeds()));
	}

	private static List<Entry> lines(List<ItemLine> lines)
	{
		List<Entry> entries = new ArrayList<>();
		for (ItemLine l : lines)
		{
			if (l.isStacks())
			{
				entries.add(new Entry(l.getItemId(), l.getQuantity()));
			}
			else
			{
				for (int i = 0; i < l.getQuantity(); i++)
				{
					entries.add(new Entry(l.getItemId(), 0));
				}
			}
		}
		return entries;
	}
}
