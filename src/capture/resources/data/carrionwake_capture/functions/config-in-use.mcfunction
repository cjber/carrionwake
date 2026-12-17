time set 3000
execute positioned 88 66 302 run function carrionwake_capture:clear
summon wolf 87.9 66 302.6 {Rotation:[70f,0f],Owner:[I;1,2,3,4],CollarColor:14b,Tags:["first"]}
kill @e[tag=first]
tp @a 86.3 65.4 300.9 facing 87.9 66.2 302.6
