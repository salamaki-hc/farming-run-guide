![Shortest Path leading from the Tree Gnome Village spirit tree to the outlined fruit tree patch](docs/images/banner.png)

# Farming Run Guide

**Plan a farm run in one click, grab everything in the right order, and get walked from patch to patch.**

Farming Run Guide reads what Time Tracking already knows about your patches, works out which ones are worth visiting right now, and builds a bank tab with exactly what you need for the run, laid out in the order you will use it. During the run it points Shortest Path at the next patch, highlights the next item to use, and moves on by itself as you plant.

## Two kinds of run

- **Everything ready.** Every patch of the types you ticked that is ready now, or will be within a few minutes, in one route. Herbs, fruit trees, calquats and anything else can sit in the same run: Catherby herb and fruit tree are one stop.
- **Anchors.** Pick the patches the run is really for, say the two calquats and the hardwood trees, and any ready patch a short walk from them is added for you. The Kastori fruit tree comes along with the Kastori calquat, Brimhaven with Tai Bwo Wannai.

Patches with nothing to harvest and nothing to plant are skipped.

<p>
<img src="docs/images/panel-plan-top.png" alt="The side panel before a run: run mode, the route with a teleport per stop, and each patch with its state and seed" width="260" align="top">
<img src="docs/images/panel-plan-bottom.png" alt="Further down the panel: what to take from the bank, seed choices, what is still growing, patches not seen yet and the base kit" width="260" align="top">
</p>

Further down, the panel lists what to take from the bank, your seed choices, every patch that is still growing with when it will be ready, and any patch Time Tracking has not seen yet.

## Protected patches get their own seed

Disease-free patches you have unlocked (Hosidius with the Kourend easy diary, Troll Stronghold, Weiss, Harmony, the Farming Guild allotments, the Falador Park tree) are their own group with their own seed choice. Put ranarrs on the protected herb patches and irits everywhere else. "Protected patches" adds them to a run even when their patch type is off.

## The bank tab

Press **Start run** with your bank open and a "farm run" tab opens, numbered in withdraw order and laid out in zig-zag blocks by default:

1. your worn kit,
2. your first inventory row (rune pouch, secateurs, spade, coins),
3. the teleport items the route uses,
4. the seeds and saplings, in the order you will plant them.

![The farm run bank tab with every slot numbered in withdraw order](docs/images/bank-tab.png)

Set your kit once with **Use my current setup** while wearing your gear with the first row in your inventory. The panel shows what is still missing from your inventory before you leave, and warns you if the run needs more than 28 slots. Seeds come from your bank only, never the seed vault.

## During the run

<img src="docs/images/side-panel.png" alt="The side panel during a run, with the current stop and Skip patch, Skip stop and End run" width="240" align="right">

- Shortest Path draws the way to the next patch, teleports included.
- The teleport to use next, or the seed to plant, is outlined in your inventory.
- The patch is outlined in the world.
- A small box shows the stop you are on and what to do there.
- **Skip patch**, **Skip stop** and **End run** are in the side panel.

<br clear="right">

Walk up to the patch and it is outlined, with the seed to plant outlined in your inventory. Plant it and the box moves on, with Shortest Path showing the teleport to the next stop.

<p>
<img src="docs/images/patch.png" alt="At the Civitas illa Fortis herb patch: the patch is outlined and the Kwuarm seed is outlined in the inventory" height="240" align="top">
<img src="docs/images/patch-next.png" alt="After planting: the box names the next stop and Shortest Path marks the Civitas illa Fortis Teleport" height="240" align="top">
</p>

![Shortest Path leading the last few tiles to the outlined Ardougne herb patch](docs/images/arrival.png)

<p>
<img src="docs/images/inventory.png" alt="The Digsite pendant outlined in the inventory as the next teleport" width="240">
<img src="docs/images/inventory-seed.png" alt="The Kwuarm seed outlined in the inventory as the next item to plant" width="240">
</p>

## What it needs

| Plugin | Why |
|---|---|
| Time Tracking (built in) | Where patch states come from. Visit a patch once so it is known. |
| Bank Tags (built in) | The farm run bank tab. |
| Shortest Path (Plugin Hub) | The path to each stop. Without it the run still works, you just find your own way. |
| Seed Vault Keeper (Plugin Hub, optional) | Limits seeds to the ones you marked for planting. |

## Settings

| Setting | Default | What it does |
|---|---|---|
| Herbs, Allotments, Flowers, Trees, Fruit trees, Hardwood trees, Calquats | on | Patch types a run includes |
| Protected patches | on | Add unlocked disease-free patches even when their type is off |
| Ready within | 10 min | Include patches that will be ready this soon |
| Add-on walk (tiles) | 120 | In anchor runs, how far from an anchor a ready patch can be and still be added |
| Bank tab layout | Zig-zag | Zig-zag puts your worn items in one two-row block and zig-zags the rest from the third row, like Inventory Setups. Rows puts each group on its own rows |
| Wait for compost | on | A planted patch counts as done only once Time Tracking has seen it composted |

Run mode, anchors, left-out patches, route order, seed choices and your kit are set from the side panel and saved per account.

It only plans, highlights and draws paths. It never clicks anything for you.
