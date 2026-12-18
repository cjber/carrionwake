time set 3000
execute positioned 147 65 297 run function carrionwake_capture:clear
fill 144 65 295 149 66 299 air replace short_grass
fill 144 65 295 149 66 299 air replace tall_grass
summon sheep 147.4 65 296.5 {Rotation:[30f,0f],Color:0b,Tags:["first"]}
summon sheep 147.3 65 298.0 {Rotation:[100f,0f],Color:12b,Tags:["first"]}
summon sheep 146.9 65 297.3 {Rotation:[200f,0f],Color:15b,Tags:["first"]}
summon sheep 146.0 65 296.3 {Rotation:[-25f,0f],Color:0b,Tags:["first"]}
kill @e[tag=first]
tp @a 149.3 64.53 297.3 94.8 19.4
