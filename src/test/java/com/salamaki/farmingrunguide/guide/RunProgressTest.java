package com.salamaki.farmingrunguide.guide;

import com.salamaki.farmingrunguide.account.Availability;
import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.model.Stop;
import com.salamaki.farmingrunguide.run.PlannedPatch;
import com.salamaki.farmingrunguide.run.PlannedStop;
import com.salamaki.farmingrunguide.run.RunPlan;
import com.salamaki.farmingrunguide.state.PatchCondition;
import com.salamaki.farmingrunguide.state.PatchStatus;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RunProgressTest
{
	private static final int RANARR = 5295;
	private static final int ECTO = 4251;
	private static final ArrivalMethod ECTOPHIAL = new ArrivalMethod("ecto", "Ectophial", ArrivalKind.ITEM, List.of(ECTO, 4252), Map.of(), List.of(), null);
	private static final ArrivalMethod SPELL = new ArrivalMethod("spell", "Spell", ArrivalKind.SPELL, List.of(), Map.of(563, 1), List.of(), null);

	private static PlannedPatch patch(String id, int region, PatchCondition planned, Integer seed)
	{
		Patch p = new Patch(id, id, PatchType.HERB, region, 4774, new WorldPoint(3605, 3529, 0), null);
		return new PlannedPatch(p, new PatchStatus(planned, 0), seed, false, false);
	}

	private static PlannedStop stop(String id, ArrivalMethod arrival, PlannedPatch... patches)
	{
		return new PlannedStop(new Stop(id, id, 1, new WorldPoint(3602, 3530, 0), List.of(), List.of(arrival), List.of()),
			arrival, Availability.USABLE, List.of(patches));
	}

	private final RunProgress twoStops = new RunProgress(new RunPlan(List.of(
		stop("port", ECTOPHIAL, patch("port-herb", 14391, PatchCondition.HARVESTABLE, RANARR), patch("port-flower", 14391, PatchCondition.EMPTY, 5096)),
		stop("cath", SPELL, patch("cath-herb", 11062, PatchCondition.HARVESTABLE, null))), List.of(), List.of()));

	@Test
	public void advancesWhenPlanted()
	{
		assertEquals("port-herb", twoStops.currentPatch().get().getPatch().getId());
		twoStops.onPatchObserved("port-herb", PatchCondition.HARVESTABLE, 0, 5, true);
		assertEquals("port-herb", twoStops.currentPatch().get().getPatch().getId());
		twoStops.onPatchObserved("port-herb", PatchCondition.GROWING, 0, 5, true);
		assertEquals("port-flower", twoStops.currentPatch().get().getPatch().getId());
		twoStops.onPatchObserved("port-flower", PatchCondition.GROWING, 0, 5, true);
		assertEquals("cath", twoStops.currentStop().get().getStop().getId());
		assertEquals(2, twoStops.stopNumber());
		assertEquals(2, twoStops.stopCount());
	}

	@Test
	public void harvestOnlyPatchDoneWhenEmptyOrGrowing()
	{
		twoStops.skipStop();
		twoStops.onPatchObserved("cath-herb", PatchCondition.HARVESTABLE, 0, 5, true);
		assertFalse(twoStops.finished());
		twoStops.onPatchObserved("cath-herb", PatchCondition.EMPTY, 0, 5, true);
		assertTrue(twoStops.finished());
	}

	@Test
	public void alreadyPlantedOnArrivalCountsDone()
	{
		twoStops.onPatchObserved("port-herb", PatchCondition.GROWING, 2, 5, true);
		assertEquals("port-flower", twoStops.currentPatch().get().getPatch().getId());
	}

	@Test
	public void patchExpectedToRipenIsNotDoneWhileStillGrowing()
	{
		RunProgress p = new RunProgress(new RunPlan(List.of(stop("a", SPELL, patch("ripening", 1, PatchCondition.GROWING, RANARR))), List.of(), List.of()));
		p.onPatchObserved("ripening", PatchCondition.GROWING, 3, 5, true);
		assertFalse(p.finished());
		p.onPatchObserved("ripening", PatchCondition.HARVESTABLE, 0, 5, true);
		p.onPatchObserved("ripening", PatchCondition.GROWING, 0, 5, true);
		assertTrue(p.finished());
	}

	@Test
	public void grownTreeAwaitingHealthCheckIsNotDone()
	{
		// A fully grown fruit tree reads as growing at its last stage until its health is checked.
		twoStops.onPatchObserved("port-herb", PatchCondition.GROWING, 6, 7, true);
		assertEquals("port-herb", twoStops.currentPatch().get().getPatch().getId());
		twoStops.onPatchObserved("port-herb", PatchCondition.HARVESTABLE, 0, 7, true);
		twoStops.onPatchObserved("port-herb", PatchCondition.EMPTY, 0, 7, true);
		twoStops.onPatchObserved("port-herb", PatchCondition.GROWING, 0, 7, true);
		assertEquals("port-flower", twoStops.currentPatch().get().getPatch().getId());
	}

	@Test
	public void harvestOnlyTreeAwaitingHealthCheckIsNotDone()
	{
		twoStops.skipStop();
		twoStops.onPatchObserved("cath-herb", PatchCondition.GROWING, 6, 7, true);
		assertFalse(twoStops.finished());
	}

	@Test
	public void plantedPatchWaitsForCompost()
	{
		twoStops.onPatchObserved("port-herb", PatchCondition.GROWING, 0, 5, false);
		assertEquals("port-herb", twoStops.currentPatch().get().getPatch().getId());
		twoStops.onPatchObserved("port-herb", PatchCondition.GROWING, 0, 5, true);
		assertEquals("port-flower", twoStops.currentPatch().get().getPatch().getId());
	}

	@Test
	public void runFinishesTheMomentTheLastPatchIsDone()
	{
		twoStops.skipStop();
		twoStops.onPatchObserved("cath-herb", PatchCondition.EMPTY, 0, 5, false);
		assertTrue(twoStops.finished());
	}

	@Test
	public void deadPatchStaysCurrentUntilPlanted()
	{
		twoStops.onPatchObserved("port-herb", PatchCondition.DEAD, 2, 5, true);
		assertEquals("port-herb", twoStops.currentPatch().get().getPatch().getId());
		twoStops.onPatchObserved("port-herb", PatchCondition.EMPTY, 0, 5, true);
		assertEquals("port-herb", twoStops.currentPatch().get().getPatch().getId());
		twoStops.onPatchObserved("port-herb", PatchCondition.GROWING, 0, 5, true);
		assertEquals("port-flower", twoStops.currentPatch().get().getPatch().getId());
	}

	@Test
	public void observationsOfOtherStopsAreIgnored()
	{
		twoStops.onPatchObserved("cath-herb", PatchCondition.EMPTY, 0, 5, true);
		assertEquals(1, twoStops.stopNumber());
	}

	@Test
	public void skipPatchAndSkipStop()
	{
		twoStops.skipPatch();
		assertEquals("port-flower", twoStops.currentPatch().get().getPatch().getId());
		twoStops.skipStop();
		assertEquals("cath", twoStops.currentStop().get().getStop().getId());
	}

	@Test
	public void finishedAfterLastStop()
	{
		twoStops.skipStop();
		twoStops.skipStop();
		assertTrue(twoStops.finished());
		assertTrue(twoStops.currentStop().isEmpty());
		assertTrue(twoStops.currentPatch().isEmpty());
		twoStops.skipStop();
		assertTrue(twoStops.finished());
	}

	@Test
	public void nextItemIsTeleportAwayAndSeedAtStop()
	{
		assertEquals(Set.of(ECTO, 4252), twoStops.nextItemIds(false));
		assertEquals(Set.of(RANARR), twoStops.nextItemIds(true));
		twoStops.skipStop();
		assertEquals(Set.of(), twoStops.nextItemIds(false));
		assertEquals(Set.of(), twoStops.nextItemIds(true));
	}

	@Test
	public void atStopByPatchRegion()
	{
		assertTrue(twoStops.atStop(new WorldPoint(3605, 3529, 0)));
		assertFalse(twoStops.atStop(new WorldPoint(2813, 3463, 0)));
	}
}
