scoreboard players set @s pk_back 0
execute unless entity @s[tag=yg.pk.run] run return run tellraw @s {"text":"你现在不在跑酷中。","color":"gray"}
execute store result storage yygames:tmp tp.x double 0.01 run scoreboard players get @s yg.pk.x
execute store result storage yygames:tmp tp.y double 0.01 run scoreboard players get @s yg.pk.y
execute store result storage yygames:tmp tp.z double 0.01 run scoreboard players get @s yg.pk.z
function yygames:parkour/tp with storage yygames:tmp tp
