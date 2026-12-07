#!/bin/sh
# Cut a Fifix release in one go, stopping at the first step that fails.
#
#   scripts/release.sh 0.1.2                     # version bump, build, checks, tag, push, wait for CI, collect assets
#   scripts/release.sh 0.1.2 --dry-run           # everything except tagging and pushing
#   scripts/release.sh 0.1.2 --apk ../Discord.apkm   # also patch the APKM and verify the patched app locally
#
# Why this exists: 0.1.0 and 0.1.1 were released by hand in about a dozen steps (bump, build, metadata check,
# patch, VerifyApk, verifier, tag, push, wait, download, verify signature, copy to deliverables). Six of those can
# be forgotten, and forgetting one ships a bundle nobody checked. Every step here is the same check, in order.
set -e
cd "$(dirname "$0")/.."

VERSION=""
APKM=""
DRY=""
for arg in "$@"; do
  case "$arg" in
    --dry-run) DRY=1 ;;
    --*) echo "unknown option: $arg" >&2; exit 2 ;;
    *) if [ -z "$VERSION" ]; then VERSION="$arg"; else APKM="$arg"; fi ;;
  esac
done
if [ -z "$VERSION" ]; then
  echo "usage: scripts/release.sh <version> [patched-apkm] [--dry-run]" >&2
  exit 2
fi
TAG="v$VERSION"
step() { printf '\n== %s\n' "$*"; }

step "0. Preconditions"
[ -f CHANGELOG.md ] || { echo "CHANGELOG.md is missing: Morphe Manager shows it, and the release notes come from it" >&2; exit 1; }
grep -q "## \[$VERSION\]" CHANGELOG.md || { echo "CHANGELOG.md has no '$VERSION' entry: add one before releasing" >&2; exit 1; }
python3 scripts/release_notes.py --check
[ -z "$(git status --porcelain)" ] || { echo "working tree is dirty: commit or stash first" >&2; exit 1; }
if git rev-parse "$TAG" >/dev/null 2>&1; then echo "$TAG already exists: pick a new version or delete the tag first" >&2; exit 1; fi

step "1. Bump the version to $VERSION"
python3 - "$VERSION" <<'PY'
import re, sys
from pathlib import Path
version = sys.argv[1]
props = Path("gradle.properties")
text = props.read_text(encoding="utf-8")
text = re.sub(r"^version = .*$", f"version = {version}", text, flags=re.M)
text = re.sub(r"^releaseTag = .*$", f"releaseTag = v{version}", text, flags=re.M)
text = re.sub(r"^releaseAsset = .*$", f"releaseAsset = fifix-{version}.mpp", text, flags=re.M)
props.write_text(text, encoding="utf-8")
bootstrap = Path("patches/src/main/resources/fifix/bootstrap.js")
boot = bootstrap.read_text(encoding="utf-8")
boot, count = re.subn(r'const revision = "[^"]*";', f'const revision = "{version}";', boot, count=1)
if count != 1:
    raise SystemExit("bootstrap.js: revision line not found")
bootstrap.write_text(boot, encoding="utf-8")
print(f"gradle.properties and bootstrap.js now say {version}")
PY

step "2. Build, test and check the manifest"
python3 scripts/build.py
python3 scripts/build.py --check-metadata

step "3. Verify every patched method with the dalvik verifier"
MPP="patches/build/libs/fifix-$VERSION.mpp"
[ -f "$MPP" ] || { echo "$MPP was not produced" >&2; exit 1; }
python3 scripts/verify_methods.py "$MPP"

if [ -n "$APKM" ]; then
  step "4. Patch the real APKM and verify the patched app"
  sh scripts/verify_apk.sh "$APKM"
else
  step "4. Patch the real APKM (skipped: pass the path as the second argument to include it)"
fi

step "5. Commit and tag $TAG"
if [ -n "$DRY" ]; then
  echo "dry run: not committing, tagging or pushing. Built $MPP"
  exit 0
fi
git add -A
git -c user.name=fyfixCOM -c user.email=pashakeren100@gmail.com commit -q -m "Release $VERSION"
git tag -a "$TAG" -m "Fifix $VERSION"
git push origin main
git push origin "$TAG"

step "6. Wait for CI on $TAG"
if command -v gh >/dev/null 2>&1; then
  sleep 10
  RUN=$(gh run list --branch "$TAG" --limit 1 --json databaseId --jq '.[0].databaseId')
  gh run watch "$RUN" --exit-status || { echo "CI failed: https://github.com/fyfixCOM/fifix/actions/runs/$RUN" >&2; exit 1; }
else
  echo "gh is not installed: watch the run at https://github.com/fyfixCOM/fifix/actions and re-run step 7"
  exit 0
fi

step "7. Collect the signed release and verify it"
mkdir -p deliverables
gh release download "$TAG" --pattern "fifix-$VERSION.mpp" --pattern "SHA256SUMS" --dir deliverables --clobber
python3 scripts/sign_bundle.py --verify "deliverables/fifix-$VERSION.mpp"
python3 scripts/verify_methods.py "deliverables/fifix-$VERSION.mpp"
[ -n "$APKM" ] && sh -c 'cp "work/verify/patched.apk" "deliverables/fifix-'"$VERSION"'-355.10-patched.apk" 2>/dev/null || true'

cat <<EOF

Released $TAG
  bundle:  deliverables/fifix-$VERSION.mpp (signed, verifier clean)
  release: https://github.com/fyfixCOM/fifix/releases/tag/$TAG
  next:    update the status file, and check the release notes render as sections in Morphe Manager
EOF
