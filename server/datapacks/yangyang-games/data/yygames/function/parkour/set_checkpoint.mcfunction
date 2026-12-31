execute align xyz positioned ~0.5 ~ ~0.5 run summon marker ~ ~ ~ {Tags:["yg.pk","yg.pk.cp","yg.pk.new"]}
scoreboard players add #pkid yg.var 1
scoreboard players operation @e[type=marker,tag=yg.pk.new] yg.pk.id = #pkid yg.var
tag @e[type=marker,tag=yg.pk.new] remove yg.pk.new
tellraw @s {"text":"检查点已设在你脚下。","color":"green"}
