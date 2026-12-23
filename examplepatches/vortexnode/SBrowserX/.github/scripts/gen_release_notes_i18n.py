#!/usr/bin/env python3
"""
Generate release-notes-i18n.json for SBrowserXUpdateDialog across all 20 supported locales.
Prefers English bullets from --bundle-file (patches-bundle.json), with --body-file as fallback.
Fails loudly if no English bullets are found so an empty JSON is never uploaded to a release.
"""
import argparse
import json
import re
import sys
import time
import urllib.parse
import urllib.request
from pathlib import Path

LOCALES = [
    "en", "ru", "uk", "es", "pt", "de", "fr", "it", "pl", "tr",
    "ar", "fa", "hi", "zh", "ja", "ko", "id", "vi", "nl", "sw",
]
G_MAP = {"zh": "zh-CN"}


def _clean_bullet(raw: str) -> str:
    return re.sub(r"\*\*|`", "", raw).strip()


def extract_en_bullets_from_bundle(bundle_path: Path) -> list[str]:
    data = json.loads(bundle_path.read_text(encoding="utf-8"))
    desc = str(data.get("description", ""))
    dash_items, star_items = [], []
    for raw in desc.replace("\r\n", "\n").split("\n"):
        line = raw.strip()
        if line.startswith("- "):
            item = _clean_bullet(line[2:])
            if item:
                dash_items.append(item)
        elif line.startswith("* "):
            item = _clean_bullet(line[2:])
            if item:
                star_items.append(item)
    return dash_items if dash_items else star_items


def extract_en_bullets(text: str) -> list[str]:
    en_out, all_out = [], []
    section = 0  # 0=unknown, 1=ru, 2=en
    saw_header = False
    for raw in text.replace("\r\n", "\n").split("\n"):
        line = raw.strip()
        low = line.lower()
        if line.startswith("#"):
            if any(k in low for k in ("что нового", "обновлен", "русск")) or low in ("## ru", "### ru"):
                section = 1
                saw_header = True
            elif any(k in low for k in ("what's new", "english")) or low in ("## en", "### en"):
                section = 2
                saw_header = True
            continue
        if line.startswith("- ") or line.startswith("* "):
            item = _clean_bullet(line[2:])
            if not item:
                continue
            all_out.append(item)
            if section == 2:
                en_out.append(item)
    if saw_header and en_out:
        return en_out
    return all_out


def translate_line(text: str, target: str) -> str:
    tl = G_MAP.get(target, target)
    q = urllib.parse.quote(text, safe="")
    url = (
        f"https://translate.googleapis.com/translate_a/single"
        f"?client=gtx&sl=en&tl={tl}&dt=t&q={q}"
    )
    req = urllib.request.Request(url, headers={"User-Agent": "SBrowserX-ReleaseBot/1.0"})
    with urllib.request.urlopen(req, timeout=10) as resp:
        data = json.loads(resp.read().decode("utf-8"))
    parts = [seg[0] for seg in (data[0] or []) if seg and seg[0]]
    out = "".join(parts).strip()
    return out if out else text


def main() -> None:
    p = argparse.ArgumentParser()
    p.add_argument("--bundle-file", help="Path to patches-bundle.json (preferred source).")
    p.add_argument("--body-file", help="Fallback path to release body Markdown file.")
    p.add_argument("--out", required=True)
    p.add_argument("--no-translate", action="store_true", help="Skip network translation (for local testing).")
    args = p.parse_args()

    en_bullets: list[str] = []
    source_name = ""

    if args.bundle_file and Path(args.bundle_file).is_file():
        en_bullets = extract_en_bullets_from_bundle(Path(args.bundle_file))
        source_name = args.bundle_file

    if not en_bullets and args.body_file and Path(args.body_file).is_file():
        body = Path(args.body_file).read_text(encoding="utf-8")
        en_bullets = extract_en_bullets(body)
        source_name = args.body_file

    en_bullets = en_bullets[:12]
    if not en_bullets:
        print(
            "ERROR: No English release-note bullets found. "
            "Check --bundle-file / --body-file before uploading release-notes-i18n.json.",
            file=sys.stderr,
        )
        sys.exit(1)

    result: dict[str, list[str]] = {"en": en_bullets}
    for lang in LOCALES:
        if lang == "en":
            continue
        if args.no_translate:
            result[lang] = list(en_bullets)
            continue
        translated = []
        for item in en_bullets:
            try:
                translated.append(translate_line(item, lang))
                time.sleep(0.08)
            except Exception:
                translated.append(item)
        result[lang] = translated

    out_path = Path(args.out)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {out_path} ({len(result)} locales, {len(en_bullets)} bullets from {source_name})")


if __name__ == "__main__":
    main()
