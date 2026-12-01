#!/usr/bin/env python3
"""Guard the committed extension dexes without the Android toolchain.

A patch bundle ships src/main/extensions/*.rve, which is compiled from extension/ -- not from the
patch sources. tools/build-extension.sh rebuilds and byte-compares them, but that needs Java, the
Android SDK and credentials for the Morphe Gradle plugin's GitHub Packages repository, so it cannot
run on most pull requests. This check needs none of that: it fingerprints the inputs that decide
each dex and compares them with the fingerprint committed next to it.

  python3 tools/check-extension-fingerprint.py            verify (exit 1 on drift)
  python3 tools/check-extension-fingerprint.py --write    rewrite the fingerprints

A matching fingerprint cannot prove the dex is up to date; it proves the sources have not changed
since the dex was last rebuilt, which is the drift a review would otherwise miss.
"""

from __future__ import annotations

import argparse
import hashlib
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
EXTENSION = ROOT / "extension"

# module directory -> committed dex
MODULES = {
    "extension": "gboard-patches.rve",
    "rambler-enhancements": "rambler-enhancements.rve",
    "gintype": "gintype.rve",
}

# Build configuration that changes what ends up in both dexes (AGP, plugin version, Kotlin/JDK
# settings). The wrapper properties are included through the directory scan below.
SHARED_INPUTS = [
    "extension/settings.gradle.kts",
    "extension/build.gradle.kts",
    "extension/gradle.properties",
    "extension/gradle/libs.versions.toml",
    "extension/gradle/wrapper/gradle-wrapper.properties",
]

SKIP_DIRS = {"build", ".gradle", "local.properties", ".idea"}
SKIP_SUFFIXES = {".iml"}
SKIP_NAMES = {"local.properties"}

FORMAT = "extension-fingerprint-v2"


def input_key(path: pathlib.Path) -> str:
    """A platform-independent file order.

    Path objects sort differently on Windows (case-insensitive, backslashes) and POSIX
    (case-sensitive), so sorting them directly gives the same files in a different order on a
    Linux runner than on a Windows checkout, and the digest differs while the file count matches.
    Order every input by its repository-relative slash path instead.
    """
    return path.relative_to(ROOT).as_posix()


def module_inputs(module: str) -> list[pathlib.Path]:
    """Every file whose content decides the module's dex, in a stable order."""
    files: list[pathlib.Path] = []
    base = EXTENSION / "extensions" / module
    for path in base.rglob("*"):
        if not path.is_file():
            continue
        parts = set(path.relative_to(base).parts)
        if parts & SKIP_DIRS:
            continue
        if path.name in SKIP_NAMES or path.suffix in SKIP_SUFFIXES:
            continue
        # Unit tests and their fixtures are not part of the shipped dex.
        if "src/test" in path.relative_to(ROOT).as_posix():
            continue
        files.append(path)
    for rel in SHARED_INPUTS:
        candidate = ROOT / rel
        if candidate.is_file():
            files.append(candidate)
    files.sort(key=input_key)
    return files


def normalized_bytes(data: bytes) -> bytes:
    """Content that does not depend on the checkout's line endings.

    This repository is developed on Windows (CRLF working tree) and checked out on Linux CI (LF),
    so hashing the raw bytes would make the first pull request fail on every platform but the one
    that regenerated the fingerprint. Text is hashed with LF endings; binaries (anything with a NUL
    byte) are hashed as they are, since a rewrite could change what the dex compiles.
    """
    if b"\0" in data:
        return data
    return data.replace(b"\r\n", b"\n")


def fingerprint(module: str) -> tuple[str, list[str]]:
    digest = hashlib.sha256()
    # Tagged so a later change to what is hashed invalidates old values instead of silently
    # comparing two different schemes.
    digest.update(FORMAT.encode("utf-8"))
    digest.update(b"\0")
    names: list[str] = []
    for path in module_inputs(module):
        rel = path.relative_to(ROOT).as_posix()
        names.append(rel)
        digest.update(rel.encode("utf-8"))
        digest.update(b"\0")
        digest.update(normalized_bytes(path.read_bytes()))
        digest.update(b"\0")
    return digest.hexdigest(), names


def fingerprint_path(dex: str) -> pathlib.Path:
    return ROOT / "src" / "main" / "extensions" / f"{dex}.fingerprint"


def read_fingerprint(path: pathlib.Path) -> str | None:
    if not path.is_file():
        return None
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#"):
            return line.split()[0].lower()
    return None


def render(dex: str, value: str, count: int) -> str:
    return (
        "# Fingerprint of the sources compiled into this dex; refresh with\n"
        "# ./tools/build-extension.sh --update (or --write on this script).\n"
        f"{value}  {dex}  ({count} source files, LF, path-sorted)\n"
    )


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--write", action="store_true", help="rewrite the fingerprints")
    args = parser.parse_args()

    status = 0
    for module, dex in MODULES.items():
        value, names = fingerprint(module)
        path = fingerprint_path(dex)
        if args.write:
            path.write_text(render(dex, value, len(names)), encoding="utf-8", newline="\n")
            print(f"wrote {path.relative_to(ROOT).as_posix()} ({len(names)} files)")
            continue
        committed = read_fingerprint(path)
        rel = path.relative_to(ROOT).as_posix()
        if committed is None:
            print(f"::error::{rel} is missing; the extension sources are not pinned.",
                  file=sys.stderr)
            print(f"Run python3 tools/check-extension-fingerprint.py --write "
                  f"(or ./tools/build-extension.sh --update) and commit the result.",
                  file=sys.stderr)
            status = 1
            continue
        if committed != value:
            print(f"::error::{dex} was not rebuilt after its sources changed.",
                  file=sys.stderr)
            print(f"  committed fingerprint: {committed}", file=sys.stderr)
            print(f"  current sources:       {value}  ({len(names)} files)", file=sys.stderr)
            print("Rebuild it with ./tools/build-extension.sh --update and commit the dex "
                  "together with its fingerprint.", file=sys.stderr)
            status = 1
            continue
        print(f"ok: {dex} matches its sources ({len(names)} files, {value[:12]})")
    return status


if __name__ == "__main__":
    sys.exit(main())
