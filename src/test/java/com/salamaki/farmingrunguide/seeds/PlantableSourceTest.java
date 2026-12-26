package com.salamaki.farmingrunguide.seeds;

import java.util.Optional;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class PlantableSourceTest
{
	@Test
	public void parsesIds()
	{
		PlantableSource source = new PlantableSource((group, key) ->
			"seedvaultkeeper".equals(group) && "plantable".equals(key) ? "5288,5290" : null);
		assertEquals(Optional.of(Set.of(5288, 5290)), source.read());
	}

	@Test
	public void emptyValueIsEmptySet()
	{
		assertEquals(Optional.of(Set.of()), new PlantableSource((g, k) -> "plantable".equals(k) ? "" : null).read());
	}

	@Test
	public void absentKeyIsEmpty()
	{
		assertEquals(Optional.empty(), new PlantableSource((g, k) -> null).read());
	}

	@Test
	public void seedsSeedVaultKeeperDoesNotTrackStayPlantable()
	{
		int ranarr = 5295;
		int irit = 5297;
		int barley = 5305;
		int hammerstone = 5307;
		PlantableSource source = new PlantableSource((g, k) ->
			"plantable".equals(k) ? String.valueOf(ranarr) : "tracked".equals(k) ? ranarr + "," + irit : null);

		Set<Integer> plantable = source.read().orElseThrow();

		assertTrue(plantable.contains(ranarr));
		// Tracked and not plantable: held back for contracts.
		assertFalse(plantable.contains(irit));
		// Never tracked: not Seed Vault Keeper's to hold back.
		assertTrue(plantable.contains(barley));
		assertTrue(plantable.contains(hammerstone));
	}

	@Test
	public void withoutTrackedKeyOnlyPlantableSeedsCount()
	{
		PlantableSource source = new PlantableSource((g, k) -> "plantable".equals(k) ? "5295" : null);

		assertEquals(Optional.of(Set.of(5295)), source.read());
	}

	@Test
	public void badEntriesAreSkipped()
	{
		assertEquals(Optional.of(Set.of(5288)), new PlantableSource((g, k) -> "plantable".equals(k) ? "5288,x," : null).read());
	}
}
