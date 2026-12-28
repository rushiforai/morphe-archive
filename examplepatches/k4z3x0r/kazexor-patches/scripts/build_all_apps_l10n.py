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
import gzip
import json
import pathlib
import random
import re
import sys
import threading
import time
import urllib.error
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

CORE_CODES = {c for c, _ in TARGET_LANGS}
REGION_RE = re.compile(r"^(.+)-[A-Z]{2}$")


def add_global_locales() -> None:
    """Append every docs/l10n/packs locale. Regional variants reuse their base pack at runtime."""
    names = {p.name[:-len(".json.gz")] for p in (ROOT / "docs" / "l10n" / "packs").glob("*.json.gz")}
    for name in sorted(names):
        code = name.lower()
        base = code.split("-")[0]
        region = REGION_RE.match(name)
        if code in CORE_CODES or base in ("en", "vi", "tr", "zh", "pt") or (region and region.group(1) in names):
            continue
        TARGET_LANGS.append((code, name))


add_global_locales()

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


def fix_surrogates(s: str) -> str:
    """Joins UTF-16 surrogate pairs and drops lone halves, which UTF-8 cannot encode."""
    return s.encode("utf-16", "surrogatepass").decode("utf-16", "ignore")


def unescape_java(s: str) -> str:
    s = s.replace('\\"', '"').replace("\\'", "'").replace("\\\\", "\\")
    s = s.replace("\\n", "\n").replace("\\t", "\t")
    def _u(m: re.Match[str]) -> str:
        return chr(int(m.group(1), 16))
    return fix_surrogates(re.sub(r"\\u([0-9a-fA-F]{4})", _u, s))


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


def shared_hub_strings(ext_dir: pathlib.Path) -> Set[str]:
    """English strings of the shared hub chrome and engine, for apps that use them."""
    main = ext_dir / "src" / "main" / "java"
    used = re.compile(r"Aurora(ControlHub|HubChrome)\b")
    if not any(used.search(f.read_text(encoding="utf-8", errors="ignore")) for f in main.rglob("*.java")
               if f.parent.name != "aurora"):
        return set()
    shared = ROOT / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora"
    pattern = re.compile(r'tr\((?:lang, )?\s*"([^"]+)",')
    return {s for name in ("AuroraControlHub.java", "AuroraHubChrome.java")
            for s in pattern.findall((shared / name).read_text(encoding="utf-8"))}


def extract_app_strings(ext_dir: pathlib.Path) -> List[str]:
    """Extract all translatable English UI strings for a given extension."""
    if ext_dir.name == "booking":
        source = (ext_dir / "src/main/java/app/zaxor/extension/booking/BookingPatchFeature.java").read_text(encoding="utf8")
        labels = set(re.findall(r'localized\(\s*"([^"\n]+)"', source))
        for block in re.findall(r'(?ms)^    [A-Z_]+\(BookingHooks\..*?\)[,;]', source):
            title, _, detail, _ = JAVA_STR_RE.findall(block)
            labels.update((title, detail))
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
        keys.update(shared_hub_strings(ext_dir))
        keys.update(re.findall(r'return AuroraI18n.localize\("([^"\n]+)",', sections))
        moments = ext_dir / "src/main/java/app/zaxor/extension/locket/LocketMoments.java"
        keys.update(re.findall(r'AuroraI18n.localize\("([^"\n]+)",', moments.read_text(encoding="utf8")))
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

    return sorted(found | shared_hub_strings(ext_dir))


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


BACKOFF_SECONDS = (2, 5, 15, 30)


class Blocked(Exception):
    """A provider refused further requests; stop asking it for the rest of the run."""


class Unsupported(Exception):
    """The provider does not offer this language."""


blocked: Set[str] = set()
request_lock = threading.Lock()


def fetch_json(provider: str, request: urllib.request.Request):
    """One throttled request at a time, with backoff on 429/503."""
    for delay in BACKOFF_SECONDS + (None,):
        with request_lock:
            time.sleep(random.uniform(0.6, 1.2))
            try:
                with urllib.request.urlopen(request, timeout=20) as resp:
                    return json.loads(resp.read().decode("utf-8"))
            except urllib.error.HTTPError as error:
                if error.code == 400:
                    raise Unsupported() from error
                if error.code not in (429, 503):
                    raise
                # A CAPTCHA interstitial will not clear by retrying: leave at once.
                if "/sorry" in (error.url or ""):
                    break
        if delay is None:
            break
        time.sleep(delay)
    blocked.add(provider)
    raise Blocked(provider)


def google_batch(tl: str, batch: List[str]) -> List[str]:
    """Numbered anchors keep one request per batch, whatever the target script."""
    protected, holders = zip(*(protect_placeholders(x) for x in batch))
    joined = "\n".join(f"[1{i:03d}] " + x.replace("\n", " ").strip() for i, x in enumerate(protected))
    body = urllib.parse.urlencode({"client": "gtx", "sl": "en", "tl": tl, "dt": "t", "q": joined})
    data = fetch_json("google", urllib.request.Request(
        "https://translate.googleapis.com/translate_a/single", data=body.encode("utf-8"),
        headers={"User-Agent": "KazeXor-l10n", "Content-Type": "application/x-www-form-urlencoded"}))
    text = "".join(seg[0] for seg in data[0] if seg and seg[0])
    marks = list(BATCH_MARKER_RE.finditer(text))
    found: Dict[int, str] = {}
    for n, mark in enumerate(marks):
        slot = int(mark.group(1))
        end = marks[n + 1].start() if n + 1 < len(marks) else len(text)
        value = text[mark.end():end].strip()
        if 0 <= slot < len(batch) and value:
            found[slot] = restore_placeholders(value, holders[slot])
    return [found.get(i) for i in range(len(batch))]


def mymemory_one(tl: str, source: str):
    """Fallback provider with its own public API and daily quota; one short string per call."""
    protected, holders = protect_placeholders(source)
    query = urllib.parse.urlencode({"q": protected, "langpair": f"en|{tl}"})
    data = fetch_json("mymemory", urllib.request.Request(
        "https://api.mymemory.translated.net/get?" + query, headers={"User-Agent": "KazeXor-l10n"}))
    status = int(data.get("responseStatus") or 0)
    if data.get("quotaFinished") or status == 429:
        blocked.add("mymemory")
        raise Blocked("mymemory")
    text = ((data.get("responseData") or {}).get("translatedText") or "").strip()
    if status != 200 or not text or "MYMEMORY" in text.upper():
        return None
    return restore_placeholders(text, holders)


def is_missing(cache: Dict[str, str], source: str) -> bool:
    # A sentence identical to its English source is a cached failure from an older run: retry it.
    value = cache.get(source)
    return not value or (value == source and len(source.split()) >= 3)


def save_cache(path: pathlib.Path, cache: Dict[str, str]) -> None:
    temp = path.with_suffix(".tmp")
    temp.write_text(fix_surrogates(json.dumps(cache, ensure_ascii=False, indent=0, sort_keys=True)), encoding="utf-8")
    temp.replace(path)


def translate_language(code: str, tl: str, all_strings: List[str]) -> Tuple[str, int, int]:
    """Fill the missing strings of one language, saving after every batch."""
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    cache_file = CACHE_DIR / f"{code}.json"
    cache: Dict[str, str] = {}
    if cache_file.is_file():
        cache = json.loads(cache_file.read_text(encoding="utf-8"))

    batches: List[List[str]] = []
    length = 0
    for source in (x for x in all_strings if is_missing(cache, x)):
        if not batches or length + len(source) + 10 > 3400 or len(batches[-1]) >= 38:
            batches.append([])
            length = 0
        batches[-1].append(source)
        length += len(source) + 10

    added = 0
    try:
        for batch in batches:
            if "google" not in blocked:
                try:
                    results = google_batch(tl, batch)
                except Blocked:
                    results = None
            else:
                results = None
            if results is None:
                if "mymemory" in blocked:
                    break
                results = []
                for source in batch:
                    try:
                        results.append(mymemory_one(tl, source) if len(source.encode()) <= 450 else None)
                    except Blocked:
                        break
            for source, value in zip(batch, results):
                if value and value != source:
                    cache[source] = postprocess_translation(code, source, value)
                    added += 1
            if added:
                save_cache(cache_file, cache)
    except Unsupported:
        print(f"  {code}: not offered by the provider", flush=True)
    except (urllib.error.URLError, TimeoutError, ValueError) as error:
        print(f"  {code}: {error}", flush=True)
    return code, added, len(all_strings)


def emit_app_java(ext_dir: pathlib.Path, app_keys: List[str], lang_caches: Dict[str, Dict[str, str]]) -> Tuple[pathlib.Path, int]:
    """Generate per-app AuroraAppL10nGenerated.java with GZIP+Base64 exact translations."""
    lines: List[str] = []
    optional_keys = extract_photos_i18n_labels(ext_dir) if ext_dir.name == "photos" else set()
    codes: List[str] = []
    for code, _ in TARGET_LANGS:
        c = lang_caches.get(code, {})
        if code not in CORE_CODES and any(is_missing(c, k) for k in app_keys if k not in optional_keys):
            continue
        codes.append(code)
        vals: List[str] = []
        for k in app_keys:
            v = c.get(k, k)
            # Optional PhotosI18n labels stay empty until translated, so the shared pack can fill them.
            if k in optional_keys and v == k:
                v = ""
            vals.append(v.replace("\t", " ").replace("\n", " "))
        lines.append(code + "\t" + "\t".join(vals))
    raw_bytes = fix_surrogates("\n".join(lines) + "\n").encode("utf-8")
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
    public static final int LANGUAGE_COUNT = {len(codes)};

    /** Pack codes present in {{@link #PACKED_CHUNKS}}. */
    public static final String CODES = "{" ".join(codes)}";

    public static final String[] KEYS = new String[] {{
        {keys_java}
    }};

    public static final String[] PACKED_CHUNKS = new String[] {{
        {chunks_java}
    }};

    private AuroraAppL10nGenerated() {{ }}
}}
'''
    out_path.write_text(fix_surrogates(java_src), encoding="utf-8")
    return out_path, len(gz_bytes)


def main() -> int:
    parser = argparse.ArgumentParser(description="Build 60-language per-app full-sentence offline L10n packs")
    parser.add_argument("--scan", action="store_true", help="Only scan and report string counts per extension")
    parser.add_argument("--emit-only", action="store_true", help="Emit AuroraAppL10nGenerated.java directly from cached JSONs without HTTP calls")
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
    # Regional variants are cloned from their base translation, never queried again.
    variant_map = {"zh-hk": "zh-tw", "es-mx": "es", "pt-br": "pt"}
    primary_langs = [(c, tl) for c, tl in TARGET_LANGS if c not in variant_map]

    if not args.emit_only:
        print(f"Translating {len(sorted_unique)} strings into {len(primary_langs)} languages, one request at a time")
        for done, (code, tl) in enumerate(primary_langs, 1):
            _, added, _ = translate_language(code, tl, sorted_unique)
            print(f"  [{done:3d}/{len(primary_langs)}] {code}: +{added} [{time.time() - t0:.0f}s]", flush=True)
            if {"google", "mymemory"} <= blocked:
                print("Both providers refused further requests. Progress is saved; run again later.")
                break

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
    filled = complete = 0
    for ext_name, keys in sorted(app_strings.items()):
        translations = lang_caches
        if ext_name == "locket":
            labels = json.loads((ROOT / "docs/l10n/locket-controls.json").read_text(encoding="utf8"))
            if not CORE_CODES <= labels.keys():
                raise ValueError("Missing Locket locale")
            translations = {code: {**cache, **labels.get(code, {})} for code, cache in lang_caches.items()}
            if args.app == "locket":
                lang_caches = translations
        if ext_name == "booking":
            source = ROOT / "research/apps/booking/versions/71.8.1/labels.json"
            reviewed = json.loads(source.read_text(encoding="utf-8"))
            if not CORE_CODES <= reviewed.keys() or not keys:
                raise ValueError("Booking core locale or UI keys missing")
            for code, row in reviewed.items():
                if set(row) != set(keys) or any(not isinstance(v, str) or not v.strip() or
                                                any(c in v for c in "\t\r\n\ufffd") for v in row.values()):
                    raise ValueError(f"Invalid Booking labels for {code}")
            translations = {code: {**cache, **reviewed.get(code, {})} for code, cache in lang_caches.items()}
            if args.app == "booking":
                lang_caches = translations
            print(f"  Booking reviewed labels: {len(reviewed)} locales x {len(keys)} keys")
        out_path, gz_len = emit_app_java(EXTENSIONS_DIR / ext_name, keys, translations)
        total_gz += gz_len
        print(f"  {ext_name:14s}: {len(keys):4d} keys -> {gz_len / 1024:5.1f} KB GZIP ({out_path.relative_to(ROOT).as_posix()})")

    for code, _ in primary_langs:
        missing = sum(is_missing(lang_caches.get(code, {}), k) for k in sorted_unique)
        if not missing:
            complete += 1
        filled += len(sorted_unique) - missing
    total = len(sorted_unique) * len(primary_langs)
    print(f"\nCOVERAGE: {filled}/{total} strings ({100 * filled / total:.1f}%), {complete}/{len(primary_langs)} languages complete")
    print(f"\nDONE in {time.time() - t0:.1f}s! Total GZIP across all {len(app_strings)} apps: {total_gz / 1024:.1f} KB")
    return 0


if __name__ == "__main__":
    sys.exit(main())
