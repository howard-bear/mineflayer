execute as @e[type=minecraft:oak_boat,x=6649,y=239,z=9249,dx=122,dy=46,dz=62] unless data entity @s Passengers[0] run kill @s
execute in minecraft:overworld run summon minecraft:oak_boat 6663.5 271.2 9260.5 {Rotation:[-90f,0f]}
scoreboard players reset @s yp.bt
execute in minecraft:overworld run tp @s 6661.5 271 9260.5 -90 0
tellraw @s {"text":"已到山顶起点。右键坐上面前的船，往前冲过红色拱门开始计时：下坡、断崖、分岔弯（内圈近但有雪）、雪堆，冲过黑白门结束。","color":"aqua"}
