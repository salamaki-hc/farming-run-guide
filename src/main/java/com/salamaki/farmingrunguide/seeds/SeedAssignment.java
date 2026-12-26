package com.salamaki.farmingrunguide.seeds;

import com.salamaki.farmingrunguide.model.Patch;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Value;

@Value
public class SeedAssignment
{
	/** Patch id to seed item id; a patch with nothing to plant is absent. */
	Map<String, Integer> seedByPatchId;
	List<Shortfall> shortfalls;

	/** Seeds used by these patches, per item, in first-use order. */
	public Map<Integer, Integer> seedsNeeded(List<Patch> patches)
	{
		Map<Integer, Integer> needed = new LinkedHashMap<>();
		for (Patch p : patches)
		{
			Integer seed = seedByPatchId.get(p.getId());
			if (seed != null)
			{
				needed.merge(seed, SeedCatalog.perPlanting(seed), Integer::sum);
			}
		}
		return needed;
	}
}
