# Dusk in a snowy taiga staged east of the village. Hounds and bears circle the body of a fox they ran down.
# The leather helmet keeps a feral from burning in daylight and does not show on the animal body.
time set 12500
fill 130 64 286 156 76 314 air
fill 130 63 286 156 63 314 grass_block
execute positioned 143 64 300 run function carrionwake_capture:clear
fillbiome 128 56 284 158 90 316 minecraft:snowy_taiga
place feature minecraft:spruce 131 64 292
place feature minecraft:spruce 132 64 306
place feature minecraft:spruce 134 64 288
place feature minecraft:spruce 131 64 299
place feature minecraft:spruce 135 64 310
place feature minecraft:spruce 149 64 290
place feature minecraft:spruce 150 64 310
place feature minecraft:spruce 146 64 288
fill 130 63 286 156 63 314 podzol
fill 136 63 296 144 63 306 coarse_dirt
fill 130 64 286 137 64 297 snow[layers=2] replace air
fill 130 64 304 136 64 314 snow[layers=2] replace air
fill 143 64 286 156 64 295 snow[layers=1] replace air
fill 144 64 306 156 64 314 snow[layers=1] replace air
fill 137 64 291 141 64 294 snow[layers=1] replace air
fill 141 64 307 145 64 310 snow[layers=1] replace air
summon fox 139.6 64 301.0 {Rotation:[30f,0f],Tags:["prey"]}
summon carrionwake:feral_zombie 139.2 64 297.4 {Species:"minecraft:wolf",NoAI:1b,Silent:1b,Rotation:[230f,0f],Tags:["hunter"],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.wolf"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 140.8 64 300.0 {Species:"minecraft:fox",NoAI:1b,Silent:1b,Rotation:[250f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.fox"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 141.6 64 302.4 {Species:"minecraft:cat",NoAI:1b,Silent:1b,Rotation:[280f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.cat"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 138.6 64 303.8 {Species:"minecraft:ocelot",NoAI:1b,Silent:1b,Rotation:[300f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.ocelot"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 142.6 64 298.6 {Species:"minecraft:rabbit",NoAI:1b,Silent:1b,Rotation:[240f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.rabbit"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 136.4 64 299.0 {Species:"minecraft:polar_bear",NoAI:1b,Silent:1b,Rotation:[260f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.polar_bear"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 136.2 64 302.8 {Species:"minecraft:panda",NoAI:1b,Silent:1b,Rotation:[285f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.panda"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
execute as @e[tag=prey] run damage @s 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
tp @a 146.6 65.9 300.8 98 17
