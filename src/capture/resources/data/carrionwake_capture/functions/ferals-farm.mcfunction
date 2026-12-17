# Every feral of one group in a row, standing still and named, on a flat stage east of the village.
# The leather helmet keeps a feral from burning in daylight and does not show on the animal body.
time set 6000
fill 130 64 288 152 74 312 air
fill 130 63 288 152 63 312 grass_block
execute positioned 141 64 300 run function carrionwake_capture:clear
summon carrionwake:feral_zombie 144.0 64 294.63 {Species:"minecraft:cow",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.cow"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 296.77 {Species:"minecraft:mooshroom",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.mooshroom"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 298.93 {Species:"minecraft:pig",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.pig"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 300.77 {Species:"minecraft:sheep",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.sheep"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 302.92 {Species:"minecraft:chicken",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.chicken"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 305.15 {Species:"minecraft:rabbit",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.rabbit"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
tp @a 136.78 65.4 300.0 -90 12
