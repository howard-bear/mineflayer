execute as @a[tag=yp.inpark,scores={yp.bt=1..},x=6649,y=239,z=9249,dx=122,dy=8,dz=62] run function yyportal:boat/run
execute as @a[tag=yp.inpark,x=6664,y=239,z=9250,dx=2,dy=6,dz=6] run function yyportal:boat/line
execute as @a[tag=yp.inpark,scores={yp.bt=1..},x=6708,y=239,z=9304,dx=4,dy=6,dz=6] run tag @s add yp.bt.half
execute as @a[scores={yp.bt=1..},x=6650,y=239,z=9241,dx=12,dy=6,dz=7] run function yyportal:boat/stop
