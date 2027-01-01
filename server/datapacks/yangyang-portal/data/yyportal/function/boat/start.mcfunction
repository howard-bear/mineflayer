scoreboard players set @s yp.bt 1
tag @s remove yp.bt.half
tellraw @s {"text":"计时开始！一路冲到黑白终点门。","color":"green"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 1 1.5
