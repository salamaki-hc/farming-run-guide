package com.salamaki.guidedfarmruns.bank;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntPredicate;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FarmRunBankTabTest
{
	private static final int SPADE = 952;
	private static final int SPADE_PLACEHOLDER = 14000;
	private static final int[] PLAYER_LAYOUT = {1, 2, 3};

	private final FakeStore store = new FakeStore();
	private final FarmRunBankTab tab =
		new FarmRunBankTab(() -> Optional.of(store), id -> id == SPADE_PLACEHOLDER ? SPADE : id);

	@Test
	public void playersOwnFarmRunTagSurvivesARun()
	{
		IntPredicate playerItems = id -> id == 1;
		store.tags.put("farm run", playerItems);
		store.layouts.put("farm run", PLAYER_LAYOUT);

		tab.open(new int[]{SPADE}, Set.of(SPADE));
		assertEquals(playerItems, store.tags.get("farm run"));
		assertArrayEquals(PLAYER_LAYOUT, store.layouts.get("farm run"));

		tab.close();
		assertEquals(Map.of("farm run", playerItems), store.tags);
		assertEquals(Map.of("farm run", PLAYER_LAYOUT), store.layouts);
	}

	@Test
	public void opensOurTagWithItsItemsAndLayout()
	{
		int[] layout = {SPADE, -1};

		assertTrue(tab.open(layout, Set.of(SPADE)));

		assertTrue(tab.isOpen());
		assertArrayEquals(layout, store.layouts.get(FarmRunBankTab.TAG));
		assertTrue(store.tags.get(FarmRunBankTab.TAG).test(SPADE_PLACEHOLDER));
		assertFalse(store.tags.get(FarmRunBankTab.TAG).test(1));
	}

	@Test
	public void closingLeavesAnotherOpenTagOpen()
	{
		tab.open(new int[]{SPADE}, Set.of(SPADE));
		store.active = "players tag";

		tab.close();

		assertEquals("players tag", store.active);
		assertTrue(store.tags.isEmpty());
		assertTrue(store.layouts.isEmpty());
	}

	@Test
	public void doesNothingWithoutBankTags()
	{
		FarmRunBankTab off = new FarmRunBankTab(Optional::empty, id -> id);

		assertFalse(off.bankTagsEnabled());
		assertFalse(off.open(new int[]{SPADE}, Set.of(SPADE)));
		assertFalse(off.isOpen());
		off.close();
	}

	private static final class FakeStore implements BankTagStore
	{
		private final Map<String, IntPredicate> tags = new HashMap<>();
		private final Map<String, int[]> layouts = new HashMap<>();
		private String active;

		@Override
		public void register(String tag, IntPredicate items)
		{
			tags.put(tag, items);
		}

		@Override
		public void unregister(String tag)
		{
			tags.remove(tag);
		}

		@Override
		public void saveLayout(String tag, int[] layout)
		{
			layouts.put(tag, layout);
		}

		@Override
		public void removeLayout(String tag)
		{
			layouts.remove(tag);
		}

		@Override
		public void open(String tag)
		{
			active = tag;
		}

		@Override
		public boolean isOpen(String tag)
		{
			return tag.equals(active);
		}

		@Override
		public void close()
		{
			active = null;
		}
	}
}
