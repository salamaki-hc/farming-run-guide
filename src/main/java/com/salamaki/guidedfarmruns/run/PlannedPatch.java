package com.salamaki.guidedfarmruns.run;

import com.salamaki.guidedfarmruns.model.Patch;
import com.salamaki.guidedfarmruns.state.PatchStatus;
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
