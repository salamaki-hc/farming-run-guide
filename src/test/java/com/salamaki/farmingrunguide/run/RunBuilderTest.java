package com.salamaki.farmingrunguide.run;

import com.salamaki.farmingrunguide.account.AccountSnapshot;
import com.salamaki.farmingrunguide.account.Availability;
import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.model.Requirement;
import com.salamaki.farmingrunguide.model.RequirementKind;
import com.salamaki.farmingrunguide.model.Stop;
import com.salamaki.farmingrunguide.model.WalkLink;
import com.salamaki.farmingrunguide.seeds.SeedPrefs;
import com.salamaki.farmingrunguide.state.PatchCondition;
import com.salamaki.farmingrunguide.state.PatchStatus;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RunBuilderTest
{
	private static final long NOW = 1_700_000_000L;
	private static final int RANARR = 5295;
	private static final int CALQUAT = 5503;
	private static final int PINEAPPLE = 5500;
	private static final int MAGIC = 5374;
	private static final int SNAPE = 22879;
	private static final int TAB = 8010;
	private static final Requirement KOUREND = new Requirement(RequirementKind.DIARY, "KOUREND_EASY", 0);
	private static final Requirement WEISS_QUEST = new Requirement(RequirementKind.QUEST, "MAKING_FRIENDS_WITH_MY_ARM", 0);
	private static final ArrivalMethod FREE = new ArrivalMethod("free", "Spirit tree", ArrivalKind.SPIRIT_TREE, List.of(), Map.of(), List.of(), null);

	private final Map<String, PatchStatus> statuses = new HashMap<>();
	private AccountSnapshot account = AccountSnapshot.builder().bankKnown(true).level(Skill.FARMING, 75)
		.item(RANARR, 20).item(CALQUAT, 5).item(PINEAPPLE, 5).item(MAGIC, 5).item(SNAPE, 30)
		.diaryDone("KOUREND_EASY").build();

	private static Patch patch(String id, PatchType type, Requirement prot)
	{
		return new Patch(id, id, type, 1, id.hashCode(), null, prot);
	}

	private static Stop stop(String id, int order, List<Patch> patches, List<ArrivalMethod> arrivals, List<WalkLink> links)
	{
		return new Stop(id, id, order, null, patches, arrivals, links);
	}

	private static Stop stop(String id, int order, Patch... patches)
	{
		return stop(id, order, List.of(patches), List.of(FREE), List.of());
	}

	private void status(String id, PatchCondition c)
	{
		statuses.put(id, new PatchStatus(c, 0));
	}

	private static RunSettings settings(Set<PatchType> types)
	{
		return RunSettings.defaults().withTypes(types).withIncludeProtected(false);
	}

	private RunPlan build(List<Stop> stops, RunSettings s)
	{
		return RunBuilder.build(stops, statuses, s, new SeedPrefs(Map.of(), Map.of()), Optional.empty(), account, NOW);
	}

	private static List<String> patchIds(RunPlan plan)
	{
		return plan.getStops().stream().flatMap(s -> s.getPatches().stream()).map(p -> p.getPatch().getId()).collect(Collectors.toList());
	}

	@Test
	public void defaultsMatchTheDesign()
	{
		RunSettings d = RunSettings.defaults();
		assertEquals(EnumSet.allOf(PatchType.class), d.getTypes());
		assertEquals(RunMode.EVERYTHING_READY, d.getMode());
		assertTrue(d.isIncludeProtected());
		assertEquals(10, d.getReadyWindowMinutes());
		assertEquals(120, d.getAddOnMaxTiles());
	}

	@Test
	public void everythingReadyIncludesOnlyActionableTickedTypes()
	{
		List<Stop> stops = List.of(stop("a", 1, patch("herb", PatchType.HERB, null), patch("tree", PatchType.TREE, null), patch("growing", PatchType.HERB, null)));
		status("herb", PatchCondition.HARVESTABLE);
		status("tree", PatchCondition.HARVESTABLE);
		statuses.put("growing", new PatchStatus(PatchCondition.GROWING, NOW + 3600));

		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.HERB)));

		assertEquals(List.of("herb"), patchIds(plan));
		assertEquals(Integer.valueOf(RANARR), plan.getStops().get(0).getPatches().get(0).getSeedItemId());
	}

	@Test
	public void growingWithinWindowIncluded()
	{
		List<Stop> stops = List.of(stop("a", 1, patch("soon", PatchType.HERB, null), patch("later", PatchType.HERB, null)));
		statuses.put("soon", new PatchStatus(PatchCondition.GROWING, NOW + 9 * 60));
		statuses.put("later", new PatchStatus(PatchCondition.GROWING, NOW + 11 * 60));

		assertEquals(List.of("soon"), patchIds(build(stops, settings(EnumSet.of(PatchType.HERB)))));
	}

	@Test
	public void unknownGoesToNotSeen()
	{
		List<Stop> stops = List.of(stop("a", 1, patch("seen", PatchType.HERB, null), patch("never", PatchType.HERB, null)));
		status("seen", PatchCondition.DEAD);

		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.HERB)));

		assertEquals(List.of("seen"), patchIds(plan));
		assertEquals(List.of("never"), plan.getNotSeen().stream().map(Patch::getId).collect(Collectors.toList()));
	}

	@Test
	public void skipRuleDropsEmptyPatchWithoutSeed()
	{
		account = AccountSnapshot.builder().bankKnown(true).level(Skill.FARMING, 75).build();
		List<Stop> stops = List.of(stop("a", 1, patch("empty", PatchType.HERB, null), patch("ready", PatchType.HERB, null)), stop("b", 2, patch("empty2", PatchType.HERB, null)));
		status("empty", PatchCondition.EMPTY);
		status("ready", PatchCondition.HARVESTABLE);
		status("empty2", PatchCondition.EMPTY);

		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.HERB)));

		assertEquals(List.of("ready"), patchIds(plan));
		assertNull(plan.getStops().get(0).getPatches().get(0).getSeedItemId());
		assertEquals(1, plan.getStops().size());
	}

	@Test
	public void anchorsModeAddsSameStopAddOn()
	{
		List<Stop> stops = List.of(
			stop("kastori", 1, patch("kastori-calquat", PatchType.CALQUAT, null), patch("kastori-fruit", PatchType.FRUIT_TREE, null)),
			stop("other", 2, patch("other-fruit", PatchType.FRUIT_TREE, null)));
		status("kastori-calquat", PatchCondition.HARVESTABLE);
		status("kastori-fruit", PatchCondition.HARVESTABLE);
		status("other-fruit", PatchCondition.HARVESTABLE);
		RunSettings s = settings(EnumSet.of(PatchType.CALQUAT, PatchType.FRUIT_TREE)).withMode(RunMode.ANCHORS).withAnchors(Set.of("kastori-calquat"));

		RunPlan plan = build(stops, s);

		assertEquals(List.of("kastori-calquat", "kastori-fruit"), patchIds(plan));
		PlannedPatch anchor = plan.getStops().get(0).getPatches().get(0);
		PlannedPatch addOn = plan.getStops().get(0).getPatches().get(1);
		assertTrue(anchor.isAnchor());
		assertFalse(anchor.isAddOn());
		assertTrue(addOn.isAddOn());
	}

	@Test
	public void patchOrderSortsWithinStopAndUnlistedKeepDataOrder()
	{
		List<Stop> stops = List.of(
			stop("kastori", 1, patch("kastori-flower", PatchType.FLOWER, null), patch("kastori-calquat", PatchType.CALQUAT, null),
				patch("kastori-fruit", PatchType.FRUIT_TREE, null)),
			stop("other", 2, patch("other-fruit", PatchType.FRUIT_TREE, null)));
		status("kastori-flower", PatchCondition.HARVESTABLE);
		status("kastori-calquat", PatchCondition.HARVESTABLE);
		status("kastori-fruit", PatchCondition.HARVESTABLE);
		status("other-fruit", PatchCondition.HARVESTABLE);
		RunSettings s = settings(EnumSet.of(PatchType.FLOWER, PatchType.CALQUAT, PatchType.FRUIT_TREE))
			.withPatchOrder(List.of("other-fruit", "kastori-fruit"));

		RunPlan plan = build(stops, s);

		// A listed patch never pulls its stop out of route order; within Kastori the listed fruit tree goes first.
		assertEquals(List.of("kastori-fruit", "kastori-flower", "kastori-calquat", "other-fruit"), patchIds(plan));
	}

	@Test
	public void anchoredTypeAnchorsEveryReadyPatchOfIt()
	{
		List<Stop> stops = List.of(
			stop("a", 1, patch("a-hops", PatchType.HOPS, null), patch("a-flower", PatchType.FLOWER, null)),
			stop("b", 2, patch("b-hops", PatchType.HOPS, null)),
			stop("c", 3, patch("c-hops", PatchType.HOPS, null), patch("c-herb", PatchType.HERB, null)),
			stop("d", 4, patch("d-hops", PatchType.HOPS, null)));
		status("a-hops", PatchCondition.HARVESTABLE);
		status("a-flower", PatchCondition.HARVESTABLE);
		status("b-hops", PatchCondition.HARVESTABLE);
		statuses.put("c-hops", new PatchStatus(PatchCondition.GROWING, NOW + 24 * 3600));
		status("c-herb", PatchCondition.HARVESTABLE);
		status("d-hops", PatchCondition.HARVESTABLE);
		// Hops is not a ticked type: anchoring the type is enough. A left-out patch stays out.
		RunSettings s = settings(EnumSet.of(PatchType.FLOWER, PatchType.HERB)).withMode(RunMode.ANCHORS)
			.withAnchorTypes(Set.of(PatchType.HOPS)).withExcludedPatches(Set.of("d-hops"));

		RunPlan plan = build(stops, s);

		assertEquals(List.of("a-hops", "a-flower", "b-hops"), patchIds(plan));
		assertTrue(plan.getStops().get(0).getPatches().get(0).isAnchor());
		assertTrue(plan.getStops().get(0).getPatches().get(1).isAddOn());
		assertTrue(plan.getStops().get(1).getPatches().get(0).isAnchor());
	}

	@Test
	public void anchoredTypeIgnoredInEverythingReadyMode()
	{
		List<Stop> stops = List.of(stop("a", 1, patch("a-hops", PatchType.HOPS, null), patch("a-flower", PatchType.FLOWER, null)));
		status("a-hops", PatchCondition.HARVESTABLE);
		status("a-flower", PatchCondition.HARVESTABLE);

		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.FLOWER)).withAnchorTypes(Set.of(PatchType.HOPS)));

		assertEquals(List.of("a-flower"), patchIds(plan));
		assertFalse(plan.getStops().get(0).getPatches().get(0).isAnchor());
	}

	@Test
	public void anchorsModeAddsWalkLinkedStop()
	{
		List<Stop> near = List.of(
			stop("brimhaven", 1, List.of(patch("brim-fruit", PatchType.FRUIT_TREE, null)), List.of(FREE), List.of()),
			stop("tbw", 2, List.of(patch("tbw-calquat", PatchType.CALQUAT, null)), List.of(FREE), List.of(new WalkLink("brimhaven", 115))));
		status("brim-fruit", PatchCondition.HARVESTABLE);
		status("tbw-calquat", PatchCondition.HARVESTABLE);
		RunSettings s = settings(EnumSet.of(PatchType.CALQUAT, PatchType.FRUIT_TREE)).withMode(RunMode.ANCHORS).withAnchors(Set.of("tbw-calquat"));

		assertEquals(List.of("brim-fruit", "tbw-calquat"), patchIds(build(near, s)));
		assertEquals(List.of("tbw-calquat"), patchIds(build(near, s.withAddOnMaxTiles(100))));
	}

	@Test
	public void protectedToggleAddsUntickedTypes()
	{
		List<Stop> stops = List.of(stop("hosidius", 1,
			patch("hos-herb", PatchType.HERB, KOUREND), patch("hos-allot", PatchType.ALLOTMENT, KOUREND)),
			stop("lumbridge", 2, patch("lum-tree", PatchType.TREE, null)),
			stop("falador", 3, patch("fal-herb", PatchType.HERB, null)));
		status("hos-herb", PatchCondition.EMPTY);
		status("hos-allot", PatchCondition.HARVESTABLE);
		status("lum-tree", PatchCondition.HARVESTABLE);
		status("fal-herb", PatchCondition.HARVESTABLE);

		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.TREE)).withIncludeProtected(true));

		assertEquals(List.of("hos-herb", "hos-allot", "lum-tree"), patchIds(plan));
		assertEquals(Integer.valueOf(SNAPE), plan.getStops().get(0).getPatches().get(1).getSeedItemId());
	}

	@Test
	public void protectedToggleWorksInAnchorsMode()
	{
		List<Stop> stops = List.of(stop("hosidius", 1, patch("hos-herb", PatchType.HERB, KOUREND)),
			stop("tbw", 2, patch("tbw-calquat", PatchType.CALQUAT, null)));
		status("hos-herb", PatchCondition.HARVESTABLE);
		status("tbw-calquat", PatchCondition.HARVESTABLE);
		RunSettings s = settings(EnumSet.of(PatchType.CALQUAT)).withMode(RunMode.ANCHORS).withAnchors(Set.of("tbw-calquat")).withIncludeProtected(true);

		assertEquals(List.of("hos-herb", "tbw-calquat"), patchIds(build(stops, s)));
	}

	@Test
	public void lockedProtectedPatchExcluded()
	{
		List<Stop> stops = List.of(stop("weiss", 1, patch("weiss-herb", PatchType.HERB, WEISS_QUEST)));
		status("weiss-herb", PatchCondition.HARVESTABLE);

		assertTrue(patchIds(build(stops, settings(EnumSet.of(PatchType.TREE)).withIncludeProtected(true))).isEmpty());
	}

	@Test
	public void unprotectedForThisAccountUsesRegularSeed()
	{
		List<Stop> stops = List.of(stop("weiss", 1, patch("weiss-herb", PatchType.HERB, WEISS_QUEST)));
		status("weiss-herb", PatchCondition.EMPTY);
		account = AccountSnapshot.builder().bankKnown(true).level(Skill.FARMING, 75).item(RANARR, 1).item(5297, 1).build();
		SeedPrefs prefs = new SeedPrefs(Map.of(PatchType.HERB, RANARR), Map.of(PatchType.HERB, 5297));

		RunPlan plan = RunBuilder.build(stops, statuses, settings(EnumSet.of(PatchType.HERB)), prefs, Optional.empty(), account, NOW);

		assertEquals(Integer.valueOf(5297), plan.getStops().get(0).getPatches().get(0).getSeedItemId());
		account = AccountSnapshot.builder().bankKnown(true).level(Skill.FARMING, 75).item(RANARR, 1).item(5297, 1).questDone(Quest.MAKING_FRIENDS_WITH_MY_ARM).build();
		plan = RunBuilder.build(stops, statuses, settings(EnumSet.of(PatchType.HERB)), prefs, Optional.empty(), account, NOW);
		assertEquals(Integer.valueOf(RANARR), plan.getStops().get(0).getPatches().get(0).getSeedItemId());
	}

	@Test
	public void excludedPatchDropped()
	{
		List<Stop> stops = List.of(stop("a", 1, patch("h1", PatchType.HERB, null), patch("h2", PatchType.HERB, null)));
		status("h1", PatchCondition.HARVESTABLE);
		status("h2", PatchCondition.HARVESTABLE);

		assertEquals(List.of("h2"), patchIds(build(stops, settings(EnumSet.of(PatchType.HERB)).withExcludedPatches(Set.of("h1")))));
	}

	@Test
	public void ordersByRouteOrderOverride()
	{
		List<Stop> stops = List.of(stop("a", 1, patch("ha", PatchType.HERB, null)), stop("b", 2, patch("hb", PatchType.HERB, null)), stop("c", 3, patch("hc", PatchType.HERB, null)));
		status("ha", PatchCondition.HARVESTABLE);
		status("hb", PatchCondition.HARVESTABLE);
		status("hc", PatchCondition.HARVESTABLE);

		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.HERB)).withRouteOrder(List.of("c", "a")));

		assertEquals(List.of("hc", "ha", "hb"), patchIds(plan));
	}

	@Test
	public void arrivalFallsBackToSecondMethod()
	{
		ArrivalMethod missingTab = new ArrivalMethod("tab", "Tablet", ArrivalKind.ITEM, List.of(999), Map.of(), List.of(), null);
		ArrivalMethod ownedTab = new ArrivalMethod("tab2", "Tablet 2", ArrivalKind.ITEM, List.of(TAB), Map.of(), List.of(), null);
		account = account.toBuilder().item(TAB, 3).build();
		List<Stop> stops = List.of(stop("a", 1, List.of(patch("h", PatchType.HERB, null)), List.of(missingTab, ownedTab), List.of()));
		status("h", PatchCondition.HARVESTABLE);

		PlannedStop s = build(stops, settings(EnumSet.of(PatchType.HERB))).getStops().get(0);

		assertEquals("tab2", s.getArrival().getId());
		assertEquals(Availability.USABLE, s.getAvailability());
	}

	@Test
	public void unusableArrivalReportsFirstNonLocked()
	{
		ArrivalMethod locked = new ArrivalMethod("locked", "Locked", ArrivalKind.SPELL, List.of(), Map.of(563, 1), List.of(WEISS_QUEST), null);
		ArrivalMethod missingTab = new ArrivalMethod("tab", "Tablet", ArrivalKind.ITEM, List.of(999), Map.of(), List.of(), null);
		List<Stop> stops = List.of(stop("a", 1, List.of(patch("h", PatchType.HERB, null)), List.of(locked, missingTab), List.of()));
		status("h", PatchCondition.HARVESTABLE);

		PlannedStop s = build(stops, settings(EnumSet.of(PatchType.HERB))).getStops().get(0);

		assertEquals("tab", s.getArrival().getId());
		assertEquals(Availability.MISSING_ITEM, s.getAvailability());
	}

	@Test
	public void walkArrivalNeedsThePreviousStop()
	{
		ArrivalMethod walk = new ArrivalMethod("walk", "Walk", ArrivalKind.WALK, List.of(), Map.of(), List.of(), "a");
		ArrivalMethod missingTab = new ArrivalMethod("tab", "Tablet", ArrivalKind.ITEM, List.of(999), Map.of(), List.of(), null);
		List<Stop> stops = List.of(stop("a", 1, patch("ha", PatchType.HERB, null)),
			stop("b", 2, List.of(patch("hb", PatchType.HERB, null)), List.of(walk, missingTab), List.of()));
		status("ha", PatchCondition.HARVESTABLE);
		status("hb", PatchCondition.HARVESTABLE);

		assertEquals("walk", build(stops, settings(EnumSet.of(PatchType.HERB))).getStops().get(1).getArrival().getId());

		RunPlan withoutA = build(stops, settings(EnumSet.of(PatchType.HERB)).withExcludedPatches(Set.of("ha")));
		assertEquals("tab", withoutA.getStops().get(0).getArrival().getId());
	}

	@Test
	public void sharesSeedStockAcrossStops()
	{
		account = AccountSnapshot.builder().bankKnown(true).level(Skill.FARMING, 75).item(RANARR, 1).build();
		List<Stop> stops = List.of(stop("a", 1, patch("ha", PatchType.HERB, null)), stop("b", 2, patch("hb", PatchType.HERB, null)));
		status("ha", PatchCondition.EMPTY);
		status("hb", PatchCondition.EMPTY);

		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.HERB)));

		assertEquals(List.of("ha"), patchIds(plan));
		assertEquals(1, plan.getShortfalls().size());
		assertEquals(1, plan.patchCount());
	}

	@Test
	public void emptyStatusesMeansEverythingNotSeen()
	{
		List<Stop> stops = new ArrayList<>(List.of(stop("a", 1, patch("ha", PatchType.HERB, null))));
		RunPlan plan = build(stops, settings(EnumSet.of(PatchType.HERB)));
		assertTrue(plan.getStops().isEmpty());
		assertEquals(1, plan.getNotSeen().size());
	}
}
