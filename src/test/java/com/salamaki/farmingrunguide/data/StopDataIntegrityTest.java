package com.salamaki.farmingrunguide.data;

import com.google.gson.Gson;
import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.Requirement;
import com.salamaki.farmingrunguide.model.RequirementKind;
import com.salamaki.farmingrunguide.model.Stop;
import com.salamaki.farmingrunguide.model.WalkLink;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.Quest;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class StopDataIntegrityTest
{
	private static final List<Stop> STOPS = StopDataLoader.load(new Gson(),
		StopDataIntegrityTest.class.getResourceAsStream("/com/salamaki/farmingrunguide/stops.json"));

	private static List<Patch> patches()
	{
		return STOPS.stream().flatMap(s -> s.getPatches().stream()).collect(Collectors.toList());
	}

	@Test
	public void everyPatchIdUnique()
	{
		List<Patch> all = patches();
		assertEquals(all.size(), all.stream().map(Patch::getId).distinct().count());
	}

	@Test
	public void everyTimeTrackingKeyUnique()
	{
		List<Patch> all = patches();
		assertEquals(all.size(), all.stream().map(Patch::timeTrackingKey).distinct().count());
	}

	@Test
	public void routeOrderUnique()
	{
		assertEquals(STOPS.size(), STOPS.stream().mapToInt(Stop::getRouteOrder).distinct().count());
	}

	@Test
	public void everyStopHasAnArrival()
	{
		for (Stop s : STOPS)
		{
			assertFalse(s.getId(), s.getArrivals().isEmpty());
			assertNotNull(s.getId(), s.getArrivalPoint());
		}
	}

	@Test
	public void everyWalkLinkTargetExists()
	{
		Set<String> ids = STOPS.stream().map(Stop::getId).collect(Collectors.toSet());
		for (Stop s : STOPS)
		{
			for (WalkLink l : s.getWalkLinks())
			{
				assertTrue(s.getId() + " -> " + l.getToStopId(), ids.contains(l.getToStopId()));
			}
			for (ArrivalMethod m : s.getArrivals())
			{
				if (m.getKind() == ArrivalKind.WALK)
				{
					assertTrue(m.getId(), ids.contains(m.getWalkFromStopId()));
				}
			}
		}
	}

	@Test
	public void everyItemArrivalHasItemIds()
	{
		STOPS.stream().flatMap(s -> s.getArrivals().stream())
			.filter(m -> m.getKind() == ArrivalKind.ITEM)
			.forEach(m -> assertFalse(m.getId(), m.getItemIds().isEmpty()));
	}

	@Test
	public void everySpellArrivalHasRunes()
	{
		STOPS.stream().flatMap(s -> s.getArrivals().stream())
			.filter(m -> m.getKind() == ArrivalKind.SPELL)
			.forEach(m -> assertFalse(m.getId(), m.getRunes().isEmpty()));
	}

	@Test
	public void onlyV1PatchTypes()
	{
		// Every PatchType value is a v1 type; the loader would fail on any other name.
		patches().forEach(p -> assertNotNull(p.getId(), p.getType()));
	}

	/** Farming areas that span several regions: Time Tracking keys them by one region, the patch sits in another. */
	private static final java.util.Map<String, Integer> OTHER_REGION = java.util.Map.of("great-conch-calquat", 12325);

	@Test
	public void patchLocationIsInItsTimeTrackingRegion()
	{
		for (Patch p : patches())
		{
			int expected = OTHER_REGION.getOrDefault(p.getId(), p.getRegionId());
			assertEquals(p.getId(), expected, p.getLocation().getRegionID());
		}
	}

	@Test
	public void questRequirementsNameRealQuests()
	{
		Set<Requirement> reqs = new HashSet<>();
		patches().stream().filter(Patch::isProtectedPatch).forEach(p -> reqs.add(p.getProtectedBy()));
		STOPS.stream().flatMap(s -> s.getArrivals().stream()).forEach(m -> reqs.addAll(m.getRequirements()));
		reqs.stream().filter(r -> r.getKind() == RequirementKind.QUEST).forEach(r -> Quest.valueOf(r.getKey()));
	}

	@Test
	public void protectedPatchesPresent()
	{
		Map<String, Requirement> expected = Map.of(
			"hosidius-herb", new Requirement(RequirementKind.DIARY, "KOUREND_EASY", 0),
			"hosidius-allotment-ne", new Requirement(RequirementKind.DIARY, "KOUREND_EASY", 0),
			"hosidius-allotment-sw", new Requirement(RequirementKind.DIARY, "KOUREND_EASY", 0),
			"hosidius-flower", new Requirement(RequirementKind.DIARY, "KOUREND_EASY", 0),
			"troll-stronghold-herb", new Requirement(RequirementKind.QUEST, "MY_ARMS_BIG_ADVENTURE", 0),
			"weiss-herb", new Requirement(RequirementKind.QUEST, "MAKING_FRIENDS_WITH_MY_ARM", 0),
			"harmony-herb", new Requirement(RequirementKind.DIARY, "MORYTANIA_ELITE", 0),
			"farming-guild-allotment-n", new Requirement(RequirementKind.QUEST, "A_NEW_LEAF", 0),
			"farming-guild-allotment-s", new Requirement(RequirementKind.QUEST, "A_NEW_LEAF", 0),
			"falador-park-tree", new Requirement(RequirementKind.DIARY, "FALADOR_ELITE", 0));
		Map<String, Patch> byId = patches().stream().collect(Collectors.toMap(Patch::getId, p -> p));
		expected.forEach((id, req) -> assertEquals(id, req, byId.get(id) == null ? null : byId.get(id).getProtectedBy()));
		assertEquals(expected.size(), patches().stream().filter(Patch::isProtectedPatch).count());
	}
}
