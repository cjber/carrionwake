time set 3000
execute positioned 84 63 222 run function carrionwake_capture:clear
fill 81 63 220 85 64 223 air replace grass
fill 81 63 220 85 64 223 air replace tall_grass
gamemode survival @a
xp set @a 14 levels
item replace entity @a hotbar.0 with iron_sword
item replace entity @a hotbar.1 with bow
item replace entity @a hotbar.2 with iron_pickaxe
item replace entity @a hotbar.4 with bread 12
item replace entity @a hotbar.5 with torch 37
item replace entity @a hotbar.8 with arrow 24
summon pig 84.1 63 221.5 {Rotation:[160f,0f],Tags:["first"]}
kill @e[tag=first]
tp @a 81.9 63 222 -102.8 22.2
