#!/usr/bin/env python3
"""Changelog for Morphe Manager and the Release notes of one build.

Morphe Manager reads CHANGELOG.md next to the bundle manifest (the branch root) and
only falls back to the Release notes when it is missing. It understands headings like
``## [3.0.141](url) (2026-12-12)``, compares their versions with the installed bundle
version, and groups bullets under ``### ✨ New Features`` / ``### 🐛 Bug Fixes``.

Each build prepends one entry for its MPP version to the branch's CHANGELOG.md:
the sections of liquid-glass/CHANGELOG.md not yet listed on this branch, then the
official changelog entries of the upstream versions not yet listed (only the current
one on a branch's first entry; stable builds skip official dev entries). What an entry
already includes is kept in HTML comment lines, which Manager and GitHub do not show.
Standard library only, no network.
"""
import argparse
import re
import sys
from pathlib import Path

GITHUB_LIMIT = 120_000  # Release bodies are limited to 125000 characters.
MAX_UPSTREAM_ENTRIES = 20
# Same version heading Morphe Manager parses (ChangelogParser.VERSION_HEADING).
VERSION_HEADING = re.compile(
    r"^#{1,3}\s+(?:\S+\s+)?(?:\[([^\]]+)\]\([^)]*\)|\[([^\]]+)\]|([^\s\[(]+))\s+\((\d{4}-\d{2}-\d{2})\)")
OWN_MARK = re.compile(r"(?m)^<!-- liquid-glass: (.*?) -->$")
UPSTREAM_MARK = re.compile(r"(?m)^<!-- upstream: (.*?) -->$")
ROOT_HEADER = ("# Changelog\n\n"
               "Unofficial Liquid Glass Navigation bundle, a full Morphe Patches derivative. "
               "Written by the build workflow; do not edit by hand.\n")


def entries(text):
    """[(version, body)] for each version heading, in file order."""
    found, version, body = [], None, []
    for line in text.splitlines():
        m = VERSION_HEADING.match(line)
        if m:
            if version is not None:
                found.append((version, "\n".join(body).strip()))
            version = next(g for g in m.groups()[:3] if g).strip()
            body = []
        elif version is not None:
            body.append(line)
    if version is not None:
        found.append((version, "\n".join(body).strip()))
    return found


def read(path):
    p = Path(path) if path else None
    return p.read_text(encoding="utf-8") if p and p.is_file() else ""


def listed(pattern, text):
    return {v for m in pattern.finditer(text) for v in m.group(1).split()}


def upstream_entries(text, tag, previous, stable):
    """Official entries newer than the last listed upstream version, up to the current one."""
    current = tag[1:] if tag.startswith("v") else tag
    all_entries = entries(text)
    index = next((i for i, (v, _) in enumerate(all_entries) if v == current), None)
    if index is None:
        return []
    chosen = []
    for version, body in all_entries[index:index + MAX_UPSTREAM_ENTRIES]:
        if "v" + version in previous:
            break
        if stable and "-" in version:
            continue
        chosen.append((version, body))
        if not previous:
            break
    return chosen


def compose(args):
    root = read(args.root_changelog)
    own_done = listed(OWN_MARK, root)
    upstream_done = listed(UPSTREAM_MARK, root)
    own = [(v, b) for v, b in entries(read(args.own_changelog)) if v not in own_done]
    stable = "-" not in args.version
    if "v" + args.upstream_tag.lstrip("v") in upstream_done:
        official = []
    else:
        official = upstream_entries(read(args.upstream_changelog), args.upstream_tag,
                                    upstream_done, stable)

    parts = []
    if own:
        parts.append("\n\n".join(b for _, b in own))
    if official:
        parts.append("\n\n".join(
            f"Official Morphe Patches {v}:\n\n{b}" for v, b in official))
    if not parts:
        parts.append(f"Rebuilt on official Morphe Patches {args.upstream_tag} "
                     "with no Liquid Glass changes.")
    content = "\n\n".join(parts)
    build = (f"Unofficial Liquid Glass Navigation build from {args.source_sha}; "
             f"upstream {args.upstream_tag} ({args.upstream_commit}). "
             "Compilation checked; device testing and power measurements not guaranteed. "
             "This is a full Morphe-derived bundle, not an add-on. "
             "Bundle is signed with the project Ed25519 key (MorpheSig1).")

    marks = []
    if own:
        marks.append(f"<!-- liquid-glass: {' '.join(v for v, _ in own)} -->")
    marks.append(f"<!-- upstream: {' '.join(['v' + v for v, _ in official] or [args.upstream_tag])} -->")
    url = f"https://github.com/{args.repository}/releases/tag/v{args.version}"
    entry = f"## [{args.version}]({url}) ({args.date})\n\n" + "\n".join(marks) + f"\n\n{content}\n"
    old = root[len(ROOT_HEADER):] if root.startswith(ROOT_HEADER) else root
    changelog = ROOT_HEADER + "\n" + entry + ("\n" + old.lstrip("\n") if old.strip() else "")

    notes = f"{content}\n\n---\n\n{build}\n"
    if len(notes) > GITHUB_LIMIT:
        more = f"\n\n…\n\nFull changelog: https://github.com/{args.repository}/blob/{args.channel}/CHANGELOG.md"
        tail = f"\n\n---\n\n{build}\n"
        cut = content.rfind("\n", 0, GITHUB_LIMIT - len(more) - len(tail))
        notes = content[:max(0, cut)] + more + tail
    return changelog, notes


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--own-changelog", required=True)
    p.add_argument("--upstream-changelog", required=True)
    p.add_argument("--root-changelog", required=True, help="branch CHANGELOG.md, updated in place")
    p.add_argument("--notes-out", required=True)
    p.add_argument("--version", required=True)
    p.add_argument("--date", required=True)
    p.add_argument("--channel", required=True)
    p.add_argument("--repository", required=True)
    p.add_argument("--upstream-tag", required=True)
    p.add_argument("--upstream-commit", required=True)
    p.add_argument("--source-sha", required=True)
    args = p.parse_args()
    if not re.fullmatch(r"\d+\.\d+\.\d+(-dev\.\d+)?", args.version):
        raise SystemExit("bad version")
    if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", args.date):
        raise SystemExit("bad date")
    changelog, notes = compose(args)
    if entries(changelog)[0][0] != args.version:
        raise SystemExit("new entry is not the first version heading")
    Path(args.root_changelog).write_text(changelog, encoding="utf-8")
    Path(args.notes_out).write_text(notes, encoding="utf-8")
    print(f"changelog entry for {args.version}; notes {len(notes)} characters", file=sys.stderr)


if __name__ == "__main__":
    main()
