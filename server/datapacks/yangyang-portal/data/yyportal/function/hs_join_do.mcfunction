execute if entity @s[tag=yg.hs.in] run return run tellraw @s {"text":"你已经报名了。人齐后右键旁边的蓝色方块开始；想退出输入 /trigger hs_leave","color":"gray"}
scoreboard players set @s hs_join 1
tellraw @s {"text":"报名成功！至少 2 人报名后，右键旁边的蓝色方块开始。","color":"green"}
