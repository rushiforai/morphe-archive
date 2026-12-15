#!/usr/bin/env bash
set -u

expected_md5="c8f7c99b5c5f804de598ec192411b638"
expected_sha1="dcb99de6eab8f6e633ad75eafc03910df78b7812"

apk="${1:-}"
if [ -z "$apk" ] || [ ! -f "$apk" ]; then
    echo "Uso: bash check-apk.sh /ruta/al/SamsungKeyboard.apk"
    exit 2
fi

md5=$(md5sum "$apk" | cut -d' ' -f1)
sha1=$(sha1sum "$apk" | cut -d' ' -f1)

echo "APK:  $apk"
echo "MD5:  $md5"
echo "SHA1: $sha1"
echo

if ! unzip -t "$apk" >/dev/null 2>&1; then
    echo "############################################################"
    echo "#                                                          #"
    echo "#   APK CORRUPTO: VUELVE A DESCARGARLO DESDE APKMIRROR      #"
    echo "#                                                          #"
    echo "#   MD5 esperado (5.9.50.48 arm64-v8a nodpi):               #"
    echo "#   $expected_md5                            #"
    echo "#                                                          #"
    echo "############################################################"
    exit 1
fi

if [ "$md5" = "$expected_md5" ] && [ "$sha1" = "$expected_sha1" ]; then
    echo "OK: APK integro y con el MD5/SHA-1 esperados para 5.9.50.48."
    exit 0
fi

echo "############################################################"
echo "#  AVISO: el ZIP es valido pero el MD5 no coincide.         #"
echo "#  Si es Samsung Keyboard 5.9.50.48, vuelve a descargarlo.  #"
echo "#  MD5 esperado: $expected_md5              #"
echo "############################################################"
exit 1
