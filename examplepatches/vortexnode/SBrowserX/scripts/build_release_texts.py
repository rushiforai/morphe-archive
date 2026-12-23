#!/usr/bin/env python3
"""
SBrowserX Single-Source Release Text Generator (v1.0)

Reads one approved JSON spec (derived from What's New) and generates:
  1. patches-bundle.json          (EN-only, created_at WITHOUT 'Z')
  2. <out-dir>/github-release.md  (bilingual EN + RU for gh release edit)
  3. <out-dir>/telegram-en.txt    (Vortex Node Telegram regulation, EN)
  4. <out-dir>/telegram-ru.txt    (Vortex Node Telegram regulation, RU)

Then automatically runs scripts/verify_release.py --notes-file on the result.

Usage:
  python3 scripts/build_release_texts.py --input release_spec.json --dry-run
  python3 scripts/build_release_texts.py --input release_spec.json --write-bundle
"""

from __future__ import annotations

import argparse
import datetime as dt
import json
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
VERIFY_SCRIPT = ROOT / "scripts" / "verify_release.py"


def sanitize_text(s: str) -> str:
    # Enforce no em-dashes or en-dashes in generated outputs
    return s.replace("\u2014", "-").replace("\u2013", "-").strip()


def format_bullets(items: list[str], bullet: str = "-") -> str:
    return "\n".join(f"{bullet} {sanitize_text(item)}" for item in items if item.strip())


def format_issues(issues: list[str | int]) -> str:
    norm = []
    for x in issues:
        s = str(x).strip()
        if not s:
            continue
        norm.append(s if s.startswith("#") else f"#{s}")
    return ", ".join(norm)


def build_morphe_description(spec: dict) -> str:
    ver = spec["version"]
    headline = sanitize_text(spec["headline_en"])
    lines = [f"SBrowserX v{ver}: {headline}"]

    for title, key in (
        ("Highlights", "highlights_en"),
        ("New Features", "new_features_en"),
        ("Improvements & Fixes", "fixes_en"),
    ):
        items = list(spec.get(key) or [])
        if key == "fixes_en" and spec.get("closed_issues"):
            items.append(f"Closed issues: {format_issues(spec['closed_issues'])}.")
        if items:
            lines.append("")
            lines.append(f"* {title}")
            lines.append(format_bullets(items, bullet="-"))

    return "\n".join(lines)


def build_github_notes(spec: dict) -> str:
    ver = spec["version"]
    target = sanitize_text(spec.get("target_app", "Samsung Internet 31.0.2.62 (arm64-v8a)"))
    morphe = sanitize_text(spec.get("morphe_version", "2.1.0"))
    issues = spec.get("closed_issues") or []
    issues_str = format_issues(issues)

    en_parts = [
        f"## SBrowserX v{ver} (English)",
        "",
        f"**Target:** {target} | **Morphe:** `{morphe}`",
        f"**Headline:** {sanitize_text(spec['headline_en'])}",
    ]
    for title, key in (
        ("Highlights", "highlights_en"),
        ("New Features", "new_features_en"),
        ("Improvements & Fixes", "fixes_en"),
    ):
        items = spec.get(key) or []
        if items:
            en_parts.extend(["", f"### {title}", format_bullets(items, bullet="-")])
    if issues_str:
        en_parts.extend(["", f"**Closed issues:** {issues_str}"])
    en_parts.extend([
        "",
        "*Note: Obtain the original Samsung Internet APK from official stores or APKMirror and patch it locally with Morphe.*",
    ])

    ru_parts = [
        f"## SBrowserX v{ver} (Русский)",
        "",
        f"**База:** {target} | **Morphe:** `{morphe}`",
        f"**Главное:** {sanitize_text(spec['headline_ru'])}",
    ]
    for title, key in (
        ("Главное", "highlights_ru"),
        ("Новые функции", "new_features_ru"),
        ("Улучшения и исправления", "fixes_ru"),
    ):
        items = spec.get(key) or []
        if items:
            ru_parts.extend(["", f"### {title}", format_bullets(items, bullet="-")])
    if issues_str:
        ru_parts.extend(["", f"**Закрытые issues:** {issues_str}"])
    ru_parts.extend([
        "",
        "*Примечание: скачай оригинальный APK Samsung Internet из официальных магазинов или APKMirror и пропатчи локально через Morphe.*",
    ])

    return "\n".join(en_parts) + "\n\n" + "\n".join(ru_parts) + "\n"


def build_telegram_en(spec: dict) -> str:
    ver = spec["version"]
    target = sanitize_text(spec.get("target_app", "Samsung Internet 31.0.2.62 (arm64-v8a)"))
    morphe = sanitize_text(spec.get("morphe_version", "2.1.0"))
    is_hotfix = bool(spec.get("is_hotfix", False))

    header = (
        f"🛠️ **SBrowserX v{ver} (Hotfix) is out!**"
        if is_hotfix
        else f"🚀 **SBrowserX v{ver} is out!**"
    )
    tags = "#sbrowserx #hotfix #releases" if is_hotfix else "#sbrowserx #releases"
    section_title = "**Fixes in this update:**" if is_hotfix else "**What is new:**"

    bullets = []
    for key in ("highlights_en", "new_features_en", "fixes_en"):
        bullets.extend(spec.get(key) or [])
    if spec.get("closed_issues"):
        bullets.append(f"Closed issues: {format_issues(spec['closed_issues'])}.")

    parts = [
        header,
        "",
        f"📦 Target: {target} | Morphe `{morphe}`",
        "",
        section_title,
        format_bullets(bullets[:8], bullet="•"),
        "",
        f"📦 [Download .mpp & full release notes on GitHub](https://github.com/vortexnode/SBrowserX/releases/tag/v{ver})",
        "",
        "*Obtain the original Samsung Internet APK from official stores or APKMirror and patch it locally with Morphe.*",
        "",
        "⭐ *If my patches save you time, feel free to leave a Star reaction on this post.*",
        "",
        tags,
    ]
    return "\n".join(parts) + "\n"


def build_telegram_ru(spec: dict) -> str:
    ver = spec["version"]
    target = sanitize_text(spec.get("target_app", "Samsung Internet 31.0.2.62 (arm64-v8a)"))
    morphe = sanitize_text(spec.get("morphe_version", "2.1.0"))
    is_hotfix = bool(spec.get("is_hotfix", False))

    header = (
        f"🛠️ **Вышел SBrowserX v{ver} (Hotfix)!**"
        if is_hotfix
        else f"🚀 **Вышел SBrowserX v{ver}!**"
    )
    tags = "#sbrowserx #hotfix #releases" if is_hotfix else "#sbrowserx #releases"
    section_title = "**Исправления:**" if is_hotfix else "**Что нового:**"

    bullets = []
    for key in ("highlights_ru", "new_features_ru", "fixes_ru"):
        bullets.extend(spec.get(key) or [])
    if spec.get("closed_issues"):
        bullets.append(f"Закрытые issues: {format_issues(spec['closed_issues'])}.")

    parts = [
        header,
        "",
        f"📦 База: {target} | Morphe `{morphe}`",
        "",
        section_title,
        format_bullets(bullets[:8], bullet="•"),
        "",
        f"📦 [Скачать .mpp и полный список изменений на GitHub](https://github.com/vortexnode/SBrowserX/releases/tag/v{ver})",
        "",
        "*Оригинальный APK Samsung Internet бери в официальных магазинах или на APKMirror и патчи локально через Morphe.*",
        "",
        "⭐ *Если патчи экономят тебе время, можешь поддержать пост реакцией.*",
        "",
        tags,
    ]
    return "\n".join(parts) + "\n"


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate SBrowserX release texts from one JSON spec.")
    parser.add_argument("--input", type=Path, required=True, help="Path to release spec JSON.")
    parser.add_argument("--out-dir", type=Path, default=ROOT / "build" / "release-texts", help="Output directory for notes and posts.")
    parser.add_argument("--write-bundle", action="store_true", help="Overwrite patches-bundle.json in repo root.")
    parser.add_argument("--dry-run", action="store_true", help="Do not overwrite patches-bundle.json; write preview into out-dir.")
    parser.add_argument("--skip-verify", action="store_true", help="Skip running verify_release.py.")
    parser.add_argument("--dev", action="store_true", help="Pass --dev to verify_release.py.")
    args = parser.parse_args()

    spec = json.loads(args.input.read_text(encoding="utf-8"))
    ver = spec["version"]
    created_at = spec.get("created_at") or dt.datetime.utcnow().strftime("%Y-%m-%dT%H:%M:%S")
    created_at = created_at.rstrip("Z").split("+")[0]

    bundle = {
        "created_at": created_at,
        "description": build_morphe_description(spec),
        "download_url": f"https://github.com/vortexnode/SBrowserX/releases/download/v{ver}/patches-{ver}.mpp",
        "signature_download_url": "",
        "version": ver,
    }

    args.out_dir.mkdir(parents=True, exist_ok=True)
    bundle_preview = args.out_dir / "patches-bundle.json"
    gh_notes_path = args.out_dir / "github-release.md"
    tg_en_path = args.out_dir / "telegram-en.txt"
    tg_ru_path = args.out_dir / "telegram-ru.txt"

    bundle_json = json.dumps(bundle, ensure_ascii=False, indent=2) + "\n"
    bundle_preview.write_text(bundle_json, encoding="utf-8")
    gh_notes_path.write_text(build_github_notes(spec), encoding="utf-8")
    tg_en_path.write_text(build_telegram_en(spec), encoding="utf-8")
    tg_ru_path.write_text(build_telegram_ru(spec), encoding="utf-8")

    if args.write_bundle and not args.dry_run:
        (ROOT / "patches-bundle.json").write_text(bundle_json, encoding="utf-8")
        print(f"[OK] Updated {ROOT / 'patches-bundle.json'}")
    else:
        print(f"[OK] Wrote preview {bundle_preview}")

    print(f"[OK] Wrote {gh_notes_path}")
    print(f"[OK] Wrote {tg_en_path}")
    print(f"[OK] Wrote {tg_ru_path}")

    if not args.skip_verify and VERIFY_SCRIPT.exists():
        cmd = [sys.executable, str(VERIFY_SCRIPT), "--notes-file", str(gh_notes_path), "--tg-file", str(tg_en_path), "--tg-file", str(tg_ru_path)]
        if args.dev:
            cmd.append("--dev")
        print("\nRunning verify_release.py...")
        res = subprocess.run(cmd)
        return res.returncode

    return 0


if __name__ == "__main__":
    sys.exit(main())
