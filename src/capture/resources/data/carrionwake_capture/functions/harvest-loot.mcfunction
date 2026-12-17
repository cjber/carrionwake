time set 3000
execute positioned 147 65 297 run function carrionwake_capture:clear
summon sheep 147.2 65 296.8 {Rotation:[30f,0f],Color:0b,Tags:["first"]}
summon sheep 146.9 65 297.7 {Rotation:[100f,0f],Color:12b,Tags:["first"]}
summon sheep 147.4 65 297.4 {Rotation:[200f,0f],Color:15b,Tags:["first"]}
summon sheep 145.3 65 296.0 {Rotation:[140f,0f],Color:0b,Tags:["first"]}
kill @e[tag=first]
tp @a 149.2 64.5 297.4 facing 147.0 65.2 297.1
