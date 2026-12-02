#!/usr/bin/env bash
# Build exactly the reviewed stable candidate; no publication occurs here.
set -euo pipefail
root=$(cd "$(dirname "$0")/../.." && pwd -P); cd "$root"
r="$root/porting/revisions/v2.3.0-release"
grep -Eq '^version[[:space:]]*=[[:space:]]*2[.]3[.]1[[:space:]]*$' gradle.properties
python3 "$r/tools/check_sources.py"
export JAVA_HOME="${JAVA_HOME_21_X64:?JDK21 required}"; export PATH="$JAVA_HOME/bin:$PATH"
w=$(mktemp -d); trap 'rm -rf "$w"' EXIT
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"; test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then sdkmanager --install 'platforms;android-37.2'; fi
python3 "$r/tools/prepare_ci.py" "$w" --android-jar "$android"
(cd "$w"; python3 "$r/tools/fetch_kotlin.py" tools/kotlin; bash "$r/tools/compile.sh" "$r/patch-implementation" compiled; python3 "$r/tools/stage.py" "$w/smali" "$w/resources" 2.3.1; python3 "$r/pack.py" "$w/resources" "$w/compiled" "$w/rebuilt.mpp" 2.3.1)
echo "003c3694a9862c60bf214d91fdd952691185f8f90abf8f8b29f7fc8bc137cad8  $w/rebuilt.mpp" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$w/rebuilt.mpp" 2.3.1
bundle=patches/build/libs/patches-2.3.1.mpp
mkdir -p "$(dirname "$bundle")"
test ! -e "$bundle"
cp "$w/rebuilt.mpp" "$bundle"
# The reviewed root patch classes are identical to the dev.2 candidate.
# Preserve the published patch inventory and only promote its metadata version.
python3 - <<'PY'
import json
from pathlib import Path
p = Path("patches-list.json")
data = json.loads(p.read_text(encoding="utf-8"))
assert data["version"] in ("2.3.0", "2.3.1"), "Unexpected published metadata version"
data["version"] = "2.3.1"
p.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")
PY
python3 .github/scripts/verify-release-mpp.py record 2.3.1
python3 .github/scripts/verify-v2.3.1-prepared-release.py 2.3.1
