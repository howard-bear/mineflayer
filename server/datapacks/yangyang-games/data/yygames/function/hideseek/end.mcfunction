scoreboard players set #hs yg.var 0
scoreboard players set #hs_t yg.var 0
bossbar set yygames:hs players
bossbar set yygames:hs visible false
effect clear @a[tag=yg.hs.play] minecraft:glowing
effect clear @a[tag=yg.hs.play] minecraft:blindness
tag @a remove yg.hs.play
tag @a remove yg.hs.seeker
tag @a remove yg.hs.hider
kill @e[type=marker,tag=yg.hs.origin]
