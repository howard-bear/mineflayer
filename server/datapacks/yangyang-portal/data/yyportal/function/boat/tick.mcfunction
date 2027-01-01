execute as @a[tag=yp.inpark,scores={yp.bt=1..},x=6649,y=258,z=9249,dx=122,dy=30,dz=62] run function yyportal:boat/run
execute as @a[tag=yp.inpark,x=6668,y=270,z=9257,dx=2,dy=5,dz=6] unless score @s yp.bt matches 1.. run function yyportal:boat/start
execute as @a[tag=yp.inpark,scores={yp.bt=1..},x=6749,y=259,z=9301,dx=3,dy=6,dz=6] run function yyportal:boat/lap
execute as @a[tag=yp.inpark,x=6649,y=239,z=9249,dx=122,dy=18,dz=62] run function yyportal:boat/fell
execute as @a[scores={yp.bt=1..},x=6650,y=239,z=9241,dx=12,dy=6,dz=7] run function yyportal:boat/stop
