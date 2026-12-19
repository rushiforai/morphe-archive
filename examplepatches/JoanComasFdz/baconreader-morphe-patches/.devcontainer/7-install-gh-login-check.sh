#!/usr/bin/env bash
# SPDX-FileCopyrightText: 2026 JoanComasFdz
# SPDX-License-Identifier: GPL-3.0-only
# A check in ~/.zshrc: each new terminal says how to sign the GitHub CLI in (devcontainer.json's github-cli feature
# installs it) until it is. tools/e2e/fork-pr.sh needs gh signed in as you: a Codespace's own GITHUB_TOKEN can't push
# to a fork's branch or create a release, so the check, like the script, ignores it. Runs after 4-install-zsh-config.sh,
# which writes ~/.zshrc.
set -euo pipefail

# Idempotent: guarded by its marker comment.
if [ -f ~/.zshrc ] && ! grep -q "# gh login check" ~/.zshrc; then
  cat >> ~/.zshrc << 'ZSHEOF'

# gh login check: tools/e2e/fork-pr.sh needs gh signed in as you, not with a Codespace's GITHUB_TOKEN.
# `gh auth token` reads the saved login only, offline, so this costs nothing at each start.
if command -v gh > /dev/null 2>&1 && ! env -u GITHUB_TOKEN -u GH_TOKEN gh auth token -h github.com > /dev/null 2>&1; then
  echo "gh isn't signed in as you (tools/e2e/fork-pr.sh needs it). Once: env -u GITHUB_TOKEN gh auth login -h github.com -p https -w"
fi
ZSHEOF
  echo "✅ gh login check added to ~/.zshrc"
else
  echo "✅ gh login check skipped (not found: ~/.zshrc or marker already present)"
fi
