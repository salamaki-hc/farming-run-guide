package com.salamaki.farmingrunguide.seeds;

import com.salamaki.farmingrunguide.account.AccountSnapshot;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.model.Requirement;
import com.salamaki.farmingrunguide.model.RequirementKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.Skill;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class SeedChooserTest
{
	private static final int RANARR = 5295;
	private static final int IRIT = 5297;
	private static final int SNAPE_GRASS = 22879;
	private static final int WATERMELON = 5321;
	private static final int MAGIC_SAPLING = 5374;
	private static final int PALM = 5502;
	private static final int PINEAPPLE = 5500;
	private static final int DRAGONFRUIT = 22866;
	private static final Requirement KOUREND = new Requirement(RequirementKind.DIARY, "KOUREND_EASY", 0);

	private static int next;

	private static Patch patch(PatchType type, boolean protectedPatch)
	{
		next++;
		return new Patch("p" + next, "Patch " + next, type, 1, next, null, protectedPatch ? KOUREND : null);
	}

	private static List<Patch> patches(PatchType type, boolean protectedPatch, int n)
	{
		List<Patch> list = new ArrayList<>();
		for (int i = 0; i < n; i++)
		{
			list.add(patch(type, protectedPatch));
		}
		return list;
	}

	private static AccountSnapshot.AccountSnapshotBuilder account()
	{
		return AccountSnapshot.builder().bankKnown(true).level(Skill.FARMING, 75);
	}

	private static final SeedPrefs NO_PREFS = new SeedPrefs(Map.of(), Map.of());

	@Test
	public void protectedGetsRanarrRegularGetsIrit()
	{
		List<Patch> prot = patches(PatchType.HERB, true, 1);
		List<Patch> reg = patches(PatchType.HERB, false, 3);
		List<Patch> all = new ArrayList<>(reg);
		all.addAll(prot);
		SeedPrefs prefs = new SeedPrefs(Map.of(PatchType.HERB, RANARR), Map.of(PatchType.HERB, IRIT));

		SeedAssignment a = SeedChooser.assign(all, prefs, Optional.empty(), account().item(RANARR, 5).item(IRIT, 5).build());

		assertEquals(Integer.valueOf(RANARR), a.getSeedByPatchId().get(prot.get(0).getId()));
		for (Patch p : reg)
		{
			assertEquals(Integer.valueOf(IRIT), a.getSeedByPatchId().get(p.getId()));
		}
		assertTrue(a.getShortfalls().isEmpty());
	}

	@Test
	public void protectedPatchesFillFirstFromSharedStock()
	{
		List<Patch> reg = patches(PatchType.HERB, false, 1);
		List<Patch> prot = patches(PatchType.HERB, true, 1);
		List<Patch> all = new ArrayList<>(reg);
		all.addAll(prot);

		SeedAssignment a = SeedChooser.assign(all, NO_PREFS, Optional.empty(), account().item(RANARR, 1).build());

		assertEquals(Integer.valueOf(RANARR), a.getSeedByPatchId().get(prot.get(0).getId()));
		assertFalse(a.getSeedByPatchId().containsKey(reg.get(0).getId()));
	}

	@Test
	public void hopsCountSeedsPerSeedNotPerType()
	{
		int jute = 5306;
		int wildblood = 5311;
		List<Patch> hops = patches(PatchType.HOPS, false, 2);
		SeedPrefs prefs = new SeedPrefs(Map.of(), Map.of(PatchType.HOPS, jute));

		SeedAssignment a = SeedChooser.assign(hops, prefs, Optional.empty(), account().item(jute, 5).item(wildblood, 4).build());

		// Jute takes 3, so 5 covers one patch; the other falls back to wildblood, which takes 4.
		assertEquals(Integer.valueOf(jute), a.getSeedByPatchId().get(hops.get(0).getId()));
		assertEquals(Integer.valueOf(wildblood), a.getSeedByPatchId().get(hops.get(1).getId()));
		assertEquals(Map.of(jute, 3, wildblood, 4), a.seedsNeeded(hops));
		assertEquals(List.of(new Shortfall(jute, 6, 5)), a.getShortfalls());
	}

	@Test
	public void allotmentTakesThreeSeeds()
	{
		List<Patch> allots = patches(PatchType.ALLOTMENT, false, 2);

		SeedAssignment a = SeedChooser.assign(allots, NO_PREFS, Optional.empty(), account().item(SNAPE_GRASS, 7).build());

		assertEquals(2, a.getSeedByPatchId().size());
		assertEquals(Map.of(SNAPE_GRASS, 6), a.seedsNeeded(allots));
	}

	@Test
	public void noShortfallsWhileBankUnknown()
	{
		List<Patch> allots = patches(PatchType.ALLOTMENT, false, 2);

		SeedAssignment a = SeedChooser.assign(allots, NO_PREFS, Optional.empty(), account().bankKnown(false).item(SNAPE_GRASS, 5).build());

		assertEquals(1, a.getSeedByPatchId().size());
		assertTrue(a.getShortfalls().isEmpty());
	}

	@Test
	public void allotmentWithTwoSeedsLeftIsNotPlanted()
	{
		List<Patch> allots = patches(PatchType.ALLOTMENT, false, 2);

		SeedAssignment a = SeedChooser.assign(allots, NO_PREFS, Optional.empty(), account().item(SNAPE_GRASS, 5).build());

		assertEquals(1, a.getSeedByPatchId().size());
		assertEquals(List.of(new Shortfall(SNAPE_GRASS, 6, 5)), a.getShortfalls());
	}

	@Test
	public void shortfallFallsBackToNextCandidate()
	{
		List<Patch> prot = patches(PatchType.HERB, true, 4);
		SeedPrefs prefs = new SeedPrefs(Map.of(PatchType.HERB, RANARR), Map.of());

		SeedAssignment a = SeedChooser.assign(prot, prefs, Optional.empty(), account().item(RANARR, 2).item(IRIT, 4).build());

		List<Integer> seeds = prot.stream().map(p -> a.getSeedByPatchId().get(p.getId())).collect(Collectors.toList());
		assertEquals(List.of(RANARR, RANARR, IRIT, IRIT), seeds);
		assertEquals(List.of(new Shortfall(RANARR, 4, 2)), a.getShortfalls());
	}

	@Test
	public void defaultChoiceIsHighestLevelCandidate()
	{
		List<Patch> herbs = patches(PatchType.HERB, false, 1);

		SeedAssignment a = SeedChooser.assign(herbs, NO_PREFS, Optional.empty(), account().item(RANARR, 1).item(IRIT, 1).build());

		assertEquals(Integer.valueOf(IRIT), a.getSeedByPatchId().get(herbs.get(0).getId()));
	}

	@Test
	public void noSeedLeavesPatchUnassigned()
	{
		List<Patch> herbs = patches(PatchType.HERB, false, 1);

		SeedAssignment a = SeedChooser.assign(herbs, NO_PREFS, Optional.empty(), account().build());

		assertTrue(a.getSeedByPatchId().isEmpty());
		assertTrue(a.getShortfalls().isEmpty());
	}

	@Test
	public void aboveLevelExcluded()
	{
		AccountSnapshot acc = account().item(MAGIC_SAPLING, 1).item(DRAGONFRUIT, 1).item(PALM, 1).build();

		assertEquals(List.of(MAGIC_SAPLING), ids(SeedChooser.candidates(PatchType.TREE, Optional.empty(), acc)));
		assertEquals(List.of(PALM), ids(SeedChooser.candidates(PatchType.FRUIT_TREE, Optional.empty(), acc)));
	}

	@Test
	public void notPlantableExcluded()
	{
		AccountSnapshot acc = account().item(PALM, 1).item(PINEAPPLE, 3).build();

		assertEquals(List.of(PINEAPPLE), ids(SeedChooser.candidates(PatchType.FRUIT_TREE, Optional.of(Set.of(PINEAPPLE, PINEAPPLE + 1000)), acc)));
	}

	@Test
	public void missingPlantableKeyAllowsAllBankSeeds()
	{
		AccountSnapshot acc = account().item(PALM, 1).item(PINEAPPLE, 3).build();

		assertEquals(List.of(PALM, PINEAPPLE), ids(SeedChooser.candidates(PatchType.FRUIT_TREE, Optional.empty(), acc)));
	}

	@Test
	public void candidatesRequireStock()
	{
		AccountSnapshot acc = account().item(WATERMELON, 0).build();

		assertTrue(SeedChooser.candidates(PatchType.ALLOTMENT, Optional.empty(), acc).isEmpty());
	}

	private static List<Integer> ids(List<Seed> seeds)
	{
		return seeds.stream().map(Seed::getItemId).collect(Collectors.toList());
	}
}
