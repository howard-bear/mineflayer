scoreboard players operation #s yp.var = @s yp.bt
scoreboard players operation #s yp.var /= #20 yp.var
scoreboard players operation #d yp.var = @s yp.bt
scoreboard players operation #d yp.var %= #20 yp.var
scoreboard players operation #d yp.var /= #2 yp.var
tellraw @a [{"text":"🚤 ","color":"aqua"},{"selector":"@s","color":"aqua"},{"text":" 冰上划船一圈用时 ","color":"gold"},{"score":{"name":"#s","objective":"yp.var"},"color":"white"},{"text":".","color":"white"},{"score":{"name":"#d","objective":"yp.var"},"color":"white"},{"text":" 秒","color":"gold"}]
execute unless score #btrec yp.var matches 1.. run scoreboard players set #btrec yp.var 2147483647
execute if score @s yp.bt < #btrec yp.var run tellraw @a [{"text":"🏆 ","color":"gold"},{"selector":"@s","color":"gold"},{"text":" 刷新了冰上划船全服纪录！","color":"gold"}]
execute if score @s yp.bt < #btrec yp.var run scoreboard players operation #btrec yp.var = @s yp.bt
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1
tag @s remove yp.bt.half
scoreboard players add @s yp.total 10
tellraw @s {"text":"总分 +10","color":"gold"}
scoreboard players set @s yp.bt 1
