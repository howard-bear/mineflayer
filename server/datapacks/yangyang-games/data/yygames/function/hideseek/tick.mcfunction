execute as @a[scores={hs_join=1..}] run function yygames:hideseek/join
execute as @a[scores={hs_leave=1..}] run function yygames:hideseek/leave
execute if score #hs yg.var matches 1 run function yygames:hideseek/hiding
execute if score #hs yg.var matches 2 run function yygames:hideseek/seeking
