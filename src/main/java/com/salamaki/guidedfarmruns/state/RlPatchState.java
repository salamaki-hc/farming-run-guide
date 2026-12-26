package com.salamaki.guidedfarmruns.state;

import lombok.Value;

@Value
class RlPatchState
{
	RlProduce produce;
	RlCropState cropState;
	int stage;
}
