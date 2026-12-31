execute as @e[type=interaction,tag=yp.go] if data entity @s interaction run function yyportal:go
execute as @e[type=interaction,tag=yp.go] if data entity @s attack run function yyportal:go_hit
execute as @e[type=interaction,tag=yp.back] if data entity @s interaction run function yyportal:back
execute as @e[type=interaction,tag=yp.back] if data entity @s attack run function yyportal:back_hit
execute as @a[tag=yg.pk.run,gamemode=!creative,gamemode=!spectator,x=6740,y=222,z=9150,dx=340,dy=13,dz=60] at @s run function yyportal:fall
execute as @a[tag=yp.inpk,tag=!yg.pk.run,gamemode=!creative,gamemode=!spectator,x=6740,y=222,z=9150,dx=340,dy=13,dz=60] at @s run function yyportal:fall
execute as @e[type=interaction,tag=yp.hsjoin] if data entity @s interaction run function yyportal:hs_join
execute as @e[type=interaction,tag=yp.hsjoin] if data entity @s attack run function yyportal:hs_join_hit
execute as @e[type=interaction,tag=yp.hsstart] if data entity @s interaction run function yyportal:hs_start
execute as @e[type=interaction,tag=yp.hsstart] if data entity @s attack run function yyportal:hs_start_hit
execute as @e[type=interaction,tag=yp.fw] if data entity @s interaction run function yyportal:fw
execute as @e[type=interaction,tag=yp.fw] if data entity @s attack run function yyportal:fw_hit
# ---- 游乐园(高空跳水 / 踩踩消失 / 迷宫) ----
execute as @e[type=interaction,tag=yp.godive] if data entity @s interaction run function yyportal:go_dive
execute as @e[type=interaction,tag=yp.godive] if data entity @s attack run function yyportal:go_dive_hit
execute as @e[type=interaction,tag=yp.gofloor] if data entity @s interaction run function yyportal:go_floor
execute as @e[type=interaction,tag=yp.gofloor] if data entity @s attack run function yyportal:go_floor_hit
execute as @e[type=interaction,tag=yp.gomaze] if data entity @s interaction run function yyportal:go_maze
execute as @e[type=interaction,tag=yp.gomaze] if data entity @s attack run function yyportal:go_maze_hit
tag @a[tag=yp.inpark] add yp.tmp
tag @a[x=6650,y=200,z=9160,dx=80,dy=100,dz=65] remove yp.tmp
tag @a[x=6645,y=200,z=9235,dx=195,dy=130,dz=80] remove yp.tmp
scoreboard players add @a[tag=yp.tmp] yp.out 1
scoreboard players set @a[tag=yp.inpark,tag=!yp.tmp] yp.out 0
effect give @a[tag=yp.inpark,tag=!yp.tmp] minecraft:resistance 2 255 true
execute as @a[tag=yp.tmp,scores={yp.out=100..}] run function yyportal:leave_park
tag @a[tag=yp.tmp] remove yp.tmp
execute as @a[tag=yp.inpark,x=6700,y=239,z=9168,dx=20,dy=2,dz=20] at @s run function yyportal:dive/land
function yyportal:floor/tick
function yyportal:maze/tick
execute as @a[tag=yp.inpark,gamemode=!creative,gamemode=!spectator,x=6650,y=200,z=9160,dx=80,dy=34,dz=65] run function yyportal:park_fall
# ---- 游乐园二区(冰上划船 / 射箭 / 弹跳床) ----
execute as @e[type=interaction,tag=yp.goboat] if data entity @s interaction run function yyportal:go_boat
execute as @e[type=interaction,tag=yp.goboat] if data entity @s attack run function yyportal:go_boat_hit
execute as @e[type=interaction,tag=yp.goarc] if data entity @s interaction run function yyportal:go_arc
execute as @e[type=interaction,tag=yp.goarc] if data entity @s attack run function yyportal:go_arc_hit
execute as @e[type=interaction,tag=yp.gotramp] if data entity @s interaction run function yyportal:go_tramp
execute as @e[type=interaction,tag=yp.gotramp] if data entity @s attack run function yyportal:go_tramp_hit
execute as @e[type=interaction,tag=yp.boatget] if data entity @s interaction run function yyportal:boat/get
execute as @e[type=interaction,tag=yp.boatget] if data entity @s attack run function yyportal:boat/get_hit
execute as @e[type=interaction,tag=yp.arcbow] if data entity @s interaction run function yyportal:arc/get
execute as @e[type=interaction,tag=yp.arcbow] if data entity @s attack run function yyportal:arc/get_hit
function yyportal:boat/tick
function yyportal:arc/tick
function yyportal:tramp/tick
execute as @a[tag=yp.inpark,gamemode=!creative,gamemode=!spectator,x=6645,y=200,z=9235,dx=195,dy=34,dz=80] run function yyportal:park2_fall
scoreboard players add #c40 yp.var 1
execute if score #c40 yp.var matches 40.. run function yyportal:sweep
# ---- 总分:跑酷通关 +50(起跑过的人踏上终点岛) ----
tag @a[tag=yg.pk.run] add yp.pkseen
execute as @a[tag=yp.pkseen,x=7047,y=260,z=9175,dx=6,dy=4,dz=6] run function yyportal:pk_done
