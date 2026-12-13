#!/usr/bin/env python3
"""Generate short release notes from conventional commits and format CHANGELOG.md."""

from __future__ import annotations

import argparse
import re
import subprocess
from datetime import datetime, timezone
from pathlib import Path

RELEASE_SUBJECT_RE = re.compile(
    r"^(?:(?:feat|fix|bump|perf)(?:\([^)]*\))?|build\(Needs bump\))?!?:\s*(.+)$"
)


def extract_bullets(commits: list[tuple[str, str]], version: str) -> str:
    bullets: list[str] = []
    seen: set[str] = set()

    def add(line: str) -> None:
        normalized = line.strip()
        if normalized and normalized not in seen:
            seen.add(normalized)
            bullets.append(normalized)

    for subject, body in commits:
        match = RELEASE_SUBJECT_RE.match(subject.strip())
        if match is None:
            continue
        body_bullets = [
            line.strip()
            for line in body.splitlines()
            if line.strip().startswith("- ")
        ]
        if body_bullets:
            for item in body_bullets:
                add(item)
        else:
            summary = match.group(1).strip()
            if summary:
                summary = summary[0].upper() + summary[1:]
                add(f"- {summary}")

    if not bullets:
        add(f"- Maintenance release v{version}")
    return "\n".join(bullets)


def read_git_commits(last_tag: str) -> list[tuple[str, str]]:
    rev_range = f"{last_tag}..HEAD" if last_tag else "HEAD"
    raw = subprocess.check_output(
        ["git", "log", "--reverse", "--format=%s%x1f%b%x1e", rev_range],
        text=True,
        encoding="utf-8",
    )
    commits: list[tuple[str, str]] = []
    for record in raw.split("\x1e"):
        record = record.strip()
        if not record:
            continue
        parts = record.split("\x1f", 1)
        subject = parts[0].strip()
        body = parts[1].strip() if len(parts) > 1 else ""
        commits.append((subject, body))
    return commits


def prepend_changelog_heading(
    changelog: Path, repo: str, last_tag: str, version: str, date_str: str
) -> None:
    text = changelog.read_text(encoding="utf-8") if changelog.exists() else ""
    if text.startswith(f"## [{version}]"):
        return
    if last_tag and repo:
        heading = f"## [{version}](https://github.com/{repo}/compare/{last_tag}...v{version}) ({date_str})"
    else:
        heading = f"## [{version}] ({date_str})"
    changelog.write_text(f"{heading}\n\n{text.lstrip()}", encoding="utf-8")


def main() -> None:
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_notes = sub.add_parser("notes")
    p_notes.add_argument("--last-tag", default="")
    p_notes.add_argument("--version", required=True)

    p_head = sub.add_parser("prepend-heading")
    p_head.add_argument("--changelog", type=Path, required=True)
    p_head.add_argument("--repo", default="")
    p_head.add_argument("--last-tag", default="")
    p_head.add_argument("--version", required=True)
    p_head.add_argument("--date", default="")

    args = parser.parse_args()
    if args.cmd == "notes":
        commits = read_git_commits(args.last_tag)
        print(extract_bullets(commits, args.version))
    elif args.cmd == "prepend-heading":
        date_str = args.date or datetime.now(timezone.utc).strftime("%Y-%m-%d")
        prepend_changelog_heading(
            args.changelog, args.repo, args.last_tag, args.version, date_str
        )


if __name__ == "__main__":
    main()
