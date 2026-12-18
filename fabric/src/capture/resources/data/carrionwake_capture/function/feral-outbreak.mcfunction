# Dusk at the edge of the village. A feral mooshroom and a feral horse stand over a fresh kill by torchlight.
time set 12900
execute positioned 126 64 300 run function carrionwake_capture:clear
fill 119 62 294 132 68 307 air replace tall_grass
fill 119 62 294 132 68 307 air replace short_grass
execute positioned 125 100 297 positioned over motion_blocking_no_leaves run setblock ~ ~ ~ oak_fence
execute positioned 125 100 297 positioned over motion_blocking_no_leaves run setblock ~ ~ ~ torch
execute positioned 124 100 304 positioned over motion_blocking_no_leaves run setblock ~ ~ ~ oak_fence
execute positioned 124 100 304 positioned over motion_blocking_no_leaves run setblock ~ ~ ~ torch
execute positioned 128 100 303 positioned over motion_blocking_no_leaves run setblock ~ ~ ~ torch
execute positioned 126.2 100 301.6 positioned over motion_blocking_no_leaves run summon sheep ~ ~ ~ {Rotation:[300f,0f],Color:0b,Tags:["prey"]}
execute positioned 125.9 100 299.2 positioned over motion_blocking_no_leaves run summon carrionwake:feral_zombie ~ ~ ~ {Species:"minecraft:mooshroom",NoAI:1b,Silent:1b,Rotation:[60f,0f],Tags:["hunter"],ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
execute positioned 124.4 100 302.2 positioned over motion_blocking_no_leaves run summon carrionwake:feral_zombie ~ ~ ~ {Species:"minecraft:horse",NoAI:1b,Silent:1b,Rotation:[125f,0f],ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
execute as @e[tag=prey] run damage @s 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
execute positioned 129.9 100 300.6 positioned over motion_blocking_no_leaves run tp @a ~ ~1.1 ~ 96 9
