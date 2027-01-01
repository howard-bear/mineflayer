function yyportal:fest_calc
execute unless score #fest yp.var matches 1 run return run tellraw @s {"text":"这个游戏是节日限定的,元旦、春节、万圣节、圣诞期间开放。平时可以玩跑酷、冰船、射箭、弹床,或者去 菜单 → 乐园 玩大家做的地图。","color":"yellow"}
execute unless entity @s[tag=yg.hs.in] run return run tellraw @s {"text":"先右键金色方块报名，才能开始躲猫猫。","color":"red"}
execute at @e[type=marker,tag=yp.hsarena,limit=1] run function yygames:hideseek/start
