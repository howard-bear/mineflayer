$scoreboard players set #ny yg.var $(minutes)
scoreboard players operation #ny yg.var *= #1200 yg.var
$tellraw @a {"text":"跨年倒计时已设定：$(minutes) 分钟后迎接 2027！","color":"gold"}
