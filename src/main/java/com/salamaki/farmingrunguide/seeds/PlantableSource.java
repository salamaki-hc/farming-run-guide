package com.salamaki.farmingrunguide.seeds;

import com.salamaki.farmingrunguide.state.ConfigSource;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/** The seeds Seed Vault Keeper says are worth planting, published as a comma-separated list of item ids. */
public class PlantableSource
{
	static final String GROUP = "seedvaultkeeper";
	static final String KEY = "plantable";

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
		return Optional.of(ids);
	}
}
