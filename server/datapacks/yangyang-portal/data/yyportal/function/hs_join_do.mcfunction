function yyportal:fest_calc
execute unless score #fest yp.var matches 1 run return run tellraw @s {"text":"这个游戏是节日限定的,元旦、春节、万圣节、圣诞期间开放。平时可以玩跑酷、冰船、射箭、弹床,或者去 菜单 → 乐园 玩大家做的地图。","color":"yellow"}
execute if entity @s[tag=yg.hs.in] run return run tellraw @s {"text":"你已经报名了。人齐后右键旁边的蓝色方块开始；想退出输入 /trigger hs_leave","color":"gray"}
scoreboard players set @s hs_join 1
tellraw @s {"text":"报名成功！至少 2 人报名后，右键旁边的蓝色方块开始。","color":"green"}
