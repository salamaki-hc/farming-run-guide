package com.salamaki.farmingrunguide.run;

import com.salamaki.farmingrunguide.account.AccountState;
import com.salamaki.farmingrunguide.account.Availability;
import com.salamaki.farmingrunguide.account.RequirementChecker;
import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.Stop;
import com.salamaki.farmingrunguide.model.WalkLink;
import com.salamaki.farmingrunguide.seeds.SeedAssignment;
import com.salamaki.farmingrunguide.seeds.SeedChooser;
import com.salamaki.farmingrunguide.seeds.SeedPrefs;
import com.salamaki.farmingrunguide.state.PatchCondition;
import com.salamaki.farmingrunguide.state.PatchStatus;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class RunBuilder
{
	private RunBuilder()
	{
	}

	public static RunPlan build(List<Stop> stops, Map<String, PatchStatus> statuses, RunSettings settings, SeedPrefs prefs,
		Optional<Set<Integer>> plantable, AccountState account, long nowSec)
	{
		List<Stop> ordered = order(stops, settings.getRouteOrder());
		long readyBy = nowSec + settings.getReadyWindowMinutes() * 60L;

		// Which patches are wanted, actionable, and (for anchors) which stops count as "here anyway".
		List<Patch> notSeen = new ArrayList<>();
		Map<String, Patch> effective = new LinkedHashMap<>();
		Map<String, Stop> stopOf = new LinkedHashMap<>();
		Set<String> actionable = new HashSet<>();
		Set<String> anchorStops = new HashSet<>();
		for (Stop stop : ordered)
		{
			for (Patch raw : orderPatches(stop.getPatches(), settings.getPatchOrder()))
			{
				boolean protectedHere = raw.isProtectedPatch() && RequirementChecker.met(raw.getProtectedBy(), account);
				Patch patch = protectedHere || !raw.isProtectedPatch() ? raw
					: new Patch(raw.getId(), raw.getName(), raw.getType(), raw.getRegionId(), raw.getVarbit(), raw.getLocation(), null);
				boolean byType = settings.getTypes().contains(patch.getType());
				boolean byProtection = settings.isIncludeProtected() && protectedHere;
				boolean isAnchor = isAnchor(patch, settings);
				if (!byType && !byProtection && !isAnchor)
				{
					continue;
				}
				PatchStatus status = statuses.getOrDefault(patch.getId(), PatchStatus.unknown());
				if (status.getCondition() == PatchCondition.UNKNOWN)
				{
					notSeen.add(patch);
					continue;
				}
				effective.put(patch.getId(), patch);
				stopOf.put(patch.getId(), stop);
				if (isActionable(status, readyBy))
				{
					actionable.add(patch.getId());
					if (isAnchor)
					{
						anchorStops.add(stop.getId());
					}
				}
			}
		}
		Set<String> nearStops = nearStops(ordered, anchorStops, settings.getAddOnMaxTiles());

		// Pick the run's patches.
		List<Patch> chosen = new ArrayList<>();
		Map<String, Boolean> addOnFlags = new LinkedHashMap<>();
		for (Patch patch : effective.values())
		{
			String id = patch.getId();
			if (!actionable.contains(id) || settings.getExcludedPatches().contains(id))
			{
				continue;
			}
			boolean anchor = isAnchor(patch, settings);
			boolean protectedPick = settings.isIncludeProtected() && patch.isProtectedPatch();
			boolean include;
			boolean addOn = false;
			if (settings.getMode() == RunMode.EVERYTHING_READY)
			{
				include = true;
			}
			else if (anchor || protectedPick)
			{
				include = true;
			}
			else
			{
				include = settings.getTypes().contains(patch.getType()) && nearStops.contains(stopOf.get(id).getId());
				addOn = include;
			}
			if (include)
			{
				chosen.add(patch);
				addOnFlags.put(id, addOn);
			}
		}

		SeedAssignment seeds = SeedChooser.assign(chosen, prefs, plantable, account);

		// Group into stops, dropping patches with nothing to do.
		List<PlannedStop> planned = new ArrayList<>();
		String previousStopId = null;
		for (Stop stop : ordered)
		{
			List<PlannedPatch> patches = new ArrayList<>();
			for (Patch patch : chosen)
			{
				if (stopOf.get(patch.getId()) != stop)
				{
					continue;
				}
				PatchStatus status = statuses.get(patch.getId());
				Integer seed = seeds.getSeedByPatchId().get(patch.getId());
				if (status.getCondition() == PatchCondition.EMPTY && seed == null)
				{
					continue;
				}
				boolean anchor = isAnchor(patch, settings);
				patches.add(new PlannedPatch(patch, status, seed, anchor, addOnFlags.get(patch.getId())));
			}
			if (patches.isEmpty())
			{
				continue;
			}
			planned.add(withArrival(stop, patches, previousStopId, account));
			previousStopId = stop.getId();
		}
		return new RunPlan(planned, seeds.getShortfalls(), notSeen);
	}

	/** In anchor mode: ticked on its own, or its whole type is. */
	private static boolean isAnchor(Patch patch, RunSettings settings)
	{
		return settings.getMode() == RunMode.ANCHORS
			&& (settings.getAnchors().contains(patch.getId()) || settings.getAnchorTypes().contains(patch.getType()));
	}

	private static boolean isActionable(PatchStatus status, long readyBy)
	{
		switch (status.getCondition())
		{
			case HARVESTABLE:
			case DEAD:
			case DISEASED:
			case EMPTY:
				return true;
			case GROWING:
				return status.getReadyAtEpochSec() <= readyBy;
			default:
				return false;
		}
	}

	private static List<Stop> order(List<Stop> stops, List<String> routeOrder)
	{
		List<Stop> result = new ArrayList<>(stops);
		result.sort(Comparator.comparingInt((Stop s) ->
		{
			int i = routeOrder.indexOf(s.getId());
			return i < 0 ? Integer.MAX_VALUE : i;
		}).thenComparingInt(Stop::getRouteOrder));
		return result;
	}

	/** A stop's patches in the user's order; unlisted patches follow in data order (the sort is stable). */
	private static List<Patch> orderPatches(List<Patch> patches, List<String> patchOrder)
	{
		List<Patch> result = new ArrayList<>(patches);
		result.sort(Comparator.comparingInt((Patch p) ->
		{
			int i = patchOrder.indexOf(p.getId());
			return i < 0 ? Integer.MAX_VALUE : i;
		}));
		return result;
	}

	/** The anchor stops plus stops joined to one by a short enough walk, in either direction. */
	private static Set<String> nearStops(List<Stop> stops, Set<String> anchorStops, int maxTiles)
	{
		Set<String> near = new HashSet<>(anchorStops);
		for (Stop stop : stops)
		{
			for (WalkLink link : stop.getWalkLinks())
			{
				if (link.getTiles() > maxTiles)
				{
					continue;
				}
				if (anchorStops.contains(stop.getId()))
				{
					near.add(link.getToStopId());
				}
				if (anchorStops.contains(link.getToStopId()))
				{
					near.add(stop.getId());
				}
			}
		}
		return near;
	}

	private static PlannedStop withArrival(Stop stop, List<PlannedPatch> patches, String previousStopId, AccountState account)
	{
		ArrivalMethod fallback = null;
		Availability fallbackAvailability = Availability.LOCKED;
		for (ArrivalMethod m : stop.getArrivals())
		{
			Availability a;
			if (m.getKind() == ArrivalKind.WALK)
			{
				if (!m.getWalkFromStopId().equals(previousStopId))
				{
					continue;
				}
				a = Availability.USABLE;
			}
			else
			{
				a = RequirementChecker.canUse(m, account);
			}
			if (a == Availability.USABLE)
			{
				return new PlannedStop(stop, m, a, patches);
			}
			if (fallback == null && a != Availability.LOCKED)
			{
				fallback = m;
				fallbackAvailability = a;
			}
		}
		return new PlannedStop(stop, fallback, fallbackAvailability, patches);
	}
}
