effect give @s minecraft:jump_boost 2 6 true
execute store result score @s yp.h run data get entity @s Pos[1]
scoreboard players remove @s yp.h 241
execute if score @s yp.h > @s yp.hb run scoreboard players operation @s yp.hb = @s yp.h
title @s actionbar [{"text":"高度 ","color":"green"},{"score":{"name":"@s","objective":"yp.h"},"color":"white"},{"text":" 格　最高 ","color":"green"},{"score":{"name":"@s","objective":"yp.hb"},"color":"gold"},{"text":" 格","color":"green"}]
