![Shortest Path leading from the Tree Gnome Village spirit tree to the outlined fruit tree patch](docs/images/banner.png)

# Farming Run Guide

**Plan a farm run in one click, grab everything in the right order, and get walked from patch to patch.**

Farming Run Guide reads what Time Tracking already knows about your patches, works out which ones are worth visiting right now, and builds a bank tab with exactly what you need, laid out in the order you will use it. During the run it points Shortest Path at the next patch, outlines the next item to use, and moves on by itself as you plant.

It only plans, highlights and draws paths. It never clicks anything for you.

## Getting started

1. Install [Shortest Path](https://runelite.net/plugin-hub/show/shortest-path) from the Plugin Hub, and keep the built-in Time Tracking and Bank Tags plugins on.
2. Visit each patch you farm once, so Time Tracking knows what is growing there. The panel lists any patch it has not seen yet.
3. Put on your farm run gear with your first inventory row (rune pouch, secateurs, spade, coins) in place, and press **Use my current setup** at the bottom of the panel. You only do this once.
4. Open your bank once, so the plan knows which seeds and teleports you have.
5. Check the seed choices in the panel, then press **Start run** with your bank open.

## How a run works

### 1. Plan

The side panel suggests a run as soon as you log in: every stop in route order, the teleport it uses, and each patch with its state and the seed going in. Untick a patch to leave it out. Move a stop earlier or later with its arrows, or a patch earlier or later within its stop. **Reset order** puts both back to the default. The order is fixed once a run starts. Further down are what to take from the bank, your seed choices, every patch still growing with when it will be ready, and any patch Time Tracking has not seen yet.

<p>
<img src="docs/images/panel-plan-top.png" alt="The side panel before a run: run mode, the route with a teleport per stop, and each patch with its state and seed" width="260" align="top">
<img src="docs/images/panel-plan-bottom.png" alt="Further down the panel: what to take from the bank, seed choices, what is still growing, patches not seen yet and the base kit" width="260" align="top">
</p>

### 2. Bank

Press **Start run** with your bank open and a "farm run" tab opens, numbered in withdraw order:

1. your worn kit,
2. your first inventory row,
3. the teleport items the route uses,
4. the seeds and saplings, in the order you will plant them.

![The farm run bank tab with every slot numbered in withdraw order](docs/images/bank-tab.png)

Before you leave, the panel lists anything still missing from your inventory, and warns you if the run needs more than 28 slots. Seeds come from your bank only, never the seed vault.

### 3. Run

<img src="docs/images/side-panel.png" alt="The side panel during a run, with the current stop and Skip patch, Skip stop and End run" width="240" align="right">

- Shortest Path draws the way to the next stop, teleports included.
- The teleport to use next, or the seed to plant, is outlined in your inventory.
- The patch is outlined in the world.
- A small box shows the stop you are on and what to do there.
- Plant, and the run moves on by itself.
- **Skip patch**, **Skip stop** and **End run** are in the side panel.

<br clear="right">

<p>
<img src="docs/images/patch.png" alt="At the Civitas illa Fortis herb patch: the patch is outlined and the Kwuarm seed is outlined in the inventory" width="360" align="top">
<img src="docs/images/patch-next.png" alt="After planting: the box names the next stop and Shortest Path marks the Civitas illa Fortis Teleport" width="262" align="top">
</p>

![Shortest Path leading the last few tiles to the outlined Ardougne herb patch](docs/images/arrival.png)

## Choosing what to visit

- **Everything ready** (the default). Every patch of the types you ticked that is ready now, or will be within a few minutes, in one route. Herbs, fruit trees, calquats and anything else share the same run: Catherby herb and fruit tree are one stop.
- **Anchors.** Tick the patches the run is really for, say the calquats and the hardwood trees, and any ready patch a short walk from them is added for you. Tick a type's heading instead, say Hops, and every hops patch is an anchor whenever it is ready, this run and every run after. The Kastori fruit tree comes along with the Kastori calquat, Brimhaven with Tai Bwo Wannai.
- **Protected patches.** Disease-free patches you have unlocked (Hosidius with the Kourend & Kebos easy diary, Troll Stronghold, Weiss, Harmony, the Farming Guild allotments, the Falador Park tree) get their own seed choice. Put ranarrs on the protected herb patches and irits everywhere else. The "Protected patches" setting adds them to a run even when their patch type is off.

Patches with nothing to harvest and nothing to plant are skipped. With [Seed Vault Keeper](https://github.com/salamaki-hc/seed-vault-keeper) installed, only the seeds you marked for planting are offered. Seeds it doesn't track, like hops, are offered as normal.

## Patches it covers

| Type | Patches |
|---|---|
| Herbs | 10, including the Farming Guild, Troll Stronghold, Weiss and Harmony |
| Allotments | 17, including Prifddinas and Harmony |
| Flowers | 9 |
| Trees | 7, including the Farming Guild and Auburnvale |
| Fruit trees | 7, including Lletya and the Farming Guild |
| Hardwood trees | 4: Fossil Island and Avium Savannah |
| Calquats | 3: Tai Bwo Wannai, Kastori and the Great Conch |
| Hops | 4: Lumbridge, Seers' Village, Yanille and Aldarin. Off by default. |

Not covered yet: the Entrana hops patch, bushes, cactus, mushroom, belladonna, seaweed, celastrus, redwood, spirit trees, crystal, anima and hespori.

## What it needs

| Plugin | Why |
|---|---|
| Time Tracking (built in) | Where patch states come from. Visit a patch once so it is known. |
| Bank Tags (built in) | The farm run bank tab. |
| Shortest Path (Plugin Hub) | The path to each stop. Without it the run still works, you just find your own way. |
| Seed Vault Keeper (Plugin Hub, optional) | Limits its seeds to the ones you marked for planting. |

## Settings

| Setting | Default | What it does |
|---|---|---|
| Herbs, Allotments, Flowers, Trees, Fruit trees, Hardwood trees, Calquats | on | Patch types a run includes |
| Hops | off | Include hops patches. Hops take 4 seeds; jute, flax, hemp and cotton take 3. |
| Protected patches | on | Add unlocked disease-free patches even when their type is off |
| Ready within | 10 min | Include patches that will be ready this soon |
| Add-on walk (tiles) | 120 | In anchor runs, how far from an anchor a ready patch can be and still be added |
| Bank tab layout | Zig-zag | Zig-zag puts your worn items in one two-row block and zig-zags the rest from the third row, like Inventory Setups. Rows puts each group on its own rows |
| Wait for compost | on | A planted patch counts as done only once Time Tracking has seen it composted |

Run mode, anchors, left-out patches, stop and patch order, seed choices and your kit are set from the side panel and saved per account.

## Troubleshooting

- **A patch is missing from the run.** If it is under "Not seen yet", walk past it once. If it is under "Growing", it is not ready yet. Check its patch type is ticked in the settings, and that you have not unticked it in the panel.
- **No path is drawn.** Install and turn on Shortest Path. The panel says so when it is off.
- **Start run does nothing.** Open your bank first, and turn on the built-in Bank Tags plugin.
- **A stop says "No way there found".** None of its teleports are unlocked or in your bank. Walk there, or skip the stop.
- **The run does not move on after planting.** With "Wait for compost" on, the patch counts as done once you have composted it. Turn the setting off if you never compost.

## Feedback

Found a bug or a patch in the wrong place? [Open an issue](https://github.com/salamaki-hc/farming-run-guide/issues). Changes in each version are in the [changelog](CHANGELOG.md).
