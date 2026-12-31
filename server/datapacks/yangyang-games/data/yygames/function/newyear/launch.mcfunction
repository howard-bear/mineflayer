summon marker ~ ~ ~ {Tags:["yg.fw"]}
spreadplayers ~ ~ 0 16 false @e[type=marker,tag=yg.fw,distance=..1,limit=1]
execute at @e[type=marker,tag=yg.fw] run function yygames:newyear/rocket
kill @e[type=marker,tag=yg.fw]
