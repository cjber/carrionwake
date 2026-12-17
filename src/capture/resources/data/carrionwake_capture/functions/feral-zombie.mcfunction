# Dusk, so the zombie does not burn. It rises from the first cow and runs at a villager behind the camera.
time set 12600
execute positioned 112 64 296 run function carrionwake_capture:clear
fill 111 64 297 116 65 299 air replace grass
fill 111 64 297 116 65 299 air replace tall_grass
summon cow 110.5 64 295.5 {Rotation:[60f,0f],Tags:["first"]}
kill @e[tag=first]
summon cow 113.0 64 298.1 {Rotation:[150f,0f],NoAI:1b,Tags:["second"]}
summon cow 104.5 64 296.4 {Rotation:[-70f,0f],NoAI:1b}
summon cow 102.8 64 293.2 {Rotation:[20f,0f],NoAI:1b}
summon villager 120.5 64 296.4 {NoAI:1b,Silent:1b}
schedule function carrionwake_capture:feral-zombie_second 20s
tp @a 116.5 63.88 296 94.8 -3.8
