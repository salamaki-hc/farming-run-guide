/*
 * Ported from RuneLite's Time Tracking plugin (FarmingTracker.getTickTime and predictPatch).
 *
 * Copyright (c) 2018 Abex
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *     list of conditions and the following disclaimer.
 *  2. Redistributions in binary form must reproduce the above copyright notice,
 *     this list of conditions and the following disclaimer in the documentation
 *     and/or other materials provided with the distribution.
 *
 *  THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 *  ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 *  WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 *  DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 *  ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 *  (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 *  LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 *  ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 *  (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 *  SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.salamaki.farmingrunguide.state;

import com.salamaki.farmingrunguide.model.PatchType;
import lombok.Value;

/** Predicts a patch's state now from the varbit value Time Tracking saved and when it saved it. */
public final class GrowthPredictor
{
	private GrowthPredictor()
	{
	}

	/** Time Tracking's observed farming tick offset, in minutes; both null when unknown. */
	@Value
	public static class TickOffset
	{
		Integer offsetMins;
		Integer precisionMins;
	}

	public static PatchStatus predict(PatchType type, int varbitValue, long recordedAtSec, long nowSec, TickOffset offset)
	{
		PatchDecoder.Decoded d = PatchDecoder.decode(type, varbitValue);
		if (d.getCondition() != PatchCondition.GROWING)
		{
			return new PatchStatus(d.getCondition(), 0);
		}
		int rate = d.getMinutesPerStage();
		long tickTime = tickTime(rate, 0, recordedAtSec, offset);
		long done = tickTime(rate, d.getStages() - 1 - d.getStage(), tickTime, offset);
		if (done <= nowSec)
		{
			return new PatchStatus(PatchCondition.HARVESTABLE, 0);
		}
		return new PatchStatus(PatchCondition.GROWING, done);
	}

	static long tickTime(int tickRateMins, int ticks, long requestedTime, TickOffset offset)
	{
		long calculatedOffset = 0L;
		Integer precision = offset.getPrecisionMins();
		Integer mins = offset.getOffsetMins();
		if (precision != null && mins != null && (precision >= tickRateMins || precision >= 40))
		{
			calculatedOffset = (mins % tickRateMins) * 60L;
		}
		long now = requestedTime + calculatedOffset;
		long currentTick = now - (now % (tickRateMins * 60L));
		long goalTick = currentTick + (ticks * tickRateMins * 60L);
		return goalTick - calculatedOffset;
	}
}
