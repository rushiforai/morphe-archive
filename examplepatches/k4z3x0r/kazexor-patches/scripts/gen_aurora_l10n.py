#!/usr/bin/env python3
"""
Generate shared-ui/src/main/java/app/zaxor/aurora/AuroraGlobalStrings.java
and shared-ui/src/main/java/app/zaxor/aurora/AuroraLocaleRegistry.java
from shared-ui/l10n/manifest.json, shared-ui/l10n/locales/*.json, and
docs/l10n/global-locale-registry.json.

Architecture (Zero DEX Bloat for 200+ Offline Languages):
  - Hot path: 'en' (index 0) and 'vi' (index 1) compile as direct Java String[] arrays
    for < 0.1 ms 1-tap Vietnamese <-> English switching.
  - All remaining 200+ bundled offline locales are packed into deterministic GZIP+Base64
    family blocks (~20 locales per block, mtime=0) decoded lazily on first access into
    an AtomicReferenceArray cache (~2 ms cold decode, O(1) thereafter).
  - Pure 7-bit ASCII escaped Java, AnimalSniffer API 26 compatible, zero external deps.
"""
from __future__ import annotations

import base64
import gzip
import io
import json
import pathlib
import sys
from typing import Dict, List, Set

ROOT = pathlib.Path(__file__).resolve().parent.parent
L10N_DIR = ROOT / "shared-ui" / "l10n"
MANIFEST_PATH = L10N_DIR / "manifest.json"
LOCALES_DIR = L10N_DIR / "locales"
DOCS_L10N = ROOT / "docs" / "l10n"
GLOBAL_LOCALE_REGISTRY = DOCS_L10N / "global-locale-registry.json"
OUT_JAVA = ROOT / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora" / "AuroraGlobalStrings.java"
OUT_REGISTRY_JAVA = ROOT / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora" / "AuroraLocaleRegistry.java"

BLOCK_SIZE = 20
HOT_PATH_COUNT = 2  # en (0) and vi (1)


def java_escape(s: str) -> str:
    out: List[str] = []
    for ch in s:
        cp = ord(ch)
        if ch == "\\":
            out.append("\\\\")
        elif ch == '"':
            out.append('\\"')
        elif ch == "\n":
            out.append("\\n")
        elif ch == "\r":
            out.append("\\r")
        elif ch == "\t":
            out.append("\\t")
        elif 0x20 <= cp <= 0x7E:
            out.append(ch)
        elif cp <= 0xFFFF:
            out.append(f"\\u{cp:04x}")
        else:
            cp -= 0x10000
            hi = 0xD800 + (cp >> 10)
            lo = 0xDC00 + (cp & 0x3FF)
            out.append(f"\\u{hi:04x}\\u{lo:04x}")
    return '"' + "".join(out) + '"'


def tsv_escape(s: str) -> str:
    return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "")


def gzip_b64_deterministic(text: str) -> str:
    buf = io.BytesIO()
    with gzip.GzipFile(fileobj=buf, mode="wb", mtime=0) as gz:
        gz.write(text.encode("utf-8"))
    return base64.b64encode(buf.getvalue()).decode("ascii")


def build_java_source() -> str:
    manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
    locales: List[Dict] = manifest["locales"]
    en_path = LOCALES_DIR / "en.json"
    en_map: Dict[str, str] = json.loads(en_path.read_text(encoding="utf-8"))
    keys = list(en_map.keys())
    key_index = {k: i for i, k in enumerate(keys)}

    if len(locales) < 2 or locales[0]["code"] != "en" or locales[1]["code"] != "vi":
        raise ValueError("Manifest invariant violated: locales[0] must be 'en' and locales[1] must be 'vi'")

    tables: Dict[str, List[str]] = {}
    distinct_langs: Set[str] = set()
    regional_variant_count = 0
    rtl_count = 0

    for loc in locales:
        code = loc["code"]
        p = LOCALES_DIR / f"{code}.json"
        if not p.exists():
            raise FileNotFoundError(f"Missing locale JSON: {p}")
        data: Dict[str, str] = json.loads(p.read_text(encoding="utf-8"))
        missing = [k for k in keys if k not in data]
        extra = [k for k in data if k not in key_index]
        if missing or extra:
            raise ValueError(f"Locale {code} key mismatch: missing={missing[:5]} extra={extra[:5]}")
        tables[code] = [data[k] for k in keys]
        distinct_base = loc.get("distinctLanguage") or code.split("-")[0]
        distinct_langs.add(distinct_base)
        if loc.get("isRegionalVariant", False):
            regional_variant_count += 1
        if loc.get("rtl", False):
            rtl_count += 1

    # Pack locales[HOT_PATH_COUNT:] into compact GZIP+Base64 family blocks
    packed_blocks: List[List[str]] = []
    for start in range(HOT_PATH_COUNT, len(locales), BLOCK_SIZE):
        end = min(len(locales), start + BLOCK_SIZE)
        block_lines: List[str] = []
        for idx in range(start, end):
            code = locales[idx]["code"]
            row = [str(idx)] + [tsv_escape(v) for v in tables[code]]
            block_lines.append("\t".join(row))
        b64 = gzip_b64_deterministic("\n".join(block_lines))
        packed_blocks.append([b64[i:i + 120] for i in range(0, len(b64), 120)])

    # Pack extended metadata (distinctLanguage, isRegionalVariant, vietnameseName, script, countries, aliases)
    # into one compact GZIP+Base64 table to keep DEX strings lean while exposing 100% rich offline search metadata.
    meta_lines: List[str] = []
    for loc in locales:
        code = loc["code"]
        distinct_base = loc.get("distinctLanguage") or code.split("-")[0]
        is_reg = "1" if loc.get("isRegionalVariant", False) else "0"
        native = loc.get("nativeName", code)
        eng = loc.get("englishName", code)
        vi_name = loc.get("vietnameseName", eng)
        script = loc.get("script", "Latn")
        region = loc.get("region", "Global")
        countries = loc.get("countries", region)
        rtl = "1" if loc.get("rtl", False) else "0"
        aliases = ",".join(loc.get("aliases", []))
        meta_lines.append("\t".join(tsv_escape(x) for x in [
            code, distinct_base, is_reg, native, eng, vi_name, script, region, countries, rtl, aliases
        ]))
    meta_b64 = gzip_b64_deterministic("\n".join(meta_lines))
    meta_chunks = [meta_b64[i:i + 120] for i in range(0, len(meta_b64), 120)]

    lines: List[str] = [
        "/*",
        " * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)",
        " * SPDX-License-Identifier: GPL-3.0-or-later",
        " *",
        " * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:",
        " * Any redistribution, fork, or derivative work MUST preserve this notice",
        " * and visibly credit https://github.com/k4z3x0r/kazexor-patches.",
        " */",
        "// AUTO-GENERATED by scripts/gen_aurora_l10n.py from shared-ui/l10n/locales/*.json.",
        "// DO NOT EDIT DIRECTLY — update shared-ui/l10n/locales/<locale>.json and re-run the generator.",
        "package app.zaxor.aurora;",
        "",
        "import android.util.Base64;",
        "import java.io.BufferedReader;",
        "import java.io.ByteArrayInputStream;",
        "import java.io.InputStreamReader;",
        "import java.nio.charset.StandardCharsets;",
        "import java.util.Arrays;",
        "import java.util.Collections;",
        "import java.util.HashMap;",
        "import java.util.Locale;",
        "import java.util.Map;",
        "import java.util.concurrent.atomic.AtomicReferenceArray;",
        "import java.util.zip.GZIPInputStream;",
        "",
        "/**",
        f" * Verified offline multilingual Patch Settings catalog for Aurora X0R ({len(distinct_langs)} genuinely distinct",
        f" * living languages + {regional_variant_count} regional/script variants = {len(locales)} offline bundled locales,",
        f" * {rtl_count} RTL locales, {len(keys)} shared UI / Theme Studio / Language Center / Support keys).",
        " */",
        "public final class AuroraGlobalStrings {",
        "    private AuroraGlobalStrings() { }",
        "",
        "    /** Immutable metadata for one verified offline-bundled locale. */",
        "    public static final class LocaleInfo {",
        "        public final String code;",
        "        public final String distinctLanguage;",
        "        public final boolean regionalVariant;",
        "        public final String nativeName;",
        "        public final String englishName;",
        "        public final String vietnameseName;",
        "        public final String script;",
        "        public final String region;",
        "        public final String countries;",
        "        public final boolean rtl;",
        "        public final String aliasesCsv;",
        "",
        "        LocaleInfo(String code, String distinctLanguage, boolean regionalVariant,",
        "                String nativeName, String englishName, String vietnameseName,",
        "                String script, String region, String countries, boolean rtl, String aliasesCsv) {",
        "            this.code = code;",
        "            this.distinctLanguage = distinctLanguage;",
        "            this.regionalVariant = regionalVariant;",
        "            this.nativeName = nativeName;",
        "            this.englishName = englishName;",
        "            this.vietnameseName = vietnameseName;",
        "            this.script = script;",
        "            this.region = region;",
        "            this.countries = countries;",
        "            this.rtl = rtl;",
        "            this.aliasesCsv = aliasesCsv;",
        "        }",
        "    }",
        "",
        f"    public static final int KEY_COUNT = {len(keys)};",
        f"    public static final int LOCALE_COUNT = {len(locales)};",
        f"    public static final int DISTINCT_LANGUAGE_COUNT = {len(distinct_langs)};",
        f"    public static final int REGIONAL_VARIANT_COUNT = {regional_variant_count};",
        f"    public static final int RTL_LOCALE_COUNT = {rtl_count};",
        f"    private static final int HOT_PATH_COUNT = {HOT_PATH_COUNT};",
        f"    private static final int BLOCK_SIZE = {BLOCK_SIZE};",
        "",
    ]

    for idx, k in enumerate(keys):
        const_name = "K_" + k.upper()
        lines.append(f"    public static final int {const_name} = {idx};")

    lines.append("")
    lines.append("    private static final String[] META_CHUNKS = new String[] {")
    for ch in meta_chunks:
        lines.append(f"        \"{ch}\",")
    lines.append("    };")
    lines.append("")
    lines.append("    private static final LocaleInfo[] LOCALES;")
    lines.append("    private static final Map<String, Integer> CODE_TO_INDEX;")
    lines.append("    private static final Map<String, String> ALIAS_TO_CODE;")
    lines.append("    private static final Map<String, Integer> KEY_TO_ID;")
    lines.append("    private static final AtomicReferenceArray<String[]> CACHE = new AtomicReferenceArray<>(LOCALE_COUNT);")
    lines.append("")
    lines.append("    static {")
    lines.append("        LOCALES = decodeLocaleMetadata();")
    lines.append("        HashMap<String, Integer> c2i = new HashMap<>(LOCALE_COUNT * 2);")
    lines.append("        HashMap<String, String> a2c = new HashMap<>(LOCALE_COUNT * 4);")
    lines.append("        for (int i = 0; i < LOCALES.length; i++) {")
    lines.append("            LocaleInfo info = LOCALES[i];")
    lines.append("            if (info == null) continue;")
    lines.append("            c2i.put(info.code, i);")
    lines.append("            String low = info.code.toLowerCase(Locale.ROOT);")
    lines.append("            a2c.put(low, info.code);")
    lines.append("            a2c.put(low.replace('-', '_'), info.code);")
    lines.append("        }")
    lines.append("        for (int i = 0; i < LOCALES.length; i++) {")
    lines.append("            LocaleInfo info = LOCALES[i];")
    lines.append("            if (info == null) continue;")
    lines.append("            if (info.aliasesCsv != null && !info.aliasesCsv.isEmpty()) {")
    lines.append("                for (String rawAl : info.aliasesCsv.split(\",\")) {")
    lines.append("                    String al = rawAl.trim().toLowerCase(Locale.ROOT);")
    lines.append("                    if (al.isEmpty()) continue;")
    lines.append("                    String normAl = al.replace('_', '-');")
    lines.append("                    if (!a2c.containsKey(normAl)) a2c.put(normAl, info.code);")
    lines.append("                    String underAl = normAl.replace('-', '_');")
    lines.append("                    if (!a2c.containsKey(underAl)) a2c.put(underAl, info.code);")
    lines.append("                }")
    lines.append("            }")
    lines.append("        }")
    lines.append("        CODE_TO_INDEX = Collections.unmodifiableMap(c2i);")
    lines.append("        ALIAS_TO_CODE = Collections.unmodifiableMap(a2c);")
    lines.append("")
    lines.append("        HashMap<String, Integer> k2i = new HashMap<>(KEY_COUNT * 2);")
    for idx, k in enumerate(keys):
        lines.append(f"        k2i.put({java_escape(k)}, {idx});")
    lines.append("        KEY_TO_ID = Collections.unmodifiableMap(k2i);")
    lines.append("    }")
    lines.append("")
    lines.append("    public static LocaleInfo[] supportedLocales() {")
    lines.append("        LocaleInfo[] copy = new LocaleInfo[LOCALES.length];")
    lines.append("        System.arraycopy(LOCALES, 0, copy, 0, LOCALES.length);")
    lines.append("        return copy;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static LocaleInfo findLocale(String code) {")
    lines.append("        String canon = canonicalize(code);")
    lines.append("        Integer idx = canon != null ? CODE_TO_INDEX.get(canon) : null;")
    lines.append("        return idx != null ? LOCALES[idx] : LOCALES[0];")
    lines.append("    }")
    lines.append("")
    lines.append("    /** Exact-tag/alias lookup without stripping script or region subtags (returns null if no exact hit). */")
    lines.append("    public static String canonicalizeExact(String raw) {")
    lines.append("        if (raw == null) return null;")
    lines.append("        String s = raw.trim().replace('_', '-').toLowerCase(Locale.ROOT);")
    lines.append("        if (s.isEmpty() || \"auto\".equals(s) || s.length() > 35) return null;")
    lines.append("        if (!s.matches(\"^[a-z]{2,3}(-[a-z0-9]{2,8}){0,3}$\")) return null;")
    lines.append("        return ALIAS_TO_CODE.get(s);")
    lines.append("    }")
    lines.append("")
    lines.append("    /** Normalizes a raw BCP-47 tag or legacy alias to a verified canonical code, or null if unsupported. */")
    lines.append("    public static String canonicalize(String raw) {")
    lines.append("        if (raw == null) return null;")
    lines.append("        String s = raw.trim().replace('_', '-').toLowerCase(Locale.ROOT);")
    lines.append("        if (s.isEmpty() || \"auto\".equals(s) || s.length() > 35) return null;")
    lines.append("        if (!s.matches(\"^[a-z]{2,3}(-[a-z0-9]{2,8}){0,3}$\")) return null;")
    lines.append("        String exact = ALIAS_TO_CODE.get(s);")
    lines.append("        if (exact != null) return exact;")
    lines.append("        String[] parts = s.split(\"-\");")
    lines.append("        if (parts.length >= 3) {")
    lines.append("            String langScript = ALIAS_TO_CODE.get(parts[0] + \"-\" + parts[1]);")
    lines.append("            if (langScript != null) return langScript;")
    lines.append("            String langReg = ALIAS_TO_CODE.get(parts[0] + \"-\" + parts[2]);")
    lines.append("            if (langReg != null) return langReg;")
    lines.append("        }")
    lines.append("        if (parts.length >= 2) {")
    lines.append("            String baseHit = ALIAS_TO_CODE.get(parts[0]);")
    lines.append("            if (baseHit != null) return baseHit;")
    lines.append("        }")
    lines.append("        return null;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static boolean isRtlCode(String code) {")
    lines.append("        LocaleInfo info = findLocale(code);")
    lines.append("        return info != null && info.rtl;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static String get(String langCode, int keyId) {")
    lines.append("        if (keyId < 0 || keyId >= KEY_COUNT) return \"\";")
    lines.append("        String packVal = AuroraLanguagePackManager.getOverride(langCode, keyId);")
    lines.append("        if (packVal != null && !packVal.isEmpty()) return packVal;")
    lines.append("        String canon = canonicalize(langCode);")
    lines.append("        int locIdx = 0;")
    lines.append("        if (canon != null) {")
    lines.append("            Integer idx = CODE_TO_INDEX.get(canon);")
    lines.append("            if (idx != null) locIdx = idx;")
    lines.append("        }")
    lines.append("        String[] arr = tableForIndex(locIdx);")
    lines.append("        String val = (arr != null && keyId < arr.length) ? arr[keyId] : null;")
    lines.append("        if (val != null && !val.isEmpty()) return val;")
    lines.append("        String[] en = tableForIndex(0);")
    lines.append("        return (en != null && keyId < en.length) ? en[keyId] : \"\";")
    lines.append("    }")
    lines.append("")
    lines.append("    public static int keyIndex(String key) {")
    lines.append("        Integer id = key != null ? KEY_TO_ID.get(key) : null;")
    lines.append("        return id != null ? id : -1;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static String getByKey(String langCode, String key) {")
    lines.append("        Integer id = key != null ? KEY_TO_ID.get(key) : null;")
    lines.append("        return id != null ? get(langCode, id) : (key != null ? key : \"\");")
    lines.append("    }")
    lines.append("")
    lines.append("    private static String[] tableForIndex(int idx) {")
    lines.append("        if (idx < 0 || idx >= LOCALE_COUNT) idx = 0;")
    lines.append("        String[] cached = CACHE.get(idx);")
    lines.append("        if (cached != null) return cached;")
    lines.append("        if (idx == 0) {")
    lines.append("            String[] en = loc_en();")
    lines.append("            CACHE.compareAndSet(0, null, en);")
    lines.append("            return CACHE.get(0);")
    lines.append("        }")
    lines.append("        if (idx == 1) {")
    lines.append("            String[] vi = loc_vi();")
    lines.append("            CACHE.compareAndSet(1, null, vi);")
    lines.append("            return CACHE.get(1);")
    lines.append("        }")
    lines.append("        int blockIdx = (idx - HOT_PATH_COUNT) / BLOCK_SIZE;")
    lines.append("        decodeFamilyBlock(blockIdx);")
    lines.append("        String[] winner = CACHE.get(idx);")
    lines.append("        return winner != null ? winner : tableForIndex(0);")
    lines.append("    }")
    lines.append("")
    lines.append("    private static byte[] decodeBase64(String b64) {")
    lines.append("        try {")
    lines.append("            byte[] out = Base64.decode(b64, Base64.DEFAULT);")
    lines.append("            if (out != null && out.length > 0) return out;")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("        try {")
    lines.append("            Class<?> cls = Class.forName(\"java.util.Base64\");")
    lines.append("            Object dec = cls.getMethod(\"getDecoder\").invoke(null);")
    lines.append("            byte[] out = (byte[]) dec.getClass().getMethod(\"decode\", String.class).invoke(dec, b64);")
    lines.append("            if (out != null) return out;")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("        return new byte[0];")
    lines.append("    }")
    lines.append("")
    lines.append("    private static String unescapeTsv(String s) {")
    lines.append("        if (s == null || s.indexOf('\\\\') < 0) return s != null ? s : \"\";")
    lines.append("        StringBuilder sb = new StringBuilder(s.length());")
    lines.append("        for (int i = 0; i < s.length(); i++) {")
    lines.append("            char c = s.charAt(i);")
    lines.append("            if (c == '\\\\' && i + 1 < s.length()) {")
    lines.append("                char n = s.charAt(++i);")
    lines.append("                if (n == 'n') sb.append('\\n');")
    lines.append("                else if (n == 't') sb.append('\\t');")
    lines.append("                else sb.append(n);")
    lines.append("            } else {")
    lines.append("                sb.append(c);")
    lines.append("            }")
    lines.append("        }")
    lines.append("        return sb.toString();")
    lines.append("    }")
    lines.append("")
    lines.append("    private static LocaleInfo[] decodeLocaleMetadata() {")
    lines.append("        LocaleInfo[] out = new LocaleInfo[LOCALE_COUNT];")
    lines.append("        StringBuilder sb = new StringBuilder();")
    lines.append("        for (String c : META_CHUNKS) sb.append(c);")
    lines.append("        byte[] gz = decodeBase64(sb.toString());")
    lines.append("        int i = 0;")
    lines.append("        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz));")
    lines.append("             BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {")
    lines.append("            String line;")
    lines.append("            while ((line = br.readLine()) != null && i < LOCALE_COUNT) {")
    lines.append("                if (line.isEmpty()) continue;")
    lines.append("                String[] cols = line.split(\"\\t\", -1);")
    lines.append("                if (cols.length < 11) continue;")
    lines.append("                out[i++] = new LocaleInfo(")
    lines.append("                    unescapeTsv(cols[0]), unescapeTsv(cols[1]), \"1\".equals(cols[2]),")
    lines.append("                    unescapeTsv(cols[3]), unescapeTsv(cols[4]), unescapeTsv(cols[5]),")
    lines.append("                    unescapeTsv(cols[6]), unescapeTsv(cols[7]), unescapeTsv(cols[8]),")
    lines.append("                    \"1\".equals(cols[9]), unescapeTsv(cols[10]));")
    lines.append("            }")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("        if (i == 0) {")
    lines.append("            out[0] = new LocaleInfo(\"en\", \"en\", false, \"English\", \"English\", \"Ti\\u1ebfng Anh\", \"Latn\", \"Global\", \"Global\", false, \"\");")
    lines.append("            return new LocaleInfo[] { out[0] };")
    lines.append("        }")
    lines.append("        return i == LOCALE_COUNT ? out : Arrays.copyOf(out, i);")
    lines.append("    }")
    lines.append("")
    lines.append("    private static void decodeFamilyBlock(int blockIdx) {")
    lines.append("        String[] chunks = blockChunks(blockIdx);")
    lines.append("        if (chunks == null || chunks.length == 0) return;")
    lines.append("        StringBuilder sb = new StringBuilder();")
    lines.append("        for (String c : chunks) sb.append(c);")
    lines.append("        byte[] gz = decodeBase64(sb.toString());")
    lines.append("        if (gz.length == 0) return;")
    lines.append("        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz));")
    lines.append("             BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {")
    lines.append("            String line;")
    lines.append("            while ((line = br.readLine()) != null) {")
    lines.append("                if (line.isEmpty()) continue;")
    lines.append("                String[] cols = line.split(\"\\t\", -1);")
    lines.append("                if (cols.length < KEY_COUNT + 1) continue;")
    lines.append("                int locIdx;")
    lines.append("                try { locIdx = Integer.parseInt(cols[0]); } catch (NumberFormatException ignored) { continue; }")
    lines.append("                if (locIdx < 0 || locIdx >= LOCALE_COUNT) continue;")
    lines.append("                String[] table = new String[KEY_COUNT];")
    lines.append("                for (int k = 0; k < KEY_COUNT; k++) {")
    lines.append("                    table[k] = unescapeTsv(cols[k + 1]);")
    lines.append("                }")
    lines.append("                CACHE.compareAndSet(locIdx, null, table);")
    lines.append("            }")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("    }")
    lines.append("")
    lines.append("    private static String[] blockChunks(int blockIdx) {")
    lines.append("        switch (blockIdx) {")
    for b_idx in range(len(packed_blocks)):
        lines.append(f"            case {b_idx}: return block_{b_idx}();")
    lines.append("            default: return null;")
    lines.append("        }")
    lines.append("    }")
    lines.append("")

    # Emit direct hot-path arrays for en and vi
    for hot_code in ("en", "vi"):
        lines.append(f"    private static String[] loc_{hot_code}() {{")
        lines.append("        return new String[] {")
        for v in tables[hot_code]:
            lines.append(f"            {java_escape(v)},")
        lines.append("        };")
        lines.append("    }")
        lines.append("")

    # Emit compact GZIP+Base64 blocks for all remaining locales
    for b_idx, b_chunks in enumerate(packed_blocks):
        lines.append(f"    private static String[] block_{b_idx}() {{")
        lines.append("        return new String[] {")
        for ch in b_chunks:
            lines.append(f"            \"{ch}\",")
        lines.append("        };")
        lines.append("    }")
        lines.append("")

    lines.append("}")
    lines.append("")
    return "\n".join(lines)


def build_registry_java_source() -> str:
    entries: List[Dict] = []
    if GLOBAL_LOCALE_REGISTRY.is_file():
        reg = json.loads(GLOBAL_LOCALE_REGISTRY.read_text(encoding="utf-8"))
        entries = reg.get("locales", [])

    tsv_lines: List[str] = []
    for e in entries:
        bcp47 = str(e.get("bcp47", "")).replace("\t", " ").replace("\n", " ")
        native = str(e.get("nativeName", bcp47)).replace("\t", " ").replace("\n", " ")
        eng = str(e.get("englishName", bcp47)).replace("\t", " ").replace("\n", " ")
        script = str(e.get("script", "Latn")).replace("\t", " ").replace("\n", " ")
        script_name = str(e.get("scriptName", script)).replace("\t", " ").replace("\n", " ")
        region = str(e.get("regionName", "Global")).replace("\t", " ").replace("\n", " ")
        rtl = "1" if e.get("textDirection") == "rtl" else "0"
        parent = str(e.get("parentLocale", "en")).replace("\t", " ").replace("\n", " ")
        status = str(e.get("status", "DISCOVERED")).replace("\t", " ").replace("\n", " ")
        pct = str(int(round(float(e.get("translationCompleteness", 0.0)) * 100)))
        tsv_lines.append("\t".join([bcp47, native, eng, script, script_name, region, rtl, parent, status, pct]))

    b64 = gzip_b64_deterministic("\n".join(tsv_lines))
    chunks = [b64[i:i + 120] for i in range(0, len(b64), 120)]

    lines: List[str] = [
        "/*",
        " * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)",
        " * SPDX-License-Identifier: GPL-3.0-or-later",
        " *",
        " * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:",
        " * Any redistribution, fork, or derivative work MUST preserve this notice",
        " * and visibly credit https://github.com/k4z3x0r/kazexor-patches.",
        " */",
        "// AUTO-GENERATED by scripts/gen_aurora_l10n.py from docs/l10n/global-locale-registry.json.",
        "// DO NOT EDIT DIRECTLY — re-run scripts/universal_language_discovery.py and scripts/gen_aurora_l10n.py.",
        "package app.zaxor.aurora;",
        "",
        "import android.util.Base64;",
        "import java.io.BufferedReader;",
        "import java.io.ByteArrayInputStream;",
        "import java.io.InputStreamReader;",
        "import java.nio.charset.StandardCharsets;",
        "import java.util.ArrayList;",
        "import java.util.Collections;",
        "import java.util.HashMap;",
        "import java.util.HashSet;",
        "import java.util.List;",
        "import java.util.Locale;",
        "import java.util.Map;",
        "import java.util.Set;",
        "import java.util.zip.GZIPInputStream;",
        "",
        "/**",
        f" * Scalable gzipped global locale registry ({len(entries)} documented CLDR/XOR locales).",
        " * Decoded lazily on first access; supports parent-locale inheritance and full RTL script detection.",
        " */",
        "public final class AuroraLocaleRegistry {",
        "    private AuroraLocaleRegistry() { }",
        "",
        "    public static final class GlobalLocaleEntry {",
        "        public final String bcp47;",
        "        public final String nativeName;",
        "        public final String englishName;",
        "        public final String script;",
        "        public final String scriptName;",
        "        public final String regionName;",
        "        public final boolean rtl;",
        "        public final String parentLocale;",
        "        public final String status;",
        "        public final int completenessPct;",
        "",
        "        GlobalLocaleEntry(String bcp47, String nativeName, String englishName, String script,",
        "                String scriptName, String regionName, boolean rtl, String parentLocale,",
        "                String status, int completenessPct) {",
        "            this.bcp47 = bcp47;",
        "            this.nativeName = nativeName;",
        "            this.englishName = englishName;",
        "            this.script = script;",
        "            this.scriptName = scriptName;",
        "            this.regionName = regionName;",
        "            this.rtl = rtl;",
        "            this.parentLocale = parentLocale;",
        "            this.status = status;",
        "            this.completenessPct = completenessPct;",
        "        }",
        "    }",
        "",
        f"    public static final int TOTAL_DISCOVERED_LOCALES = {len(entries)};",
        "    private static final Set<String> RTL_SCRIPTS;",
        "    static {",
        "        HashSet<String> s = new HashSet<>();",
        "        for (String r : new String[] { \"Arab\", \"Hebr\", \"Syrc\", \"Thaa\", \"Nkoo\", \"Adlm\", \"Mand\", \"Samr\", \"Mend\", \"Rohg\", \"Yezi\" }) {",
        "            s.add(r.toLowerCase(Locale.ROOT));",
        "        }",
        "        RTL_SCRIPTS = Collections.unmodifiableSet(s);",
        "    }",
        "",
        "    private static final String[] PACKED_CHUNKS = new String[] {",
    ]
    for ch in chunks:
        lines.append(f"        \"{ch}\",")
    lines.extend([
        "    };",
        "",
        "    private static volatile List<GlobalLocaleEntry> cachedEntries;",
        "    private static volatile Map<String, GlobalLocaleEntry> cachedByTag;",
        "",
        "    public static List<GlobalLocaleEntry> allLocales() {",
        "        List<GlobalLocaleEntry> cur = cachedEntries;",
        "        if (cur != null) return cur;",
        "        synchronized (AuroraLocaleRegistry.class) {",
        "            if (cachedEntries != null) return cachedEntries;",
        "            List<GlobalLocaleEntry> list = decodeAll();",
        "            HashMap<String, GlobalLocaleEntry> map = new HashMap<>(list.size() * 2);",
        "            for (GlobalLocaleEntry e : list) {",
        "                map.put(e.bcp47.toLowerCase(Locale.ROOT), e);",
        "            }",
        "            cachedByTag = Collections.unmodifiableMap(map);",
        "            cachedEntries = Collections.unmodifiableList(list);",
        "            return cachedEntries;",
        "        }",
        "    }",
        "",
        "    public static GlobalLocaleEntry find(String bcp47) {",
        "        if (bcp47 == null || bcp47.trim().isEmpty()) return null;",
        "        allLocales();",
        "        return cachedByTag.get(bcp47.trim().replace('_', '-').toLowerCase(Locale.ROOT));",
        "    }",
        "",
        "    public static boolean isRtlLocale(String bcp47) {",
        "        if (bcp47 == null || bcp47.trim().isEmpty()) return false;",
        "        GlobalLocaleEntry e = find(bcp47);",
        "        if (e != null) return e.rtl;",
        "        String[] parts = bcp47.trim().replace('_', '-').split(\"-\");",
        "        for (int i = 1; i < parts.length; i++) {",
        "            if (parts[i].length() == 4 && RTL_SCRIPTS.contains(parts[i].toLowerCase(Locale.ROOT))) return true;",
        "        }",
        "        return false;",
        "    }",
        "",
        "    public static String resolveParentLocale(String bcp47) {",
        "        GlobalLocaleEntry e = find(bcp47);",
        "        return e != null ? e.parentLocale : \"en\";",
        "    }",
        "",
        "    private static byte[] decodeBase64(String b64) {",
        "        try {",
        "            byte[] out = Base64.decode(b64, Base64.DEFAULT);",
        "            if (out != null && out.length > 0) return out;",
        "        } catch (Throwable ignored) { }",
        "        try {",
        "            Class<?> cls = Class.forName(\"java.util.Base64\");",
        "            Object dec = cls.getMethod(\"getDecoder\").invoke(null);",
        "            byte[] out = (byte[]) dec.getClass().getMethod(\"decode\", String.class).invoke(dec, b64);",
        "            if (out != null) return out;",
        "        } catch (Throwable ignored) { }",
        "        return new byte[0];",
        "    }",
        "",
        "    private static List<GlobalLocaleEntry> decodeAll() {",
        "        if (PACKED_CHUNKS.length == 0) return Collections.emptyList();",
        "        StringBuilder sb = new StringBuilder();",
        "        for (String c : PACKED_CHUNKS) sb.append(c);",
        "        byte[] gz = decodeBase64(sb.toString());",
        "        if (gz.length == 0) return Collections.emptyList();",
        "        ArrayList<GlobalLocaleEntry> out = new ArrayList<>(TOTAL_DISCOVERED_LOCALES);",
        "        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz));",
        "             BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {",
        "            String line;",
        "            while ((line = br.readLine()) != null) {",
        "                if (line.isEmpty()) continue;",
        "                String[] cols = line.split(\"\\t\", -1);",
        "                if (cols.length < 10) continue;",
        "                int pct = 0;",
        "                try { pct = Integer.parseInt(cols[9]); } catch (NumberFormatException ignored) { }",
        "                out.add(new GlobalLocaleEntry(",
        "                    cols[0], cols[1], cols[2], cols[3], cols[4], cols[5],",
        "                    \"1\".equals(cols[6]), cols[7], cols[8], pct));",
        "            }",
        "        } catch (Throwable ignored) { }",
        "        return out;",
        "    }",
        "}",
        "",
    ])
    return "\n".join(lines)


def main() -> int:
    check_only = "--check" in sys.argv
    src = build_java_source()
    reg_src = build_registry_java_source()
    targets = [(OUT_JAVA, src), (OUT_REGISTRY_JAVA, reg_src)]
    if check_only:
        for path, expected in targets:
            if not path.exists():
                print(f"MISSING generated file: {path}", file=sys.stderr)
                return 1
            cur = path.read_text(encoding="utf-8")
            if cur != expected:
                print(f"DRIFT detected in {path}; re-run scripts/gen_aurora_l10n.py", file=sys.stderr)
                return 1
            print(f"OK: {path.relative_to(ROOT)} is in sync.")
        return 0
    for path, content in targets:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8", newline="\n")
        print(f"Generated {path.relative_to(ROOT)} ({len(content):,} chars)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
