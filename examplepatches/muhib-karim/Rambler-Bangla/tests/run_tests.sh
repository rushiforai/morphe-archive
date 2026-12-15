#!/usr/bin/env bash
# Full static test suite for the Bengali script patch.
# 1. Policy unit tests (JVM)            4. Fail-closed negative tests
# 2. Fixture APK build                  5. APK parse/signature validation
# 3. End-to-end patch + wiring check
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
: "${TOOLS_DIR:=$ROOT/tools}"
source "$TOOLS_DIR/tool-env.sh"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
PASS=0; FAIL=0
ok()  { PASS=$((PASS+1)); echo "  PASS: $1"; }
bad() { FAIL=$((FAIL+1)); echo "  FAIL: $1"; }
check() { if [ "$1" -eq 0 ]; then ok "$2"; else bad "$2"; fi }

echo "== 1. policy unit tests"
mkdir -p "$WORK/policy-build"
javac -d "$WORK/policy-build" \
  "$ROOT"/legacy/extension-src/com/akshaykadam/pixelboard/extension/ramblerlite/*.java \
  "$ROOT"/tests/src/com/akshaykadam/pixelboard/extension/ramblerlite/*.java \
  && java -cp "$WORK/policy-build" \
  com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntimeTest
check $? "policy unit tests (51 assertions)"

echo "== 2. fixture build"
bash "$ROOT/legacy/fixtures/build_fixture.sh" >"$WORK/fixture-build.log" 2>&1
check $? "fixture APK builds (smali + d8 + aapt2 + sign)"

echo "== 3. end-to-end patch"
python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" analyze \
  --apk "$ROOT/legacy/fixtures/out/fixture-stock.apk" \
  --profile "$ROOT/legacy/fixtures/fixture-profile.json" \
  --workdir "$WORK/t-analyze" >"$WORK/t-analyze.json" 2>&1
check $? "analyze resolves anchors and fingerprints"
grep -q '"hinglish_override_rule": \[' "$WORK/t-analyze.json" \
  && python3 -c "
import json, sys
with open(sys.argv[1], encoding='utf-8') as fh:
    r = json.load(fh)
assert r['fingerprint_hits']['hinglish_override_rule'], 'no rule hit'
assert r['fingerprint_hits']['lite_cleanup_prompt'], 'no prompt hit'
" "$WORK/t-analyze.json" ; check $? "analyze reports both fingerprint hits"

python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" patch \
  --apk "$ROOT/legacy/fixtures/out/fixture-stock.apk" \
  --out "$ROOT/legacy/fixtures/out/fixture-patched.apk" \
  --profile "$ROOT/legacy/fixtures/fixture-profile.json" \
  --workdir "$WORK/t-patch" >"$WORK/t-patch.json" 2>&1
check $? "patch applies on matching fixture"

rm -rf "$WORK/t-dis" && mkdir -p "$WORK/t-dis" && cd "$WORK/t-dis"
unzip -o -q "$ROOT/legacy/fixtures/out/fixture-patched.apk" classes.dex
java -cp "$SMALI_CP" org.jf.baksmali.Main d classes.dex -o dis 2>/dev/null
grep -q 'selectHinglishOverrideRule' dis/kfd.smali; check $? "hook B (override rule) present"
grep -q 'rewriteCleanupPromptScriptGate' dis/kfd.smali; check $? "hook A (script gate) present"
grep -q 'move-object/from16 v3, v2' dis/kfd.smali; check $? "enabled-languages value saved to dedicated register"
! grep -q 'invoke-static/range {v4 .. v4}' dis/kfd.smali; check $? "hook args are distinct registers (no clobber)"
grep -q '3. Hinglish Override' dis/kfd.smali; check $? "stock rule string preserved as fail-safe input"
grep -q '.registers 14' dis/kfd.smali; check $? "register window grew exactly by 3 temps"
cd "$ROOT"

python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" patch \
  --apk "$ROOT/legacy/fixtures/out/fixture-stock.apk" \
  --out "$ROOT/legacy/fixtures/out/fixture-patched-ext.apk" \
  --profile "$ROOT/legacy/fixtures/fixture-profile.json" \
  --extension-dex "$ROOT/legacy/fixtures/out/classes2.dex" \
  --workdir "$WORK/t-patch-ext" >/dev/null 2>&1
unzip -l "$ROOT/legacy/fixtures/out/fixture-patched-ext.apk" | grep -q 'classes3.dex'
check $? "--extension-dex merge adds classes3.dex"

echo "== 4. fail-closed negative tests"
python3 - "$ROOT" "$WORK" <<'PYEOF'
import json, os, sys
with open(os.path.join(sys.argv[1], 'legacy', 'fixtures', 'fixture-profile.json'), encoding='utf-8') as fh:
    p = json.load(fh)
p['fingerprints']['hinglish_override_rule']['sha256'] = '0' * 64
with open(os.path.join(sys.argv[2], 't-bad-profile.json'), 'w', encoding='utf-8') as fh:
    json.dump(p, fh)
PYEOF
python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" patch \
  --apk "$ROOT/legacy/fixtures/out/fixture-stock.apk" --out "$WORK/t-should-not-exist.apk" \
  --profile "$WORK/t-bad-profile.json" --workdir "$WORK/t-neg1" >"$WORK/t-neg1.log" 2>&1
[ $? -eq 2 ] && [ ! -f "$WORK/t-should-not-exist.apk" ]
check $? "wrong fingerprint aborts with no output APK"

# tampered fixture: change one char of the stock rule in smali, rebuild, expect abort
rm -rf "$WORK/t-tamper" && cp -r "$ROOT/legacy/fixtures/src" "$WORK/t-tamper"
sed -i 's/Hinglish Override/Xinglish Override/' "$WORK/t-tamper/kfd.smali"
java -cp "$SMALI_CP" org.jf.smali.Main a "$WORK/t-tamper" -o "$WORK/t-tampered.dex"
cp "$ROOT/legacy/fixtures/out/fixture-stock.apk" "$WORK/t-tampered.apk"
mkdir -p "$WORK/z" && ( cd "$WORK/z" && cp "$WORK/t-tampered.dex" classes.dex && zip -q "$WORK/t-tampered.apk" classes.dex )
python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" patch \
  --apk "$WORK/t-tampered.apk" --out "$WORK/t-should-not-exist2.apk" \
  --profile "$ROOT/legacy/fixtures/fixture-profile.json" --workdir "$WORK/t-neg2" >"$WORK/t-neg2.log" 2>&1
[ $? -eq 2 ] && [ ! -f "$WORK/t-should-not-exist2.apk" ]
check $? "tampered stock string aborts with no output APK"

python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" patch \
  --apk "$ROOT/legacy/fixtures/out/fixture-patched.apk" --out "$WORK/t-double.apk" \
  --profile "$ROOT/legacy/fixtures/fixture-profile.json" --workdir "$WORK/t-neg3" >"$WORK/t-neg3.log" 2>&1
[ $? -eq 2 ]; check $? "re-patching an already patched build aborts (idempotency guard)"

echo "== 5. APK parse + signature validation"
java -cp "$TOOLS_DIR/apksig-8.3.0.jar:$TOOLS_DIR/classes" MiniApkSigner sign \
  "$ROOT/legacy/fixtures/out/fixture-debug.keystore" fixture-only fixture fixture-only \
  "$ROOT/legacy/fixtures/out/fixture-patched.apk" "$ROOT/legacy/fixtures/out/fixture-patched-signed.apk" >/dev/null
java -cp "$TOOLS_DIR/apksig-8.3.0.jar:$TOOLS_DIR/classes" MiniApkSigner verify \
  "$ROOT/legacy/fixtures/out/fixture-patched-signed.apk" | tee "$WORK/t-verify.log"
grep -q 'verified=true' "$WORK/t-verify.log" && grep -q 'v2=true' "$WORK/t-verify.log"
check $? "patched+resigned fixture passes APK Signature Scheme v2 verification"
python3 - "$ROOT" <<'PYEOF'
import sys
from loguru import logger
logger.remove()
from androguard.core.apk import APK
for name in ("fixture-stock.apk", "fixture-patched-signed.apk"):
    a = APK(sys.argv[1] + "/legacy/fixtures/out/" + name)
    assert a.is_valid_APK(), name + " not valid"
    print(" ", name, "| pkg:", a.get_package(),
          "| vc:", a.get_androidversion_code(),
          "| vn:", a.get_androidversion_name(),
          "| dexes:", len(list(a.get_all_dex())))
print("  androguard: both APKs parse as valid, package/version read back")
PYEOF
check $? "androguard parses stock+patched fixture APKs"

echo "== 6. identity-rename round-trip (astral label)"
# Guard for the AXML string-pool UTF-16 length fix: renaming the fixture to a
# label containing an astral (surrogate-pair) character must produce a manifest
# that strict parsers read back exactly. On the pre-fix pool code, aapt2 logs
# "Bad string block" and reads an empty label, and androguard raises
# ResParserError ("UTF-16 String is not null terminated").
RT="$WORK/t-rename" && rm -rf "$RT" && mkdir -p "$RT"
ASTRAL_LABEL='Rambler 🎬'
sed 's/android:label="BengaliPatchFixture"/android:label="PixelBoard"/' \
  "$ROOT/legacy/fixtures/AndroidManifest.xml" > "$RT/manifest-label.xml"
( cd "$RT" && cp "$ROOT/legacy/fixtures/out/classes.dex" . \
  && "$TOOLS_DIR/aapt2-extract/aapt2" link -I "$TOOLS_DIR/android.jar" \
       --manifest manifest-label.xml -o label-variant.apk \
  && zip -q label-variant.apk classes.dex )
check $? "label-variant fixture APK links (PixelBoard label)"

python3 "$ROOT/legacy/rename/rename_apk.py" \
  --in-apk "$RT/label-variant.apk" --out-apk "$RT/renamed.apk" \
  --new-package com.rambler.bangla.fixture --new-label "$ASTRAL_LABEL" \
  --workdir "$RT/work" --smali-cp "$SMALI_CP" --report "$RT/report.json" \
  >/dev/null 2>&1 \
  && python3 -c "
import json, sys
with open(sys.argv[2], encoding='utf-8') as fh:
    r = json.load(fh)
assert r['steps']['manifest'].get('PixelBoard') == sys.argv[1], r['steps']
" "$ASTRAL_LABEL" "$RT/report.json"
check $? "rename_apk round-trip applies the astral label"

"$TOOLS_DIR/aapt2-extract/aapt2" dump badging "$RT/renamed.apk" 2>/dev/null \
  | grep -qF "application: label='$ASTRAL_LABEL'"
check $? "aapt2 strict parser reads the exact astral label back"

ASTRAL_LABEL="$ASTRAL_LABEL" python3 - "$RT" <<'PYEOF'
import os, sys
from loguru import logger
logger.remove()
from androguard.core.apk import APK
a = APK(sys.argv[1] + "/renamed.apk")
assert a.is_valid_APK(), "renamed APK not valid"
assert a.get_app_name() == os.environ["ASTRAL_LABEL"], repr(a.get_app_name())
print("  androguard: renamed APK parses, label reads back exactly")
PYEOF
check $? "androguard parses renamed APK and reads the exact label"

# verify_apk.sh must pass on the stock fixture (with fingerprint anchors) and on
# the patched+resigned fixture.
bash "$ROOT/scripts/verify_apk.sh" single "$ROOT/legacy/fixtures/out/fixture-stock.apk" \
  --profile "$ROOT/legacy/fixtures/fixture-profile.json" >"$WORK/t-verify-stock.log" 2>&1
rc1=$?
bash "$ROOT/scripts/verify_apk.sh" single "$ROOT/legacy/fixtures/out/fixture-patched-signed.apk" \
  >"$WORK/t-verify-patched.log" 2>&1
rc2=$?
[ $rc1 -eq 0 ] && [ $rc2 -eq 0 ]
check $? "verify_apk.sh passes on stock and patched+resigned fixtures"

echo
echo "==================================="
echo "TEST SUITE: $PASS passed, $FAIL failed"
exit $([ $FAIL -eq 0 ] && echo 0 || echo 1)
