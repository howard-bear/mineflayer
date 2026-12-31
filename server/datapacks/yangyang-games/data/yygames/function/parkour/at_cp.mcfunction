scoreboard players operation #id yg.var = @e[type=marker,tag=yg.pk.cp,distance=..1.5,limit=1,sort=nearest] yg.pk.id
execute unless score @s yg.pk.cp = #id yg.var run function yygames:parkour/reach_cp
