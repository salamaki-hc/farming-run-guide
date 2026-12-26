package com.salamaki.farmingrunguide.seeds;

import com.salamaki.farmingrunguide.model.PatchType;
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
