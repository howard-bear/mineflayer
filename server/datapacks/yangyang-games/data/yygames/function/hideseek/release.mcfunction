scoreboard players set #hs yg.var 2
scoreboard players set #hs_t yg.var 6000
bossbar set yygames:hs max 6000
bossbar set yygames:hs name {"text":"抓捕时间","color":"red"}
effect clear @a[tag=yg.hs.seeker] minecraft:blindness
title @a[tag=yg.hs.play] times 5 40 10
title @a[tag=yg.hs.play] title {"text":"抓捕开始！","color":"red"}
execute as @a[tag=yg.hs.play] at @s run playsound minecraft:entity.ender_dragon.growl master @s ~ ~ ~ 0.5 1
