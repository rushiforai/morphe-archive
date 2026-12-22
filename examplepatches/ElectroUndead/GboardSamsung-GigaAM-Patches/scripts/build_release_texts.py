#!/usr/bin/env python3
"""Unified release text generator for GboardSamsung.

Reads a structured JSON release manifest (see release-notes/template.json) and
generates:
  1. EN-only description for patches-bundle.json (optional in-place update,
     preserving created_at strictly without trailing 'Z').
  2. Bilingual EN+RU GitHub Release notes (github-release.md).
  3. EN and RU Telegram posts for Vortex Node (telegram-en.txt, telegram-ru.txt).
  4. Optional clean version section prepended/replaced in CHANGELOG.md.

Zero em/en dashes, first-person singular, English word 'issues', no AI mentions.
"""

from __future__ import annotations

import argparse
import json
import re
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


REPO_URL = "https://github.com/vortexnode/GboardSamsung"
TELEGRAM_URL = "https://t.me/vortexnode_io"


def _clean_text(text: str) -> str:
    return (
        text.replace("\u2014", ",")
        .replace("\u2013", "-")
        .replace("  ", " ")
        .strip()
    )


def _format_bullets(items: list[str], prefix: str = "- ") -> list[str]:
    return [f"{prefix}{_clean_text(item)}" for item in items if item.strip()]


def _format_issues(issues: list[Any], lang: str) -> list[str]:
    lines: list[str] = []
    for item in issues:
        if isinstance(item, dict):
            num = item.get("id", "")
            text = _clean_text(str(item.get(lang) or item.get("en") or ""))
            tag = f"#{num}" if str(num).lstrip("#").isdigit() else str(num)
            lines.append(f"- [{tag}]({REPO_URL}/issues/{str(num).lstrip('#')}): {text}" if text else f"- [{tag}]({REPO_URL}/issues/{str(num).lstrip('#')})")
        else:
            raw = _clean_text(str(item))
            lines.append(f"- {raw}")
    return lines


def build_bundle_description(data: dict[str, Any]) -> str:
    """EN-only description rendered by Morphe Manager from patches-bundle.json."""
    version = data["version"].lstrip("v")
    gboard_version = data.get("gboard_version", "18.8.3.1022711984-release-arm64-v8a")
    sections: list[str] = [f"## GboardSamsung v{version} (Gboard {gboard_version})"]

    features = data.get("features", {}).get("en", [])
    if features:
        sections.append("### New Features\n" + "\n".join(_format_bullets(features)))

    fixes = data.get("fixes", {}).get("en", [])
    if fixes:
        sections.append("### Bug Fixes & Improvements\n" + "\n".join(_format_bullets(fixes)))

    issues = data.get("closed_issues", [])
    if issues:
        sections.append("### Closed Issues\n" + "\n".join(_format_issues(issues, "en")))

    return "\n\n".join(sections).strip() + "\n"


def build_github_release_md(data: dict[str, Any]) -> str:
    """Bilingual EN + RU notes for gh release edit vX.Y.Z --notes-file."""
    version = data["version"].lstrip("v")
    gboard_version = data.get("gboard_version", "18.8.3.1022711984-release-arm64-v8a")
    prev = data.get("previous_version", "").lstrip("v")

    en_parts: list[str] = [f"## English\n\n### GboardSamsung v{version} (Gboard {gboard_version})"]
    if data.get("summary", {}).get("en"):
        en_parts.append(_clean_text(data["summary"]["en"]))
    if data.get("features", {}).get("en"):
        en_parts.append("#### New Features\n" + "\n".join(_format_bullets(data["features"]["en"])))
    if data.get("fixes", {}).get("en"):
        en_parts.append("#### Bug Fixes & Improvements\n" + "\n".join(_format_bullets(data["fixes"]["en"])))
    if data.get("closed_issues"):
        en_parts.append("#### Closed Issues\n" + "\n".join(_format_issues(data["closed_issues"], "en")))
    if prev:
        en_parts.append(f"**Full Changelog:** {REPO_URL}/compare/v{prev}...v{version}")

    ru_parts: list[str] = [f"## Русский\n\n### GboardSamsung v{version} (Gboard {gboard_version})"]
    if data.get("summary", {}).get("ru"):
        ru_parts.append(_clean_text(data["summary"]["ru"]))
    if data.get("features", {}).get("ru"):
        ru_parts.append("#### Новые функции\n" + "\n".join(_format_bullets(data["features"]["ru"])))
    if data.get("fixes", {}).get("ru"):
        ru_parts.append("#### Исправления и улучшения\n" + "\n".join(_format_bullets(data["fixes"]["ru"])))
    if data.get("closed_issues"):
        ru_parts.append("#### Закрытые issues\n" + "\n".join(_format_issues(data["closed_issues"], "ru")))
    if data.get("author_note_ru"):
        ru_parts.append("#### От автора\n" + _clean_text(data["author_note_ru"]))

    return "\n\n".join(en_parts) + "\n\n" + "\n\n".join(ru_parts) + "\n"


def build_telegram_post(data: dict[str, Any], lang: str) -> str:
    version = data["version"].lstrip("v")
    gboard_version = data.get("gboard_version", "18.8.3.1022711984-release-arm64-v8a")
    release_url = f"{REPO_URL}/releases/tag/v{version}"

    if lang == "ru":
        lines = [f"GboardSamsung v{version} (Gboard {gboard_version})", ""]
        if data.get("summary", {}).get("ru"):
            lines.extend([_clean_text(data["summary"]["ru"]), ""])
        if data.get("features", {}).get("ru"):
            lines.append("Что нового:")
            lines.extend(_format_bullets(data["features"]["ru"], "• "))
            lines.append("")
        if data.get("fixes", {}).get("ru"):
            lines.append("Исправления и улучшения:")
            lines.extend(_format_bullets(data["fixes"]["ru"], "• "))
            lines.append("")
        if data.get("closed_issues"):
            lines.append("Закрытые issues:")
            for item in data["closed_issues"]:
                if isinstance(item, dict):
                    num = str(item.get("id", "")).lstrip("#")
                    txt = _clean_text(str(item.get("ru") or item.get("en") or ""))
                    lines.append(f"• #{num}: {txt}" if txt else f"• #{num}")
                else:
                    lines.append(f"• {_clean_text(str(item))}")
            lines.append("")
        lines.append(f"Скачать и подробности: {release_url}")
        return "\n".join(lines).strip() + "\n"

    lines = [f"GboardSamsung v{version} (Gboard {gboard_version})", ""]
    if data.get("summary", {}).get("en"):
        lines.extend([_clean_text(data["summary"]["en"]), ""])
    if data.get("features", {}).get("en"):
        lines.append("New features:")
        lines.extend(_format_bullets(data["features"]["en"], "• "))
        lines.append("")
    if data.get("fixes", {}).get("en"):
        lines.append("Bug fixes & improvements:")
        lines.extend(_format_bullets(data["fixes"]["en"], "• "))
        lines.append("")
    if data.get("closed_issues"):
        lines.append("Closed issues:")
        for item in data["closed_issues"]:
            if isinstance(item, dict):
                num = str(item.get("id", "")).lstrip("#")
                txt = _clean_text(str(item.get("en") or ""))
                lines.append(f"• #{num}: {txt}" if txt else f"• #{num}")
            else:
                lines.append(f"• {_clean_text(str(item))}")
        lines.append("")
    lines.append(f"Download & details: {release_url}")
    return "\n".join(lines).strip() + "\n"


def update_patches_bundle(bundle_path: Path, description: str, version: str) -> None:
    bundle = json.loads(bundle_path.read_text(encoding="utf-8"))
    bundle["description"] = description.strip()
    if "created_at" in bundle and isinstance(bundle["created_at"], str):
        bundle["created_at"] = bundle["created_at"].rstrip("Z")
    else:
        bundle["created_at"] = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")
    if version and "version" in bundle:
        bundle["version"] = f"v{version.lstrip('v')}" if str(bundle["version"]).startswith("v") else version.lstrip("v")
    bundle_path.write_text(json.dumps(bundle, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def update_changelog(changelog_path: Path, data: dict[str, Any]) -> None:
    version = data["version"].lstrip("v")
    date_str = data.get("date") or datetime.now(timezone.utc).strftime("%Y-%m-%d")
    body = build_bundle_description(data).strip()
    body_lines = body.splitlines()[1:]  # skip top ## heading
    section_header = f"## [{version}]({REPO_URL}/releases/tag/v{version}) ({date_str})"
    new_section = section_header + "\n\n" + "\n".join(body_lines).strip() + "\n"

    existing = changelog_path.read_text(encoding="utf-8") if changelog_path.exists() else "# Changelog\n\n"
    pattern = re.compile(rf"^##\s+\[?v?{re.escape(version)}\]?.*?(?=^##\s+|\Z)", re.MULTILINE | re.DOTALL)
    if pattern.search(existing):
        updated = pattern.sub(new_section + "\n", existing, count=1)
    else:
        match = re.search(r"^##\s+", existing, re.MULTILINE)
        if match:
            updated = existing[: match.start()] + new_section + "\n" + existing[match.start() :]
        else:
            updated = existing.rstrip() + "\n\n" + new_section
    changelog_path.write_text(updated, encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate GboardSamsung release texts.")
    parser.add_argument("--input", required=True, help="Path to JSON release manifest.")
    parser.add_argument("--out-dir", default="build/release-texts", help="Output directory for generated files.")
    parser.add_argument("--patches-bundle", help="Optional path to patches-bundle.json to update in-place.")
    parser.add_argument("--changelog", help="Optional path to CHANGELOG.md to update in-place.")
    args = parser.parse_args()

    input_path = Path(args.input)
    data = json.loads(input_path.read_text(encoding="utf-8"))
    out_dir = Path(args.out_dir)
    out_dir.mkdir(parents=True, exist_ok=True)

    bundle_desc = build_bundle_description(data)
    gh_release_md = build_github_release_md(data)
    tg_en = build_telegram_post(data, "en")
    tg_ru = build_telegram_post(data, "ru")

    (out_dir / "bundle-description.md").write_text(bundle_desc, encoding="utf-8")
    (out_dir / "github-release.md").write_text(gh_release_md, encoding="utf-8")
    (out_dir / "telegram-en.txt").write_text(tg_en, encoding="utf-8")
    (out_dir / "telegram-ru.txt").write_text(tg_ru, encoding="utf-8")

    if args.patches_bundle:
        update_patches_bundle(Path(args.patches_bundle), bundle_desc, data["version"])
    if args.changelog:
        update_changelog(Path(args.changelog), data)

    print(f"Generated release texts for v{data['version'].lstrip('v')} in {out_dir}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
