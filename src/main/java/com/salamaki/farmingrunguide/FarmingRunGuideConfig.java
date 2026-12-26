package com.salamaki.farmingrunguide;

import com.salamaki.farmingrunguide.items.LayoutStyle;
import com.salamaki.farmingrunguide.run.RunSettingsStore;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(RunSettingsStore.GROUP)
public interface FarmingRunGuideConfig extends Config
{
	@ConfigSection(name = "Patch types", description = "Which patch types runs include", position = 0)
	String patchTypes = "patchTypes";

	@ConfigItem(keyName = "herbs", name = "Herbs", description = "Include herb patches", section = patchTypes, position = 1)
	default boolean herbs()
	{
		return true;
	}

	@ConfigItem(keyName = "allotments", name = "Allotments", description = "Include allotment patches", section = patchTypes, position = 2)
	default boolean allotments()
	{
		return true;
	}

	@ConfigItem(keyName = "flowers", name = "Flowers", description = "Include flower patches", section = patchTypes, position = 3)
	default boolean flowers()
	{
		return true;
	}

	@ConfigItem(keyName = "trees", name = "Trees", description = "Include tree patches", section = patchTypes, position = 4)
	default boolean trees()
	{
		return true;
	}

	@ConfigItem(keyName = "fruitTrees", name = "Fruit trees", description = "Include fruit tree patches", section = patchTypes, position = 5)
	default boolean fruitTrees()
	{
		return true;
	}

	@ConfigItem(keyName = "hardwoodTrees", name = "Hardwood trees", description = "Include hardwood tree patches", section = patchTypes, position = 6)
	default boolean hardwoodTrees()
	{
		return true;
	}

	@ConfigItem(keyName = "calquats", name = "Calquats", description = "Include calquat patches", section = patchTypes, position = 7)
	default boolean calquats()
	{
		return true;
	}

	@ConfigItem(keyName = "hops", name = "Hops", description = "Include hops patches", section = patchTypes, position = 8)
	default boolean hops()
	{
		return false;
	}

	@ConfigItem(keyName = "includeProtected", name = "Protected patches",
		description = "Always include disease-free patches you have unlocked, even when their type is off", position = 10)
	default boolean includeProtected()
	{
		return true;
	}

	@Range(min = 0, max = 120)
	@Units(Units.MINUTES)
	@ConfigItem(keyName = "readyWindowMinutes", name = "Ready within",
		description = "Include patches that will be ready within this many minutes", position = 11)
	default int readyWindowMinutes()
	{
		return 10;
	}

	@ConfigItem(keyName = "bankLayout", name = "Bank tab layout",
		description = "Zig-zag: worn items in one two-row block, the inventory zig-zags from the third row. Rows: one row per group",
		position = 13)
	default LayoutStyle bankLayout()
	{
		return LayoutStyle.ZIGZAG;
	}

	@ConfigItem(keyName = "waitForCompost", name = "Wait for compost",
		description = "During a run, a planted patch counts as done only once Time Tracking has seen it composted", position = 14)
	default boolean waitForCompost()
	{
		return true;
	}

	@Range(min = 0, max = 300)
	@ConfigItem(keyName = "addOnMaxTiles", name = "Add-on walk (tiles)",
		description = "In anchor runs, add ready patches at stops this many tiles' walk or less from an anchor", position = 12)
	default int addOnMaxTiles()
	{
		return 120;
	}
}
