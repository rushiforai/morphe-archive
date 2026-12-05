#!/usr/bin/env sh
# Пересобирает patches/src/main/resources/extensions/plus-helpers.dex из smali.
# Нужен smali 2.5.2: https://bitbucket.org/JesusFreke/smali/downloads/smali-2.5.2.jar
set -e
cd "$(dirname "$0")"
java -jar "${SMALI_JAR:-smali-2.5.2.jar}" a -a 21 \
  -o ../resources/extensions/plus-helpers.dex \
  AntiDeleteHelper.smali SecureHelper.smali PlusSettingsInstaller.smali
echo "OK: ../resources/extensions/plus-helpers.dex"
