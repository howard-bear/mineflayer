scoreboard players remove #fw yg.var 1
scoreboard players operation #m yg.var = #fw yg.var
scoreboard players operation #m yg.var %= #10 yg.var
execute if score #m yg.var matches 0 as @a at @s run function yygames:newyear/launch
