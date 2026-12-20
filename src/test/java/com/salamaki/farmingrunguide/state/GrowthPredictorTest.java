package com.salamaki.farmingrunguide.state;

import com.salamaki.farmingrunguide.model.PatchType;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class GrowthPredictorTest
{
	/** A multiple of 20 minutes, so herb ticks line up with it. */
	private static final long T = 1_700_000_400L;
	private static final GrowthPredictor.TickOffset NO_OFFSET = new GrowthPredictor.TickOffset(null, null);

	@Test
	public void herbPlantedTwentyMinutesAgoReadyInSixty()
	{
		PatchStatus s = GrowthPredictor.predict(PatchType.HERB, 4, T, T + 1200, NO_OFFSET);
		assertEquals(PatchCondition.GROWING, s.getCondition());
		assertEquals(T + 4800, s.getReadyAtEpochSec());
	}

	@Test
	public void growingPastDoneIsHarvestable()
	{
		PatchStatus s = GrowthPredictor.predict(PatchType.HERB, 4, T, T + 6000, NO_OFFSET);
		assertEquals(PatchCondition.HARVESTABLE, s.getCondition());
		assertEquals(0, s.getReadyAtEpochSec());
	}

	@Test
	public void fullyGrownStaysHarvestable()
	{
		assertEquals(PatchCondition.HARVESTABLE, GrowthPredictor.predict(PatchType.HERB, 8, T, T + 99_999, NO_OFFSET).getCondition());
	}

	@Test
	public void diseasedIsNotPredictedForward()
	{
		assertEquals(PatchCondition.DISEASED, GrowthPredictor.predict(PatchType.CALQUAT, 19, T, T + 99_999, NO_OFFSET).getCondition());
	}

	@Test
	public void emptyStaysEmpty()
	{
		assertEquals(PatchCondition.EMPTY, GrowthPredictor.predict(PatchType.HERB, 3, T, T + 99_999, NO_OFFSET).getCondition());
	}

	@Test
	public void tickOffsetShiftsReadyTime()
	{
		PatchStatus s = GrowthPredictor.predict(PatchType.HERB, 4, T, T + 1200, new GrowthPredictor.TickOffset(5, 40));
		assertEquals(T + 4500, s.getReadyAtEpochSec());
	}
}
