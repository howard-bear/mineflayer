scoreboard players set @s hs_leave 0
tag @s remove yg.hs.in
tag @s remove yg.hs.play
tag @s remove yg.hs.seeker
tag @s remove yg.hs.hider
effect clear @s minecraft:glowing
effect clear @s minecraft:blindness
tellraw @s {"text":"已退出躲猫猫。","color":"gray"}
