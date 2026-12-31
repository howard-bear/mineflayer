scoreboard players add @s yg.pk.time 1
scoreboard players operation #s yg.var = @s yg.pk.time
scoreboard players operation #s yg.var /= #20 yg.var
scoreboard players operation #d yg.var = @s yg.pk.time
scoreboard players operation #d yg.var %= #20 yg.var
scoreboard players operation #d yg.var /= #2 yg.var
title @s actionbar [{"text":"⏱ ","color":"yellow"},{"score":{"name":"#s","objective":"yg.var"},"color":"white"},{"text":".","color":"white"},{"score":{"name":"#d","objective":"yg.var"},"color":"white"},{"text":" 秒","color":"yellow"}]
execute if entity @e[type=marker,tag=yg.pk.cp,distance=..1.5] run function yygames:parkour/at_cp
execute if entity @e[type=marker,tag=yg.pk.finish,distance=..1.5] run function yygames:parkour/finish
