package com.salamaki.farmingrunguide.items;

import com.salamaki.farmingrunguide.account.AccountSnapshot;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ItemPlanTest
{
	static final int SNAPE = 22879;
	static final int PINEAPPLE = 5500;
	static final int RANARR = 5295;
	static final int CAMELOT_TAB = 8010;
	static final int ECTOPHIAL = 4251;
	static final int SKILLS_4 = 11105;
	static final int SKILLS_6 = 11968;
	static final ArrivalMethod SPELL = new ArrivalMethod("spell", "Spell", ArrivalKind.SPELL, List.of(), Map.of(563, 1), List.of(), null);
	static final ArrivalMethod ECTO = item("ecto", ECTOPHIAL);
	static final ArrivalMethod CAMELOT = item("camelot", CAMELOT_TAB);
	static final BaseKit NO_KIT = new BaseKit(List.of(), List.of());
	static final AccountSnapshot ACCOUNT = AccountSnapshot.builder().bankKnown(true).build();

	static ArrivalMethod item(String id, Integer... ids)
	{
		return new ArrivalMethod(id, id, ArrivalKind.ITEM, List.of(ids), Map.of(), List.of(), null);
	}

	static PlannedPatch planted(PatchType type, Integer seed)
	{
		Patch p = new Patch(type + "-" + seed + "-" + System.nanoTime(), "p", type, 1, 1, null, null);
		return new PlannedPatch(p, new PatchStatus(PatchCondition.EMPTY, 0), seed, false, false);
	}

	static PlannedStop stop(ArrivalMethod arrival, PlannedPatch... patches)
	{
		Stop s = new Stop("s" + System.nanoTime(), "Stop", 1, null, List.of(), List.of(), List.of());
		return new PlannedStop(s, arrival, Availability.USABLE, List.of(patches));
	}

	static RunPlan plan(PlannedStop... stops)
	{
		return new RunPlan(List.of(stops), List.of(), List.of());
	}

	@Test
	public void seedsInFirstUseOrderAndStacked()
	{
		RunPlan plan = plan(
			stop(CAMELOT, planted(PatchType.ALLOTMENT, SNAPE), planted(PatchType.FRUIT_TREE, PINEAPPLE)),
			stop(SPELL, planted(PatchType.ALLOTMENT, SNAPE)));

		ItemPlan items = ItemPlan.of(plan, NO_KIT, ACCOUNT);

		assertEquals(List.of(new ItemLine(SNAPE, 6, true), new ItemLine(PINEAPPLE, 1, false)), items.getSeeds());
	}

	@Test
	public void hopSeedsStackWithTheirOwnCount()
	{
		int barley = 5305;
		int flax = 31541;
		RunPlan plan = plan(stop(SPELL, planted(PatchType.HOPS, barley), planted(PatchType.HOPS, flax)),
			stop(SPELL, planted(PatchType.HOPS, barley)));

		ItemPlan items = ItemPlan.of(plan, NO_KIT, ACCOUNT);

		assertEquals(List.of(new ItemLine(barley, 8, true), new ItemLine(flax, 3, true)), items.getSeeds());
	}

	@Test
	public void saplingsGetOneSlotAtEachUse()
	{
		int calquat = 5503;
		RunPlan plan = plan(
			stop(CAMELOT, planted(PatchType.HERB, RANARR), planted(PatchType.FRUIT_TREE, PINEAPPLE)),
			stop(SPELL, planted(PatchType.HERB, RANARR), planted(PatchType.CALQUAT, calquat)),
			stop(SPELL, planted(PatchType.FRUIT_TREE, PINEAPPLE)));

		ItemPlan items = ItemPlan.of(plan, NO_KIT, ACCOUNT);

		assertEquals(List.of(new ItemLine(RANARR, 2, true), new ItemLine(PINEAPPLE, 1, false),
			new ItemLine(calquat, 1, false), new ItemLine(PINEAPPLE, 1, false)), items.getSeeds());
		assertEquals(5, items.inventorySlots()); // the Camelot tablet plus four seed slots
	}

	@Test
	public void harvestOnlyPatchNeedsNoSeed()
	{
		ItemPlan items = ItemPlan.of(plan(stop(SPELL, planted(PatchType.HERB, null))), NO_KIT, ACCOUNT);
		assertTrue(items.getSeeds().isEmpty());
	}

	@Test
	public void teleportsDedupedInRouteOrder()
	{
		RunPlan plan = plan(stop(ECTO, planted(PatchType.HERB, RANARR)), stop(CAMELOT, planted(PatchType.HERB, RANARR)),
			stop(ECTO, planted(PatchType.HERB, RANARR)), stop(CAMELOT, planted(PatchType.HERB, RANARR)));

		assertEquals(List.of(new ItemLine(ECTOPHIAL, 1, false), new ItemLine(CAMELOT_TAB, 2, true)), ItemPlan.of(plan, NO_KIT, ACCOUNT).getTeleports());
	}

	@Test
	public void spellAndMissingArrivalAddNoItem()
	{
		RunPlan plan = plan(stop(SPELL, planted(PatchType.HERB, RANARR)), stop(null, planted(PatchType.HERB, RANARR)));
		assertTrue(ItemPlan.of(plan, NO_KIT, ACCOUNT).getTeleports().isEmpty());
	}

	@Test
	public void kitItemNotRepeatedAsTeleport()
	{
		BaseKit kit = new BaseKit(List.of(), List.of(ECTOPHIAL));
		assertTrue(ItemPlan.of(plan(stop(ECTO, planted(PatchType.HERB, RANARR))), kit, ACCOUNT).getTeleports().isEmpty());
	}

	@Test
	public void wornKitItemNotRepeatedAsTeleport()
	{
		BaseKit kit = new BaseKit(List.of(13128), List.of());
		ArrivalMethod ring = item("ring", 13126, 13127, 13128);
		assertTrue(ItemPlan.of(plan(stop(ring, planted(PatchType.HERB, RANARR))), kit, ACCOUNT).getTeleports().isEmpty());
	}

	@Test
	public void chargedItemPicksTheOwnedVariant()
	{
		ArrivalMethod necklace = item("skills", SKILLS_6, SKILLS_4);
		AccountSnapshot owns4 = AccountSnapshot.builder().bankKnown(true).item(SKILLS_4, 1).build();

		assertEquals(SKILLS_4, ItemPlan.of(plan(stop(necklace, planted(PatchType.HERB, RANARR))), NO_KIT, owns4).getTeleports().get(0).getItemId());
		assertEquals(SKILLS_6, ItemPlan.of(plan(stop(necklace, planted(PatchType.HERB, RANARR))), NO_KIT, ACCOUNT).getTeleports().get(0).getItemId());
	}

	@Test
	public void inventorySlotsCountsKitTeleportsSeeds()
	{
		BaseKit kit = new BaseKit(List.of(1, 2, 3), List.of(12791, 7409, 952, 995));
		RunPlan plan = plan(stop(ECTO, planted(PatchType.ALLOTMENT, SNAPE), planted(PatchType.FRUIT_TREE, PINEAPPLE), planted(PatchType.FRUIT_TREE, PINEAPPLE)));

		ItemPlan items = ItemPlan.of(plan, kit, ACCOUNT);

		assertEquals(4 + 1 + 1 + 2, items.inventorySlots());
		assertTrue(items.fitsInventory());
	}

	@Test
	public void twentyNineSlotsDoesNotFit()
	{
		List<PlannedPatch> trees = new ArrayList<>();
		for (int i = 0; i < 25; i++)
		{
			trees.add(planted(PatchType.TREE, 5374));
		}
		BaseKit kit = new BaseKit(List.of(), List.of(12791, 7409, 952, 995));
		ItemPlan items = ItemPlan.of(plan(stop(SPELL, trees.toArray(new PlannedPatch[0]))), kit, ACCOUNT);

		assertEquals(29, items.inventorySlots());
		assertFalse(items.fitsInventory());
	}
}
