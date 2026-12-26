package com.salamaki.farmingrunguide.seeds;

import com.salamaki.farmingrunguide.state.ConfigSource;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * The seeds Seed Vault Keeper says are worth planting, published as a comma-separated list of item ids under
 * {@code plantable}. Since Seed Vault Keeper 0.2.2 it also publishes {@code tracked}: every id it has a say over.
 * A seed outside {@code tracked} (hops, say) is not Seed Vault Keeper's to hold back, so it stays plantable.
 */
public class PlantableSource
{
	static final String GROUP = "seedvaultkeeper";
	static final String KEY = "plantable";
	static final String TRACKED_KEY = "tracked";

	private final ConfigSource config;

	public PlantableSource(ConfigSource config)
	{
		this.config = config;
	}

	/** Empty when Seed Vault Keeper has not published the set. */
	public Optional<Set<Integer>> read()
	{
		String value = config.get(GROUP, KEY);
		if (value == null)
		{
			return Optional.empty();
		}
		Set<Integer> ids = parse(value);
		String tracked = config.get(GROUP, TRACKED_KEY);
		if (tracked != null)
		{
			// Without the key (an older Seed Vault Keeper) every seed it does not list stays held back, as before.
			Set<Integer> covered = parse(tracked);
			SeedCatalog.all().stream().map(Seed::getItemId).filter(id -> !covered.contains(id)).forEach(ids::add);
		}
		return Optional.of(ids);
	}

	private static Set<Integer> parse(String value)
	{
		Set<Integer> ids = new HashSet<>();
		for (String part : value.split(","))
		{
			try
			{
				ids.add(Integer.parseInt(part.trim()));
			}
			catch (NumberFormatException e)
			{
				// skip a bad entry
			}
		}
		return ids;
	}
}
