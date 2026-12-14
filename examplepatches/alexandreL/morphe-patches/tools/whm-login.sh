#!/usr/bin/env bash
# Connexion automatique sur l'émulateur WHM (AVD Pixel_10_Pro_XL, 1344x2992).
#
# Usage :
#   tools/whm-login.sh [email] [mot_de_passe]
#
# Idempotent : rejoue la séquence de login si le jeton n'est pas présent à la fin.
set -euo pipefail

EMAIL="${1:-sakamoto.mitsumine@gmail.com}"
PASSWORD="${2:-h^!c1K8fatgkT19}"
PKG="nl.deckeron.apps.innerfire"

size=$(adb shell wm size | tr -d '\r' | awk '{print $3}')
if [[ "$size" != "1344x2992" ]]; then
  echo "ATTENTION : écran $size, coordonnées calibrées pour 1344x2992" >&2
fi

tap() { adb shell input tap "$1" "$2"; }
wait_s() { sleep "$1"; }

logged_in() {
  adb shell run-as "$PKG" cat shared_prefs/FlutterSharedPreferences.xml 2>/dev/null \
    | grep -q 'jwt_token'
}

do_login() {
  # Dialogue système « 16 KB page size » (API 37) : « Don't Show Again ».
  tap 1011 2252
  wait_s 2
  # Landing : « Sign in » (sans effet si déjà sur le formulaire).
  tap 669 1624
  wait_s 4
  tap 669 523
  wait_s 1
  adb shell input text "$EMAIL"
  wait_s 1
  tap 669 728
  wait_s 1
  adb shell input text "$PASSWORD"
  wait_s 1
  tap 669 1219
  wait_s 12
}

echo "→ démarrage de l'app"
adb shell am force-stop "$PKG" || true
adb shell am start -n "$PKG/.MainActivity" >/dev/null
wait_s 12

if logged_in; then
  echo "→ session déjà active"
else
  do_login
  if ! logged_in; then
    echo "→ login non détecté, deuxième tentative"
    do_login
    wait_s 8
  fi
fi

if logged_in; then
  echo "→ connecté"
else
  echo "→ ÉCHEC du login (voir /tmp/whm-login.png)" >&2
fi

# Paywall éventuel après login (croix en haut à droite).
tap 1244 245
wait_s 2
# Popups de bienvenue (ex. « Streaks are here! ») : bouton OK.
tap 669 1874
wait_s 2

adb exec-out screencap -p > /tmp/whm-login.png
echo "→ capture : /tmp/whm-login.png"
