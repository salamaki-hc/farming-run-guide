package com.salamaki.guidedfarmruns.bank;

import java.util.Optional;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.banktags.BankTagsPlugin;

/** The run's temporary bank tab with our layout, through RuneLite's Bank Tags plugin. Call on the client thread. */
@Singleton
public class FarmRunBankTab
{
	/** Named after the plugin, so it never clashes with a tag the player made. No other tag or layout is touched. */
	static final String TAG = "guided-farm-runs";

	/** Empty when Bank Tags is off. */
	private final Supplier<Optional<BankTagStore>> bankTags;
	private final IntUnaryOperator canonicalize;
	private boolean registered;

	@Inject
	FarmRunBankTab(PluginManager pluginManager, ItemManager itemManager, ConfigManager configManager)
	{
		this(() -> pluginManager.getPlugins().stream()
			.filter(p -> p instanceof BankTagsPlugin && pluginManager.isPluginEnabled(p))
			.<BankTagStore>map(p -> new CoreBankTagStore((BankTagsPlugin) p, configManager))
			.findFirst(), itemManager::canonicalize);
	}

	FarmRunBankTab(Supplier<Optional<BankTagStore>> bankTags, IntUnaryOperator canonicalize)
	{
		this.bankTags = bankTags;
		this.canonicalize = canonicalize;
	}

	public boolean bankTagsEnabled()
	{
		return bankTags.get().isPresent();
	}

	/** Returns false, and changes nothing, when Bank Tags is off. */
	public boolean open(int[] layout, Set<Integer> items)
	{
		Optional<BankTagStore> store = bankTags.get();
		if (store.isEmpty())
		{
			return false;
		}
		BankTagStore tags = store.get();
		tags.register(TAG, id -> items.contains(canonicalize.applyAsInt(id)));
		tags.saveLayout(TAG, layout);
		registered = true;
		tags.open(TAG);
		return true;
	}

	public boolean isOpen()
	{
		return bankTags.get().map(t -> t.isOpen(TAG)).orElse(false);
	}

	public void close()
	{
		if (!registered)
		{
			return;
		}
		bankTags.get().ifPresent(t ->
		{
			if (t.isOpen(TAG))
			{
				t.close();
			}
			t.unregister(TAG);
			t.removeLayout(TAG);
		});
		registered = false;
	}
}
