#!/usr/bin/env python3
"""Prints the name of every patch whose Gboard compatibility lists one target build.

`tools/check-18-8-3-targets.sh` needs the published patches that claim a specific 18.8.3 upload,
so it can apply exactly those to the matching APK. Reading them from `patches-list.json` keeps
the selection in step with the catalogue instead of a hand-kept list that drifts.

Usage:

    python tools/patches-for-target.py patches-list.json 18.8.3.1022711984-release-arm64-v8a

Exit status is 0 when at least one patch matches, 1 when none does, 2 on a usage error.
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

GBOARD_PACKAGE = "com.google.android.inputmethod.latin"


def main(argv: list[str]) -> int:
    if len(argv) != 3:
        print("usage: patches-for-target.py <patches-list.json> <target version>", file=sys.stderr)
        return 2
    manifest = Path(argv[1])
    target = argv[2]
    try:
        patches = json.loads(manifest.read_text(encoding="utf-8"))["patches"]
    except (OSError, KeyError, json.JSONDecodeError) as error:
        print(f"error: cannot read {manifest}: {error}", file=sys.stderr)
        return 2

    names = [
        patch["name"]
        for patch in patches
        if target in patch.get("compatiblePackages", {}).get(GBOARD_PACKAGE, [])
    ]
    if not names:
        print(f"error: no patch in {manifest} lists {target}", file=sys.stderr)
        return 1
    print("\n".join(sorted(names)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
