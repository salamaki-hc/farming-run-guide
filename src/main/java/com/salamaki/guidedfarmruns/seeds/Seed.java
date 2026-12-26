package com.salamaki.guidedfarmruns.seeds;

import com.salamaki.guidedfarmruns.model.PatchType;
import lombok.Value;

@Value
public class Seed
{
	int itemId;
	String name;
	PatchType type;
	int level;
	/** Seeds one planting uses. */
	int perPlanting;
}
