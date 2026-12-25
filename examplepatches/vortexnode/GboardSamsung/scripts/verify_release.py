#!/usr/bin/env python3
"""Release & style verification script for GboardSamsung.

Modes:
  --dev       Soft check for dev/PR CI runs (prints warnings, exits 0 on soft issues).
  (default)   Hard blocking gate for public releases (exits 1 on any violation).
"""

from __future__ import annotations

import argparse
import json
import re
import xml.etree.ElementTree as ET
from pathlib import Path


EXPECTED_LOCALES = {
    "en", "ru", "uk", "es", "pt", "de", "fr", "it", "pl", "tr",
    "ar", "fa", "hi", "zh", "ja", "ko", "id", "vi", "nl", "sw",
}
FORBIDDEN_DASHES = ("\u2014", "\u2013")
FORBIDDEN_WORDS = [
    r"\bchatgpt\b",
    r"\bclaude\b",
    r"\bgemini\b",
    r"\bнейросет\w*",
    r"\bии\b",
    r"\bпилюл\w*",
    r"\bpill\b",
    r"\bишьюс?\w*",
    r"\bиссью\w*",
    r"\bсквиркл\w*",
    r"\bpixelboard\b",
]
RAW_COMMIT_DUMP_RE = re.compile(r"^\*\s+(feat|fix|chore|refactor|ci|docs|test)(\([^)]+\))?:", re.MULTILINE)
AUTHOR_BLOCK_MARKER = "Проект разрабатывается и поддерживается полностью бесплатно"


INTENTIONALLY_EMPTY_SUMMARIES = {
    "gboard_patches_header_summary",
    "gboard_patches_language_summary",
    "gboard_patches_group_keyboard_header_summary",
    "gboard_patches_access_point_count_summary",
    "gboard_patches_ai_writing_tools_header_summary",
    "gboard_patches_symbol_footer_reset_summary",
}


def find_whats_new_version(repo_root: Path) -> str | None:
    cl_json = repo_root / "release-notes/changelog.json"
    if cl_json.exists():
        try:
            data = json.loads(cl_json.read_text(encoding="utf-8"))
            ver = str(data.get("current_version", "")).strip()
            if ver:
                return ver
        except Exception:
            pass
    matches = list(repo_root.rglob("GboardWhatsNewSheet.java"))
    if not matches:
        return None
    content = matches[0].read_text(encoding="utf-8", errors="ignore")
    m = re.search(r'CURRENT_PATCHES_VERSION\s*=\s*"([^"]+)"', content)
    return m.group(1) if m else None


def check_text_style(label: str, text: str, errors: list[str], warnings: list[str], dev_mode: bool) -> None:
    for dash in FORBIDDEN_DASHES:
        if dash in text:
            msg = f"{label}: contains forbidden dash {repr(dash)} (use comma, colon, or hyphen)"
            (warnings if dev_mode else errors).append(msg)

    for pattern in FORBIDDEN_WORDS:
        if re.search(pattern, text, re.IGNORECASE):
            msg = f"{label}: matches forbidden term /{pattern}/"
            (warnings if dev_mode else errors).append(msg)

    if RAW_COMMIT_DUMP_RE.search(text):
        msg = f"{label}: contains raw semantic-release commit dump lines"
        (warnings if dev_mode else errors).append(msg)


def check_patches_bundle(bundle_path: Path, errors: list[str], warnings: list[str], dev_mode: bool) -> None:
    if not bundle_path.exists():
        warnings.append(f"patches-bundle.json not found at {bundle_path}")
        return
    data = json.loads(bundle_path.read_text(encoding="utf-8"))
    created_at = str(data.get("created_at", ""))
    if created_at.endswith("Z"):
        msg = f"patches-bundle.json: created_at '{created_at}' must NOT end with 'Z'"
        (warnings if dev_mode else errors).append(msg)

    desc = str(data.get("description", ""))
    if not desc.strip():
        msg = "patches-bundle.json: description is empty"
        (warnings if dev_mode else errors).append(msg)
    else:
        check_text_style("patches-bundle.json", desc, errors, warnings, dev_mode)
        if re.search(r"[А-Яа-яЁё]", desc):
            msg = "patches-bundle.json: description must be EN-only (Cyrillic characters found)"
            (warnings if dev_mode else errors).append(msg)


def check_settings_text_xml(xml_path: Path, errors: list[str], warnings: list[str], dev_mode: bool) -> None:
    """Validate GboardSamsung's unified <settings-text locales="..."> XML schema."""
    try:
        tree = ET.parse(xml_path)
    except ET.ParseError as exc:
        errors.append(f"XML parse error in {xml_path}: {exc}")
        return

    root = tree.getroot()
    if root.tag != "settings-text":
        warnings.append(f"{xml_path}: unexpected root tag <{root.tag}>")
        return

    declared = set(root.attrib.get("locales", "").split())
    missing_declared = EXPECTED_LOCALES - declared
    if missing_declared:
        msg = f"{xml_path}: header locales missing {sorted(missing_declared)}"
        (warnings if dev_mode else errors).append(msg)

    missing_entries: list[str] = []
    empty_entries: list[str] = []
    total_strings = 0
    for elem in root.findall("string"):
        total_strings += 1
        name = elem.attrib.get("name", "<unnamed>")
        found_locales: set[str] = set()
        for tr in elem.findall("translation"):
            loc = tr.attrib.get("locale", "")
            if loc:
                found_locales.add(loc)
            if not (tr.text or "").strip() and name not in INTENTIONALLY_EMPTY_SUMMARIES:
                empty_entries.append(f"{name}[{loc}]")
        missing = EXPECTED_LOCALES - found_locales
        if missing:
            missing_entries.append(f"{name} missing {sorted(missing)}")

    print(f"Checked {total_strings} string(s) across {len(declared)} declared locales in {xml_path.name}")

    if missing_entries:
        sample = "; ".join(missing_entries[:5])
        msg = f"{xml_path.name}: {len(missing_entries)} string(s) missing locales ({sample})"
        (warnings if dev_mode else errors).append(msg)

    if empty_entries:
        sample = ", ".join(empty_entries[:5])
        msg = f"{xml_path.name}: {len(empty_entries)} empty translation(s) ({sample})"
        (warnings if dev_mode else errors).append(msg)

    raw_text = xml_path.read_text(encoding="utf-8", errors="ignore")
    cl_json = xml_path.parents[5] / "release-notes/changelog.json" if len(xml_path.parents) > 5 else Path("release-notes/changelog.json")
    cl_text = cl_json.read_text(encoding="utf-8", errors="ignore") if cl_json.exists() else ""
    if AUTHOR_BLOCK_MARKER not in raw_text and AUTHOR_BLOCK_MARKER not in cl_text:
        msg = f"{xml_path.name}: missing verbatim author block marker ('{AUTHOR_BLOCK_MARKER[:35]}...')"
        (warnings if dev_mode else errors).append(msg)


def check_locales(repo_root: Path, errors: list[str], warnings: list[str], dev_mode: bool) -> None:
    unified = repo_root / "extensions/extension/src/main/settings-text/gboard_settings_text.xml"
    if unified.exists():
        check_settings_text_xml(unified, errors, warnings, dev_mode)
        return
    matches = sorted(repo_root.rglob("gboard_settings_text.xml"))
    if not matches:
        warnings.append("gboard_settings_text.xml not found (skipping 20-locale parity check)")
        return
    check_settings_text_xml(matches[0], errors, warnings, dev_mode)


def check_patches_list(repo_root: Path, warnings: list[str]) -> None:
    pl_path = repo_root / "patches-list.json"
    if not pl_path.exists():
        warnings.append("patches-list.json not found at repository root")
        return
    try:
        json.loads(pl_path.read_text(encoding="utf-8"))
    except json.JSONDecodeError as exc:
        warnings.append(f"patches-list.json invalid JSON: {exc}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify GboardSamsung release readiness.")
    parser.add_argument("--repo-root", default=".", help="Path to repository root.")
    parser.add_argument("--dev", action="store_true", help="Soft dev mode (warnings instead of hard failures).")
    parser.add_argument("--patches-bundle", default="patches-bundle.json", help="Path to patches-bundle.json.")
    parser.add_argument("--notes-file", help="Path to GitHub Release notes file (EN+RU).")
    parser.add_argument("--tg-file", help="Path to Telegram post file(s), repeatable.", action="append", default=[])
    args = parser.parse_args()

    repo_root = Path(args.repo_root).resolve()
    errors: list[str] = []
    warnings: list[str] = []

    version = find_whats_new_version(repo_root)
    if version is None:
        warnings.append("GboardWhatsNewSheet.java not found (skipping CURRENT_PATCHES_VERSION check)")
    else:
        print(f"Detected CURRENT_PATCHES_VERSION = {version}")
        if any(suf in version for suf in ("-dev", "-rc", "-test", "-alpha", "-beta")):
            msg = f"CURRENT_PATCHES_VERSION '{version}' still has a pre-release suffix"
            (warnings if args.dev else errors).append(msg)
        java_locales = repo_root / "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardChangelogLocales.java"
        if java_locales.exists():
            m_java = re.search(r'CURRENT_VERSION\s*=\s*"([^"]+)"', java_locales.read_text(encoding="utf-8", errors="ignore"))
            java_ver = m_java.group(1) if m_java else None
            if java_ver != version:
                msg = (
                    f"GboardChangelogLocales.java CURRENT_VERSION ('{java_ver}') does not match "
                    f"release-notes/changelog.json current_version ('{version}'); run python3 scripts/build_changelog_java.py"
                )
                (warnings if args.dev else errors).append(msg)

    check_patches_bundle(repo_root / args.patches_bundle, errors, warnings, args.dev)
    check_locales(repo_root, errors, warnings, args.dev)
    check_patches_list(repo_root, warnings)

    if args.notes_file:
        p = Path(args.notes_file)
        if not p.exists():
            errors.append(f"Release notes file not found: {p}")
        else:
            check_text_style(str(p), p.read_text(encoding="utf-8"), errors, warnings, args.dev)

    for tg in args.tg_file:
        p = Path(tg)
        if not p.exists():
            errors.append(f"Telegram post file not found: {p}")
        else:
            check_text_style(str(p), p.read_text(encoding="utf-8"), errors, warnings, args.dev)

    for w in warnings:
        print(f"[WARN] {w}")
    for e in errors:
        print(f"[ERROR] {e}")

    if errors:
        print(f"FAILED: {len(errors)} error(s), {len(warnings)} warning(s)")
        return 1

    print(f"OK: 0 errors, {len(warnings)} warning(s) (mode={'dev' if args.dev else 'release'})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
