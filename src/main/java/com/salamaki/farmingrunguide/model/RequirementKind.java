package com.salamaki.farmingrunguide.model;

public enum RequirementKind
{
	/** key: a {@link net.runelite.api.Quest} name, finished. */
	QUEST,
	/** key: REGION_TIER, for example KOUREND_EASY, completed. */
	DIARY,
	/** key: a {@link net.runelite.api.Skill} name, amount: level. */
	SKILL,
	/** key: item id, amount: count. */
	ITEM
}
