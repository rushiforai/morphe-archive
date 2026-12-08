"""Compare the Play Store version of Pokecardex with the patched versions.

Prints the Play Store version and whether it is missing from the AppTarget
versions in Constants.kt. Writes both to $GITHUB_OUTPUT when it is set.
Exits with an error when the Play Store page no longer shows exactly one
version, so a change in the page format fails the workflow instead of
passing silently.
"""

import os
import re
import sys
import urllib.request

PACKAGE = "com.application.pokecardex"
PLAY_URL = f"https://play.google.com/store/apps/details?id={PACKAGE}&hl=en&gl=US"
CONSTANTS = "patches/src/main/kotlin/app/morphe/patches/pokecardex/shared/Constants.kt"

# The details page embeds the current version as [[["8.20.2"]]
PLAY_VERSION = re.compile(r'\[\[\["(\d+(?:\.\d+)+)"\]\]')
TARGET_VERSION = re.compile(r'AppTarget\(\s*version\s*=\s*"([^"]+)"')


def play_version() -> str:
    request = urllib.request.Request(PLAY_URL, headers={"User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(request, timeout=30) as response:
        html = response.read().decode("utf-8")
    versions = set(PLAY_VERSION.findall(html))
    if len(versions) != 1:
        sys.exit(f"Expected one version on the Play Store page, found: {sorted(versions)}")
    return versions.pop()


def patched_versions() -> list[str]:
    with open(CONSTANTS, encoding="utf-8") as file:
        versions = TARGET_VERSION.findall(file.read())
    if not versions:
        sys.exit(f"No AppTarget versions found in {CONSTANTS}")
    return versions


def main() -> None:
    version = play_version()
    targets = patched_versions()
    is_new = version not in targets
    print(f"Play Store: {version}, patched: {', '.join(targets)}, new: {is_new}")

    output = os.environ.get("GITHUB_OUTPUT")
    if output:
        with open(output, "a", encoding="utf-8") as file:
            file.write(f"version={version}\n")
            file.write(f"new={'true' if is_new else 'false'}\n")


if __name__ == "__main__":
    main()
