package com.salamaki.farmingrunguide;

import com.google.gson.Gson;
import com.google.inject.Provides;
import com.salamaki.farmingrunguide.account.AccountSnapshot;
import com.salamaki.farmingrunguide.account.Availability;
import com.salamaki.farmingrunguide.account.ClientAccountState;
import com.salamaki.farmingrunguide.account.RequirementChecker;
import com.salamaki.farmingrunguide.bank.FarmRunBankTab;
import com.salamaki.farmingrunguide.data.StopDataLoader;
import com.salamaki.farmingrunguide.guide.NextItemOverlay;
import com.salamaki.farmingrunguide.guide.PatchOutlineOverlay;
import com.salamaki.farmingrunguide.guide.RunGuide;
import com.salamaki.farmingrunguide.guide.RunProgress;
import com.salamaki.farmingrunguide.guide.RunProgressOverlay;
import com.salamaki.farmingrunguide.guide.ShortestPathClient;
import com.salamaki.farmingrunguide.items.BaseKit;
import com.salamaki.farmingrunguide.items.InventoryCheck;
import com.salamaki.farmingrunguide.items.ItemResolver;
import com.salamaki.farmingrunguide.items.ItemLine;
import com.salamaki.farmingrunguide.items.ItemPlan;
import com.salamaki.farmingrunguide.items.LayoutBuilder;
import com.salamaki.farmingrunguide.model.Patch;
import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.model.Requirement;
import com.salamaki.farmingrunguide.model.RequirementKind;
import com.salamaki.farmingrunguide.model.Stop;
import com.salamaki.farmingrunguide.run.PlannedPatch;
import com.salamaki.farmingrunguide.run.PlannedStop;
import com.salamaki.farmingrunguide.run.RunBuilder;
import com.salamaki.farmingrunguide.run.RunMode;
import com.salamaki.farmingrunguide.run.RunPlan;
import com.salamaki.farmingrunguide.run.RunSettings;
import com.salamaki.farmingrunguide.run.RunSettingsStore;
import com.salamaki.farmingrunguide.seeds.PlantableSource;
import com.salamaki.farmingrunguide.seeds.Seed;
import com.salamaki.farmingrunguide.seeds.SeedChooser;
import com.salamaki.farmingrunguide.seeds.SeedPrefs;
import com.salamaki.farmingrunguide.seeds.Shortfall;
import com.salamaki.farmingrunguide.state.PatchCondition;
import com.salamaki.farmingrunguide.state.PatchDecoder;
import com.salamaki.farmingrunguide.state.PatchStatus;
import com.salamaki.farmingrunguide.state.ProfileConfig;
import com.salamaki.farmingrunguide.state.TimeTrackingReader;
import com.salamaki.farmingrunguide.ui.FarmRunPanel;
import com.salamaki.farmingrunguide.ui.PanelActions;
import com.salamaki.farmingrunguide.ui.PanelView;
import com.salamaki.farmingrunguide.ui.WithdrawOrderOverlay;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.ObjectComposition;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Quest;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemVariationMapping;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Farming Run Guide",
	description = "Step-by-step farm runs built from your ready patches: a bank tab in withdraw order, then Shortest Path to each patch with the next item highlighted, like a quest helper",
	tags = {"farming", "farm run", "herb run", "tree run", "fruit tree", "hardwood", "calquat", "allotment", "flower", "patch", "seeds", "ready", "time tracking", "seed vault", "bank tag", "bank tab", "withdraw", "teleport", "shortest path", "route", "step by step", "guide", "helper", "ironman"}
)
public class FarmingRunGuidePlugin extends Plugin implements PanelActions
{
	private static final Set<String> WATCHED_GROUPS = Set.of("timetracking", "seedvaultkeeper", RunSettingsStore.GROUP, "runelite");

	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;
	@Inject
	private ConfigManager configManager;
	@Inject
	private FarmingRunGuideConfig config;
	@Inject
	private ClientToolbar clientToolbar;
	@Inject
	private OverlayManager overlayManager;
	@Inject
	private ItemManager itemManager;
	@Inject
	private PluginManager pluginManager;
	@Inject
	private Gson gson;
	@Inject
	private FarmRunBankTab bankTab;
	@Inject
	private WithdrawOrderOverlay withdrawOverlay;
	@Inject
	private RunGuide guide;
	@Inject
	private ShortestPathClient shortestPath;
	@Inject
	private PatchOutlineOverlay outlineOverlay;
	@Inject
	private NextItemOverlay nextItemOverlay;
	@Inject
	private RunProgressOverlay progressOverlay;

	private List<Stop> stops;
	private Set<Quest> quests;
	private RunSettingsStore store;
	private TimeTrackingReader timeTracking;
	private PlantableSource plantable;
	private FarmRunPanel panel;
	private NavigationButton navButton;

	/** Client thread only. */
	private Map<Integer, Integer> lastBank;
	private boolean bankOpen;
	private volatile boolean dirty;
	private volatile RunPlan plan = RunPlan.empty();
	private volatile ItemPlan items;
	/** Planned item id to the owned id the bank tab uses for it. */
	private volatile Map<Integer, Integer> resolvedIds = Map.of();
	/** Farming patch objects in the scene, by patch varbit. A patch can be several objects. Client thread only. */
	private final Map<Integer, List<GameObject>> patchObjects = new HashMap<>();
	/** How close (tiles) a patch object must be to the stored patch location to count as that patch. */
	private static final int PATCH_MATCH_TILES = 40;
	/**
	 * Patches where the piece nearest the leprechaun is not the one to click: tiles {dx, dy} from it
	 * to the right piece, as checked in game.
	 */
	private static final Map<String, int[]> OUTLINE_SHIFT = Map.of(
		"farming-guild-allotment-s", new int[]{0, 1},
		"hosidius-allotment-sw", new int[]{0, 1});
	/** How close (tiles) the player must be to a patch to read its state. */
	private static final int NEAR_PATCH_TILES = 20;
	private Set<Integer> patchVarbits = Set.of();
	/** The patch the guide last pointed at, to refresh the panel only when it changes. */
	private String lastGuideKey;

	@Provides
	FarmingRunGuideConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FarmingRunGuideConfig.class);
	}

	@Override
	protected void startUp()
	{
		stops = StopDataLoader.load(gson, FarmingRunGuidePlugin.class.getResourceAsStream("stops.json"));
		quests = questsIn(stops);
		patchVarbits = stops.stream().flatMap(s -> s.getPatches().stream()).map(Patch::getVarbit).collect(Collectors.toSet());
		ProfileConfig profile = new ProfileConfig()
		{
			@Override
			public String get(String group, String key)
			{
				return configManager.getRSProfileConfiguration(group, key);
			}

			@Override
			public void set(String group, String key, String value)
			{
				configManager.setRSProfileConfiguration(group, key, value);
			}
		};
		store = new RunSettingsStore(profile);
		timeTracking = new TimeTrackingReader(profile);
		plantable = new PlantableSource(profile);

		panel = new FarmRunPanel(this);
		navButton = NavigationButton.builder()
			.tooltip("Farming Run Guide")
			.icon(icon())
			.priority(8)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		overlayManager.add(withdrawOverlay);
		overlayManager.add(outlineOverlay);
		overlayManager.add(nextItemOverlay);
		overlayManager.add(progressOverlay);
		dirty = true;
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		overlayManager.remove(withdrawOverlay);
		overlayManager.remove(outlineOverlay);
		overlayManager.remove(nextItemOverlay);
		overlayManager.remove(progressOverlay);
		clientThread.invoke(() ->
		{
			stopGuiding();
			bankTab.close();
			patchObjects.clear();
		});
		lastBank = null;
		plan = RunPlan.empty();
		items = null;
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		boolean open = isBankOpen();
		if (open != bankOpen)
		{
			bankOpen = open;
			dirty = true;
		}
		if (guide.getProgress() != null)
		{
			guideTick();
		}
		if (dirty)
		{
			dirty = false;
			recompute();
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		int varbit = patchVarbit(event.getGameObject());
		if (varbit != -1)
		{
			patchObjects.computeIfAbsent(varbit, v -> new ArrayList<>()).add(event.getGameObject());
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		int varbit = patchVarbit(event.getGameObject());
		if (varbit != -1)
		{
			List<GameObject> list = patchObjects.get(varbit);
			if (list != null)
			{
				list.remove(event.getGameObject());
			}
		}
	}

	private int patchVarbit(GameObject object)
	{
		ObjectComposition def = client.getObjectDefinition(object.getId());
		return def != null && patchVarbits.contains(def.getVarbitId()) ? def.getVarbitId() : -1;
	}

	/** Scene objects that make up this patch: same varbit, near its stored location. */
	private List<GameObject> objectsFor(Patch patch)
	{
		List<GameObject> all = patchObjects.getOrDefault(patch.getVarbit(), List.of());
		List<GameObject> result = new ArrayList<>();
		for (GameObject o : all)
		{
			WorldPoint at = o.getWorldLocation();
			if (at.getPlane() == patch.getLocation().getPlane() && at.distanceTo2D(patch.getLocation()) <= PATCH_MATCH_TILES)
			{
				result.add(o);
			}
		}
		return result;
	}

	/** Close enough to read the patch's varbit: in its region, or near one of its objects. */
	private boolean nearPatch(Patch patch, WorldPoint here)
	{
		if (here.getRegionID() == patch.getRegionId())
		{
			return true;
		}
		return objectsFor(patch).stream().anyMatch(o -> o.getWorldLocation().distanceTo2D(here) <= NEAR_PATCH_TILES);
	}

	/** The piece of the patch to outline: the one nearest the tool leprechaun, else nearest the player. */
	private GameObject outlineFor(Patch patch, WorldPoint here)
	{
		List<GameObject> objects = objectsFor(patch);
		if (objects.isEmpty())
		{
			return null;
		}
		WorldPoint anchor = client.getTopLevelWorldView().npcs().stream()
			.filter(n -> n.getName() != null && n.getName().equalsIgnoreCase("Tool Leprechaun"))
			.map(n -> n.getWorldLocation())
			.filter(l -> l.distanceTo2D(patch.getLocation()) <= PATCH_MATCH_TILES)
			.min(java.util.Comparator.comparingInt(l -> l.distanceTo2D(here)))
			.orElse(here);
		GameObject chosen = objects.stream().min(java.util.Comparator.comparingInt(o -> o.getWorldLocation().distanceTo2D(anchor))).orElse(null);
		int[] shift = OUTLINE_SHIFT.get(patch.getId());
		if (chosen == null || shift == null)
		{
			return chosen;
		}
		WorldPoint target = chosen.getWorldLocation().dx(shift[0]).dy(shift[1]);
		return objects.stream().filter(o -> o != chosen)
			.min(java.util.Comparator.comparingInt(o -> o.getWorldLocation().distanceTo2D(target))).orElse(chosen);
	}

	/** Where to send Shortest Path for an object: beside it, west of its middle, when it is bigger than a tile. */
	private WorldPoint pathTarget(GameObject object)
	{
		if (object.sizeX() <= 1 && object.sizeY() <= 1)
		{
			return object.getWorldLocation();
		}
		net.runelite.api.Point min = object.getSceneMinLocation();
		return WorldPoint.fromScene(client.getTopLevelWorldView(), min.getX() - 1, min.getY() + object.sizeY() / 2,
			object.getWorldLocation().getPlane());
	}

	private boolean composted(Patch patch)
	{
		if (!config.waitForCompost())
		{
			return true;
		}
		String value = configManager.getRSProfileConfiguration("timetracking", patch.timeTrackingKey() + ".compost");
		return value != null && !value.isEmpty();
	}

	// ---- the run ----

	private void guideTick()
	{
		RunProgress progress = guide.getProgress();
		WorldPoint here = client.getLocalPlayer() == null ? null
			: WorldPoint.fromLocalInstance(client, client.getLocalPlayer().getLocalLocation());
		if (here == null)
		{
			return;
		}
		progress.currentStop().ifPresent(stop -> stop.getPatches().stream()
			.filter(p -> nearPatch(p.getPatch(), here))
			.forEach(p ->
			{
				PatchDecoder.Decoded d = PatchDecoder.decode(p.getPatch().getType(), client.getVarbitValue(p.getPatch().getVarbit()));
				progress.onPatchObserved(p.getPatch().getId(), d.getCondition(), d.getStage(), d.getStages(), composted(p.getPatch()));
			}));
		boolean atStop = progress.atStop(here) || progress.currentStop()
			.map(stop -> stop.getPatches().stream().anyMatch(p -> nearPatch(p.getPatch(), here))).orElse(false);
		if (progress.finished())
		{
			stopGuiding();
			bankTab.close();
			dirty = true;
			return;
		}
		PlannedStop stop = progress.currentStop().get();
		Optional<PlannedPatch> patch = progress.currentPatch();
		GameObject patchObject = patch.map(p -> outlineFor(p.getPatch(), here)).orElse(null);
		// Stored patch tiles are approximate; once the real patch is in the scene, aim beside it.
		patch.ifPresent(p -> shortestPath.pathTo(patchObject != null ? pathTarget(patchObject) : p.getPatch().getLocation()));
		guide.setAtStop(atStop);
		guide.setHighlightItems(progress.nextItemIds(atStop));
		guide.setPatchObject(patchObject);

		List<String> lines = new ArrayList<>();
		lines.add("Stop " + progress.stopNumber() + " of " + progress.stopCount() + ": " + stop.getStop().getName());
		if (!atStop && stop.getArrival() != null)
		{
			lines.add("Go: " + stop.getArrival().getLabel());
		}
		patch.ifPresent(p -> lines.add("Next: " + label(p.getPatch().getType()) + ", "
			+ (p.getSeedItemId() == null ? "harvest only" : "plant " + name(p.getSeedItemId()))));
		guide.setLines(lines.toArray(new String[0]));

		String key = stop.getStop().getId() + "/" + patch.map(p -> p.getPatch().getId()).orElse("") + "/" + atStop;
		if (!key.equals(lastGuideKey))
		{
			lastGuideKey = key;
			dirty = true;
		}
	}

	private void stopGuiding()
	{
		if (guide.getProgress() != null)
		{
			shortestPath.clear();
		}
		guide.setProgress(null);
		guide.setPatchObject(null);
		guide.setHighlightItems(Set.of());
		guide.setLines(new String[0]);
		lastGuideKey = null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			if (event.getGameState() == GameState.LOGIN_SCREEN)
			{
				lastBank = null;
				stopGuiding();
			}
			SwingUtilities.invokeLater(() -> panel.update(PanelView.message("Log in to plan a farm run.")));
		}
		if (event.getGameState() == GameState.LOADING)
		{
			patchObjects.clear();
		}
		dirty = true;
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int id = event.getContainerId();
		if (id == InventoryID.BANK)
		{
			Map<Integer, Integer> bank = new HashMap<>();
			for (Item item : event.getItemContainer().getItems())
			{
				if (item.getId() > 0 && item.getQuantity() > 0)
				{
					bank.merge(itemManager.canonicalize(item.getId()), item.getQuantity(), Integer::sum);
				}
			}
			lastBank = bank;
			dirty = true;
		}
		else if (id == InventoryID.INV || id == InventoryID.WORN)
		{
			if (id == InventoryID.INV)
			{
				withdrawOverlay.setInventory(canonicalCounts(InventoryID.INV));
			}
			dirty = true;
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		dirty = true;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (WATCHED_GROUPS.contains(event.getGroup()))
		{
			dirty = true;
		}
	}

	private void recompute()
	{
		if (client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null)
		{
			return;
		}
		long now = Instant.now().getEpochSecond();
		Map<String, PatchStatus> statuses = timeTracking.read(stops, now);
		RunSettings settings = store.loadRun(baseSettings());
		SeedPrefs prefs = store.loadSeedPrefs();
		BaseKit kit = store.loadBaseKit();
		// The kit will be worn on the run, so its staff or tome supplies runes even if not worn yet.
		AccountSnapshot account = ClientAccountState.capture(client, quests, lastBank).alsoWearing(kit.getWorn());
		Optional<Set<Integer>> plantableSet = plantable.read();

		RunPlan newPlan = RunBuilder.build(stops, statuses, settings, prefs, plantableSet, account, now);
		ItemPlan newItems = ItemPlan.of(newPlan, kit, account);
		RunPlan readyPlan = settings.getMode() == RunMode.ANCHORS
			? RunBuilder.build(stops, statuses, settings.withMode(RunMode.EVERYTHING_READY).withTypes(EnumSet.allOf(PatchType.class)),
				prefs, plantableSet, account, now)
			: RunPlan.empty();
		plan = newPlan;
		items = newItems;
		List<Integer> planned = LayoutBuilder.itemsInOrder(newItems);
		Set<Integer> owned = new HashSet<>(lastBank == null ? Set.of() : lastBank.keySet());
		containerCounts(InventoryID.INV).keySet().forEach(id -> owned.add(itemManager.canonicalize(id)));
		wornIds().forEach(id -> owned.add(itemManager.canonicalize(id)));
		List<Integer> resolved = ItemResolver.resolve(planned, owned, ItemVariationMapping::map);
		Map<Integer, Integer> map = new HashMap<>();
		for (int i = 0; i < planned.size(); i++)
		{
			map.put(planned.get(i), resolved.get(i));
		}
		resolvedIds = map;

		PanelView view = buildView(newPlan, newItems, readyPlan, settings, prefs, kit, plantableSet, account, now, statuses);
		SwingUtilities.invokeLater(() -> panel.update(view));
	}

	private LayoutBuilder.Tab resolvedTab(ItemPlan plan, Map<Integer, Integer> ids)
	{
		LayoutBuilder.Tab tab = LayoutBuilder.tab(plan, config.bankLayout());
		int[] resolved = tab.getIds().clone();
		for (int i = 0; i < resolved.length; i++)
		{
			resolved[i] = ids.getOrDefault(resolved[i], resolved[i]);
		}
		return new LayoutBuilder.Tab(resolved, tab.getNumbers(), tab.getAmounts());
	}

	private RunSettings baseSettings()
	{
		Set<PatchType> types = EnumSet.noneOf(PatchType.class);
		if (config.herbs())
		{
			types.add(PatchType.HERB);
		}
		if (config.allotments())
		{
			types.add(PatchType.ALLOTMENT);
		}
		if (config.flowers())
		{
			types.add(PatchType.FLOWER);
		}
		if (config.trees())
		{
			types.add(PatchType.TREE);
		}
		if (config.fruitTrees())
		{
			types.add(PatchType.FRUIT_TREE);
		}
		if (config.hardwoodTrees())
		{
			types.add(PatchType.HARDWOOD_TREE);
		}
		if (config.calquats())
		{
			types.add(PatchType.CALQUAT);
		}
		if (config.hops())
		{
			types.add(PatchType.HOPS);
		}
		return RunSettings.defaults()
			.withTypes(types)
			.withIncludeProtected(config.includeProtected())
			.withReadyWindowMinutes(config.readyWindowMinutes())
			.withAddOnMaxTiles(config.addOnMaxTiles());
	}

	// ---- view ----

	private PanelView buildView(RunPlan plan, ItemPlan items, RunPlan readyPlan, RunSettings settings, SeedPrefs prefs, BaseKit kit,
		Optional<Set<Integer>> plantableSet, AccountSnapshot account, long now, Map<String, PatchStatus> statuses)
	{
		List<String> notices = new ArrayList<>();
		if (!shortestPathEnabled())
		{
			notices.add("Enable the Shortest Path plugin to be guided between stops.");
		}
		if (!bankTab.bankTagsEnabled())
		{
			notices.add("Enable the Bank Tags plugin to get the farm run bank tab.");
		}
		if (plantableSet.isEmpty())
		{
			notices.add("Seed Vault Keeper has not shared its seed list, so every seed in your bank counts.");
		}
		if (!account.isBankKnown())
		{
			notices.add("Open your bank once so the plan knows what you have.");
		}

		String summary = plan.getStops().isEmpty()
			? "Nothing to do right now."
			: plan.getStops().size() + " stops, " + plan.patchCount() + " patches"
				+ (settings.getMode() == RunMode.ANCHORS ? ", " + plan.getStops().stream().flatMap(s -> s.getPatches().stream())
					.filter(PlannedPatch::isAnchor).count() + " anchors" : "");

		List<PanelView.StopRow> stopRows = new ArrayList<>();
		List<String> warnings = new ArrayList<>();
		for (PlannedStop s : plan.getStops())
		{
			List<PanelView.PatchRow> rows = s.getPatches().stream()
				.map(p -> new PanelView.PatchRow(p.getPatch().getId(), patchText(p, now), p.isAnchor(), p.isAddOn()))
				.collect(Collectors.toList());
			stopRows.add(new PanelView.StopRow(s.getStop().getId(), s.getStop().getName(), arrivalText(s), rows));
			if (s.getArrival() == null)
			{
				warnings.add(s.getStop().getName() + ": no way there that you have unlocked.");
			}
		}
		for (Shortfall f : plan.getShortfalls())
		{
			warnings.add(name(f.getItemId()) + ": need " + f.getNeeded() + ", have " + f.getHave() + ". The rest get the next best seed.");
		}
		if (!items.fitsInventory())
		{
			warnings.add("Inventory full: " + items.inventorySlots() + " of 28 slots.");
		}

		List<PanelView.PatchRow> excluded = new ArrayList<>();
		for (Stop s : stops)
		{
			for (Patch p : s.getPatches())
			{
				if (settings.getExcludedPatches().contains(p.getId()))
				{
					excluded.add(new PanelView.PatchRow(p.getId(), p.getName(), false, false));
				}
			}
		}
		// Ready patches by type, in route order. A type anchored with nothing ready still shows, so it can be unticked.
		Map<PatchType, List<PanelView.PatchRow>> readyByType = new EnumMap<>(PatchType.class);
		settings.getAnchorTypes().forEach(t -> readyByType.put(t, new ArrayList<>()));
		for (PlannedStop s : readyPlan.getStops())
		{
			for (PlannedPatch p : s.getPatches())
			{
				PatchType type = p.getPatch().getType();
				boolean anchor = settings.getAnchors().contains(p.getPatch().getId()) || settings.getAnchorTypes().contains(type);
				readyByType.computeIfAbsent(type, t -> new ArrayList<>())
					.add(new PanelView.PatchRow(p.getPatch().getId(), p.getPatch().getName(), anchor, false));
			}
		}
		List<PanelView.AnchorGroup> anchorGroups = new ArrayList<>();
		readyByType.forEach((type, rows) ->
			anchorGroups.add(new PanelView.AnchorGroup(type, plural(type), settings.getAnchorTypes().contains(type), rows)));

		List<String> itemLines = new ArrayList<>();
		if (!items.getWorn().isEmpty())
		{
			itemLines.add("Wear: " + names(items.getWorn()));
		}
		if (!items.getKitInventory().isEmpty())
		{
			itemLines.add("First row: " + names(items.getKitInventory()));
		}
		for (ItemLine l : items.getTeleports())
		{
			itemLines.add(l.getQuantity() + " x " + name(l.getItemId()));
		}
		Map<Integer, Integer> seedTotals = new java.util.LinkedHashMap<>();
		items.getSeeds().forEach(l -> seedTotals.merge(l.getItemId(), l.getQuantity(), Integer::sum));
		seedTotals.forEach((id, qty) -> itemLines.add(qty + " x " + name(id)));

		List<String> missing = new ArrayList<>();
		if (bankOpen && !plan.getStops().isEmpty())
		{
			for (ItemLine l : InventoryCheck.missing(items, containerCounts(InventoryID.INV), wornIds()))
			{
				missing.add("Missing " + l.getQuantity() + " x " + name(l.getItemId()));
			}
			if (missing.isEmpty())
			{
				missing.add("You have everything.");
			}
		}

		List<PanelView.SeedChoiceRow> seedRows = new ArrayList<>();
		// Every patch the run could include, not only the ones planned now: a choice is made before
		// the patches are ready (a herb run's seed is picked while the herbs still grow).
		Map<PatchType, boolean[]> groups = new EnumMap<>(PatchType.class);
		for (Stop stop : stops)
		{
			for (Patch p : stop.getPatches())
			{
				boolean protectedHere = p.isProtectedPatch() && RequirementChecker.met(p.getProtectedBy(), account);
				boolean wanted = settings.getTypes().contains(p.getType()) || (settings.isIncludeProtected() && protectedHere);
				if (wanted && !settings.getExcludedPatches().contains(p.getId()))
				{
					groups.computeIfAbsent(p.getType(), t -> new boolean[2])[protectedHere ? 0 : 1] = true;
				}
			}
		}
		groups.forEach((type, g) ->
		{
			List<Seed> candidates = SeedChooser.candidates(type, plantableSet, account);
			// One seed (calquat) or none: nothing to choose.
			if (candidates.size() <= 1)
			{
				return;
			}
			List<PanelView.SeedOption> options = candidates.stream()
				.map(c -> new PanelView.SeedOption(c.getItemId(), c.getName())).collect(Collectors.toList());
			if (g[0])
			{
				seedRows.add(new PanelView.SeedChoiceRow(type, label(type) + " (protected)", true, options,
					selected(prefs.getProtectedChoice().get(type), candidates)));
			}
			if (g[1])
			{
				seedRows.add(new PanelView.SeedChoiceRow(type, label(type), false, options,
					selected(prefs.getRegularChoice().get(type), candidates)));
			}
		});

		String kitSummary = kit.getWorn().isEmpty() && kit.getInventory().isEmpty()
			? "Not set. Put on your farm run gear and your first inventory row, then press the button."
			: kit.getWorn().size() + " worn, " + kit.getInventory().size() + " in the first row.";

		List<String> notSeen = plan.getNotSeen().stream().map(Patch::getName).collect(Collectors.toList());
		Set<String> planned = plan.getStops().stream().flatMap(s -> s.getPatches().stream())
			.map(p -> p.getPatch().getId()).collect(Collectors.toSet());
		List<String> growing = stops.stream().flatMap(s -> s.getPatches().stream())
			.filter(p -> settings.getTypes().contains(p.getType()) || (settings.isIncludeProtected() && p.isProtectedPatch()))
			.filter(p -> !planned.contains(p.getId()) && !settings.getExcludedPatches().contains(p.getId()))
			.filter(p -> statuses.getOrDefault(p.getId(), PatchStatus.unknown()).getCondition() == PatchCondition.GROWING)
			.sorted(java.util.Comparator.comparingLong(p -> statuses.get(p.getId()).getReadyAtEpochSec()))
			.map(p -> p.getName() + ": ready in " + duration(statuses.get(p.getId()).getReadyAtEpochSec() - now))
			.collect(Collectors.toList());
		boolean running = guide.getProgress() != null;
		String runText = running ? String.join(". ", guide.getLines()) : "";
		return new PanelView(notices, settings.getMode(), summary, bankOpen, running, runText, stopRows, excluded, anchorGroups,
			notSeen, growing, itemLines, warnings, missing, seedRows, kitSummary,
			!settings.getRouteOrder().isEmpty() || !settings.getPatchOrder().isEmpty());
	}

	private static String duration(long seconds)
	{
		long mins = Math.max(1, (seconds + 59) / 60);
		if (mins < 60)
		{
			return mins + " min";
		}
		long hours = mins / 60;
		if (hours < 24)
		{
			return hours + " h " + (mins % 60) + " min";
		}
		return (hours / 24) + " d " + (hours % 24) + " h";
	}

	private static int selected(Integer preferred, List<Seed> candidates)
	{
		if (preferred != null && candidates.stream().anyMatch(c -> c.getItemId() == preferred))
		{
			return preferred;
		}
		return candidates.get(0).getItemId();
	}

	private String patchText(PlannedPatch p, long now)
	{
		String status;
		switch (p.getStatus().getCondition())
		{
			case HARVESTABLE:
				status = "ready";
				break;
			case GROWING:
				long mins = Math.max(1, (p.getStatus().getReadyAtEpochSec() - now + 59) / 60);
				status = "ready in " + mins + " min";
				break;
			case DISEASED:
				status = "diseased";
				break;
			case DEAD:
				status = "dead";
				break;
			default:
				status = "empty";
				break;
		}
		String seed = p.getSeedItemId() == null ? "nothing to plant" : name(p.getSeedItemId());
		return label(p.getPatch().getType()) + ": " + status + ", " + seed;
	}

	private static String arrivalText(PlannedStop s)
	{
		if (s.getArrival() == null)
		{
			return "No way there found";
		}
		String suffix = "";
		if (s.getAvailability() == Availability.MISSING_ITEM)
		{
			suffix = " (not in your bank)";
		}
		else if (s.getAvailability() == Availability.MISSING_RUNES)
		{
			suffix = " (missing runes)";
		}
		else if (s.getAvailability() == Availability.BANK_UNKNOWN)
		{
			suffix = " (open your bank to check)";
		}
		return s.getArrival().getLabel() + suffix;
	}

	private static String label(PatchType type)
	{
		switch (type)
		{
			case HERB:
				return "Herb";
			case ALLOTMENT:
				return "Allotment";
			case FLOWER:
				return "Flower";
			case TREE:
				return "Tree";
			case FRUIT_TREE:
				return "Fruit tree";
			case HARDWOOD_TREE:
				return "Hardwood";
			case HOPS:
				return "Hops";
			default:
				return "Calquat";
		}
	}

	private static String plural(PatchType type)
	{
		switch (type)
		{
			case HERB:
				return "Herbs";
			case ALLOTMENT:
				return "Allotments";
			case FLOWER:
				return "Flowers";
			case TREE:
				return "Trees";
			case FRUIT_TREE:
				return "Fruit trees";
			case HARDWOOD_TREE:
				return "Hardwood trees";
			case HOPS:
				return "Hops";
			default:
				return "Calquats";
		}
	}

	private String name(int itemId)
	{
		return itemManager.getItemComposition(itemId).getName();
	}

	private String names(List<Integer> ids)
	{
		return ids.stream().map(this::name).collect(Collectors.joining(", "));
	}

	// ---- client reads ----

	private boolean isBankOpen()
	{
		Widget w = client.getWidget(InterfaceID.Bankmain.ITEMS);
		return w != null && !w.isHidden();
	}

	private Map<Integer, Integer> containerCounts(int containerId)
	{
		Map<Integer, Integer> counts = new HashMap<>();
		ItemContainer c = client.getItemContainer(containerId);
		if (c != null)
		{
			for (Item i : c.getItems())
			{
				if (i.getId() > 0)
				{
					counts.merge(i.getId(), i.getQuantity(), Integer::sum);
				}
			}
		}
		return counts;
	}

	private Map<Integer, Integer> canonicalCounts(int containerId)
	{
		Map<Integer, Integer> counts = new HashMap<>();
		containerCounts(containerId).forEach((id, qty) -> counts.merge(itemManager.canonicalize(id), qty, Integer::sum));
		return counts;
	}

	private Set<Integer> wornIds()
	{
		return containerCounts(InventoryID.WORN).keySet();
	}

	boolean shortestPathEnabled()
	{
		return pluginManager.getPlugins().stream()
			.anyMatch(p -> p.getClass().getSimpleName().equals("ShortestPathPlugin") && pluginManager.isPluginEnabled(p));
	}

	private static Set<Quest> questsIn(List<Stop> stops)
	{
		Set<Quest> result = new HashSet<>();
		List<Requirement> reqs = new ArrayList<>();
		for (Stop s : stops)
		{
			s.getPatches().stream().filter(Patch::isProtectedPatch).forEach(p -> reqs.add(p.getProtectedBy()));
			s.getArrivals().forEach(a -> reqs.addAll(a.getRequirements()));
		}
		for (Requirement r : reqs)
		{
			if (r.getKind() == RequirementKind.QUEST)
			{
				result.add(Quest.valueOf(r.getKey()));
			}
		}
		return result;
	}

	// ---- panel actions (Swing thread) ----

	private RunSettings storedRun()
	{
		return store.loadRun(baseSettings());
	}

	@Override
	public void setMode(RunMode mode)
	{
		store.saveRun(storedRun().withMode(mode));
		dirty = true;
	}

	@Override
	public void setExcluded(String patchId, boolean excluded)
	{
		RunSettings s = storedRun();
		Set<String> set = new LinkedHashSet<>(s.getExcludedPatches());
		if (excluded)
		{
			set.add(patchId);
		}
		else
		{
			set.remove(patchId);
		}
		store.saveRun(s.withExcludedPatches(set));
		dirty = true;
	}

	@Override
	public void setAnchor(String patchId, boolean anchor)
	{
		RunSettings s = storedRun();
		Set<String> set = new LinkedHashSet<>(s.getAnchors());
		if (anchor)
		{
			set.add(patchId);
		}
		else
		{
			set.remove(patchId);
		}
		store.saveRun(s.withAnchors(set));
		dirty = true;
	}

	@Override
	public void setAnchorType(PatchType type, boolean anchor)
	{
		RunSettings s = storedRun();
		Set<PatchType> set = EnumSet.noneOf(PatchType.class);
		set.addAll(s.getAnchorTypes());
		if (anchor)
		{
			set.add(type);
		}
		else
		{
			set.remove(type);
		}
		store.saveRun(s.withAnchorTypes(set));
		dirty = true;
	}

	@Override
	public void moveStop(String stopId, boolean up)
	{
		if (guide.getProgress() != null)
		{
			return;
		}
		RunSettings s = storedRun();
		List<String> order = new ArrayList<>(s.getRouteOrder());
		stops.stream().map(Stop::getId).filter(id -> !order.contains(id)).forEach(order::add);
		List<String> planned = plan.getStops().stream().map(p -> p.getStop().getId()).collect(Collectors.toList());
		int i = planned.indexOf(stopId);
		int j = up ? i - 1 : i + 1;
		if (i < 0 || j < 0 || j >= planned.size())
		{
			return;
		}
		String neighbour = planned.get(j);
		order.remove(stopId);
		int at = order.indexOf(neighbour);
		order.add(up ? at : at + 1, stopId);
		store.saveRun(s.withRouteOrder(order));
		dirty = true;
	}

	@Override
	public void movePatch(String patchId, boolean up)
	{
		if (guide.getProgress() != null)
		{
			return;
		}
		Optional<PlannedStop> stop = plan.getStops().stream()
			.filter(s -> s.getPatches().stream().anyMatch(p -> p.getPatch().getId().equals(patchId))).findFirst();
		if (stop.isEmpty())
		{
			return;
		}
		RunSettings s = storedRun();
		List<String> order = new ArrayList<>(s.getPatchOrder());
		stops.stream().flatMap(st -> st.getPatches().stream()).map(Patch::getId).filter(id -> !order.contains(id)).forEach(order::add);
		List<String> planned = stop.get().getPatches().stream().map(p -> p.getPatch().getId()).collect(Collectors.toList());
		int i = planned.indexOf(patchId);
		int j = up ? i - 1 : i + 1;
		if (j < 0 || j >= planned.size())
		{
			return;
		}
		String neighbour = planned.get(j);
		order.remove(patchId);
		int at = order.indexOf(neighbour);
		order.add(up ? at : at + 1, patchId);
		store.saveRun(s.withPatchOrder(order));
		dirty = true;
	}

	@Override
	public void resetOrder()
	{
		if (guide.getProgress() != null)
		{
			return;
		}
		store.saveRun(storedRun().withRouteOrder(List.of()).withPatchOrder(List.of()));
		dirty = true;
	}

	@Override
	public void setSeedChoice(PatchType type, boolean protectedGroup, int itemId)
	{
		SeedPrefs prefs = store.loadSeedPrefs();
		Map<PatchType, Integer> p = new EnumMap<>(PatchType.class);
		Map<PatchType, Integer> r = new EnumMap<>(PatchType.class);
		p.putAll(prefs.getProtectedChoice());
		r.putAll(prefs.getRegularChoice());
		(protectedGroup ? p : r).put(type, itemId);
		store.saveSeedPrefs(new SeedPrefs(p, r));
		dirty = true;
	}

	@Override
	public void captureKit()
	{
		clientThread.invoke(() ->
		{
			List<Integer> worn = new ArrayList<>(wornIds());
			List<Integer> firstRow = new ArrayList<>();
			ItemContainer inv = client.getItemContainer(InventoryID.INV);
			if (inv != null)
			{
				for (int slot = 0; slot < 4; slot++)
				{
					Item item = inv.getItem(slot);
					if (item != null && item.getId() > 0)
					{
						firstRow.add(item.getId());
					}
				}
			}
			store.saveBaseKit(new BaseKit(worn, firstRow));
			dirty = true;
		});
	}

	@Override
	public void startRun()
	{
		clientThread.invoke(() ->
		{
			ItemPlan current = items;
			RunPlan currentPlan = plan;
			if (current == null || currentPlan.getStops().isEmpty() || !isBankOpen())
			{
				return;
			}
			LayoutBuilder.Tab tab = resolvedTab(current, resolvedIds);
			Set<Integer> tabItems = new HashSet<>();
			for (int id : tab.getIds())
			{
				if (id > 0)
				{
					tabItems.add(id);
				}
			}
			withdrawOverlay.setInventory(canonicalCounts(InventoryID.INV));
			withdrawOverlay.setTab(tab);
			bankTab.open(tab.getIds(), tabItems);
			guide.setProgress(new RunProgress(currentPlan));
			guideTick();
			dirty = true;
		});
	}

	@Override
	public void endRun()
	{
		clientThread.invoke(() ->
		{
			stopGuiding();
			bankTab.close();
			dirty = true;
		});
	}

	@Override
	public void skipPatch()
	{
		clientThread.invoke(() ->
		{
			if (guide.getProgress() != null)
			{
				guide.getProgress().skipPatch();
				guideTick();
			}
		});
	}

	@Override
	public void skipStop()
	{
		clientThread.invoke(() ->
		{
			if (guide.getProgress() != null)
			{
				guide.getProgress().skipStop();
				guideTick();
			}
		});
	}

	private static BufferedImage icon()
	{
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(110, 70, 40));
		g.fillRect(2, 11, 12, 4);
		g.setColor(new Color(70, 170, 60));
		g.fillRect(7, 4, 2, 8);
		g.fillOval(2, 3, 6, 4);
		g.fillOval(8, 1, 6, 4);
		g.dispose();
		return img;
	}
}
