#!/usr/bin/env python3
"""Check that each app in the README table has a section with a local PNG icon."""

import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
readme = (root / "README.md").read_text()
table = readme.split("| App | Package | Tested version | Input |", 1)[1].split("\n\n", 1)[0]
apps = re.findall(r"^\| \[?\*\*(.+?)\*\*", table, re.MULTILINE)
icons = {name: root / path for path, name in re.findall(
    r'<summary><img src="(\.github/assets/icons/[^"]+\.png)"[^>]*>.*?<b>(.*?)</b>', readme
)}
if not apps:
    raise SystemExit("No apps found in the README table")
for app in apps:
    if app not in icons or not icons[app].is_file():
        raise SystemExit(f"Missing README section or icon for {app}")
    if not icons[app].read_bytes().startswith(b"\x89PNG\r\n\x1a\n"):
        raise SystemExit(f"Invalid PNG header for {app}")
print(f"PASS README icons for {len(apps)} apps")
