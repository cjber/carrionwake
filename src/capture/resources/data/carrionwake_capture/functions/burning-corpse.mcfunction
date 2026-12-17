# The first cow burns through before the picture, so its steak lies beside the one still alight.
time set 11500
execute positioned 109 64 248 run function carrionwake_capture:clear
fill 106 64 246 111 65 250 air replace grass
fill 106 64 246 111 65 250 air replace tall_grass
summon cow 108.3 64 248.2 {Rotation:[80f,0f],Tags:["first","steak"]}
summon cow 110.1 64 248.0 {Rotation:[10f,0f],Tags:["first"]}
kill @e[tag=first]
schedule function carrionwake_capture:burning-corpse_steak 60t
tp @a 107.4 64.38 250.5 -140.0 18.6
