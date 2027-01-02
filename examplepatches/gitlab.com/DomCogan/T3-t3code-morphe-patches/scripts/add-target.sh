#!/usr/bin/env bash
# Makes the patches support one official T3 Code Android release, with no hand work:
#
#   1. gets the official APK (a file you give it, or the "android-beta-<code>" release that
#      T3 mirrors from Google Play to github.com/pingdotgg/t3code),
#   2. finds the exact upstream commit the release was built from, by rebuilding the plain
#      upstream JavaScript and comparing it with the one inside the APK,
#   3. builds the MaxProUltraUnicorn JavaScript for that commit from the fork,
#   4. writes targets/<versionCode>.json and the bundle that build-patches.sh packs.
#
#   scripts/add-target.sh 784                      # by version code, downloads the APK
#   scripts/add-target.sh path/to/official.apk     # from a file (for example pulled with adb)
# Run it through scripts/capped.sh on pavios. Fork branch: MPU_FORK_REF (default main).
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
here="$root/scripts"
state="${MPU_MORPHE_DIR:-$HOME/.t3/maxproultraunicorn/morphe}"
src="$state/src"
sdk="${ANDROID_HOME:-$HOME/android-tools/sdk}"
aapt2="$(ls "$sdk"/build-tools/*/aapt2 | sort -V | tail -1)"
fork_url="${MPU_FORK_URL:-https://gitlab.com/DomCogan/T3-t3code.git}"
upstream_url="https://github.com/pingdotgg/t3code.git"
arg="${1:?usage: add-target.sh <version code | official.apk>}"
mkdir -p "$state/apk" "$state/bundles" "$state/out"

# 1. The official APK.
if [ -f "$arg" ]; then
  apk="$(realpath "$arg")"
else
  url="$(curl -fsSL "https://api.github.com/repos/pingdotgg/t3code/releases/tags/android-beta-$arg" \
    | grep -o -m1 '"browser_download_url": *"[^"]*\.apk"' | cut -d'"' -f4)"
  [ -n "$url" ] || { echo "No android-beta-$arg release with an APK on pingdotgg/t3code." >&2; exit 1; }
  apk="$state/apk/$(basename "$url")"
  [ -f "$apk" ] || curl -fsSL -o "$apk" "$url"
fi
badging="$("$aapt2" dump badging "$apk" | sed -n 1p)"
field() { grep -o " $1='[^']*'" <<<"$badging" | sed -n 1p | cut -d"'" -f2; }
package="$(field name)"
code="$(field versionCode)"
version="$(field versionName)"
[ "$package" = "com.t3tools.t3code" ] || { echo "$apk is $package, not the official T3 Code app." >&2; exit 1; }
unzip -p "$apk" assets/index.android.bundle > "$state/out/store-$code.hbc"
store_sha="$(sha256sum "$state/out/store-$code.hbc" | cut -d' ' -f1)"
built_at="$(unzip -p "$apk" assets/app.manifest | grep -o '"commitTime":[0-9]*' | cut -d: -f2)"
echo "==> T3 Code $version ($code), built $(date -u -d "@$((built_at / 1000))" '+%F %T') UTC" >&2

# 2. The commit it was built from: the newest upstream commits before the build time, tried
# newest first. Two Hermes files are the same build when only their source hashes differ
# (bytes 12-31 and the last 20).
[ -d "$src/.git" ] || [ -f "$src/.git" ] || git clone -q "$fork_url" "$src"
git -C "$src" fetch -q "$upstream_url" "+refs/heads/main:refs/mpu/upstream"
same_build() {
  python3 - "$1" "$2" <<'PY'
import sys
a, b = (open(p, "rb").read() for p in sys.argv[1:3])
core = lambda d: d[:12] + d[32:-20]
sys.exit(0 if len(a) == len(b) and core(a) == core(b) else 1)
PY
}
commit=""
for candidate in $(git -C "$src" log --first-parent --format=%H -n "${MPU_COMMIT_CANDIDATES:-5}" \
    --until="@$((built_at / 1000))" refs/mpu/upstream); do
  echo "==> Trying upstream ${candidate:0:10}" >&2
  git -C "$src" checkout -q --force --detach "$candidate"
  git -C "$src" clean -qfd -e node_modules -e .env
  "$here/build-js-bundle.sh" "$src" "$state/out/upstream-$code.hbc" >&2
  if same_build "$state/out/upstream-$code.hbc" "$state/out/store-$code.hbc"; then
    commit="$candidate"
    break
  fi
done
[ -n "$commit" ] || { echo "No upstream commit rebuilds the JavaScript of $version ($code)." >&2; exit 1; }
echo "==> $version ($code) is upstream ${commit:0:10}" >&2

# 3. The fork's JavaScript on that commit.
fork="$("$here/prepare-source.sh" "$src" "$commit" | tail -1)"
"$here/build-js-bundle.sh" "$src" "$state/out/unicorn-$code.hbc" >&2
# A patch cannot add images to the app, so our bundle may only use the ones upstream's uses.
if ! cmp -s "$state/out/upstream-$code.hbc.assets" "$state/out/unicorn-$code.hbc.assets"; then
  echo "The fork's bundle needs image assets the store app does not have:" >&2
  diff "$state/out/upstream-$code.hbc.assets" "$state/out/unicorn-$code.hbc.assets" >&2 || true
  exit 1
fi
cp "$state/out/unicorn-$code.hbc" "$state/bundles/$code.hbc"

# 4. The target.
cat > "$root/targets/$code.json" <<JSON
{
  "version": "$version",
  "versionCode": $code,
  "upstreamCommit": "$commit",
  "storeBundleSha256": "$store_sha",
  "forkCommit": "$fork",
  "bundleSha256": "$(sha256sum "$state/bundles/$code.hbc" | cut -d' ' -f1)"
}
JSON
echo "$root/targets/$code.json"
