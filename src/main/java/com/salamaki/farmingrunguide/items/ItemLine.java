package com.salamaki.farmingrunguide.items;

import lombok.Value;

@Value
public class ItemLine
{
	int itemId;
	int quantity;
	/** Whether the quantity fits in one inventory slot. */
	boolean stacks;

	public int slots()
	{
		return stacks ? 1 : quantity;
	}
}
