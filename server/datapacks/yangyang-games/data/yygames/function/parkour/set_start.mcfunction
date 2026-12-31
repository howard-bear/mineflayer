kill @e[type=marker,tag=yg.pk.start]
execute align xyz positioned ~0.5 ~ ~0.5 run summon marker ~ ~ ~ {Tags:["yg.pk","yg.pk.start"]}
tellraw @s {"text":"跑酷起点已设在你脚下。","color":"green"}
