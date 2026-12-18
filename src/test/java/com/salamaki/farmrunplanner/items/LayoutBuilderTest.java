package com.salamaki.farmrunplanner.items;

import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class LayoutBuilderTest
{
	@Test
	public void sectionsStartOnNewRows()
	{
		ItemPlan p = new ItemPlan(List.of(1, 2, 3, 4, 5, 6), List.of(11, 12, 13, 14),
			List.of(new ItemLine(21, 1, false)), List.of(new ItemLine(31, 6, true), new ItemLine(32, 1, false)));

		int[] layout = LayoutBuilder.layout(p);

		int[] expected = new int[32];
		Arrays.fill(expected, -1);
		for (int i = 0; i < 6; i++)
		{
			expected[i] = i + 1;
		}
		for (int i = 0; i < 4; i++)
		{
			expected[8 + i] = 11 + i;
		}
		expected[16] = 21;
		expected[24] = 31;
		expected[25] = 32;
		assertEquals(Arrays.toString(expected), Arrays.toString(layout));
	}

	@Test
	public void emptySectionsTakeNoRow()
	{
		ItemPlan p = new ItemPlan(List.of(), List.of(11), List.of(), List.of(new ItemLine(31, 6, true)));

		assertEquals("[11, -1, -1, -1, -1, -1, -1, -1, 31, -1, -1, -1, -1, -1, -1, -1]", Arrays.toString(LayoutBuilder.layout(p)));
	}

	@Test
	public void longSectionWrapsRows()
	{
		ItemPlan p = new ItemPlan(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9), List.of(), List.of(), List.of());

		int[] layout = LayoutBuilder.layout(p);

		assertEquals(16, layout.length);
		assertEquals(9, layout[8]);
		assertEquals(-1, layout[9]);
	}

	@Test
	public void zigZagWornInFirstBlockInventoryFromRowThree()
	{
		ItemPlan p = new ItemPlan(List.of(1, 2, 3), List.of(11, 12),
			List.of(new ItemLine(21, 1, false)), List.of(new ItemLine(31, 6, true)));

		int[] layout = LayoutBuilder.layout(p, LayoutStyle.ZIGZAG);

		assertEquals(32, layout.length);
		assertEquals(1, layout[0]);
		assertEquals(2, layout[8]);
		assertEquals(3, layout[1]);
		assertEquals(11, layout[16]);
		assertEquals(12, layout[24]);
		assertEquals(21, layout[17]);
		assertEquals(31, layout[25]);
		assertEquals(32 - 7, java.util.Arrays.stream(layout).filter(i -> i == -1).count());
	}

	@Test
	public void zigZagCarriesIntoTheNextBlock()
	{
		List<Integer> inv = new java.util.ArrayList<>();
		for (int i = 0; i < 17; i++)
		{
			inv.add(100 + i);
		}
		ItemPlan p = new ItemPlan(List.of(), inv, List.of(), List.of());

		int[] layout = LayoutBuilder.layout(p, LayoutStyle.ZIGZAG);

		assertEquals(32, layout.length);
		assertEquals(100, layout[0]);
		assertEquals(101, layout[8]);
		assertEquals(114, layout[7]);
		assertEquals(115, layout[15]);
		assertEquals(116, layout[16]);
	}

	@Test
	public void rowsStyleIsTheSectionLayout()
	{
		ItemPlan p = new ItemPlan(List.of(1, 2), List.of(11), List.of(), List.of());

		assertArrayEquals(LayoutBuilder.layout(p), LayoutBuilder.layout(p, LayoutStyle.ROWS));
	}

	@Test
	public void itemsInOrder()
	{
		ItemPlan p = new ItemPlan(List.of(1), List.of(2), List.of(new ItemLine(3, 1, false)), List.of(new ItemLine(4, 1, false)));
		assertEquals(List.of(1, 2, 3, 4), LayoutBuilder.itemsInOrder(p));
	}
}
