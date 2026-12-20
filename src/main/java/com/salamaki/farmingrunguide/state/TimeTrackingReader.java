package com.salamaki.farmingrunguide.state;

import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.Stop;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads the patch states Time Tracking saved for the logged-in profile. */
public class TimeTrackingReader
{
	static final String GROUP = "timetracking";

	private final ConfigSource config;

	public TimeTrackingReader(ConfigSource config)
	{
		this.config = config;
	}

	/** Every patch of every stop, keyed by patch id. */
	public Map<String, PatchStatus> read(List<Stop> stops, long nowSec)
	{
		GrowthPredictor.TickOffset offset = new GrowthPredictor.TickOffset(
			parseInt(config.get(GROUP, "farmTickOffset")),
			parseInt(config.get(GROUP, "farmTickOffsetPrecision")));
		Map<String, PatchStatus> result = new LinkedHashMap<>();
		for (Stop stop : stops)
		{
			for (Patch patch : stop.getPatches())
			{
				result.put(patch.getId(), readOne(patch, nowSec, offset));
			}
		}
		return result;
	}

	private PatchStatus readOne(Patch patch, long nowSec, GrowthPredictor.TickOffset offset)
	{
		String stored = config.get(GROUP, patch.timeTrackingKey());
		if (stored == null)
		{
			return PatchStatus.unknown();
		}
		String[] parts = stored.split(":");
		if (parts.length != 2)
		{
			return PatchStatus.unknown();
		}
		try
		{
			int value = Integer.parseInt(parts[0]);
			long at = Long.parseLong(parts[1]);
			if (at <= 0)
			{
				return PatchStatus.unknown();
			}
			return GrowthPredictor.predict(patch.getType(), value, at, nowSec, offset);
		}
		catch (NumberFormatException e)
		{
			return PatchStatus.unknown();
		}
	}

	private static Integer parseInt(String s)
	{
		try
		{
			return s == null ? null : Integer.valueOf(s);
		}
		catch (NumberFormatException e)
		{
			return null;
		}
	}
}
