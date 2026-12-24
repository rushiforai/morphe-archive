#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
[[ "${GITHUB_ACTIONS:-}" == true ]]
case "${NICOID_OFFICIAL_RELEASE_APPROVED:-}:${GITHUB_REF:-}" in
  VERIFY:refs/heads/main|VERIFY:refs/heads/release/v2.6.2-prep|APPROVE:refs/heads/main) ;;
  *) exit 1 ;;
esac
grep -Fxq 'version = 2.6.2' gradle.properties
# ECJ 3.38 and the reviewed ASM transformation use Java 21.
# Preserve the workflow's separate Java 25 verification environment.
export JAVA_HOME="${JAVA_HOME_21_X64:?Java 21 toolchain required}"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh release download v2.6.1 --repo "$GITHUB_REPOSITORY" --pattern patches-2.6.1.mpp --dir "$w"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
mkdir "$w/jars"
find "$w/smali/tools" -name "*.jar" -type f -exec ln -s {} "$w/jars/" \;
curl -fsSL --retry 3 https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar -o "$w/ecj.jar"
printf '%s  %s\n' '97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e' "$w/ecj.jar" | sha256sum -c -
release=porting/revisions/v2.6.2-release
cat "$release"/overlay-parts/part-* | base64 -d > "$w/overlay.zip"
printf '%s  %s\n' 'c2ad45b4c672db3596261277b85fa512f481e10201440024fbdd7d29bdaf0142' "$w/overlay.zip" | sha256sum -c -
mkdir "$w/src"
cp "$release"/{build.py,Inventory262.java,changes.json,version.txt} "$w/src/"
unzip -q "$w/overlay.zip" -d "$w/src"
bundle=patches/build/libs/patches-2.6.2.mpp
mkdir -p "$(dirname "$bundle")"
python3 "$w/src/build.py" "$w/patches-2.6.1.mpp" "$w/jars" "$bundle" "$w/ecj.jar"
printf '%s  %s\n' '18094909059a124aa9300ac52cf8079b94f8024337b7fbb8c1b59f5f7baa5cfd' "$bundle" | sha256sum -c -
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.6.2
python3 "$release/test_manager_dex.py" "$bundle"
python3 .github/scripts/verify-release-mpp.py record 2.6.2 "$bundle"
python3 .github/scripts/verify-release-mpp.py check 2.6.2 "$bundle"
