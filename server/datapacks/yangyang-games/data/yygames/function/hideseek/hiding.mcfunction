scoreboard players remove #hs_t yg.var 1
execute at @e[type=marker,tag=yg.hs.origin,limit=1] run tp @a[tag=yg.hs.seeker] ~ ~ ~
bossbar set yygames:hs players @a[tag=yg.hs.play]
execute store result bossbar yygames:hs value run scoreboard players get #hs_t yg.var
execute if score #hs_t yg.var matches ..0 run function yygames:hideseek/release
function yygames:hideseek/check_end
