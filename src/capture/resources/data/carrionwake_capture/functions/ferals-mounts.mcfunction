# Sunset on a wheat field staged east of the village. Mount ferals trample the crop past a downed horse.
# The leather helmet keeps a feral from burning in daylight and does not show on the animal body.
time set 11900
fill 130 64 286 156 76 314 air
fill 130 63 286 156 63 314 grass_block
execute positioned 143 64 300 run function carrionwake_capture:clear
fill 132 63 290 146 63 310 farmland[moisture=7]
fill 132 64 290 146 64 310 wheat[age=7]
fill 139 63 297 144 63 304 coarse_dirt
fill 139 64 297 144 64 304 air
fill 147 64 289 147 64 311 oak_fence
setblock 147 64 300 air
setblock 147 64 301 air
setblock 147 65 299 lantern
setblock 147 65 302 lantern
fill 130 64 289 131 65 291 hay_block
fill 130 64 307 131 64 309 hay_block
summon horse 144.4 64 301.8 {Rotation:[300f,0f],Variant:3,Tags:["prey"]}
summon carrionwake:feral_zombie 141.0 64 296.4 {Species:"minecraft:horse",NoAI:1b,Silent:1b,Rotation:[220f,0f],Tags:["hunter"],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.horse"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 143.2 64 299.6 {Species:"minecraft:donkey",NoAI:1b,Silent:1b,Rotation:[235f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.donkey"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 139.0 64 300.2 {Species:"minecraft:mule",NoAI:1b,Silent:1b,Rotation:[225f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.mule"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 141.6 64 303.4 {Species:"minecraft:llama",NoAI:1b,Silent:1b,Rotation:[250f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.llama"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 138.0 64 305.6 {Species:"minecraft:trader_llama",NoAI:1b,Silent:1b,Rotation:[240f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.trader_llama"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 136.4 64 296.0 {Species:"minecraft:camel",NoAI:1b,Silent:1b,Rotation:[215f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.camel"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
execute as @e[tag=prey] run damage @s 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
tp @a 151.6 66.9 301.0 100 12
