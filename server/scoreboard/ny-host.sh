#!/bin/bash
# 跨年夜由小麦一家替服主在聊天里招呼大家。目标时刻 T = 北京时间 2027-01-01 00:00 = 日本时间 01:00
T=$(date -d "2027-01-01 01:00:00 JST" +%s)
LOG=$HOME/ny-host.log
say(){ bash ~/planoff/rc.sh "sudo $1 c:$2" </dev/null >/dev/null 2>&1; echo "$(date '+%F %T') $1: $2" >> $LOG; }
at(){ now=$(date +%s); w=$((T+$1-now)); [ $w -lt -20 ] && return 1; [ $w -gt 0 ] && sleep $w; return 0; }
at -3600 && say XiaoMai "日本时间零点到啦，服主那边已经是 2027 年了！咱们再等一小时，北京时间零点一起跨年～"
at -1800 && say MaiNiang "离跨年还有半小时。出生点东边那排方块可以点：跑酷、跳水、射箭、划船、迷宫、踩踩消失、弹跳床、躲猫猫，玩了有总分，榜单在大屏背面。"
at -900 && say XiaoMai "服主在日本已经睡啦，今晚我们一家替他陪大家。还有 15 分钟，到点全服一起放烟花！"
at -590 && say MaiDou "还有不到 10 分钟！没上线的小伙伴快叫一下～"
at -290 && say MaiNiang "最后 5 分钟，找个开阔的地方，等会儿抬头看烟花。"
at -55 && say XiaoMai "最后一分钟！准备倒数——"
at 2 && say XiaoMai "新年快乐！！2027 来啦！"
at 4 && say MaiNiang "新年快乐～祝大家新的一年开开心心！"
at 6 && say MaiDou "新年快乐！six seven！"
at 25 && say XiaoMai "服主让我替他说：谢谢大家这一年来羊羊乐园玩，2027 祝大家学习进步、天天开心！"
at 210 && say MaiNiang "烟花放完啦。出生点的小游戏一直开着，随时来玩。太晚了，大家早点休息，晚安～"
echo "$(date '+%F %T') done" >> $LOG
