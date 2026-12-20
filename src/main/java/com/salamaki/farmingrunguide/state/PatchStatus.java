package com.salamaki.farmingrunguide.state;

import lombok.Value;

@Value
public class PatchStatus
{
	PatchCondition condition;
	/** When a growing crop is predicted to be ready; 0 unless GROWING. */
	long readyAtEpochSec;

	public static PatchStatus unknown()
	{
		return new PatchStatus(PatchCondition.UNKNOWN, 0);
	}
}
