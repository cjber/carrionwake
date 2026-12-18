# The cooked pork scatters as it drops, so it is laid in view beside the pig that is lit next.
execute as @e[type=item,nbt={Item:{id:"minecraft:cooked_porkchop"}}] run data merge entity @s {Motion:[0d,0d,0d]}
tp @e[type=item,nbt={Item:{id:"minecraft:cooked_porkchop"}}] 110.3 64 248.9
