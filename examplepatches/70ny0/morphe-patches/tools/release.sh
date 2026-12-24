#!/usr/bin/env bash
# Cut a release of this patches repo, on the server, with no GitHub Actions.
#
# It builds the signed patches file, updates the metadata the index and Morphe Manager read
# (patches-list.json, patches-bundle.json, README.md, PATCHES.md), commits and tags the release,
# and creates the GitHub release with the signed .mpp attached.
#
# Usage:
#   tools/release.sh <version>          e.g. tools/release.sh 1.0.0
#   tools/release.sh <version> --draft  create the GitHub release as a draft
#
# Needs: JDK 21, the Android SDK, gh logged in as the repo owner, and MORPHE_KEY set in the
# environment to the path of the signing key.
set -euo pipefail
cd "$(dirname "$0")/.."
REPO="$PWD"

# Only release from the public patches repo. Refuse to run anywhere else.
if ! git remote get-url origin 2>/dev/null | grep -qE '/morphe-patches(\.git)?$'; then
  echo "origin is not the public patches repo, run the release from the public checkout" >&2
  exit 1
fi

VER="${1:?Usage: tools/release.sh <version> [--draft]}"
DRAFT=""
[ "${2:-}" = "--draft" ] && DRAFT="--draft"
echo "$VER" | grep -qE '^[0-9]+\.[0-9]+\.[0-9]+$' || { echo "Version must be X.Y.Z" >&2; exit 1; }

export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/.local/share/android-sdk}"
MORPHE_KEY="${MORPHE_KEY:?Set MORPHE_KEY to the signing key path}"

[ -f "$MORPHE_KEY" ] || { echo "No signing key at $MORPHE_KEY" >&2; exit 1; }
[ -f "$REPO/morphe-signing.pub" ] || { echo "morphe-signing.pub is not in the repo" >&2; exit 1; }
[ -z "$(git status --porcelain)" ] || { echo "Working tree is not clean" >&2; exit 1; }

OWNER_REPO="$(gh repo view --json nameWithOwner -q .nameWithOwner)"
BRANCH="$(git rev-parse --abbrev-ref HEAD)"
TAG="v$VER"
git rev-parse -q --verify "refs/tags/$TAG" >/dev/null && { echo "Tag $TAG already exists" >&2; exit 1; }

echo "==> Setting version $VER"
sed -i -E "s/^version = .*/version = $VER/" gradle.properties

echo "==> Building the signed patches file"
rm -f patches/build/libs/*.mpp
# The key is passed through the environment only, never written into the tree.
MORPHE_SIGNING_KEY="$(cat "$MORPHE_KEY")" ./gradlew buildAndroid --no-daemon -q
# The patch bundle is named for the version just built, never the -sources or -javadoc artifacts.
MPP="$REPO/patches/build/libs/patches-$VER.mpp"
[ -f "$MPP" ] || { echo "Build did not produce $MPP" >&2; exit 1; }
grep -aq "MorpheSig1" "$MPP" || { echo "Build did not sign $MPP" >&2; exit 1; }
ASSET="patches-$VER.mpp"
cp "$MPP" "$REPO/$ASSET"

echo "==> Generating patches-list.json"
./gradlew generatePatchesList --no-daemon -q
tmp="$(mktemp)"; jq --arg v "$VER" '.version=$v' patches-list.json > "$tmp" && mv "$tmp" patches-list.json

echo "==> Writing patches-bundle.json"
DL="https://github.com/$OWNER_REPO/releases/download/$TAG/$ASSET"
# Description comes from the About block in patches/build.gradle.kts.
DESC="$(sed -nE 's/^[[:space:]]*description = "(.*)"/\1/p' patches/build.gradle.kts | head -1)"
jq -n --arg v "$VER" --arg dl "$DL" --arg desc "$DESC" \
  --arg ts "$(date -u +%Y-%m-%dT%H:%M:%SZ)" \
  '{created_at:$ts, description:$desc, download_url:$dl, signature_download_url:"", version:$v}' \
  > patches-bundle.json

echo "==> Regenerating README.md and PATCHES.md"
python3 .github/scripts/generate_patches_readme.py "$OWNER_REPO" "$BRANCH" patches-list.json README.md PATCHES.md

echo "==> Committing and tagging $TAG"
git add gradle.properties patches-list.json patches-bundle.json README.md PATCHES.md
git commit -q -m "chore: Release $TAG"
git tag -a "$TAG" -m "$TAG"

echo "==> Pushing"
git push origin "$BRANCH"
git push origin "$TAG"

echo "==> Creating the GitHub release"
gh release create "$TAG" "$REPO/$ASSET" $DRAFT \
  --title "$TAG" \
  --notes "Patches file for Morphe. Add this repo as a source in Morphe Manager."

rm -f "$REPO/$ASSET"
echo "==> Done: $TAG"
echo "    Download URL: $DL"
