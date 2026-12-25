#!/usr/bin/env python3
"""
Print release notes naming the apps that a change to shared patch code affects.

Morphe Manager offers an update for an app only when a changelog entry names it, and a
`fix(shared): ...` entry names none. For every fix, feat and perf commit scoped `shared`
in the range, this lists the apps whose patches use the shared files it changed, directly
or through other shared files. The list has no scope of its own, because Manager reads
app names from the text of unscoped entries only.

semantic-release runs it through generateNotesCmd in .releaserc and appends the output.

Usage:
    python3 .github/scripts/shared_change_notes.py <from-commit> <to-commit>
"""

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PATCHES = ROOT / "patches" / "src" / "main" / "kotlin" / "dev" / "hyzor" / "patches"
HEADING = "### 📱 Apps affected by shared changes"

sys.path.insert(0, str(ROOT / "tools"))
from check_updates import discover_apps, strip_comments  # noqa: E402

SHARED_SUBJECT = re.compile(r"^(?:fix|feat|perf)\(shared\)!?: (.+)$")
DECLARATION = re.compile(
    r"^(?:[a-z]+ )*(?:val|var|fun|class|object|interface|typealias) (?:<[^>]*> )?(?:[\w.<>?, ]+\.)?(\w+)",
    re.MULTILINE,
)


def affected_folders(changed: set[Path], patches: Path = PATCHES) -> set[str]:
    """The app folders whose sources use any of the changed shared files."""
    sources = {path: strip_comments(path.read_text(encoding="utf-8")) for path in patches.rglob("*.kt")}
    package = {}
    imports = {}
    for path, text in sources.items():
        declared = re.search(r"^package (\S+)", text, re.MULTILINE)
        package[path] = declared.group(1) if declared else ""
        imports[path] = set(re.findall(r"^import (\S+)", text, re.MULTILINE))

    def folder(path: Path) -> str:
        return path.relative_to(patches).parts[0]

    apps = {path.parent.parent.name for path in patches.glob("*/shared/Constants.kt")}
    seen = {path for path in changed if path in sources and folder(path) not in apps}
    pending = list(seen)
    found = set()
    while pending:
        used = pending.pop()
        names = set(DECLARATION.findall(sources[used]))
        qualified = {f"{package[used]}.{name}" for name in names} | {f"{package[used]}.*"}
        for path, text in sources.items():
            if path in seen:
                continue
            same_package = package[path] == package[used] and names & set(re.findall(r"\w+", text))
            if not (imports[path] & qualified or same_package):
                continue
            seen.add(path)
            if folder(path) in apps:
                found.add(folder(path))
            else:
                pending.append(path)
    return found


def release_notes(commits: list[tuple[str, set[Path]]], names: dict[str, str], patches: Path = PATCHES) -> str:
    """The notes for (subject, changed files) commits, empty when none changes shared code."""
    lines = []
    for subject, changed in commits:
        match = SHARED_SUBJECT.match(subject)
        if not match:
            continue
        apps = sorted((names[folder] for folder in affected_folders(changed, patches)), key=str.casefold)
        if apps:
            lines.append(f"* {match.group(1)}: {', '.join(apps)}")
        else:
            print(f"warning: no app uses the shared code changed by {subject!r}", file=sys.stderr)
    return "\n".join([HEADING, "", *lines]) if lines else ""


def commits_between(start: str, end: str) -> list[tuple[str, set[Path]]]:
    def git(*args: str) -> str:
        return subprocess.run(  # noqa: S603 - fixed git commands on commits semantic-release passes
            ["git", *args],  # noqa: S607
            cwd=ROOT,
            check=True,
            capture_output=True,
            text=True,
        ).stdout

    commits = []
    for line in git("log", "--no-merges", "--format=%H %s", f"{start}..{end}").splitlines():
        commit, _, subject = line.partition(" ")
        if SHARED_SUBJECT.match(subject):
            files = git("diff-tree", "--no-commit-id", "--name-only", "-r", commit).splitlines()
            commits.append((subject, {ROOT / name for name in files}))
    return commits


def main() -> None:
    if len(sys.argv) != 3:
        sys.exit("Usage: shared_change_notes.py <from-commit> <to-commit>")
    notes = release_notes(commits_between(sys.argv[1], sys.argv[2]), {app.folder: app.name for app in discover_apps()})
    if notes:
        print(notes)


if __name__ == "__main__":
    main()
