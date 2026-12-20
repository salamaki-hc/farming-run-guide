package com.salamaki.farmingrunguide.account;

public enum Availability
{
	USABLE,
	MISSING_ITEM,
	MISSING_RUNES,
	/** A quest, diary or skill requirement is not met. */
	LOCKED,
	/** The bank has not been seen yet, so ownership can't be told. */
	BANK_UNKNOWN
}
