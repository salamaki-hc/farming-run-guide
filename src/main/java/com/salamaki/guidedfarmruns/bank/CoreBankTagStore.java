package com.salamaki.guidedfarmruns.bank;

import java.util.function.IntPredicate;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.BankTagsService;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.plugins.banktags.tabs.Layout;
import net.runelite.client.plugins.banktags.tabs.LayoutManager;

/** {@link BankTagStore} on RuneLite's Bank Tags plugin. */
final class CoreBankTagStore implements BankTagStore
{
	/** The Bank Tag Layouts hub plugin keeps its own layout per tag, drawn over the core one. */
	private static final String HUB_LAYOUTS_GROUP = "banktaglayouts";

	private final BankTagsPlugin bankTags;
	private final ConfigManager configManager;

	CoreBankTagStore(BankTagsPlugin bankTags, ConfigManager configManager)
	{
		this.bankTags = bankTags;
		this.configManager = configManager;
	}

	@Override
	public void register(String tag, IntPredicate items)
	{
		tagManager().registerTag(tag, items::test);
	}

	@Override
	public void unregister(String tag)
	{
		tagManager().unregisterTag(tag);
	}

	@Override
	public void saveLayout(String tag, int[] layout)
	{
		// A layout Bank Tag Layouts made for this tag would show instead of ours.
		configManager.unsetConfiguration(HUB_LAYOUTS_GROUP, "layout_" + tag);
		layoutManager().saveLayout(new Layout(tag, layout));
	}

	@Override
	public void removeLayout(String tag)
	{
		layoutManager().removeLayout(tag);
	}

	@Override
	public void open(String tag)
	{
		bankTags.openBankTag(tag, BankTagsService.OPTION_HIDE_TAG_NAME);
	}

	@Override
	public boolean isOpen(String tag)
	{
		return tag.equals(bankTags.getActiveTag());
	}

	@Override
	public void close()
	{
		bankTags.closeBankTag();
	}

	private TagManager tagManager()
	{
		return bankTags.getInjector().getInstance(TagManager.class);
	}

	private LayoutManager layoutManager()
	{
		return bankTags.getInjector().getInstance(LayoutManager.class);
	}
}
