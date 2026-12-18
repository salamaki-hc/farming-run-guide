package com.salamaki.farmrunplanner.state;

import lombok.Value;

@Value
class RlPatchState
{
	RlProduce produce;
	RlCropState cropState;
	int stage;
}
