package com.salamaki.farmingrunguide.run;

import com.salamaki.farmingrunguide.model.PatchType;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import lombok.Value;
import lombok.With;

@Value
@With
public class RunSettings
{
	Set<PatchType> types;
	RunMode mode;
	Set<String> anchors;
	boolean includeProtected;
	int readyWindowMinutes;
	int addOnMaxTiles;
	Set<String> excludedPatches;
	/** Stop ids in the user's order; stops not listed keep their data order after these. Empty means data order. */
	List<String> routeOrder;

	public static RunSettings defaults()
	{
		return new RunSettings(EnumSet.allOf(PatchType.class), RunMode.EVERYTHING_READY, Set.of(), true, 10, 120, Set.of(), List.of());
	}
}
