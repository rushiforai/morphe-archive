#!/usr/bin/env python3
"""Static guardrails for security-sensitive GitHub Actions changes.

No external dependencies or network access are required. Does not publish,
sign or modify releases. Keep this check alongside the workflow revisions.
"""
from __future__ import annotations

import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[2]
WORKFLOWS = ROOT / ".github" / "workflows"
USES = re.compile(r"^[ \t]*(?:-[ \t]*)?uses:[ \t]*(\S+)", flags=re.MULTILINE)
FULL_PIN = re.compile(r"^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+(?:/[A-Za-z0-9_.-]+)*@[a-f0-9]{40}$")
TAG_COMMENT = re.compile(r"#\s*v\d+(?:\.\d+)*\s*$")
workflows = {}
refs = 0

for path in sorted(WORKFLOWS.glob("*.yml")):
    text = path.read_text(encoding="utf-8")
    workflows[path.name] = text
    for match in USES.finditer(text):
        action = match.group(1)
        line = text[match.start():text.find("\n", match.start()) if "\n" in text[match.start():] else len(text)]
        assert FULL_PIN.fullmatch(action), (
            f"{path.name}: action must use an immutable full-length commit SHA: {action}"
        )
        assert TAG_COMMENT.search(line), f"{path.name}: pinned action needs an audited version comment"
        refs += 1
    assert "pull_request_target:" not in text, f"{path.name}: privileged PR target trigger needs manual review"

assert refs >= 12, "Action references unexpectedly disappeared"
# The official generated lockfile must cover every direct action reference and
# its transitive provenance; the authoritative network check runs in CI via
# `gh actions-lock --verify`.
lock = (WORKFLOWS / "actions.lock").read_text(encoding="utf-8")
assert "version: 'v0.0.3'" in lock
assert "workflows:" in lock and "dependencies:" in lock
for name, source in workflows.items():
    assert f"'.github/workflows/{name}':" in lock, f"Workflow not onboarded: {name}"
    for match in USES.finditer(source):
        # action directories (e.g. github/codeql-action/init) share the
        # repository-level immutable commit recorded by gh actions-lock.
        action = match.group(1)
        owner_repo_path, commit = action.rsplit("@", 1)
        repository = "/".join(owner_repo_path.split("/")[:2])
        assert "'" + repository + "@" + commit + "'" in lock, f"Action missing from lockfile: {action}"
assert "actions/attest@" in lock, "Missing locked transitive attestation dependency"

private = workflows["private-build.yml"]
main = workflows["verify-main.yml"]
release = workflows["release.yml"]
sync = workflows["sync-release-notes.yml"]
# Keep private bytes runner-local. The retired migration artifact contained npm
# metadata only; ordinary npm-ci + dry-run now test that *current* lock directly.
def private_transfer_policy(workflow):
    # Check the inputs on the same step, not an unrelated read-only step.
    steps=re.split(r"(?m)^      - ",workflow)
    for step in steps[1:]:
        selected=re.search(r"(?m)^\s*uses:[ \t]*([^@\s]+)@",step)
        if not selected: continue
        action=selected[1]
        def allowed(key,value):
            return re.findall(r"(?m)^          "+re.escape(key)+r":[ \t]*(\S+)[ \t]*$",step)==[value]
        if action.startswith(('actions/upload-artifact','actions/cache')):
            raise ValueError('Private build must not upload APK/MPP/DEX or derived caches')
        if action=='gradle/actions/setup-gradle' and not (
            allowed('cache-read-only','true') or allowed('cache-disabled','true')
        ):
            raise ValueError('Private Gradle builds must not save local build products')
        if action=='actions/setup-java' and re.search(r'(?m)^          cache:',step):
            raise ValueError('No implicit Java build cache in private workflows')
        if action=='actions/setup-node' and (not allowed('package-manager-cache','false') or re.search(r'(?m)^          cache:',step)):
            raise ValueError('Disable automatic package-manager caching in the private workflow')

private_transfer_policy(private)
for unsafe in (
    'uses: actions/upload-artifact@bad',
    'uses: actions/cache/save@bad',
    'uses: gradle/actions/setup-gradle@bad\n        with:\n          cache-read-only: false',
    'uses: actions/setup-java@bad\n        with:\n          cache: gradle',
    'uses: actions/setup-node@bad',
    'uses: actions/setup-node@bad\n        with:\n          package-manager-cache: false\n          cache: npm',
):
    try: private_transfer_policy('steps:\n      - '+unsafe+'\n')
    except ValueError: pass
    else: raise AssertionError('Unsupported private cache/upload must be rejected')
assert "persist-credentials: false" in private
assert main.count("persist-credentials: false") >= 2
assert "permissions:\n  contents: read" in private
assert "permissions:\n  contents: read" in main
assert "workflow_dispatch:" in release
assert "inputs.release_confirmation == 'APPROVE'" in release
assert "    branches: [main]" not in release.split("jobs:")[0]  # never auto-release on push
assert "    push:" not in release.split("jobs:")[0]
assert "issues: write" not in release
assert "Fast-forward dev after a published stable release" in release
assert "git merge-base --is-ancestor origin/dev origin/main" in release
assert "git push origin HEAD:refs/heads/dev" in release
assert "git push --force" not in release
assert "gh release upload" not in release, "GitHub generates source archives automatically; do not upload duplicates"
assert "git archive --format=" not in release, "Avoid redundant custom release source archives"
assert "inputs.confirmation == 'UPDATE'" in sync
assert "persist-credentials: false" in sync
config = json.loads((ROOT / ".releaserc").read_text(encoding="utf-8"))
plugins = [p[0] if isinstance(p, list) else p for p in config["plugins"]]
assert "@cleyrop-org/semantic-release-backmerge" not in plugins
assert "@semantic-release/github" in plugins
gh = config["plugins"][plugins.index("@semantic-release/github")][1]
assert gh.get("successCommentCondition") is False
assert gh.get("failCommentCondition") is False
assert gh.get("releasedLabels") is False

print(
    f"PASS: immutable SHA-pinned actions ({refs}), minimum read-only CI tokens, "
    "explicit release approval, separate non-destructive dev sync, no issue mutation"
)
