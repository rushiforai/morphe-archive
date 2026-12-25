#!/usr/bin/env python3
# KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
# SPDX-License-Identifier: GPL-3.0-or-later
"""
Builds 100% full-sentence offline localization packs across 60 languages (+ 3 native en/vi/tr = 63)
for EVERY extension in extensions/*, emitting per-app GZIP+Base64 Java classes:
    extensions/<app>/src/main/java/app/zaxor/aurora/AuroraAppL10nGenerated.java

Each app ships ONLY its own strings (zero cross-app bloat), loaded lazily on first non-en/vi/tr
lookup by shared-ui's AuroraMultiLangDictionary.
"""

from __future__ import annotations

import argparse
import base64
import concurrent.futures
import gzip
import json
import pathlib
import re
import sys
import time
import urllib.parse
import urllib.request
from typing import Dict, List, Set, Tuple

ROOT = pathlib.Path(__file__).resolve().parent.parent
EXTENSIONS_DIR = ROOT / "extensions"
CACHE_DIR = ROOT / "docs" / "l10n" / "app_cache"

# Exact 60 target packs matching AuroraMultiLangDictionary.LANG_PACKS (code -> Google Translate tl)
TARGET_LANGS: List[Tuple[str, str]] = [
    ("zh-tw", "zh-TW"),
    ("zh-hk", "zh-TW"),
    ("zh-cn", "zh-CN"),
    ("ja", "ja"),
    ("ko", "ko"),
    ("id", "id"),
    ("ms", "ms"),
    ("th", "th"),
    ("fil", "tl"),
    ("hi", "hi"),
    ("bn", "bn"),
    ("ur", "ur"),
    ("ta", "ta"),
    ("te", "te"),
    ("ar", "ar"),
    ("fa", "fa"),
    ("he", "iw"),
    ("ru", "ru"),
    ("uk", "uk"),
    ("es", "es"),
    ("es-mx", "es"),
    ("pt-br", "pt"),
    ("pt", "pt"),
    ("fr", "fr"),
    ("de", "de"),
    ("it", "it"),
    ("nl", "nl"),
    ("pl", "pl"),
    ("cs", "cs"),
    ("sk", "sk"),
    ("ro", "ro"),
    ("hu", "hu"),
    ("el", "el"),
    ("bg", "bg"),
    ("sr", "sr"),
    ("hr", "hr"),
    ("sv", "sv"),
    ("da", "da"),
    ("nb", "no"),
    ("fi", "fi"),
    ("km", "km"),
    ("lo", "lo"),
    ("my", "my"),
    ("ne", "ne"),
    ("si", "si"),
    ("kn", "kn"),
    ("ml", "ml"),
    ("mr", "mr"),
    ("gu", "gu"),
    ("pa", "pa"),
    ("kk", "kk"),
    ("uz", "uz"),
    ("az", "az"),
    ("ka", "ka"),
    ("hy", "hy"),
    ("ca", "ca"),
    ("lt", "lt"),
    ("lv", "lv"),
    ("et", "et"),
    ("sl", "sl"),
]

VN_CHARS_RE = re.compile(
    r"[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ"
    r"ÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]"
)
JAVA_STR_RE = re.compile(r'"((?:[^"\\]|\\.)*)"')
FORMAT_PLACEHOLDER_RE = re.compile(r"%\d+\$[sdf]|%[sdf]")

# Taiwanese Traditional Chinese platform UI terminology enforcer
ZH_TW_TERMS: List[Tuple[str, str]] = [
    ("撤回消息", "收回訊息"),
    ("撤回訊息", "收回訊息"),
    ("撤回", "收回"),
    ("已读回执", "已讀回條"),
    ("已讀回執", "已讀回條"),
    ("回执", "回條"),
    ("未读角标", "未讀紅點"),
    ("角标", "紅點"),
    ("快拍", "限時動態"),
    ("信息流", "動態消息"),
    ("消息", "訊息"),
    ("信息", "資訊"),
    ("视频", "影片"),
    ("視頻", "影片"),
    ("音频", "音訊"),
    ("音頻", "音訊"),
    ("缓存", "快取"),
    ("緩存", "快取"),
    ("设置", "設定"),
    ("設置", "設定"),
    ("默认", "預設"),
    ("默認", "預設"),
    ("禁用", "停用"),
    ("启用", "啟用"),
    ("自定义", "自訂"),
    ("自定義", "自訂"),
    ("屏幕", "螢幕"),
    ("搜索", "搜尋"),
    ("隐私", "隱私"),
    ("导航栏", "導覽列"),
    ("導航欄", "導覽列"),
    ("通知栏", "通知列"),
    ("水印", "浮水印"),
    ("截屏", "截圖"),
    ("历史记录", "紀錄"),
    ("歷史記錄", "紀錄"),
    ("联系人", "聯絡人"),
    ("聯繫人", "聯絡人"),
    ("文件夹", "資料夾"),
    ("文件夾", "資料夾"),
    ("文件", "檔案"),
    ("网络", "網路"),
    ("網絡", "網路"),
    ("链接", "連結"),
    ("鏈接", "連結"),
    ("账号", "帳號"),
    ("賬號", "帳號"),
    ("备份", "備份"),
    ("恢复", "還原"),
    ("恢復", "還原"),
    ("软件", "軟體"),
    ("軟件", "軟體"),
    ("硬件", "硬體"),
    ("高清", "高畫質"),
    ("质量", "畫質"),
    ("質量", "畫質"),
    ("刷新率", "更新率"),
    ("应用锁", "應用程式鎖"),
    ("应用", "應用程式"),
    ("弹窗", "彈出視窗"),
    ("横幅", "橫幅"),
    ("下载", "下載"),
    ("书签", "書籤"),
    ("保险箱", "保險箱"),
]

# Hong Kong Cantonese-aligned Traditional UI refinements
ZH_HK_TERMS: List[Tuple[str, str]] = [
    ("隱私", "私隱"),
    ("硬體", "硬件"),
    ("軟體", "軟件"),
    ("視訊通話", "視像通話"),
    ("生物辨識", "生物認證"),
]


def unescape_java(s: str) -> str:
    s = s.replace('\\"', '"').replace("\\'", "'").replace("\\\\", "\\")
    s = s.replace("\\n", "\n").replace("\\t", "\t")
    def _u(m: re.Match[str]) -> str:
        return chr(int(m.group(1), 16))
    return re.sub(r"\\u([0-9a-fA-F]{4})", _u, s)


def is_translatable_english(s: str) -> bool:
    s = s.strip()
    if len(s) < 2 or len(s) > 420:
        return False
    if "\n" in s or "\t" in s:
        return False
    if VN_CHARS_RE.search(s):
        return False
    if not re.search(r"[A-Za-z]{2,}", s):
        return False
    # Skip code identifiers, keys, URLs, class names, hex colors, drawable names
    if re.match(r"^[a-z0-9_.\-/:#@]+$", s):
        return False
    if s.startswith(("http://", "https://", "com.", "app.", "android.", "content://", "ic_", "lp_", "ig_", "fb_", "x0r_", "zalo_", "msgr_")):
        return False
    if re.match(r"^[A-Z0-9_]{3,}$", s) and " " not in s:
        return False
    if re.match(r"^#[0-9A-Fa-f]{6,8}$", s):
        return False
    # Skip non-Latin-dominant strings (e.g. hardcoded ja/ko/zh/ar/ru cases in ZaloI18n)
    ascii_letters = sum(1 for c in s if ("A" <= c <= "Z") or ("a" <= c <= "z"))
    non_ascii_letters = sum(1 for c in s if ord(c) > 127 and c.isalpha())
    if non_ascii_letters > 0 and non_ascii_letters >= ascii_letters:
        return False
    # Must contain at least one English word (>= 2 letters)
    return True


PHOTOS_I18N_T_CALL_RE = re.compile(r'PhotosI18n\.t\(\s*"((?:[^"\\]|\\.)*)"\s*,', re.S)


def extract_photos_i18n_labels(ext_dir: pathlib.Path) -> Set[str]:
    """Collect literal English labels passed to PhotosI18n.t(...) across the extension."""
    labels: Set[str] = set()
    src_root = ext_dir / "src" / "main" / "java"
    if not src_root.is_dir():
        return labels
    for jf in sorted(src_root.rglob("*.java")):
        text = jf.read_text(encoding="utf-8", errors="ignore")
        clean = re.sub(r"//[^\n]*", "", text)
        clean = re.sub(r"/\*.*?\*/", "", clean, flags=re.S)
        for m in PHOTOS_I18N_T_CALL_RE.finditer(clean):
            raw = unescape_java(m.group(1)).strip()
            if raw:
                labels.add(raw)
    return labels


def extract_app_strings(ext_dir: pathlib.Path) -> List[str]:
    """Extract all translatable English UI strings for a given extension."""
    if ext_dir.name == "capcut":
        source = (ext_dir / "src/main/java/app/zaxor/extension/capcut/CreatorSettings.java").read_text(encoding="utf8")
        labels = set(re.findall(r'AuroraI18n\.localize\(\s*"([^"\n]+)"', source))
        for line in source.splitlines():
            if re.match(r'^        [A-Z]+\("', line):
                en, _, section, _ = JAVA_STR_RE.findall(line)
                labels.update((en, section))
        return sorted(labels)

    if ext_dir.name == "locket":
        # Read the English argument positions. Vietnamese strings can be entirely ASCII.
        source = (ext_dir / "src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java").read_text(encoding="utf8")
        features, sections = source.split("public enum Section", 1)
        keys = set()
        for block in re.finditer(r"(?ms)^    [A-Z][A-Z_0-9]*\(\s*\"lk_kx_.*?^    \)", features):
            fields = JAVA_STR_RE.findall(block.group())
            if len(fields) != 5:
                raise ValueError("Invalid Locket feature declaration")
            keys.update(unescape_java(fields[i]) for i in (1, 3))
        for line in sections.split("public final String titleEn", 1)[0].splitlines():
            if re.match(r"^        [A-Z][A-Z_0-9]*\(", line):
                keys.add(unescape_java(JAVA_STR_RE.findall(line)[0]))
        if not keys:
            raise ValueError("Missing Locket feature or section keys")
        return sorted(keys)

    found: Set[str] = set()
    # 1. All *PatchFeature.java and *PatchOption.java
    target_files = list(ext_dir.rglob("*PatchFeature.java")) + list(ext_dir.rglob("*PatchOption.java"))
    # 2. For apps without *PatchFeature.java (maps, zalo), scan their *I18n.java / *Settings*.java
    if not target_files:
        target_files = (
            list(ext_dir.rglob("*I18n.java"))
            + list(ext_dir.rglob("*Settings*.java"))
        )

    for jf in sorted(set(target_files)):
        text = jf.read_text(encoding="utf-8", errors="ignore")
        # Strip line comments to avoid extracting comments
        clean = re.sub(r"//[^\n]*", "", text)
        clean = re.sub(r"/\*.*?\*/", "", clean, flags=re.S)
        for m in JAVA_STR_RE.finditer(clean):
            raw = unescape_java(m.group(1)).strip()
            if is_translatable_english(raw):
                found.add(raw)

    if ext_dir.name == "photos":
        # PhotosI18n.t("English", "Vietnamese") carries the explicit Hub UI labels.
        # The heuristic PatchFeature scan intentionally skips lowercase labels and
        # multiline instruction blocks, so include the literal first arguments too.
        found.update(extract_photos_i18n_labels(ext_dir))

    return sorted(found)


def protect_placeholders(text: str) -> Tuple[str, List[str]]:
    holders: List[str] = []
    def _rep(m: re.Match[str]) -> str:
        idx = len(holders)
        holders.append(m.group(0))
        return f"__PH{idx}__"
    return FORMAT_PLACEHOLDER_RE.sub(_rep, text), holders


def restore_placeholders(text: str, holders: List[str]) -> str:
    for idx, val in enumerate(holders):
        text = re.sub(rf"__\s*PH\s*{idx}\s*__", val, text, flags=re.I)
    return text


def postprocess_translation(code: str, en: str, translated: str) -> str:
    t = translated.strip()
    if not t:
        return en
    if code in ("zh-tw", "zh-hk"):
        for src, dst in ZH_TW_TERMS:
            t = t.replace(src, dst)
        if code == "zh-hk":
            for src, dst in ZH_HK_TERMS:
                t = t.replace(src, dst)
    # Collapse accidental newlines/tabs that would break TSV packing
    t = re.sub(r"[\r\n\t]+", " ", t).strip()
    return t


BATCH_MARKER_RE = re.compile(r"[\[【（(]\s*1(\d{3})\s*[\]】）)]")


def gt_translate_batch(tl: str, batch: List[str], retries: int = 2) -> List[str]:
    """Translate a batch of single-line English strings via POST + script-agnostic numbered anchors (zero binary-split storm)."""
    if not batch:
        return []
    protected_list = []
    holders_list = []
    for idx, s in enumerate(batch):
        p, h = protect_placeholders(s)
        clean_line = p.replace("\n", " ").strip()
        protected_list.append(f"[1{idx:03d}] {clean_line}")
        holders_list.append(h)

    joined = "\n".join(protected_list)
    body = urllib.parse.urlencode({
        "client": "gtx",
        "sl": "en",
        "tl": tl,
        "dt": "t",
        "q": joined,
    }).encode("utf-8")
    url = "https://translate.googleapis.com/translate_a/single"

    for attempt in range(retries):
        try:
            req = urllib.request.Request(
                url,
                data=body,
                headers={
                    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
                    "Content-Type": "application/x-www-form-urlencoded; charset=utf-8",
                },
            )
            with urllib.request.urlopen(req, timeout=12) as resp:
                data = json.loads(resp.read().decode("utf-8"))
            full_text = "".join(seg[0] for seg in data[0] if seg and seg[0])
            matches = list(BATCH_MARKER_RE.finditer(full_text))
            extracted: Dict[int, str] = {}
            for m_idx, m in enumerate(matches):
                slot = int(m.group(1))
                start = m.end()
                end = matches[m_idx + 1].start() if m_idx + 1 < len(matches) else len(full_text)
                val = full_text[start:end].strip()
                if 0 <= slot < len(batch) and val:
                    extracted[slot] = restore_placeholders(val, holders_list[slot])
            if extracted:
                return [extracted.get(i, batch[i]) for i in range(len(batch))]
            if len(batch) == 1 and full_text.strip():
                cleaned_single = BATCH_MARKER_RE.sub("", full_text).replace("\n", " ").strip()
                return [restore_placeholders(cleaned_single or batch[0], holders_list[0])]
        except Exception:
            if attempt + 1 < retries:
                time.sleep(0.35 * (attempt + 1))
    return list(batch)


def translate_language(code: str, tl: str, all_strings: List[str]) -> Tuple[str, int, int]:
    """Translate all missing English strings for `code` using persistent disk cache & intra-language batch concurrency."""
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    cache_file = CACHE_DIR / f"{code}.json"
    cache: Dict[str, str] = {}
    if cache_file.is_file():
        try:
            cache = json.loads(cache_file.read_text(encoding="utf-8"))
        except Exception:
            cache = {}

    missing = [s for s in all_strings if s not in cache or not cache[s]]
    if not missing:
        return code, 0, len(all_strings)

    batches: List[List[str]] = []
    cur: List[str] = []
    cur_len = 0
    for s in missing:
        if cur and (cur_len + len(s) + 10 > 3400 or len(cur) >= 38):
            batches.append(cur)
            cur = []
            cur_len = 0
        cur.append(s)
        cur_len += len(s) + 10
    if cur:
        batches.append(cur)

    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as sub_pool:
        results = list(sub_pool.map(lambda b: gt_translate_batch(tl, b), batches))

    for b, translated in zip(batches, results):
        for src, dst in zip(b, translated):
            cache[src] = postprocess_translation(code, src, dst)

    if code in ("zh-tw", "zh-hk"):
        for k in list(cache.keys()):
            cache[k] = postprocess_translation(code, k, cache[k])

    cache_file.write_text(json.dumps(cache, ensure_ascii=False, indent=0, sort_keys=True), encoding="utf-8")
    return code, len(missing), len(all_strings)


def emit_app_java(ext_dir: pathlib.Path, app_keys: List[str], lang_caches: Dict[str, Dict[str, str]]) -> Tuple[pathlib.Path, int]:
    """Generate per-app AuroraAppL10nGenerated.java with GZIP+Base64 exact translations."""
    lines: List[str] = []
    optional_keys = extract_photos_i18n_labels(ext_dir) if ext_dir.name == "photos" else set()
    for code, _ in TARGET_LANGS:
        c = lang_caches.get(code, {})
        vals: List[str] = []
        for k in app_keys:
            if k in optional_keys:
                # PhotosI18n.t labels are collected across locales; until a
                # locale has them in its cache, leave the exact-pack cell empty
                # so AuroraMultiLangDictionary falls back to the shared pack and
                # phrase rules instead of returning the English placeholder.
                v = c.get(k, "")
                if v == k:
                    v = ""
            else:
                v = c.get(k, k)
            vals.append(v.replace("\t", " ").replace("\n", " "))
        lines.append(code + "\t" + "\t".join(vals))
    raw_bytes = ("\n".join(lines) + "\n").encode("utf-8")
    gz_bytes = gzip.compress(raw_bytes, compresslevel=9, mtime=0)
    b64 = base64.b64encode(gz_bytes).decode("ascii")
    # Use 1,024-char ASCII Base64 chunks: ~1,400 array slots on 1.4 MB packs (~8.5 KB <clinit>
    # bytecode, 7x under the 65,535-byte JVM <clinit> limit) AND <= 1,024 frames per string literal
    # so java.util.regex.Pattern "(?:\\.|[^"\\\n])*" scanners never hit StackOverflowError!
    chunks = [b64[i:i + 1024] for i in range(0, len(b64), 1024)]

    keys_java = ",\n        ".join(json.dumps(k, ensure_ascii=False) for k in app_keys)
    chunks_java = ",\n        ".join(f'"{ch}"' for ch in chunks)

    out_path = ext_dir / "src" / "main" / "java" / "app" / "zaxor" / "aurora" / "AuroraAppL10nGenerated.java"
    out_path.parent.mkdir(parents=True, exist_ok=True)

    java_src = f'''/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// AUTO-GENERATED by scripts/build_all_apps_l10n.py — DO NOT EDIT DIRECTLY.
package app.zaxor.aurora;

/**
 * Per-app offline 60-language (+ 3 native en/vi/tr = 63) full-sentence localization table for
 * {{@code {ext_dir.name}}} ({len(app_keys)} unique strings, {len(gz_bytes):,} bytes GZIP).
 * Automatically discovered lazily by {{@link AuroraMultiLangDictionary}}.
 */
public final class AuroraAppL10nGenerated {{

    public static final String APP_ID = "{ext_dir.name}";
    public static final int KEY_COUNT = {len(app_keys)};
    public static final int LANGUAGE_COUNT = {len(TARGET_LANGS)};

    public static final String[] KEYS = new String[] {{
        {keys_java}
    }};

    public static final String[] PACKED_CHUNKS = new String[] {{
        {chunks_java}
    }};

    private AuroraAppL10nGenerated() {{ }}
}}
'''
    out_path.write_text(java_src, encoding="utf-8")
    return out_path, len(gz_bytes)


def main() -> int:
    parser = argparse.ArgumentParser(description="Build 60-language per-app full-sentence offline L10n packs")
    parser.add_argument("--scan", action="store_true", help="Only scan and report string counts per extension")
    parser.add_argument("--emit-only", action="store_true", help="Emit AuroraAppL10nGenerated.java directly from cached JSONs without HTTP calls")
    parser.add_argument("--workers", type=int, default=10, help="Concurrent translation worker threads")
    parser.add_argument("--app", choices=sorted(p.name for p in EXTENSIONS_DIR.iterdir()
                                                if (p / "src/main/java").is_dir()))
    args = parser.parse_args()

    app_strings: Dict[str, List[str]] = {}
    all_unique: Set[str] = set()

    for ext_dir in sorted(p for p in EXTENSIONS_DIR.iterdir() if p.is_dir()):
        if args.app and ext_dir.name != args.app:
            continue
        if not (ext_dir / "src" / "main" / "java").is_dir():
            continue
        strs = extract_app_strings(ext_dir)
        app_strings[ext_dir.name] = strs
        all_unique.update(strs)
        print(f"  {ext_dir.name:14s}: {len(strs):4d} English UI strings")

    sorted_unique = sorted(all_unique)
    print(f"TOTAL apps={len(app_strings)}, unique English strings across all apps={len(sorted_unique)}")

    if args.scan:
        return 0

    t0 = time.time()
    # Deduplicate identical Google Translate targets (e.g. zh-hk uses zh-TW base, es-mx uses es, pt-br uses pt)
    # Translate primary codes first, then clone + post-process variants!
    primary_langs = [(c, tl) for c, tl in TARGET_LANGS if c not in ("zh-hk", "es-mx", "pt-br")]
    variant_map = {"zh-hk": "zh-tw", "es-mx": "es", "pt-br": "pt"}

    if not args.emit_only:
        print(f"\nTranslating {len(sorted_unique)} unique strings across {len(primary_langs)} base languages (+ 3 variants = {len(TARGET_LANGS)})...")
        with concurrent.futures.ThreadPoolExecutor(max_workers=args.workers) as pool:
            futs = [pool.submit(translate_language, c, tl, sorted_unique) for c, tl in primary_langs]
            done = 0
            for fut in concurrent.futures.as_completed(futs):
                code, newly, total = fut.result()
                done += 1
                print(f"  [{done:2d}/{len(primary_langs)}] {code:6s}: +{newly} translated ({total} total) [{time.time() - t0:.1f}s]", flush=True)

    # Load all caches & synthesize regional variants (zh-hk, es-mx, pt-br)
    lang_caches: Dict[str, Dict[str, str]] = {}
    for code, _ in primary_langs:
        cf = CACHE_DIR / f"{code}.json"
        lang_caches[code] = json.loads(cf.read_text(encoding="utf-8")) if cf.is_file() else {}

    for var_code, base_code in variant_map.items():
        base_cache = lang_caches.get(base_code, {})
        var_cache = {k: postprocess_translation(var_code, k, v) for k, v in base_cache.items()}
        if not args.emit_only:
            (CACHE_DIR / f"{var_code}.json").write_text(
                json.dumps(var_cache, ensure_ascii=False, indent=0, sort_keys=True), encoding="utf-8"
            )
        lang_caches[var_code] = var_cache

    print("\nEmitting per-app AuroraAppL10nGenerated.java files...")
    total_gz = 0
    for ext_name, keys in sorted(app_strings.items()):
        out_path, gz_len = emit_app_java(EXTENSIONS_DIR / ext_name, keys, lang_caches)
        total_gz += gz_len
        print(f"  {ext_name:14s}: {len(keys):4d} keys -> {gz_len / 1024:5.1f} KB GZIP ({out_path.relative_to(ROOT).as_posix()})")

    print(f"\nDONE in {time.time() - t0:.1f}s! Total GZIP across all {len(app_strings)} apps: {total_gz / 1024:.1f} KB")
    return 0


if __name__ == "__main__":
    sys.exit(main())
