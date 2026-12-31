scoreboard players add @s yp.arc 3
scoreboard players add @s yp.total 3
tellraw @s [{"text":"🎯 命中中靶 +3，累计 ","color":"yellow"},{"score":{"name":"@s","objective":"yp.arc"},"color":"white"},{"text":" 分","color":"yellow"}]
execute at @s run playsound minecraft:entity.arrow.hit_player master @s ~ ~ ~ 1 1.3
