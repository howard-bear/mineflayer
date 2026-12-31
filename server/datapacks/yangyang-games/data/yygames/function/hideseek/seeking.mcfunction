scoreboard players remove #hs_t yg.var 1
bossbar set yygames:hs players @a[tag=yg.hs.play]
execute store result bossbar yygames:hs value run scoreboard players get #hs_t yg.var
effect give @a[tag=yg.hs.seeker] minecraft:glowing 2 0 true
execute as @a[tag=yg.hs.seeker] at @s as @a[tag=yg.hs.hider,distance=..2] run function yygames:hideseek/caught
execute at @e[type=marker,tag=yg.hs.origin,limit=1] as @a[tag=yg.hs.play] unless entity @s[distance=..80] run function yygames:hideseek/out_of_bounds
function yygames:hideseek/check_end
execute if score #hs yg.var matches 2 if score #hs_t yg.var matches ..0 run function yygames:hideseek/hiders_win
