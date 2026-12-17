# Carrionwake

Carrionwake is a Fabric mod for Minecraft 1.20.1. Kill an animal and right-click its body within 30 seconds to collect the loot before it rises as a feral zombie.

## How it works

A fallen cow, sheep, pig, chicken or other animal leaves a body where it died. Right-click the body with an empty hand or any item to collect the loot it would normally have dropped. Saddles, horse armour, carried items and experience still drop on death as usual.

You have 30 seconds of game time to harvest the body. After that the remaining loot is lost and a fast feral zombie rises in its place. Larger animals leave tougher feral zombies. On Peaceful difficulty the body decays and no zombie rises.

Baby animals leave empty bodies that can still rise. Tamed pets leave no body and drop their loot normally. Time keeps passing while you are away, so an overdue body rises when its chunk ticks again. Bodies keep the animal's appearance, fall with gravity and float in water.

Harvesting plays a pickup sound and letting a body rise plays a zombie call. Smoke rises from a body near the end of its window. Three advancements track handling a body, harvesting one in time and letting one rise.

## Configure

The server writes `config/carrionwake.json` on first launch. The mod works without editing it; restart after changes.

- `harvestSeconds`: seconds before a corpse rises (default 30, clamped to 1 to 600).
- `feralZombieSpeed`: movement speed of a risen feral zombie (default 0.32, clamped to 0.1 to 0.6).
- `babyAnimalsLeaveCorpses`: whether baby animals leave an empty corpse (default true).
- `tamedAnimalsLeaveCorpses`: whether tamed pets leave a corpse (default false).

## Screenshots

![A harvested sheep drops mutton and white wool on the grass.](screenshots/harvest-loot.png)

![Harvesting a cow shows the Still Fresh advancement toast.](screenshots/advancement-toast.png)

![A cow corpse floats on the surface of a pond.](screenshots/floating-corpse.png)

![A tamed wolf leaves a corpse on the grass with tamedAnimalsLeaveCorpses enabled in config/carrionwake.json.](screenshots/config-in-use.png)

![A feral zombie standing where the cow corpse rose.](screenshots/feral-zombie.png)

## Requirements

Requires Minecraft Java Edition 1.20.1, Fabric Loader 0.20.1 or newer and Fabric API. Install on both client and server for multiplayer.
