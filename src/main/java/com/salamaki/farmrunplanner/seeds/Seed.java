package com.salamaki.farmrunplanner.seeds;

import com.salamaki.farmrunplanner.model.PatchType;
import lombok.Value;

@Value
public class Seed
{
	int itemId;
	String name;
	PatchType type;
	int level;
}
