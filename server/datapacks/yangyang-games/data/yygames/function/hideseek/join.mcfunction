scoreboard players set @s hs_join 0
tag @s add yg.hs.in
tellraw @a [{"selector":"@s","color":"aqua"},{"text":" 报名了躲猫猫！输入 /trigger hs_join 一起玩。","color":"yellow"}]
execute if score #hs yg.var matches 1.. run tellraw @s {"text":"这一局已经开始，你会从下一局加入。","color":"gray"}
