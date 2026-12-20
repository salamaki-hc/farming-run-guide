package com.salamaki.farmingrunguide.data;

import com.google.gson.Gson;
import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.model.Requirement;
import com.salamaki.farmingrunguide.model.Stop;
import com.salamaki.farmingrunguide.model.WalkLink;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.runelite.api.coords.WorldPoint;

/** Reads the bundled stop data. */
public final class StopDataLoader
{
	private StopDataLoader()
	{
	}

	public static List<Stop> load(Gson gson, InputStream json)
	{
		try (Reader reader = new InputStreamReader(json, StandardCharsets.UTF_8))
		{
			StopsDto dto = gson.fromJson(reader, StopsDto.class);
			return dto.stops.stream()
				.map(StopDataLoader::toStop)
				.sorted(Comparator.comparingInt(Stop::getRouteOrder))
				.collect(Collectors.toUnmodifiableList());
		}
		catch (java.io.IOException e)
		{
			throw new IllegalStateException("Could not read stop data", e);
		}
	}

	private static Stop toStop(StopDto s)
	{
		return new Stop(s.id, s.name, s.routeOrder, point(s.arrivalPoint),
			list(s.patches).stream().map(StopDataLoader::toPatch).collect(Collectors.toUnmodifiableList()),
			list(s.arrivals).stream().map(StopDataLoader::toArrival).collect(Collectors.toUnmodifiableList()),
			List.copyOf(list(s.walkLinks)));
	}

	private static Patch toPatch(PatchDto p)
	{
		return new Patch(p.id, p.name, p.type, p.regionId, p.varbit, point(p.location), p.protectedBy);
	}

	private static ArrivalMethod toArrival(ArrivalDto a)
	{
		return new ArrivalMethod(a.id, a.label, a.kind, List.copyOf(list(a.itemIds)),
			a.runes == null ? Map.of() : Map.copyOf(a.runes),
			List.copyOf(list(a.requirements)), a.walkFromStopId);
	}

	private static WorldPoint point(int[] xyz)
	{
		return xyz == null ? null : new WorldPoint(xyz[0], xyz[1], xyz[2]);
	}

	private static <T> List<T> list(List<T> l)
	{
		return l == null ? Collections.emptyList() : l;
	}

	private static final class StopsDto
	{
		List<StopDto> stops;
	}

	private static final class StopDto
	{
		String id;
		String name;
		int routeOrder;
		int[] arrivalPoint;
		List<PatchDto> patches;
		List<ArrivalDto> arrivals;
		List<WalkLink> walkLinks;
	}

	private static final class PatchDto
	{
		String id;
		String name;
		PatchType type;
		int regionId;
		int varbit;
		int[] location;
		Requirement protectedBy;
	}

	private static final class ArrivalDto
	{
		String id;
		String label;
		ArrivalKind kind;
		List<Integer> itemIds;
		Map<Integer, Integer> runes;
		List<Requirement> requirements;
		String walkFromStopId;
	}
}
