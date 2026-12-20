package com.salamaki.farmingrunguide.model;

import java.util.List;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

/** Patches visited together, in visiting order, with the ways to get there in preference order. */
@Value
public class Stop
{
	String id;
	String name;
	int routeOrder;
	WorldPoint arrivalPoint;
	List<Patch> patches;
	List<ArrivalMethod> arrivals;
	List<WalkLink> walkLinks;
}
