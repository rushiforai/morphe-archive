#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
for tool in git gh python3; do command -v "$tool" >/dev/null || { echo "Missing: $tool" >&2; exit 1; }; done
[[ ! -e .git ]] || { echo 'Existing Git repository. Refusing to overwrite or reuse it.' >&2; exit 1; }
[[ ! -d .github/workflows ]] || { echo 'Unexpected workflows: refusing staging.' >&2; exit 1; }
python3 tools/verify_public_scope.py
login=$(gh api user --jq .login)
[[ "$login" == prat89 ]] || { echo "Wrong authenticated account: $login" >&2; exit 1; }
if gh repo view prat89/Widgetify-Patches --json name >/dev/null 2>&1; then
  echo 'Repository already exists; no changes made.' >&2; exit 1
fi
# Ensure commits have author metadata; configure locally if absent.
git init -b main
if ! git var GIT_AUTHOR_IDENT >/dev/null 2>&1; then
  uid=$(gh api user --jq .id)
  git config user.name "$login"
  git config user.email "${uid}+${login}@users.noreply.github.com"
fi
git add -- .github .gitignore Build-WidgetifyPatches.ps1 README.md build.gradle.kts build.sh docs extensions gradle gradle.properties patches patches-bundle.png settings.gradle.kts tools
# Never stage secret material or binaries from a device.
if git diff --cached --name-only | grep -Ei '(^|/)(\.env|local\.properties)$|\.(apk|xapk|apks|mpp|key|jks|keystore|p12|pem)$|Diagnostics.*\.zip$'; then
  echo 'Unexpected sensitive or binary files; refusing push.' >&2; exit 1
fi
git commit -m 'chore: stage public Widgetify patches release candidate'
gh repo create prat89/Widgetify-Patches --private --source=. --remote=origin --push --description 'Bring Widgetify back to Android 16+ with a refreshed Midnight Aurora design and optional quality-of-life patches.'
gh repo view prat89/Widgetify-Patches --json url,visibility,defaultBranchRef
