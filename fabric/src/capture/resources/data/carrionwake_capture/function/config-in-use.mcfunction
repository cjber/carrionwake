time set 3000
execute positioned 88 66 302 run function carrionwake_capture:clear
fill 85 64 300 89 67 304 air replace short_grass
fill 85 64 300 89 67 304 air replace tall_grass
summon wolf 87.9 66 302.6 {Rotation:[94f,0f],Owner:[I;1,2,3,4],CollarColor:14b,Tags:["first"]}
kill @e[tag=first]
tp @a 86.8 65.28 301.3 -40.0 21.7
