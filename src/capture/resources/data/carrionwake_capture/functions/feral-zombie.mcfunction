# Sunset on a hilltop above the village. The fills flatten the summit and turn its exposed dirt to grass.
time set 12750
fill 158 80 196 180 86 218 air
fill 158 79 196 180 79 218 grass_block replace dirt
# The camera spot, then the slope the pack comes up.
execute positioned 171.59 80 209.66 run function carrionwake_capture:clear
execute positioned 161.1 78 208.5 run function carrionwake_capture:clear
# Three animals die on the far edge, so three more feral zombies rise behind the leader.
execute positioned 164.36 100 208.22 positioned over motion_blocking_no_leaves run summon sheep ~ ~ ~ {Rotation:[-90f,0f],Tags:["pack"]}
execute positioned 166.22 100 205.82 positioned over motion_blocking_no_leaves run summon pig ~ ~ ~ {Rotation:[-90f,0f],Tags:["pack"]}
execute positioned 166.77 100 203.95 positioned over motion_blocking_no_leaves run summon goat ~ ~ ~ {Rotation:[-90f,0f],Tags:["pack"]}
kill @e[tag=pack]
# The leader dies 4 ticks after them, on the line to the camera.
execute positioned 164.6 100 208.5 positioned over motion_blocking_no_leaves run summon cow ~ ~ ~ {Rotation:[-90f,0f],NoAI:1b,Tags:["first"]}
# Tall grass in front of the camera would hide the second cow.
fill 167 79 208 172 82 210 air replace grass
fill 167 79 208 172 82 210 air replace tall_grass
# The second cow dies 6 seconds later and is still a corpse, smoking, when the shot is taken.
execute positioned 168.29 100 209.83 positioned over motion_blocking_no_leaves run summon cow ~ ~ ~ {Rotation:[202f,0f],NoAI:1b,Tags:["second"]}
# The zombies run at a villager behind the camera. NoAI and the extra health keep it still and alive.
execute positioned 174.6 100 208.5 positioned over motion_blocking_no_leaves run summon villager ~ ~ ~ {NoAI:1b,Silent:1b,Health:500f,Attributes:[{Name:"generic.max_health",Base:500d}]}
schedule function carrionwake_capture:feral-zombie_first 4t
schedule function carrionwake_capture:feral-zombie_second 6s
tp @a 171.59 79.53 209.66 113 -3
