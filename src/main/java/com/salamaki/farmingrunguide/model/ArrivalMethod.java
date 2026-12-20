package com.salamaki.farmingrunguide.model;

import java.util.List;
import java.util.Map;
import lombok.Value;

/** One way to reach a stop. */
@Value
public class ArrivalMethod
{
	String id;
	String label;
	ArrivalKind kind;
	/** Any one of these items works (charge variants). */
	List<Integer> itemIds;
	/** Rune item id to amount, for spells. */
	Map<Integer, Integer> runes;
	List<Requirement> requirements;
	/** For WALK: the stop this walk starts from. */
	String walkFromStopId;
}
