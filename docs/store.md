# Carrionwake

Carrionwake is a Fabric mod for Minecraft 1.20.1. When an animal dies it leaves a body instead of dropping its loot. Right-click the body within 30 seconds to collect the drops. Leave it too long and the loot is lost and a feral zombie rises in its place.

Any animal leaves a body, including modded ones. Saddles, horse armour, carried items and experience still drop at death. Look at a body from within five blocks and the action bar shows the seconds left; smoke rises from it in the last ten seconds.

A feral zombie is named after its animal, so a cow becomes a Feral Cow. It is faster than an ordinary zombie and larger animals make tougher ones. On Peaceful the body decays and nothing rises.

Fire is the other answer. A burning body smoulders for about a second, never rises, and its loot is cooked as it is released, so raw beef becomes steak. Lava destroys the body and its loot.

Baby animals leave empty bodies, tamed pets leave none, bodies float in water and fall with gravity, and time passes while you are away. Three advancements track handling a body, harvesting one in time and letting one rise.

Packs and other mods can use the entity type tags `carrionwake:no_corpse` and `carrionwake:leaves_corpse` to choose which mobs leave bodies. `config/carrionwake.json` sets the window, the zombie speed, baby and pet bodies, the fire rule and the countdown.

Requires Fabric Loader 0.20.1 or newer and Fabric API. Install on both client and server for multiplayer.

## Screenshots

![A harvested sheep leaving mutton and white wool on the grass](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/harvest-loot.png)

Harvesting a body in time drops its loot.

![A cow body on the grass with the action bar reading Rises in 26s](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/countdown-hint.png)

Looking at a body shows the seconds left on the action bar.

![A zombie standing on a stone floor under a wooden roof](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/feral-zombie.png)

A body left too long rises as a feral zombie.

![A small body on the grass surrounded by flames and smoke](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/burning-corpse.png)

Fire stops a body from rising and cooks its loot.

![A cow body floating on the surface of a pond](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/floating-corpse.png)

Bodies float in water.

![The Still Fresh advancement toast, with raw beef and leather dropped on the grass](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/advancement-toast.png)

Harvesting a body in time earns the Still Fresh advancement.

![A tamed wolf body lying on the grass beside a fence](https://raw.githubusercontent.com/cjber/carrionwake/main/docs/screenshots/config-in-use.png)

A tamed wolf leaves a body once tamedAnimalsLeaveCorpses is on in config/carrionwake.json.
