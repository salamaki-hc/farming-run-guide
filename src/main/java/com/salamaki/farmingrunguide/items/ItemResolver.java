package com.salamaki.farmingrunguide.items;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntUnaryOperator;

/** Matches planned item ids to the exact items the player owns, so the bank tab shows one item per slot. */
public final class ItemResolver
{
	private ItemResolver()
	{
	}

	/**
	 * Each planned id stays as is when owned. Otherwise it becomes the lowest owned id with the same
	 * variant key (another charge or colour of it), or stays as is when none is owned.
	 */
	public static List<Integer> resolve(List<Integer> planned, Set<Integer> owned, IntUnaryOperator variantKey)
	{
		List<Integer> result = new ArrayList<>(planned.size());
		for (int id : planned)
		{
			if (owned.contains(id))
			{
				result.add(id);
				continue;
			}
			int key = variantKey.applyAsInt(id);
			result.add(owned.stream().filter(o -> variantKey.applyAsInt(o) == key).min(Integer::compare).orElse(id));
		}
		return result;
	}
}
