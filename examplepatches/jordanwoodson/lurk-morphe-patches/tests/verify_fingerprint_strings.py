#!/usr/bin/env python3
"""Fail on a fingerprint string that isn't a whole string of the app it targets.

Morphe Patcher 2.0 compares the raw strings of `strings = listOf(...)` with equals instead of contains
whenever a bundle built for 2.0 is in the same run (Morphe Manager 2.x with Morphe Patches selected), so a
fingerprint written against a prefix ("PlayerOverlayOptions(isInfoOptionVisible=" for a longer label)
matches under Morphe Desktop and fails on those phones. This reads each app's `strings = listOf(...)`
blocks under patches/src and checks every literal (or literals joined with +) against the dex strings of
the app, for each version in the app's shared/Constants.kt. Entries with templates are left out.

    python3 tests/verify_fingerprint_strings.py [app ...]
    python3 tests/verify_fingerprint_strings.py --update [app ...]
    python3 tests/verify_fingerprint_strings.py --version <version> <app>

The dex strings come from the stored APK (apks/<app>/<version>/). Where that isn't stored, as in CI, the
strings are checked against tests/<app>/fingerprint-strings.json instead: the strings that were whole dex
strings of each target version when someone who had the APK last ran --update. A string that isn't in
that list fails, so a new or changed fingerprint string needs --update on a machine with the APK, which
is where it was written. With the APK stored, a list that lacks a string fails too (CI would), and
--update rewrites the lists of the apps whose every string checks out.

A target version with neither an APK nor a list can't be checked: it is reported as SKIPPED and doesn't
fail. When nothing at all could be checked the script says so and exits 77, which bin/test-host reports
as a skipped check instead of a passed one.

--version checks one app's strings against the stored APK of another version than the target (bin/bump
does, for the version it tries) and doesn't touch the list.
"""
from __future__ import annotations

import argparse
import io
import json
import re
import subprocess
import sys
import zipfile
from pathlib import Path

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "bin/lib"))
import apk  # noqa: E402

PATCHES = ROOT / "patches/src/main/kotlin/io/github/jordanwoodson/patches"
LITERAL = re.compile(r'"((?:[^"\\]|\\.)*)"')
JOINED = re.compile(r'"(?:[^"\\]|\\.)*"(?:\s*\+\s*"(?:[^"\\]|\\.)*")*')
TEMPLATE = re.compile(r"(?<!\\)\$[{A-Za-z_]")
ESCAPES = {"t": "\t", "b": "\b", "n": "\n", "r": "\r", "'": "'", '"': '"', "\\": "\\", "$": "$"}
SKIPPED = 77  # the exit status for "nothing was checked", as automake's test harness uses it


def unescape(raw: str) -> str:
    return re.sub(r"\\(u[0-9a-fA-F]{4}|.)",
                  lambda m: chr(int(m.group(1)[1:], 16)) if len(m.group(1)) == 5 else ESCAPES[m.group(1)], raw)


def elements(text: str, start: int) -> list[tuple[int, str]]:
    """The top-level arguments of the call whose parenthesis opens just before [start], as (offset, text)."""
    found, depth, begin, i = [], 0, start, start
    while i < len(text):
        c = text[i]
        if text.startswith("//", i):
            i = text.find("\n", i)
            continue
        if c == '"':
            i += 1
            while text[i] != '"':
                i += 2 if text[i] == "\\" else 1
        elif c in "([{":
            depth += 1
        elif c in ")]}" and depth:
            depth -= 1
        elif c == ")" or (c == "," and not depth):
            found.append((begin, text[begin:i]))
            if c == ")":
                return found
            begin = i + 1
        i += 1
    return found


def fingerprint_strings(path: Path) -> list[tuple[int, str]]:
    """(line, value) for each literal entry of the file's `strings = listOf(...)` blocks."""
    text, found = path.read_text(encoding="utf-8"), []
    for block in re.finditer(r"\bstrings\s*=\s*listOf\(", text):
        for offset, element in elements(text, block.end()):
            element = element.strip()
            if not JOINED.fullmatch(element):
                continue
            parts = LITERAL.findall(element)
            if any(TEMPLATE.search(part) for part in parts):
                continue
            found.append((text.count("\n", 0, offset) + 1, unescape("".join(parts))))
    return found


def targets(app: str) -> list[str]:
    return re.findall(r'AppTarget\(version = "([^"]+)"', (PATCHES / app / "shared/Constants.kt").read_text(encoding="utf-8"))


def apks_dir() -> Path:
    """apks/ of this checkout, or of the main checkout from a git worktree (as bin/lib/common.sh does)."""
    if (ROOT / "apks").is_dir():
        return ROOT / "apks"
    common = subprocess.run(["git", "-C", str(ROOT), "rev-parse", "--path-format=absolute", "--git-common-dir"],
                            capture_output=True, text=True).stdout.strip()
    return Path(common).parent / "apks" if common else ROOT / "apks"


def stored(app: str, version: str) -> Path | None:
    files = sorted(p for p in (apks_dir() / app / version).glob("*") if p.suffix in (".apk", ".apkm", ".apks", ".xapk"))
    return files[0] if files else None


def dex_strings(path: Path) -> set[str]:
    strings = set()
    for _, data in apk.all_apks(str(path)):
        with zipfile.ZipFile(io.BytesIO(data)) as zf:
            for entry in zf.namelist():
                if re.fullmatch(r"classes\d*\.dex", entry):
                    strings.update(s.decode("utf-8", "replace") for s in apk.dex_strings(zf.read(entry)))
    return strings


def list_path(app: str) -> Path:
    return ROOT / "tests" / app / "fingerprint-strings.json"


def read_list(path: Path) -> dict[str, set[str]]:
    """{version: strings verified as whole dex strings of it}; empty when the app has no list yet."""
    if not path.is_file():
        return {}
    return {version: set(strings) for version, strings in json.loads(path.read_text(encoding="utf-8"))["versions"].items()}


def write_list(path: Path, verified: dict[str, set[str]]) -> None:
    note = ("Fingerprint strings that are whole dex strings of each target version. Written by "
            "tests/verify_fingerprint_strings.py --update, which reads the stored APK: don't edit by hand.")
    data = {"note": note, "versions": {version: sorted(strings) for version, strings in sorted(verified.items())}}
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def entries(app: str) -> list[tuple[str, int, str]]:
    return [(path.relative_to(ROOT).as_posix(), line, value)
            for path in sorted((PATCHES / app).rglob("*.kt")) for line, value in fingerprint_strings(path)]


class Report:
    def __init__(self):
        self.failing = self.stale = 0
        self.by_apk, self.by_list, self.skipped = [], [], []

    def against_apk(self, app, version, found, pool):
        """Checks [found] against a version's dex strings; returns the strings that are whole ones."""
        self.by_apk.append(f"{app} {version}")
        whole = set()
        for path, line, value in found:
            if value in pool:
                whole.add(value)
                continue
            self.failing += 1
            within = sum(1 for s in pool if value in s)
            how = f"only part of {within} string{'s' if within != 1 else ''}" if within else "in no string"
            print(f"  {app} {version}: {path}:{line}: {value!r} is {how}")
        return whole

    def against_list(self, app, version, found, listed, have_apk):
        """Reports the strings the committed list lacks: unverified without the APK, a stale list with it."""
        missing = [(path, line, value) for path, line, value in found if value not in listed]
        if not have_apk:
            self.by_list.append(f"{app} {version}")
            self.failing += len(missing)
        else:
            self.stale += len(missing)
        for path, line, value in missing:
            why = "is new to" if have_apk else "isn't in"
            print(f"  {app} {version}: {path}:{line}: {value!r} {why} tests/{app}/fingerprint-strings.json")


def check(apps: list[str], update: bool, report: Report) -> None:
    for app in apps:
        found = entries(app)
        listed = read_list(list_path(app))
        verified, complete = {}, True
        for version in targets(app):
            file = stored(app, version)
            if file is not None:
                before = report.failing
                whole = report.against_apk(app, version, found, dex_strings(file))
                complete = complete and report.failing == before
                verified[version] = whole
                if not update and listed:
                    # CI only has the list: it has to hold every string this run could verify.
                    report.against_list(app, version, [e for e in found if e[2] in whole], listed.get(version, set()), True)
            elif version in listed:
                report.against_list(app, version, found, listed[version], False)
                verified[version] = listed[version]
                complete = False  # nothing new can be written for a version without its APK
            elif listed:
                # The app has a list, for other versions: the target moved and the list didn't.
                report.failing += 1
                print(f"  {app} {version}: tests/{app}/fingerprint-strings.json is for {', '.join(sorted(listed))}, and "
                      f"apks/{app}/{version} isn't stored: run --update where it is")
            else:
                report.skipped.append(f"{app} {version}")
                print(f"SKIPPED {app} {version}: not stored in apks/ and no tests/{app}/fingerprint-strings.json, "
                      f"so its {len(found)} fingerprint strings weren't checked")
        if update:
            if complete and verified:
                write_list(list_path(app), verified)
                print(f"wrote tests/{app}/fingerprint-strings.json ({', '.join(f'{v}: {len(s)} strings' for v, s in sorted(verified.items()))})")
            else:
                print(f"tests/{app}/fingerprint-strings.json not written: every target version's APK has to be "
                      "stored and every string a whole one")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("apps", nargs="*", help="default: every app")
    parser.add_argument("--update", action="store_true", help="rewrite tests/<app>/fingerprint-strings.json from the stored APKs")
    parser.add_argument("--version", help="check one app against this stored version instead of its target")
    args = parser.parse_args()
    apps = args.apps or sorted(p.parent.parent.name for p in PATCHES.glob("*/shared/Constants.kt"))
    report = Report()
    if args.version:
        if len(apps) != 1 or args.update:
            parser.error("--version takes exactly one app and no --update")
        file = stored(apps[0], args.version)
        if file is None:
            print(f"FAIL: apks/{apps[0]}/{args.version} isn't stored")
            return 1
        report.against_apk(apps[0], args.version, entries(apps[0]), dex_strings(file))
    else:
        check(apps, args.update, report)

    if report.failing:
        print(f"FAIL: {report.failing} fingerprint strings aren't whole strings of the app, or couldn't be "
              "verified as such (Morphe Patcher 2.0 compares them exactly): give the whole string, and run "
              "tests/verify_fingerprint_strings.py --update with the app's APK stored")
        return 1
    if report.stale:
        print(f"FAIL: {report.stale} fingerprint strings are whole strings of the app but aren't in the committed "
              "lists yet, which is all CI has: run python3 tests/verify_fingerprint_strings.py --update and commit")
        return 1
    how = [f"{len(names)} {what} ({', '.join(names)})" for names, what in
           ((report.by_apk, "against the stored APK"), (report.by_list, "against the committed list")) if names]
    skipped = f"; NOT checked: {', '.join(report.skipped)}" if report.skipped else ""
    if not how:
        print(f"SKIPPED: no fingerprint string was checked{skipped}")
        return SKIPPED
    print(f"PASS: every fingerprint string is a whole string of its app: {' and '.join(how)}{skipped}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
