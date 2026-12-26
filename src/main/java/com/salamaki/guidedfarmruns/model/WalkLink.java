package com.salamaki.guidedfarmruns.model;

import lombok.Value;

/** Another stop that is a short walk from this one. */
@Value
public class WalkLink
{
	String toStopId;
	int tiles;
}
