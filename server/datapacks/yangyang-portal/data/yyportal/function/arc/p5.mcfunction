scoreboard players add @s yp.arc 5
scoreboard players add @s yp.total 5
tellraw @a [{"text":"🎯 ","color":"red"},{"selector":"@s","color":"aqua"},{"text":" 射中了最远的靶子 +5！累计 ","color":"gold"},{"score":{"name":"@s","objective":"yp.arc"},"color":"white"},{"text":" 分","color":"gold"}]
execute at @s run playsound minecraft:entity.arrow.hit_player master @s ~ ~ ~ 1 1.6
