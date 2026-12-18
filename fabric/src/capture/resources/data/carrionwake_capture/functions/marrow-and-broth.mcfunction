# Carrion Marrow, Grave Salt and Bone Broth hung on a wall on the stage east of the village.
time set 6000
fill 130 64 288 152 74 312 air
fill 130 63 288 152 63 312 grass_block
execute positioned 141 64 300 run function carrionwake_capture:clear
fill 146 64 297 146 67 303 spruce_planks
fill 146 64 297 146 67 297 stripped_spruce_log
fill 146 64 303 146 67 303 stripped_spruce_log
fill 146 68 297 146 68 303 spruce_slab
setblock 145 64 297 barrel[facing=up]
setblock 145 64 303 campfire[lit=false]
setblock 145 66 298 wall_torch[facing=west]
setblock 145 66 302 wall_torch[facing=west]
summon item_frame 145 66 299 {Facing:4b,Fixed:1b,Item:{id:"carrionwake:carrion_marrow",Count:1b}}
summon item_frame 145 66 300 {Facing:4b,Fixed:1b,Item:{id:"carrionwake:grave_salt",Count:1b}}
summon item_frame 145 66 301 {Facing:4b,Fixed:1b,Item:{id:"carrionwake:bone_broth",Count:1b}}
tp @a 143.7 64.9 300.0 -90 0
