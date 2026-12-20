package com.salamaki.farmingrunguide.account;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

/** An immutable copy of the account, taken on the client thread. */
@Value
@Builder(toBuilder = true)
public class AccountSnapshot implements AccountState
{
	@Singular("questDone")
	Set<Quest> questsDone;
	@Singular("diaryDone")
	Set<String> diariesDone;
	@Singular
	Map<Skill, Integer> levels;
	boolean bankKnown;
	/** Bank, inventory and equipment together. */
	@Singular
	Map<Integer, Integer> items;
	/** Inventory and rune pouch together. */
	@Singular
	Map<Integer, Integer> runes;
	@Builder.Default
	Set<Integer> worn = Set.of();

	@Override
	public boolean questDone(Quest quest)
	{
		return questsDone.contains(quest);
	}

	@Override
	public boolean diaryDone(String key)
	{
		return diariesDone.contains(key);
	}

	@Override
	public int level(Skill skill)
	{
		return levels.getOrDefault(skill, 1);
	}

	@Override
	public boolean bankKnown()
	{
		return bankKnown;
	}

	@Override
	public int count(int itemId)
	{
		return items.getOrDefault(itemId, 0);
	}

	@Override
	public int runeCount(int runeItemId)
	{
		return runes.getOrDefault(runeItemId, 0);
	}

	@Override
	public boolean infiniteRune(int runeItemId)
	{
		return ElementalRunes.suppliedBy(worn).contains(runeItemId);
	}

	/**
	 * This snapshot, as if these items were worn too. The run is planned while the player may not be
	 * wearing their farm run kit yet, so a staff in the kit still supplies its runes.
	 */
	public AccountSnapshot alsoWearing(Collection<Integer> itemIds)
	{
		Set<Integer> all = new HashSet<>(worn);
		all.addAll(itemIds);
		return toBuilder().worn(Set.copyOf(all)).build();
	}
}
