scoreboard players set @s pk_best 0
execute unless score @s yg.pk.best matches 1.. run tellraw @s {"text":"你还没有跑酷成绩。","color":"gray"}
scoreboard players operation #s yg.var = @s yg.pk.best
scoreboard players operation #s yg.var /= #20 yg.var
scoreboard players operation #d yg.var = @s yg.pk.best
scoreboard players operation #d yg.var %= #20 yg.var
scoreboard players operation #d yg.var /= #2 yg.var
execute if score @s yg.pk.best matches 1.. run tellraw @s [{"text":"你的最好成绩：","color":"yellow"},{"score":{"name":"#s","objective":"yg.var"},"color":"white"},{"text":".","color":"white"},{"score":{"name":"#d","objective":"yg.var"},"color":"white"},{"text":" 秒","color":"yellow"}]
execute unless score #pkrec yg.var matches 1..2147483646 run return 1
scoreboard players operation #s yg.var = #pkrec yg.var
scoreboard players operation #s yg.var /= #20 yg.var
scoreboard players operation #d yg.var = #pkrec yg.var
scoreboard players operation #d yg.var %= #20 yg.var
scoreboard players operation #d yg.var /= #2 yg.var
tellraw @s [{"text":"全服纪录：","color":"gold"},{"score":{"name":"#s","objective":"yg.var"},"color":"white"},{"text":".","color":"white"},{"score":{"name":"#d","objective":"yg.var"},"color":"white"},{"text":" 秒","color":"gold"}]
