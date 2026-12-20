package com.salamaki.farmingrunguide.seeds;

import com.salamaki.farmingrunguide.model.PatchType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Every seed or sapling the planner can plant, with its Farming level. */
public final class SeedCatalog
{
	private static final Map<PatchType, List<Seed>> BY_TYPE = new EnumMap<>(PatchType.class);

	static
	{
		add(PatchType.HERB, 5291, "Guam seed", 9);
		add(PatchType.HERB, 5292, "Marrentill seed", 14);
		add(PatchType.HERB, 5293, "Tarromin seed", 19);
		add(PatchType.HERB, 5294, "Harralander seed", 26);
		add(PatchType.HERB, 5295, "Ranarr seed", 32);
		add(PatchType.HERB, 5296, "Toadflax seed", 38);
		add(PatchType.HERB, 5297, "Irit seed", 44);
		add(PatchType.HERB, 5298, "Avantoe seed", 50);
		add(PatchType.HERB, 5299, "Kwuarm seed", 56);
		add(PatchType.HERB, 30088, "Huasca seed", 58);
		add(PatchType.HERB, 5300, "Snapdragon seed", 62);
		add(PatchType.HERB, 5301, "Cadantine seed", 67);
		add(PatchType.HERB, 5302, "Lantadyme seed", 73);
		add(PatchType.HERB, 5303, "Dwarf weed seed", 79);
		add(PatchType.HERB, 5304, "Torstol seed", 85);

		add(PatchType.ALLOTMENT, 5318, "Potato seed", 1);
		add(PatchType.ALLOTMENT, 5319, "Onion seed", 5);
		add(PatchType.ALLOTMENT, 5324, "Cabbage seed", 7);
		add(PatchType.ALLOTMENT, 5322, "Tomato seed", 12);
		add(PatchType.ALLOTMENT, 5320, "Sweetcorn seed", 20);
		add(PatchType.ALLOTMENT, 5323, "Strawberry seed", 31);
		add(PatchType.ALLOTMENT, 5321, "Watermelon seed", 47);
		add(PatchType.ALLOTMENT, 22879, "Snape grass seed", 61);

		add(PatchType.FLOWER, 5096, "Marigold seed", 2);
		add(PatchType.FLOWER, 5097, "Rosemary seed", 11);
		add(PatchType.FLOWER, 5098, "Nasturtium seed", 24);
		add(PatchType.FLOWER, 5099, "Woad seed", 25);
		add(PatchType.FLOWER, 5100, "Limpwurt seed", 26);
		add(PatchType.FLOWER, 22887, "White lily seed", 58);

		add(PatchType.TREE, 5370, "Oak sapling", 15);
		add(PatchType.TREE, 5371, "Willow sapling", 30);
		add(PatchType.TREE, 5372, "Maple sapling", 45);
		add(PatchType.TREE, 5373, "Yew sapling", 60);
		add(PatchType.TREE, 5374, "Magic sapling", 75);

		add(PatchType.FRUIT_TREE, 5496, "Apple sapling", 27);
		add(PatchType.FRUIT_TREE, 5497, "Banana sapling", 33);
		add(PatchType.FRUIT_TREE, 5498, "Orange sapling", 39);
		add(PatchType.FRUIT_TREE, 5499, "Curry sapling", 42);
		add(PatchType.FRUIT_TREE, 5500, "Pineapple sapling", 51);
		add(PatchType.FRUIT_TREE, 5501, "Papaya sapling", 57);
		add(PatchType.FRUIT_TREE, 5502, "Palm sapling", 68);
		add(PatchType.FRUIT_TREE, 22866, "Dragonfruit sapling", 81);

		add(PatchType.HARDWOOD_TREE, 21477, "Teak sapling", 35);
		add(PatchType.HARDWOOD_TREE, 21480, "Mahogany sapling", 55);

		add(PatchType.CALQUAT, 5503, "Calquat sapling", 72);
	}

	private SeedCatalog()
	{
	}

	private static void add(PatchType type, int itemId, String name, int level)
	{
		BY_TYPE.computeIfAbsent(type, t -> new ArrayList<>()).add(new Seed(itemId, name, type, level));
	}

	public static List<Seed> forType(PatchType type)
	{
		return BY_TYPE.getOrDefault(type, List.of());
	}

	public static Optional<Seed> byItemId(int itemId)
	{
		return BY_TYPE.values().stream().flatMap(List::stream).filter(s -> s.getItemId() == itemId).findFirst();
	}
}
