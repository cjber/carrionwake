# The first pig burns through before the picture, so its cooked pork lies beside the one still alight.
time set 11500
execute positioned 109 64 248 run function carrionwake_capture:clear
fill 106 64 246 111 65 250 air replace short_grass
fill 106 64 246 111 65 250 air replace tall_grass
summon pig 109.3 64 249.3 {Rotation:[80f,0f],Tags:["first"]}
summon pig 109.6 64 248.1 {Rotation:[75f,0f],Tags:["first"]}
kill @e[tag=first]
schedule function carrionwake_capture:burning-corpse_cooked 60t
schedule function carrionwake_capture:burning-corpse_laid 110t
tp @a 107.9 63.88 249.9 -135.9 24.2
