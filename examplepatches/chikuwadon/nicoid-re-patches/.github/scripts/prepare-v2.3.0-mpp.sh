#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/../.." && pwd -P); cd "$root"
r="$root/porting/revisions/v2.3.0-release"
grep -Eq '^version[[:space:]]*=[[:space:]]*2[.]3[.]0[[:space:]]*$' gradle.properties
python3 "$r/tools/check_sources.py"
export JAVA_HOME="${JAVA_HOME_21_X64:?JDK21 required}"; export PATH="$JAVA_HOME/bin:$PATH"
w=$(mktemp -d); trap 'rm -rf "$w"' EXIT
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"; test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then sdkmanager --install 'platforms;android-37.2'; fi
python3 "$r/tools/prepare_ci.py" "$w" --android-jar "$android"
(cd "$w"; python3 "$r/tools/fetch_kotlin.py" tools/kotlin; bash "$r/tools/compile.sh" "$r/patch-implementation" compiled; python3 "$r/tools/stage.py" "$w/smali" "$w/resources" 2.3.0; python3 "$r/pack.py" "$w/resources" "$w/compiled" "$w/rebuilt.mpp" 2.3.0)
python3 "$r/tools/compare_reviewed.py" independent "$w/rebuilt.mpp"
# Work's public-source composite is pinned to the reviewed commits.
mkdir "$w/upstream"
fetch_source(){ local name=$1 sha=$2; local dest="$w/upstream/$3"; git init -q "$dest"; git -C "$dest" remote add origin "https://github.com/MorpheApp/$name.git"; git -C "$dest" fetch -q --depth=1 origin "$sha"; git -C "$dest" checkout -q --detach FETCH_HEAD; [[ "$(git -C "$dest" rev-parse HEAD)" == "$sha" ]]; }
fetch_source morphe-patches-gradle-plugin 855f27f0fbb21a448813efcd71bd347535cd638a morphe-patches-gradle-plugin-2.1.2
fetch_source morphe-patcher d90704f03a00a20a30e1b0875255a281a684adfc morphe-patcher-2.7.0
python3 - "$w/upstream/morphe-patches-gradle-plugin-2.1.2/settings.gradle.kts" <<'INNER'
from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text();p.write_text('pluginManagement { repositories { mavenCentral(); gradlePluginPortal(); google() } }\n'+s)
INNER
props=("-PnicoidUpstreamRoot=$w/upstream" "-PnicoidAuditWorkspace=$w" "-PnicoidAuditSources=$r")
./gradlew --no-daemon :patches:buildAndroid :patches:verifyHelperOwnership :patches:check :patches:dependencies --configuration runtimeClasspath "${props[@]}"
bundle=patches/build/libs/patches-2.3.0.mpp
before=$(sha256sum "$bundle" | cut -d' ' -f1)
./gradlew --no-daemon :patches:generatePatchesList "${props[@]}"
after=$(sha256sum "$bundle" | cut -d' ' -f1)
[[ "$before" == "$after" ]] || { echo 'generatePatchesList changed the compiled Android MPP' >&2; exit 1; }
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.3.0
python3 "$r/tools/compare_reviewed.py" gradle "$bundle"
python3 - "$r/reviewed/patches-list.json" patches-list.json <<'INNER'
import json,sys
assert json.load(open(sys.argv[1]))==json.load(open(sys.argv[2])),'Generated patch metadata differs'
print('PASS generated patch metadata')
INNER
# Independent source rebuild has proved every entry; preserve exact reviewed compressed bytes.
python3 -B porting/history/archive.py file porting/revisions/v2.3.0-release/reviewed/patches-2.3.0.mpp "$w/reviewed.mpp"
cp "$w/reviewed.mpp" "$bundle"
python3 .github/scripts/verify-release-mpp.py record 2.3.0
python3 .github/scripts/verify-v2.3.0-prepared-release.py 2.3.0
