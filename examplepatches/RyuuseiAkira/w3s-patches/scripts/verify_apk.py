#!/usr/bin/env python3
"""
Local APK / APKS regression verifier for W3Schools Morphe patches.

Reads every regex, AkiraToggleSpec, bootstrap snippet, and DEX Fingerprint directly
from the Kotlin patch sources, applies all JS chunk rules + Turbopack AkiraRuntime
bootstrap + categorized Akira patches Settings modal against an extracted base.apk
or split .apks archive, validates every modified chunk's JavaScript syntax and
__w3sAkira cached/observable store + pre-React snippets with Node vm, checks
AMOLED CSS palette generation and Capacitor zoom config, verifies all DEX
fingerprints, and audits release git tags/notes.

Usage:
    python scripts/verify_apk.py <path-to-base.apk-or-bundle.apks>
"""

import colorsys
import io
import json
import re
import struct
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

ROOT_DIR = Path(__file__).resolve().parent.parent
KOTLIN_SRC = ROOT_DIR / "patches/src/main/kotlin/app/w3s/patches/w3schools"
CONSTANTS_KT = KOTLIN_SRC / "shared/Constants.kt"
CHUNKS_PREFIX = "assets/public/_next/static/chunks/"
CAPACITOR_CONFIG_PATH = "assets/capacitor.config.json"

JS_PATCH_FILES = {
    "JsChunkEngine.kt": "shared/JsChunkEngine.kt",
    "UnlimitedEnergyPatch.kt": "energy/UnlimitedEnergyPatch.kt",
    "UnlockCurriculumMapPatch.kt": "curriculum/UnlockCurriculumMapPatch.kt",
    "RememberLessonPositionPatch.kt": "curriculum/RememberLessonPositionPatch.kt",
    "CopyCodeButtonPatch.kt": "learning/CopyCodeButtonPatch.kt",
    "QuizStudyHelperPatch.kt": "learning/QuizStudyHelperPatch.kt",
    "SkipCompletionScreensPatch.kt": "learning/SkipCompletionScreensPatch.kt",
    "BypassForcedUpdatesPatch.kt": "misc/update/BypassForcedUpdatesPatch.kt",
    "DisableTelemetryPatch.kt": "misc/privacy/DisableTelemetryPatch.kt",
    "HideUpgradePromptsPatch.kt": "misc/ui/HideUpgradePromptsPatch.kt",
    "SkipOnboardingToursPatch.kt": "misc/ui/SkipOnboardingToursPatch.kt",
    "UnlockAdventCalendarPatch.kt": "misc/seasonal/UnlockAdventCalendarPatch.kt",
    "EnableDeveloperToolsPatch.kt": "misc/debug/EnableDeveloperToolsPatch.kt",
    "FastStartupPatch.kt": "misc/startup/FastStartupPatch.kt",
    "DisablePushPromptsPatch.kt": "misc/notifications/DisablePushPromptsPatch.kt",
    "AmoledDarkThemePatch.kt": "misc/theme/AmoledDarkThemePatch.kt",
    "CustomTextSizePatch.kt": "misc/ui/CustomTextSizePatch.kt",
    "DefaultStartTabPatch.kt": "misc/ui/DefaultStartTabPatch.kt",
    "CleanTopBarPatch.kt": "misc/ui/CleanTopBarPatch.kt",
    "InstantDialoguePatch.kt": "misc/ui/InstantDialoguePatch.kt",
    "CustomizeNavigationBarPatch.kt": "misc/ui/CustomizeNavigationBarPatch.kt",
    "MuteDuelMusicPatch.kt": "misc/ui/MuteDuelMusicPatch.kt",
    "ReduceMotionPatch.kt": "misc/ui/ReduceMotionPatch.kt",
    "AkiraPatchesSettingsPatch.kt": "misc/settings/AkiraPatchesSettingsPatch.kt",
}

DARK_THEME_PALETTES: list[dict[str, object]] = [
    {"id": "amoled", "label": "AMOLED Black", "className": "akira-amoled", "baseHex": "#000000", "backgroundHsl": "0 0% 0%", "tintHueDeg": None, "tintSatPct": None, "baseL": 0.0, "minL": 0.0, "maxL": 0.12, "elevationScale": 0.25},
    {"id": "midnight", "label": "Midnight Navy", "className": "akira-theme-midnight", "baseHex": "#0b1120", "backgroundHsl": "222 47% 8%", "tintHueDeg": 222.0, "tintSatPct": 47.0, "baseL": 0.085, "minL": 0.07, "maxL": 0.22, "elevationScale": 0.55},
    {"id": "nord", "label": "Nord", "className": "akira-theme-nord", "baseHex": "#2e3440", "backgroundHsl": "220 16% 22%", "tintHueDeg": 220.0, "tintSatPct": 16.0, "baseL": 0.22, "minL": 0.19, "maxL": 0.33, "elevationScale": 0.45},
    {"id": "catppuccin", "label": "Catppuccin", "className": "akira-theme-catppuccin", "baseHex": "#1e1e2e", "backgroundHsl": "240 21% 15%", "tintHueDeg": 240.0, "tintSatPct": 21.0, "baseL": 0.15, "minL": 0.12, "maxL": 0.28, "elevationScale": 0.50},
    {"id": "gruvbox", "label": "Gruvbox", "className": "akira-theme-gruvbox", "baseHex": "#1d2021", "backgroundHsl": "195 6% 12%", "tintHueDeg": 24.0, "tintSatPct": 7.0, "baseL": 0.145, "minL": 0.11, "maxL": 0.27, "elevationScale": 0.50},
]

CUSTOM_FONT_REQUIRED_CSS_VARS = (
    "--font-pixel:",
    "--font-font-pixel:",
    "--font-mono:",
    "--font-font-mono:",
    "--font-geist:",
)

OPTIONAL_LEGACY_JS_PREFIXES = (
    "UnlockAdventCalendarPatch.kt.",
)

OPTIONAL_DEX_FINGERPRINTS = {
    "PairipConnectToLicensingServiceFingerprint",
}

CATEGORY_ORDER = ["Learning", "Interface", "Privacy", "System", "Integrations"]

PRESERVED_CSS_TOKENS = (
    "-text",
    "-ink",
    "-foreground",
    "-icon",
    "-shadow",
    "-border",
    "-outline",
    "-ring",
    "-thumb",
)


def akira_bootstrap_script(start_enabled: bool = True, snippets: list[str] | None = None) -> str:
    def_master = "!0" if start_enabled else "!1"
    base = (
        '(globalThis.__w3sAkira??=(()=>{'
        f'let k="w3s-akira-patches",d={def_master},c=null,l=new Set,'
        'R=()=>{if(c)return c;try{let v=JSON.parse(localStorage.getItem(k)||"{}");return c=v&&"object"==typeof v&&!Array.isArray(v)?v:{}}catch{return c={}}},'
        'N=()=>{l.forEach(f=>{try{f()}catch{}})},'
        'S=o=>{c=o&&"object"==typeof o&&!Array.isArray(o)?{...o}:{};try{localStorage.setItem(k,JSON.stringify(c))}catch{}N()};'
        'try{globalThis.addEventListener?.("storage",e=>{e?.key===k&&(c=null,N())})}catch{}'
        'return{'
        'g:(p,f=!0)=>{let o=R();return!1===(void 0===o.__enabled?d:o.__enabled)?!1:"boolean"==typeof o[p]?o[p]:f},'
        'v:(p,f)=>{let o=R();return"string"==typeof o[p]?o[p]:f},'
        's:S,r:()=>S({}),snap:R,sub:f=>(l.add(f),()=>l.delete(f)),def:()=>d'
        '}'
        '})());'
    )
    if not snippets:
        return base
    return base + "".join(f"try{{{s}}}catch{{}}" for s in snippets)


def akira_enabled_expr(key: str, default_enabled: bool = True) -> str:
    def_js = "!0" if default_enabled else "!1"
    return f'(globalThis.__w3sAkira?.g("{key}",{def_js})??{def_js})'


def akira_string_expr(key: str, default_val: str) -> str:
    return f'(globalThis.__w3sAkira?.v("{key}","{default_val}")??"{default_val}")'


def parse_manifest_info(axml: bytes) -> tuple[dict[str, object], list[dict[str, object]]]:
    if len(axml) < 8 or struct.unpack_from("<H", axml, 0)[0] != 0x0003:
        return {}, []
    off = 8
    strings: list[str] = []
    manifest_attrs: dict[str, object] = {}
    activities: list[dict[str, object]] = []
    while off + 8 <= len(axml):
        ctype, hsize, csize = struct.unpack_from("<HHI", axml, off)
        if csize <= 0:
            break
        if ctype == 0x0001:
            scount, _, flags, sstart, _ = struct.unpack_from("<IIIII", axml, off + 8)
            utf8 = bool(flags & 0x100)
            offs = struct.unpack_from(f"<{scount}I", axml, off + hsize)
            base = off + sstart
            for so in offs:
                p = base + so
                if utf8:
                    n = axml[p]
                    p += 2 if n & 0x80 else 1
                    n2 = axml[p]
                    if n2 & 0x80:
                        n2 = ((n2 & 0x7F) << 8) | axml[p + 1]
                        p += 2
                    else:
                        p += 1
                    strings.append(axml[p : p + n2].decode("utf-8", "replace"))
                else:
                    n = struct.unpack_from("<H", axml, p)[0]
                    p += 2
                    if n & 0x8000:
                        n = ((n & 0x7FFF) << 16) | struct.unpack_from("<H", axml, p)[0]
                        p += 2
                    strings.append(axml[p : p + 2 * n].decode("utf-16le", "replace"))
        elif ctype == 0x0102:
            _, name_idx, astart, asize, acount = struct.unpack_from("<iiHHH", axml, off + 16)
            tag = strings[name_idx] if 0 <= name_idx < len(strings) else ""
            if tag in ("manifest", "activity"):
                attrs: dict[str, object] = {}
                for i in range(acount):
                    a = off + 16 + astart + i * asize
                    _, aname, araw, _, _, dtype, data = struct.unpack_from("<iiiHBBI", axml, a)
                    key = strings[aname] if 0 <= aname < len(strings) else ""
                    if araw >= 0 and araw < len(strings):
                        attrs[key] = strings[araw]
                    elif dtype == 0x03 and 0 <= data < len(strings):
                        attrs[key] = strings[data]
                    else:
                        attrs[key] = data
                if tag == "manifest":
                    manifest_attrs = attrs
                else:
                    activities.append(attrs)
        off += csize
    return manifest_attrs, activities


def load_shared_ident() -> str:
    src = CONSTANTS_KT.read_text(encoding="utf-8")
    q3 = '"""'
    m = re.search(rf"const val IDENT = {q3}(.*){q3}", src)
    if not m:
        raise ValueError(f"Could not load IDENT from {CONSTANTS_KT}")
    return m.group(1).replace("${'$'}", "$")


def load_kotlin_regexes(rel_path: str, shared_ident: str) -> dict[str, re.Pattern[str]]:
    src = (KOTLIN_SRC / rel_path).read_text(encoding="utf-8")
    q3 = '"""'
    ident_match = re.search(rf"private const val IDENT = {q3}(.*){q3}", src)
    ident = ident_match.group(1).replace("${'$'}", "$") if ident_match else shared_ident
    out: dict[str, re.Pattern[str]] = {}
    for m in re.finditer(r"private val (\w+) = Regex\(", src):
        rest = src[m.end() :]
        end = re.search(r"\r?\n\)", rest)
        if not end:
            raise ValueError(f"Missing closing ) for {m.group(1)} in {rel_path}")
        body = rest[: end.start()]
        parts = []
        for lm in re.finditer(rf"{q3}([\s\S]*?){q3}", body):
            part = lm.group(1).replace("${'$'}", "$")
            if ident:
                part = part.replace("$IDENT", ident)
            parts.append(part)
        if not parts:
            raise ValueError(f"Empty Regex body for {m.group(1)} in {rel_path}")
        out[m.group(1)] = re.compile("".join(parts))
    return out


def extract_balanced_calls(src: str, marker: str) -> list[str]:
    results: list[str] = []
    pos = 0
    while True:
        idx = src.find(marker, pos)
        if idx == -1:
            break
        start = idx + len(marker)
        depth = 1
        i = start
        in_str = False
        esc = False
        while i < len(src) and depth > 0:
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
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
            i += 1
        if depth == 0:
            results.append(src[start : i - 1])
        pos = i
    return results


def load_bootstrap_snippets() -> list[str]:
    runtime_src = (KOTLIN_SRC / "shared/AkiraRuntime.kt").read_text(encoding="utf-8")
    all_consts = dict(re.findall(r'const val ((?:KEY|SUBKEY)_\w+|HELPER_GLOBAL)\s*=\s*"([^"]+)"', runtime_src))
    class_map_js = "{" + ",".join(f'{p["id"]}:"{p["className"]}"' for p in DARK_THEME_PALETTES) + "}"
    code_pal_list_js = '["dracula","tokyo-night","one-dark","monokai","github-dark"]'
    code_size_list_js = '["12","13","14","15","16"]'
    q3 = '"""'
    snippets: list[str] = []
    for patch_file in sorted(KOTLIN_SRC.rglob("*Patch.kt")):
        src = patch_file.read_text(encoding="utf-8")
        for m in re.finditer(rf"internal const val \w+_BOOTSTRAP_SNIPPET\s*=\s*{q3}([\s\S]*?){q3}", src):
            snippets.append(m.group(1).replace("${'$'}", "$"))
        for m in re.finditer(rf"fun \w+BootstrapSnippet\([^)]*\):\s*String\s*\{{[\s\S]*?return {q3}([\s\S]*?){q3}", src):
            body = (
                m.group(1)
                .replace("${'$'}", "$")
                .replace("$safeScale", "5")
                .replace("$classMapJs", class_map_js)
                .replace("$palListJs", code_pal_list_js)
                .replace("$sizeListJs", code_size_list_js)
                .replace("$safePalette", "dracula")
                .replace("$safeSize", "13")
                .replace("$escapedDefault", "amoled")
                .replace("$safeDefault", "amoled")
                .replace("$safeUi", "sans")
                .replace("$safeCode", "jetbrains")
            )
            for cname, cval in all_consts.items():
                body = body.replace(f"${{AkiraRuntime.{cname}}}", cval)
            snippets.append(body)
    return snippets


def load_akira_toggle_specs() -> tuple[list[dict[str, object]], dict[str, str], dict[str, str]]:
    runtime_src = (KOTLIN_SRC / "shared/AkiraRuntime.kt").read_text(encoding="utf-8")
    key_consts = dict(re.findall(r'const val (KEY_\w+)\s*=\s*"([^"]+)"', runtime_src))
    subkey_consts = dict(re.findall(r'const val (SUBKEY_\w+)\s*=\s*"([^"]+)"', runtime_src))
    const_src = CONSTANTS_KT.read_text(encoding="utf-8")
    cat_consts = dict(re.findall(r'const val (CATEGORY_\w+)\s*=\s*"([^"]+)"', const_src))

    specs: list[dict[str, object]] = []
    for patch_file in sorted(KOTLIN_SRC.rglob("*Patch.kt")):
        src = patch_file.read_text(encoding="utf-8")
        for body in extract_balanced_calls(src, "AkiraToggleSpec("):
            key_m = re.search(r"key\s*=\s*AkiraRuntime\.(KEY_\w+)", body)
            title_m = re.search(r'title\s*=\s*"((?:\\.|[^"\\])*)"', body)
            desc_m = re.search(r'description\s*=\s*"((?:\\.|[^"\\])*)"', body)
            cat_m = re.search(r"category\s*=\s*(CATEGORY_\w+)", body)
            def_m = re.search(r"defaultEnabled\s*=\s*(true|false)", body)
            rel_m = re.search(r"requiresReload\s*=\s*(true|false)", body)
            if not (key_m and title_m and desc_m and cat_m):
                raise ValueError(f"Incomplete AkiraToggleSpec in {patch_file}")
            subs: list[dict[str, object]] = []
            for sub_body in extract_balanced_calls(body, "AkiraSubOptionSpec("):
                sk_m = re.search(r"key\s*=\s*AkiraRuntime\.(SUBKEY_\w+)", sub_body)
                st_m = re.search(r'title\s*=\s*"((?:\\.|[^"\\])*)"', sub_body)
                if not (sk_m and st_m):
                    continue
                choices = [
                    {"l": cm.group(1), "v": cm.group(2)}
                    for cm in re.finditer(r'AkiraChoiceSpec\(\s*"([^"]+)"\s*,\s*"([^"]+)"\s*\)', sub_body)
                ]
                if not choices and "DARK_THEME_PALETTES.map" in sub_body:
                    choices = [{"l": str(p["label"]), "v": str(p["id"])} for p in DARK_THEME_PALETTES]
                if not choices and "CODE_THEME_PALETTES.map" in sub_body:
                    choices = [
                        {"l": "Dracula", "v": "dracula"},
                        {"l": "Tokyo Night", "v": "tokyo-night"},
                        {"l": "One Dark", "v": "one-dark"},
                        {"l": "Monokai", "v": "monokai"},
                        {"l": "GitHub Dark", "v": "github-dark"},
                    ]
                if not choices and "VALID_CODE_FONT_SIZES.map" in sub_body:
                    choices = [{"l": f"{s}px", "v": s} for s in ("12", "13", "14", "15", "16")]
                if choices:
                    subs.append(
                        {
                            "key": subkey_consts[sk_m.group(1)],
                            "title": st_m.group(1),
                            "kind": "choice",
                            "def": choices[0]["v"],
                            "opts": choices,
                        }
                    )
                else:
                    def_b = re.search(r"defaultBoolean\s*=\s*(true|false)", sub_body)
                    subs.append(
                        {
                            "key": subkey_consts[sk_m.group(1)],
                            "title": st_m.group(1),
                            "kind": "bool",
                            "def": (def_b.group(1) == "true") if def_b else True,
                        }
                    )
            specs.append(
                {
                    "key": key_consts[key_m.group(1)],
                    "title": title_m.group(1),
                    "desc": desc_m.group(1),
                    "category": cat_consts[cat_m.group(1)],
                    "defaultEnabled": (def_m.group(1) == "true") if def_m else True,
                    "requiresReload": (rel_m.group(1) == "true") if rel_m else False,
                    "subs": subs,
                }
            )
    return specs, key_consts, subkey_consts


def generate_palette_css_override(css_texts: list[str], palette: dict[str, object]) -> tuple[str, int]:
    overrides: dict[str, str] = {
        "--background": str(palette["backgroundHsl"]),
        "--base-background": str(palette["baseHex"]),
        "--clash-bg": str(palette["baseHex"]),
    }
    explicit = set(overrides.keys())
    dark_block_rx = re.compile(r"\.dark\{([^}]+)\}")
    hex_rx = re.compile(r"^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$")
    hsl_rx = re.compile(r"^(\d+(?:\.\d+)?)\s+(\d+(?:\.\d+)?)%\s+(\d+(?:\.\d+)?)%$")
    tint_h = palette["tintHueDeg"]
    tint_s = palette["tintSatPct"]
    base_l = float(palette["baseL"])
    min_l = float(palette["minL"])
    max_l = float(palette["maxL"])
    elev = float(palette["elevationScale"])

    for css in css_texts:
        for block in dark_block_rx.finditer(css):
            for raw_decl in block.group(1).split(";"):
                if ":" not in raw_decl:
                    continue
                prop_name, prop_val = (x.strip() for x in raw_decl.split(":", 1))
                if not prop_name.startswith("--") or prop_name in explicit:
                    continue
                if any(tok in prop_name for tok in PRESERVED_CSS_TOKENS):
                    continue
                hm = hex_rx.match(prop_val)
                if hm:
                    digits = hm.group(1)
                    if len(digits) == 3:
                        r, g, b = (int(c * 2, 16) / 255.0 for c in digits)
                    else:
                        r, g, b = (int(digits[i : i + 2], 16) / 255.0 for i in (0, 2, 4))
                    h, l, s = colorsys.rgb_to_hls(r, g, b)
                    if 0.03 <= l <= 0.35 and s < 0.12:
                        if tint_h is None or tint_s is None:
                            out_h, out_s, out_l = h, s, l * elev
                        else:
                            out_h = float(tint_h) / 360.0
                            out_s = float(tint_s) / 100.0
                            out_l = max(min_l, min(max_l, base_l + (l - 0.12) * elev))
                        nr, ng, nb = colorsys.hls_to_rgb(out_h, out_l, out_s)
                        overrides[prop_name] = f"#{round(nr * 255):02x}{round(ng * 255):02x}{round(nb * 255):02x}"
                    continue
                sm = hsl_rx.match(prop_val)
                if sm:
                    h_s, s_s, l_s = sm.group(1), sm.group(2), sm.group(3)
                    s_v, l_v = float(s_s), float(l_s)
                    if s_v <= 12.0 and 3.0 <= l_v <= 35.0:
                        if tint_h is None or tint_s is None:
                            scaled_l = f"{l_v * elev:.2f}".rstrip("0").rstrip(".")
                            overrides[prop_name] = f"{h_s} {s_s}% {scaled_l}%"
                        else:
                            mapped_l = max(min_l, min(max_l, base_l + (l_v / 100.0 - 0.12) * elev)) * 100.0
                            fmt = lambda x: f"{x:.2f}".rstrip("0").rstrip(".")
                            overrides[prop_name] = f"{fmt(float(tint_h))} {fmt(float(tint_s))}% {fmt(mapped_l)}%"

    body = ";".join(f"{k}:{v}" for k, v in overrides.items())
    return f'html.dark.{palette["className"]}{{{body}}}', len(overrides)


def generate_amoled_css_override(css_texts: list[str]) -> tuple[str, int]:
    return generate_palette_css_override(css_texts, DARK_THEME_PALETTES[0])


def generate_dark_theme_css_overrides(css_texts: list[str]) -> tuple[str, dict[str, int]]:
    blocks: list[str] = []
    counts: dict[str, int] = {}
    for palette in DARK_THEME_PALETTES:
        css, count = generate_palette_css_override(css_texts, palette)
        blocks.append(css)
        counts[str(palette["id"])] = count
    return "".join(blocks), counts


def enable_capacitor_zoom_json(raw_json: str) -> str:
    trimmed = raw_json.strip()
    if not (trimmed.startswith("{") and trimmed.endswith("}")):
        raise ValueError("Malformed JSON object in capacitor.config.json")
    existing = re.search(r'"zoomEnabled"\s*:\s*(true|false)', raw_json)
    if existing:
        return replace_match(raw_json, existing, '"zoomEnabled": true')
    idx = raw_json.index("{")
    sep = "" if not trimmed[1:-1].strip() else ","
    return f'{raw_json[:idx + 1]}\n  "zoomEnabled": true{sep}{raw_json[idx + 1:]}'


def load_dex_fingerprints() -> tuple[list[tuple[str, str, str, str]], list[tuple[str, list[str]]]]:
    named_methods: list[tuple[str, str, str, str]] = []
    string_fps: list[tuple[str, list[str]]] = []
    for fp_file in sorted(KOTLIN_SRC.rglob("Fingerprints.kt")):
        src = fp_file.read_text(encoding="utf-8")
        for m in re.finditer(r"object (\w+) : Fingerprint\(([\s\S]*?)\r?\n\)", src):
            fp_name, body = m.group(1), m.group(2)
            dc = re.search(r'definingClass\s*=\s*"([^"]+)"', body)
            mn = re.search(r'name\s*=\s*"([^"]+)"', body)
            rt = re.search(r'returnType\s*=\s*"([^"]+)"', body)
            pm = re.search(r"parameters\s*=\s*(?:listOf\(([^)]*)\)|emptyList\(\))", body)
            if dc and mn and rt:
                raw_params = pm.group(1) if (pm and pm.group(1)) else ""
                params = [x.replace("${'$'}", "$") for x in re.findall(r'"([^"]+)"', raw_params)]
                named_methods.append(
                    (
                        fp_name,
                        dc.group(1).replace("${'$'}", "$"),
                        mn.group(1),
                        f"({''.join(params)}){rt.group(1)}",
                    )
                )
            else:
                sm = re.search(r"strings\s*=\s*listOf\(([\s\S]*?)\)", body)
                if sm:
                    strs = [x.replace("${'$'}", "$") for x in re.findall(r'"([^"]+)"', sm.group(1))]
                    string_fps.append((fp_name, strs))
    return named_methods, string_fps


def replace_match(text: str, match: re.Match[str], replacement: str) -> str:
    return text[: match.start()] + replacement + text[match.end() :]


def iter_dex_symbols(
    dex_bytes: bytes,
    target_classes: set[str],
) -> tuple[set[tuple[str, str, str]], set[str], set[tuple[str, str, str]]]:
    _, string_ids_off = struct.unpack_from("<II", dex_bytes, 56)
    _, type_ids_off = struct.unpack_from("<II", dex_bytes, 64)
    _, proto_ids_off = struct.unpack_from("<II", dex_bytes, 72)
    field_ids_size, field_ids_off = struct.unpack_from("<II", dex_bytes, 80)
    method_ids_size, method_ids_off = struct.unpack_from("<II", dex_bytes, 88)
    class_defs_size, class_defs_off = struct.unpack_from("<II", dex_bytes, 96)

    def read_uleb128(off: int) -> tuple[int, int]:
        res = 0
        shift = 0
        while True:
            b = dex_bytes[off]
            off += 1
            res |= (b & 0x7F) << shift
            if not (b & 0x80):
                return res, off
            shift += 7

    str_cache: dict[int, str] = {}

    def get_str(idx: int) -> str:
        if idx in str_cache:
            return str_cache[idx]
        off = struct.unpack_from("<I", dex_bytes, string_ids_off + idx * 4)[0]
        _, off = read_uleb128(off)
        end = dex_bytes.index(0, off)
        val = dex_bytes[off:end].decode("utf-8", "replace")
        str_cache[idx] = val
        return val

    def get_type(idx: int) -> str:
        return get_str(struct.unpack_from("<I", dex_bytes, type_ids_off + idx * 4)[0])

    def get_proto(idx: int) -> str:
        _, ret_idx, params_off = struct.unpack_from("<III", dex_bytes, proto_ids_off + idx * 12)
        params = []
        if params_off:
            sz = struct.unpack_from("<I", dex_bytes, params_off)[0]
            for i in range(sz):
                params.append(get_type(struct.unpack_from("<H", dex_bytes, params_off + 4 + i * 2)[0]))
        return f"({''.join(params)}){get_type(ret_idx)}"

    methods: set[tuple[str, str, str]] = set()
    for i in range(method_ids_size):
        cls_idx, proto_idx, name_idx = struct.unpack_from("<HHI", dex_bytes, method_ids_off + i * 8)
        cls_name = get_type(cls_idx)
        method_name = get_str(name_idx)
        if cls_name in target_classes:
            methods.add((cls_name, method_name, get_proto(proto_idx)))

    defined_classes: set[str] = set()
    for i in range(class_defs_size):
        cls_idx = struct.unpack_from("<I", dex_bytes, class_defs_off + i * 32)[0]
        defined_classes.add(get_type(cls_idx))

    fields: set[tuple[str, str, str]] = set()
    for i in range(field_ids_size):
        cls_idx, type_idx, name_idx = struct.unpack_from("<HHI", dex_bytes, field_ids_off + i * 8)
        cls_name = get_type(cls_idx)
        if cls_name in target_classes:
            fields.add((cls_name, get_str(name_idx), get_type(type_idx)))

    return methods, defined_classes, fields


def load_base_apk(target_path: Path) -> bytes:
    with zipfile.ZipFile(target_path) as zf:
        names = zf.namelist()
        if "classes.dex" in names or any(n.startswith(CHUNKS_PREFIX) for n in names):
            return target_path.read_bytes()
        base_candidates = [n for n in names if n == "base.apk" or n.endswith("/base.apk")]
        if not base_candidates:
            raise FileNotFoundError(f"No base.apk or classes.dex found inside {target_path}")
        return zf.read(base_candidates[0])


def run_js_syntax_and_runtime_check(patched_chunks: dict[str, str], snippets: list[str]) -> list[str]:
    if not patched_chunks:
        return ["No JS chunks were modified."]
    boot_on = akira_bootstrap_script(start_enabled=True, snippets=snippets)
    boot_off = akira_bootstrap_script(start_enabled=False, snippets=snippets)
    call_expr = akira_enabled_expr("unlimitedEnergy", default_enabled=True)
    with tempfile.TemporaryDirectory(prefix="w3s_verify_") as tmp:
        tmp_dir = Path(tmp)
        for name, content in patched_chunks.items():
            (tmp_dir / name).write_text(content, encoding="utf-8")
        node_script = (
            "const assert = require('node:assert'), fs = require('node:fs'), path = require('node:path'), vm = require('node:vm');"
            f"const dir = {tmp_dir.as_posix()!r};"
            "for (const f of fs.readdirSync(dir).sort()) {"
            "  new vm.Script(fs.readFileSync(path.join(dir, f), 'utf8'), { filename: f });"
            "}"
            "let reads = 0, store = {}, listeners = {};"
            "const mkBox = () => {"
            "  const classes = new Set(['dark']);"
            "  const meta = { content: 'width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover' };"
            "  const box = {"
            "    localStorage: {"
            "      getItem: k => { reads++; return k in store ? store[k] : null; },"
            "      setItem: (k, v) => { store[k] = String(v); },"
            "    },"
            "    addEventListener: (ev, fn) => { listeners[ev] = fn; },"
            "    matchMedia: q => ({ media: q, matches: false, addEventListener: () => {}, removeEventListener: () => {} }),"
            "    MutationObserver: class { observe() {} },"
            "    document: {"
            "      readyState: 'complete',"
            "      head: {},"
            "      documentElement: {"
            "        classList: {"
            "          add: (...cls) => { for (const c of cls) classes.add(c); },"
            "          remove: (...cls) => { for (const c of cls) classes.delete(c); },"
            "          toggle: (cls, force) => { force ? classes.add(cls) : classes.delete(cls); },"
            "          contains: cls => classes.has(cls),"
            "        },"
            "      },"
            "      addEventListener: () => {},"
            "      querySelectorAll: () => [meta],"
            "    },"
            "  };"
            "  box.globalThis = box;"
            "  return { box, classes, meta };"
            "};"
            "const { box: b1, classes, meta } = mkBox();"
            f"vm.runInNewContext({boot_on!r}, b1);"
            f"assert.strictEqual(vm.runInNewContext({call_expr!r}, b1), true);"
            "assert.strictEqual(b1.__w3sAkira.g('fastStartup', false), false);"
            "assert.strictEqual(b1.__w3sAkira.v('enablePinchZoom.maxScale', '5'), '5');"
            "assert.strictEqual(reads, 1, 'Expected single cached localStorage read');"
            "assert.strictEqual(classes.has('akira-amoled'), true);"
            "assert.strictEqual(classes.has('akira-ui-sans'), true);"
            "assert.strictEqual(classes.has('akira-code-dracula'), true);"
            "assert.strictEqual(classes.has('akira-codesz-13'), true);"
            "assert.strictEqual(classes.has('akira-reduce-motion'), false);"
            "assert.strictEqual(b1.matchMedia('(prefers-reduced-motion: reduce)').matches, false);"
            "assert.strictEqual(b1.matchMedia('(prefers-color-scheme: dark)').matches, false);"
            "assert.strictEqual(meta.content.includes('maximum-scale=5'), true);"
            "for (const [pal, cls] of [['midnight','akira-theme-midnight'],['nord','akira-theme-nord'],['catppuccin','akira-theme-catppuccin'],['gruvbox','akira-theme-gruvbox']]) {"
            "  b1.__w3sAkira.s({ 'amoledDarkTheme.palette': pal });"
            "  assert.strictEqual(classes.has(cls), true, 'Expected class ' + cls);"
            "  assert.strictEqual(classes.has('akira-amoled'), false);"
            "}"
            "b1.__w3sAkira.s({ 'customFont.ui': 'mono', 'customFont.code': 'sysmono' });"
            "assert.strictEqual(classes.has('akira-ui-mono'), true);"
            "assert.strictEqual(classes.has('akira-ui-sans'), false);"
            "assert.strictEqual(classes.has('akira-code-sysmono'), true);"
            "b1.__w3sAkira.s({ customFont: false });"
            "assert.strictEqual(classes.has('akira-ui-mono'), false);"
            "assert.strictEqual(classes.has('akira-code-sysmono'), false);"
            "b1.__w3sAkira.s({ 'codeTheme.palette': 'monokai', 'codeTheme.fontSize': '15' });"
            "assert.strictEqual(classes.has('akira-code-monokai'), true);"
            "assert.strictEqual(classes.has('akira-codesz-15'), true);"
            "b1.__w3sAkira.s({ codeTheme: false });"
            "assert.strictEqual(classes.has('akira-code-monokai'), false);"
            "assert.strictEqual(classes.has('akira-codesz-15'), false);"
            "b1.__w3sAkira.r();"
            "const s1 = b1.__w3sAkira.snap();"
            "assert.strictEqual(b1.__w3sAkira.snap(), s1, 'snap() must be referentially stable');"
            "let notified = 0;"
            "const unsub = b1.__w3sAkira.sub(() => notified++);"
            "b1.__w3sAkira.s({ unlimitedEnergy: false, unlockCurriculum: true, amoledDarkTheme: false, reduceMotion: true, 'enablePinchZoom.maxScale': '10' });"
            "assert.strictEqual(notified, 1);"
            "assert.strictEqual(classes.has('akira-amoled'), false);"
            "assert.strictEqual(classes.has('akira-reduce-motion'), true);"
            "assert.strictEqual(b1.matchMedia('(prefers-reduced-motion: reduce)').matches, true);"
            "assert.strictEqual(meta.content.includes('maximum-scale=10'), true);"
            "b1.__w3sAkira.s({ enablePinchZoom: false });"
            "assert.strictEqual(meta.content.includes('user-scalable=no'), true);"
            "assert.notStrictEqual(b1.__w3sAkira.snap(), s1);"
            "b1.__w3sAkira.s({ unlimitedEnergy: false, unlockCurriculum: true });"
            "assert.strictEqual(b1.__w3sAkira.g('unlimitedEnergy', true), false);"
            "assert.strictEqual(b1.__w3sAkira.g('unlockCurriculum', true), true);"
            "b1.__w3sAkira.s({ __enabled: false, unlimitedEnergy: true, amoledDarkTheme: true });"
            "assert.strictEqual(b1.__w3sAkira.g('unlimitedEnergy', true), false);"
            "assert.strictEqual(classes.has('akira-amoled'), false);"
            "b1.__w3sAkira.r();"
            "assert.strictEqual(b1.__w3sAkira.g('unlimitedEnergy', true), true);"
            "assert.strictEqual(classes.has('akira-amoled'), true);"
            "unsub();"
            "store['w3s-akira-patches'] = '{bad-json';"
            "listeners.storage({ key: 'w3s-akira-patches' });"
            "assert.strictEqual(b1.__w3sAkira.g('unlimitedEnergy', true), true);"
            "store = {};"
            "const { box: b2 } = mkBox();"
            f"vm.runInNewContext({boot_off!r}, b2);"
            "assert.strictEqual(b2.__w3sAkira.def(), false);"
            "assert.strictEqual(b2.__w3sAkira.g('unlimitedEnergy', true), false);"
            "b2.__w3sAkira.s({ __enabled: true });"
            "assert.strictEqual(b2.__w3sAkira.g('unlimitedEnergy', true), true);"
        )
        proc = subprocess.run(["node", "-e", node_script], capture_output=True, text=True)
        if proc.returncode != 0:
            return [f"Node vm.Script/runtime check failed:\n{proc.stderr.strip() or proc.stdout.strip()}"]
    return []


def check_release_tags() -> list[str]:
    if not (ROOT_DIR / ".git").exists():
        return []
    errors: list[str] = []
    print("\n[Release Tag Audit]")

    unmerged = subprocess.run(
        ["git", "-C", str(ROOT_DIR), "tag", "--no-merged", "HEAD"],
        capture_output=True,
        text=True,
        check=True,
    ).stdout.splitlines()
    orphans = [t.strip() for t in unmerged if re.match(r"^v\d+\.\d+\.\d+", t.strip())]
    if orphans:
        for tag in orphans:
            print(f"  MISS orphaned unmerged release tag: {tag}")
            errors.append(
                f"Orphaned release tag not reachable from HEAD: {tag} (semantic-release will collide with it)"
            )
    else:
        print("  OK   no orphaned unmerged release tags")

    merged_dev = subprocess.run(
        ["git", "-C", str(ROOT_DIR), "tag", "--merged", "HEAD", "--sort=-v:refname"],
        capture_output=True,
        text=True,
        check=True,
    ).stdout.splitlines()
    latest_dev = next((t.strip() for t in merged_dev if re.match(r"^v\d+\.\d+\.\d+-dev\.\d+$", t.strip())), None)
    if latest_dev:
        note_ref = f"refs/notes/semantic-release-{latest_dev}"
        has_note = (
            subprocess.run(
                ["git", "-C", str(ROOT_DIR), "show-ref", "--verify", "--quiet", note_ref],
                capture_output=True,
            ).returncode
            == 0
        )
        if has_note:
            note_res = subprocess.run(
                ["git", "-C", str(ROOT_DIR), "notes", f"--ref={note_ref}", "show", latest_dev],
                capture_output=True,
                text=True,
            )
            if note_res.returncode != 0:
                print(f"  MISS {note_ref} does not point at {latest_dev}")
                errors.append(f"Channel note {note_ref} does not match tag {latest_dev}")
            else:
                try:
                    parsed = json.loads(note_res.stdout)
                    if not (isinstance(parsed, dict) and isinstance(parsed.get("channels"), list)):
                        raise ValueError("missing channels list")
                    print(f"  OK   {note_ref} valid JSON ({parsed['channels']})")
                except Exception as exc:
                    print(f"  MISS malformed JSON in {note_ref}: {note_res.stdout.strip()!r}")
                    errors.append(f"Malformed channel note JSON in {note_ref}: {exc}")
        else:
            existing_notes = subprocess.run(
                ["git", "-C", str(ROOT_DIR), "for-each-ref", "--format=%(refname)", "refs/notes/semantic-release-*"],
                capture_output=True,
                text=True,
            ).stdout.splitlines()
            if existing_notes:
                print(f"  MISS {note_ref} missing for merged tag {latest_dev}")
                errors.append(
                    f"Missing channel note {note_ref} for {latest_dev} (semantic-release may collide with {latest_dev})"
                )
            else:
                print(f"  SKIP {note_ref} not fetched locally")

    return errors


def build_grouped_sections_js(specs: list[dict[str, object]]) -> str:
    grouped: dict[str, list[dict[str, object]]] = {cat: [] for cat in CATEGORY_ORDER}
    for spec in specs:
        grouped.setdefault(str(spec["category"]), []).append(spec)
    sections = []
    for cat, items in grouped.items():
        if not items:
            continue
        rendered_items = []
        for s in items:
            subs_list = []
            for sub in s.get("subs", []):
                if sub["kind"] == "bool":
                    subs_list.append(f'{{key:"{sub["key"]}",title:"{sub["title"]}",kind:"bool",def:{"!0" if sub["def"] else "!1"}}}')
                else:
                    opts = "[" + ",".join(f'{{l:"{o["l"]}",v:"{o["v"]}"}}' for o in sub["opts"]) + "]"
                    subs_list.append(f'{{key:"{sub["key"]}",title:"{sub["title"]}",kind:"choice",def:"{sub["def"]}",opts:{opts}}}')
            subs_js = "[" + ",".join(subs_list) + "]"
            rendered_items.append(
                f'{{key:"{s["key"]}",title:"{s["title"]}",desc:"{s["desc"]}",def:{"!0" if s["defaultEnabled"] else "!1"},reload:{"!0" if s["requiresReload"] else "!1"},subs:{subs_js}}}'
            )
        sections.append(f'{{cat:"{cat}",items:[{",".join(rendered_items)}]}}')
    return "[" + ",".join(sections) + "]"


def verify(target_path: Path) -> int:
    shared_ident = load_shared_ident()
    rx_by_patch = {name: load_kotlin_regexes(rel, shared_ident) for name, rel in JS_PATCH_FILES.items()}
    toggle_specs, runtime_keys, runtime_subkeys = load_akira_toggle_specs()
    snippets = load_bootstrap_snippets()
    named_dex_fps, string_dex_fps = load_dex_fingerprints()
    base_bytes = load_base_apk(target_path)

    hits: dict[str, list[str]] = {"AkiraRuntime.bootstrap": []}
    for patch, rxs in rx_by_patch.items():
        for rx in rxs:
            hits[f"{patch}.{rx}"] = []

    patched_chunks: dict[str, str] = {}
    all_chunks: dict[str, str] = {}
    css_by_name: dict[str, str] = {}
    composition_mismatches: list[str] = []
    capacitor_config_raw: str | None = None
    manifest_raw: bytes | None = None

    with zipfile.ZipFile(io.BytesIO(base_bytes)) as base:
        namelist = base.namelist()
        chunk_entries = sorted(n for n in namelist if n.startswith(CHUNKS_PREFIX) and n.endswith(".js"))
        css_entries = sorted(n for n in namelist if n.startswith(CHUNKS_PREFIX) and n.endswith(".css"))
        dex_entries = sorted(n for n in namelist if n.endswith(".dex"))

        for css_entry in css_entries:
            css_by_name[css_entry.rsplit("/", 1)[-1]] = base.read(css_entry).decode("utf-8", "replace")

        if CAPACITOR_CONFIG_PATH in namelist:
            capacitor_config_raw = base.read(CAPACITOR_CONFIG_PATH).decode("utf-8", "replace")
        if "AndroidManifest.xml" in namelist:
            manifest_raw = base.read("AndroidManifest.xml")

        bootstrap = akira_bootstrap_script(start_enabled=True, snippets=snippets)
        for entry in chunk_entries:
            name = entry.rsplit("/", 1)[-1]
            content = base.read(entry).decode("utf-8", "replace")
            changed = False

            if name.startswith("turbopack-") and name.endswith(".js"):
                content = bootstrap + content
                hits["AkiraRuntime.bootstrap"].append(name)
                changed = True

            # UnlimitedEnergyPatch
            rx_ue = rx_by_patch["UnlimitedEnergyPatch.kt"]
            en_ue = akira_enabled_expr("unlimitedEnergy")
            if "/competency-api/user-energy" in content:
                mg = rx_ue["GET_ENERGY_REGEX"].search(content)
                if mg:
                    snap = f"{mg.group(3)}({{totalEnergy:3,currentEnergy:3,nextRechargeAt:null,rechargeIntervalMinutes:480}})"
                    content = replace_match(content, mg, f"{mg.group(1)}if({en_ue})return {snap};{mg.group(2)}")
                    hits["UnlimitedEnergyPatch.kt.GET_ENERGY_REGEX"].append(name)
                    changed = True
                mc = rx_ue["CONSUME_ENERGY_REGEX"].search(content)
                if mc:
                    snap = f"{mc.group(3)}({{totalEnergy:3,currentEnergy:3,nextRechargeAt:null,rechargeIntervalMinutes:480}})"
                    content = replace_match(
                        content,
                        mc,
                        f"{mc.group(1)}if({en_ue})return{{success:!0,snapshot:{snap}}};{mc.group(2)}",
                    )
                    hits["UnlimitedEnergyPatch.kt.CONSUME_ENERGY_REGEX"].append(name)
                    changed = True

            if "Get unlimited energy!" in content:
                mp = rx_ue["ENERGY_PAGE_REGEX"].search(content)
                if mp:
                    content = replace_match(
                        content,
                        mp,
                        f"{mp.group(1)}(!{en_ue}&&{mp.group(3)}){mp.group(4)}(!{en_ue}&&{mp.group(2)})",
                    )
                    hits["UnlimitedEnergyPatch.kt.ENERGY_PAGE_REGEX"].append(name)
                    changed = True

            if "EnergyTopBarBatteryIcon" in content:
                mt = rx_ue["TOPBAR_ENERGY_REGEX"].search(content)
                if mt:
                    content = replace_match(
                        content,
                        mt,
                        f'key:"energy",label:"Energy",href:"/energy",icon:{en_ue}?{mt.group(3)}:({mt.group(1)}),value:{en_ue}?{mt.group(5)}:({mt.group(4)})',
                    )
                    hits["UnlimitedEnergyPatch.kt.TOPBAR_ENERGY_REGEX"].append(name)
                    changed = True
                mh = rx_ue["CURRICULUM_HEADER_ENERGY_REGEX"].search(content)
                if mh:
                    content = replace_match(content, mh, f"({en_ue}?{mh.group(1)}:({mh.group(0)}))")
                    hits["UnlimitedEnergyPatch.kt.CURRICULUM_HEADER_ENERGY_REGEX"].append(name)
                    changed = True

            if "Energy charges" in content:
                mpr = rx_ue["PROFILE_ENERGY_REGEX"].search(content)
                if mpr:
                    content = replace_match(content, mpr, f"{mpr.group(1)}({en_ue}?{mpr.group(3)}:({mpr.group(2)}))")
                    hits["UnlimitedEnergyPatch.kt.PROFILE_ENERGY_REGEX"].append(name)
                    changed = True

            # UnlockCurriculumMapPatch
            rx_uc = rx_by_patch["UnlockCurriculumMapPatch.kt"]
            en_uc = akira_enabled_expr("unlockCurriculum")
            if "resolveCurriculumAvailability" in content:
                ma = rx_uc["AVAILABILITY_REGEX"].search(content)
                if ma:
                    content = replace_match(content, ma, f"{ma.group(1)}({en_uc}||!{ma.group(2)}){ma.group(3)}")
                    hits["UnlockCurriculumMapPatch.kt.AVAILABILITY_REGEX"].append(name)
                    changed = True
            if "UNLOCK ALL ACTIVITIES" in content:
                mo = rx_uc["OVERVIEW_UPSELL_REGEX"].search(content)
                if mo:
                    content = replace_match(content, mo, f"{mo.group(1)}(!{en_uc}&&{mo.group(2)}){mo.group(3)}")
                    hits["UnlockCurriculumMapPatch.kt.OVERVIEW_UPSELL_REGEX"].append(name)
                    changed = True

            # BypassForcedUpdatesPatch
            rx_bu = rx_by_patch["BypassForcedUpdatesPatch.kt"]
            en_bu = akira_enabled_expr("bypassForcedUpdates")
            if "W3SAppUpdateProvider" in content:
                mu = rx_bu["MIN_CLIENT_BUILD_GATE_REGEX"].search(content)
                if mu:
                    content = replace_match(content, mu, f"!{en_bu}&&{mu.group(1)}&&{mu.group(2)}")
                    hits["BypassForcedUpdatesPatch.kt.MIN_CLIENT_BUILD_GATE_REGEX"].append(name)
                    changed = True
            if "prepareChapterReview" in content:
                mr = rx_bu["IN_APP_REVIEW_PREPARE_REGEX"].search(content)
                if mr:
                    content = replace_match(content, mr, f"{mr.group(1)}!{en_bu}&&{mr.group(2)}")
                    hits["BypassForcedUpdatesPatch.kt.IN_APP_REVIEW_PREPARE_REGEX"].append(name)
                    changed = True

            # DisableTelemetryPatch (WebView GTM)
            rx_tm = rx_by_patch["DisableTelemetryPatch.kt"]
            if "GTM-KTCFC3S" in content:
                m_gtm = rx_tm["GTM_INIT_REGEX"].search(content)
                if m_gtm:
                    content = replace_match(content, m_gtm, f"{m_gtm.group(1)}{m_gtm.group(3)}")
                    hits["DisableTelemetryPatch.kt.GTM_INIT_REGEX"].append(name)
                    changed = True

            # HideUpgradePromptsPatch
            rx_hu = rx_by_patch["HideUpgradePromptsPatch.kt"]
            en_hu = akira_enabled_expr("hideUpgradePrompts")
            if "StreakDayCounter" in content and "freezeAvailable" in content:
                ms = rx_hu["STREAK_FREEZE_UPSELL_REGEX"].search(content)
                if ms:
                    content = replace_match(content, ms, f"{ms.group(1)}({en_hu}||{ms.group(2)}){ms.group(3)}")
                    hits["HideUpgradePromptsPatch.kt.STREAK_FREEZE_UPSELL_REGEX"].append(name)
                    changed = True
            if "Go unlimited" in content:
                md = rx_hu["DUEL_GO_UNLIMITED_REGEX"].search(content)
                if md:
                    content = replace_match(content, md, f"{md.group(1)}!{en_hu}&&{md.group(2)}{md.group(3)}")
                    hits["HideUpgradePromptsPatch.kt.DUEL_GO_UNLIMITED_REGEX"].append(name)
                    changed = True
            if "Unlock quests" in content:
                mdq = rx_hu["DAILY_QUESTS_UPSELL_REGEX"].search(content)
                if mdq:
                    content = replace_match(content, mdq, f"!{en_hu}&&{mdq.group(1)}")
                    hits["HideUpgradePromptsPatch.kt.DAILY_QUESTS_UPSELL_REGEX"].append(name)
                    changed = True
            if "redirectWebToPathfinderBilling" in content and "ChevronRightIcon" in content and '"Billing"' in content:
                msb = rx_hu["SETTINGS_BILLING_BUTTON_REGEX"].search(content)
                if msb:
                    content = replace_match(content, msb, f"!{en_hu}&&{msb.group(1)}")
                    hits["HideUpgradePromptsPatch.kt.SETTINGS_BILLING_BUTTON_REGEX"].append(name)
                    changed = True

            # CopyCodeButtonPatch
            rx_cc = rx_by_patch["CopyCodeButtonPatch.kt"]
            en_cc = akira_enabled_expr("copyCodeButton")
            if "QUESTION_CODE_BLOCK_CSS" in content and "question-code-theme question-code-block" in content:
                mcc = rx_cc["CODE_PANEL_AND_BLOCK_REGEX"].search(content)
                if mcc:
                    panel_fn, ch_arg, _, cls_arg, bcls_arg, jsx_m, cn_m, p_cls, css_v, blk_fn, code_a, blbl_a, bcls_a, pr_a, lg_a, wr_a, nl_v, nl_f, hl_v, r_m, hl_f = (
                        mcc.group(i) for i in range(1, 22)
                    )
                    rep_cc = (
                        f'function {panel_fn}({{children:{ch_arg},label:__lbl="CODE",className:{cls_arg},bodyClassName:{bcls_arg},copyText:__cp}}){{'
                        f'let __ref=(0,{r_m}.useRef)(null),[__ok,__setOk]=(0,{r_m}.useState)(!1),'
                        f'__fb=(__t,__done)=>{{try{{let __ta=document.createElement("textarea");__ta.value=__t,__ta.style.cssText="position:fixed;left:-9999px;opacity:0",document.body.appendChild(__ta),__ta.select(),document.execCommand("copy"),__ta.remove(),__done()}}catch{{}}}},'
                        f'__copy=()=>{{let __t="string"==typeof __cp?__cp:__ref.current?.querySelector("pre,code")?.innerText||"";if(!__t)return;let __done=()=>{{__setOk(!0),window.setTimeout(()=>__setOk(!1),1400)}};navigator.clipboard?.writeText?navigator.clipboard.writeText(__t).then(__done,()=>__fb(__t,__done)):__fb(__t,__done)}};'
                        f'return(0,{jsx_m}.jsxs)("div",{{ref:__ref,className:(0,{cn_m}.cn)("question-code-theme question-code-block {p_cls}",{cls_arg}),'
                        f'children:[(0,{jsx_m}.jsx)("style",{{dangerouslySetInnerHTML:{{__html:{css_v}}}}}),'
                        f'(0,{jsx_m}.jsxs)("div",{{className:"flex items-center gap-2.5 bg-[color:var(--browser-chrome-bg)] px-2.5 py-1",'
                        f'children:[(0,{jsx_m}.jsx)("div",{{className:"flex-1"}}),'
                        f'__lbl&&(0,{jsx_m}.jsx)("div",{{className:"rounded-full bg-[color:var(--browser-chrome-url-bg)] px-2.5 py-[2px]",'
                        f'children:(0,{jsx_m}.jsx)("span",{{className:"block truncate font-mono text-[10px] leading-4 text-[color:var(--browser-chrome-url-text)]",children:__lbl}})}}),'
                        f'{en_cc}&&(0,{jsx_m}.jsx)("button",{{type:"button",onClick:__copy,"aria-label":"Copy code",'
                        f'className:"rounded-full bg-[color:var(--browser-chrome-url-bg)] px-2.5 py-[2px] font-mono text-[10px] leading-4 text-[color:var(--browser-chrome-url-text)] active:opacity-70",'
                        f'children:__ok?"COPIED":"COPY"}})]}}),'
                        f'(0,{jsx_m}.jsx)("div",{{className:(0,{cn_m}.cn)("overflow-auto p-3 font-mono text-sm leading-6 text-[color:var(--code-viewer-text)]",{bcls_arg}),children:{ch_arg}}})]}})}}'
                        f'function {blk_fn}({{code:{code_a},label:{blbl_a}="CODE",className:{bcls_a},pretty:{pr_a}=!0,language:{lg_a},wrap:{wr_a}=!0}}){{'
                        f'let {nl_v}={nl_f}({lg_a}),{hl_v}=(0,{r_m}.useMemo)(()=>{hl_f}({code_a},{pr_a},{nl_v}),[{code_a},{pr_a},{nl_v}]);'
                        f'return(0,{jsx_m}.jsx)({panel_fn},{{label:{blbl_a},className:{bcls_a},bodyClassName:"p-0",copyText:{code_a},'
                    )
                    content = replace_match(content, mcc, rep_cc)
                    hits["CopyCodeButtonPatch.kt.CODE_PANEL_AND_BLOCK_REGEX"].append(name)
                    changed = True

            # QuizStudyHelperPatch
            rx_qh = rx_by_patch["QuizStudyHelperPatch.kt"]
            en_qh = akira_enabled_expr("quizStudyHelper")
            if "isAnswerRevealed:" in content and "Wrong Answer" in content:
                m_ft = rx_qh["QUIZ_FOOTER_PRE_SUBMIT_REGEX"].search(content)
                if m_ft:
                    p1, st_a, lw_a, slw_a, sa_a, jsx_m, post_b = (m_ft.group(i) for i in range(1, 8))
                    pre_bar = (
                        f'{en_qh}&&("disabled"==={st_a}||"enabled"==={st_a})&&({sa_a}||{slw_a}&&{lw_a})&&'
                        f'(0,{jsx_m}.jsxs)("div",{{className:"flex w-full items-center justify-end gap-1",children:['
                        f'{sa_a}&&(0,{jsx_m}.jsx)("button",{{type:"button",onClick:{sa_a},className:"rounded-sm bg-transparent px-3 py-1",children:(0,{jsx_m}.jsx)("p",{{className:"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]",children:"Fill answer"}})}}),'
                        f'{slw_a}&&{lw_a}&&(0,{jsx_m}.jsx)("button",{{type:"button",onClick:{lw_a},className:"rounded-sm bg-transparent px-3 py-1",children:(0,{jsx_m}.jsx)("p",{{className:"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]",children:"Learn why"}})}})]}}),'
                    )
                    content = replace_match(content, m_ft, f"{p1}{pre_bar}{post_b}")
                    hits["QuizStudyHelperPatch.kt.QUIZ_FOOTER_PRE_SUBMIT_REGEX"].append(name)
                    changed = True
            if "isAnswerRevealed:" in content and "onShowAnswer:" in content:
                m_rs = rx_qh["QUIZ_RESET_SETTERS_REGEX"].search(content)
                if m_rs:
                    orig, set_s, set_m, set_o, set_b = m_rs.group(1), m_rs.group(6), m_rs.group(7), m_rs.group(8), m_rs.group(9)
                    fill_fn = (
                        f'{orig},__akiraFill=(__q,__iI)=>{{'
                        f'if("fill-in-blank"===__q.type)return {set_b}(__iI(__q)),!0;'
                        f'if("multiple-choice"===__q.type)return __q.correctAnswers?{set_m}([...__q.correctAnswers]):{set_s}(__q.correctAnswer),!0;'
                        f'if("locate-error-line"===__q.type)return {set_s}(__q.correctAnswer),!0;'
                        f'if("spot-the-error"===__q.type)return {set_s}(__q.correctTokenIndex),!0;'
                        f'if("put-in-order"===__q.type)return {set_o}([...__q.correctOrder]),!0;'
                        f'return!1}}'
                    )
                    content = replace_match(content, m_rs, fill_fn)
                    hits["QuizStudyHelperPatch.kt.QUIZ_RESET_SETTERS_REGEX"].append(name)
                    changed = True
                m_sa = rx_qh["QUIZ_ON_SHOW_ANSWER_REGEX"].search(content)
                if m_sa:
                    p1, hc_v, rw_f, stk, q_v, rev_v, sb_f, dr_r, sr_f, fb_f, bl_v = (m_sa.group(i) for i in range(1, 12))
                    h_js = (
                        f'"lesson"!=={q_v}.type?()=>{{'
                        f'if(!{hc_v}){{__akiraFill({q_v},{fb_f});return}}'
                        f'if("fill-in-blank"==={q_v}.type){{if({rev_v}){{{sb_f}({dr_r}.current),{sr_f}(!1);return}}{dr_r}.current={bl_v},{sb_f}({fb_f}({q_v})),{sr_f}(!0);return}}'
                        f'if({rev_v}){{{rw_f}(),{sr_f}(!1);return}}'
                        f'__akiraFill({q_v},{fb_f}),{sr_f}(!0)}}:void 0'
                    )
                    content = replace_match(content, m_sa, f"{p1}({en_qh}?{h_js}:({stk}))")
                    hits["QuizStudyHelperPatch.kt.QUIZ_ON_SHOW_ANSWER_REGEX"].append(name)
                    changed = True

            # SkipOnboardingToursPatch
            rx_st = rx_by_patch["SkipOnboardingToursPatch.kt"]
            en_st = akira_enabled_expr("skipOnboardingTours")
            if "HOME_TOUR_SEEN_PREFIX" in content and "useEffect" in content:
                m_ht = rx_st["HOME_TOUR_EFFECT_REGEX"].search(content)
                if m_ht:
                    content = replace_match(content, m_ht, f"{m_ht.group(1)}{en_st}||{m_ht.group(2)}{m_ht.group(3)}")
                    hits["SkipOnboardingToursPatch.kt.HOME_TOUR_EFFECT_REGEX"].append(name)
                    changed = True
            if "CHEST_DIALOG_SEEN_PREFIX" in content and "WELCOME_CHEST_SEEN_PREFIX" in content:
                m_mc = rx_st["MAP_CHEST_DIALOG_REGEX"].search(content)
                if m_mc:
                    content = replace_match(content, m_mc, f"{m_mc.group(1)}if({en_st})return;{m_mc.group(2)}")
                    hits["SkipOnboardingToursPatch.kt.MAP_CHEST_DIALOG_REGEX"].append(name)
                    changed = True
            if "duelIntroSeen" in content and "STORAGE_KEYS" in content:
                m_di = rx_st["DUEL_INTRO_MODAL_REGEX"].search(content)
                if m_di:
                    content = replace_match(content, m_di, f"{m_di.group(1)}!{en_st}&&{m_di.group(2)}{m_di.group(3)}")
                    hits["SkipOnboardingToursPatch.kt.DUEL_INTRO_MODAL_REGEX"].append(name)
                    changed = True
            if "/curriculum/league-welcome" in content and "returningFromCurriculumAutoWalk" in content:
                m_lw = rx_st["LEAGUE_WELCOME_REDIRECT_REGEX"].search(content)
                if m_lw:
                    en_lw = akira_enabled_expr("skipOnboardingTours.skipLeagueWelcome")
                    content = replace_match(content, m_lw, f"{m_lw.group(1)}(({en_st}&&{en_lw})||{m_lw.group(2)}){m_lw.group(3)}")
                    hits["SkipOnboardingToursPatch.kt.LEAGUE_WELCOME_REDIRECT_REGEX"].append(name)
                    changed = True

            # UnlockAdventCalendarPatch (1.0.11+)
            rx_ad = rx_by_patch["UnlockAdventCalendarPatch.kt"]
            en_ad = akira_enabled_expr("unlockAdventCalendar")
            if "w3s-advent-dev-date" in content:
                m_ad1 = rx_ad["ADVENT_DEV_DATE_REGEX"].search(content)
                if m_ad1:
                    content = replace_match(content, m_ad1, f"{m_ad1.group(1)}!{en_ad}&&{m_ad1.group(2)}{m_ad1.group(3)}")
                    hits["UnlockAdventCalendarPatch.kt.ADVENT_DEV_DATE_REGEX"].append(name)
                    changed = True
            if "isAdventVisible" in content and "getAdventDecemberDay" in content:
                m_ad2 = rx_ad["ADVENT_DECEMBER_DAY_REGEX"].search(content)
                if m_ad2:
                    content = replace_match(
                        content,
                        m_ad2,
                        f"{m_ad2.group(1)}{m_ad2.group(3)}?({en_ad}?Math.min(24,{m_ad2.group(2)}.getDate()):null):{m_ad2.group(4)}",
                    )
                    hits["UnlockAdventCalendarPatch.kt.ADVENT_DECEMBER_DAY_REGEX"].append(name)
                    changed = True
            if "ADVENT_DAYS" in content and '"frozen"' in content:
                m_ad3 = rx_ad["ADVENT_DOOR_STATE_REGEX"].search(content)
                if m_ad3:
                    content = replace_match(
                        content,
                        m_ad3,
                        f'{m_ad3.group(1)}({en_ad}?({m_ad3.group(4)}?"open":"today"):({m_ad3.group(5)})){m_ad3.group(6)}',
                    )
                    hits["UnlockAdventCalendarPatch.kt.ADVENT_DOOR_STATE_REGEX"].append(name)
                    changed = True

            # EnableDeveloperToolsPatch
            rx_dt = rx_by_patch["EnableDeveloperToolsPatch.kt"]
            en_dt = akira_enabled_expr("enableDevTools")
            if "isDebugToolsEnv" in content:
                mdb = rx_dt["DEBUG_TOOLS_ENV_REGEX"].search(content)
                if mdb:
                    content = replace_match(
                        content,
                        mdb,
                        f"function {mdb.group(1)}({mdb.group(2)}){{return {en_dt}||{mdb.group(3)}}}",
                    )
                    hits["EnableDeveloperToolsPatch.kt.DEBUG_TOOLS_ENV_REGEX"].append(name)
                    changed = True
            if '"w3s-map-debug"' in content and "debugMap:" in content:
                mmd = rx_dt["MAP_DEBUG_OVERLAY_REGEX"].search(content)
                if mmd:
                    en_md = akira_enabled_expr("enableDevTools.mapDebug", default_enabled=False)
                    content = replace_match(content, mmd, f"{mmd.group(1)}(({en_dt}&&{en_md})||{mmd.group(2)}){mmd.group(3)}")
                    hits["EnableDeveloperToolsPatch.kt.MAP_DEBUG_OVERLAY_REGEX"].append(name)
                    changed = True

            # FastStartupPatch
            rx_fs = rx_by_patch["FastStartupPatch.kt"]
            en_fs = akira_enabled_expr("fastStartup", default_enabled=False)
            if "Fetching initial W3SConfig" in content:
                mfs = rx_fs["CONFIG_INIT_REGEX"].search(content)
                if mfs:
                    init_fn, base_v, load_base, api_v, fetch_api, cache_v, load_cache = (
                        mfs.group(i) for i in range(1, 8)
                    )
                    rep = (
                        f"async function {init_fn}(){{"
                        f"let {base_v}=await {load_base}();"
                        f"if({en_fs}){{let {cache_v}=await {load_cache}();if({cache_v})return {fetch_api}({base_v}).catch(()=>{{}}),{cache_v}}}"
                        f"let {api_v}=await {fetch_api}({base_v});if({api_v})return {api_v};"
                        f"let {cache_v}=await {load_cache}();return {cache_v}||{base_v}}}"
                    )
                    content = replace_match(content, mfs, rep)
                    hits["FastStartupPatch.kt.CONFIG_INIT_REGEX"].append(name)
                    changed = True

            # DisablePushPromptsPatch
            rx_dp = rx_by_patch["DisablePushPromptsPatch.kt"]
            en_dp = akira_enabled_expr("disablePushPrompts")
            if "Requesting push notification permissions" in content:
                mdp = rx_dp["PUSH_PERMISSION_EFFECT_REGEX"].search(content)
                if mdp:
                    content = replace_match(content, mdp, f"{mdp.group(1)}if({en_dp})return;{mdp.group(2)}")
                    hits["DisablePushPromptsPatch.kt.PUSH_PERMISSION_EFFECT_REGEX"].append(name)
                    changed = True
            if "syncReminders" in content and "cancelLocalNotifications" in content:
                mlr = rx_dp["LOCAL_REMINDERS_SYNC_REGEX"].search(content)
                if mlr:
                    content = replace_match(content, mlr, f"{mlr.group(1)}{en_dp}||{mlr.group(4)}{mlr.group(5)}")
                    hits["DisablePushPromptsPatch.kt.LOCAL_REMINDERS_SYNC_REGEX"].append(name)
                    changed = True

            # AmoledDarkThemePatch (StatusBar multi-palette + live sync)
            rx_am = rx_by_patch["AmoledDarkThemePatch.kt"]
            en_am = akira_enabled_expr("amoledDarkTheme")
            pal_am = akira_string_expr("amoledDarkTheme.palette", "amoled")
            color_map_js = "{" + ",".join(f'{p["id"]}:"{p["baseHex"]}"' for p in DARK_THEME_PALETTES) + "}"
            if "StatusBar" in content and '"#2c2c2c"' in content:
                m_am = rx_am["STATUS_BAR_DARK_COLOR_REGEX"].search(content)
                if m_am:
                    fn_name, state_var = m_am.group(2), m_am.group(4)
                    color_expr = f'({en_am}?({color_map_js}[{pal_am}]||"#000000"):"#2c2c2c")'
                    sub_hook = f';{fn_name}.__a||globalThis.__w3sAkira?.sub&&({fn_name}.__a=globalThis.__w3sAkira.sub(()=>({fn_name}({state_var}.dark))))'
                    content = replace_match(
                        content,
                        m_am,
                        f"{m_am.group(1)}{color_expr}{m_am.group(5)}{sub_hook}{m_am.group(7)}",
                    )
                    hits["AmoledDarkThemePatch.kt.STATUS_BAR_DARK_COLOR_REGEX"].append(name)
                    changed = True

            # DefaultStartTabPatch
            rx_ds = rx_by_patch["DefaultStartTabPatch.kt"]
            en_ds = akira_enabled_expr("defaultStartTab")
            rt_ds = akira_string_expr("defaultStartTab.route", "/home")
            if "fetchAuthSession" in content and 'replace("/home")' in content:
                m_ds = rx_ds["COLD_START_HOME_REDIRECT_REGEX"].search(content)
                if m_ds:
                    allowed_js = '["/home","/duel","/daily-quests","/league","/profile","/advent"]'
                    target_expr = f'((__r=>{en_ds}&&{allowed_js}.includes(__r)?__r:"/home")(String({rt_ds})))'
                    content = replace_match(content, m_ds, f"{m_ds.group(1)}{target_expr}{m_ds.group(3)}")
                    hits["DefaultStartTabPatch.kt.COLD_START_HOME_REDIRECT_REGEX"].append(name)
                    changed = True

            # CleanTopBarPatch (+ verify order-independent composition with UnlimitedEnergyPatch)
            rx_ct = rx_by_patch["CleanTopBarPatch.kt"]
            en_ct = akira_enabled_expr("cleanTopBar")
            hx_ct = akira_enabled_expr("cleanTopBar.hideXp", default_enabled=False)
            hs_ct = akira_enabled_expr("cleanTopBar.hideStreak", default_enabled=True)
            he_ct = akira_enabled_expr("cleanTopBar.hideEnergy", default_enabled=False)
            if "EnergyTopBarBatteryIcon" in content and "useAuthenticator" in content and "useState" in content:
                m_ctl = rx_ct["TOPBAR_LIVE_HOOK_REGEX"].search(content)
                if m_ctl:
                    react_m = m_ctl.group(3)
                    live_hook = f"let __akiraTopRt=globalThis.__w3sAkira;(0,{react_m}.useSyncExternalStore)(__akiraTopRt?.sub||(()=>()=>{{}}),__akiraTopRt?.snap||(()=>null),__akiraTopRt?.snap||(()=>null));"
                    content = replace_match(content, m_ctl, f"{m_ctl.group(1)}{live_hook}{m_ctl.group(2)}")
                    hits["CleanTopBarPatch.kt.TOPBAR_LIVE_HOOK_REGEX"].append(name)
                    changed = True
            if "EnergyTopBarBatteryIcon" in content and "flex w-full flex-col gap-1" in content:
                m_ct = rx_ct["TOPBAR_STATS_ARRAY_END_REGEX"].search(content)
                if m_ct:
                    ct_rep = (
                        f'{m_ct.group(1)}.filter(__i=>!({en_ct}&&("xp"===__i.key&&{hx_ct}||"streak"===__i.key&&{hs_ct}||"energy"===__i.key&&{he_ct})))'
                        f"{m_ct.group(2)}"
                    )
                    content = replace_match(content, m_ct, ct_rep)
                    hits["CleanTopBarPatch.kt.TOPBAR_STATS_ARRAY_END_REGEX"].append(name)
                    changed = True
                    # Cross-check reverse order (CleanTopBar -> UnlimitedEnergy) on original chunk text
                    raw_orig = base.read(entry).decode("utf-8", "replace")
                    rev_text = raw_orig
                    m_ctl_rev = rx_ct["TOPBAR_LIVE_HOOK_REGEX"].search(rev_text)
                    if m_ctl_rev:
                        rm = m_ctl_rev.group(3)
                        lh = f"let __akiraTopRt=globalThis.__w3sAkira;(0,{rm}.useSyncExternalStore)(__akiraTopRt?.sub||(()=>()=>{{}}),__akiraTopRt?.snap||(()=>null),__akiraTopRt?.snap||(()=>null));"
                        rev_text = replace_match(rev_text, m_ctl_rev, f"{m_ctl_rev.group(1)}{lh}{m_ctl_rev.group(2)}")
                    m_ct_rev = rx_ct["TOPBAR_STATS_ARRAY_END_REGEX"].search(rev_text)
                    if m_ct_rev:
                        rev_text = replace_match(
                            rev_text,
                            m_ct_rev,
                            f'{m_ct_rev.group(1)}.filter(__i=>!({en_ct}&&("xp"===__i.key&&{hx_ct}||"streak"===__i.key&&{hs_ct}||"energy"===__i.key&&{he_ct}))){m_ct_rev.group(2)}',
                        )
                    mt_rev = rx_ue["TOPBAR_ENERGY_REGEX"].search(rev_text)
                    if mt_rev:
                        rev_text = replace_match(
                            rev_text,
                            mt_rev,
                            f'key:"energy",label:"Energy",href:"/energy",icon:{en_ue}?{mt_rev.group(3)}:({mt_rev.group(1)}),value:{en_ue}?{mt_rev.group(5)}:({mt_rev.group(4)})',
                        )
                    else:
                        composition_mismatches.append(f"{name}: TOPBAR_ENERGY_REGEX failed after CleanTopBar")
                    mh_rev = rx_ue["CURRICULUM_HEADER_ENERGY_REGEX"].search(rev_text)
                    if mh_rev:
                        rev_text = replace_match(rev_text, mh_rev, f"({en_ue}?{mh_rev.group(1)}:({mh_rev.group(0)}))")
                    if rev_text != content:
                        composition_mismatches.append(f"{name}: UnlimitedEnergy <-> CleanTopBar order mismatch")

            # ReduceMotionPatch (instant Lynx map snap)
            rx_rm = rx_by_patch["ReduceMotionPatch.kt"]
            if "sceneBridge" in content and "autoMoveToLesson" in content and "snapLynxToLesson" in content:
                m_rm = rx_rm["MAP_AUTO_MOVE_REGEX"].search(content)
                if m_rm:
                    en_rm = akira_enabled_expr("reduceMotion", default_enabled=False)
                    en_sn = akira_enabled_expr("reduceMotion.instantMapSnap")
                    content = replace_match(
                        content,
                        m_rm,
                        f"{m_rm.group(1)}(({en_rm}&&{en_sn})?this.snapLynxToLesson({m_rm.group(2)}):{m_rm.group(3)})",
                    )
                    hits["ReduceMotionPatch.kt.MAP_AUTO_MOVE_REGEX"].append(name)
                    changed = True

            # InstantDialoguePatch
            rx_id = rx_by_patch["InstantDialoguePatch.kt"]
            en_id = akira_enabled_expr("instantDialogue", default_enabled=False)
            if "TypewriterDialog" in content and "punctuationPauseMs" in content:
                m_id = rx_id["TYPEWRITER_ENABLED_REGEX"].search(content)
                if m_id:
                    content = replace_match(content, m_id, f"{m_id.group(1)}!{en_id}&&{m_id.group(2)}{m_id.group(3)}")
                    hits["InstantDialoguePatch.kt.TYPEWRITER_ENABLED_REGEX"].append(name)
                    changed = True

            # CustomizeNavigationBarPatch
            rx_cn = rx_by_patch["CustomizeNavigationBarPatch.kt"]
            en_cn = akira_enabled_expr("focusNavigation")
            hc_cn = f"({en_cn}&&{akira_enabled_expr('focusNav.clash')})"
            hl_cn = f"({en_cn}&&{akira_enabled_expr('focusNav.league')})"
            hcert_cn = f"({en_cn}&&{akira_enabled_expr('focusNav.certs')})"
            if "Home / Learning path" in content and "Code Clash" in content and "Leaderboard" in content:
                m_nb = rx_cn["BOTTOM_TAB_BAR_REGEX"].search(content)
                if m_nb:
                    rep_nb = (
                        f"{m_nb.group(1)}({hc_cn}?null:({m_nb.group(2)})){m_nb.group(6)}"
                        f"{m_nb.group(8)}?null:({hl_cn}?({hc_cn}?null:({m_nb.group(3)}?{m_nb.group(5)}:null)):{m_nb.group(9)})"
                    )
                    content = replace_match(content, m_nb, rep_nb)
                    hits["CustomizeNavigationBarPatch.kt.BOTTOM_TAB_BAR_REGEX"].append(name)
                    changed = True
            if "ClashTabIcon" in content and "LeaderboardTabIcon" in content and "getPathfinderExamsUrl" in content:
                m_sn = rx_cn["SIDE_NAV_REGEX"].search(content)
                if m_sn:
                    rep_sn = (
                        f"{m_sn.group(1)}({hc_cn}?null:({m_sn.group(2)})),"
                        f"({hl_cn}?null:({m_sn.group(3)})),"
                        f"({hc_cn}?null:{m_sn.group(4)})"
                        f"{m_sn.group(5)}"
                        f"({hcert_cn}?null:{m_sn.group(6)})"
                    )
                    content = replace_match(content, m_sn, rep_sn)
                    hits["CustomizeNavigationBarPatch.kt.SIDE_NAV_REGEX"].append(name)
                    changed = True

            # MuteDuelMusicPatch
            rx_mm = rx_by_patch["MuteDuelMusicPatch.kt"]
            en_mm = akira_enabled_expr("muteDuelMusic", default_enabled=False)
            if "duelMusicMuted" in content and "STORAGE_KEYS" in content:
                m_mm = rx_mm["DUEL_MUSIC_DEFAULT_REGEX"].search(content)
                if m_mm:
                    rep_mm = f'{m_mm.group(1)}null==={m_mm.group(2)}?{en_mm}:"true"==={m_mm.group(2)}{m_mm.group(4)}{en_mm}{m_mm.group(5)}'
                    content = replace_match(content, m_mm, rep_mm)
                    hits["MuteDuelMusicPatch.kt.DUEL_MUSIC_DEFAULT_REGEX"].append(name)
                    changed = True

            # RememberLessonPositionPatch
            rx_rl = rx_by_patch["RememberLessonPositionPatch.kt"]
            en_rl = akira_enabled_expr("rememberLessonPosition")
            if "LAST_VISITED_LESSON_PREFIX" in content and "autoMoveToLesson" in content:
                save_matches = list(rx_rl["SAVE_LAST_VISITED_REGEX"].finditer(content))
                if save_matches:
                    parts: list[str] = []
                    cur = 0
                    for ms in save_matches:
                        parts.append(content[cur : ms.start()])
                        parts.append(f"{ms.group(1)}(!{en_rl}&&{ms.group(2)})||{ms.group(3)}")
                        cur = ms.end()
                        hits["RememberLessonPositionPatch.kt.SAVE_LAST_VISITED_REGEX"].append(name)
                    parts.append(content[cur:])
                    content = "".join(parts)
                    changed = True
            if "LAST_VISITED_LESSON_PREFIX" in content and "snapLynxToLesson" in content:
                m_rs = rx_rl["RESTORE_LAST_VISITED_REGEX"].search(content)
                if m_rs:
                    content = replace_match(content, m_rs, f"{m_rs.group(1)}({en_rl}||{m_rs.group(2)}){m_rs.group(3)}")
                    hits["RememberLessonPositionPatch.kt.RESTORE_LAST_VISITED_REGEX"].append(name)
                    changed = True

            # SkipCompletionScreensPatch
            rx_sc = rx_by_patch["SkipCompletionScreensPatch.kt"]
            en_sc = akira_enabled_expr("skipCompletionScreens")
            if "returningFromCurriculumAutoWalk" in content and "Collect XP" in content:
                m_sc = rx_sc["AUTO_COLLECT_COMPLETION_REGEX"].search(content)
                if m_sc:
                    auto_hook = (
                        f"let __akiraAuto=(0,{m_sc.group(7)}.useRef)(!1);"
                        f"(0,{m_sc.group(7)}.useEffect)(()=>{{"
                        f"if({en_sc}&&!__akiraAuto.current&&null!=={m_sc.group(4)}&&!{m_sc.group(5)}&&!{m_sc.group(3)}){{"
                        f"__akiraAuto.current=!0,{m_sc.group(2)}()}}"
                        f"}},[{m_sc.group(4)},{m_sc.group(5)},{m_sc.group(3)}]);"
                    )
                    rep_sc = (
                        f"{m_sc.group(1)}{auto_hook}{m_sc.group(6)}"
                        f"if({en_sc})return {m_sc.group(9)}(100),void {m_sc.group(10)}(!0);"
                        f"{m_sc.group(8)}"
                        f"if({en_sc})return {m_sc.group(13)}({m_sc.group(11)}),void {m_sc.group(14)}(!0);"
                        f"{m_sc.group(12)}"
                    )
                    content = replace_match(content, m_sc, rep_sc)
                    hits["SkipCompletionScreensPatch.kt.AUTO_COLLECT_COMPLETION_REGEX"].append(name)
                    changed = True

            # CustomTextSizePatch
            rx_tz = rx_by_patch["CustomTextSizePatch.kt"]
            en_tz = akira_enabled_expr("customTextSize")
            sc_tz = akira_string_expr("customTextSize.scale", "1.15")
            if "[TextZoom] failed to apply cap" in content:
                m_tz = rx_tz["TEXT_ZOOM_EFFECT_REGEX"].search(content)
                if m_tz:
                    cap_m, tz_p = m_tz.group(3), m_tz.group(4)
                    rep_tz = (
                        f"function(){{"
                        f"if(!{cap_m}.Capacitor.isNativePlatform())return()=>{{}};"
                        f"let __p={cap_m}.Capacitor.getPlatform(),"
                        f"__apply=async()=>{{"
                        f"try{{"
                        f"if(!{en_tz}){{"
                        f'if("ios"===__p){{let{{value:__v}}=await {tz_p}.getPreferred();await {tz_p}.set({{value:Math.min(__v,1.2)}})}}'
                        f"else await {tz_p}.set({{value:1}});return}}"
                        f"let __sc=String({sc_tz});"
                        f'if("system"===__sc){{let{{value:__v}}=await {tz_p}.getPreferred();await {tz_p}.set({{value:__v}});return}}'
                        f"let __n=Number(__sc);"
                        f"await {tz_p}.set({{value:Number.isFinite(__n)&&__n>=.75&&__n<=1.5?__n:1.15}})"
                        f'}}catch(__e){{console.warn("[TextZoom] failed to apply scale",__e)}}}};'
                        f'__apply();let __vis=()=>{{ "visible"===document.visibilityState&&__apply() }},'
                        f"__unsub=globalThis.__w3sAkira?.sub(__apply);"
                        f'return document.addEventListener("visibilitychange",__vis),'
                        f'()=>{{document.removeEventListener("visibilitychange",__vis),__unsub?.()}}}}()'
                    )
                    content = replace_match(content, m_tz, rep_tz)
                    hits["CustomTextSizePatch.kt.TEXT_ZOOM_EFFECT_REGEX"].append(name)
                    changed = True

            # JsChunkWorkspace preserved storage keys across sign-out
            rx_ws = rx_by_patch["JsChunkEngine.kt"]
            if "HAPTICS_ENABLED_PREFIX" in content and "localStorage.clear" in content:
                ml1 = rx_ws["LOGOUT_PRESERVE_ARRAY_REGEX"].search(content)
                if ml1:
                    content = replace_match(
                        content,
                        ml1,
                        f'{ml1.group(1)},"w3s-akira-patches","w3s-duel-music-muted"{ml1.group(2)}',
                    )
                    hits["JsChunkEngine.kt.LOGOUT_PRESERVE_ARRAY_REGEX"].append(name)
                    changed = True
                ml2 = rx_ws["SIGNIN_LOGOUT_FILTER_REGEX"].search(content)
                if ml2:
                    kv = ml2.group(2)
                    content = replace_match(
                        content,
                        ml2,
                        f'{ml2.group(1)}||{kv}==="w3s-akira-patches"||{kv}==="w3s-duel-music-muted"{ml2.group(3)}',
                    )
                    hits["JsChunkEngine.kt.SIGNIN_LOGOUT_FILTER_REGEX"].append(name)
                    changed = True

            all_chunks[name] = content
            if changed:
                patched_chunks[name] = content

        # Simulate AkiraPatchesSettingsPatch post-processor
        rx_ak = rx_by_patch["AkiraPatchesSettingsPatch.kt"]
        settings_name = next(
            (
                name
                for name, text in all_chunks.items()
                if "redirectWebToPathfinderBilling" in text
                and "FullPageModal" in text
                and rx_ak["SETTINGS_HEADER_REGEX"].search(text) is not None
            ),
            None,
        )

        if settings_name is not None:
            content = all_chunks[settings_name]
            m_sw = rx_ak["SWITCH_FN_REGEX"].search(content)
            m_fm = rx_ak["FULL_PAGE_MODAL_REGEX"].search(content)
            m_hd = rx_ak["SETTINGS_HEADER_REGEX"].search(content)
            if m_sw:
                hits["AkiraPatchesSettingsPatch.kt.SWITCH_FN_REGEX"].append(settings_name)
            if m_fm:
                hits["AkiraPatchesSettingsPatch.kt.FULL_PAGE_MODAL_REGEX"].append(settings_name)
            if m_hd:
                hits["AkiraPatchesSettingsPatch.kt.SETTINGS_HEADER_REGEX"].append(settings_name)
                react_mod, haptics_mod = m_hd.group(3), m_hd.group(4)
                state_code = (
                    f"let __akiraEmpty={{}},"
                    f"__akiraRt=globalThis.__w3sAkira||{{g:(k,f)=>f,v:(k,f)=>f,s:()=>{{}},r:()=>{{}},snap:()=>__akiraEmpty,sub:()=>()=>{{}},def:()=>!0}},"
                    f"[__akiraOpen,__setAkiraOpen]=(0,{react_mod}.useState)(!1),"
                    f"[__akiraDirty,__setAkiraDirty]=(0,{react_mod}.useState)(!1),"
                    f"[__akiraNeedsReload,__setAkiraNeedsReload]=(0,{react_mod}.useState)(!1),"
                    f'[__akiraMsg,__setAkiraMsg]=(0,{react_mod}.useState)(""),'
                    f"[__akiraImp,__setAkiraImp]=(0,{react_mod}.useState)(!1),"
                    f'[__akiraTxt,__setAkiraTxt]=(0,{react_mod}.useState)(""),'
                    f'[__akiraQ,__setAkiraQ]=(0,{react_mod}.useState)(""),'
                    f'[__akiraCat,__setAkiraCat]=(0,{react_mod}.useState)("All"),'
                    f"[__akiraConfirmReset,__setAkiraConfirmReset]=(0,{react_mod}.useState)(!1),"
                    f"__akiraCfg=(0,{react_mod}.useSyncExternalStore)(__akiraRt.sub,__akiraRt.snap,__akiraRt.snap),"
                    f'__akiraMaster="boolean"==typeof __akiraCfg.__enabled?__akiraCfg.__enabled:__akiraRt.def(),'
                    f"__akiraSecs={build_grouped_sections_js(toggle_specs)},"
                    f"__akiraTotal=__akiraSecs.reduce((__n,__s)=>__n+__s.items.length,0),"
                    f'__akiraActive=__akiraMaster?__akiraSecs.reduce((__n,__s)=>__n+__s.items.filter(__p=>"boolean"==typeof __akiraCfg[__p.key]?__akiraCfg[__p.key]:__p.def).length,0):0,'
                    f"__akiraHasReload=__akiraSecs.some(__s=>__s.items.some(__p=>__p.reload)),"
                    f'__akiraCats=["All","Active",...__akiraSecs.map(__s=>__s.cat)],'
                    f"__akiraNormQ=__akiraQ.trim().toLowerCase(),"
                    f'__akiraFiltered=__akiraSecs.map(__sec=>{{if("All"!==__akiraCat&&"Active"!==__akiraCat&&__sec.cat!==__akiraCat)return null;let __items=__sec.items.filter(__p=>{{let __pOn="boolean"==typeof __akiraCfg[__p.key]?__akiraCfg[__p.key]:__p.def;if("Active"===__akiraCat&&(!__akiraMaster||!__pOn))return!1;if(!__akiraNormQ)return!0;let __hay=(__p.title+" "+__p.desc+" "+__sec.cat+" "+__p.subs.map(__s=>__s.title).join(" ")).toLowerCase();return __hay.includes(__akiraNormQ)}});return __items.length?{{cat:__sec.cat,items:__items}}:null}}).filter(Boolean),'
                    f"__akiraShown=__akiraFiltered.reduce((__n,__s)=>__n+__s.items.length,0),"
                    f"__akiraSave=(__next,__reload)=>{{__akiraRt.s(__next),__setAkiraDirty(!0),__reload&&__setAkiraNeedsReload(!0),__setAkiraConfirmReset(!1);try{{(0,{haptics_mod}.getHapticsEnabled)()&&(0,{haptics_mod}.selectionHaptic)()}}catch{{}}}},"
                    f'__akiraClose=()=>{{__setAkiraOpen(!1),__setAkiraMsg(""),__setAkiraConfirmReset(!1),__setAkiraImp(!1)}},'
                    f'__akiraReset=()=>{{Object.keys(__akiraCfg).length>0?__setAkiraConfirmReset(!0):__setAkiraMsg("Already at build defaults.")}},'
                    f'__akiraDoReset=()=>{{__akiraSave({{}},!0),__setAkiraMsg("Reset to build defaults.")}},'
                    f'__akiraCopy=(__t,__okMsg)=>{{let __fb=()=>{{try{{let __ta=document.createElement("textarea");__ta.value=__t,__ta.style.cssText="position:fixed;left:-9999px;opacity:0",document.body.appendChild(__ta),__ta.select(),document.execCommand("copy"),__ta.remove(),__setAkiraMsg(__okMsg)}}catch{{__setAkiraMsg("Clipboard unavailable.")}}}};navigator.clipboard?.writeText?navigator.clipboard.writeText(__t).then(()=>__setAkiraMsg(__okMsg),__fb):__fb()}},'
                    f'__akiraExport=()=>__akiraCopy(JSON.stringify(__akiraCfg,null,2),"Copied settings JSON to clipboard."),'
                    f'__akiraDebug=()=>__akiraCopy(JSON.stringify({{bundle:"w3s-patches",toggles:{len(toggle_specs)},active:__akiraActive,master:__akiraMaster,overrides:__akiraCfg,path:globalThis.location?.pathname||"",ua:globalThis.navigator?.userAgent||""}},null,2),"Copied debug info to clipboard."),'
                    f'__akiraDoImp=()=>{{try{{let __raw=JSON.parse(__akiraTxt);if(!__raw||"object"!=typeof __raw||Array.isArray(__raw))throw 0;let __spec=Object.create(null);for(let __sec of __akiraSecs)for(let __p of __sec.items){{__spec[__p.key]="bool";for(let __s of __p.subs)__spec[__s.key]="bool"===__s.kind?"bool":__s.opts.map(__o=>__o.v)}}let __out={{}},__ign=0;for(let __k of Object.keys(__raw)){{let __v=__raw[__k],__t="__enabled"===__k?"bool":__spec[__k];if("bool"===__t&&"boolean"==typeof __v||Array.isArray(__t)&&"string"==typeof __v&&__t.includes(__v))__out[__k]=__v;else __ign++}}let __cnt=Object.keys(__out).length;if(!__cnt&&__ign){{__setAkiraMsg("No valid settings found in JSON ("+__ign+" ignored).");return}}__akiraSave(__out,!0),__setAkiraImp(!1),__setAkiraTxt(""),__setAkiraMsg("Imported "+__cnt+" setting(s)"+(__ign?" ("+__ign+" ignored)":"")+". Tap Apply & reload.")}}catch{{__setAkiraMsg("Invalid settings JSON.")}}}};'
                )
                content = replace_match(content, m_hd, f"{m_hd.group(1)}{state_code}{m_hd.group(2)}")

            m_bl = rx_ak["BILLING_BUTTON_REGEX"].search(content)
            if m_bl:
                hits["AkiraPatchesSettingsPatch.kt.BILLING_BUTTON_REGEX"].append(settings_name)
                jsx_mod, btn_cls, btn_style, title_cls, icon_mod = (
                    m_bl.group(2),
                    m_bl.group(3),
                    m_bl.group(4),
                    m_bl.group(5),
                    m_bl.group(6),
                )
                btn_js = (
                    f',(0,{jsx_mod}.jsxs)("button",{{type:"button",onClick:()=>__setAkiraOpen(!0),'
                    f'className:{btn_cls},style:{btn_style},children:['
                    f'(0,{jsx_mod}.jsx)("span",{{className:{title_cls},children:"Akira patches"}}),'
                    f'(0,{jsx_mod}.jsx)({icon_mod}.ChevronRightIcon,{{}})]}})'
                )
                content = replace_match(content, m_bl, f"{m_bl.group(1)}{btn_js}")

            m_ft = rx_ak["VERSION_FOOTER_REGEX"].search(content)
            if m_ft and m_sw and m_fm and m_bl:
                hits["AkiraPatchesSettingsPatch.kt.VERSION_FOOTER_REGEX"].append(settings_name)
                sw_fn, modal_mod = m_sw.group(1), m_fm.group(1)
                helper_cls = "max-w-[275px] font-mono text-sm font-normal leading-[19.6px] text-[color:var(--profile-settings-helper-text)]"
                sub_render = (
                    f'__p.subs.length>0&&__akiraMaster&&__pOn&&(0,{jsx_mod}.jsx)("div",{{className:"ml-1 mt-1 flex flex-col gap-3 border-l-2 border-[color:var(--profile-settings-option-border)] pl-3",children:__p.subs.map(__s=>'
                    f'"bool"===__s.kind?(0,{jsx_mod}.jsxs)("div",{{className:"flex w-full items-center justify-between gap-3",children:['
                    f'(0,{jsx_mod}.jsx)("span",{{className:"font-mono text-xs text-[color:var(--base-text-primary)]",children:__s.title}}),'
                    f'(0,{jsx_mod}.jsx)({sw_fn},{{checked:"boolean"==typeof __akiraCfg[__s.key]?__akiraCfg[__s.key]:__s.def,onCheckedChange:__v=>__akiraSave({{...__akiraCfg,[__s.key]:__v}},__p.reload),ariaLabel:__s.title}})]}},__s.key):'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex w-full flex-col gap-2",children:['
                    f'(0,{jsx_mod}.jsx)("span",{{className:"font-mono text-xs text-[color:var(--profile-settings-helper-text)]",children:__s.title}}),'
                    f'(0,{jsx_mod}.jsx)("div",{{className:"flex flex-wrap gap-2",children:__s.opts.map(__o=>{{let __cur="string"==typeof __akiraCfg[__s.key]?__akiraCfg[__s.key]:__s.def,__act=__cur===__o.v;return(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>__akiraSave({{...__akiraCfg,[__s.key]:__o.v}},__p.reload),className:"h-10 border-2 border-[color:var(--profile-settings-option-border)] px-3 font-pixel text-[10px] uppercase leading-none "+(__act?"bg-[color:var(--base-text-primary)] text-[color:var(--base-bg-card)]":"bg-[color:var(--base-bg-card)] text-[color:var(--base-text-primary)]"),children:__o.l}},__o.v)}})}})]}},__s.key))}})'
                )
                filter_controls = (
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex flex-col gap-3",children:['
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex w-full items-center gap-2 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-3",children:['
                    f'(0,{jsx_mod}.jsx)("input",{{type:"search",value:__akiraQ,onChange:__e=>__setAkiraQ(__e.target.value),placeholder:"Search patches...","aria-label":"Search patches",className:"h-10 w-full min-w-0 bg-transparent font-mono text-xs text-[color:var(--base-text-primary)] outline-none"}}),'
                    f'__akiraQ&&(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>__setAkiraQ(""),className:"shrink-0 font-pixel text-[10px] uppercase leading-none text-[color:var(--profile-settings-helper-text)]",children:"Clear"}})]}}),'
                    f'(0,{jsx_mod}.jsx)("div",{{className:"flex w-full items-center gap-2 overflow-x-auto py-1",children:__akiraCats.map(__c=>{{let __act=__akiraCat===__c;return(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>__setAkiraCat(__c),className:"h-9 shrink-0 whitespace-nowrap rounded-sm border-2 border-[color:var(--profile-settings-option-border)] px-3 font-pixel text-[10px] uppercase leading-none "+(__act?"bg-[color:var(--base-text-primary)] text-[color:var(--base-bg-card)]":"bg-[color:var(--base-bg-card)] text-[color:var(--base-text-primary)]"),children:__c}},__c)}})}}),'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex w-full items-center justify-between gap-2",children:['
                    f'(0,{jsx_mod}.jsx)("p",{{role:"status","aria-live":"polite",className:"font-mono text-xs text-[color:var(--profile-settings-helper-text)]",children:"Showing "+__akiraShown+" of "+__akiraTotal}}),'
                    f'(__akiraNormQ||"All"!==__akiraCat)&&(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>{{__setAkiraQ(""),__setAkiraCat("All")}},className:"shrink-0 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-text-primary)]",children:"Clear filters"}})]}})]}})'
                )
                items_render = (
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex flex-col gap-5",children:[{filter_controls},'
                    f'__akiraFiltered.length>0?(0,{jsx_mod}.jsx)("div",{{className:"w-full flex flex-col gap-6",children:__akiraFiltered.map(__sec=>'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex flex-col gap-4",children:['
                    f'(0,{jsx_mod}.jsx)("p",{{className:"font-pixel text-[10px] uppercase leading-none tracking-[0.28px] text-[color:var(--profile-settings-helper-text)]",children:__sec.cat}}),'
                    f'(0,{jsx_mod}.jsx)("div",{{className:"w-full flex flex-col gap-5",children:__sec.items.map(__p=>{{let __pOn="boolean"==typeof __akiraCfg[__p.key]?__akiraCfg[__p.key]:__p.def;return'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex flex-col gap-2"+(__akiraMaster?"":" opacity-60"),children:['
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex items-start justify-between gap-4",children:['
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex-1 min-w-0 flex flex-col gap-2",children:['
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex flex-wrap items-center gap-2",children:['
                    f'(0,{jsx_mod}.jsx)("span",{{className:{title_cls},children:__p.title}}),'
                    f'(0,{jsx_mod}.jsx)("span",{{className:"inline-flex shrink-0 items-center rounded-sm border border-[color:var(--profile-settings-option-border)] px-1.5 py-0.5 font-pixel text-[10px] uppercase leading-none "+(__p.reload?"text-[color:var(--profile-settings-helper-text)]":"bg-[color:var(--base-bg-card)] text-[color:var(--base-text-primary)]"),children:__p.reload?"RELOAD":"LIVE"}})]}}),'
                    f'(0,{jsx_mod}.jsx)("p",{{className:"{helper_cls}",children:__p.desc}})]}}),'
                    f'(0,{jsx_mod}.jsx)({sw_fn},{{checked:__pOn,disabled:!__akiraMaster,onCheckedChange:__v=>__akiraSave({{...__akiraCfg,[__p.key]:__v}},__p.reload),ariaLabel:__p.title}})]}}),{sub_render}]}},__p.key)}})}})]}},__sec.cat))}}):'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex w-full flex-col items-start gap-3 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] p-4",children:['
                    f'(0,{jsx_mod}.jsx)("p",{{className:"font-mono text-xs leading-5 text-[color:var(--profile-settings-helper-text)]",children:"No patches match your current search or filter."}}),'
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>{{__setAkiraQ(""),__setAkiraCat("All")}},className:"h-10 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-3 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-bg-card)]",children:"Clear filters"}})]}})]}})'
                )
                confirm_reset_panel = (
                    f'__akiraConfirmReset&&(0,{jsx_mod}.jsxs)("div",{{className:"flex w-full flex-col gap-2 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] p-3",children:['
                    f'(0,{jsx_mod}.jsx)("p",{{role:"status","aria-live":"polite",className:"font-mono text-xs leading-5 text-[color:var(--base-text-primary)]",children:"Reset all saved overrides to build defaults?"}}),'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"grid w-full grid-cols-2 gap-2",children:['
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>__setAkiraConfirmReset(!1),className:"h-10 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-text-primary)]",children:"Cancel"}}),'
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:__akiraDoReset,className:"h-10 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-2 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-bg-card)]",children:"Confirm reset"}})]}})]}})'
                )
                import_panel = (
                    f'__akiraImp&&(0,{jsx_mod}.jsxs)("div",{{className:"flex w-full flex-col gap-2 border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] p-3",children:['
                    f'(0,{jsx_mod}.jsx)("textarea",{{value:__akiraTxt,onChange:__e=>__setAkiraTxt(__e.target.value),rows:4,placeholder:"Paste exported JSON settings here...",className:"w-full resize-none border border-[color:var(--profile-settings-option-border)] bg-transparent p-2 font-mono text-xs text-[color:var(--base-text-primary)] outline-none"}}),'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"grid w-full grid-cols-2 gap-2",children:['
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>__setAkiraImp(!1),className:"h-10 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-text-primary)]",children:"Cancel"}}),'
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:__akiraDoImp,className:"h-10 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-2 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-bg-card)]",children:"Apply JSON"}})]}})]}})'
                )
                modal_js = (
                    f',__akiraOpen&&(0,{jsx_mod}.jsx)({modal_mod}.FullPageModal,{{title:"Akira patches",onClose:__akiraClose,'
                    f'contentClassName:"overflow-y-hidden pb-0",children:(0,{jsx_mod}.jsx)("div",{{className:"flex h-full min-h-0 flex-1 flex-col",'
                    f'children:(0,{jsx_mod}.jsx)("div",{{className:"flex min-h-0 flex-1 touch-pan-y flex-col overflow-y-auto overscroll-contain px-6 pb-10 pt-6 [-webkit-overflow-scrolling:touch]",'
                    f'children:(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex flex-col gap-6",children:['
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex items-start justify-between gap-4 bg-[color:var(--base-bg-card)] p-4",style:{btn_style},children:['
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex-1 min-w-0 flex flex-col gap-2",children:['
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"flex flex-wrap items-center gap-2",children:['
                    f'(0,{jsx_mod}.jsx)("span",{{className:{title_cls},children:"Enable Akira patches"}}),'
                    f'(0,{jsx_mod}.jsx)("span",{{className:"inline-flex shrink-0 items-center rounded-sm border border-[color:var(--profile-settings-option-border)] px-2 py-0.5 font-mono text-xs text-[color:var(--profile-settings-helper-text)]",children:__akiraActive+"/"+__akiraTotal+" active"}})]}}),'
                    f'(0,{jsx_mod}.jsx)("p",{{className:"{helper_cls}",children:"Master switch for all runtime patches"}})]}}),'
                    f'(0,{jsx_mod}.jsx)({sw_fn},{{checked:__akiraMaster,onCheckedChange:__v=>__akiraSave({{...__akiraCfg,__enabled:__v}},__akiraHasReload),ariaLabel:"Enable Akira patches"}})]}}),'
                    f'{items_render},'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"w-full flex flex-col gap-3 pt-2",children:['
                    f'__akiraNeedsReload?(0,{jsx_mod}.jsx)("p",{{role:"status","aria-live":"polite",className:"font-mono text-xs font-medium leading-5 text-[color:var(--base-text-primary)]",children:"Changes saved. Tap Apply & reload so cached screens update."}}):__akiraDirty&&(0,{jsx_mod}.jsx)("p",{{role:"status","aria-live":"polite",className:"font-mono text-xs leading-5 text-[color:var(--profile-settings-helper-text)]",children:"Applied live."}}),'
                    f'__akiraMsg&&(0,{jsx_mod}.jsx)("p",{{role:"status","aria-live":"polite",className:"font-mono text-xs leading-5 text-[color:var(--base-text-primary)]",children:__akiraMsg}}),'
                    f'(0,{jsx_mod}.jsx)("p",{{className:"font-mono text-xs leading-5 text-[color:var(--profile-settings-helper-text)]",children:"APK-level patches (telemetry, MicroG-RE, Pairip) are applied at build time. Settings persist across sign-out."}}),'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"grid w-full grid-cols-2 gap-3",children:['
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:__akiraReset,className:"h-11 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-3 font-pixel text-[10px] uppercase leading-none tracking-[0.28px] text-[color:var(--base-text-primary)]",children:"Reset defaults"}}),'
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>window.location.reload(),className:"h-11 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-text-primary)] px-3 font-pixel text-[10px] uppercase leading-none tracking-[0.28px] text-[color:var(--base-bg-card)]",children:"Apply & reload"}})]}}),'
                    f'{confirm_reset_panel},'
                    f'(0,{jsx_mod}.jsxs)("div",{{className:"grid w-full grid-cols-3 gap-2",children:['
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:__akiraExport,className:"h-10 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-text-primary)]",children:"Export"}}),'
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:()=>__setAkiraImp(__v=>!__v),className:"h-10 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-text-primary)]",children:"Import"}}),'
                    f'(0,{jsx_mod}.jsx)("button",{{type:"button",onClick:__akiraDebug,className:"h-10 w-full border-2 border-[color:var(--profile-settings-option-border)] bg-[color:var(--base-bg-card)] px-2 font-pixel text-[10px] uppercase leading-none text-[color:var(--base-text-primary)]",children:"Debug info"}})]}}),'
                    f'{import_panel}]}})]}})}})}})}})'
                )
                content = replace_match(content, m_ft, f"{m_ft.group(1)}{modal_js}")
                patched_chunks[settings_name] = content

        target_dex_classes = {cls_name for _, cls_name, _, _ in named_dex_fps} | {
            "Landroid/content/pm/PackageInfo;",
            "Lcom/w3schools/app/MainActivity;",
        }
        dex_methods: set[tuple[str, str, str]] = set()
        dex_defined_classes: set[str] = set()
        dex_fields: set[tuple[str, str, str]] = set()
        dex_blob = bytearray()
        for dex in dex_entries:
            data = base.read(dex)
            dex_blob.extend(data)
            m_set, c_set, f_set = iter_dex_symbols(data, target_dex_classes)
            dex_methods.update(m_set)
            dex_defined_classes.update(c_set)
            dex_fields.update(f_set)

    failures: list[str] = []
    print(f"Target: {target_path} ({len(chunk_entries)} JS chunks, {len(css_entries)} CSS chunks, {len(dex_entries)} DEX files)")
    has_advent = any("isAdventVisible" in text for text in all_chunks.values())
    print("\n[JS Matcher & Bootstrap Audit]")
    for key, matched in hits.items():
        legacy_optional = (not has_advent) and key.startswith(OPTIONAL_LEGACY_JS_PREFIXES)
        status = "OK" if matched else ("OPT" if legacy_optional else "MISS")
        print(f"  {status:4s} {key}: {len(matched)} -> {matched}")
        if not matched and not legacy_optional:
            failures.append(f"JS matcher had 0 hits: {key}")

    if composition_mismatches:
        for msg in composition_mismatches:
            print(f"  MISS composition: {msg}")
            failures.append(f"Rule composition mismatch: {msg}")
    else:
        print("  OK   UnlimitedEnergy <-> CleanTopBar compose identically in both orders")

    spec_keys = [str(s["key"]) for s in toggle_specs]
    expected_keys = list(runtime_keys.values())
    spec_subkeys = [str(sub["key"]) for s in toggle_specs for sub in s.get("subs", [])]
    expected_subkeys = list(runtime_subkeys.values())
    print(f"\n[Akira Toggle Specs]\n  OK   loaded {len(toggle_specs)} specs ({len(spec_subkeys)} sub-options) directly from patch sources: {spec_keys}")
    if set(spec_keys) != set(expected_keys) or len(spec_keys) != len(expected_keys):
        failures.append(
            f"Toggle spec mismatch against AkiraRuntime KEY_* constants: specs={spec_keys}, runtime={expected_keys}"
        )
    if set(spec_subkeys) != set(expected_subkeys) or len(spec_subkeys) != len(expected_subkeys):
        failures.append(
            f"Sub-option spec mismatch against AkiraRuntime SUBKEY_* constants: specs={spec_subkeys}, runtime={expected_subkeys}"
        )

    print("\n[Dark Theme Palettes & Custom Font CSS Audit]")
    primary_css_name = next(
        (n for n, text in css_by_name.items() if ".dark{" in text and "--base-background:" in text),
        None,
    )
    _, palette_counts = generate_dark_theme_css_overrides(list(css_by_name.values()))
    min_palette_count = min(palette_counts.values()) if palette_counts else 0
    if primary_css_name and len(palette_counts) == 5 and min_palette_count >= 40:
        print(f"  OK   primary stylesheet {primary_css_name} + 5 dark palettes remapped ({palette_counts})")
    else:
        print(f"  MISS primary={primary_css_name}, palette_counts={palette_counts}")
        failures.append(f"Dark theme CSS audit failed (primary={primary_css_name}, palette_counts={palette_counts})")

    if primary_css_name:
        primary_css_text = css_by_name[primary_css_name]
        missing_font_vars = [v for v in CUSTOM_FONT_REQUIRED_CSS_VARS if v not in primary_css_text]
        if missing_font_vars:
            print(f"  MISS CustomFont CSS vars missing in {primary_css_name}: {missing_font_vars}")
            failures.append(f"Missing CustomFont CSS variables in {primary_css_name}: {missing_font_vars}")
        else:
            print(f"  OK   CustomFont CSS variables verified in {primary_css_name}: {list(CUSTOM_FONT_REQUIRED_CSS_VARS)}")

    print("\n[Manifest Audit]")
    if manifest_raw is None:
        print("  MISS AndroidManifest.xml missing")
        failures.append("Missing AndroidManifest.xml")
    else:
        manifest_attrs, acts = parse_manifest_info(manifest_raw)
        vc = manifest_attrs.get("versionCode")
        if isinstance(vc, int) and vc > 0:
            print(f"  OK   <manifest android:versionCode={vc}> (DisablePlayStoreUpdatesPatch capture ready)")
        else:
            print(f"  MISS <manifest android:versionCode={vc!r}>")
            failures.append(f"Unexpected or missing manifest android:versionCode: {vc!r}")

        main_act = next(
            (a for a in acts if str(a.get("name", "")) == "com.w3schools.app.MainActivity" or str(a.get("name", "")).endswith(".MainActivity")),
            None,
        )
        if main_act is None:
            print("  MISS MainActivity not found in AndroidManifest.xml")
            failures.append("MainActivity not found in AndroidManifest.xml")
        else:
            so = main_act.get("screenOrientation")
            cc = main_act.get("configChanges")
            if so is not None and isinstance(cc, int) and (cc & 0x480) == 0x480:
                print(f"  OK   {main_act['name']} screenOrientation={so} configChanges=0x{cc:x} (orientation+screenSize handled)")
            else:
                print(f"  MISS {main_act['name']} screenOrientation={so} configChanges={cc}")
                failures.append(f"Unexpected MainActivity manifest orientation/configChanges: so={so}, cc={cc}")

    print("\n[Capacitor Config Audit]")
    if capacitor_config_raw is None:
        print(f"  MISS {CAPACITOR_CONFIG_PATH} missing")
        failures.append(f"Missing {CAPACITOR_CONFIG_PATH}")
    else:
        try:
            patched_cap = enable_capacitor_zoom_json(capacitor_config_raw)
            parsed_cap = json.loads(patched_cap)
            if parsed_cap.get("zoomEnabled") is not True:
                raise ValueError("zoomEnabled is not True")
            print(f"  OK   {CAPACITOR_CONFIG_PATH} valid JSON -> zoomEnabled=True")
        except Exception as exc:
            print(f"  MISS {CAPACITOR_CONFIG_PATH} transform failed: {exc}")
            failures.append(f"Capacitor config audit failed: {exc}")

    syntax_errors = run_js_syntax_and_runtime_check(patched_chunks, snippets)
    if syntax_errors:
        failures.extend(syntax_errors)
    else:
        print(
            f"\n[JS Syntax & Runtime Audit]\n  OK   {len(patched_chunks)} modified chunks + {len(snippets)} bootstrap snippets "
            "parsed cleanly & passed __w3sAkira store/DOM subscription checks"
        )

    print(f"\n[DEX Fingerprint Audit] ({len(named_dex_fps)} named + {len(string_dex_fps)} string fingerprints)")
    for fp_name, cls_name, method_name, proto in named_dex_fps:
        present = (cls_name, method_name, proto) in dex_methods
        optional = fp_name in OPTIONAL_DEX_FINGERPRINTS
        status = "OK" if present else ("OPT" if optional else "MISS")
        print(f"  {status:4s} {fp_name}: {cls_name}->{method_name}{proto}")
        if not present and not optional:
            failures.append(f"Missing DEX fingerprint {fp_name}: {cls_name}->{method_name}{proto}")
    for fp_name, strings in string_dex_fps:
        missing_strs = [s for s in strings if s.encode("utf-8") not in dex_blob]
        status = "OK" if not missing_strs else "MISS"
        print(f"  {status:4s} {fp_name}: strings={strings}")
        if missing_strs:
            failures.append(f"Missing DEX strings for {fp_name}: {missing_strs}")

    has_main_activity_dex = "Lcom/w3schools/app/MainActivity;" in dex_defined_classes
    print(f"  {'OK  ' if has_main_activity_dex else 'MISS'} MainActivity classDef: Lcom/w3schools/app/MainActivity;")
    if not has_main_activity_dex:
        failures.append("Missing DEX classDef Lcom/w3schools/app/MainActivity; (required by HighRefreshRatePatch & DisablePlayStoreUpdatesPatch)")

    has_pkg_version_field = ("Landroid/content/pm/PackageInfo;", "versionCode", "I") in dex_fields
    has_pkg_long_method = ("Landroid/content/pm/PackageInfo;", "getLongVersionCode", "()J") in dex_methods
    has_pkg_version_ref = has_pkg_version_field or has_pkg_long_method
    print(
        f"  {'OK  ' if has_pkg_version_ref else 'MISS'} PackageInfo versionCode refs: "
        f"versionCode:I={has_pkg_version_field}, getLongVersionCode()J={has_pkg_long_method}"
    )
    if not has_pkg_version_ref:
        failures.append("Missing DEX PackageInfo.versionCode / getLongVersionCode() references (required by DisablePlayStoreUpdatesPatch)")

    failures.extend(check_release_tags())

    if failures:
        print("\nFAILED:")
        for f in failures:
            print(f"  - {f}")
        return 1

    print("\nALL CHECKS PASSED")
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 2:
        print("Usage: python scripts/verify_apk.py <path-to-base.apk-or-bundle.apks>")
        sys.exit(2)
    target = Path(sys.argv[1])
    if not target.is_file():
        print(f"Target file not found: {target}")
        sys.exit(2)
    sys.exit(verify(target))
