# Sunset on the stage east of the village. A pack of farm ferals closes on a fenced pen; one cow is already down.
# The leather helmet keeps a feral from burning in daylight and does not show on the animal body.
time set 12100
fill 130 64 286 156 76 314 air
fill 130 63 286 156 63 314 grass_block
execute positioned 143 64 300 run function carrionwake_capture:clear
fill 133 64 290 140 64 296 oak_fence
fill 134 64 291 139 64 295 air
setblock 137 64 296 air
setblock 138 64 296 air
setblock 140 65 296 lantern
setblock 133 65 296 lantern
fill 131 64 288 132 65 290 hay_block
summon cow 135.5 64 292.5 {NoAI:1b,Rotation:[300f,0f]}
summon sheep 138.0 64 292.0 {NoAI:1b,Rotation:[20f,0f],Color:0b}
summon chicken 134.6 64 294.6 {NoAI:1b,Rotation:[200f,0f]}
summon cow 137.5 64 297.6 {Rotation:[160f,0f],Tags:["prey"]}
summon carrionwake:feral_zombie 140.6 64 302.6 {Species:"minecraft:cow",NoAI:1b,Silent:1b,Rotation:[215f,0f],Tags:["hunter"],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.cow"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 142.2 64 301.0 {Species:"minecraft:cow",IsBaby:1b,NoAI:1b,Silent:1b,Rotation:[215f,0f],CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.cow"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 138.4 64 304.4 {Species:"minecraft:mooshroom",NoAI:1b,Silent:1b,Rotation:[200f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.mooshroom"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 142.2 64 297.4 {Species:"minecraft:pig",NoAI:1b,Silent:1b,Rotation:[235f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.pig"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 141.4 64 305.2 {Species:"minecraft:sheep",NoAI:1b,Silent:1b,Rotation:[205f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.sheep"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 139.2 64 300.5 {Species:"minecraft:goat",NoAI:1b,Silent:1b,Rotation:[190f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.goat"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
summon carrionwake:feral_zombie 143.6 64 302.4 {Species:"minecraft:chicken",NoAI:1b,Silent:1b,Rotation:[230f,0f],CustomNameVisible:1b,CustomName:'{"translate":"entity.carrionwake.feral","with":[{"translate":"entity.minecraft.chicken"}]}',ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",count:1}]}
execute as @e[tag=prey] run damage @s 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
tp @a 147.4 65.9 301.6 102 17
