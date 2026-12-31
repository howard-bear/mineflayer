scoreboard players operation #s yp.var = @s yp.mz
scoreboard players operation #s yp.var /= #20 yp.var
tellraw @a [{"text":"🧭 ","color":"green"},{"selector":"@s","color":"aqua"},{"text":" 走出了迷宫，用时 ","color":"green"},{"score":{"name":"#s","objective":"yp.var"},"color":"white"},{"text":" 秒","color":"green"}]
scoreboard players reset @s yp.mz
scoreboard players add @s yp.total 20
tellraw @s {"text":"总分 +20","color":"gold"}
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1
tp @s 6656.5 241 9169.5 -90 0
