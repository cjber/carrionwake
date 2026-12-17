# Every feral of one group in a row, standing still and named, on a flat stage east of the village.
# The leather helmet keeps a feral from burning in daylight and does not show on the animal body.
time set 6000
fill 130 64 288 152 74 312 air
fill 130 63 288 152 63 312 grass_block
execute positioned 141 64 300 run function carrionwake_capture:clear
summon carrionwake:feral_zombie 144.0 64 295.60 {Species:"minecraft:wolf",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.wolf"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 297.71 {Species:"minecraft:cat",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.cat"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 300.00 {Species:"minecraft:ocelot",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.ocelot"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 302.28 {Species:"minecraft:fox",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.fox"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 304.40 {Species:"minecraft:goat",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.goat"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
tp @a 138.82 65.4 300.0 -90 12
