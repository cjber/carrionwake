# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

### Added

- The README shows how to add herd, countdown and fire settings while keeping your existing configuration.

- Ferals hunt animals that leave bodies. A body left by a feral's kill gives off sculk souls and rises after 10 seconds. Turn hunting off with `feralsHuntAnimals` and set the shorter window with `blightedSeconds`.
- Ferals drop Carrion Marrow. Craft it with bone meal into Grave Salt, or with a brown mushroom and a bowl into Bone Broth.
- Grave Salt used on a body stops it from rising and keeps its loot until collected. The Laid to Rest advancement marks the first one.
- Bone Broth fills six hunger and gives ten seconds of Regeneration.
- Entity type tags `carrionwake:rises_as/<body>` choose which feral body an animal rises with.

### Changed

- The mod now builds for Minecraft 1.20.1 (Fabric, Forge), 1.21.1, 1.21.11 and 26.4.1 (Fabric, NeoForge). Each species wears its own feral skin on every version.
- Ferals rise in seven bodies of their own: cattle, swine, sheep and goats, fowl, mounts, hounds and bears, scaled to the animal they came from.
- Every risen species has its own hand drawn skin and keeps what made it recognisable: a panda's black patches, a fox's orange coat and black socks, a cat's stripes and an ocelot's spots, a goat's horns and beard, a sheep's matted wool, a chicken's comb and wattle, mushrooms rotting on a mooshroom's back and a torn rug on a trader llama.
- A baby animal rises as a small feral, quick like a baby zombie.
- Skeleton horses, zombie horses, camel husks, happy ghasts, nautiluses, zombie nautiluses, armadillos, bees, axolotls, frogs, turtles, striders and sniffers no longer leave a body; they drop their loot as normal.
- The mod icon is now the head of a risen cow.

### Fixed

- The countdown no longer shows for a body behind a wall.
- Camels leave a body, rise and are hunted on default settings. A saddled camel counts as a tamed pet.
- The Bone Broth and Grave Salt recipes now appear in the recipe book once you pick up Carrion Marrow.
- Cooked drops land beside the fire when a nearby block is clear, so you can collect them before they burn.
- A corpse floating in water lies still, partly under the surface, instead of bobbing and splashing without end.
- On Peaceful, the action bar shows how long until a corpse decays.
- Using Grave Salt on a body that is already salted leaves it in place instead of collecting its loot.
- A setting with text where a number belongs no longer stops the game from starting; defaults are used and the log names the file.
- Killing an animal on Minecraft 26.4.1 no longer crashes the client when its corpse is drawn.

## [1.2.0] - 2026-12-17

### Added

- A burning corpse never rises: it smoulders for about a second, then its loot is cooked (raw beef becomes steak). Lava destroys the corpse and its loot. Turn this off with `fireCooksCorpses`.
- Aim at a corpse within 5 blocks and the action bar shows "Rises in Ns". Turn this off with `showCountdown`.
- The entity type tags `carrionwake:no_corpse` and `carrionwake:leaves_corpse` let data packs and other mods choose which mobs leave corpses.
- A risen zombie is named after its animal, for example Feral Cow.

### Fixed

- A corpse moved into water while alight stops burning.

## [1.1.0] - 2026-12-17

### Added

- `config/carrionwake.json` with defaults and clamping for the harvest window, feral zombie speed, baby animal corpses and tamed pet corpses.
- Advancements for handling a corpse, harvesting one in time and letting one rise.
- Smoke particles near the end of the harvest window and sounds when harvesting or letting a body rise.
- Feral zombie health scales with the size of the animal it came from.

### Changed

- Tamed pets no longer leave corpses by default; set `tamedAnimalsLeaveCorpses` to `true` to restore the old behaviour.

### Fixed

- Corpses now detect water and float instead of sinking.
- Tamed pet corpses keep their collar colour and tamed appearance.

## [1.0.0]

- Harvest a fallen animal within 30 seconds to collect its loot. An abandoned corpse rises as a feral zombie.
