# Carrionwake

Carrionwake is a Fabric mod for Minecraft 1.20.1. When an animal dies it leaves a body instead of dropping its loot. Right-click the body within 30 seconds to collect the drops. Leave it too long and the loot is lost and a feral zombie rises in its place.

Any animal leaves a body, including modded ones. Saddles, horse armour, carried items and experience still drop at death. Look at a body from within five blocks and the action bar shows the seconds left; smoke rises from it in the last ten seconds.

A feral zombie is named after its animal, so a cow becomes a Feral Cow. It is faster than an ordinary zombie and larger animals make tougher ones. On Peaceful the body decays and nothing rises.

Fire is the other answer. A burning body smoulders for about a second, never rises, and its loot is cooked as it is released, so raw beef becomes steak. Lava destroys the body and its loot.

Baby animals leave empty bodies, tamed pets leave none, bodies float in water and fall with gravity, and time passes while you are away. Three advancements track handling a body, harvesting one in time and letting one rise.

Packs and other mods can use the entity type tags `carrionwake:no_corpse` and `carrionwake:leaves_corpse` to choose which mobs leave bodies. `config/carrionwake.json` sets the window, the zombie speed, baby and pet bodies, the fire rule and the countdown.

Requires Fabric Loader 0.20.1 or newer and Fabric API. Install on both client and server for multiplayer.

## Screenshots

![A feral zombie](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/feral-zombie.png)

A Feral Cow charges at dusk after its corpse was left too long. Another cow corpse lies beside it.

![Seconds left](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/countdown-hint.png)

Aiming at a pig corpse shows the seconds left before it rises.

![Harvested loot](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/harvest-loot.png)

Harvesting three sheep corpses in time drops their wool and mutton and earns the Still Fresh advancement.

![Fire cooks the loot](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/burning-corpse.png)

One cow corpse is on fire. The other has already burned and left steak and leather.

![Floating corpse](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/floating-corpse.png)

A horse corpse floats on a village pond.

![Pet corpses](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/config-in-use.png)

With tamedAnimalsLeaveCorpses turned on, a tamed wolf leaves a corpse that keeps its collar.
