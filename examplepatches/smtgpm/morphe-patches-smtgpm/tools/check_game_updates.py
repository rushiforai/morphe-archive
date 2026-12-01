#!/usr/bin/env python3
"""Check whether a newer version of each patched game has been published.

The games and their last tested versions are read from the patches themselves
(patches/src/main/kotlin/**/shared/Constants.kt: PACKAGE_NAME, VERSION and the
Compatibility name). For each one the script looks up the latest published version:

- Google Play store page: version (not shown for every app) and "Updated on" date.
- APKPure: version and version code, used when Google Play shows no version.

If a phone is connected over adb (or ANDROID_SERIAL is set), the installed
version is shown too.

Usage: python3 tools/check_game_updates.py [--no-adb]
Exit code: 0 = everything up to date, 1 = an update was found, 2 = a lookup failed.
Only the standard library is used.
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import urllib.error
import urllib.request
from dataclasses import dataclass
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
CONSTANTS_GLOB = "patches/src/main/kotlin/**/shared/Constants.kt"
USER_AGENT = "Mozilla/5.0 (X11; Linux x86_64; rv:140.0) Gecko/20100101 Firefox/140.0"
TIMEOUT = 20


@dataclass
class Game:
    name: str
    package: str
    tested: str


@dataclass
class Lookup:
    version: str | None = None
    detail: str = ""
    error: str | None = None


def find_games() -> list[Game]:
    games = []
    for path in sorted(REPO.glob(CONSTANTS_GLOB)):
        text = path.read_text(encoding="utf-8")
        package = re.search(r'PACKAGE_NAME\s*=\s*"([^"]+)"', text)
        version = re.search(r'\bVERSION\s*=\s*"([^"]+)"', text)
        name = re.search(r'Compatibility\(\s*name\s*=\s*"([^"]+)"', text)
        if package and version:
            games.append(Game(
                name=name.group(1) if name else package.group(1),
                package=package.group(1),
                tested=version.group(1),
            ))
    return games


def fetch(url: str) -> str:
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(request, timeout=TIMEOUT) as response:
        return response.read().decode("utf-8", errors="replace")


def google_play(package: str) -> Lookup:
    url = f"https://play.google.com/store/apps/details?id={package}&hl=en&gl=US"
    try:
        html = fetch(url)
    except (urllib.error.URLError, TimeoutError) as e:
        return Lookup(error=f"Google Play: {e}")
    # Version block: [[["2.12.9"]],[[[36]],[[[24,"7.0"]]]]] (version, target SDK, min SDK).
    version = re.search(r'\[\[\["([^"\]]+)"\]\],\[\[\[\d+\]\]', html)
    # "Updated on" block: [["Oct 2, 2026",[1790944496,...
    updated = re.search(r'\[\["([A-Z][a-z]{2} \d{1,2}, \d{4})",\[\d{9,}', html)
    if not version and not updated:
        return Lookup(error="Google Play: page format not recognised")
    return Lookup(
        version=version.group(1) if version else None,
        detail=f"updated {updated.group(1)}" if updated else "",
    )


def apkpure(package: str) -> Lookup:
    # APKPure redirects any slug to the app's page.
    try:
        html = fetch(f"https://apkpure.com/x/{package}")
    except urllib.error.HTTPError as e:
        return Lookup(error=f"APKPure: HTTP {e.code}" + (" (not listed)" if e.code in (404, 410) else ""))
    except (urllib.error.URLError, TimeoutError) as e:
        return Lookup(error=f"APKPure: {e}")
    for tag in re.findall(r"<a [^>]*dt-main-download-btn[^>]*>", html):
        if f'data-dt-package_name="{package}"' not in tag:
            continue
        version = re.search(r'data-dt-version="([^"]+)"', tag)
        code = re.search(r'data-dt-version_code="([^"]+)"', tag)
        if version:
            return Lookup(version=version.group(1), detail=f"code {code.group(1)}" if code else "")
    return Lookup(error="APKPure: version not found on page")


def installed_version(package: str) -> str | None:
    if not shutil.which("adb"):
        return None
    try:
        out = subprocess.run(
            ["adb", "shell", "dumpsys", "package", package],
            capture_output=True, text=True, timeout=15,
        )
    except subprocess.TimeoutExpired:
        return None
    if out.returncode != 0:
        return None
    match = re.search(r"versionName=(\S+)", out.stdout)
    return match.group(1) if match else None


def adb_device() -> bool:
    if not shutil.which("adb"):
        return False
    out = subprocess.run(["adb", "devices"], capture_output=True, text=True)
    devices = [line for line in out.stdout.splitlines()[1:] if line.endswith("\tdevice")]
    return len(devices) == 1 or (len(devices) > 1 and "ANDROID_SERIAL" in os.environ)


def version_key(version: str) -> tuple:
    return tuple(int(part) if part.isdigit() else part for part in re.split(r"[.\-]", version))


def newer(candidate: str, reference: str) -> bool:
    try:
        return version_key(candidate) > version_key(reference)
    except TypeError:
        return candidate != reference


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--no-adb", action="store_true", help="do not query a connected phone")
    args = parser.parse_args()

    games = find_games()
    if not games:
        print("No games found (looked for " + CONSTANTS_GLOB + ")", file=sys.stderr)
        return 2
    use_adb = not args.no_adb and adb_device()

    found_update = lookup_failed = False
    for game in games:
        print(f"\n{game.name}  ({game.package})")
        print(f"  tested in patches : {game.tested}")

        latest = None
        failures = 0
        for source, lookup in (("Google Play", google_play(game.package)), ("APKPure", apkpure(game.package))):
            if lookup.error:
                print(f"  {source:<18}: -  ({lookup.error.split(': ', 1)[-1]})")
                failures += 1
                continue
            shown = lookup.version or "version not shown"
            print(f"  {source:<18}: {shown}" + (f"  ({lookup.detail})" if lookup.detail else ""))
            if lookup.version and (latest is None or newer(lookup.version, latest)):
                latest = lookup.version

        if use_adb:
            phone = installed_version(game.package)
            print(f"  installed on phone: {phone or 'not installed'}")
        else:
            phone = None

        if latest is None:
            print("  => could not find the latest version")
            lookup_failed = True
        elif newer(latest, game.tested):
            print(f"  => NEW VERSION {latest} (patches tested on {game.tested})")
            found_update = True
        elif phone and newer(latest, phone):
            print(f"  => phone has {phone}, {latest} is published and supported: re-patch")
            found_update = True
        else:
            print("  => up to date")
        if failures == 2:
            lookup_failed = True
    return 2 if lookup_failed else 1 if found_update else 0


if __name__ == "__main__":
    sys.exit(main())
