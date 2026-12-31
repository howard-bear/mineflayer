scoreboard players operation #s yp.var = @s yp.fl
scoreboard players operation #s yp.var /= #20 yp.var
tellraw @a [{"selector":"@s","color":"aqua"},{"text":" 在「踩踩消失」里撑了 ","color":"gold"},{"score":{"name":"#s","objective":"yp.var"},"color":"white"},{"text":" 秒","color":"gold"}]
execute if score #s yp.var matches 61.. run scoreboard players set #s yp.var 60
scoreboard players operation @s yp.total += #s yp.var
scoreboard players reset @s yp.fl
tp @s 6719.5 263 9207.5 90 0
