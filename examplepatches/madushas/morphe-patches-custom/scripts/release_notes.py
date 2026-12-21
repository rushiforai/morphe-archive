#!/usr/bin/env python3
"""Keep the next release's CHANGELOG section and Morphe Manager release notes in one shape.

Morphe Manager reads two texts for a source:

* patches-bundle.json "description" is the current release's notes. Manager renders it as
  cards split by "### " headings and reads scoped bullets ("* **Scope:** text") one line at
  a time. It strips commit links and images, so do not put them here.
* CHANGELOG.md is read for per-app update badges. In a multi-app bundle each bullet starts
  with a scope that matches an app's Compatibility.name (or "App - Patch name"), plus
  "Shared" and "Tooling" for changes that are not specific to one app.

The dated section for the version in gradle.properties is the source of truth. This script
checks the whole set and can extract the section for the release notes file:

    python3 scripts/release_notes.py --check
    python3 scripts/release_notes.py --extract patches/build/libs/notes-1.2.0.md
"""

from __future__ import annotations

import argparse
import datetime
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
SCOPES_WITHOUT_APP = {"Shared", "Tooling"}
DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
CREATED_AT_RE = re.compile(r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$")
BULLET_RE = re.compile(r"^\* \*\*([^*]+):\*\* (.+)$")
COMMIT_LINK_RE = re.compile(r"\(\[[0-9a-f]{7,}\]\([^)]+/commit/[^)]+\)\)|github\.com/[^)\s]+/commit/[0-9a-f]+")
IMAGE_RE = re.compile(r"!\[[^\]]*\]\([^)]*\)")
HEADING_RE = re.compile(r"^## \[(?P<version>[^\]]+)\](?:\([^)]*\))?\s+\((?P<date>\d{4}-\d{2}-\d{2})\)\s*$")


class NotesError(Exception):
    pass


def read(path: pathlib.Path) -> str:
    return path.read_text(encoding="utf-8").replace("\r\n", "\n")


def project_version() -> str:
    for line in read(ROOT / "gradle.properties").splitlines():
        if line.startswith("version") and "=" in line:
            return line.split("=", 1)[1].strip()
    raise NotesError("gradle.properties has no version")


def changelog_section(version: str) -> str:
    text = read(ROOT / "CHANGELOG.md")
    headings = list(re.finditer(r"(?m)^## .*$", text))
    for index, heading in enumerate(headings):
        match = HEADING_RE.match(heading.group(0))
        if not match or match.group("version") != version:
            continue
        if not DATE_RE.match(match.group("date")):
            raise NotesError(f"heading for {version} has an invalid date: {heading.group(0)}")
        end = headings[index + 1].start() if index + 1 < len(headings) else len(text)
        section = text[heading.start():end].strip()
        return section
    raise NotesError(
        f"CHANGELOG.md has no dated heading for {version}. "
        f'Add "## [{version}](https://github.com/madushas/morphe-patches-custom/compare/'
        f'v1.1.0...v{version}) (YYYY-MM-DD)" with scoped bullets.'
    )


def app_names() -> set[str]:
    try:
        catalogue = json.loads(read(ROOT / "patches-list.json"))
    except (OSError, json.JSONDecodeError):
        return set()
    names = set()
    for patch in catalogue.get("patches", []):
        for compatibility in patch.get("compatibility") or []:
            if compatibility.get("name"):
                names.add(compatibility["name"])
        for package in patch.get("compatiblePackages") or []:
            if package.get("name"):
                names.add(package["name"])
    return names


def check_section(section: str) -> list[tuple[str, str]]:
    lines = section.splitlines()
    if not lines or not HEADING_RE.match(lines[0]):
        raise NotesError("the release section must start with ## [version](compare-link) (YYYY-MM-DD)")
    bullets: list[tuple[str, str]] = []
    after_bullet = False
    heading_seen = False
    for raw_line in lines[1:]:
        line = raw_line.rstrip()
        if not line.strip():
            after_bullet = False
            continue
        if line.startswith("#"):
            if not line.startswith("### "):
                raise NotesError(f"a release section may only use ### sub-headings: {line[:80]}")
            heading_seen = True
            after_bullet = False
            continue
        if line.startswith("* "):
            match = BULLET_RE.match(line)
            if not match:
                raise NotesError(f"every bullet needs a **Scope:** prefix: {line[:90]}")
            scope, text = match.group(1), match.group(2)
            if not text.strip():
                raise NotesError(f"bullet has no text: {line[:90]}")
            if COMMIT_LINK_RE.search(line):
                raise NotesError(f"remove the commit link; Manager strips it: {line[:90]}")
            if IMAGE_RE.search(line):
                raise NotesError(f"remove the image; Manager does not show it: {line[:90]}")
            if scope not in SCOPES_WITHOUT_APP:
                app_scope = scope.split(" - ", 1)[0]
                known = app_names()
                if known and app_scope not in known:
                    raise NotesError(
                        f"unknown scope **{scope}:**; use an app Compatibility.name, "
                        f'"App - Patch name", "Shared" or "Tooling": {line[:90]}'
                    )
            if not heading_seen:
                raise NotesError(f"a bullet sits above the first ### section: {line[:90]}")
            bullets.append((scope, text))
            after_bullet = True
            continue
        if line.startswith("- "):
            raise NotesError(f"use * bullets, not - bullets, so Manager reads the list: {line[:90]}")
        if after_bullet:
            raise NotesError(
                "a bullet runs onto a second line. Join it into one line: "
                f"Manager reads scoped bullets one line at a time and drops the rest: {line[:90]}"
            )
        raise NotesError(f"a line belongs to no heading or bullet: {line[:90]}")
    if not bullets:
        raise NotesError("the release section has no bullets")
    if not heading_seen:
        raise NotesError("the release section has no ### headings")
    return bullets


def check_bundle(version: str, section: str) -> None:
    path = ROOT / "patches-bundle.json"
    try:
        bundle = json.loads(read(path))
    except (OSError, json.JSONDecodeError) as error:
        raise NotesError(f"cannot read patches-bundle.json: {error}") from error
    if bundle.get("version") != version:
        raise NotesError(f"patches-bundle.json version is {bundle.get('version')}, expected {version}")
    expected_url = (
        "https://github.com/madushas/morphe-patches-custom/releases/download/"
        f"v{version}/patches-{version}.mpp"
    )
    if bundle.get("download_url") != expected_url:
        raise NotesError(
            "patches-bundle.json download_url does not match the release tag and asset:\n"
            f"  {bundle.get('download_url')}\n  {expected_url}"
        )
    if not CREATED_AT_RE.match(str(bundle.get("created_at", ""))):
        raise NotesError("patches-bundle.json created_at must be UTC YYYY-MM-DDTHH:MM:SS with no Z")
    if bundle.get("description", "").strip() != section.strip():
        raise NotesError(
            "patches-bundle.json description is not the CHANGELOG section for "
            f"{version}; Manager shows that description as the current release notes"
        )


def extract(notes_path: pathlib.Path, version: str) -> None:
    section = changelog_section(version)
    notes_path.parent.mkdir(parents=True, exist_ok=True)
    notes_path.write_text(section.rstrip() + "\n", encoding="utf-8")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=(__doc__ or "").split("\n\n")[0])
    parser.add_argument("--extract", metavar="PATH", help="write the CHANGELOG section for this version to PATH")
    parser.add_argument("--check", action="store_true", help="validate the section and patches-bundle.json")
    args = parser.parse_args(argv)
    version = project_version()
    try:
        section = changelog_section(version)
        bullets = check_section(section)
        if args.extract:
            extract(pathlib.Path(args.extract), version)
        if args.check or not args.extract:
            check_bundle(version, section)
        if args.check or not args.extract:
            print(
                f"Release notes {version}: {len(bullets)} scoped one-line bullets; "
                "patches-bundle.json description and download_url match CHANGELOG.md"
            )
        else:
            print(f"Extracted release notes for {version}: {len(bullets)} scoped one-line bullets")
    except NotesError as error:
        print(f"[release-notes] {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
