package com.salamaki.guidedfarmruns.run;

import com.salamaki.guidedfarmruns.model.Patch;
import com.salamaki.guidedfarmruns.seeds.Shortfall;
import java.util.List;
import lombok.Value;

@Value
public class RunPlan
{
	List<PlannedStop> stops;
	List<Shortfall> shortfalls;
	/** Patches of the wanted types that Time Tracking has never seen. */
	List<Patch> notSeen;

	public int patchCount()
	{
		return stops.stream().mapToInt(s -> s.getPatches().size()).sum();
	}

	public static RunPlan empty()
	{
		return new RunPlan(List.of(), List.of(), List.of());
	}
}
