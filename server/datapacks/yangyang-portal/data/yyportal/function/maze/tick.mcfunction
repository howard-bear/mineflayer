execute as @a[tag=yp.inpark,x=6660,y=240,z=9168,dx=30,dy=3,dz=30] run scoreboard players add @s yp.mz 1
execute as @a[tag=yp.inpark,x=6691,y=240,z=9196,dx=2,dy=3,dz=2] run function yyportal:maze/done
execute as @a[x=6653,y=240,z=9165,dx=6,dy=3,dz=8,scores={yp.mz=1..}] run scoreboard players reset @s yp.mz
