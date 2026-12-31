execute unless entity @s[tag=yg.pk.run] run tellraw @s {"text":"跑酷开始！离开起点就开始计时。/trigger pk_back 回检查点，/trigger pk_quit 退出。","color":"green"}
tag @s add yg.pk.run
scoreboard players set @s yg.pk.time 0
scoreboard players set @s yg.pk.cp 0
execute store result score @s yg.pk.x run data get entity @e[type=marker,tag=yg.pk.start,distance=..1.5,limit=1,sort=nearest] Pos[0] 100
execute store result score @s yg.pk.y run data get entity @e[type=marker,tag=yg.pk.start,distance=..1.5,limit=1,sort=nearest] Pos[1] 100
execute store result score @s yg.pk.z run data get entity @e[type=marker,tag=yg.pk.start,distance=..1.5,limit=1,sort=nearest] Pos[2] 100
