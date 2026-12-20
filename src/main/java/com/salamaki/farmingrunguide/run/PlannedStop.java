package com.salamaki.farmingrunguide.run;

import com.salamaki.farmingrunguide.account.Availability;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Stop;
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
