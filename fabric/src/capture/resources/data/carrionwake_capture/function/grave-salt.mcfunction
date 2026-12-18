# A cow corpse treated with grave salt. Aimed at, it reads that it will not rise.
time set 3000
execute positioned 147 65 297 run function carrionwake_capture:clear
fill 144 65 295 149 66 299 air replace short_grass
fill 144 65 295 149 66 299 air replace tall_grass
gamemode survival @a
item replace entity @a hotbar.0 with carrionwake:grave_salt 7
item replace entity @a hotbar.1 with iron_sword
item replace entity @a hotbar.2 with carrionwake:carrion_marrow 3
item replace entity @a hotbar.3 with bone_meal 12
item replace entity @a hotbar.5 with carrionwake:bone_broth
summon cow 146.3 65 297.1 {Rotation:[60f,0f],Tags:["first"]}
kill @e[tag=first]
execute positioned 146.3 65 297.1 run data merge entity @e[type=carrionwake:corpse,limit=1,sort=nearest] {Salted:1b}
particle minecraft:white_ash 146.3 65.6 297.1 0.5 0.3 0.5 0.02 60
tp @a 149.3 64.53 297.1 90 13
