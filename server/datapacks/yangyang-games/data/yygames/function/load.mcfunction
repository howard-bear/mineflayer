scoreboard objectives add yg.var dummy
scoreboard objectives add yg.pk.time dummy
scoreboard objectives add yg.pk.best dummy
scoreboard objectives add yg.pk.cp dummy
scoreboard objectives add yg.pk.x dummy
scoreboard objectives add yg.pk.y dummy
scoreboard objectives add yg.pk.z dummy
scoreboard objectives add yg.pk.id dummy
scoreboard objectives add pk_back trigger
scoreboard objectives add pk_quit trigger
scoreboard objectives add pk_best trigger
scoreboard objectives add hs_join trigger
scoreboard objectives add hs_leave trigger
scoreboard players set #2 yg.var 2
scoreboard players set #10 yg.var 10
scoreboard players set #20 yg.var 20
scoreboard players set #1200 yg.var 1200
execute unless score #ny yg.var matches -2147483648.. run scoreboard players set #ny yg.var -1
execute unless score #fw yg.var matches -2147483648.. run scoreboard players set #fw yg.var 0
execute unless score #hs yg.var matches -2147483648.. run scoreboard players set #hs yg.var 0
execute unless score #hs_t yg.var matches -2147483648.. run scoreboard players set #hs_t yg.var 0
execute unless score #pkid yg.var matches -2147483648.. run scoreboard players set #pkid yg.var 0
bossbar add yygames:hs {"text":"躲猫猫"}
bossbar set yygames:hs color yellow
