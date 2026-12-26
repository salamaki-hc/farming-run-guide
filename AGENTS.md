# Guided Farm Runs: agent notes

This file is ours: keep it current as the project changes.

[RUNELITE_GUIDELINES.md](RUNELITE_GUIDELINES.md) holds the RuneLite plugin template's own agent guidelines, copied verbatim. Follow them, but never edit that file. If upstream changes, replace it whole with the new upstream copy.

The workspace rules in `../../AGENTS.md` (git account, `gh` only through the salamaki-hc config) also apply.

## What the plugin does

A RuneLite Plugin Hub plugin that makes starting a farm run take about two clicks. It reads the patch states Time Tracking saved, picks the patches worth visiting, builds a bank tab laid out in withdraw order, and guides the run stop by stop. It only plans, highlights and draws paths. It never clicks anything.

- Two run modes: **everything ready** (every actionable patch of the ticked types) and **anchors** (patches the user marks, plus ready add-ons a short walk away).
- Protected (disease-free) patches are their own group with their own seed choice.
- "Start run" at an open bank writes and opens a bank tag of its own (`guided-farm-runs`): worn kit, first inventory row, teleports, then seeds in order of use.
- During the run: Shortest Path to the next stop, the next item outlined in the inventory, the patch outlined in the world, a progress box.

## Code map

All under `src/main/java/com/salamaki/guidedfarmruns/`. Most logic is pure and unit tested without a client.

- `model/`: `Stop`, `Patch`, `PatchType`, `ArrivalMethod`, `WalkLink`, `Requirement`. A stop is a cluster of patches visited together, with ordered arrival methods.
- `data/StopDataLoader` reads the bundled `src/main/resources/com/salamaki/guidedfarmruns/stops.json`: every stop, its patches with world points, arrival methods with requirements, walk links and master-route position. Hand-curated from the OSRS Wiki and checked in game. `StopDataIntegrityTest` guards it.
- `state/`: `TimeTrackingReader` reads Time Tracking's saved RS profile config (group `timetracking`), `GrowthPredictor` predicts each patch's state now. `RlPatchDecoder`, `RlPatchState`, `RlCropState` and `RlProduce` are ported from RuneLite's Time Tracking plugin and keep its BSD copyright headers.
- `account/`: quest, diary, item and rune checks (`RequirementChecker`, `ClientAccountState`, `ElementalRunes`), snapshotted into `AccountSnapshot`.
- `seeds/`: `SeedChooser` picks a seed per patch type, regular and protected. `PlantableSource` reads Seed Vault Keeper's published set (see below).
- `run/`: `RunBuilder` turns stops, patch states and settings into a `RunPlan`. `RunSettingsStore` saves mode, anchors (single patches and whole types), left-out patches, stop and patch order, seed choices and kit per account.
- `items/`: `ItemPlan`, `ItemResolver` (planned ids to the exact items owned), `LayoutBuilder` (the bank tab grid, zig-zag or rows), `BaseKit`, `InventoryCheck`, `TeleportItems`.
- `bank/FarmRunBankTab` registers and opens the bank tag. `CoreBankTagStore` does it through the core Bank Tags plugin, behind `BankTagStore` so tests can check that no other tag is touched.
- `guide/`: `RunGuide` and `RunProgress` follow the run, `ShortestPathClient` drives Shortest Path, plus the outline and progress overlays.
- `ui/`: `FarmRunPanel` renders a `PanelView` and sends `PanelActions` back. `WithdrawOrderOverlay` numbers the bank tab slots.
- `GuidedFarmRunsPlugin` wires it all up.

## Design decisions

These came from the original design work. The specs and plans themselves are not kept in the repo.

- **Master route, filtered per run.** One ordered list of every stop, reorderable by the user. A run is that list with unvisited stops removed, so the order and the bank layout stay familiar from run to run. Solving the best order per run was rejected because the order would change for no visible reason.
- **Actionable patches:** ready, dead, diseased, or empty with something to plant, or growing but predicted ready within the "Ready within" window. A patch with nothing to harvest and nothing to plant is skipped.
- **Seeds come from the bank only**, never the seed vault. Seed Vault Keeper decides what goes to the bank.
- **Every item line is concrete:** the exact teleport item the player owns, never "a Lumbridge teleport".
- **Out of scope:** reminders (Time Tracking does that), compost, protection payments, step-by-step farming instructions, presets.
- **Shortest Path** is driven only through its `PluginMessage` API (namespace `shortestpath`, messages `path` with `target`, and `clear`). Without it the run still works with outlines only.
- **The bank tab** is the plugin's own and is rewritten every run. Its tag, `guided-farm-runs`, is named after the plugin so it cannot clash with a tag a player made. Never write or clear any other tag or layout, and never remove tags from items: the tab's items are only registered in memory. It reaches `TagManager` and `LayoutManager` through the core Bank Tags plugin's injector, the same way the Boat Upgrades hub plugin does. It also clears the Bank Tag Layouts hub plugin's saved layout for the tag (group `banktaglayouts`, key `layout_guided-farm-runs`), because that plugin draws its own layout over the core one. Hub reviewers may question both: be ready to explain them.
- **Icons:** the 16×16 sidebar icon is drawn in code (`GuidedFarmRunsPlugin.icon()`). The Hub `icon.png` is 48×72.

## Seed Vault Keeper link

Seed Vault Keeper (`../seed-vault-keeper`, 0.2.1 and later) writes the seed and sapling ids worth planting to RS profile config group `seedvaultkeeper`, key `plantable`, comma-separated and ascending. From 0.2.2 it also writes key `tracked` in the same format: every seed and sapling id it has a say over (its contract seeds), whatever their mode. `PlantableSource` reads both and the plugin listens for `ConfigChanged`. The `plantable` filter applies only to ids in `tracked`, so a seed Seed Vault Keeper does not track, like hops, stays a candidate. Without `tracked` (an older Seed Vault Keeper), only `plantable` seeds count, as before. If `plantable` is missing, every seed in the bank is a candidate. The two plugins never call each other's code. Never change these keys or their format on one side without the other.

## Config compatibility

The config group is `guidedfarmruns`. The plugin was renamed twice before it was published, from Farm Run Planner (group `farmrunplanner`) and then Farming Run Guide (group `farmingrunguide`), so no migration was written for either. Another Hub plugin now uses the `farmingrunguide` group: never read or write it. Once the plugin is on the Plugin Hub, never rename the group or a key without a migration, because players would lose their saved run settings, seed choices and kit.

## README and screenshots

The README is the plugin's page on GitHub, where players land from the Plugin Hub. It describes the plugin for players, so keep it in step with the code:

- A change that adds or renames a setting, panel section, patch type or step in the run updates the README in the same commit: the Settings table, "Patches it covers" (counts come from `stops.json`), "Getting started" and "Troubleshooting" as needed.
- The panel's own messages are the source for Troubleshooting. Quote them as the panel shows them.

Screenshots live in `docs/images/`. They come from the game, taken by the user (never by driving the client). Keep other plugins' overlays out of frame or cropped away, since readers cannot tell them apart from ours. Retake a shot when the part of the UI it shows changes.

| File | Shows |
|---|---|
| `banner.png` | Shortest Path from the Tree Gnome Village spirit tree to the outlined fruit tree, with the progress box |
| `panel-plan-top.png`, `panel-plan-bottom.png` | The side panel before a run, top and bottom halves, shown side by side |
| `bank-tab.png` | The run's bank tab with numbered slots, just after Start run |
| `side-panel.png` | The side panel during a run, with Skip patch, Skip stop and End run |
| `patch.png`, `patch-next.png` | Before and after planting at a herb patch: outline and seed, then the next stop's teleport |
| `arrival.png` | Shortest Path's last tiles into an outlined patch |
| `inventory.png`, `inventory-seed.png` | Kept for later use: the next teleport, then the next seed, outlined in the inventory |

Still missing: Anchors mode in the panel. Add it once the user has used anchor runs.

Spare and original shots are in the git-ignored `.superpowers/screenshots/`. Resize with `sips --resampleWidth` (1000 to 1200 px for wide shots) and recompress with `ffmpeg -i in.png -compression_level 100 -pred mixed out.png`; crop with ffmpeg's `crop=w:h:x:y`, since `sips --cropOffset` is ignored and crops from the centre. On GitHub, size README images with `width` (it ignores `height`) and put `align="top"` on images shown side by side.

## Releases

The Plugin Hub builds from a pinned commit, not from tags or GitHub releases. That pin lives in `plugins/guided-farm-runs` on `runelite/plugin-hub` master. Changes to it go through PRs from the `salamaki-hc/plugin-hub` fork, cloned at `../plugin-hub` with `upstream` set to `runelite/plugin-hub`. The file holds `repository=https://github.com/salamaki-hc/guided-farm-runs.git` and `commit=<full hash>`.

- `runelite-plugin.properties` must have `build=standard`, or the Hub build fails with `"build" must be set`. Standard mode replaces our `build.gradle` and `settings.gradle` with the Hub's own, so any change to those files has no effect on the Hub build.
- There is no `version=` in `runelite-plugin.properties` and none in `build.gradle`. The Hub then uses the commit as the version.
- Never create GitHub releases. An annotated tag is the whole release.
- Each release gets an annotated tag `vX.Y.Z` on the exact commit sent to the Hub. A tag only labels a commit, so tagging never changes what the Hub builds. Never move or reuse a tag, even for a release the Hub rejected: cut the next patch version instead. `v0.1.0` was tagged as "Farm Run Planner" and never shipped: that name and `plugins/farm-run-planner` already belonged to another author's Hub plugin. `v0.1.1` was tagged as "Farming Run Guide" and never shipped either: another author's plugin took `plugins/farming-run-guide` while our PR waited for review. `v0.1.2` is the first version sent as Guided Farm Runs. The main class name must stay unique across the Hub too, since RuneLite saves on/off under it. A changelog entry never names its own commit hash, since adding the hash would change the commit.
- [CHANGELOG.md](CHANGELOG.md) records what changed in each release. Add player-facing changes under "Unreleased" as they land.
- Commits on `main` after a release do not reach players until the pin is updated, so docs-only commits need no release.
- Plugin Hub PR descriptions are plain text: the version's changelog notes. They never get a `Generated-by: Claude Code` footer, even though `RUNELITE_GUIDELINES.md` asks for one, and never the `<details>` "AI description" block from the user's global PR format.

To release, follow the [release-to-plugin-hub](.claude/skills/release-to-plugin-hub/SKILL.md) skill. It runs every step (checks, changelog, release commit, tag, Plugin Hub branch) and then opens the Plugin Hub PR as salamaki-hc, ready for review.

## Testing

- Run `./gradlew build` with `JAVA_HOME=$(/usr/libexec/java_home -v 21)`.
- Only the user can test in game. Never drive RuneScape with screen or input tools.
- Debug runs launch `GuidedFarmRunsPluginTest` (`./gradlew run`).
- After a hot swap, turn the plugin off and on. Static, field, constructor, config interface and resource changes need a full restart.
