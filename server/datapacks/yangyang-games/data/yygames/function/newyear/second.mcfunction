scoreboard players operation #s yg.var = #ny yg.var
scoreboard players operation #s yg.var /= #20 yg.var
execute if score #s yg.var matches 0 run return run function yygames:newyear/midnight
execute if score #s yg.var matches 600 run tellraw @a {"text":"距离 2027 年还有 10 分钟！","color":"gold"}
execute if score #s yg.var matches 300 run tellraw @a {"text":"距离 2027 年还有 5 分钟！","color":"gold"}
execute if score #s yg.var matches 60 run tellraw @a {"text":"距离 2027 年还有 1 分钟！","color":"gold"}
execute if score #s yg.var matches 11..60 run title @a actionbar [{"text":"距离 2027 年还有 ","color":"yellow"},{"score":{"name":"#s","objective":"yg.var"},"color":"gold","bold":true},{"text":" 秒","color":"yellow"}]
execute if score #s yg.var matches 1..10 run title @a times 0 20 5
execute if score #s yg.var matches 1..10 run title @a title {"score":{"name":"#s","objective":"yg.var"},"color":"gold","bold":true}
execute if score #s yg.var matches 1..10 as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 1 1
