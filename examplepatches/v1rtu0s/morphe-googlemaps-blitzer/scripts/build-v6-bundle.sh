#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

BUNDLE_VERSION="${BUNDLE_VERSION:-2.9.9-blitzer.7}"
BUNDLE_FILENAME="${BUNDLE_FILENAME:-patches-2.9.9-blitzer-v7.mpp}"
BUNDLE_DOWNLOAD_URL="${BUNDLE_DOWNLOAD_URL:-https://raw.githubusercontent.com/v1rtu0s/morphe-googlemaps-blitzer/main/bundles/${BUNDLE_FILENAME}}"
FORCE_REBUILD="${FORCE_REBUILD:-0}"

DST_MPP="$ROOT_DIR/bundles/${BUNDLE_FILENAME}"
rm -f "$ROOT_DIR/bundles/patches-2.9.9-blitzer-v6.mpp"
if [[ "$FORCE_REBUILD" != "1" ]] && [[ -f "$DST_MPP" ]] && [[ "$(stat -c%s "$DST_MPP" 2>/dev/null || echo 0)" -gt 200000 ]]; then
  echo "Bundle already exists: $DST_MPP"
  exit 0
fi

echo "[0/5] Running static contract & invariant checks..."
python3 "$ROOT_DIR/scripts/verify-contracts.py"

TC_DIR="/tmp/tc-v7"
B6_DIR="/tmp/b7-work"
rm -rf "$TC_DIR" "$B6_DIR"
mkdir -p "$TC_DIR/jdk21" "$B6_DIR/stub_classes" "$B6_DIR/ext_classes" "$B6_DIR/ext_dex" "$B6_DIR/mpp_classes" "$B6_DIR/kt_out" "$B6_DIR/root_dex" "$ROOT_DIR/bundles"

echo "[1/5] Downloading base v2.9.9.mpp & lean toolchain..."
curl -fsSL "https://github.com/bearinmindcat/morphe-patches/releases/download/v2.9.9/patches-2.9.9.mpp" -o "$TC_DIR/base.mpp"

detect_jdk() {
  local cand
  for cand in "${JAVA_HOME:-}" "${JAVA_HOME_21_X64:-}" "${JAVA_HOME_17_X64:-}"; do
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
  echo "  Reusing installed JDK: $JAVA_HOME"
else
  echo "  Downloading JDK 21..."
  if ! curl -fsSL "https://corretto.aws/downloads/latest/amazon-corretto-21-x64-linux-jdk.tar.gz" -o "$TC_DIR/jdk21.tar.gz"; then
    echo "  Corretto download failed, falling back to Microsoft Build of OpenJDK 21..."
    curl -fsSL "https://aka.ms/download-jdk/microsoft-jdk-21-linux-x64.tar.gz" -o "$TC_DIR/jdk21.tar.gz"
  fi
  tar -xzf "$TC_DIR/jdk21.tar.gz" -C "$TC_DIR/jdk21" --strip-components=1 \
      --exclude='*/jmods/*' \
      --exclude='*/lib/src.zip' \
      --exclude='*/man/*' \
      --exclude='*/demo/*' \
      --exclude='*/include/*'
  rm -f "$TC_DIR/jdk21.tar.gz"
  export JAVA_HOME="$TC_DIR/jdk21"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

curl -fsSL "https://dl.google.com/android/repository/build-tools_r35_linux.zip" -o "$TC_DIR/bt.zip"
python3 -c "
import zipfile
with zipfile.ZipFile('$TC_DIR/bt.zip') as z:
    for n in z.namelist():
        if n.endswith('/lib/d8.jar'):
            open('$TC_DIR/d8.jar', 'wb').write(z.read(n))
            break
" && rm -f "$TC_DIR/bt.zip"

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
" && rm -f "$TC_DIR/plat.zip"

if ! curl -fsSL "https://github.com/MorpheApp/morphe-desktop/releases/download/v2.7.0/morphe-desktop-2.7.0-all.jar" -o "$TC_DIR/morphe-cli-all.jar"; then
  echo "  GitHub release asset unavailable, fetching Morphe CLI from Homebrew Core bottle..."
  curl -fsSL -H "Authorization: Bearer QQ==" \
    "https://ghcr.io/v2/homebrew/core/morphe/blobs/sha256:10c64b6f4c55608b8948f6891912865ec7cd6142d83285d397b87a259a066d75" \
    | tar -xzO "morphe/2.7.0/libexec/morphe.jar" > "$TC_DIR/morphe-cli-all.jar"
fi
curl -fsSL "https://github.com/JetBrains/kotlin/releases/download/v2.1.10/kotlin-compiler-2.1.10.zip" -o "$TC_DIR/kc.zip"
python3 -c "
import zipfile, os
with zipfile.ZipFile('$TC_DIR/kc.zip') as z:
    for n in z.namelist():
        if n.startswith('kotlinc/lib/') and n.endswith('.jar'):
            os.makedirs('$TC_DIR/kotlinc/lib', exist_ok=True)
            open('$TC_DIR/' + n, 'wb').write(z.read(n))
" && rm -f "$TC_DIR/kc.zip"

echo "[2/5] Compiling & dexing extensions/extension.mpe (raw DEX, --min-api 29)..."
javac -J-Xmx384m --release 11 -classpath "$TC_DIR/android_compile.jar" \
  -d "$B6_DIR/stub_classes" \
  extensions/extension/stub/src/main/java/org/chromium/net/*.java

jar -J-Xmx256m --create --file "$B6_DIR/stub_cp.jar" -C "$B6_DIR/stub_classes" .

javac -J-Xmx512m --release 11 \
  -classpath "$TC_DIR/android_compile.jar:$B6_DIR/stub_cp.jar" \
  -d "$B6_DIR/ext_classes" \
  extensions/extension/src/main/java/org/ungoogled/ui/*.java

echo "[test] Running JVM unit & integration tests against compiled extension classes..."
TC_DIR="$TC_DIR" \
STUB_CP="$B6_DIR/stub_cp.jar" \
EXT_CLASSES="$B6_DIR/ext_classes" \
TEST_WORK_DIR="$B6_DIR/java_test_work" \
  bash "$ROOT_DIR/scripts/run-java-tests.sh"

find "$B6_DIR/ext_classes" -name "*.class" | sort > "$B6_DIR/ext_class_list.txt"
java -Xmx512m -cp "$TC_DIR/d8.jar" com.android.tools.r8.D8 \
  --release \
  --min-api 29 \
  --lib "$TC_DIR/android.jar" \
  --classpath "$B6_DIR/stub_cp.jar" \
  --output "$B6_DIR/ext_dex" \
  @"$B6_DIR/ext_class_list.txt"

rm -rf "$B6_DIR/ext_classes" "$B6_DIR/stub_classes" "$B6_DIR/stub_cp.jar"

echo "[3/5] Extracting Google Maps patches only & compiling MobileSpeedCamerasPatch.kt..."
python3 - <<PY
import zipfile, os

ALLOWED_SHARED_PREFIXES = (
    'org/ungoogled/patches/shared/Constants',
    'org/ungoogled/patches/shared/InstructionsKt',
    'org/ungoogled/patches/shared/MicrogRe',
    'org/ungoogled/patches/shared/Png',
)

def keep_class(fn: str) -> bool:
    if fn.endswith('.kotlin_module'):
        return True
    if not fn.endswith('.class'):
        return False
    if (
        'MobileSpeedCamerasPatch' in fn
        or 'SpeedCamerasPatch' in fn
        or 'SharedCameraCallerFingerprint' in fn
        or fn.startswith('org/ungoogled/patches/maps/search/ads/')
    ):
        return False
    if fn.startswith('org/ungoogled/patches/maps/'):
        return True
    stem = fn[:-6]
    for pref in ALLOWED_SHARED_PREFIXES:
        if stem == pref or stem.startswith(pref + '\$'):
            return True
    return False

kept = 0
with zipfile.ZipFile('$TC_DIR/base.mpp') as z:
    for info in z.infolist():
        if keep_class(info.filename):
            dest = os.path.join('$B6_DIR/mpp_classes', info.filename)
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            with open(dest, 'wb') as f:
                f.write(z.read(info.filename))
            kept += 1
print(f"Kept {kept} Google Maps + shared helper entries from base.mpp")
PY

jar -J-Xmx256m --create --file "$B6_DIR/upstream_patches.jar" -C "$B6_DIR/mpp_classes" .

java -Xmx512m \
  -cp "$TC_DIR/kotlinc/lib/kotlin-preloader.jar" \
  org.jetbrains.kotlin.preloading.Preloader \
  -cp "$TC_DIR/kotlinc/lib/kotlin-compiler.jar" \
  org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -jvm-target 11 \
  -module-name patches \
  -Xfriend-paths="$B6_DIR/upstream_patches.jar" \
  -Xskip-metadata-version-check \
  -no-stdlib \
  -cp "$TC_DIR/morphe-cli-all.jar:$B6_DIR/upstream_patches.jar:$TC_DIR/android_compile.jar" \
  patches/src/main/kotlin/org/ungoogled/patches/maps/ui/speed/SpeedCamerasPatch.kt \
  patches/src/main/kotlin/org/ungoogled/patches/maps/ui/speed/MobileSpeedCamerasPatch.kt \
  patches/src/main/kotlin/org/ungoogled/patches/maps/search/ads/Fingerprints.kt \
  patches/src/main/kotlin/org/ungoogled/patches/maps/search/ads/HideAdsPatch.kt \
  -d "$B6_DIR/kt_out"

python3 -c "
import os
for root, dirs, files in os.walk('$B6_DIR/kt_out'):
    for f in sorted(files):
        if f.endswith('.class'):
            full = os.path.join(root, f)
            rel = os.path.relpath(full, '$B6_DIR/kt_out').replace('\\\\', '/')
            dest = os.path.join('$B6_DIR/mpp_classes', rel)
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            open(dest, 'wb').write(open(full, 'rb').read())
"
rm -rf "$TC_DIR/kotlinc" "$TC_DIR/android_compile.jar" "$B6_DIR/upstream_patches.jar" "$B6_DIR/kt_out"

echo "[4/5] Dexing Google-Maps-only root classes.dex (--min-api 26)..."
find "$B6_DIR/mpp_classes" -name "*.class" | sort > "$B6_DIR/root_class_list.txt"
java -Xmx640m -cp "$TC_DIR/d8.jar" com.android.tools.r8.D8 \
  --release \
  --min-api 26 \
  --lib "$TC_DIR/android.jar" \
  --classpath "$TC_DIR/morphe-cli-all.jar" \
  --output "$B6_DIR/root_dex" \
  @"$B6_DIR/root_class_list.txt"

echo "[5/5] Assembling Google-Maps-only $DST_MPP..."
python3 - <<PY
import zipfile, os, time

src_mpp = '$TC_DIR/base.mpp'
dst_mpp = '$DST_MPP'
tmp_dst = dst_mpp + '.tmp'
root_dex = open('$B6_DIR/root_dex/classes.dex', 'rb').read()
ext_mpe = open('$B6_DIR/ext_dex/classes.dex', 'rb').read()

assert root_dex[:8] == b'dex\n038\x00'
assert ext_mpe[:8] == b'dex\n039\x00'

with zipfile.ZipFile(src_mpp, 'r') as zin, zipfile.ZipFile(tmp_dst, 'w', compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zout:
    orig_mf = zin.read('META-INF/MANIFEST.MF').decode('utf-8')
    lines = []
    now_ms = str(int(time.time() * 1000))
    skip_desc_cont = False
    for line in orig_mf.splitlines():
        if skip_desc_cont:
            if line.startswith(' '):
                continue
            skip_desc_cont = False
        if line.startswith('Name:'):
            lines.append('Name: Google Maps + Live Blitzer.de Speed Cameras')
        elif line.startswith('Description:'):
            lines.append('Description: Live Blitzer.de speed traps, route-preview & navigation')
            lines.append(' warnings, and Watcher Mode built into Ungoogled / microG Google Maps.')
            skip_desc_cont = True
        elif line.startswith('Version:'):
            lines.append('Version: $BUNDLE_VERSION')
        elif line.startswith('Timestamp:'):
            lines.append(f'Timestamp: {now_ms}')
        else:
            lines.append(line)
    zout.writestr('META-INF/MANIFEST.MF', '\r\n'.join(lines) + '\r\n')
    zout.writestr('classes.dex', root_dex)

    # Keep only the Kotlin module metadata and extensions/extension.mpe (no other apps' extensions or assets)
    for info in zin.infolist():
        fn = info.filename
        if fn.startswith('META-INF/') and fn.endswith('.kotlin_module'):
            zout.writestr(fn, zin.read(fn))

    zout.writestr('extensions/extension.mpe', ext_mpe)

    base = '$B6_DIR/mpp_classes'
    for root, dirs, files in os.walk(base):
        dirs.sort()
        files.sort()
        for f in files:
            if not f.endswith('.class'):
                continue
            full = os.path.join(root, f)
            rel = os.path.relpath(full, base).replace('\\\\', '/')
            zout.writestr(rel, open(full, 'rb').read())

os.replace(tmp_dst, dst_mpp)
print("Built", dst_mpp, "size =", os.path.getsize(dst_mpp))

import datetime, json
created_at = datetime.datetime.fromtimestamp(int(now_ms) / 1000, tz=datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%S')
date_only = created_at[:10]
bundle_json_path = os.path.join('$ROOT_DIR', 'patches-bundle.json')
bundle_meta = {
    'created_at': created_at,
    'description': (
        f'## [$BUNDLE_VERSION] ({date_only})\n\n'
        'Live Blitzer.de speed cameras, route-preview & turn-by-turn warnings, Watcher Mode, '
        'plus full Ungoogled Maps & microG-RE patches for Google Maps.'
    ),
    'download_url': '$BUNDLE_DOWNLOAD_URL',
    'signature_download_url': '',
    'version': '$BUNDLE_VERSION',
}
with open(bundle_json_path, 'w', encoding='utf-8') as jf:
    json.dump(bundle_meta, jf, indent=2, ensure_ascii=False)
    jf.write('\n')
print("Updated", bundle_json_path)
PY

echo "[verify] Listing patches loaded by Morphe CLI..."
java -Xmx384m -jar "$TC_DIR/morphe-cli-all.jar" list-patches --patches="$DST_MPP" --with-packages || true

rm -rf "$B6_DIR" "$TC_DIR"
