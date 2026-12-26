package com.salamaki.farmingrunguide.seeds;

import com.salamaki.farmingrunguide.account.AccountState;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.PatchType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.Skill;

public final class SeedChooser
{
	private SeedChooser()
	{
	}

	/** Seeds of this type the account can plant now and has in stock, best (highest level) first. */
	public static List<Seed> candidates(PatchType type, Optional<Set<Integer>> plantable, AccountState account)
	{
		int level = account.level(Skill.FARMING);
		return SeedCatalog.forType(type).stream()
			.filter(s -> s.getLevel() <= level)
			.filter(s -> account.count(s.getItemId()) > 0)
			.filter(s -> plantable.map(set -> set.contains(s.getItemId())).orElse(true))
			.sorted(Comparator.comparingInt(Seed::getLevel).reversed())
			.collect(Collectors.toList());
	}

	/**
	 * Protected patches are filled first, then regular ones, each from its own choice and sharing one stock.
	 * When the choice runs out, the rest of the group falls back to the next candidate with enough stock.
	 */
	public static SeedAssignment assign(List<Patch> patches, SeedPrefs prefs, Optional<Set<Integer>> plantable, AccountState account)
	{
		Map<Integer, Integer> stock = new HashMap<>();
		Map<String, Integer> assigned = new LinkedHashMap<>();
		List<Shortfall> shortfalls = new ArrayList<>();

		for (boolean protectedGroup : new boolean[]{true, false})
		{
			Map<PatchType, Integer> choices = protectedGroup ? prefs.getProtectedChoice() : prefs.getRegularChoice();
			Map<PatchType, List<Patch>> byType = new LinkedHashMap<>();
			for (Patch p : patches)
			{
				if (p.isProtectedPatch() == protectedGroup)
				{
					byType.computeIfAbsent(p.getType(), t -> new ArrayList<>()).add(p);
				}
			}
			for (Map.Entry<PatchType, List<Patch>> e : byType.entrySet())
			{
				PatchType type = e.getKey();
				List<Seed> candidates = candidates(type, plantable, account);
				if (candidates.isEmpty())
				{
					continue;
				}
				candidates.forEach(s -> stock.putIfAbsent(s.getItemId(), account.count(s.getItemId())));
				int choice = choiceFor(choices.get(type), candidates);
				int needed = e.getValue().size() * SeedCatalog.perPlanting(choice);
				int have = stock.get(choice);
				if (needed > have && account.bankKnown())
				{
					shortfalls.add(new Shortfall(choice, needed, have));
				}
				List<Integer> order = new ArrayList<>();
				order.add(choice);
				candidates.stream().map(Seed::getItemId).filter(id -> id != choice).forEach(order::add);
				for (Patch p : e.getValue())
				{
					for (int seed : order)
					{
						int per = SeedCatalog.perPlanting(seed);
						if (stock.get(seed) >= per)
						{
							stock.merge(seed, -per, Integer::sum);
							assigned.put(p.getId(), seed);
							break;
						}
					}
				}
			}
		}
		return new SeedAssignment(assigned, shortfalls);
	}

	private static int choiceFor(Integer preferred, List<Seed> candidates)
	{
		if (preferred != null && candidates.stream().anyMatch(s -> s.getItemId() == preferred))
		{
			return preferred;
		}
		return candidates.get(0).getItemId();
	}
}
