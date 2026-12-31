execute unless entity @s[tag=yg.hs.in] run return run tellraw @s {"text":"先右键金色方块报名，才能开始躲猫猫。","color":"red"}
execute at @e[type=marker,tag=yp.hsarena,limit=1] run function yygames:hideseek/start
