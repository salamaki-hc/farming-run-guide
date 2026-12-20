package com.salamaki.farmingrunguide.guide;

import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.run.PlannedPatch;
import com.salamaki.farmingrunguide.run.PlannedStop;
import com.salamaki.farmingrunguide.run.RunPlan;
import com.salamaki.farmingrunguide.state.PatchCondition;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;

/** Where the user is in a run. Advances as patches are observed planted or cleared. Client thread only. */
public class RunProgress
{
	private final List<PlannedStop> stops;
	private final Set<String> done = new HashSet<>();
	private int stopIndex;

	public RunProgress(RunPlan plan)
	{
		this.stops = plan.getStops();
	}

	public Optional<PlannedStop> currentStop()
	{
		return finished() ? Optional.empty() : Optional.of(stops.get(stopIndex));
	}

	public Optional<PlannedPatch> currentPatch()
	{
		return currentStop().flatMap(s -> s.getPatches().stream().filter(p -> !done.contains(p.getPatch().getId())).findFirst());
	}

	/** In the region of one of the current stop's patches. */
	public boolean atStop(WorldPoint player)
	{
		int region = player.getRegionID();
		return currentStop().map(s -> s.getPatches().stream().anyMatch(p -> p.getPatch().getRegionId() == region)).orElse(false);
	}

	/**
	 * Report a patch's live state. {@code stages} is the crop's stage count; {@code composted} is whether
	 * the patch is composted now (pass true when compost should not be waited for).
	 */
	public void onPatchObserved(String patchId, PatchCondition condition, int stage, int stages, boolean composted)
	{
		Optional<PlannedPatch> match = currentStop()
			.flatMap(s -> s.getPatches().stream().filter(p -> p.getPatch().getId().equals(patchId)).findFirst());
		if (match.isEmpty() || done.contains(patchId))
		{
			return;
		}
		PlannedPatch patch = match.get();
		boolean growing = condition == PatchCondition.GROWING;
		// A grown tree reads as growing at its last stage until its health is checked.
		boolean awaitingHealthCheck = growing && stages > 1 && stage == stages - 1;
		boolean isDone;
		if (patch.getSeedItemId() != null)
		{
			boolean replanted = growing && stage == 0;
			boolean plantedBeforeArrival = growing && stage > 0 && !awaitingHealthCheck
				&& patch.getStatus().getCondition() != PatchCondition.GROWING;
			isDone = (replanted || plantedBeforeArrival) && composted;
		}
		else
		{
			isDone = condition == PatchCondition.EMPTY || (growing && !awaitingHealthCheck);
		}
		if (isDone)
		{
			done.add(patchId);
			advanceIfStopDone();
		}
	}

	public void skipPatch()
	{
		currentPatch().ifPresent(p ->
		{
			done.add(p.getPatch().getId());
			advanceIfStopDone();
		});
	}

	public void skipStop()
	{
		currentStop().ifPresent(s ->
		{
			s.getPatches().forEach(p -> done.add(p.getPatch().getId()));
			advanceIfStopDone();
		});
	}

	public boolean finished()
	{
		return stopIndex >= stops.size();
	}

	public int stopNumber()
	{
		return Math.min(stopIndex + 1, stops.size());
	}

	public int stopCount()
	{
		return stops.size();
	}

	/** Away from the stop: the teleport item (any charge variant). At the stop: the current patch's seed. */
	public Set<Integer> nextItemIds(boolean atStop)
	{
		if (atStop)
		{
			return currentPatch().filter(p -> p.getSeedItemId() != null).map(p -> Set.of(p.getSeedItemId())).orElse(Set.of());
		}
		return currentStop()
			.filter(s -> s.getArrival() != null && s.getArrival().getKind() == ArrivalKind.ITEM)
			.map(s -> Set.copyOf(s.getArrival().getItemIds()))
			.orElse(Set.of());
	}

	private void advanceIfStopDone()
	{
		while (!finished() && stops.get(stopIndex).getPatches().stream().allMatch(p -> done.contains(p.getPatch().getId())))
		{
			stopIndex++;
		}
	}
}
