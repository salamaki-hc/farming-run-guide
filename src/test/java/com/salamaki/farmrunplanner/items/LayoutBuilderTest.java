package com.salamaki.farmrunplanner.items;

import java.util.Arrays;
import java.util.List;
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
	public void itemsInOrder()
	{
		ItemPlan p = new ItemPlan(List.of(1), List.of(2), List.of(new ItemLine(3, 1, false)), List.of(new ItemLine(4, 1, false)));
		assertEquals(List.of(1, 2, 3, 4), LayoutBuilder.itemsInOrder(p));
	}
}
