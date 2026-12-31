execute as @e[type=interaction,tag=yp.go] if data entity @s interaction run function yyportal:go
execute as @e[type=interaction,tag=yp.go] if data entity @s attack run function yyportal:go_hit
execute as @e[type=interaction,tag=yp.back] if data entity @s interaction run function yyportal:back
execute as @e[type=interaction,tag=yp.back] if data entity @s attack run function yyportal:back_hit
