package com.salamaki.farmingrunguide.model;

import lombok.Value;
import net.runelite.api.coords.WorldPoint;

@Value
public class Patch
{
	String id;
	String name;
	PatchType type;
	int regionId;
	int varbit;
	WorldPoint location;
	/** What makes this patch disease-free, or null when it is not. */
	Requirement protectedBy;

	/** The key Time Tracking saves this patch's state under. */
	public String timeTrackingKey()
	{
		return regionId + "." + varbit;
	}

	public boolean isProtectedPatch()
	{
		return protectedBy != null;
	}
}
