#!/usr/bin/env python3
"""Carry a z=9 patch release into the next minor version.

semantic-release's commit rules request a patch for feat/fix/bump/perf, which
would turn 1.13.9 into 1.13.10. When the latest release tag ends in .9, this
script rewrites the runner's .releaserc so those rules request minor instead,
producing 1.14.0.

The rewritten .releaserc is deliberately not part of @semantic-release/git's
assets, so the change only affects the current workflow run and is never
committed.
"""

from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

TAG_RE = re.compile(r"^v?(\d+)\.(\d+)\.(\d+)$")
PATCH_RULE_RE = re.compile(r'"release":\s*"patch"')


def latest_tag() -> str:
    """Return the highest stable semver tag reachable from HEAD."""
    try:
        output = subprocess.check_output(
            ["git", "tag", "--merged", "HEAD", "--sort=-v:refname"],
            text=True,
            stderr=subprocess.DEVNULL,
        )
    except (OSError, subprocess.CalledProcessError):
        return ""
    for line in output.splitlines():
        tag = line.strip()
        if TAG_RE.match(tag):
            return tag
    return ""


def main() -> int:
    tag = sys.argv[1] if len(sys.argv) > 1 else latest_tag()
    match = TAG_RE.match(tag)
    if match is None:
        print(f"No semver release tag found ({tag!r}); leaving release rules unchanged.")
        return 0

    patch = int(match.group(3))
    if patch < 9:
        print(f"Latest tag {tag} has z={patch}; patch releases stay patches.")
        return 0

    path = Path(".releaserc")
    try:
        text = path.read_text(encoding="utf-8")
    except OSError as exc:
        print(f"Could not read {path}: {exc}")
        return 1

    updated, replacements = PATCH_RULE_RE.subn('"release": "minor"', text)
    if replacements == 0:
        print(f"Latest tag {tag} has z={patch}, but no patch rules were found in {path}.")
        return 0

    path.write_text(updated, encoding="utf-8")
    print(
        f"Latest tag {tag} has z={patch}; rewrote {replacements} patch rule(s) "
        "to minor for this run."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
