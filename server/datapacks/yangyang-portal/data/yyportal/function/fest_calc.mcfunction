# 节日开关:#festdate 由服务器上的定时脚本按日本时间写入(1=节日期间);#festforce 1=强制开 2=强制关 0=按日期
execute unless score #festdate yp.var matches 0.. run scoreboard players set #festdate yp.var 0
execute unless score #festforce yp.var matches 0.. run scoreboard players set #festforce yp.var 0
scoreboard players operation #fest yp.var = #festdate yp.var
execute if score #festforce yp.var matches 1 run scoreboard players set #fest yp.var 1
execute if score #festforce yp.var matches 2 run scoreboard players set #fest yp.var 0
