scoreboard players operation #m yg.var = #ny yg.var
scoreboard players operation #m yg.var %= #20 yg.var
execute if score #m yg.var matches 0 run function yygames:newyear/second
scoreboard players remove #ny yg.var 1
