#!/system/bin/sh
MODDIR=${0%/*}
exec >>"$MODDIR/run.log" 2>&1
echo "== SERVICE $(date)"

i=0
while [ $i -lt 180 ]; do
  for c in /data/user/0/com.vialsoft.radarbot_free /data/data/com.vialsoft.radarbot_free; do
    [ -d "$c" ] && { D=$c; break; }
  done
  [ -n "$D" ] && break
  sleep 2; i=$((i+2))
done
[ -n "$D" ] || { echo "service: no app dir"; exit 0; }
echo "service: D=$D uid=$(stat -c %u "$D")"

BK="$MODDIR/radarbot"
U=$(stat -c %u "$D")

# pro flag
P="$D/shared_prefs/com.vialsoft.radarbot_free_preferences.xml"
if [ -f "$P" ]; then
  grep -q 'PRO_UPGRADE_PREF_KEY" value="true"' "$P" || \
    sed -i 's|<map>|<map>\n    <boolean name="PRO_UPGRADE_PREF_KEY" value="true" />|' "$P"
else
  printf '<?xml version='"'"'1.0'"'"' encoding='"'"'utf-8'"'"' standalone='"'"'yes'"'"' ?>\n<map>\n    <boolean name="PRO_UPGRADE_PREF_KEY" value="true" />\n</map>\n' > "$P"
fi
chown "$U:$U" "$P"; chmod 660 "$P"

# gold/truck: re-key RevenueCat cache onto the anonymous id currently in use
S="$D/shared_prefs/com_revenuecat_purchases_preferences.xml"
TPL="$BK/custinfo.tpl"
if [ -f "$S" ] && [ -f "$TPL" ]; then
  if ! grep 'goog_TpYHftKOQLhAuLVwfalvPewJzNm\.\$RCAnonymousID:' "$S" | grep -q 'gold_access'; then
    ID=$(grep -o '\$RCAnonymousID:[0-9a-f]\{16,\}' "$S" | head -1)
    if [ -n "$ID" ]; then
      NOW=$(date -u +%Y-%m-%dT%H:%M:%SZ); MS="$(date +%s)000"
      sed -e "s|@ID@|$ID|g" -e "s|@NOW@|$NOW|g" -e "s|@MS@|$MS|g" "$TPL" > "$S.new"
      grep -v 'goog_TpYHftKOQLhAuLVwfalvPewJzNm\.\$RCAnonymousID:' "$S" \
        | sed 's|</map>|ZZ_INSERT\n</map>|' \
        | awk -v tpl="$S.new" '/ZZ_INSERT/{while((getline l < tpl)>0) print l; next} {print}' > "$S.tmp"
      chown "$U:$U" "$S.tmp"; chmod 660 "$S.tmp"; mv "$S.tmp" "$S"
      rm -f "$S.new" "$D/files/cci.par"
      echo "service: rekeyed $ID"
    fi
  fi
fi

# keep the SDK on its cache instead of the server's empty answer
iptables -C OUTPUT -p tcp --dport 443 -m owner --uid-owner "$U" -m string --algo bm --string revenuecat -j REJECT 2>/dev/null || \
  iptables -I OUTPUT 1 -p tcp --dport 443 -m owner --uid-owner "$U" -m string --algo bm --string revenuecat -j REJECT
echo "service: rc block uid=$U"
