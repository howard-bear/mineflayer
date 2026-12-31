scoreboard players add @s yp.arc 1
scoreboard players add @s yp.total 1
tellraw @s [{"text":"🎯 命中近靶 +1，累计 ","color":"green"},{"score":{"name":"@s","objective":"yp.arc"},"color":"white"},{"text":" 分","color":"green"}]
execute at @s run playsound minecraft:entity.arrow.hit_player master @s ~ ~ ~ 1 1
