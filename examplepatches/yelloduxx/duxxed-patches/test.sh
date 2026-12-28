#!/bin/bash
# Test both combinations against both original APKs. Never sign or install here.
set -eu
cd "$(dirname "$0")"
: "${JAVA_HOME:=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home}"
: "${ANDROID_HOME:=$HOME/Library/Android/sdk}"
export JAVA_HOME ANDROID_HOME
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/36.0.0:$PATH"
jarfile="${MORPHE_JAR:-build/morphe-desktop-2.9.0-all.jar}"
echo "3da858a137836cf0c98499183320d8689a4df90c7fc62e560156ff6c9d4b54bd  $jarfile" | shasum -a 256 -c -
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
version=$(cat VERSION)
shasum -a 256 -c SHA256SUMS
# An enabled default bypasses the chooser in Manager's simple mode.
bundle="duxxed-patches-$version.mpp"
java -jar "$jarfile" list-patches --patches="$bundle" --out="$tmp/list.txt"
python3 - "$tmp/list.txt" "$version" <<'CHECK'
import json, pathlib, re, sys
listing = pathlib.Path(sys.argv[1]).read_text()
expected = {"Без рекламы": "false", "duxxed": "false"}
entries = re.findall(r'^Name: (.+)\nDescription: .+\nEnabled: (true|false)$', listing, re.M)
assert len(entries) == 2 and dict(entries) == expected, listing
for name in ("patches-list.json", "patches-bundle.json"):
    data = json.loads(pathlib.Path(name).read_text())
    assert data["version"] == sys.argv[2]
    assert data == json.loads((pathlib.Path("duxxed") / name).read_text())
    if name == "patches-list.json":
        assert {p["name"] for p in data["patches"]} == set(expected)
        assert all(p["default"] is False for p in data["patches"])
print("PASS simple mode defaults")
CHECK
for arch in arm64 arm; do
    apk="${1:-$HOME/Downloads}/Едадил+26.50.0+($arch).apk"
    code=47103
    abi=arm64-v8a
    if [ "$arch" = arm ]; then code=47101; abi=armeabi-v7a; fi
    apksigner verify --print-certs "$apk" | grep -F 'certificate SHA-256 digest: 51ccadf967c6eec705ac6f62c7f0d98d79c6dc827dc6a947a9c1c15997c9442d'
    aapt dump badging "$apk" | grep -F "name='com.edadeal.android' versionCode='$code' versionName='26.50.0'"
    aapt dump badging "$apk" | grep -F "native-code: '$abi'"
    for mode in standard duxxed; do
        options=(--exclusive -e "Без рекламы")
        if [ "$mode" = duxxed ]; then options=(--exclusive -e duxxed); fi
        out="$tmp/$mode-$arch.apk"
        java -Xmx2400m -jar "$jarfile" patch -p "$bundle" ${options[@]+"${options[@]}"} --unsigned -o "$out" "$apk"
        aapt dump badging "$out" | grep -F "name='com.edadeal.android.duxxed' versionCode='$code' versionName='26.50.0'"
        aapt dump badging "$out" | grep -F "native-code: '$abi'"
        zipalign -c -P 16 4 "$out"
        python3 - "$mode" "$out" "$apk" <<'PY'
import sys, zipfile, pathlib
mode, out, apk = sys.argv[1:]
with zipfile.ZipFile(out) as z, zipfile.ZipFile(apk) as original:
    libs = [x for x in original.namelist() if x.endswith('.so')]
    assert libs and all(z.read(i) == original.read(i) for i in libs)
    icons = {p.read_bytes() for p in pathlib.Path('assets/duck').glob('*')}
    matches = {z.read(i) for i in z.namelist() if i.endswith(('.webp','.png'))} & icons
    assert icons and matches == (icons if mode == 'duxxed' else set())
    dex = [z.read(i) for i in z.namelist() if i.endswith('.dex')]
    assert any(b'duxxedScanner' in b for b in dex)
    assert any(b'duxxedSearch' in b for b in dex) == (mode == 'duxxed')
    assert any(b'https://ads.invalid/' in b for b in dex)
    print('PASS', mode, pathlib.Path(apk).name)
PY
    done
done
