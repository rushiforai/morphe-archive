#!/usr/bin/env python3
"""
SBrowserX Pre-Release Verification Script (v1.2)

Checks repository invariants before cutting an RC or public release:
  1. gradle.properties version format (and matches patches-bundle.json + SBrowserXChangelogDialog)
  2. SBrowserXHooks.isTestBuild() returns false
  3. SBrowserXChangelogDialog.ACK_KEY_VERSION == CURRENT_VERSION + "-release"
  4. patches-bundle.json schema, EN-only description, created_at WITHOUT 'Z'/timezone
  5. 20-locale coverage in SBrowserXChangelogLocales.java (including getHistory)
  6. Typography & wording bans (no em/en dashes, no "пилюля"/"pill" in visible text)
  7. Optional bilingual EN+RU GitHub Release notes check via --notes-file
  8. Optional Telegram post check (Vortex Node regulation) via --tg-file

Usage:
  python3 scripts/verify_release.py
  python3 scripts/verify_release.py --dev
  python3 scripts/verify_release.py --notes-file github-release.md --tg-file telegram-en.txt --tg-file telegram-ru.txt
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

REQUIRED_LOCALES = [
    "en", "ru", "uk", "es", "pt", "de", "fr", "it", "pl", "tr",
    "ar", "fa", "hi", "zh", "ja", "ko", "id", "vi", "nl", "sw",
]

LOCALE_METHODS = [
    "getHistoryTitle",
    "getTelegramPromo",
    "getCommunityHeader",
    "getCommunityBody",
    "getHistory",
    "get",
    "getWelcome",
]

TG_ANCHOR_EMOJIS = ("🚀", "🛠️", "⏳", "📘", "📦", "⭐")

FILES = {
    "gradle": ROOT / "gradle.properties",
    "bundle": ROOT / "patches-bundle.json",
    "hooks": ROOT / "extensions/extension/src/main/java/dev/vortexnode/sbrowserx/extension/SBrowserXHooks.java",
    "dialog": ROOT / "extensions/extension/src/main/java/dev/vortexnode/sbrowserx/extension/SBrowserXChangelogDialog.java",
    "locales": ROOT / "extensions/extension/src/main/java/dev/vortexnode/sbrowserx/extension/SBrowserXChangelogLocales.java",
}


class Report:
    def __init__(self) -> None:
        self.errors: list[str] = []
        self.warnings: list[str] = []
        self.passed: list[str] = []

    def ok(self, msg: str) -> None:
        self.passed.append(msg)

    def warn(self, msg: str) -> None:
        self.warnings.append(msg)

    def err(self, msg: str) -> None:
        self.errors.append(msg)

    def print_and_exit(self) -> int:
        print("=== SBrowserX Release Verification ===")
        for msg in self.passed:
            print(f"[PASS] {msg}")
        for msg in self.warnings:
            print(f"[WARN] {msg}")
        for msg in self.errors:
            print(f"[FAIL] {msg}")
        print(
            f"\nSummary: {len(self.passed)} passed, "
            f"{len(self.warnings)} warnings, {len(self.errors)} errors"
        )
        return 1 if self.errors else 0


def read_text(path: Path) -> str:
    return path.read_text(encoding="utf-8")


def extract_method_body(src: str, method_name: str) -> str | None:
    pattern = re.compile(
        rf"public\s+static\s+[^\{{;]+\b{re.escape(method_name)}\s*\([^)]*\)\s*\{{"
    )
    m = pattern.search(src)
    if not m:
        return None
    start = m.end() - 1
    depth = 0
    in_str = False
    esc = False
    i = start
    while i < len(src):
        ch = src[i]
        if in_str:
            if esc:
                esc = False
            elif ch == "\\":
                esc = True
            elif ch == '"':
                in_str = False
        else:
            if ch == '"':
                in_str = True
            elif ch == "{":
                depth += 1
            elif ch == "}":
                depth -= 1
                if depth == 0:
                    return src[start : i + 1]
        i += 1
    return None


def find_locales_in_body(body: str) -> set[str]:
    found = set()
    for m in re.finditer(r'case\s+"([a-z]{2})"\s*:', body):
        found.add(m.group(1))
    for m in re.finditer(r'"([a-z]{2})"\.equals\(', body):
        found.add(m.group(1))
    for m in re.finditer(r'\.equals\("([a-z]{2})"\)', body):
        found.add(m.group(1))
    return found


def check_forbidden_dashes_and_words(label: str, text: str, rep: Report, is_java: bool = False) -> None:
    if "\u2014" in text:
        rep.err(f"{label}: contains forbidden em-dash ('—')")
    if "\u2013" in text:
        rep.err(f"{label}: contains forbidden en-dash ('–')")

    chunks = re.findall(r'"(?:\\.|[^"\\])*"', text) if is_java else [text]
    for ch in chunks:
        low = ch.lower()
        if "пилюл" in low:
            rep.err(f"{label}: contains forbidden word 'пилюл...' in {ch[:60]}")
        if re.search(r"\bpill\b", low) and "draggablepilllayout" not in low:
            rep.warn(f"{label}: check word 'pill' in {ch[:60]}")


def check_pronouns(label: str, txt: str, rep: Report) -> None:
    if re.search(r"\b(we|our|us)\b", txt, re.I):
        rep.warn(f"{label}: found plural English pronoun (we/our/us) - prefer first-person singular (I/my)")
    if re.search(r"\b(мы|наш|наши|нашего|нам)\b", txt, re.I):
        rep.warn(f"{label}: found plural Russian pronoun (мы/наш/нам) - prefer first-person singular (я/мой/мне)")


def check_release_notes(notes_path: Path, version: str, rep: Report) -> None:
    if not notes_path.exists():
        rep.err(f"--notes-file not found: {notes_path}")
        return
    txt = read_text(notes_path)
    label = f"Release notes ({notes_path.name})"

    has_latin = bool(re.search(r"[A-Za-z]{4,}", txt))
    has_cyrillic = bool(re.search(r"[\u0400-\u04FF]{4,}", txt))
    if has_latin and has_cyrillic:
        rep.ok(f"{label}: bilingual EN + RU content detected")
    else:
        rep.err(f"{label}: must contain BOTH English and Russian sections")

    if version and f"v{version}" not in txt and version not in txt:
        rep.err(f"{label}: version '{version}' not mentioned")
    else:
        rep.ok(f"{label}: mentions version {version}")

    for banned in ("boosty", "libterrace.so", "ишью"):
        if banned in txt.lower():
            rep.err(f"{label}: contains forbidden term '{banned}'")

    check_pronouns(label, txt, rep)
    check_forbidden_dashes_and_words(label, txt, rep, is_java=False)


def check_telegram_post(tg_path: Path, version: str, rep: Report) -> None:
    if not tg_path.exists():
        rep.err(f"--tg-file not found: {tg_path}")
        return
    txt = read_text(tg_path)
    label = f"Telegram post ({tg_path.name})"

    if version and f"v{version}" not in txt:
        rep.err(f"{label}: missing version tag 'v{version}'")
    else:
        rep.ok(f"{label}: mentions v{version}")

    expected_url = f"https://github.com/vortexnode/SBrowserX/releases/tag/v{version}"
    if version and expected_url not in txt:
        rep.err(f"{label}: missing release link {expected_url}")
    else:
        rep.ok(f"{label}: contains valid GitHub release link")

    if "#sbrowserx" not in txt.lower():
        rep.err(f"{label}: missing hashtag #sbrowserx")
    elif "#releases" not in txt.lower() and "#hotfix" not in txt.lower():
        rep.err(f"{label}: missing hashtag #releases or #hotfix")
    else:
        rep.ok(f"{label}: required hashtags present")

    emoji_count = sum(txt.count(e) for e in TG_ANCHOR_EMOJIS)
    if emoji_count > 4:
        rep.warn(f"{label}: {emoji_count} anchor emojis found (regulation recommends 2-4 max)")
    else:
        rep.ok(f"{label}: emoji count ok ({emoji_count})")

    if re.search(r"https?://\S+\.apk\b", txt, re.I):
        rep.err(f"{label}: DMCA violation - direct .apk download link detected")

    for banned in ("boosty", "libterrace.so", "ишью"):
        if banned in txt.lower():
            rep.err(f"{label}: contains forbidden term '{banned}'")

    check_pronouns(label, txt, rep)
    check_forbidden_dashes_and_words(label, txt, rep, is_java=False)


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify SBrowserX release invariants.")
    parser.add_argument("--dev", action="store_true", help="Allow -testN / -rcN versions.")
    parser.add_argument("--notes-file", type=Path, help="Optional EN+RU GitHub Release notes file to validate.")
    parser.add_argument("--tg-file", type=Path, action="append", default=[], help="Optional Telegram post file(s) to validate.")
    args = parser.parse_args()

    rep = Report()

    for key, path in FILES.items():
        if not path.exists():
            rep.err(f"Missing required file: {path.relative_to(ROOT)}")
            return rep.print_and_exit()

    # 1. gradle.properties
    gradle_txt = read_text(FILES["gradle"])
    m_ver = re.search(r"^\s*version\s*=\s*([^\s#]+)", gradle_txt, re.M)
    if not m_ver:
        rep.err("gradle.properties: 'version =' not found")
        version = ""
    else:
        version = m_ver.group(1).strip()
        if not args.dev and re.search(r"-(test|rc|dev|alpha|beta)", version, re.I):
            rep.err(f"gradle.properties: non-release version '{version}' (use --dev for test builds)")
        elif not re.match(r"^\d+\.\d+\.\d+(-[a-zA-Z0-9]+)?$", version):
            rep.err(f"gradle.properties: unexpected version format '{version}'")
        else:
            rep.ok(f"gradle.properties version = {version}")

    # 2. SBrowserXHooks.isTestBuild()
    hooks_txt = read_text(FILES["hooks"])
    is_test_body = extract_method_body(hooks_txt, "isTestBuild")
    if is_test_body is None:
        rep.err("SBrowserXHooks.java: isTestBuild() method not found")
    elif re.search(r"return\s+false\s*;", is_test_body):
        rep.ok("SBrowserXHooks.isTestBuild() returns false")
    else:
        msg = "SBrowserXHooks.isTestBuild() does NOT return false"
        if args.dev:
            rep.warn(msg)
        else:
            rep.err(msg)

    # 3. SBrowserXChangelogDialog.java
    dlg_txt = read_text(FILES["dialog"])
    m_cv = re.search(r'CURRENT_VERSION\s*=\s*"([^"]+)"', dlg_txt)
    if not m_cv:
        rep.err("SBrowserXChangelogDialog.java: CURRENT_VERSION not found")
    elif version and m_cv.group(1) != version and not args.dev:
        rep.err(
            f"SBrowserXChangelogDialog.java: CURRENT_VERSION='{m_cv.group(1)}' "
            f"!= gradle.properties '{version}'"
        )
    else:
        rep.ok(f"SBrowserXChangelogDialog.CURRENT_VERSION = {m_cv.group(1)}")

    m_ack = re.search(r'ACK_KEY_VERSION\s*=\s*([^;]+);', dlg_txt)
    if not m_ack:
        rep.err("SBrowserXChangelogDialog.java: ACK_KEY_VERSION not found")
    else:
        ack_expr = m_ack.group(1).strip()
        if not args.dev and '"-release"' not in ack_expr and not ack_expr.endswith('-release"'):
            rep.err(f"SBrowserXChangelogDialog.java: ACK_KEY_VERSION should end with '-release', got: {ack_expr}")
        else:
            rep.ok(f"SBrowserXChangelogDialog.ACK_KEY_VERSION = {ack_expr}")

    check_forbidden_dashes_and_words("SBrowserXChangelogDialog.java", dlg_txt, rep, is_java=True)

    # 4. patches-bundle.json
    bundle_raw = read_text(FILES["bundle"])
    try:
        bundle = json.loads(bundle_raw)
        rep.ok("patches-bundle.json: valid JSON")
        b_ver = bundle.get("version", "")
        b_created = bundle.get("created_at", "")
        b_desc = bundle.get("description", "")
        b_url = bundle.get("download_url", "")

        if not args.dev and version and b_ver != version:
            rep.err(f"patches-bundle.json: version='{b_ver}' != '{version}'")
        else:
            rep.ok(f"patches-bundle.json version = {b_ver}")

        if not re.match(r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$", b_created):
            rep.err(
                f"patches-bundle.json: created_at='{b_created}' must be YYYY-MM-DDTHH:MM:SS "
                "WITHOUT 'Z' or timezone offset"
            )
        else:
            rep.ok(f"patches-bundle.json created_at = {b_created} (no Z)")

        if re.search(r"[\u0400-\u04FF]", b_desc):
            rep.err("patches-bundle.json: description must be EN-only (Cyrillic characters found)")
        else:
            rep.ok("patches-bundle.json description is EN-only")

        for banned in ("boosty", "libterrace.so"):
            if banned in b_desc.lower():
                rep.err(f"patches-bundle.json: description contains forbidden term '{banned}'")

        expected_suffix = f"/v{b_ver}/patches-{b_ver}.mpp"
        if b_ver and not b_url.endswith(expected_suffix):
            rep.warn(f"patches-bundle.json: download_url '{b_url}' does not end with '{expected_suffix}'")
        else:
            rep.ok(f"patches-bundle.json download_url matches v{b_ver}")

        check_forbidden_dashes_and_words("patches-bundle.json", b_desc, rep, is_java=False)
    except json.JSONDecodeError as exc:
        rep.err(f"patches-bundle.json: invalid JSON ({exc})")

    # 5. SBrowserXChangelogLocales.java (20 locales check)
    loc_txt = read_text(FILES["locales"])
    non_en = [l for l in REQUIRED_LOCALES if l != "en"]
    for method in LOCALE_METHODS:
        body = extract_method_body(loc_txt, method)
        if body is None:
            rep.err(f"SBrowserXChangelogLocales.java: method {method}() not found")
            continue
        found = find_locales_in_body(body)
        missing = [l for l in non_en if l not in found]
        if missing:
            rep.err(
                f"SBrowserXChangelogLocales.{method}(): missing {len(missing)} locale(s): "
                + ", ".join(missing)
            )
        else:
            rep.ok(f"SBrowserXChangelogLocales.{method}(): all 20 locales covered")

    check_forbidden_dashes_and_words("SBrowserXChangelogLocales.java", loc_txt, rep, is_java=True)

    # 6. Optional EN+RU GitHub Release notes check
    if args.notes_file:
        check_release_notes(args.notes_file, version, rep)

    # 7. Optional Telegram post checks
    for tg_path in args.tg_file:
        check_telegram_post(tg_path, version, rep)

    return rep.print_and_exit()


if __name__ == "__main__":
    sys.exit(main())
