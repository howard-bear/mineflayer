tag @s remove yg.pk.run
tellraw @a [{"selector":"@s","color":"aqua"},{"text":" 完成了跑酷，用时 ","color":"green"},{"score":{"name":"#s","objective":"yg.var"},"color":"white"},{"text":".","color":"white"},{"score":{"name":"#d","objective":"yg.var"},"color":"white"},{"text":" 秒","color":"green"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1
scoreboard players set #pb yg.var 0
execute unless score @s yg.pk.best matches 1.. run scoreboard players set #pb yg.var 1
execute if score @s yg.pk.best matches 1.. if score @s yg.pk.time < @s yg.pk.best run scoreboard players set #pb yg.var 1
execute if score #pb yg.var matches 1 run scoreboard players operation @s yg.pk.best = @s yg.pk.time
execute if score #pb yg.var matches 1 run tellraw @s {"text":"这是你的个人最好成绩！","color":"yellow"}
execute unless score #pkrec yg.var matches 1.. run scoreboard players set #pkrec yg.var 2147483647
execute if score @s yg.pk.time < #pkrec yg.var run function yygames:parkour/record
