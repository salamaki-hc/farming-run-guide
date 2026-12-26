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
	/** Patch types whose every ready patch is an anchor, on top of {@link #anchors}. */
	Set<PatchType> anchorTypes;
	boolean includeProtected;
	int readyWindowMinutes;
	int addOnMaxTiles;
	Set<String> excludedPatches;
	/** Stop ids in the user's order; stops not listed keep their data order after these. Empty means data order. */
	List<String> routeOrder;
	/** Patch ids in the user's order, applied within each stop; patches not listed keep their data order after these. */
	List<String> patchOrder;

	public static RunSettings defaults()
	{
		return new RunSettings(EnumSet.allOf(PatchType.class), RunMode.EVERYTHING_READY, Set.of(), Set.of(), true, 10, 120, Set.of(), List.of(), List.of());
	}
}
