tag @s remove yg.hs.hider
tag @s add yg.hs.seeker
tellraw @a[tag=yg.hs.play] [{"selector":"@s","color":"aqua"},{"text":" 被抓到了，变成了抓捕者！","color":"red"}]
title @s times 5 40 10
title @s title {"text":"你被抓到了","color":"red"}
execute at @s run playsound minecraft:entity.villager.no master @s ~ ~ ~ 1 1
