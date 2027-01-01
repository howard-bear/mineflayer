function yyportal:fest_calc
execute unless score #fest yp.var matches 1 run return run tellraw @s {"text":"这个游戏是节日限定的,元旦、春节、万圣节、圣诞期间开放。平时可以玩跑酷、冰船、射箭、弹床,或者去 菜单 → 乐园 玩大家做的地图。","color":"yellow"}
tag @s add yp.inpark
execute in minecraft:overworld run tp @s 6719.5 263 9207.5 90 0
tellraw @s {"text":"踩踩消失：走进场地，踩过的地板马上会消失，一共三层，掉进水里就出局。人都掉下去后地板会自动恢复。","color":"gold"}
