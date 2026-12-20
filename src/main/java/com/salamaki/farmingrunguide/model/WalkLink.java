package com.salamaki.farmingrunguide.model;

import lombok.Value;

/** Another stop that is a short walk from this one. */
@Value
public class WalkLink
{
	String toStopId;
	int tiles;
}
