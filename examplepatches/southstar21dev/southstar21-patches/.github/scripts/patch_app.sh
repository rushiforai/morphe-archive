#!/usr/bin/env bash
# Patches every supported build of one app with the Morphe CLI, in each of the runs test-apps.json
# names for it, and fails if one of the app's patches doesn't apply or an optional hook went missing
# (check_hooks.sh). Writes tables to $GITHUB_STEP_SUMMARY when it's set.
#
# Run it from the repository, with the patches-list.json of the same build as the bundle.
#
# Usage: patch_app.sh <app folder> <bundle.mpp> <Morphe CLI .jar> <Morphe Patches .mpp> <APK folder> <work folder>
set -euo pipefail

usage="usage: patch_app.sh <app folder> <bundle.mpp> <Morphe CLI .jar> <Morphe Patches .mpp> <APK folder> <work folder>"
app=${1:?$usage}
bundle=${2:?$usage}
cli=${3:?$usage}
morphe_patches=${4:?$usage}
apks=${5:?$usage}
work=${6:?$usage}
summary=${GITHUB_STEP_SUMMARY:-/dev/null}
scripts=$(dirname "$0")

package=$(jq -er --arg a "$app" '.[$a].package' "$scripts/test-apps.json")
label=$(jq -er --arg a "$app" '.[$a].name' "$scripts/test-apps.json")
runs=()
while IFS= read -r run; do runs+=("$run"); done < <(jq -r --arg a "$app" '.[$a].morphe[]' "$scripts/test-apps.json")

# This app's patches, every one switched on, including ones that are off by default.
# (Two apps can have a patch of the same name; the CLI only applies the one made for
# the app it's patching.)
expected=$(jq --arg p "$package" \
  '[.patches[] | select(any(.compatiblePackages[]; .packageName == $p)) | .name] | unique' patches-list.json)
total=$(jq 'length' <<< "$expected")
if [ "$total" = 0 ]; then
  echo "::error::No $label patches found in patches-list.json"
  exit 1
fi
ours=()
while IFS= read -r name; do ours+=(-e "$name"); done < <(jq -r '.[]' <<< "$expected")

failed=0
patched=0
for apkm in "$apks"/*.apk*; do
  [ -f "$apkm" ] || continue
  # APKMirror names: <package>_<version>-<version code>_....apkm (or .apk), shown as "<version> (<code>)".
  file=$(basename "$apkm")
  code=$(sed -E 's/^[^_]+_[^_]+-([0-9]+)[_.].*/\1/' <<< "$file")
  version_name=$(sed -E 's/^[^_]+_([^_]+)-[0-9]+[_.].*/\1/' <<< "$file")

  for n in "${!runs[@]}"; do
    run=${runs[$n]}
    enable=("${ours[@]}")
    case "$run" in
      "") with= ;;
      # Morphe Patches' default set next to ours.
      default)
        enable+=(-p "$morphe_patches")
        with=", with Morphe Patches' default patches"
        ;;
      # Only the named Morphe Patches, for apps that need them.
      *)
        enable+=(-p "$morphe_patches" --exclusive)
        IFS=, read -ra extra <<< "$run"
        for extra_name in "${extra[@]}"; do enable+=(-e "$extra_name"); done
        with=", with Morphe Patches' $run"
        ;;
    esac
    title="$label $version_name ($code)$with"
    result="$work/result-$app-$code-$n.json"
    log="$work/log-$app-$code-$n.txt"
    echo "::group::$title"
    java -jar "$cli" patch \
      -p "$bundle" \
      "${enable[@]}" \
      --continue-on-error \
      -r "$result" \
      -o "$work/patched-$app-$code-$n.apk" \
      -t "$work/tmp-$app-$code-$n" \
      "$apkm" 2>&1 | tee "$log" || true
    echo "::endgroup::"
    patched=$((patched + 1))

    {
      echo
      echo "### $title"
      echo
      echo "| Patch | Result |"
      echo "|---|---|"
    } >> "$summary"

    if [ ! -f "$result" ]; then
      echo "::error title=$title::The CLI wrote no result, see the log above"
      echo "| | No result, see the log |" >> "$summary"
      failed=1
      continue
    fi

    # Next to Morphe Patches, theirs are only counted, unless one fails.
    jq -r --argjson expected "$expected" \
      '.appliedPatches[] | select(IN($expected[])) | "| \(.) | ✅ Applied |"' "$result" >> "$summary"
    if [ -n "$run" ]; then
      others=$(jq --argjson expected "$expected" '.appliedPatches - $expected | length' "$result")
      echo "| $others of Morphe Patches | ✅ Applied |" >> "$summary"
    fi
    jq -r '.failedPatches[] | "| \(.name) | ❌ \(.error | split("\n")[0] | gsub("\\|"; "\\\\|")) |"' "$result" >> "$summary"

    jq -r --arg title "$title" \
      '.failedPatches[] | "::error title=\(.name) failed on \($title)::\(.error | split("\n")[0])"' "$result"
    if [ "$(jq -r '.success' "$result")" != "true" ] || [ "$(jq '.failedPatches | length' "$result")" != "0" ]; then
      reason=$(jq -r '.failureReason // empty' "$result")
      [ -n "$reason" ] && echo "::error title=$title::$reason"
      failed=1
    fi

    # A patch of this app that was skipped is neither applied nor failed.
    missing=$(jq -r --argjson expected "$expected" \
      '$expected - .appliedPatches - [.failedPatches[].name] | .[]' "$result")
    if [ -n "$missing" ]; then
      while IFS= read -r name; do
        echo "| $name | ⚠️ Not applied |" >> "$summary"
        echo "::error title=$name skipped on $title::The patch was not applied"
      done <<< "$missing"
      failed=1
    fi
    echo "Applied $(jq --argjson expected "$expected" '.appliedPatches - (.appliedPatches - $expected) | length' "$result") of $total patches on $title"

    # The optional hooks, against the ones this build is expected to have.
    "$scripts/check_hooks.sh" ".github/hooks/$app-$version_name-$code.txt" "$log" "$title" || failed=1
  done
done

if [ "$patched" = 0 ]; then
  echo "::error title=$label not patched::No APK in $apks"
  exit 1
fi
exit $failed
