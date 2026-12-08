"""Fails a releasing PR title that names no app.

The squash-merge title becomes the CHANGELOG.md bullet, and Morphe Manager
offers a patched app an update only when a newer bullet names the app by its
Compatibility name as a whole word. So every title of a type that releases
(feat, fix, perf, bump) must contain one of those names.

Usage: TITLE="<pr title>" python3 .github/scripts/check_pr_title.py
"""
import os
import pathlib
import re
import sys

RELEASING = re.compile(r"^(feat|fix|perf|bump)(\([^)]*\))?!?:", re.IGNORECASE)
COMPAT_NAME = re.compile(r'Compatibility\(\s*name\s*=\s*"([^"]+)"')

title = os.environ["TITLE"]
if not RELEASING.match(title):
    print(f"Not a releasing title, nothing to check: {title}")
    sys.exit(0)

names = sorted({
    name
    for path in pathlib.Path("patches/src/main/kotlin").rglob("Constants.kt")
    for name in COMPAT_NAME.findall(path.read_text(encoding="utf-8"))
})
if not names:
    sys.exit("No Compatibility(name = ...) found in any Constants.kt")

for name in names:
    if re.search(rf"(?<![\w]){re.escape(name)}(?![\w])", title, re.IGNORECASE):
        print(f"Title names {name}.")
        sys.exit(0)

print(
    "::error title=PR title names no app::"
    f"Name the app with its full Compatibility name, one of: {', '.join(names)}. "
    "The title becomes the changelog entry, and Morphe Manager only offers an "
    "update for an app the entry names."
)
sys.exit(1)
