#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "[contracts] Running static ABI, D8-safety, manifest & regression invariant checks..."
python3 "$ROOT_DIR/scripts/verify-contracts.py"

TC_DIR="${TC_DIR:-/tmp/tc-blitzer-test}"
WORK_DIR="${TEST_WORK_DIR:-/tmp/blitzer-test-work}"
EXT_CLASSES="${EXT_CLASSES:-}"
STUB_CP="${STUB_CP:-}"
KEEP_TC="${KEEP_TC:-1}"

if [[ -z "${JAVA_HOME:-}" ]] || [[ ! -x "${JAVA_HOME}/bin/javac" ]]; then
  if command -v javac >/dev/null 2>&1 && [[ -f "$TC_DIR/android_compile.jar" ]]; then
    :
  else
    echo "[setup] Bootstrapping JDK 21 & android_compile.jar into $TC_DIR..."
    mkdir -p "$TC_DIR/jdk21"
    if [[ ! -x "$TC_DIR/jdk21/bin/javac" ]]; then
      if ! curl -fsSL "https://corretto.aws/downloads/latest/amazon-corretto-21-x64-linux-jdk.tar.gz" -o "$TC_DIR/jdk21.tar.gz"; then
        echo "[setup] Corretto download failed, falling back to Microsoft Build of OpenJDK 21..."
        curl -fsSL "https://aka.ms/download-jdk/microsoft-jdk-21-linux-x64.tar.gz" -o "$TC_DIR/jdk21.tar.gz"
      fi
      tar -xzf "$TC_DIR/jdk21.tar.gz" -C "$TC_DIR/jdk21" --strip-components=1 \
          --exclude='*/jmods/*' --exclude='*/lib/src.zip' --exclude='*/man/*' --exclude='*/demo/*' --exclude='*/include/*'
      rm -f "$TC_DIR/jdk21.tar.gz"
    fi
    if [[ ! -f "$TC_DIR/android_compile.jar" ]]; then
      curl -fsSL "https://dl.google.com/android/repository/platform-35_r02.zip" -o "$TC_DIR/plat.zip"
      python3 - <<PY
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
PY
      rm -f "$TC_DIR/plat.zip"
    fi
    export JAVA_HOME="$TC_DIR/jdk21"
    export PATH="$JAVA_HOME/bin:$PATH"
  fi
fi

ANDROID_COMPILE="${ANDROID_COMPILE:-$TC_DIR/android_compile.jar}"
if [[ ! -f "$ANDROID_COMPILE" ]]; then
  echo "ERROR: android_compile.jar not found at $ANDROID_COMPILE" >&2
  exit 1
fi

rm -rf "$WORK_DIR"
mkdir -p "$WORK_DIR/test_shims" "$WORK_DIR/test_shims_gen/org/ungoogled/ui" "$WORK_DIR/test_classes"

if [[ -z "$STUB_CP" ]] || [[ ! -f "$STUB_CP" ]]; then
  echo "[compile] Compiling Chromium stub classes..."
  mkdir -p "$WORK_DIR/stub_classes"
  javac --release 11 -classpath "$ANDROID_COMPILE" \
    -d "$WORK_DIR/stub_classes" \
    extensions/extension/stub/src/main/java/org/chromium/net/*.java
  jar --create --file "$WORK_DIR/stub_cp.jar" -C "$WORK_DIR/stub_classes" .
  STUB_CP="$WORK_DIR/stub_cp.jar"
fi

if [[ -z "$EXT_CLASSES" ]] || [[ ! -d "$EXT_CLASSES" ]]; then
  echo "[compile] Compiling production org.ungoogled.ui extension classes..."
  EXT_CLASSES="$WORK_DIR/ext_classes"
  mkdir -p "$EXT_CLASSES"
  javac --release 11 -classpath "$ANDROID_COMPILE:$STUB_CP" \
    -d "$EXT_CLASSES" \
    extensions/extension/src/main/java/org/ungoogled/ui/*.java
fi

echo "[compile] Compiling lightweight JVM Android & org.json shims..."
find extensions/extension/src/test/shims -name "*.java" | sort > "$WORK_DIR/shim_sources.txt"
javac --release 11 -classpath "$ANDROID_COMPILE" \
  -d "$WORK_DIR/test_shims" \
  @"$WORK_DIR/shim_sources.txt"

echo "[compile] Generating test-patched Shapes & SavedOnMap runtime overlays..."
python3 - <<PY
shapes_src = open('extensions/extension/src/main/java/org/ungoogled/ui/Shapes.java', encoding='utf-8').read()
for method in (
    'mobileSpeedCamerasPatched',
    'speedCamerasPatched',
    'flockAvoidPatched',
    'wazeAlertsPatched',
    'localSavedPatched',
):
    target = f'public static boolean {method}() {{ return false; }}'
    assert target in shapes_src, f'Missing {target} in Shapes.java'
    shapes_src = shapes_src.replace(target, f'public static boolean {method}() {{ return true; }}', 1)
open('$WORK_DIR/test_shims_gen/org/ungoogled/ui/Shapes.java', 'w', encoding='utf-8').write(shapes_src)

saved_src = open('extensions/extension/src/main/java/org/ungoogled/ui/SavedOnMap.java', encoding='utf-8').read()
list_target = 'static Object listInfo(String id, String type, String name, String emoji) { return null; }'
item_target = (
    'static Object item(long high, long low, double lat, double lng, String title, String subtitle, int alias, Object list, boolean starred) {\n'
    '        return null;\n'
    '    }'
)
assert list_target in saved_src, 'Missing listInfo target in SavedOnMap.java'
assert item_target in saved_src, 'Missing item target in SavedOnMap.java'
saved_src = saved_src.replace(
    list_target,
    'static Object listInfo(String id, String type, String name, String emoji) { return "list:" + id + ":" + type; }',
    1,
)
saved_src = saved_src.replace(
    item_target,
    'static Object item(long high, long low, double lat, double lng, String title, String subtitle, int alias, Object list, boolean starred) {\n'
    '        return "item:" + lat + "," + lng + ":" + title;\n'
    '    }',
    1,
)
open('$WORK_DIR/test_shims_gen/org/ungoogled/ui/SavedOnMap.java', 'w', encoding='utf-8').write(saved_src)
PY

javac --release 11 \
  -classpath "$WORK_DIR/test_shims:$EXT_CLASSES:$STUB_CP:$ANDROID_COMPILE" \
  -d "$WORK_DIR/test_shims" \
  "$WORK_DIR/test_shims_gen/org/ungoogled/ui/Shapes.java" \
  "$WORK_DIR/test_shims_gen/org/ungoogled/ui/SavedOnMap.java"

echo "[compile] Compiling real-code JVM unit & integration test suites..."
javac --release 11 \
  -classpath "$WORK_DIR/test_shims:$EXT_CLASSES:$STUB_CP:$ANDROID_COMPILE" \
  -d "$WORK_DIR/test_classes" \
  extensions/extension/src/test/java/org/ungoogled/ui/*.java

echo "[run] Executing AllTests on JVM..."
java -Xmx512m \
  -cp "$WORK_DIR/test_shims:$WORK_DIR/test_classes:$EXT_CLASSES:$STUB_CP:$ANDROID_COMPILE" \
  org.ungoogled.ui.AllTests

rm -rf "$WORK_DIR"
if [[ "$KEEP_TC" != "1" ]]; then
  rm -rf "$TC_DIR"
fi
