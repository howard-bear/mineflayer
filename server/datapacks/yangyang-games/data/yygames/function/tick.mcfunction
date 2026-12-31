scoreboard players enable @a pk_back
scoreboard players enable @a pk_quit
scoreboard players enable @a pk_best
scoreboard players enable @a hs_join
scoreboard players enable @a hs_leave
execute if score #ny yg.var matches 0.. run function yygames:newyear/tick
execute if score #fw yg.var matches 1.. run function yygames:newyear/fireworks
function yygames:parkour/tick
function yygames:hideseek/tick
