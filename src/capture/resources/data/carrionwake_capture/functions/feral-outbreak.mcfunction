# Night on the stage east of the village. Two ferals have broken through a lantern-lit pen, the body of their
# first kill lies in front of the camera and the village lights show behind.
time set 14200
fill 130 64 286 156 76 314 air
fill 130 63 286 156 63 314 grass_block
execute positioned 143 64 300 run function carrionwake_capture:clear
fill 133 64 296 139 64 305 oak_fence
fill 134 64 297 138 64 304 air
setblock 139 64 300 air
setblock 139 64 301 air
setblock 139 64 299 oak_fence
setblock 139 65 299 lantern
setblock 139 65 302 lantern
setblock 133 65 296 lantern
setblock 133 65 305 lantern
setblock 140 63 302 coarse_dirt
setblock 141 63 299 coarse_dirt
setblock 142 63 301 coarse_dirt
setblock 139 63 300 coarse_dirt
setblock 139 63 301 coarse_dirt
setblock 140 64 303 oak_fence
setblock 143 64 303 oak_fence
setblock 143 65 303 lantern
summon sheep 135.5 64 298.5 {NoAI:1b,Rotation:[230f,0f],Color:0b}
summon sheep 136.0 64 303.0 {NoAI:1b,Rotation:[300f,0f],Color:12b}
summon sheep 134.5 64 301.0 {NoAI:1b,Rotation:[270f,0f],Color:0b,Tags:["prey"]}
summon pig 143.2 64 298.9 {Rotation:[40f,0f],Tags:["prey"]}
summon carrionwake:feral_zombie 140.7 64 300.4 {Species:"minecraft:cow",NoAI:1b,Silent:1b,Rotation:[55f,0f],Tags:["hunter"],ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
summon carrionwake:feral_zombie 141.6 64 302.6 {Species:"minecraft:wolf",NoAI:1b,Silent:1b,Rotation:[105f,0f],ArmorItems:[{},{},{},{id:"minecraft:leather_helmet",Count:1b}]}
execute as @e[tag=prey] run damage @s 100 minecraft:mob_attack by @e[tag=hunter,limit=1]
tp @a 146.4 65.15 301.1 104 11
