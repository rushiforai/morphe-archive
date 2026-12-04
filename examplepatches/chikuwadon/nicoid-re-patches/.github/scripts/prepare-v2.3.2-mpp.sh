#!/usr/bin/env bash
# Stage the exact approved v2.3.2 release payload; never publish here.
set -euo pipefail
root=$(cd "$(dirname "$0")/../.." && pwd -P); cd "$root"
r="$root/porting/revisions/v2.3.0-release"
rev="$root/porting/revisions/v2.3.2-release"
grep -Eq '^version[[:space:]]*=[[:space:]]*2[.]3[.]2[[:space:]]*$' gradle.properties
python3 "$r/tools/check_sources.py"
export JAVA_HOME="${JAVA_HOME_21_X64:?JDK21 required}"; export PATH="$JAVA_HOME/bin:$PATH"
w=$(mktemp -d); trap 'rm -rf "$w"' EXIT
base="$w/nicoid-re-v2.3.2-dev.8.mpp"
# Only the approved artifact ID, exact MPP member and pinned digest may be used.
# If expired, rebuild from the immutable source commit. A digest mismatch is fatal.
if GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}" gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15679950559/zip > "$w/approved.zip"; then
  python3 - "$w" <<'PY'
import hashlib,sys
from pathlib import Path
from zipfile import ZipFile
w=Path(sys.argv[1])
name="nicoid-re-v2.3.2-dev.8.mpp"
with ZipFile(w/"approved.zip") as z:
    assert z.namelist()==[name] and z.testzip() is None
    data=z.read(name)
assert hashlib.sha256(data).hexdigest()=="9456572afe84057591c46eed60e39f595194db0787579cce07725ceafcec679e"
(w/name).write_bytes(data)
PY
else
  echo "Approved development artifact unavailable; reconstruct from pinned source"
  bash "$rev/rebuild_dev8.sh" "$w" "$base"
fi
echo "9456572afe84057591c46eed60e39f595194db0787579cce07725ceafcec679e  $base" | sha256sum -c -
python3 "$r/tools/prepare_ci.py" "$w" --smali-only
# Repeat source regressions at the release gate.
src=extensions/extension/src/main/java/e/e/a
mkdir -p "$w/test-classes"
javac --release 8 -g -d "$w/test-classes" "$src/PageCache.java" "$src/NetworkTask.java" "$src/ImageDiskCache.java" porting/tests/PerformanceTest.java porting/revisions/v2.3.2-dev.8/PageCacheRegressionTest.java
java -cp "$w/test-classes" e.e.a.PerformanceTest
java -cp "$w/test-classes" e.e.a.PageCacheRegressionTest
bundle=patches/build/libs/patches-2.3.2.mpp
mkdir -p "$(dirname "$bundle")"
test ! -e "$bundle"
python3 "$rev/promote.py" "$base" "$w/smali" "$bundle" "$w/promotion.json"
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.3.2
# Retain the approved compatibility inventory; semantic-release owns public metadata.
python3 - <<'PY'
import json
from pathlib import Path
p=Path("patches-list.json")
data=json.loads(p.read_text(encoding="utf-8"))
assert data["version"] in ("2.3.1","2.3.2")
data["version"]="2.3.2"
p.write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding="utf-8")
PY
python3 .github/scripts/verify-release-mpp.py record 2.3.2
python3 .github/scripts/verify-v2.3.2-prepared-release.py 2.3.2
