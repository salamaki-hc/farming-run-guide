package com.salamaki.farmingrunguide.state;

import com.salamaki.farmingrunguide.data.StopDataLoader;
import com.google.gson.Gson;
import com.salamaki.farmingrunguide.model.Stop;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class TimeTrackingReaderTest
{
	private final List<Stop> stops = StopDataLoader.load(new Gson(), getClass().getResourceAsStream("/stops-fixture.json"));
	private final Map<String, String> config = new HashMap<>();
	private final TimeTrackingReader reader = new TimeTrackingReader((group, key) -> "timetracking".equals(group) ? config.get(key) : null);

	@Test
	public void readsSavedPatchAndMarksMissingUnknown()
	{
		config.put("11062.4774", "8:1700000000");

		Map<String, PatchStatus> statuses = reader.read(stops, 1_700_000_100L);

		assertEquals(PatchCondition.HARVESTABLE, statuses.get("a-herb").getCondition());
		assertEquals(PatchCondition.UNKNOWN, statuses.get("a-fruit").getCondition());
		assertEquals(3, statuses.size());
	}

	@Test
	public void garbageIsUnknown()
	{
		config.put("11062.4774", "garbage");
		config.put("11062.4771", "5:notanumber");

		Map<String, PatchStatus> statuses = reader.read(stops, 1_700_000_100L);

		assertEquals(PatchCondition.UNKNOWN, statuses.get("a-herb").getCondition());
		assertEquals(PatchCondition.UNKNOWN, statuses.get("a-fruit").getCondition());
	}

	@Test
	public void usesSavedTickOffset()
	{
		long t = 1_700_000_400L;
		config.put("11062.4774", "4:" + t);
		config.put("farmTickOffset", "5");
		config.put("farmTickOffsetPrecision", "40");

		assertEquals(t + 4500, reader.read(stops, t + 1200).get("a-herb").getReadyAtEpochSec());
	}
}
