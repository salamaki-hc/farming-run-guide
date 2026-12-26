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
	CALQUAT,
	HOPS;

	/** How many seeds one planting usually uses. A seed can differ: hops take 4, but jute and the other fibres take 3. */
	public int seedsPerPatch()
	{
		switch (this)
		{
			case ALLOTMENT:
				return 3;
			case HOPS:
				return 4;
			default:
				return 1;
		}
	}
}
