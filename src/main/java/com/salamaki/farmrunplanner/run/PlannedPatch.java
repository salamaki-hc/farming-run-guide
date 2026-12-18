package com.salamaki.farmrunplanner.run;

import com.salamaki.farmrunplanner.model.Patch;
import com.salamaki.farmrunplanner.state.PatchStatus;
import lombok.Value;

@Value
public class PlannedPatch
{
	Patch patch;
	PatchStatus status;
	/** Null when there is nothing to plant; the patch is still visited to harvest or check it. */
	Integer seedItemId;
	boolean anchor;
	boolean addOn;
}
