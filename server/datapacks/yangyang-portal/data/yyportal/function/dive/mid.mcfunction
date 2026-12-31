scoreboard players add @s yp.dive 3
scoreboard players add @s yp.total 3
tellraw @s [{"text":"跳进中池 +3 分！你现在 ","color":"yellow"},{"score":{"name":"@s","objective":"yp.dive"},"color":"white"},{"text":" 分","color":"yellow"}]
