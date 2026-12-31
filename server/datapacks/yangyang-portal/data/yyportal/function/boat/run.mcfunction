scoreboard players add @s yp.bt 1
scoreboard players operation #s yp.var = @s yp.bt
scoreboard players operation #s yp.var /= #20 yp.var
scoreboard players operation #d yp.var = @s yp.bt
scoreboard players operation #d yp.var %= #20 yp.var
scoreboard players operation #d yp.var /= #2 yp.var
title @s actionbar [{"text":"⏱ ","color":"yellow"},{"score":{"name":"#s","objective":"yp.var"},"color":"white"},{"text":".","color":"white"},{"score":{"name":"#d","objective":"yp.var"},"color":"white"},{"text":" 秒","color":"yellow"}]
