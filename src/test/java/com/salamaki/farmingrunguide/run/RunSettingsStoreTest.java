package com.salamaki.farmingrunguide.run;

import com.salamaki.farmingrunguide.items.BaseKit;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.seeds.SeedPrefs;
import com.salamaki.farmingrunguide.state.ProfileConfig;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class RunSettingsStoreTest
{
	private final Map<String, String> values = new HashMap<>();
	private final ProfileConfig config = new ProfileConfig()
	{
		@Override
		public String get(String group, String key)
		{
			return values.get(group + "." + key);
		}

		@Override
		public void set(String group, String key, String value)
		{
			values.put(group + "." + key, value);
		}
	};
	private final RunSettingsStore store = new RunSettingsStore(config);
	private final RunSettings base = RunSettings.defaults().withTypes(EnumSet.of(PatchType.HERB)).withReadyWindowMinutes(15);

	@Test
	public void roundTripsEveryField()
	{
		RunSettings saved = base.withMode(RunMode.ANCHORS).withAnchors(Set.of("kastori-calquat", "tai-bwo-wannai-calquat"))
			.withAnchorTypes(EnumSet.of(PatchType.HOPS, PatchType.HERB))
			.withExcludedPatches(Set.of("brimhaven-fruit-tree")).withRouteOrder(List.of("hosidius", "farming-guild"))
			.withPatchOrder(List.of("kastori-fruit-tree", "kastori-flower"));
		SeedPrefs prefs = new SeedPrefs(Map.of(PatchType.HERB, 5295), Map.of(PatchType.HERB, 5297, PatchType.FRUIT_TREE, 5500));
		BaseKit kit = new BaseKit(List.of(13646, 1381), List.of(12791, 7409, 952, 995));

		store.saveRun(saved);
		store.saveSeedPrefs(prefs);
		store.saveBaseKit(kit);

		assertEquals(saved, store.loadRun(base));
		assertEquals(prefs, store.loadSeedPrefs());
		assertEquals(kit, store.loadBaseKit());
	}

	@Test
	public void nothingStoredGivesBaseAndEmpties()
	{
		assertEquals(base, store.loadRun(base));
		assertEquals(new SeedPrefs(Map.of(), Map.of()), store.loadSeedPrefs());
		assertEquals(BaseKit.empty(), store.loadBaseKit());
	}

	@Test
	public void unknownStoredValuesFallBackToDefaults()
	{
		values.put("farmingrunguide.mode", "SIDEWAYS");
		values.put("farmingrunguide.seedPrefs", "P:HERB=5295,NOPE=1,TREE=x;R:junk");
		values.put("farmingrunguide.anchorTypes", "HOPS,NOPE");

		assertEquals(RunMode.EVERYTHING_READY, store.loadRun(base).getMode());
		assertEquals(Set.of(PatchType.HOPS), store.loadRun(base).getAnchorTypes());
		assertEquals(new SeedPrefs(Map.of(PatchType.HERB, 5295), Map.of()), store.loadSeedPrefs());
	}
}
