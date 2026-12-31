scoreboard players operation @s yg.pk.cp = #id yg.var
execute store result score @s yg.pk.x run data get entity @e[type=marker,tag=yg.pk.cp,distance=..1.5,limit=1,sort=nearest] Pos[0] 100
execute store result score @s yg.pk.y run data get entity @e[type=marker,tag=yg.pk.cp,distance=..1.5,limit=1,sort=nearest] Pos[1] 100
execute store result score @s yg.pk.z run data get entity @e[type=marker,tag=yg.pk.cp,distance=..1.5,limit=1,sort=nearest] Pos[2] 100
tellraw @s {"text":"✔ 到达检查点！","color":"aqua"}
playsound minecraft:entity.experience_orb.pickup master @s ~ ~ ~ 1 1
