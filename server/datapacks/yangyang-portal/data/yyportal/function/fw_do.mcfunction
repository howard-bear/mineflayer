function yyportal:fest_calc
execute unless score #fest yp.var matches 1 run return run tellraw @s {"text":"这个游戏是节日限定的,元旦、春节、万圣节、圣诞期间开放。平时可以玩跑酷、冰船、射箭、弹床,或者去 菜单 → 乐园 玩大家做的地图。","color":"yellow"}
execute if score #fw yg.var matches 1.. run return run tellraw @s {"text":"烟花正在放呢，等这一轮放完再点。","color":"gray"}
tellraw @a [{"selector":"@s","color":"aqua"},{"text":" 点燃了烟花！","color":"gold"}]
function yygames:newyear/show
