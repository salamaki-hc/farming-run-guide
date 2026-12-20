package com.salamaki.farmingrunguide.data;

import com.google.gson.Gson;
import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.model.RequirementKind;
import com.salamaki.farmingrunguide.model.Stop;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class StopDataLoaderTest
{
	private List<Stop> load()
	{
		InputStream in = getClass().getResourceAsStream("/stops-fixture.json");
		return StopDataLoader.load(new Gson(), in);
	}

	@Test
	public void loadsFixtureInRouteOrder()
	{
		List<Stop> stops = load();

		assertEquals(List.of("a", "b"), stops.stream().map(Stop::getId).collect(Collectors.toList()));
		Stop a = stops.get(0);
		assertEquals(2, a.getPatches().size());
		assertEquals(PatchType.HERB, a.getPatches().get(0).getType());
		assertEquals(PatchType.FRUIT_TREE, a.getPatches().get(1).getType());
		assertEquals("11062.4774", a.getPatches().get(0).timeTrackingKey());
		assertNull(a.getPatches().get(0).getProtectedBy());
		assertEquals(new WorldPoint(2813, 3463, 0), a.getPatches().get(0).getLocation());

		Stop b = stops.get(1);
		assertEquals(ArrivalKind.WALK, b.getArrivals().get(1).getKind());
		assertEquals("a", b.getArrivals().get(1).getWalkFromStopId());
	}

	@Test
	public void readsRequirementsRunesAndWalkLinks()
	{
		Stop a = load().get(0);

		assertEquals(RequirementKind.QUEST, a.getPatches().get(1).getProtectedBy().getKind());
		assertEquals("EADGARS_RUSE", a.getPatches().get(1).getProtectedBy().getKey());
		assertEquals(Integer.valueOf(5), a.getArrivals().get(0).getRunes().get(556));
		assertEquals(45, a.getArrivals().get(0).getRequirements().get(0).getAmount());
		assertEquals("b", a.getWalkLinks().get(0).getToStopId());
		assertEquals(25, a.getWalkLinks().get(0).getTiles());
	}

	@Test
	public void missingListsBecomeEmpty()
	{
		Stop b = load().get(1);

		assertEquals(List.of(), b.getArrivals().get(0).getRequirements());
		assertEquals(List.of(), b.getArrivals().get(1).getItemIds());
		assertEquals(0, b.getArrivals().get(1).getRunes().size());
	}
}
