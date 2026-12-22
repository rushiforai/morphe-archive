#!/usr/bin/env bash
# Releases the pending Changie fragments in .changes/unreleased.
#
#   release.sh prepare  Decides whether this run releases. If it does, versions the
#                       project, builds and signs the patches, and commits and tags the
#                       release locally. Writes version and tag to $GITHUB_OUTPUT.
#   release.sh publish  Pushes the release commit and tag to main and creates the
#                       GitHub release.
#
# Fragments pile up on main until someone runs the Release workflow on main by hand;
# that release consumes all of them. Pushes and pull requests only validate fragments.
#
# Versions are CalVer, YYYY.MM.MICRO in UTC: the year, the month without a leading zero,
# and a counter that starts at 0 each month, such as v2026.12.0, v2026.12.1, v2027.1.0.
#
# Needs changie, jq, git, python3, and GITHUB_REPOSITORY (owner/repo); publish also needs gh.
set -euo pipefail
shopt -s nullglob extglob

cd "$(git rev-parse --show-toplevel)"
branch="${GITHUB_REF_NAME:-$(git branch --show-current)}"
output="${GITHUB_OUTPUT:-/dev/null}"

prepare() {
  local fragments=(.changes/unreleased/*.yaml)
  if ((${#fragments[@]} == 0)); then
    echo "No change fragments in .changes/unreleased, nothing to release."
    return
  fi

  # Each release leaves a version file, so they count this month's releases.
  local month releases version
  month="v$(date -u +%Y.%-m)"
  releases=(".changes/$month".*.md)
  version="$month.${#releases[@]}"

  # Renders the pending notes on every branch, which also rejects malformed fragments.
  echo "Pending release notes:"
  changie batch "$version" --dry-run

  if [[ "$branch" != main || "${GITHUB_EVENT_NAME:-}" != workflow_dispatch ]]; then
    echo "Not releasing: run the Release workflow on main to release."
    return
  fi

  local notes
  changie batch "$version"
  changie merge
  notes="$(<".changes/$version.md")"
  local number="${version#v}"

  sed -i "s/^version = .*/version = $number/" gradle.properties
  write_bundle_json "$number" "$notes"

  ./gradlew publish --no-daemon
  jq --arg version "$number" '.version = $version' patches-list.json > patches-list.json.tmp
  mv patches-list.json.tmp patches-list.json
  python3 .github/scripts/generate_patches_readme.py "$GITHUB_REPOSITORY" "$branch" patches-list.json README.md

  git add CHANGELOG.md .changes gradle.properties patches-bundle.json patches-list.json README.md
  git commit --quiet -m "chore: Release $version [skip ci]" -m "$notes"
  git tag "$version"
  echo "Prepared $version."

  {
    echo "version=$number"
    echo "tag=$version"
  } >> "$output"
}

# Writes the file Morphe Manager reads to find releases, with the fields and layout
# the @MorpheApp/changelog semantic-release plugin produced.
write_bundle_json() {
  local number="$1" notes="$2"
  local public_key=()
  if [[ -f morphe-signing.pub ]]; then
    public_key=(--rawfile public_key morphe-signing.pub)
  fi
  jq --null-input \
    --arg created_at "$(date -u +%Y-%m-%dT%H:%M:%S)" \
    --arg description "$notes" \
    --arg download_url "https://github.com/$GITHUB_REPOSITORY/releases/download/v$number/patches-$number.mpp" \
    --arg version "$number" \
    "${public_key[@]}" \
    '{created_at: $created_at, description: $description, download_url: $download_url,
      signature_download_url: "", version: $version}
     + if $ARGS.named.public_key then {public_key: ($ARGS.named.public_key | gsub("^\\s+|\\s+$"; ""))} else {} end' \
    > patches-bundle.json
}

publish() {
  local tag
  tag="$(git describe --tags --exact-match HEAD)"
  git push --atomic origin "HEAD:refs/heads/$branch" "refs/tags/$tag"

  local assets=(patches/build/libs/"patches-${tag#v}".mpp?(.asc))
  if ((${#assets[@]} == 0)); then
    echo "No patches-${tag#v}.mpp to upload." >&2
    exit 1
  fi
  git log -1 --format=%b | gh release create "$tag" --title "$tag" --notes-file - "${assets[@]}"
}

"$1"
