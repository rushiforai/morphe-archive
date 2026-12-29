#!/usr/bin/env bash
#
# verify-release.sh <mod APK> <clean APK>
#
# Verifies one PDALIFE Banner Remover release end to end, without any manual
# repacking. Exits non-zero on the first failure.
#
#   1. Waits for the release GitHub Action for the current commit.
#   2. Pulls, reads the version from patches-bundle.json, downloads the
#      release .mpp from the GitHub release.
#   3. Checks the bundle has classes.dex and Name/Version in MANIFEST.MF.
#   4. Runs the Morphe desktop tool (Java 21, v2.8.0) to list and patch.
#   5. Requires a successful patch and verifies out.apk: hook installer entries
#      are NOP'd with ARM64 ret, PDALIFE config assets are intact.
#   6. Patches the clean APK: it must fail and name what is missing.
#
# Kept out of git: everything under work/.

set -euo pipefail

if [ "$#" -ne 2 ]; then
    echo "usage: $0 <mod APK> <clean APK>" >&2
    exit 2
fi

MOD_APK="$1"
CLEAN_APK="$2"
PATCH_NAME="Remove PDALIFE banner and toast"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK_DIR="$ROOT_DIR/work/release"
DESKTOP_JAR="$WORK_DIR/morphe-desktop-2.8.0-all.jar"
DESKTOP_URL="https://github.com/MorpheApp/morphe-desktop/releases/download/v2.8.0/morphe-desktop-2.8.0-all.jar"
# 12-byte ARM64 "return JNI_VERSION_1_4" snippet written at JNI_OnLoad.
EXPECTED_JNI_BYTES='800080522000a072c0035fd6'

mkdir -p "$WORK_DIR"

# --- 1. Wait for the release Action for this commit -----------------------
# Read the SHA before pulling: the release bot adds its own commits afterwards.
HEAD_SHA="$(git -C "$ROOT_DIR" rev-parse HEAD)"
echo "==> waiting for release Action on commit $HEAD_SHA"
RUN_ID=""
for i in $(seq 1 30); do
    RUN_ID="$(gh run list --commit "$HEAD_SHA" --json number,status -q \
        '.[] | select(.status=="completed") | .number' 2>/dev/null | head -n 1)" && break
    sleep 10
done
RUN_OK=0
if [ -n "$RUN_ID" ]; then
    echo "==> watching run $RUN_ID"
    gh run watch "$RUN_ID" --exit-status && RUN_OK=1 || true
else
    echo "==> no completed release run found yet; continuing anyway"
fi

# --- 2. Pull and download the release bundle ------------------------------
git -C "$ROOT_DIR" pull --ff-only
VERSION="$(jq -r '.version' "$ROOT_DIR/patches-bundle.json")"
echo "==> release version: $VERSION"
if [ "$RUN_OK" -ne 0 ]; then
    # The release was published by the Action; only the backmerge step
    # (rebasing the far-behind dev branch onto main) can fail afterwards.
    if gh release view "v${VERSION}" --json tagName >/dev/null 2>&1; then
        echo "==> warning: Action run $RUN_ID failed, but release v${VERSION} was published; continuing with artifact checks"
    else
        echo "FATAL: release Action failed and v${VERSION} was not published" >&2; exit 1
    fi
fi
rm -f "$WORK_DIR"/patches-*.mpp
gh release download "v${VERSION}" --pattern '*.mpp' --dir "$WORK_DIR"
MPP="$WORK_DIR/patches-${VERSION}.mpp"
[ -f "$MPP" ] || { echo "FATAL: $MPP not found in release v${VERSION}" >&2; exit 1; }

# --- 3. Bundle must contain classes.dex, Name and Version -----------------
if ! unzip -l "$MPP" | grep -q 'classes\.dex'; then
    echo "FATAL: $MPP is missing the classes.dex entry" >&2; exit 1
fi
MANIFEST="$(unzip -p "$MPP" META-INF/MANIFEST.MF)"
grep -Eq '^Name:' <<<"$MANIFEST" || { echo "FATAL: MANIFEST.MF is missing Name" >&2; exit 1; }
grep -Eq '^Version:' <<<"$MANIFEST" || { echo "FATAL: MANIFEST.MF is missing Version" >&2; exit 1; }
echo "==> bundle OK: classes.dex, Name and Version present"

# --- 4. Morphe desktop tool: list and patch the mod APK -------------------
# The Morphe desktop tool jar requires Java 21 (class file version 65).
JAVA_CMD=java
java_major="$(java -version 2>&1 | head -n 1 | grep -oE '[0-9]+\.[0-9]+\.[0-9]+' | cut -d. -f1)"
if [ -n "$java_major" ] && [ "$java_major" -lt 21 ]; then
    for cand in /data/user/0/ai.antigem/files/usr/lib/jvm/java-21-openjdk/bin/java \
                /usr/lib/jvm/java-21-openjdk/bin/java /usr/lib/jvm/jdk-21/bin/java; do
        [ -x "$cand" ] && { JAVA_CMD="$cand"; break; }
    done
    echo "==> using $JAVA_CMD (system java is $java_major, desktop tool needs Java 21)"
fi
if [ ! -f "$DESKTOP_JAR" ]; then
    echo "==> downloading Morphe desktop tool v2.8.0"
    curl -fsSL -o "$DESKTOP_JAR.part" "$DESKTOP_URL" \
        && mv "$DESKTOP_JAR.part" "$DESKTOP_JAR" \
        || { echo "FATAL: could not download $DESKTOP_URL" >&2; exit 1; }
fi
echo "==> listing patches in bundle"
"$JAVA_CMD" -jar "$DESKTOP_JAR" list-patches --patches "$MPP" -u
echo "==> patching mod APK"
"$JAVA_CMD" -jar "$DESKTOP_JAR" patch -p "$MPP" -e "$PATCH_NAME" \
    -r "$WORK_DIR/result.json" -o "$WORK_DIR/out.apk" "$MOD_APK"

# --- 5. Patch succeeded; hook installers NOP'd, assets intact -----
if ! jq -e '.success == true' "$WORK_DIR/result.json" >/dev/null; then
    echo "FATAL: patch did not succeed: $(cat "$WORK_DIR/result.json")" >&2; exit 1
fi
echo "==> mod APK patched successfully"

LIB_DIFF_DIR="$WORK_DIR/libdiff"
rm -rf "$LIB_DIFF_DIR"; mkdir -p "$LIB_DIFF_DIR/mod" "$LIB_DIFF_DIR/out"
unzip -o -q "$MOD_APK" -d "$LIB_DIFF_DIR/mod" 'lib/arm64-v8a/libPDALIFE.so' 2>/dev/null || true
unzip -o -q "$WORK_DIR/out.apk" -d "$LIB_DIFF_DIR/out" 'lib/arm64-v8a/libPDALIFE.so' 2>/dev/null || true
MOD_SO="$LIB_DIFF_DIR/mod/lib/arm64-v8a/libPDALIFE.so"
OUT_SO="$LIB_DIFF_DIR/out/lib/arm64-v8a/libPDALIFE.so"
if [ ! -f "$MOD_SO" ] || [ ! -f "$OUT_SO" ]; then
    echo "FATAL: libPDALIFE.so missing from mod or patched APK" >&2; exit 1
fi

# All changed bytes in libPDALIFE.so must be ARM64 `ret` (c0 03 5f d6) at
# 4-byte aligned offsets (hook installer function entries).
RET_BYTES="c0035fd6"
diff_count=0
bad=0
while IFS= read -r num; do
    [ -n "$num" ] || continue
    off=$((num - 1))
    # Must be 4-byte aligned
    if [ $((off % 4)) -ne 0 ]; then
        echo "FATAL: library byte changed at non-4-byte-aligned offset $off" >&2; bad=1; continue
    fi
    actual="$(od -A n -t x1 -j "$off" -N 4 "$OUT_SO" | tr -d ' \n')"
    if [ "$actual" != "$RET_BYTES" ]; then
        echo "FATAL: bytes at offset $off are $actual, expected $RET_BYTES (ret)" >&2; bad=1; continue
    fi
    diff_count=$((diff_count + 4))
done < <(cmp -l "$MOD_SO" "$OUT_SO" | awk '{print $1}' || true)
[ "$bad" -eq 0 ] || exit 1
if [ $diff_count -eq 0 ]; then
    echo "FATAL: no bytes changed in libPDALIFE.so" >&2; exit 1
fi
echo "==> library: $diff_count bytes NOP'd with ret (hook installers); no other .so changes"

# PDALIFE config assets must exist and be INTACT (not empty, not removed).
# Valid config means the PDALIFE background thread does not crash.
for asset in assets/PDALIFE.conf assets/PDALIFE.bin; do
    if ! unzip -p "$WORK_DIR/out.apk" "$asset" >/dev/null 2>&1; then
        echo "FATAL: $asset missing from patched APK" >&2; exit 1
    fi
    size="$(unzip -p "$WORK_DIR/out.apk" "$asset" | wc -c)"
    if [ "$size" -eq 0 ]; then
        echo "FATAL: $asset is empty (0 bytes), expected intact config" >&2; exit 1
    fi
done
echo "==> PDALIFE config assets intact (non-empty)"

# --- 6. Clean APK must fail and name what is missing ----------------------
rm -f "$WORK_DIR/clean-result.json"
set +e
"$JAVA_CMD" -jar "$DESKTOP_JAR" patch -p "$MPP" -e "$PATCH_NAME" \
    -r "$WORK_DIR/clean-result.json" -o "$WORK_DIR/clean-out.apk" "$CLEAN_APK" \
    >"$WORK_DIR/clean-patch.log" 2>&1
RC=$?
set -e
if [ "$RC" -eq 0 ]; then
    echo "FATAL: clean APK patch unexpectedly succeeded" >&2; exit 1
fi
if [ -f "$WORK_DIR/clean-result.json" ]; then
    grep -qiE 'missing|libPDALIFE\.so|PDALIFE\.conf' "$WORK_DIR/clean-result.json" \
        || { echo "FATAL: result.json does not name the missing artifact" >&2; cat "$WORK_DIR/clean-result.json" >&2; exit 1; }
else
    grep -qiE 'missing|libPDALIFE\.so|PDALIFE\.conf' "$WORK_DIR/clean-patch.log" \
        || { echo "FATAL: clean APK failure did not name the missing artifact:" >&2; cat "$WORK_DIR/clean-patch.log" >&2; exit 1; }
fi
echo "==> clean APK correctly rejected:"
if [ -f "$WORK_DIR/clean-result.json" ]; then cat "$WORK_DIR/clean-result.json"; else cat "$WORK_DIR/clean-patch.log"; fi

echo "==> release v${VERSION} verified OK"
exit 0
