# A feral wolf has just killed a sheep. Its kill leaves a blighted corpse that rises within seconds.
time set 3000
execute positioned 115 64 297 run function carrionwake_capture:clear
fill 111 64 293 118 65 300 air replace short_grass
fill 111 64 293 118 65 300 air replace tall_grass
gamemode survival @a
item replace entity @a hotbar.0 with iron_sword
item replace entity @a hotbar.1 with bow
item replace entity @a hotbar.4 with bread 12
item replace entity @a hotbar.8 with arrow 24
summon sheep 114.6 64 296.0 {Rotation:[15f,0f],Color:0b,Tags:["prey"]}
summon carrionwake:feral_zombie 113.1 64 296.6 {Species:"minecraft:wolf",NoAI:1b,Silent:1b,Rotation:[-112f,0f],Tags:["hunter"],CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.wolf"}]}',CustomNameVisible:1b,ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
damage @e[tag=prey,limit=1] 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
tp @a 116.6 64 298.1 139.8 24.6
