package com.salamaki.guidedfarmruns.bank;

import java.util.function.IntPredicate;

/** The changes {@link FarmRunBankTab} makes to bank tags and layouts, each for one named tag. */
interface BankTagStore
{
	/** Shows matching items under the tag, in memory only. Tags saved on items are left alone. */
	void register(String tag, IntPredicate items);

	void unregister(String tag);

	void saveLayout(String tag, int[] layout);

	void removeLayout(String tag);

	void open(String tag);

	boolean isOpen(String tag);

	void close();
}
