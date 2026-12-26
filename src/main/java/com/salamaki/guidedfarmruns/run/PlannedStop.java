package com.salamaki.guidedfarmruns.run;

import com.salamaki.guidedfarmruns.account.Availability;
import com.salamaki.guidedfarmruns.model.ArrivalMethod;
import com.salamaki.guidedfarmruns.model.Stop;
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
