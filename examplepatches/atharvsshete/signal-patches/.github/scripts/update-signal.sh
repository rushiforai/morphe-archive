#!/usr/bin/env bash
set -euo pipefail

constants=patches/src/main/kotlin/io/github/atharvsshete/patches/signal/shared/Constants.kt
signal_package=org.thoughtcrime.securesms
version_pattern='^[0-9]+\.[0-9]+\.[0-9]+$'

published_bundle=$(jq -er '.version' patches-bundle.json)
published_signal=$(jq -er --arg package "$signal_package" '
  [.patches[].compatiblePackages[] | select(.packageName == $package) | .targets[].version]
  | unique | if length == 1 then .[0] else error("Expected one Signal target") end
' patches-list.json)
pinned_signal=$(sed -nE 's/^[[:space:]]*version = "([0-9.]+)"[[:space:]]*$/\1/p' "$constants")
for version in "$published_bundle" "$published_signal" "$pinned_signal"; do
  [[ $version =~ $version_pattern ]] || { echo "Invalid version: $version" >&2; exit 1; }
done

IFS=. read -r major minor patch <<< "$published_bundle"
bundle="$major.$minor.$((patch + 1))"
tag="v$bundle"
asset="patches-$bundle.mpp"
branch=$(git branch --show-current)
build_dir=$PWD
scratch=$(mktemp -d)
trap 'if [[ -d "$scratch/source" ]]; then git worktree remove --force "$scratch/source"; fi; rm -rf "$scratch"' EXIT

if git show-ref --verify --quiet "refs/tags/$tag"; then
  # Resume an interrupted release using the same source and bundle version.
  git merge-base --is-ancestor "$tag" HEAD
  build_dir="$scratch/source"
  git worktree add --detach "$build_dir" "$tag"
  signal=$(sed -nE 's/^[[:space:]]*version = "([0-9.]+)"[[:space:]]*$/\1/p' "$build_dir/$constants")
else
  signal=$(gh api repos/signalapp/Signal-Android/releases/latest --jq '.tag_name | ltrimstr("v")')
fi
[[ $signal =~ $version_pattern ]] || { echo "Invalid Signal release version: $signal" >&2; exit 1; }

if [[ $signal == "$published_signal" || $(printf '%s\n' "$signal" "$published_signal" | sort -V | tail -1) != "$signal" ]]; then
  echo "Lumen already targets Signal $published_signal."
  exit 0
fi
if [[ $build_dir == "$PWD" ]]; then
  if [[ $(printf '%s\n' "$signal" "$pinned_signal" | sort -V | tail -1) != "$signal" ]]; then
    echo "Signal $pinned_signal is already pinned. Waiting for its stable release."
    exit 0
  fi
  sed -i "s/^\([[:space:]]*version = \)\".*\"$/\1\"$signal\"/" "$constants"
fi

(
  cd "$build_dir"
  ./gradlew --no-daemon -Pversion="$bundle" :patches:buildAndroid :patches:generatePatchesList
  jq -e --arg bundle "$bundle" --arg signal "$signal" --arg package "$signal_package" '
    .version == $bundle and
    ([.patches[].compatiblePackages[] | select(.packageName == $package) | .targets[].version] | unique) == [$signal]
  ' patches-list.json
  test -s "patches/build/libs/$asset"
)

git config user.name 'github-actions[bot]'
git config user.email '41898282+github-actions[bot]@users.noreply.github.com'
if [[ $build_dir == "$PWD" ]]; then
  git add -- "$constants"
  if ! git diff --cached --quiet; then
    git commit -m "chore: pin Signal target version to $signal"
  fi
  git tag "$tag"
  git push --atomic origin "HEAD:refs/heads/$branch" "refs/tags/$tag"
fi

notes="Update the Pure Black dark mode patch target to Signal Android **$signal**."
if ! release=$(gh release view "$tag" --json isDraft,assets,body,publishedAt); then
  gh release create "$tag" "$build_dir/patches/build/libs/$asset" --verify-tag --latest --title "$tag" --notes "$notes"
  release=$(gh release view "$tag" --json isDraft,assets,body,publishedAt)
fi
if jq -e '.isDraft' <<< "$release" >/dev/null; then
  if ! jq -e --arg asset "$asset" 'any(.assets[]; .name == $asset and .state == "uploaded")' <<< "$release" >/dev/null; then
    gh release upload "$tag" "$build_dir/patches/build/libs/$asset" --clobber
  fi
  gh release edit "$tag" --draft=false --latest
  release=$(gh release view "$tag" --json isDraft,assets,body,publishedAt)
fi

download_url=$(jq -er --arg asset "$asset" '.assets[] | select(.name == $asset and .state == "uploaded") | .url' <<< "$release")
published_at=$(jq -er '.publishedAt | strings | select(length > 0)' <<< "$release")
if [[ $build_dir != "$PWD" ]]; then
  cp "$build_dir/patches-list.json" patches-list.json
fi
jq -n --arg version "$bundle" --arg date "${published_at%Z}" --arg url "$download_url" \
  --arg notes "$(jq -r '.body' <<< "$release")" \
  '{created_at: $date, description: $notes, download_url: $url, signature_download_url: "", version: $version}' > patches-bundle.json
python3 .github/scripts/generate_patches_readme.py "$GITHUB_REPOSITORY" "$branch"
printf '## %s (%s)\n\n%s\n\n' "$bundle" "${published_at%%T*}" "$notes" > "$scratch/changelog"
cat CHANGELOG.md >> "$scratch/changelog"
cp "$scratch/changelog" CHANGELOG.md
git add -- patches-list.json patches-bundle.json README.md PATCHES.md CHANGELOG.md
git commit -m "chore: publish $tag metadata [skip ci]"
git push origin "HEAD:refs/heads/$branch"
