package com.salamaki.farmingrunguide.state;

import com.salamaki.farmingrunguide.model.PatchType;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class PatchDecoderTest
{
	@Test
	public void herbSeedlingIsGrowingStageZero()
	{
		PatchDecoder.Decoded d = PatchDecoder.decode(PatchType.HERB, 4);
		assertEquals(PatchCondition.GROWING, d.getCondition());
		assertEquals(0, d.getStage());
		assertEquals(5, d.getStages());
		assertEquals(20, d.getMinutesPerStage());
	}

	@Test
	public void weedsAreEmpty()
	{
		assertEquals(PatchCondition.EMPTY, PatchDecoder.decode(PatchType.HERB, 3).getCondition());
		assertEquals(PatchCondition.EMPTY, PatchDecoder.decode(PatchType.HERB, 0).getCondition());
	}

	@Test
	public void grownHerbIsHarvestable()
	{
		assertEquals(PatchCondition.HARVESTABLE, PatchDecoder.decode(PatchType.HERB, 8).getCondition());
	}

	@Test
	public void diseasedAndDeadCalquat()
	{
		assertEquals(PatchCondition.DISEASED, PatchDecoder.decode(PatchType.CALQUAT, 19).getCondition());
		assertEquals(PatchCondition.DEAD, PatchDecoder.decode(PatchType.CALQUAT, 26).getCondition());
		assertEquals(PatchCondition.DISEASED, PatchDecoder.decode(PatchType.HERB, 128).getCondition());
	}

	@Test
	public void calquatCheckHealthIsLastGrowingStage()
	{
		PatchDecoder.Decoded d = PatchDecoder.decode(PatchType.CALQUAT, 34);
		assertEquals(PatchCondition.GROWING, d.getCondition());
		assertEquals(d.getStages() - 1, d.getStage());
	}

	@Test
	public void hopsDecode()
	{
		PatchDecoder.Decoded seedling = PatchDecoder.decode(PatchType.HOPS, 4);
		assertEquals(PatchCondition.GROWING, seedling.getCondition());
		assertEquals(0, seedling.getStage());
		assertEquals(10, seedling.getMinutesPerStage());
		assertEquals(PatchCondition.HARVESTABLE, PatchDecoder.decode(PatchType.HOPS, 8).getCondition());
		assertEquals(PatchCondition.DISEASED, PatchDecoder.decode(PatchType.HOPS, 11).getCondition());
		assertEquals(PatchCondition.EMPTY, PatchDecoder.decode(PatchType.HOPS, 3).getCondition());
	}

	@Test
	public void everyValueOfEveryTypeDecodesInRange()
	{
		for (PatchType type : PatchType.values())
		{
			for (int value = 0; value < 256; value++)
			{
				PatchDecoder.Decoded d = PatchDecoder.decode(type, value);
				String at = type + "[" + value + "]";
				assertNotNull(at, d.getCondition());
				assertTrue(at + " stage", d.getStage() >= 0);
				if (d.getCondition() == PatchCondition.GROWING)
				{
					assertTrue(at + " stage bound", d.getStage() < d.getStages());
					assertTrue(at + " rate", d.getMinutesPerStage() > 0);
				}
			}
		}
	}
}
