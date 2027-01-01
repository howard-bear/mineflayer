#!/usr/bin/env python3
# 羊羊服:按日本时间判断今天是不是节日,把结果写进游戏里的 #festdate(1=节日期间)。
# 节日限定的小游戏入口读这个值;服主可用 /function yyportal:fest_on|fest_off|fest_auto 手动覆盖。
import datetime, subprocess, sys
from zoneinfo import ZoneInfo

RCON = '/usr/local/bin/mc-rcon'

# 每年固定的节日 (起 月,日) ~ (止 月,日),含首尾
FIXED = [
    ('元旦', (12, 31), (1, 3)),
    ('万圣节', (10, 30), (11, 1)),
    ('圣诞', (12, 24), (12, 26)),
]
# 春节:除夕到初七。大年初一的日期每年不同,到 2031 年要补表。
CNY = {2027: (2, 6), 2028: (1, 26), 2029: (2, 13), 2030: (2, 3), 2031: (1, 23)}


def festival(today):
    md = (today.month, today.day)
    for name, a, b in FIXED:
        if a <= b:
            if a <= md <= b:
                return name
        elif md >= a or md <= b:      # 跨年
            return name
    if today.year in CNY:
        m, d = CNY[today.year]
        first = datetime.date(today.year, m, d)
        if first - datetime.timedelta(days=1) <= today <= first + datetime.timedelta(days=6):
            return '春节'
    return None


def main():
    today = datetime.datetime.now(ZoneInfo('Asia/Tokyo')).date()
    if len(sys.argv) > 1:             # 测试用:yy-festival.py 2027-02-06
        today = datetime.date.fromisoformat(sys.argv[1])
        print(today, festival(today))
        return
    name = festival(today)
    out = subprocess.run([RCON, 'scoreboard players set #festdate yp.var %d' % (1 if name else 0)],
                         capture_output=True, text=True, timeout=15).stdout
    print(today, name or '平时', '|', out.strip()[:80])


main()
