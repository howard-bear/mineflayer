tellraw @a[tag=yg.hs.in] [{"text":"躲猫猫结束：时间到！躲到最后的赢家：","color":"green"},{"selector":"@a[tag=yg.hs.hider]","color":"aqua"}]
execute as @a[tag=yg.hs.hider] at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 1 1
function yygames:hideseek/end
