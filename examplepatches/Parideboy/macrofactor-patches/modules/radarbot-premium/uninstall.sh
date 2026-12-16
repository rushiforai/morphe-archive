#!/system/bin/sh
D=/data/data/com.vialsoft.radarbot_free
U=$(stat -c %u "$D" 2>/dev/null)
[ -n "$U" ] && iptables -D OUTPUT -p tcp --dport 443 -m owner --uid-owner "$U" -m string --algo bm --string revenuecat -j REJECT 2>/dev/null
rm -f /data/local/tmp/radarbot-module.log
