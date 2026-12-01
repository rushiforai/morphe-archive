#!/usr/bin/env bash
# Build, index, commit, tag and publish a release in one step.
# Usage: tools/release.sh <version> [--notes "text"] [--no-push]
set -euo pipefail
cd "$(dirname "$0")/.."
source tools/lib.sh

VERSION="${1:?Usage: tools/release.sh <version> [--notes \"text\"] [--no-push]}"
shift || true
NOTES=""
PUSH=1
while [ $# -gt 0 ]; do
    case "$1" in
        --notes) NOTES="${2:?}"; shift ;;
        --no-push) PUSH=0 ;;
        *) echo "Unknown option: $1" >&2; exit 1 ;;
    esac
    shift
done
[ -n "$NOTES" ] || NOTES="Release v$VERSION"

SLUG="$(repo_slug)"
[ -n "$SLUG" ] || { echo "Could not detect the GitHub repo from 'git remote -v'." >&2; exit 1; }

bash tools/build.sh "$VERSION"
bash tools/gen-list.sh "$VERSION"
echo "$VERSION" > VERSION

python3 - "$VERSION" "$SLUG" <<'PY'
import datetime, json, sys
version, slug = sys.argv[1], sys.argv[2]
path = "patches-bundle.json"
data = json.load(open(path))
data.update({
    "created_at": datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S"),
    "description": f"Release v{version}",
    "download_url": f"https://github.com/{slug}/releases/download/v{version}/patches-{version}.mpp",
    "signature_download_url": "",
    "version": version,
})
open(path, "w").write(json.dumps(data, indent=2) + "\n")
PY

if ! grep -q "^## $VERSION\$" CHANGELOG.md 2>/dev/null; then
    python3 - "$VERSION" "$NOTES" <<'PY'
import sys
version, notes = sys.argv[1], sys.argv[2]
try:
    text = open("CHANGELOG.md").read()
except FileNotFoundError:
    text = "# Changelog\n"
head, sep, rest = text.partition("\n## ")
entry = f"## {version}\n\n{notes}\n\n"
if sep:
    open("CHANGELOG.md", "w").write(head + "\n" + entry + "## " + rest)
else:
    open("CHANGELOG.md", "w").write(text.rstrip() + "\n\n" + entry)
PY
fi

git add VERSION CHANGELOG.md patches-list.json patches-bundle.json
git commit -m "chore(release): v$VERSION"
git tag -f "v$VERSION"

if [ "$PUSH" -eq 1 ]; then
    git push origin HEAD
    git push -f origin "refs/tags/v$VERSION"
fi

TOKEN="$(github_token)"
[ -n "$TOKEN" ] || { echo "No GitHub token. Set GITHUB_TOKEN or run 'git credential approve'." >&2; exit 1; }

GITHUB_TOKEN="$TOKEN" SLUG="$SLUG" VERSION="$VERSION" NOTES="$NOTES" python3 - <<'PY'
import json, os, urllib.error, urllib.request

token = os.environ["GITHUB_TOKEN"]
slug = os.environ["SLUG"]
version = os.environ["VERSION"]
notes = os.environ["NOTES"]
api = "https://api.github.com"
headers = {"Authorization": f"token {token}", "Accept": "application/vnd.github+json"}

def call(url, data=None, method=None, content_type="application/json"):
    body = None if data is None else (data if isinstance(data, bytes) else json.dumps(data).encode())
    h = dict(headers)
    h["Content-Type"] = content_type
    req = urllib.request.Request(url, data=body, headers=h, method=method)
    return urllib.request.urlopen(req)

# Create the release, or reuse it when the tag already exists.
payload = {
    "tag_name": f"v{version}",
    "target_commitish": "main",
    "name": f"v{version}",
    "body": notes,
    "draft": False,
    "prerelease": False,
}
try:
    release = json.load(call(f"{api}/repos/{slug}/releases", payload, "POST"))
except urllib.error.HTTPError as e:
    if e.code != 422:
        raise
    release = json.load(call(f"{api}/repos/{slug}/releases/tags/v{version}"))

asset_name = f"patches-{version}.mpp"
for asset in release.get("assets", []):
    if asset["name"] == asset_name:
        call(f"{api}/repos/{slug}/releases/assets/{asset['id']}", method="DELETE")

upload_url = release["upload_url"].split("{")[0]
with open(f"dist/{asset_name}", "rb") as fh:
    data = fh.read()
result = json.load(call(f"{upload_url}?name={asset_name}", data, "POST", "application/octet-stream"))
print(f"Published {result['browser_download_url']} ({result['size']} bytes)")
PY

echo
echo "Add to Morphe: https://morphe.software/add-source?github=$SLUG"
