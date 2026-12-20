package com.salamaki.farmingrunguide.model;

/** The patch types this plugin plans runs for. */
public enum PatchType
{
	HERB,
	ALLOTMENT,
	FLOWER,
	TREE,
	FRUIT_TREE,
	HARDWOOD_TREE,
	CALQUAT;

	/** How many seeds one planting uses. */
	public int seedsPerPatch()
	{
		return this == ALLOTMENT ? 3 : 1;
	}
}
