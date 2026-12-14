#!/usr/bin/env python3
"""Fails when a settings-text key has no reference from the extension sources or resources.

`src/main/settings-text/values/gboard_settings_strings.xml` is the English authority for every
settings label the extension shows. A key that nothing reads still compiles, still ships in the
resource table and still gets translated by hand in up to nineteen locale files, so it rots
quietly: the screens that used it were rewritten, and the text stayed behind. That happened
before (six rewritten screens left 190 keys on their own), and the only reason those keys stayed
gone was a manual audit. This check makes the next dead key a red build instead of a slow
accumulation.

A key counts as used when the extension module names it as a resource:

    R.string.gboard_patches_example_title
    R.plurals.gboard_patches_search_results
    @string/gboard_patches_example_title      (a resource XML file)
    @plurals/gboard_patches_search_results

Every key from the authority must appear as one of these; the check names the ones that do not.
Only the extension module is scanned: `gintype` keeps its own settings-text authority and its own
`R` class, so its keys are not this file's keys.

Usage:

    python tools/check-settings-text-references.py

Exit status is 0 when every key is referenced, 1 when at least one is not, and 2 when the
authority or the sources cannot be read.
"""

from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

EXTENSION_MAIN = ROOT / "extension/extensions/extension/src/main"
AUTHORITY = EXTENSION_MAIN / "settings-text/values/gboard_settings_strings.xml"

# The reference forms that reach a generated string resource. A quoted literal does not count:
# the settings-text names are resource names, and no source resolves one by string.
REFERENCE = re.compile(
    r"\bR\.(?:string|plurals)\.([A-Za-z_][A-Za-z0-9_]*)"
    r"|@(?:string|plurals)/([A-Za-z_][A-Za-z0-9_]*)"
)

# Where a reference can live: the Java sources and the resource XML files of the module. The
# settings-text tree is the definition, not a reference, so it is not scanned.
SCAN_DIRS = ("java", "res")


class CheckError(Exception):
    """The authority or the sources cannot be read."""


def relative(path: Path) -> str:
    return path.relative_to(ROOT).as_posix()


def read_keys(path: Path) -> list[str]:
    """Returns every `string` and `plurals` name of the authority, in file order."""
    try:
        root = ElementTree.parse(path).getroot()
    except (OSError, ElementTree.ParseError) as error:
        raise CheckError(f"cannot read {relative(path)}: {error}") from error
    if root.tag != "resources":
        raise CheckError(f"{relative(path)} must use a <resources> root, found <{root.tag}>")
    keys: list[str] = []
    seen: set[str] = set()
    for entry in root:
        if entry.tag not in ("string", "plurals"):
            continue
        name = entry.get("name", "").strip()
        if not name:
            raise CheckError(f"{relative(path)} has a <{entry.tag}> without a name")
        if name in seen:
            raise CheckError(f"{relative(path)} defines {name!r} more than once")
        seen.add(name)
        keys.append(name)
    if not keys:
        raise CheckError(f"{relative(path)} defines no keys")
    return keys


def read_references() -> set[str]:
    """Returns every settings-text name the extension module names as a resource."""
    references: set[str] = set()
    for directory_name in SCAN_DIRS:
        directory = EXTENSION_MAIN / directory_name
        if not directory.is_dir():
            raise CheckError(f"extension sources not found at {relative(directory)}")
        for path in sorted(directory.rglob("*")):
            if not path.is_file():
                continue
            try:
                text = path.read_text(encoding="utf-8", errors="replace")
            except OSError as error:
                raise CheckError(f"cannot read {relative(path)}: {error}") from error
            for match in REFERENCE.finditer(text):
                references.add(match.group(1) or match.group(2))
    return references


def main() -> int:
    try:
        keys = read_keys(AUTHORITY)
        references = read_references()
    except CheckError as error:
        print(f"error: {error}", file=sys.stderr)
        return 2

    dead = [key for key in keys if key not in references]
    if dead:
        print(
            f"error: {len(dead)} of {len(keys)} settings-text keys are not referenced by any "
            "extension source or resource:",
            file=sys.stderr,
        )
        for key in dead:
            print(f"  {key}", file=sys.stderr)
        print(
            "error: delete each key from the settings-text files (all locales) or wire it into "
            "the screen that should show it.",
            file=sys.stderr,
        )
        return 1

    print(f"ok: all {len(keys)} settings-text keys are referenced by the extension module")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
