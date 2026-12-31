scoreboard players set @s yp.bt 1
tag @s remove yp.bt.half
tellraw @s {"text":"计时开始！绕一圈回到红色拱门。","color":"green"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 1 1.5
