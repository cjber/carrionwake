# Sunset on a wheat field staged east of the village. Mount ferals trample the crop past a downed horse.
# The leather helmet keeps a feral from burning in daylight and does not show on the animal body.
time set 11900
fill 130 64 286 156 76 314 air
fill 130 63 286 156 63 314 grass_block
execute positioned 143 64 300 run function carrionwake_capture:clear
fill 131 63 288 146 63 312 farmland[moisture=7]
fill 131 64 288 146 64 312 wheat[age=7]
fill 133 63 291 145 63 310 coarse_dirt
fill 133 64 291 145 64 310 air
fill 147 64 288 147 64 312 oak_fence
setblock 147 64 300 air
setblock 147 64 301 air
setblock 147 65 299 lantern
setblock 147 65 302 lantern
fill 130 64 288 130 65 290 hay_block
fill 130 64 308 130 64 310 hay_block
summon horse 144.8 64 299.6 {Rotation:[300f,0f],Variant:3,Tags:["prey"]}
summon carrionwake:feral_zombie 142.2 64 292.8 {Species:"minecraft:horse",NoAI:1b,Silent:1b,Rotation:[210f,0f],Tags:["hunter"],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.horse"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 141.6 64 295.8 {Species:"minecraft:donkey",NoAI:1b,Silent:1b,Rotation:[220f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.donkey"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 141.0 64 298.6 {Species:"minecraft:mule",NoAI:1b,Silent:1b,Rotation:[225f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.mule"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 141.0 64 304.2 {Species:"minecraft:llama",NoAI:1b,Silent:1b,Rotation:[240f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.llama"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 141.8 64 306.4 {Species:"minecraft:trader_llama",NoAI:1b,Silent:1b,Rotation:[250f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.trader_llama"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 141.3 64 301.6 {Species:"minecraft:camel",NoAI:1b,Silent:1b,Rotation:[230f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.camel"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
execute as @e[tag=prey] run damage @s 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
tp @a 148.8 67.3 300.6 96 20.5
