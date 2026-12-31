kill @e[type=marker,tag=yg.pk.finish]
execute align xyz positioned ~0.5 ~ ~0.5 run summon marker ~ ~ ~ {Tags:["yg.pk","yg.pk.finish"]}
tellraw @s {"text":"跑酷终点已设在你脚下。","color":"green"}
