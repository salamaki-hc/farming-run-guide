package com.salamaki.farmingrunguide.state;

public enum PatchCondition
{
	HARVESTABLE,
	GROWING,
	DISEASED,
	DEAD,
	/** Weeds, raked, or nothing planted. */
	EMPTY,
	/** Time Tracking has no record of this patch. */
	UNKNOWN
}
