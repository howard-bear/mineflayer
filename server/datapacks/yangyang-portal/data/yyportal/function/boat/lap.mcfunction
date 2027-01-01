scoreboard players operation #s yp.var = @s yp.bt
scoreboard players operation #s yp.var /= #20 yp.var
scoreboard players operation #d yp.var = @s yp.bt
scoreboard players operation #d yp.var %= #20 yp.var
scoreboard players operation #d yp.var /= #2 yp.var
tellraw @a [{"text":"🚤 ","color":"aqua"},{"selector":"@s","color":"aqua"},{"text":" 冰船速降用时 ","color":"gold"},{"score":{"name":"#s","objective":"yp.var"},"color":"white"},{"text":".","color":"white"},{"score":{"name":"#d","objective":"yp.var"},"color":"white"},{"text":" 秒","color":"gold"}]
execute unless score #btrec2 yp.var matches 1.. run scoreboard players set #btrec2 yp.var 2147483647
execute if score @s yp.bt < #btrec2 yp.var run tellraw @a [{"text":"🏆 ","color":"gold"},{"selector":"@s","color":"gold"},{"text":" 刷新了冰船速降全服纪录！","color":"gold"}]
execute if score @s yp.bt < #btrec2 yp.var run scoreboard players operation #btrec2 yp.var = @s yp.bt
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1
tag @s remove yp.bt.half
scoreboard players add @s yp.total 10
tellraw @s {"text":"总分 +10","color":"gold"}
scoreboard players reset @s yp.bt
execute in minecraft:overworld run tp @s 6656.5 241 9244.5 0 0
