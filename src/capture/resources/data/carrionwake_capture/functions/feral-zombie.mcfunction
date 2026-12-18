# Sunset on a hilltop above the village. The fills flatten the summit and clear its grass.
time set 12880
fill 158 80 194 180 86 220 air
# The far side is raised level with the crest, so the pack walks in full view.
fill 161 74 195 171 82 210 air replace #minecraft:flowers
fill 161 74 195 171 82 210 air replace grass
fill 161 74 195 171 82 210 air replace tall_grass
fill 161 74 195 171 78 210 dirt replace air
fill 161 79 195 171 79 210 grass_block replace air
fill 158 79 194 180 79 220 grass_block replace dirt
fill 158 80 194 180 82 220 air replace grass
fill 158 80 194 180 82 220 air replace tall_grass
# The camera spot, then the far side of the summit.
execute positioned 171.83 80 206.49 run function carrionwake_capture:clear
execute positioned 164 80 206 run function carrionwake_capture:clear
# Four animals die on the far right of the view, so four feral zombies rise together and cross it.
execute positioned 166.5 100 199.4 positioned over motion_blocking_no_leaves run summon cow ~ ~ ~ {NoAI:1b,Tags:["pack"]}
execute positioned 165.2 100 200.6 positioned over motion_blocking_no_leaves run summon sheep ~ ~ ~ {NoAI:1b,Tags:["pack"]}
execute positioned 163.8 100 202.4 positioned over motion_blocking_no_leaves run summon goat ~ ~ ~ {NoAI:1b,Tags:["pack"]}
execute positioned 164.2 100 199.6 positioned over motion_blocking_no_leaves run summon pig ~ ~ ~ {NoAI:1b,Tags:["pack"]}
kill @e[tag=pack]
# This cow dies later and still lies on its back in front when the shot is taken.
execute positioned 167.4 100 208.4 positioned over motion_blocking_no_leaves run summon cow ~ ~ ~ {Rotation:[300f,0f],NoAI:1b,Tags:["second"]}
# The zombies walk at a villager down the slope, out of the picture on the left. NoAI and the extra health keep it still and alive.
execute positioned 167.5 100 217.5 positioned over motion_blocking_no_leaves run summon villager ~ ~ ~ {NoAI:1b,Silent:1b,Health:500f,Attributes:[{Name:"generic.max_health",Base:500d}]}
schedule function carrionwake_capture:feral-zombie_second 20s
tp @a 171.83 79.68 206.49 88 -4
