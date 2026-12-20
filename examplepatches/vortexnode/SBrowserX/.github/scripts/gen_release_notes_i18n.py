#!/usr/bin/env python3
"""
Generate release-notes-i18n.json for SBrowserXUpdateDialog across all 20 supported locales.
Reads English bullets from --body-file (or stdin), falls back cleanly to English on any error.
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
    "en", "ru", "uk", "de", "fr", "es", "it", "pt", "pl", "tr",
    "nl", "ar", "hi", "ja", "ko", "zh", "vi", "th", "id", "fa",
]
G_MAP = {"zh": "zh-CN"}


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
            item = re.sub(r"\*\*|`", "", line[2:]).strip()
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
    p.add_argument("--body-file", required=True)
    p.add_argument("--out", required=True)
    args = p.parse_args()

    body = Path(args.body_file).read_text(encoding="utf-8") if Path(args.body_file).is_file() else ""
    en_bullets = extract_en_bullets(body)[:12]
    result: dict[str, list[str]] = {"en": en_bullets}
    for lang in LOCALES:
        if lang == "en":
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
    print(f"Wrote {out_path} ({len(result)} locales, {len(en_bullets)} bullets)")


if __name__ == "__main__":
    main()
