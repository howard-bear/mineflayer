#!/bin/bash
# 跨年倒计时校准:目标 = 北京时间 2027-01-01 00:00 = 日本时间 01:00
T=$(date -d "2027-01-01 01:00:00 JST" +%s)
LOG=$HOME/ny-sync.log
setny(){ now=$(date +%s); rem=$((T-now)); [ $rem -gt 0 ] || return; bash ~/planoff/rc.sh "scoreboard players set #ny yg.var $((rem*20))" </dev/null >/dev/null 2>&1; echo "$(date '+%F %T') set #ny to $((rem*20)) ticks ($rem s left) [$1]" >> $LOG; }
for before in 150 45; do
  now=$(date +%s); w=$((T-before-now)); [ $w -gt 0 ] && sleep $w
  setny "resync T-$before"
done
