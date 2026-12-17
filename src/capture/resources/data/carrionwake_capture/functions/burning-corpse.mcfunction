# The first cow burns through before the picture, so its steak lies beside the one still alight.
time set 11500
execute positioned 109 64 248 run function carrionwake_capture:clear
fill 106 64 246 111 65 250 air replace grass
fill 106 64 246 111 65 250 air replace tall_grass
summon cow 108.4 64 248.8 {Rotation:[80f,0f],Tags:["first","steak"]}
summon cow 109.9 64 248.0 {Rotation:[85f,0f],Tags:["first"]}
kill @e[tag=first]
schedule function carrionwake_capture:burning-corpse_steak 60t
tp @a 107.7 64.18 250.3 -139.4 22.6
