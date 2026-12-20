package com.salamaki.farmingrunguide.account;

import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Requirement;
import com.salamaki.farmingrunguide.model.RequirementKind;
import java.util.Map;
import net.runelite.api.Quest;
import net.runelite.api.Skill;

public final class RequirementChecker
{
	private RequirementChecker()
	{
	}

	public static boolean met(Requirement r, AccountState a)
	{
		switch (r.getKind())
		{
			case QUEST:
				return a.questDone(Quest.valueOf(r.getKey()));
			case DIARY:
				return a.diaryDone(r.getKey());
			case SKILL:
				return a.level(Skill.valueOf(r.getKey())) >= r.getAmount();
			case ITEM:
				return a.count(Integer.parseInt(r.getKey())) >= Math.max(1, r.getAmount());
			default:
				return false;
		}
	}

	public static Availability canUse(ArrivalMethod m, AccountState a)
	{
		for (Requirement r : m.getRequirements())
		{
			if (r.getKind() != RequirementKind.ITEM && !met(r, a))
			{
				return Availability.LOCKED;
			}
		}
		for (Requirement r : m.getRequirements())
		{
			if (r.getKind() == RequirementKind.ITEM && !met(r, a))
			{
				return missingItem(a);
			}
		}
		switch (m.getKind())
		{
			case ITEM:
				return m.getItemIds().stream().anyMatch(id -> a.count(id) > 0) ? Availability.USABLE : missingItem(a);
			case SPELL:
				for (Map.Entry<Integer, Integer> rune : m.getRunes().entrySet())
				{
					if (!a.infiniteRune(rune.getKey()) && a.runeCount(rune.getKey()) < rune.getValue())
					{
						return Availability.MISSING_RUNES;
					}
				}
				return Availability.USABLE;
			default:
				return Availability.USABLE;
		}
	}

	private static Availability missingItem(AccountState a)
	{
		return a.bankKnown() ? Availability.MISSING_ITEM : Availability.BANK_UNKNOWN;
	}
}
