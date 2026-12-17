# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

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
