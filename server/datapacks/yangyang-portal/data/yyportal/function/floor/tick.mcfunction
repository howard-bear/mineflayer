execute as @a[tag=yp.inpark,gamemode=!creative,gamemode=!spectator,x=6700,y=244,z=9200,dx=14,dy=24,dz=14] at @s run function yyportal:floor/on
scoreboard players add #fc yp.var 1
execute if score #fc yp.var matches 7.. run function yyportal:floor/step
execute if score #dirty yp.var matches 1 unless entity @a[x=6700,y=244,z=9200,dx=14,dy=24,dz=14] run function yyportal:floor/reset
execute as @a[tag=yp.inpark,x=6700,y=240,z=9200,dx=14,dy=2,dz=14] at @s if block ~ ~ ~ water run function yyportal:floor/out
