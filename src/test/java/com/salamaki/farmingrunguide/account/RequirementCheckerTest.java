package com.salamaki.farmingrunguide.account;

import com.salamaki.farmingrunguide.model.ArrivalKind;
import com.salamaki.farmingrunguide.model.ArrivalMethod;
import com.salamaki.farmingrunguide.model.Requirement;
import com.salamaki.farmingrunguide.model.RequirementKind;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RequirementCheckerTest
{
	private static final int LAW = 563;
	private static final int AIR = 556;
	private static final int CAMELOT_TAB = 8010;
	private static final int STAFF_OF_AIR = 1381;

	private static final ArrivalMethod CAMELOT_SPELL = new ArrivalMethod("camelot-spell", "Camelot Teleport", ArrivalKind.SPELL,
		List.of(), Map.of(LAW, 1, AIR, 5), List.of(new Requirement(RequirementKind.SKILL, "MAGIC", 45)), null);
	private static final ArrivalMethod CAMELOT_TABLET = new ArrivalMethod("camelot-tab", "Camelot tablet", ArrivalKind.ITEM,
		List.of(CAMELOT_TAB), Map.of(), List.of(), null);

	private static AccountSnapshot.AccountSnapshotBuilder account()
	{
		return AccountSnapshot.builder().level(Skill.MAGIC, 77).level(Skill.FARMING, 75).bankKnown(true);
	}

	@Test
	public void spellNeedsRunesUnlessInfinite()
	{
		AccountSnapshot withStaff = account().rune(LAW, 1).worn(Set.of(STAFF_OF_AIR)).build();
		assertEquals(Availability.USABLE, RequirementChecker.canUse(CAMELOT_SPELL, withStaff));

		AccountSnapshot noLaw = account().worn(Set.of(STAFF_OF_AIR)).build();
		assertEquals(Availability.MISSING_RUNES, RequirementChecker.canUse(CAMELOT_SPELL, noLaw));

		AccountSnapshot noAir = account().rune(LAW, 1).rune(AIR, 4).build();
		assertEquals(Availability.MISSING_RUNES, RequirementChecker.canUse(CAMELOT_SPELL, noAir));
	}

	@Test
	public void questLockedArrival()
	{
		ArrivalMethod ardy = new ArrivalMethod("ardy", "Ardougne Teleport", ArrivalKind.SPELL, List.of(), Map.of(LAW, 2),
			List.of(new Requirement(RequirementKind.QUEST, "PLAGUE_CITY", 0)), null);
		assertEquals(Availability.LOCKED, RequirementChecker.canUse(ardy, account().rune(LAW, 10).build()));
		assertEquals(Availability.USABLE, RequirementChecker.canUse(ardy, account().rune(LAW, 10).questDone(Quest.PLAGUE_CITY).build()));
	}

	@Test
	public void itemArrivalBankUnknown()
	{
		assertEquals(Availability.BANK_UNKNOWN, RequirementChecker.canUse(CAMELOT_TABLET, account().bankKnown(false).build()));
	}

	@Test
	public void itemArrivalMissing()
	{
		assertEquals(Availability.MISSING_ITEM, RequirementChecker.canUse(CAMELOT_TABLET, account().build()));
	}

	@Test
	public void itemArrivalOwned()
	{
		assertEquals(Availability.USABLE, RequirementChecker.canUse(CAMELOT_TABLET, account().item(CAMELOT_TAB, 1).build()));
		assertEquals(Availability.USABLE, RequirementChecker.canUse(CAMELOT_TABLET, account().bankKnown(false).item(CAMELOT_TAB, 1).build()));
	}

	@Test
	public void skillRequirement()
	{
		Requirement farming75 = new Requirement(RequirementKind.SKILL, "FARMING", 75);
		assertTrue(RequirementChecker.met(farming75, account().build()));
		assertFalse(RequirementChecker.met(farming75, account().level(Skill.FARMING, 74).build()));
	}

	@Test
	public void diaryRequirement()
	{
		Requirement kourendEasy = new Requirement(RequirementKind.DIARY, "KOUREND_EASY", 0);
		assertFalse(RequirementChecker.met(kourendEasy, account().build()));
		assertTrue(RequirementChecker.met(kourendEasy, account().diaryDone("KOUREND_EASY").build()));
	}

	@Test
	public void fairyRingNeedsStaffItem()
	{
		ArrivalMethod ring = new ArrivalMethod("ring", "Fairy ring CKR", ArrivalKind.FAIRY_RING, List.of(), Map.of(),
			List.of(new Requirement(RequirementKind.ITEM, "772", 1)), null);
		assertEquals(Availability.MISSING_ITEM, RequirementChecker.canUse(ring, account().build()));
		assertEquals(Availability.BANK_UNKNOWN, RequirementChecker.canUse(ring, account().bankKnown(false).build()));
		assertEquals(Availability.USABLE, RequirementChecker.canUse(ring, account().item(772, 1).build()));
	}

	@Test
	public void infiniteRunesComeFromWornStavesAndTomes()
	{
		AccountSnapshot a = account().worn(Set.of(STAFF_OF_AIR, 20714)).build();
		assertTrue(a.infiniteRune(AIR));
		assertTrue(a.infiniteRune(554));
		assertFalse(a.infiniteRune(555));
	}

	@Test
	public void spellCountsRunesFromTheStaffInTheBaseKitWhenNotWornNow()
	{
		ArrivalMethod falador = new ArrivalMethod("falador-spell", "Falador Teleport", ArrivalKind.SPELL, List.of(),
			Map.of(563, 1, 556, 3, 555, 1), List.of(), null);
		AccountSnapshot inBank = AccountSnapshot.builder().bankKnown(true).rune(563, 10).rune(555, 10).build();
		assertEquals(Availability.MISSING_RUNES, RequirementChecker.canUse(falador, inBank));
		assertEquals(Availability.USABLE, RequirementChecker.canUse(falador, inBank.alsoWearing(List.of(1381))));
	}
}
