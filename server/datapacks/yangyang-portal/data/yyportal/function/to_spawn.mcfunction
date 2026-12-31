tag @s remove yg.pk.run
tag @s remove yp.inpk
scoreboard players reset @s yp.fl
scoreboard players reset @s yp.mz
function yyportal:leave_park
execute in minecraft:overworld run tp @s 8.5 65 15.5 0 0
tellraw @s {"text":"已回到出生点。","color":"gray"}
