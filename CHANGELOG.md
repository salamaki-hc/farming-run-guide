# Changelog

Each version is a git tag on the commit that was sent to the RuneLite Plugin Hub.

## Unreleased

- Nothing yet.

## 0.1.2, 26 December 2026

- Renamed to Guided Farm Runs, since another plugin called Farming Run Guide was added to the Plugin Hub first.
- The farm run bank tab uses its own tag name, so it never changes a bank tag or layout you made, even one called "farm run".
- Seeds Seed Vault Keeper doesn't track, like hops, are no longer held back when it is installed. Needs Seed Vault Keeper 0.2.2 or later; with an older version only its plantable seeds are offered, as before.
- Anchors are grouped by patch type, and a type's heading anchors every ready patch of that type, in this run and later ones.
- Patches you left out no longer show in the Anchors list, where ticking them did nothing.
- Hops patches: Lumbridge, Seers' Village, Yanille and Aldarin, with every hop and fibre seed. Turn them on with the new Hops setting, which is off by default.
- Patches within a stop can be reordered with arrows in the side panel, before or after a run. A Reset order button puts stops and patches back in their default order. Stop and patch order can no longer be changed during a run.
- Kastori patches are now visited flower, calquat, then fruit tree. The flower patch is the closest to where you arrive.
- Long lines in the side panel (route patches, items to take, growing patches) now wrap inside the panel instead of being cut off at the right edge.

## 0.1.1, 21 December 2026

Never shipped: the name Farming Run Guide was taken on the Plugin Hub while this version waited for review. It had everything listed under 0.1.0.

- Renamed to Farming Run Guide, since the Plugin Hub already has a plugin called Farm Run Planner.

## 0.1.0, 21 December 2026

Never shipped: the name Farm Run Planner was already taken on the Plugin Hub. Shipped as 0.1.1 under the new name.

- Two kinds of run: every patch that is ready now, or the patches you anchor plus ready ones a short walk away.
- Protected (disease-free) patches get their own seed choice.
- "Start run" builds a farm run bank tab in withdraw order: your kit, then teleports, then seeds in the order you plant them.
- During the run, Shortest Path shows the way to the next patch, the next teleport or seed is outlined in your inventory, and the patch is outlined in the world.
- With Seed Vault Keeper, only the seeds you marked for planting are used.
