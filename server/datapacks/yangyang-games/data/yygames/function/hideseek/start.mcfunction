execute if score #hs yg.var matches 1.. run return run tellraw @s {"text":"躲猫猫已经在进行中。","color":"red"}
execute store result score #n yg.var if entity @a[tag=yg.hs.in]
execute if score #n yg.var matches ..1 run return run tellraw @s {"text":"至少要 2 个人报名才能开始（/trigger hs_join）。","color":"red"}
kill @e[type=marker,tag=yg.hs.origin]
execute align xyz positioned ~0.5 ~ ~0.5 run summon marker ~ ~ ~ {Tags:["yg.hs.origin"]}
tag @a remove yg.hs.play
tag @a remove yg.hs.seeker
tag @a remove yg.hs.hider
tag @a[tag=yg.hs.in] add yg.hs.play
tag @r[tag=yg.hs.play] add yg.hs.seeker
tag @a[tag=yg.hs.play,tag=!yg.hs.seeker] add yg.hs.hider
tp @a[tag=yg.hs.play] ~ ~ ~
scoreboard players set #hs yg.var 1
scoreboard players set #hs_t yg.var 600
bossbar set yygames:hs max 600
bossbar set yygames:hs name {"text":"躲藏时间","color":"yellow"}
bossbar set yygames:hs visible true
effect give @a[tag=yg.hs.seeker] minecraft:blindness 31 0 true
title @a[tag=yg.hs.play] times 5 60 10
title @a[tag=yg.hs.hider] subtitle {"text":"30 秒内躲好，别跑出 80 格","color":"yellow"}
title @a[tag=yg.hs.hider] title {"text":"快躲起来！","color":"green"}
title @a[tag=yg.hs.seeker] subtitle {"text":"30 秒后开始抓人","color":"yellow"}
title @a[tag=yg.hs.seeker] title {"text":"你是抓捕者","color":"red"}
tellraw @a[tag=yg.hs.play] [{"text":"躲猫猫开始！抓捕者是 ","color":"yellow"},{"selector":"@a[tag=yg.hs.seeker]","color":"red"},{"text":"。被碰到就会变成抓捕者。","color":"yellow"}]
