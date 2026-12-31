execute as @e[type=minecraft:oak_boat,x=6649,y=239,z=9249,dx=122,dy=8,dz=62] unless data entity @s Passengers[0] run kill @s
execute in minecraft:overworld run summon minecraft:oak_boat 6660.5 241.2 9253.5 {Rotation:[-90f,0f]}
tellraw @s {"text":"船已放到赛道起点（前面缺口进去就是），右键坐上去，往前划过红色拱门开始计时。","color":"aqua"}
