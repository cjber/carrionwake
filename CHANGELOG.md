# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

### Changed

- A risen animal now looks like a rotting version of itself: it keeps its own shape, with greyed hide, bare ribs, torn skin and glowing eyes.
- A baby animal rises as a small feral, quick like a baby zombie.
- Skeleton horses and zombie horses no longer leave a body; they drop their loot as normal.
- The mod icon is now a feral cow.

### Fixed

- A corpse floating in water lies still, partly under the surface, instead of bobbing and splashing without end.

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
