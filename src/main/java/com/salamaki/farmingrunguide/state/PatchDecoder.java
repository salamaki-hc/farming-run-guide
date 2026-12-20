package com.salamaki.farmingrunguide.state;

import com.salamaki.farmingrunguide.model.PatchType;
import lombok.Value;

/** Reads a patch's farming varbit value. */
public final class PatchDecoder
{
	private PatchDecoder()
	{
	}

	@Value
	public static class Decoded
	{
		PatchCondition condition;
		int stage;
		int stages;
		/** Minutes per growth stage while GROWING; 0 otherwise. */
		int minutesPerStage;
	}

	public static Decoded decode(PatchType type, int varbitValue)
	{
		RlPatchState s = RlPatchDecoder.forVarbitValue(type, varbitValue);
		if (s == null)
		{
			return new Decoded(PatchCondition.UNKNOWN, 0, 0, 0);
		}
		RlProduce produce = s.getProduce();
		if (produce == RlProduce.WEEDS || produce == RlProduce.SCARECROW)
		{
			return new Decoded(PatchCondition.EMPTY, 0, 0, 0);
		}
		switch (s.getCropState())
		{
			case GROWING:
				return new Decoded(PatchCondition.GROWING, s.getStage(), produce.getStages(), produce.getTickrate());
			case HARVESTABLE:
			case FILLING:
				return new Decoded(PatchCondition.HARVESTABLE, s.getStage(), produce.getHarvestStages(), 0);
			case DISEASED:
				return new Decoded(PatchCondition.DISEASED, s.getStage(), produce.getStages(), 0);
			case DEAD:
				return new Decoded(PatchCondition.DEAD, s.getStage(), produce.getStages(), 0);
			default:
				return new Decoded(PatchCondition.EMPTY, 0, 0, 0);
		}
	}
}
