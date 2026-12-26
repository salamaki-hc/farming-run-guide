package com.salamaki.farmingrunguide.model;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PatchTypeTest
{
	@Test
	public void allotmentTakesThreeSeeds()
	{
		assertEquals(3, PatchType.ALLOTMENT.seedsPerPatch());
		assertEquals(1, PatchType.HERB.seedsPerPatch());
		assertEquals(1, PatchType.CALQUAT.seedsPerPatch());
		assertEquals(4, PatchType.HOPS.seedsPerPatch());
	}
}
