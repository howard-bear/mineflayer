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
