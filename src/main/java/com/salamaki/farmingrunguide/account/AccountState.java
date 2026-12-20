package com.salamaki.farmingrunguide.account;

import net.runelite.api.Quest;
import net.runelite.api.Skill;

/** What the planner needs to know about the account. */
public interface AccountState
{
	boolean questDone(Quest quest);

	/** key: REGION_TIER, for example KOUREND_EASY. */
	boolean diaryDone(String key);

	int level(Skill skill);

	boolean bankKnown();

	/** Bank, inventory and equipment together. */
	int count(int itemId);

	/** Inventory and rune pouch together. */
	int runeCount(int runeItemId);

	/** True when a worn staff or tome supplies this rune. */
	boolean infiniteRune(int runeItemId);
}
