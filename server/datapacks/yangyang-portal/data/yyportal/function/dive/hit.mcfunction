execute if entity @s[x=6703,y=238,z=9171,dx=4,dy=4,dz=4] run function yyportal:dive/big
execute if entity @s[x=6713,y=238,z=9180,dx=2,dy=4,dz=2] run function yyportal:dive/mid
execute if entity @s[x=6710,y=238,z=9176,dx=0,dy=4,dz=0] run function yyportal:dive/small
playsound minecraft:entity.player.splash.high_speed master @s ~ ~ ~ 1 1
tp @s 6697.5 285 9178.5 -90 0
