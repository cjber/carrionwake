time set 3000
execute positioned 115 64 297 run function carrionwake_capture:clear
fill 112 64 295 117 65 299 air replace short_grass
fill 112 64 295 117 65 299 air replace tall_grass
gamemode survival @a
xp set @a 14 levels
item replace entity @a hotbar.0 with iron_sword
item replace entity @a hotbar.1 with bow
item replace entity @a hotbar.2 with iron_pickaxe
item replace entity @a hotbar.4 with bread 12
item replace entity @a hotbar.5 with torch 37
item replace entity @a hotbar.8 with arrow 24
summon pig 114.9 64 296.1 {Rotation:[15f,0f],Tags:["first"]}
kill @e[tag=first]
tp @a 116.6 64 298.1 139.8 24.6
