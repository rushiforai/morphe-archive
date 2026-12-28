#!/usr/bin/env bash
# Changes the running fake event.
#   control.sh message I|A|E "text"   Director message: info, alert or emergency
#   control.sh other Ann 4 5          The other scorekeeper gives Ann a 5 on hole 4
#   control.sh offline | online       Lose or restore the connection
#   control.sh cards                  Scorecards on the server
#   control.sh hold back|up|select|down
set -euo pipefail
send() { curl -sS "http://127.0.0.1:8787/ctl/$1" ${2:+-d "$2"}; echo; }
case ${1:-} in
  message) send message "$(python3 -c 'import json,sys; print(json.dumps({"type": sys.argv[1], "text": sys.argv[2]}))' "$2" "$3")" ;;
  other) send other "$(python3 -c 'import json,sys; print(json.dumps({"player": sys.argv[1], "hole": int(sys.argv[2]), "score": int(sys.argv[3])}))' "$2" "$3" "$4")" ;;
  offline) send down '{"down":true}' ;;
  online) send down '{"down":false}' ;;
  cards) send cards ;;
  hold) python3 "$(dirname "$0")/watch.py" "$2:900" ;;
  *) sed -n '2,7s/^# *//p' "$0"; exit 1 ;;
esac
