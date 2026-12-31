execute at @e[type=marker,tag=yg.pk] run particle minecraft:happy_villager ~ ~0.6 ~ 0.3 0.4 0.3 0 1
execute as @a at @s if entity @e[type=marker,tag=yg.pk.start,distance=..1.5] run function yygames:parkour/begin
execute as @a[tag=yg.pk.run] at @s run function yygames:parkour/running
execute as @a[scores={pk_back=1..}] at @s run function yygames:parkour/back
execute as @a[scores={pk_quit=1..}] run function yygames:parkour/quit
execute as @a[scores={pk_best=1..}] run function yygames:parkour/show_best
