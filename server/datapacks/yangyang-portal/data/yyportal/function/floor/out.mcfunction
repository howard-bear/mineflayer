scoreboard players operation #s yp.var = @s yp.fl
scoreboard players operation #s yp.var /= #20 yp.var
tellraw @a [{"selector":"@s","color":"aqua"},{"text":" 在「踩踩消失」里撑了 ","color":"gold"},{"score":{"name":"#s","objective":"yp.var"},"color":"white"},{"text":" 秒","color":"gold"}]
scoreboard players reset @s yp.fl
tp @s 6719.5 263 9207.5 90 0
