package com.salamaki.farmingrunguide.account;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Which runes worn staves and tomes supply. */
final class ElementalRunes
{
	static final int AIR = 556;
	static final int WATER = 555;
	static final int EARTH = 557;
	static final int FIRE = 554;

	private static final Map<Integer, Set<Integer>> SUPPLIES = new HashMap<>();

	static
	{
		put(Set.of(AIR), 1381, 1397, 1405);
		put(Set.of(WATER), 1383, 1395, 1403, 25574);
		put(Set.of(EARTH), 1385, 1399, 1407, 30064);
		put(Set.of(FIRE), 1387, 1393, 1401, 20714);
		put(Set.of(EARTH, FIRE), 3053, 3054);
		put(Set.of(WATER, EARTH), 6562, 6563);
		put(Set.of(WATER, FIRE), 11787, 11789);
		put(Set.of(AIR, FIRE), 11998, 12000);
		put(Set.of(AIR, WATER), 20730, 20733);
		put(Set.of(AIR, EARTH), 20736, 20739);
		put(Set.of(WATER), 21006);
	}

	private ElementalRunes()
	{
	}

	private static void put(Set<Integer> runes, int... itemIds)
	{
		for (int id : itemIds)
		{
			SUPPLIES.put(id, runes);
		}
	}

	static Set<Integer> suppliedBy(Set<Integer> wornItemIds)
	{
		Set<Integer> runes = new HashSet<>();
		for (int id : wornItemIds)
		{
			runes.addAll(SUPPLIES.getOrDefault(id, Set.of()));
		}
		return runes;
	}
}
