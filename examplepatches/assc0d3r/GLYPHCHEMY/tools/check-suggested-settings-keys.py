#!/usr/bin/env python3
"""Rejects Suggested Settings preference ids that no longer carry the intended key.

`SuggestedSettings` seeds seven Gboard preferences at Application start. Gboard reads those
preferences by key string, but the runtime can only reach them by resource id, so every seed is
"get the string at 0x7f14xxxx, write it if unset". Ids are positional: nothing in a hex constant
says which key it names, and a build that renumbers a string resource turns the seed into a write
to a key Gboard never reads. That is invisible at runtime, so it has to fail here.

Two comparisons, because either side can drift on its own:

  * `SuggestedSettings.java` must declare exactly the ids listed in `suggested-settings-keys.tsv`,
    so adding, dropping or retyping a constant without updating the table fails;
  * each listed id must still resolve to its expected string in the target APK, read from the
    APK's `resources.arsc` (which keeps the values even when entry names are obfuscated), so a
    build shift that moves a key fails.

Usage:

    python tools/check-suggested-settings-keys.py
    python tools/check-suggested-settings-keys.py --apk dist/<build>.apk

Without `--apk`, the target is `build/gboard-target.apk` (where CI downloads it) or the newest
`dist/*18.8.1*.apk`. When no target APK is available the run still checks the table against the
Java source and says that the APK half was skipped: the APK cannot live in the repository, and
builds that do not have it must not fail for it. Exit status is 0 when everything checked out (or
the APK half was skipped), 1 on a mismatch, 2 when the APK could not be read.
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from map_resource_ids import ArscError, read_resource_table

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_SPEC = ROOT / "tools" / "suggested-settings-keys.tsv"
DEFAULT_JAVA = (
    ROOT
    / "extension/extensions/extension/src/main/java/dev/jason/gboardpatches/extension/prefs"
    / "SuggestedSettings.java"
)
TARGET_VERSION = "18.8.1"

# `private static final int ENABLE_FLICK_SYMBOLS = 0x7f140942;`
JAVA_CONSTANT = re.compile(
    r"private\s+static\s+final\s+int\s+([A-Z0-9_]+)\s*=\s*(0x[0-9a-fA-F]{8})\s*;"
)


class SpecError(Exception):
    """The checked-in key table cannot be read."""


def read_spec(path: Path) -> list[tuple[int, str]]:
    """Reads `<id> <key>` lines, rejecting duplicates and malformed ids."""
    entries: list[tuple[int, str]] = []
    seen: dict[int, str] = {}
    for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        content = line.split("#", 1)[0].strip()
        if not content:
            continue
        fields = content.split()
        if len(fields) != 2:
            raise SpecError(f"{path}:{number}: expected '<id> <key>', found {content!r}")
        try:
            resource_id = int(fields[0], 16)
        except ValueError as error:
            raise SpecError(f"{path}:{number}: {fields[0]!r} is not a hex id") from error
        key = fields[1]
        if resource_id in seen:
            raise SpecError(f"{path}:{number}: 0x{resource_id:08x} is listed twice")
        seen[resource_id] = key
        entries.append((resource_id, key))
    if not entries:
        raise SpecError(f"{path}: no entries")
    return entries


def read_java_ids(path: Path) -> dict[int, str]:
    """Maps each id in the Java source to the constant that declares it."""
    ids: dict[int, str] = {}
    for match in JAVA_CONSTANT.finditer(path.read_text(encoding="utf-8")):
        constant, literal = match.groups()
        resource_id = int(literal, 16)
        ids.setdefault(resource_id, constant)
    if not ids:
        raise SpecError(f"{path}: no 'private static final int NAME = 0x...' constants found")
    return ids


def find_apk(explicit: Path | None) -> Path | None:
    """The APK to check against: the one asked for, the CI download, or the newest 18.8.1 build."""
    if explicit is not None:
        return explicit
    downloaded = ROOT / "build" / "gboard-target.apk"
    if downloaded.is_file():
        return downloaded
    # A derived build keeps the base's ids, but a patch that adds or renumbers resources could not,
    # so prefer the stock download and only fall back to whatever 18.8.1 build is here.
    for pattern in (
        f"dist/com.google.android.inputmethod.latin_*{TARGET_VERSION}*.apk",
        f"dist/*{TARGET_VERSION}*.apk",
    ):
        candidates = sorted(ROOT.glob(pattern), key=lambda path: path.stat().st_mtime)
        if candidates:
            return candidates[-1]
    return None


def check_source(spec: list[tuple[int, str]], java: Path) -> list[str]:
    """Compares the table with the ids the runtime actually uses."""
    problems: list[str] = []
    declared = read_java_ids(java)
    expected = {resource_id: key for resource_id, key in spec}
    for resource_id in sorted(set(expected) - set(declared)):
        problems.append(
            f"0x{resource_id:08x} ({expected[resource_id]}) is in {DEFAULT_SPEC.name} "
            f"but not in {java.name}"
        )
    for resource_id in sorted(set(declared) - set(expected)):
        problems.append(
            f"0x{resource_id:08x} ({declared[resource_id]}) is in {java.name} "
            f"but not in {DEFAULT_SPEC.name}"
        )
    return problems


def check_apk(spec: list[tuple[int, str]], apk: Path) -> list[str]:
    """Compares each id's string value in the build with the table."""
    problems: list[str] = []
    table = read_resource_table(apk)
    for resource_id, expected in spec:
        actual = table.strings.get(resource_id)
        if actual is None:
            kind = table.names.get(resource_id)
            if kind is None:
                problems.append(
                    f"0x{resource_id:08x} ({expected}) is not in {apk.name}: "
                    f"the build renumbered it, so the seed would write an unused key"
                )
            else:
                problems.append(
                    f"0x{resource_id:08x} ({expected}) is a {kind[0]}/{kind[1]} in {apk.name}, "
                    f"not the string {expected!r}"
                )
        elif actual != expected:
            problems.append(
                f"0x{resource_id:08x} is {actual!r} in {apk.name}, not the expected {expected!r}"
            )
    return problems


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Verify the Suggested Settings preference-key ids against the target APK.",
    )
    parser.add_argument("--apk", type=Path, help="target Gboard APK to read resources.arsc from")
    parser.add_argument("--spec", type=Path, default=DEFAULT_SPEC, help="key table to verify")
    parser.add_argument("--java", type=Path, default=DEFAULT_JAVA, help="runtime source to compare")
    args = parser.parse_args(argv)

    try:
        spec = read_spec(args.spec)
        problems = check_source(spec, args.java)
    except (SpecError, OSError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    if problems:
        print("error: the Suggested Settings key table and the runtime disagree:", file=sys.stderr)
        for problem in problems:
            print(f"  {problem}", file=sys.stderr)
        return 1

    apk = find_apk(args.apk)
    if apk is None:
        print(
            f"warning: no target APK found, so the {len(spec)} Suggested Settings ids were "
            f"checked against the runtime only (set --apk or place a {TARGET_VERSION} build in "
            "dist/ to check their values).",
            file=sys.stderr,
        )
        return 0
    if not apk.is_file():
        print(f"error: {apk} does not exist", file=sys.stderr)
        return 2

    try:
        problems = check_apk(spec, apk)
    except (ArscError, OSError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 2
    if problems:
        print(
            f"error: {len(problems)} Suggested Settings id(s) no longer name the expected key "
            f"in {apk.name}:",
            file=sys.stderr,
        )
        for problem in problems:
            print(f"  {problem}", file=sys.stderr)
        print(
            "error: re-derive the ids from the build and update tools/suggested-settings-keys.tsv "
            "and SuggestedSettings.java together.",
            file=sys.stderr,
        )
        return 1

    print(f"ok: {len(spec)} Suggested Settings keys resolve in {apk.name}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
