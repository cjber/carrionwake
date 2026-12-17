time set 1500
setblock 110 64 247 air
execute positioned 101 63 304 run function carrionwake_capture:clear
summon horse 101.0 63.2 304.5 {Rotation:[60f,0f],Variant:3,Tags:["first"]}
kill @e[tag=first]
tp @a 104.5 63.0 302.3 facing 101.0 63.1 304.5
