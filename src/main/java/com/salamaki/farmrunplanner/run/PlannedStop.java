package com.salamaki.farmrunplanner.run;

import com.salamaki.farmrunplanner.account.Availability;
import com.salamaki.farmrunplanner.model.ArrivalMethod;
import com.salamaki.farmrunplanner.model.Stop;
import java.util.List;
import lombok.Value;

@Value
public class PlannedStop
{
	Stop stop;
	/** Null when no way to get there is known. */
	ArrivalMethod arrival;
	Availability availability;
	List<PlannedPatch> patches;
}
