package com.salamaki.guidedfarmruns.seeds;

import com.salamaki.guidedfarmruns.model.PatchType;
import java.util.Map;
import lombok.Value;

/** The user's seed choice per patch type, for protected and for regular patches. Absent means "default". */
@Value
public class SeedPrefs
{
	Map<PatchType, Integer> protectedChoice;
	Map<PatchType, Integer> regularChoice;
}
