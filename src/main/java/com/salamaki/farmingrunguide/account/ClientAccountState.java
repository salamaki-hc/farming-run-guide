package com.salamaki.farmingrunguide.account;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;

/** Takes an {@link AccountSnapshot} from the live client. Call on the client thread. */
public final class ClientAccountState
{
	private static final Map<String, Integer> DIARY_VARBITS = new HashMap<>();
	private static final int[][] RUNE_POUCH = {
		{VarbitID.RUNE_POUCH_TYPE_1, VarbitID.RUNE_POUCH_QUANTITY_1},
		{VarbitID.RUNE_POUCH_TYPE_2, VarbitID.RUNE_POUCH_QUANTITY_2},
		{VarbitID.RUNE_POUCH_TYPE_3, VarbitID.RUNE_POUCH_QUANTITY_3},
		{VarbitID.RUNE_POUCH_TYPE_4, VarbitID.RUNE_POUCH_QUANTITY_4},
	};

	static
	{
		diary("ARDOUGNE", VarbitID.ARDOUGNE_DIARY_EASY_COMPLETE, VarbitID.ARDOUGNE_DIARY_MEDIUM_COMPLETE, VarbitID.ARDOUGNE_DIARY_HARD_COMPLETE, VarbitID.ARDOUGNE_DIARY_ELITE_COMPLETE);
		diary("DESERT", VarbitID.DESERT_DIARY_EASY_COMPLETE, VarbitID.DESERT_DIARY_MEDIUM_COMPLETE, VarbitID.DESERT_DIARY_HARD_COMPLETE, VarbitID.DESERT_DIARY_ELITE_COMPLETE);
		diary("FALADOR", VarbitID.FALADOR_DIARY_EASY_COMPLETE, VarbitID.FALADOR_DIARY_MEDIUM_COMPLETE, VarbitID.FALADOR_DIARY_HARD_COMPLETE, VarbitID.FALADOR_DIARY_ELITE_COMPLETE);
		diary("FREMENNIK", VarbitID.FREMENNIK_DIARY_EASY_COMPLETE, VarbitID.FREMENNIK_DIARY_MEDIUM_COMPLETE, VarbitID.FREMENNIK_DIARY_HARD_COMPLETE, VarbitID.FREMENNIK_DIARY_ELITE_COMPLETE);
		diary("KANDARIN", VarbitID.KANDARIN_DIARY_EASY_COMPLETE, VarbitID.KANDARIN_DIARY_MEDIUM_COMPLETE, VarbitID.KANDARIN_DIARY_HARD_COMPLETE, VarbitID.KANDARIN_DIARY_ELITE_COMPLETE);
		diary("KARAMJA", VarbitID.ATJUN_EASY_DONE, VarbitID.ATJUN_MED_DONE, VarbitID.ATJUN_HARD_DONE, VarbitID.KARAMJA_DIARY_ELITE_COMPLETE);
		diary("KOUREND", VarbitID.KOUREND_DIARY_EASY_COMPLETE, VarbitID.KOUREND_DIARY_MEDIUM_COMPLETE, VarbitID.KOUREND_DIARY_HARD_COMPLETE, VarbitID.KOUREND_DIARY_ELITE_COMPLETE);
		diary("LUMBRIDGE", VarbitID.LUMBRIDGE_DIARY_EASY_COMPLETE, VarbitID.LUMBRIDGE_DIARY_MEDIUM_COMPLETE, VarbitID.LUMBRIDGE_DIARY_HARD_COMPLETE, VarbitID.LUMBRIDGE_DIARY_ELITE_COMPLETE);
		diary("MORYTANIA", VarbitID.MORYTANIA_DIARY_EASY_COMPLETE, VarbitID.MORYTANIA_DIARY_MEDIUM_COMPLETE, VarbitID.MORYTANIA_DIARY_HARD_COMPLETE, VarbitID.MORYTANIA_DIARY_ELITE_COMPLETE);
		diary("VARROCK", VarbitID.VARROCK_DIARY_EASY_COMPLETE, VarbitID.VARROCK_DIARY_MEDIUM_COMPLETE, VarbitID.VARROCK_DIARY_HARD_COMPLETE, VarbitID.VARROCK_DIARY_ELITE_COMPLETE);
		diary("WESTERN", VarbitID.WESTERN_DIARY_EASY_COMPLETE, VarbitID.WESTERN_DIARY_MEDIUM_COMPLETE, VarbitID.WESTERN_DIARY_HARD_COMPLETE, VarbitID.WESTERN_DIARY_ELITE_COMPLETE);
		diary("WILDERNESS", VarbitID.WILDERNESS_DIARY_EASY_COMPLETE, VarbitID.WILDERNESS_DIARY_MEDIUM_COMPLETE, VarbitID.WILDERNESS_DIARY_HARD_COMPLETE, VarbitID.WILDERNESS_DIARY_ELITE_COMPLETE);
	}

	private ClientAccountState()
	{
	}

	private static void diary(String region, int easy, int medium, int hard, int elite)
	{
		DIARY_VARBITS.put(region + "_EASY", easy);
		DIARY_VARBITS.put(region + "_MEDIUM", medium);
		DIARY_VARBITS.put(region + "_HARD", hard);
		DIARY_VARBITS.put(region + "_ELITE", elite);
	}

	/**
	 * @param quests  the quests worth checking (checking every quest runs a script each)
	 * @param lastBank the bank as last seen this session, or null when not seen yet
	 */
	public static AccountSnapshot capture(Client client, Set<Quest> quests, Map<Integer, Integer> lastBank)
	{
		AccountSnapshot.AccountSnapshotBuilder b = AccountSnapshot.builder();
		for (Quest q : quests)
		{
			if (q.getState(client) == QuestState.FINISHED)
			{
				b.questDone(q);
			}
		}
		DIARY_VARBITS.forEach((key, varbit) ->
		{
			if (client.getVarbitValue(varbit) == 1)
			{
				b.diaryDone(key);
			}
		});
		for (Skill s : Skill.values())
		{
			b.level(s, client.getRealSkillLevel(s));
		}

		Map<Integer, Integer> items = new HashMap<>();
		Map<Integer, Integer> runes = new HashMap<>();
		Set<Integer> worn = new HashSet<>();
		b.bankKnown(lastBank != null);
		if (lastBank != null)
		{
			lastBank.forEach((id, qty) -> items.merge(id, qty, Integer::sum));
		}
		ItemContainer inv = client.getItemContainer(InventoryID.INV);
		if (inv != null)
		{
			for (Item i : inv.getItems())
			{
				if (i.getId() > 0)
				{
					items.merge(i.getId(), i.getQuantity(), Integer::sum);
					runes.merge(i.getId(), i.getQuantity(), Integer::sum);
				}
			}
		}
		ItemContainer equipment = client.getItemContainer(InventoryID.WORN);
		if (equipment != null)
		{
			for (Item i : equipment.getItems())
			{
				if (i.getId() > 0)
				{
					items.merge(i.getId(), i.getQuantity(), Integer::sum);
					worn.add(i.getId());
				}
			}
		}
		EnumComposition pouchRunes = client.getEnum(EnumID.RUNEPOUCH_RUNE);
		for (int[] slot : RUNE_POUCH)
		{
			int type = client.getVarbitValue(slot[0]);
			int qty = client.getVarbitValue(slot[1]);
			if (type > 0 && qty > 0)
			{
				runes.merge(pouchRunes.getIntValue(type), qty, Integer::sum);
			}
		}
		return b.items(items).runes(runes).worn(worn).build();
	}
}
