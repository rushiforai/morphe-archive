"""Record new Slack Android release notes, ignoring stale CDN responses."""
from pathlib import Path
import re
import sys

TRACKED = Path("slack-release.txt")


def version(text):
    return tuple(map(int, text.split(".")))


def latest(html):
    releases = re.findall(
        r"<h2\b[^>]*>\s*Slack\s+([0-9]{2}\.[0-9]{2}\.[0-9]{1,3})\s*</h2>", html
    )
    if not releases:
        raise ValueError("Slack Android release headings were not found")
    return max(releases, key=version)


if __name__ == "__main__":
    found = latest(sys.stdin.read())
    if version(found) > version(TRACKED.read_text().strip()):
        TRACKED.write_text(found + "\n")
        print(f"New release notes for Slack {found}")
    else:
        print(f"No newer release than {TRACKED.read_text().strip()}")
