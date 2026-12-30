#!/usr/bin/env bash
# semantic-release's prepare step: instead of building, takes the bundle and the patches-list.json
# verify.yml built and patched the apps with, and brings the files the release commits up to date.
#
# Usage: use_verified_bundle.sh <version>   (GITHUB_REPOSITORY and GITHUB_REF_NAME set, as in Actions)
set -euo pipefail

version=${1:?usage: use_verified_bundle.sh <version>}
bundle="patches/build/libs/patches-$version.mpp"

# Something else was built: a commit or a tag came in between.
if [ ! -f "$bundle" ]; then
  echo "::error title=No verified bundle::$bundle was not built by this run, so $version is not released" >&2
  exit 1
fi
"$(dirname "$0")/check_bundle.sh" "$bundle"

sed -i.bak -E "s/^version *=.*/version = $version/" gradle.properties
rm gradle.properties.bak
jq --arg version "$version" '.version = $version' patches-list.json > patches-list.json.tmp
mv patches-list.json.tmp patches-list.json
python3 .github/scripts/generate_patches_readme.py "$GITHUB_REPOSITORY" "$GITHUB_REF_NAME" patches-list.json README.md
