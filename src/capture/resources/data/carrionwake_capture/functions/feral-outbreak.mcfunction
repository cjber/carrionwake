# Dusk at the edge of the village. Ferals have broken in among the sheep, and their kills are rising.
time set 12700
execute positioned 125 64 300 run function carrionwake_capture:clear
execute positioned 120 64 300 run function carrionwake_capture:clear
fill 117 62 293 132 68 307 air replace tall_grass
fill 117 62 293 132 68 307 air replace grass
execute positioned 124.2 100 297.2 positioned over motion_blocking_no_leaves run summon carrionwake:feral_zombie ~ ~ ~ {Species:"minecraft:cow",NoAI:1b,Silent:1b,Rotation:[70f,0f],CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.cow"}]}',CustomNameVisible:1b,ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
execute positioned 121.8 100 302.2 positioned over motion_blocking_no_leaves run summon carrionwake:feral_zombie ~ ~ ~ {Species:"minecraft:horse",NoAI:1b,Silent:1b,Rotation:[120f,0f],CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.horse"}]}',CustomNameVisible:1b,ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
execute positioned 125.0 100 299.6 positioned over motion_blocking_no_leaves run summon carrionwake:feral_zombie ~ ~ ~ {Species:"minecraft:wolf",NoAI:1b,Silent:1b,Rotation:[-60f,0f],Tags:["hunter"],CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.wolf"}]}',CustomNameVisible:1b,ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
execute positioned 123.0 100 299.9 positioned over motion_blocking_no_leaves run summon carrionwake:feral_zombie ~ ~ ~ {Species:"minecraft:chicken",NoAI:1b,Silent:1b,Rotation:[100f,0f],CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.chicken"}]}',CustomNameVisible:1b,ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
execute positioned 126.2 100 301.8 positioned over motion_blocking_no_leaves run summon sheep ~ ~ ~ {Rotation:[200f,0f],Color:0b,Tags:["prey"]}
execute positioned 124.0 100 303.8 positioned over motion_blocking_no_leaves run summon sheep ~ ~ ~ {Rotation:[300f,0f],Color:8b,Tags:["prey"]}
execute positioned 119.5 100 298.0 positioned over motion_blocking_no_leaves run summon sheep ~ ~ ~ {NoAI:1b,Rotation:[80f,0f],Color:0b}
execute as @e[tag=prey] run damage @s 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
execute positioned 129.6 100 300.5 positioned over motion_blocking_no_leaves run tp @a ~ ~0.4 ~ 90 12
