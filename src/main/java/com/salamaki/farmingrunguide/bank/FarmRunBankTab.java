package com.salamaki.farmingrunguide.bank;

import java.util.Optional;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.game.ItemManager;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.BankTagsService;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.plugins.banktags.tabs.Layout;
import net.runelite.client.plugins.banktags.tabs.LayoutManager;

/** A temporary "farm run" bank tag with our layout, through RuneLite's Bank Tags plugin. Call on the client thread. */
@Singleton
public class FarmRunBankTab
{
	public static final String TAG = "farm run";

	/** The Bank Tag Layouts hub plugin keeps its own layout per tag, drawn over the core one. */
	private static final String HUB_LAYOUTS_GROUP = "banktaglayouts";

	private final PluginManager pluginManager;
	private final ItemManager itemManager;
	private final ConfigManager configManager;
	private boolean registered;

	@Inject
	FarmRunBankTab(PluginManager pluginManager, ItemManager itemManager, ConfigManager configManager)
	{
		this.pluginManager = pluginManager;
		this.itemManager = itemManager;
		this.configManager = configManager;
	}

	public boolean bankTagsEnabled()
	{
		return bankTags().isPresent();
	}

	/** Returns false, and changes nothing, when Bank Tags is off. */
	public boolean open(int[] layout, Set<Integer> items)
	{
		Optional<BankTagsPlugin> plugin = bankTags();
		if (plugin.isEmpty())
		{
			return false;
		}
		BankTagsPlugin bankTags = plugin.get();
		TagManager tagManager = bankTags.getInjector().getInstance(TagManager.class);
		LayoutManager layoutManager = bankTags.getInjector().getInstance(LayoutManager.class);
		tagManager.unregisterTag(TAG);
		// The tab is ours and temporary: drop tags or layouts other tools saved for it, or they show instead.
		tagManager.removeTag(TAG);
		configManager.unsetConfiguration(HUB_LAYOUTS_GROUP, "layout_" + TAG);
		tagManager.registerTag(TAG, id -> items.contains(itemManager.canonicalize(id)));
		layoutManager.saveLayout(new Layout(TAG, layout));
		registered = true;
		bankTags.openBankTag(TAG, BankTagsService.OPTION_HIDE_TAG_NAME);
		return true;
	}

	public boolean isOpen()
	{
		return bankTags().map(p -> TAG.equals(p.getActiveTag())).orElse(false);
	}

	public void close()
	{
		if (!registered)
		{
			return;
		}
		bankTags().ifPresent(p ->
		{
			if (TAG.equals(p.getActiveTag()))
			{
				p.closeBankTag();
			}
			p.getInjector().getInstance(TagManager.class).unregisterTag(TAG);
			p.getInjector().getInstance(LayoutManager.class).removeLayout(TAG);
		});
		registered = false;
	}

	private Optional<BankTagsPlugin> bankTags()
	{
		return pluginManager.getPlugins().stream()
			.filter(p -> p instanceof BankTagsPlugin && pluginManager.isPluginEnabled(p))
			.map(p -> (BankTagsPlugin) p)
			.findFirst();
	}
}
