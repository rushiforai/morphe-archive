#!/usr/bin/env python3
"""Build clean, user-facing release notes from release-notes/changelog.json.

Replaces semantic-release's raw commit log in:
  1. patches-bundle.json (clean EN notes for Morphe Manager)
  2. CHANGELOG.md (clean EN section replacing the raw commit-log block)
  3. github-release-notes.md (bilingual EN + RU notes for GitHub Releases)

Never reads git commit subjects; release-notes/changelog.json is the single source of truth.
"""

from __future__ import annotations

import argparse
import json
import re
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


REPO_URL = "https://github.com/vortexnode/GboardSamsung"


def _clean(text: str) -> str:
    return (
        str(text)
        .replace("\u2014", ",")
        .replace("\u2013", "-")
        .replace("  ", " ")
        .strip()
    )


def _bullets(items: list[str]) -> list[str]:
    out: list[str] = []
    for raw in items:
        s = _clean(raw)
        if not s:
            continue
        out.append(f"* {s}")
    return out


def build_morphe_description(data: dict[str, Any], version: str, prev_version: str) -> str:
    clean_ver = version.lstrip("v")
    date_str = datetime.now(timezone.utc).strftime("%Y-%m-%d")
    compare = (
        f"## [{clean_ver}]({REPO_URL}/compare/v{prev_version.lstrip('v')}...v{clean_ver}) ({date_str})"
        if prev_version
        else f"## [{clean_ver}]({REPO_URL}/releases/tag/v{clean_ver}) ({date_str})"
    )

    cur = data["current"]
    en_features = cur.get("features", {}).get("en", [])
    en_fixes = cur.get("fixes", {}).get("en", [])
    en_issues = cur.get("issues", {}).get("en", [])

    parts: list[str] = [compare]
    if en_features:
        parts.append("### ✨ New Features\n\n" + "\n".join(_bullets(en_features)))
    if en_fixes:
        parts.append("### 🐛 Bug Fixes\n\n" + "\n".join(_bullets(en_fixes)))

    improvements: list[str] = []
    if en_issues:
        issue_nums = ", ".join(
            f"#{m.group(1)}"
            for item in en_issues
            if (m := re.search(r"#(\d+)", str(item)))
        )
        if issue_nums:
            improvements.append(f"* **Closed Issues:** {issue_nums}.")
    en_hl = _clean(cur.get("highlights", {}).get("en", ""))
    if en_hl:
        improvements.append(f"* **Highlights:** {en_hl}")
    if improvements:
        parts.append("### 🔧 Improvements\n\n" + "\n".join(improvements))

    return "\n\n".join(parts).strip()


def build_github_bilingual_notes(data: dict[str, Any], version: str) -> str:
    cur = data["current"]
    clean_ver = version.lstrip("v")

    def section_block(
        lang: str,
        hl_title: str,
        feat_title: str,
        fix_title: str,
        iss_title: str,
    ) -> str:
        blocks: list[str] = []
        hl = _clean(cur.get("highlights", {}).get(lang, ""))
        if hl:
            blocks.append(f"## {hl_title}\n\n{hl}")
        feats = cur.get("features", {}).get(lang, [])
        if feats:
            blocks.append(f"## {feat_title}\n\n" + "\n".join(f"- {_clean(x)}" for x in feats if _clean(x)))
        fixes = cur.get("fixes", {}).get(lang, [])
        if fixes:
            blocks.append(f"## {fix_title}\n\n" + "\n".join(f"- {_clean(x)}" for x in fixes if _clean(x)))
        issues = cur.get("issues", {}).get(lang, [])
        if issues:
            blocks.append(f"## {iss_title}\n\n" + "\n".join(f"- {_clean(x)}" for x in issues if _clean(x)))
        return "\n\n".join(blocks)

    en_block = section_block("en", "Highlights", "New features", "Fixes & improvements", "Closed issues")
    ru_block = section_block("ru", "Главное", "Новые функции", "Исправления и улучшения", "Закрытые issues")
    return f"# GboardSamsung v{clean_ver}\n\n{en_block}\n\n---\n\n{ru_block}\n"


def update_patches_bundle(bundle_path: Path, description: str, version: str) -> None:
    bundle = json.loads(bundle_path.read_text(encoding="utf-8"))
    bundle["description"] = description
    bundle["version"] = version.lstrip("v")
    if isinstance(bundle.get("created_at"), str):
        bundle["created_at"] = bundle["created_at"].rstrip("Z")
    bundle_path.write_text(json.dumps(bundle, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def update_changelog(changelog_path: Path, version: str, description: str) -> None:
    clean_ver = version.lstrip("v")
    existing = changelog_path.read_text(encoding="utf-8") if changelog_path.exists() else ""
    new_section = description.strip() + "\n"
    pattern = re.compile(
        rf"^#+\s+\[?v?{re.escape(clean_ver)}\]?.*?(?=^#+\s+\[?v?\d+\.\d+\.\d+\]?|\Z)",
        re.MULTILINE | re.DOTALL,
    )
    if pattern.search(existing):
        updated = pattern.sub(new_section + "\n", existing, count=1)
    else:
        match = re.search(r"^#+\s+\[?v?\d+\.\d+\.\d+\]?", existing, re.MULTILINE)
        if match:
            updated = existing[: match.start()] + new_section + "\n" + existing[match.start() :]
        else:
            updated = (existing.rstrip() + "\n\n" + new_section) if existing.strip() else new_section
    changelog_path.write_text(updated, encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate clean release notes from changelog.json.")
    parser.add_argument("--changelog-json", default="release-notes/changelog.json")
    parser.add_argument("--version", required=True)
    parser.add_argument("--prev-version", default="")
    parser.add_argument("--patches-bundle", default="")
    parser.add_argument("--changelog-md", default="")
    parser.add_argument("--github-notes", default="")
    args = parser.parse_args()

    data = json.loads(Path(args.changelog_json).read_text(encoding="utf-8"))
    version = args.version.lstrip("v")
    prev = args.prev_version.lstrip("v")
    if not prev and data.get("history"):
        prev = str(data["history"][0].get("version", "")).lstrip("v")

    cur_json_ver = str(data.get("current_version", "")).lstrip("v")
    if cur_json_ver and cur_json_ver.split("-")[0] != version.split("-")[0]:
        raise SystemExit(
            f"release-notes/changelog.json current_version ({cur_json_ver}) does not match release version ({version})."
        )

    morphe_desc = build_morphe_description(data, version, prev)
    gh_notes = build_github_bilingual_notes(data, version)

    if args.patches_bundle:
        update_patches_bundle(Path(args.patches_bundle), morphe_desc, version)
    if args.changelog_md:
        update_changelog(Path(args.changelog_md), version, morphe_desc)
    if args.github_notes:
        out_path = Path(args.github_notes)
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(gh_notes, encoding="utf-8")

    print(f"Generated clean release notes for v{version} from {args.changelog_json}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
