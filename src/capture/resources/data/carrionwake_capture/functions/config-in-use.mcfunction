time set 3000
execute positioned 88 66 302 run function carrionwake_capture:clear
fill 85 64 300 89 67 304 air replace grass
fill 85 64 300 89 67 304 air replace tall_grass
summon wolf 87.9 66 302.6 {Rotation:[70f,0f],Owner:[I;1,2,3,4],CollarColor:14b,Tags:["first"]}
kill @e[tag=first]
tp @a 86.5 65.38 301.1 -43.0 17.6
