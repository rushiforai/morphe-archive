#!/usr/bin/env bash
# Commit patches-bundle.json for the release that was just published and push it.
#
# This runs after the release asset exists, so the download URL the file advertises is live.
# It is the last thing the release pipeline does with git, and it must not decide whether the
# release is a success: a failed push here used to abort semantic-release and skip the
# attestation step for a release that was already public. It exits non-zero when the file did
# not reach the branch, and the release workflow's "Verify patches-bundle.json" step turns
# that into a failed job *after* the artifact has been attested. The Repair release workflow
# finishes the publish.
#
# Usage: publish_bundle_json.sh <branch> <version>
set -uo pipefail

branch="${1:?usage: publish_bundle_json.sh <branch> <version>}"
version="${2:?usage: publish_bundle_json.sh <branch> <version>}"

if [ ! -f patches-bundle.json ]; then
  echo "no patches-bundle.json in the workspace" >&2
  exit 1
fi
if ! jq -e --arg version "$version" '.version == $version' patches-bundle.json >/dev/null; then
  echo "patches-bundle.json is not for ${version}" >&2
  exit 1
fi

git add patches-bundle.json
if git diff --cached --quiet; then
  echo "patches-bundle.json for ${version} is already committed"
else
  git commit -m "chore: Publish v${version} in patches-bundle.json [skip ci]"
fi

# The branch may have moved while the release was built; a rebase keeps the push a
# fast-forward. A rebase that fails leaves the commit alone, and the push reports it.
git pull --rebase --autostash --quiet origin "${branch}" >/dev/null 2>&1 || true

"$(dirname "$0")/git_push_retry.sh" "${branch}"
