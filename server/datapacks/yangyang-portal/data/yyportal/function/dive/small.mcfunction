scoreboard players add @s yp.dive 10
scoreboard players add @s yp.total 10
tellraw @a [{"text":"💦 ","color":"aqua"},{"selector":"@s","color":"aqua"},{"text":" 跳进了红圈小水池 +10 分！累计 ","color":"gold"},{"score":{"name":"@s","objective":"yp.dive"},"color":"white"},{"text":" 分","color":"gold"}]
