scoreboard players add @s yp.dive 1
scoreboard players add @s yp.total 1
tellraw @s [{"text":"跳进大池 +1 分！你现在 ","color":"green"},{"score":{"name":"@s","objective":"yp.dive"},"color":"white"},{"text":" 分","color":"green"}]
