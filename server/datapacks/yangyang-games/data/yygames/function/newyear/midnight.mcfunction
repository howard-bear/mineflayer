title @a times 10 100 20
title @a subtitle {"text":"羊羊服务器祝大家新年快乐","color":"yellow"}
title @a title {"text":"2027 新年快乐！","color":"gold","bold":true}
tellraw @a {"text":"🎆 2027 新年快乐！six seven！","color":"gold"}
execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 1
scoreboard players set #fw yg.var 3600
