#!/usr/bin/env python3
"""Check that each app in the README has a section with a local PNG icon."""

import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
readme = (root / "README.md").read_text()
section = readme.split("## 🎮 Patched apps", 1)[1].split("\n## ", 1)[0]
apps = re.findall(r"<summary>.*?<b>(.*?)</b>", section)
icons = {name: root / path for path, name in re.findall(
    r'<summary><img src="(\.github/assets/icons/[^"]+\.png)"[^>]*>.*?<b>(.*?)</b>', section
)}
if not apps:
    raise SystemExit("No apps found in the README")
if len(apps) != len(set(apps)) or len(apps) != section.count("<details>"):
    raise SystemExit("Expected one unique app name per expandable section")
if set(icons.values()) != set((root / ".github/assets/icons").glob("*.png")):
    raise SystemExit("README app icons and local PNG files differ")
for app in apps:
    if app not in icons or not icons[app].is_file():
        raise SystemExit(f"Missing README section or icon for {app}")
    if not icons[app].read_bytes().startswith(b"\x89PNG\r\n\x1a\n"):
        raise SystemExit(f"Invalid PNG header for {app}")
print(f"PASS README icons for {len(apps)} apps")
