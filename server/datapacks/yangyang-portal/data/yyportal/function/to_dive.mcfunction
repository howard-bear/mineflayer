function yyportal:fest_calc
execute unless score #fest yp.var matches 1 run return run tellraw @s {"text":"这个游戏是节日限定的,元旦、春节、万圣节、圣诞期间开放。平时可以玩跑酷、冰船、射箭、弹床,或者去 菜单 → 乐园 玩大家做的地图。","color":"yellow"}
tag @s add yp.inpark
execute in minecraft:overworld run tp @s 6697.5 285 9178.5 -90 0
tellraw @s {"text":"高空跳水：走上跳板，跳进下面的水池。绿圈 +1，黄圈 +3，红圈 +10。没跳中也不会受伤。","color":"aqua"}
