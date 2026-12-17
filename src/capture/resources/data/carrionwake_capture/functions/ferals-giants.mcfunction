# Every feral of one group in a row, standing still and named, on a flat stage east of the village.
# The leather helmet keeps a feral from burning in daylight and does not show on the animal body.
time set 6000
fill 130 64 288 152 74 312 air
fill 130 63 288 152 63 312 grass_block
execute positioned 141 64 300 run function carrionwake_capture:clear
summon carrionwake:feral_zombie 144.0 64 294.07 {Species:"minecraft:llama",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.llama"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 296.60 {Species:"minecraft:trader_llama",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.trader_llama"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 299.15 {Species:"minecraft:camel",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.camel"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 301.25 {Species:"minecraft:hoglin",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.hoglin"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 303.47 {Species:"minecraft:sniffer",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.sniffer"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 144.0 64 305.77 {Species:"minecraft:strider",NoAI:1b,Silent:1b,Rotation:[125f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.strider"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
tp @a 137.58 65.4 300.0 -90 12
