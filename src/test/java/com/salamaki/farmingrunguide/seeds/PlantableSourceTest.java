package com.salamaki.farmingrunguide.seeds;

import java.util.Optional;
import java.util.Set;
import static org.junit.Assert.assertEquals;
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
		assertEquals(Optional.of(Set.of()), new PlantableSource((g, k) -> "").read());
	}

	@Test
	public void absentKeyIsEmpty()
	{
		assertEquals(Optional.empty(), new PlantableSource((g, k) -> null).read());
	}

	@Test
	public void badEntriesAreSkipped()
	{
		assertEquals(Optional.of(Set.of(5288)), new PlantableSource((g, k) -> "5288,x,").read());
	}
}
