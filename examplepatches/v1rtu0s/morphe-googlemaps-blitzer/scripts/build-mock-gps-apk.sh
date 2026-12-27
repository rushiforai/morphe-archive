#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

OUT_APK="${MOCK_APK_PATH:-$ROOT_DIR/bundles/MockGps.apk}"
mkdir -p "$(dirname "$OUT_APK")"

TC_DIR="/tmp/tc-mock-apk"
WORK_DIR="/tmp/mock-apk-work"
rm -rf "$WORK_DIR"
mkdir -p "$TC_DIR" "$WORK_DIR/gen" "$WORK_DIR/classes" "$WORK_DIR/test_classes" "$WORK_DIR/dex"

detect_jdk() {
  local cand
  for cand in "${JAVA_HOME:-}" "${JAVA_HOME_21_X64:-}" "${JAVA_HOME_17_X64:-}" "/tmp/tc-blitzer-test/jdk21"; do
    if [[ -n "$cand" ]] && [[ -x "$cand/bin/javac" ]] && [[ -x "$cand/bin/java" ]]; then
      echo "$cand"
      return 0
    fi
  done
  if command -v javac >/dev/null 2>&1 && command -v java >/dev/null 2>&1; then
    dirname "$(dirname "$(readlink -f "$(command -v javac)")")"
    return 0
  fi
  return 1
}

if DETECTED_JDK="$(detect_jdk)"; then
  export JAVA_HOME="$DETECTED_JDK"
  export PATH="$JAVA_HOME/bin:$PATH"
  echo "[mock-apk] Using JDK: $JAVA_HOME"
else
  echo "[mock-apk] Downloading JDK 21..."
  mkdir -p "$TC_DIR/jdk21"
  if ! curl -fsSL "https://corretto.aws/downloads/latest/amazon-corretto-21-x64-linux-jdk.tar.gz" -o "$TC_DIR/jdk21.tar.gz"; then
    curl -fsSL "https://aka.ms/download-jdk/microsoft-jdk-21-linux-x64.tar.gz" -o "$TC_DIR/jdk21.tar.gz"
  fi
  tar -xzf "$TC_DIR/jdk21.tar.gz" -C "$TC_DIR/jdk21" --strip-components=1 \
      --exclude='*/jmods/*' --exclude='*/lib/src.zip' --exclude='*/man/*' --exclude='*/demo/*' --exclude='*/include/*'
  rm -f "$TC_DIR/jdk21.tar.gz"
  export JAVA_HOME="$TC_DIR/jdk21"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

# Reuse cached android.jar / android_compile.jar if available, else download platform-35
if [[ -s "/tmp/tc-blitzer-test/android.jar" ]] && [[ -s "/tmp/tc-blitzer-test/android_compile.jar" ]]; then
  cp -f "/tmp/tc-blitzer-test/android.jar" "$TC_DIR/android.jar"
  cp -f "/tmp/tc-blitzer-test/android_compile.jar" "$TC_DIR/android_compile.jar"
elif [[ ! -s "$TC_DIR/android.jar" ]] || [[ ! -s "$TC_DIR/android_compile.jar" ]]; then
  echo "[mock-apk] Downloading Android SDK platform-35..."
  curl -fsSL "https://dl.google.com/android/repository/platform-35_r02.zip" -o "$TC_DIR/plat.zip"
  python3 -c "
import zipfile
with zipfile.ZipFile('$TC_DIR/plat.zip') as z:
    for n in z.namelist():
        if n.endswith('/android.jar'):
            open('$TC_DIR/android.jar', 'wb').write(z.read(n))
            break
with zipfile.ZipFile('$TC_DIR/android.jar', 'r') as zin, zipfile.ZipFile('$TC_DIR/android_compile.jar', 'w') as zout:
    for info in zin.infolist():
        if not info.filename.startswith(('java/', 'javax/', 'jdk/', 'sun/')):
            zout.writestr(info, zin.read(info.filename))
"
  rm -f "$TC_DIR/plat.zip"
fi

if [[ ! -x "$TC_DIR/bin/aapt2" ]] || [[ ! -x "$TC_DIR/bin/zipalign" ]] || [[ ! -s "$TC_DIR/lib64/libc++.so" ]] || [[ ! -s "$TC_DIR/lib/d8.jar" ]] || [[ ! -s "$TC_DIR/lib/apksigner.jar" ]]; then
  echo "[mock-apk] Downloading Android build-tools r35 (aapt2, d8, zipalign, apksigner)..."
  mkdir -p "$TC_DIR/bin" "$TC_DIR/lib" "$TC_DIR/lib64"
  curl -fsSL "https://dl.google.com/android/repository/build-tools_r35_linux.zip" -o "$TC_DIR/bt.zip"
  python3 -c "
import zipfile, os
with zipfile.ZipFile('$TC_DIR/bt.zip') as z:
    for n in z.namelist():
        if n.endswith('/aapt2'):
            out = '$TC_DIR/bin/aapt2'
            open(out, 'wb').write(z.read(n))
            os.chmod(out, 0o755)
        elif n.endswith('/zipalign'):
            out = '$TC_DIR/bin/zipalign'
            open(out, 'wb').write(z.read(n))
            os.chmod(out, 0o755)
        elif n.endswith('/lib/d8.jar'):
            open('$TC_DIR/lib/d8.jar', 'wb').write(z.read(n))
        elif n.endswith('/lib/apksigner.jar'):
            open('$TC_DIR/lib/apksigner.jar', 'wb').write(z.read(n))
        elif '/lib64/' in n and not n.endswith('/'):
            open(os.path.join('$TC_DIR/lib64', os.path.basename(n)), 'wb').write(z.read(n))
"
  rm -f "$TC_DIR/bt.zip"
fi
export LD_LIBRARY_PATH="$TC_DIR/lib64:${LD_LIBRARY_PATH:-}"

echo "[mock-apk] Running MockRouteEngine JVM unit tests..."
javac -J-Xmx384m --release 11 \
  -classpath "$TC_DIR/android_compile.jar" \
  -d "$WORK_DIR/test_classes" \
  extensions/extension/src/test/shims/org/json/*.java \
  mock-gps-app/src/org/ungoogled/mockgps/MockRouteEngine.java \
  mock-gps-app/test/org/ungoogled/mockgps/MockRouteEngineTest.java

java -Xmx256m -cp "$WORK_DIR/test_classes:$TC_DIR/android_compile.jar" \
  org.ungoogled.mockgps.MockRouteEngineTest

echo "[mock-apk] Compiling & linking Android resources (aapt2)..."
"$TC_DIR/bin/aapt2" compile --dir mock-gps-app/res -o "$WORK_DIR/res.zip"
"$TC_DIR/bin/aapt2" link \
  -o "$WORK_DIR/unaligned.apk" \
  --manifest mock-gps-app/AndroidManifest.xml \
  -I "$TC_DIR/android.jar" \
  --java "$WORK_DIR/gen" \
  --auto-add-overlay \
  "$WORK_DIR/res.zip"

echo "[mock-apk] Compiling Java sources & dexing (D8 --min-api 26)..."
mapfile -t JAVA_SRCS < <(find mock-gps-app/src "$WORK_DIR/gen" -name '*.java' | sort)
javac -J-Xmx384m --release 11 \
  -classpath "$TC_DIR/android_compile.jar" \
  -d "$WORK_DIR/classes" \
  "${JAVA_SRCS[@]}"

mapfile -t CLASS_FILES < <(find "$WORK_DIR/classes" -name '*.class' | sort)
java -Xmx512m -cp "$TC_DIR/lib/d8.jar" com.android.tools.r8.D8 \
  --release --min-api 26 \
  --lib "$TC_DIR/android.jar" \
  --output "$WORK_DIR/dex" \
  "${CLASS_FILES[@]}"

python3 -c "
import glob, os, zipfile
with zipfile.ZipFile('$WORK_DIR/unaligned.apk', 'a', compression=zipfile.ZIP_DEFLATED) as z:
    for df in sorted(glob.glob('$WORK_DIR/dex/classes*.dex')):
        z.write(df, os.path.basename(df))
"

"$TC_DIR/bin/zipalign" -f -p 4 "$WORK_DIR/unaligned.apk" "$WORK_DIR/aligned.apk"

KS_PATH="${MOCK_KEYSTORE_PATH:-$TC_DIR/mockgps.keystore}"
if [[ ! -s "$KS_PATH" ]]; then
  keytool -genkeypair -noprompt \
    -keystore "$KS_PATH" \
    -alias androiddebugkey \
    -storepass android \
    -keypass android \
    -dname "CN=RouteMock GPS,O=UngoogledMaps,C=DE" \
    -keyalg RSA -keysize 2048 -validity 10000 >/dev/null 2>&1
fi

java -Xmx256m -jar "$TC_DIR/lib/apksigner.jar" sign \
  --v4-signing-enabled false \
  --ks "$KS_PATH" \
  --ks-key-alias androiddebugkey \
  --ks-pass pass:android \
  --key-pass pass:android \
  --out "$OUT_APK" \
  "$WORK_DIR/aligned.apk"
rm -f "${OUT_APK}.idsig"

java -Xmx256m -jar "$TC_DIR/lib/apksigner.jar" verify --verbose "$OUT_APK" >/dev/null
echo "[mock-apk] Built and signed: $OUT_APK ($(stat -c%s "$OUT_APK") bytes)"
