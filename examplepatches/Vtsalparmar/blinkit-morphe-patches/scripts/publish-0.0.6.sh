#!/usr/bin/env bash
set -euo pipefail
tag=v0.0.6
filename=patches-0.0.6.mpp
staged="release-staging/$filename"
[[ "${GITHUB_REPOSITORY:-}" == Vtsalparmar/blinkit-morphe-patches && "${GITHUB_REF:-}" == refs/heads/main ]]
case "${GITHUB_EVENT_NAME:-}" in
  workflow_dispatch) jq -e '.inputs.publish == "true" or .inputs.publish == true' "$GITHUB_EVENT_PATH" >/dev/null ;;
  push) jq -e '.head_commit.message == "release: approve unified v0.0.6 stable"' "$GITHUB_EVENT_PATH" >/dev/null ;;
  *) exit 1 ;;
esac
[[ "$(git rev-parse HEAD)" == "$GITHUB_SHA" ]]
git fetch origin main
[[ "$(git rev-parse origin/main)" == "$GITHUB_SHA" ]]
(cd release-staging && sha256sum -c ../release-metadata/SHA256SUMS)
python3 tests/verify_android_bundle.py "$staged" 0.0.6
jq -e '.version=="0.0.6" and (.patches|length)==30 and ([.patches[].default]|all)' release-metadata/patches-list.json >/dev/null
digest="$(sha256sum "$staged" | cut -d' ' -f1)"
# A failed metadata push must leave the previous stable release as latest.
# A rerun can resume this run's own staging release after digest verification.
marker="<!-- candidate-run:$GITHUB_RUN_ID commit:$GITHUB_SHA sha256:$digest -->"
state="$RUNNER_TEMP/release-state.json"
if gh release view "$tag" --json body,isDraft,isPrerelease,targetCommitish > "$state"; then
  jq -e --arg marker "$marker" --arg sha "$GITHUB_SHA" \
    '(.body|contains($marker)) and (.isDraft or .isPrerelease) and .targetCommitish==$sha' "$state" >/dev/null
else
  # Distinguish a missing tag from a failed remote lookup.
  [[ -z "$(git ls-remote --tags origin "refs/tags/$tag" || echo lookup-failed)" ]]
  cp docs/releases/0.0.6.md "$RUNNER_TEMP/release-notes.md"
  printf '\n**Bundle SHA-256:** `%s`\n\n%s\n' "$digest" "$marker" >> "$RUNNER_TEMP/release-notes.md"
  gh release create "$tag" "$staged" --target "$GITHUB_SHA" --title "vts:) patches v0.0.6" --notes-file "$RUNNER_TEMP/release-notes.md" --draft --prerelease
  gh release view "$tag" --json isDraft > "$state"
fi
mkdir -p "$RUNNER_TEMP/release-check"
gh release download "$tag" --pattern "$filename" --dir "$RUNNER_TEMP/release-check"
echo "$digest  $RUNNER_TEMP/release-check/$filename" | sha256sum -c -
python3 tests/verify_android_bundle.py "$RUNNER_TEMP/release-check/$filename" 0.0.6
git fetch origin main
[[ "$(git rev-parse origin/main)" == "$GITHUB_SHA" ]]
if jq -e '.isDraft' "$state" >/dev/null; then
  gh release edit "$tag" --draft=false --prerelease=true --latest=false
fi
gh release view "$tag" --json name,tagName,isDraft,isPrerelease,assets,url,publishedAt > "$RUNNER_TEMP/published.json"
jq -e '.tagName=="v0.0.6" and (.isDraft|not) and .isPrerelease and (.assets|length)==1 and .assets[0].name=="patches-0.0.6.mpp"' "$RUNNER_TEMP/published.json" >/dev/null
curl --fail --location --retry 3 --silent --show-error "https://github.com/$GITHUB_REPOSITORY/releases/download/$tag/$filename" -o "$RUNNER_TEMP/public-$filename"
echo "$digest  $RUNNER_TEMP/public-$filename" | sha256sum -c -
cp release-metadata/{patches-list.json,PATCHES.md,README.md} .
python3 - "$RUNNER_TEMP/published.json" <<'PY'
import json,sys
from pathlib import Path
release=json.load(open(sys.argv[1]))
metadata={"created_at":release["publishedAt"].removesuffix("Z"),"description":Path("docs/releases/0.0.6.md").read_text(),"download_url":release["assets"][0]["url"],"signature_download_url":"","version":"0.0.6"}
assert metadata["download_url"].endswith("/v0.0.6/patches-0.0.6.mpp")
Path("patches-bundle.json").write_text(json.dumps(metadata,indent=2)+"\n")
readme=Path("README.md")
readme.write_text(readme.read_text().replace("The v0.0.6 release candidate adds **Fix maps** (15 patches total). The public source remains v0.0.4 until publication.\n\n",""))
guide=Path("docs/user-guide.md")
guide.write_text(guide.read_text().replace("All 15 patches in the v0.0.6 candidate are selected by default. The published v0.0.4 source still contains 14 patches until the next release is approved.","All 15 patches in v0.0.6 are selected by default."))
PY
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add patches-list.json patches-bundle.json PATCHES.md README.md docs/user-guide.md
git commit -m "chore: publish vts:) patches v0.0.6 source metadata [skip ci]"
git push origin HEAD:main
# If promotion fails the source already points to a verified downloadable
# asset. Retry promotion independently of the immutable asset upload.
for delay in 0 3 9; do
  sleep "$delay"
  if gh release edit "$tag" --prerelease=false --latest; then
    gh release view "$tag" --json isDraft,isPrerelease | jq -e '(.isDraft or .isPrerelease)|not'
    exit 0
  fi
done
echo "::error::Source updated. Verify the tag and promote the existing prerelease manually." >&2
exit 1
