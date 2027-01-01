function yyportal:fest_calc
execute unless score #fest yp.var matches 1 run return run tellraw @s {"text":"这个游戏是节日限定的,元旦、春节、万圣节、圣诞期间开放。平时可以玩跑酷、冰船、射箭、弹床,或者去 菜单 → 乐园 玩大家做的地图。","color":"yellow"}
tag @s add yp.inpark
execute in minecraft:overworld run tp @s 6656.5 241 9169.5 -90 0
tellraw @s {"text":"迷宫：从前面的入口进去，找到金色出口。走出去会公布用时。","color":"green"}
