package com.salamaki.farmingrunguide.items;

import java.util.Set;

/** Teleport items used up on use (tablets). They stack, and a run needs one per use. Everything else is reusable. */
final class TeleportItems
{
	private static final Set<Integer> CONSUMABLE = Set.of(
		8007, 8008, 8009, 8010, 8011, // Varrock, Lumbridge, Falador, Camelot, Ardougne tablets
		11745, 11747, 12409, 19625, 28824 // Brimhaven, Trollheim, Tai Bwo Wannai, Harmony Island, Civitas tablets
	);

	private TeleportItems()
	{
	}

	static boolean isConsumable(int itemId)
	{
		return CONSUMABLE.contains(itemId);
	}
}
