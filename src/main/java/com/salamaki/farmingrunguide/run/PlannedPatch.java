package com.salamaki.farmingrunguide.run;

import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.state.PatchStatus;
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
