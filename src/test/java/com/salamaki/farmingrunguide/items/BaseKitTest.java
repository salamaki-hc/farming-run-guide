package com.salamaki.farmingrunguide.items;

import java.util.List;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class BaseKitTest
{
	@Test
	public void roundTrip()
	{
		BaseKit kit = new BaseKit(List.of(13646, 21345, 1381), List.of(12791, 7409, 952, 995));
		assertEquals(kit, BaseKit.decode(kit.encode()));
	}

	@Test
	public void emptyRoundTrip()
	{
		BaseKit kit = new BaseKit(List.of(), List.of());
		assertEquals(kit, BaseKit.decode(kit.encode()));
	}

	@Test
	public void badInputIsEmptyKit()
	{
		BaseKit empty = new BaseKit(List.of(), List.of());
		assertEquals(empty, BaseKit.decode(null));
		assertEquals(empty, BaseKit.decode("nonsense"));
		assertEquals(empty, BaseKit.decode("1,x|2"));
	}
}
