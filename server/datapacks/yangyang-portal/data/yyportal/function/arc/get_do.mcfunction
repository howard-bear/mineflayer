execute if items entity @s container.* bow[custom_data~{yp:1b}] run return run tellraw @s {"text":"你已经有靶场弓了。","color":"gray"}
give @s bow[custom_data={yp:1b},unbreakable={},enchantments={levels:{"minecraft:infinity":1}},item_name='{"text":"靶场弓","color":"gold"}'] 1
execute unless items entity @s container.* arrow[custom_data~{yp:1b}] run give @s arrow[custom_data={yp:1b},item_name='{"text":"靶场箭","color":"gold"}'] 1
tellraw @s {"text":"拿好弓箭！箭射不完。离开靶场时会自动收回。","color":"gold"}
