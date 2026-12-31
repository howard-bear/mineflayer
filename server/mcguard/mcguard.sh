#!/bin/sh
# mcguard: per-source-IP limit on NEW connections to the Minecraft Java port, plus a block list.
# Config: /etc/mcguard.conf  (PORT, RATE, BURST, BLOCK="ip ...", TRUST="ip ...")
set -u
. /etc/mcguard.conf
stop() {
  for T in iptables ip6tables; do
    command -v $T >/dev/null 2>&1 || continue
    while $T -D INPUT -p tcp --dport "$PORT" -m conntrack --ctstate NEW -j MCGUARD 2>/dev/null; do :; done
    $T -F MCGUARD 2>/dev/null; $T -X MCGUARD 2>/dev/null
  done
  return 0
}
start() {
  stop
  iptables -N MCGUARD
  iptables -A MCGUARD -i lo -j RETURN
  for a in $TRUST; do iptables -A MCGUARD -s "$a" -j RETURN; done
  for a in $BLOCK; do iptables -A MCGUARD -s "$a" -j DROP; done
  iptables -A MCGUARD -m hashlimit --hashlimit-name mcjoin4 --hashlimit-mode srcip --hashlimit-above "$RATE" --hashlimit-burst "$BURST" --hashlimit-htable-expire 120000 -j DROP
  iptables -I INPUT 1 -p tcp --dport "$PORT" -m conntrack --ctstate NEW -j MCGUARD
  if command -v ip6tables >/dev/null 2>&1; then
    ip6tables -N MCGUARD
    ip6tables -A MCGUARD -i lo -j RETURN
    ip6tables -A MCGUARD -m hashlimit --hashlimit-name mcjoin6 --hashlimit-mode srcip --hashlimit-srcmask 64 --hashlimit-above "$RATE" --hashlimit-burst "$BURST" --hashlimit-htable-expire 120000 -j DROP
    ip6tables -I INPUT 1 -p tcp --dport "$PORT" -m conntrack --ctstate NEW -j MCGUARD
  fi
}
case "${1:-}" in start) start;; stop) stop;; status) iptables -nvL MCGUARD;; *) echo "usage: $0 start|stop|status"; exit 2;; esac
