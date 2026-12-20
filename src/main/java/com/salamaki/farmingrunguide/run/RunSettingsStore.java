package com.salamaki.farmingrunguide.run;

import com.salamaki.farmingrunguide.items.BaseKit;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.seeds.SeedPrefs;
import com.salamaki.farmingrunguide.state.ProfileConfig;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Per-account run state: mode, anchors, excluded patches, route order, seed choices and base kit. */
public class RunSettingsStore
{
	public static final String GROUP = "farmingrunguide";
	static final String MODE = "mode";
	static final String ANCHORS = "anchors";
	static final String EXCLUDED = "excluded";
	static final String ROUTE_ORDER = "routeOrder";
	static final String SEED_PREFS = "seedPrefs";
	static final String BASE_KIT = "baseKit";

	private final ProfileConfig config;

	public RunSettingsStore(ProfileConfig config)
	{
		this.config = config;
	}

	/** The stored per-account fields over {@code base}, which carries the global settings. */
	public RunSettings loadRun(RunSettings base)
	{
		RunSettings s = base;
		String mode = config.get(GROUP, MODE);
		if (mode != null)
		{
			try
			{
				s = s.withMode(RunMode.valueOf(mode));
			}
			catch (IllegalArgumentException e)
			{
				// keep the default
			}
		}
		String anchors = config.get(GROUP, ANCHORS);
		if (anchors != null)
		{
			s = s.withAnchors(set(anchors));
		}
		String excluded = config.get(GROUP, EXCLUDED);
		if (excluded != null)
		{
			s = s.withExcludedPatches(set(excluded));
		}
		String order = config.get(GROUP, ROUTE_ORDER);
		if (order != null)
		{
			s = s.withRouteOrder(List.copyOf(set(order)));
		}
		return s;
	}

	public void saveRun(RunSettings s)
	{
		config.set(GROUP, MODE, s.getMode().name());
		config.set(GROUP, ANCHORS, String.join(",", s.getAnchors()));
		config.set(GROUP, EXCLUDED, String.join(",", s.getExcludedPatches()));
		config.set(GROUP, ROUTE_ORDER, String.join(",", s.getRouteOrder()));
	}

	/** "P:TYPE=id,...;R:TYPE=id,..." */
	public SeedPrefs loadSeedPrefs()
	{
		Map<PatchType, Integer> protectedChoice = new EnumMap<>(PatchType.class);
		Map<PatchType, Integer> regularChoice = new EnumMap<>(PatchType.class);
		String value = config.get(GROUP, SEED_PREFS);
		if (value != null)
		{
			for (String group : value.split(";"))
			{
				if (group.startsWith("P:"))
				{
					parsePrefs(group.substring(2), protectedChoice);
				}
				else if (group.startsWith("R:"))
				{
					parsePrefs(group.substring(2), regularChoice);
				}
			}
		}
		return new SeedPrefs(Map.copyOf(protectedChoice), Map.copyOf(regularChoice));
	}

	public void saveSeedPrefs(SeedPrefs prefs)
	{
		config.set(GROUP, SEED_PREFS, "P:" + formatPrefs(prefs.getProtectedChoice()) + ";R:" + formatPrefs(prefs.getRegularChoice()));
	}

	public BaseKit loadBaseKit()
	{
		return BaseKit.decode(config.get(GROUP, BASE_KIT));
	}

	public void saveBaseKit(BaseKit kit)
	{
		config.set(GROUP, BASE_KIT, kit.encode());
	}

	private static Set<String> set(String value)
	{
		return Arrays.stream(value.split(",")).map(String::trim).filter(v -> !v.isEmpty())
			.collect(Collectors.toCollection(LinkedHashSet::new));
	}

	private static void parsePrefs(String value, Map<PatchType, Integer> into)
	{
		for (String entry : value.split(","))
		{
			String[] kv = entry.split("=");
			if (kv.length != 2)
			{
				continue;
			}
			try
			{
				into.put(PatchType.valueOf(kv[0].trim()), Integer.parseInt(kv[1].trim()));
			}
			catch (IllegalArgumentException e)
			{
				// skip a bad entry
			}
		}
	}

	private static String formatPrefs(Map<PatchType, Integer> prefs)
	{
		return prefs.entrySet().stream().sorted(Map.Entry.comparingByKey())
			.map(e -> e.getKey().name() + "=" + e.getValue()).collect(Collectors.joining(","));
	}
}
