package com.salamaki.farmingrunguide.items;

import java.util.List;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ItemResolverTest
{
	// Dueling ring charges 2552 (8), 2554 (7), 2556 (6) share a variant key; so do tomes 20714/20716.
	private static final IntUnaryOperator KEY = id -> id >= 2552 && id <= 2566 ? 2552 : id == 20716 ? 20714 : id;

	@Test
	public void keepsAnItemYouHave()
	{
		assertEquals(List.of(2552, 20714), ItemResolver.resolve(List.of(2552, 20714), Set.of(2552, 2554, 20714, 20716), KEY));
	}

	@Test
	public void swapsInOneVariantWhenThePlannedOneIsMissing()
	{
		assertEquals(List.of(2554), ItemResolver.resolve(List.of(2552), Set.of(2556, 2554), KEY));
	}

	@Test
	public void keepsThePlannedItemWhenNoVariantIsOwned()
	{
		assertEquals(List.of(2552, 995), ItemResolver.resolve(List.of(2552, 995), Set.of(995), KEY));
	}
}
