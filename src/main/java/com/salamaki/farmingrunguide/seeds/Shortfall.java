package com.salamaki.farmingrunguide.seeds;

import lombok.Value;

/** The chosen seed ran out: this many were needed, this many were in stock. */
@Value
public class Shortfall
{
	int itemId;
	int needed;
	int have;
}
