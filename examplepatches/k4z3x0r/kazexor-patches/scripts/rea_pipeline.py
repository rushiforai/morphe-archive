#!/usr/bin/env python3
"""
KazeXor REA Pipeline — Automated, Resumable, SHA-256-Keyed Reverse Engineering Baseline Engine.

Runs clean JADX + Smali extraction, AndroidManifest/Component parsing, DEX string pool
indexing, Resource ID indexing, Native ELF/JNI analysis, SQLite index construction,
Patch Compatibility Cross-Reference, and Architecture Map generation for all 19 baseline APKs.
"""
from __future__ import annotations

import argparse
import json
import os
import pathlib
import re
import sqlite3
import struct
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
import zipfile
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime, timezone
from typing import Any, Dict, Iterable, List, Optional, Set, Tuple

ROOT = pathlib.Path(__file__).resolve().parents[1]
JADX_JAR = pathlib.Path(r"C:\tools\jadx-headless-mcp-0.8.0-all.jar")
ENGINE_DIR = ROOT / "tools" / "rea-engine"
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


def load_json(path: pathlib.Path, default: Any = None) -> Any:
    if path.is_file():
        return json.loads(path.read_text(encoding="utf-8"))
    return default


def save_json(path: pathlib.Path, data: Any) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def _strip_kotlin_comments_and_templates(src: str) -> str:
    """Strip Kotlin block/line comments and string interpolations before descriptor scanning."""
    no_block = re.sub(r"/\*.*?\*/", " ", src, flags=re.DOTALL)
    no_line = re.sub(r"//[^\n]*", " ", no_block)
    no_interp = re.sub(r"\$\{[^}]+\}|\$[A-Za-z_][A-Za-z0-9_]*", "TEMPLATE_", no_line)
    return no_interp


def collect_patch_references(slug: str) -> Dict[str, Any]:
    """Scan existing KazeXor Kotlin patch files for class/method/resource references."""
    patch_dir = ROOT / "patches" / "src" / "main" / "kotlin" / "app" / "zaxor" / "patches" / slug
    files_info: List[Dict[str, Any]] = []
    all_target_classes: Set[str] = set()
    if not patch_dir.is_dir():
        return {"patchDir": str(patch_dir), "files": [], "targetClasses": []}

    desc_re = re.compile(r'(?<![A-Za-z0-9_$])L([a-zA-Z0-9_$/]+);')
    optional_guard_re = re.compile(
        r"\b(methodOrNull|classDefByOrNull|bindHermesWithDexVoidGuard|bindHermes|bindHermesFeature|HermesKernel)\b"
    )
    ignored_prefixes = (
        "java.", "javax.", "kotlin.", "kotlinx.", "android.", "androidx.",
        "org.json.", "org.xml.", "org.w3c.", "dalvik.", "sun.",
        "app.zaxor.", "app.morphe.",
    )
    for kt in sorted(patch_dir.rglob("*.kt")):
        raw_text = kt.read_text(encoding="utf-8", errors="replace")
        text = _strip_kotlin_comments_and_templates(raw_text)
        has_optional_guard = bool(optional_guard_re.search(text))
        # Extract non-extension, non-framework Smali descriptors
        classes: Set[str] = set()
        for m in desc_re.finditer(text):
            raw = m.group(1)
            if raw.startswith("TEMPLATE_"):
                continue
            dotted = raw.replace("/", ".")
            if dotted.startswith(ignored_prefixes) or "TEMPLATE_" in dotted:
                continue
            if len(dotted) < 4 or "." not in dotted:
                continue
            classes.add(dotted)
            all_target_classes.add(dotted.split("$")[0])
        patch_names = re.findall(r'name\s*=\s*"([^"]+)"', text)
        files_info.append({
            "relPath": kt.relative_to(ROOT).as_posix(),
            "patchNames": patch_names,
            "referencedClasses": sorted(classes),
            "hasOptionalFallbackGuard": has_optional_guard,
        })
    return {
        "patchDir": patch_dir.relative_to(ROOT).as_posix(),
        "files": files_info,
        "targetClasses": sorted(all_target_classes),
    }


def decode_uleb128(data: bytes, offset: int) -> Tuple[int, int]:
    result = 0
    shift = 0
    while offset < len(data):
        byte = data[offset]
        offset += 1
        result |= (byte & 0x7F) << shift
        if (byte & 0x80) == 0:
            break
        shift += 7
    return result, offset


def classify_string(s: str) -> Optional[str]:
    if len(s) < 4 or len(s) > 220:
        return None
    if any(ord(c) < 32 or ord(c) > 126 for c in s):
        return None
    if s.startswith(("http://", "https://", "wss://", "ws://")):
        return "url"
    if s.startswith(("android.intent.action.", "android.permission.")):
        return "android_api"
    if "/" in s and s.endswith(".so"):
        return "native_lib"
    if re.fullmatch(r"[a-z][a-z0-9_]*(\.[a-zA-Z0-9_]+){2,}", s):
        return "identifier"
    if any(k in s.lower() for k in ("settings", "preference", "experiment", "feature_flag", "ab_test", "analytics", "telemetry", "sponsored", "promo", "graphql", "/api/", "oauth", "billing", "subscription")):
        return "keyword_signal"
    return None


def extract_dex_strings(apk_path: pathlib.Path, max_strings: int = 25000) -> List[Tuple[str, str]]:
    """Fast binary DEX string_ids parser directly from APK zip."""
    seen: Set[str] = set()
    results: List[Tuple[str, str]] = []
    with zipfile.ZipFile(apk_path, "r") as zf:
        dex_names = sorted(n for n in zf.namelist() if re.fullmatch(r"classes\d*\.dex", n))
        for dex_name in dex_names:
            if len(results) >= max_strings:
                break
            data = zf.read(dex_name)
            if len(data) < 112 or not data.startswith(b"dex\n"):
                continue
            string_ids_size, string_ids_off = struct.unpack_from("<II", data, 56)
            limit = min(string_ids_size, 150000)
            for i in range(limit):
                if len(results) >= max_strings:
                    break
                entry_off = string_ids_off + i * 4
                if entry_off + 4 > len(data):
                    break
                str_data_off = struct.unpack_from("<I", data, entry_off)[0]
                if str_data_off >= len(data):
                    continue
                utf16_len, p = decode_uleb128(data, str_data_off)
                if utf16_len < 4 or utf16_len > 220:
                    continue
                end = data.find(b"\x00", p, min(len(data), p + 260))
                if end == -1:
                    continue
                try:
                    val = data[p:end].decode("utf-8")
                except UnicodeDecodeError:
                    continue
                cat = classify_string(val)
                if cat and val not in seen:
                    seen.add(val)
                    results.append((val, cat))
    return results


def parse_manifest(manifest_path: pathlib.Path, fallback_pkg: str) -> Dict[str, Any]:
    out: Dict[str, Any] = {
        "manifestParsed": False,
        "packageName": fallback_pkg,
        "applicationName": None,
        "debuggable": False,
        "allowBackup": None,
        "usesCleartextTraffic": None,
        "networkSecurityConfig": None,
        "permissions": [],
        "activities": [],
        "services": [],
        "receivers": [],
        "providers": [],
        "deepLinkSchemes": [],
    }
    if not manifest_path.is_file():
        return out
    try:
        tree = ET.parse(manifest_path)
        root = tree.getroot()
    except Exception:
        return out

    out["manifestParsed"] = True
    out["packageName"] = root.attrib.get("package", fallback_pkg)
    perms = set()
    for up in root.findall("uses-permission"):
        n = up.attrib.get(f"{ANDROID_NS}name")
        if n:
            perms.add(n)
    out["permissions"] = sorted(perms)

    app = root.find("application")
    if app is None:
        return out
    out["applicationName"] = app.attrib.get(f"{ANDROID_NS}name")
    out["debuggable"] = app.attrib.get(f"{ANDROID_NS}debuggable", "false").lower() == "true"
    out["allowBackup"] = app.attrib.get(f"{ANDROID_NS}allowBackup")
    out["usesCleartextTraffic"] = app.attrib.get(f"{ANDROID_NS}usesCleartextTraffic")
    out["networkSecurityConfig"] = app.attrib.get(f"{ANDROID_NS}networkSecurityConfig")

    schemes: Set[str] = set()
    for tag, key in (("activity", "activities"), ("activity-alias", "activities"), ("service", "services"), ("receiver", "receivers"), ("provider", "providers")):
        items = []
        for elem in app.findall(tag):
            name = elem.attrib.get(f"{ANDROID_NS}name", "")
            exported_raw = elem.attrib.get(f"{ANDROID_NS}exported")
            actions = []
            for ifilter in elem.findall("intent-filter"):
                for act in ifilter.findall("action"):
                    an = act.attrib.get(f"{ANDROID_NS}name")
                    if an:
                        actions.append(an)
                for dat in ifilter.findall("data"):
                    sc = dat.attrib.get(f"{ANDROID_NS}scheme")
                    if sc:
                        schemes.add(sc)
            exported = (exported_raw.lower() == "true") if exported_raw is not None else bool(actions)
            items.append({
                "name": name,
                "exported": exported,
                "actions": sorted(set(actions)),
            })
        out[key].extend(items)
    out["deepLinkSchemes"] = sorted(schemes)
    return out


def parse_public_resources(res_dir: pathlib.Path) -> List[Tuple[str, str, str]]:
    """Extract (res_id, res_type, res_name) from decoded res/values/public.xml."""
    public_xml = res_dir / "res" / "values" / "public.xml"
    if not public_xml.is_file():
        return []
    rows: List[Tuple[str, str, str]] = []
    try:
        for _, elem in ET.iterparse(public_xml, events=("end",)):
            if elem.tag == "public":
                rid = elem.attrib.get("id", "")
                rtype = elem.attrib.get("type", "")
                rname = elem.attrib.get("name", "")
                if rid and rtype and rname:
                    rows.append((rid, rtype, rname))
                elem.clear()
    except Exception:
        pass
    return rows


def inspect_native_libs(apk_files: List[pathlib.Path]) -> List[Dict[str, Any]]:
    """Inspect .so files across base + split APKs: ELF header & JNI symbol scan."""
    jni_re = re.compile(rb"(?:JNI_OnLoad|Java_[A-Za-z0-9_]{4,120})")
    seen: Set[Tuple[str, str]] = set()
    libs: List[Dict[str, Any]] = []
    arch_map = {3: "x86", 40: "armeabi-v7a", 62: "x86_64", 183: "arm64-v8a"}
    for apk in apk_files:
        if not apk.is_file():
            continue
        with zipfile.ZipFile(apk, "r") as zf:
            for zi in zf.infolist():
                if not (zi.filename.startswith("lib/") and zi.filename.endswith(".so")):
                    continue
                parts = zi.filename.split("/")
                if len(parts) < 3:
                    continue
                abi, lib_name = parts[1], parts[-1]
                if (abi, lib_name) in seen:
                    continue
                seen.add((abi, lib_name))
                elf_arch = abi
                jni_syms: List[str] = []
                try:
                    raw = zf.read(zi.filename)
                    if len(raw) >= 20 and raw[:4] == b"\x7fELF":
                        e_machine = struct.unpack_from("<H", raw, 18)[0]
                        elf_arch = arch_map.get(e_machine, f"elf_{e_machine}")
                    # Scan up to first 6 MB for JNI symbols (fast & low memory)
                    sample = raw[:6 * 1024 * 1024]
                    found = sorted({m.group(0).decode("ascii", errors="ignore") for m in jni_re.finditer(sample)})
                    jni_syms = found[:40]
                except Exception:
                    pass
                libs.append({
                    "abi": abi,
                    "libName": lib_name,
                    "sourceApk": apk.name,
                    "sizeBytes": zi.file_size,
                    "elfArch": elf_arch,
                    "jniExportCount": len(jni_syms),
                    "sampleJniExports": jni_syms,
                })
    libs.sort(key=lambda x: (-x["sizeBytes"], x["libName"]))
    return libs


def build_sqlite_index(
    app_out: pathlib.Path,
    strings_list: List[Tuple[str, str]],
    resources_list: List[Tuple[str, str, str]],
    native_libs: List[Dict[str, Any]],
    manifest_info: Dict[str, Any],
) -> Dict[str, int]:
    idx_dir = app_out / "indexes"
    db_path = idx_dir / "rea_index.sqlite"
    if db_path.exists():
        db_path.unlink()

    conn = sqlite3.connect(str(db_path))
    cur = conn.cursor()
    cur.executescript("""
        PRAGMA synchronous = OFF;
        PRAGMA journal_mode = MEMORY;
        CREATE TABLE classes (
            full_name TEXT PRIMARY KEY,
            raw_name TEXT,
            pkg TEXT,
            short_name TEXT,
            super_class TEXT,
            interfaces TEXT,
            access TEXT,
            obfuscated INTEGER,
            is_app_pkg INTEGER,
            methods INTEGER,
            fields INTEGER
        );
        CREATE TABLE methods (
            cls TEXT,
            name TEXT,
            short_id TEXT,
            ret TEXT,
            access TEXT
        );
        CREATE TABLE fields (
            cls TEXT,
            name TEXT,
            type TEXT,
            access TEXT
        );
        CREATE TABLE strings (
            value TEXT,
            category TEXT
        );
        CREATE TABLE resources (
            res_id TEXT,
            res_type TEXT,
            res_name TEXT
        );
        CREATE TABLE xrefs (
            target TEXT PRIMARY KEY,
            use_in_count INTEGER,
            sample_callers TEXT
        );
        CREATE TABLE native_libs (
            abi TEXT,
            lib_name TEXT,
            size_bytes INTEGER,
            elf_arch TEXT,
            jni_exports TEXT
        );
        CREATE TABLE entry_points (
            component_type TEXT,
            name TEXT,
            exported INTEGER,
            intent_actions TEXT
        );
        CREATE TABLE dependencies (
            src_pkg TEXT,
            dst_pkg TEXT,
            weight INTEGER
        );
    """)

    counts = {
        "classes": 0,
        "methods": 0,
        "fields": 0,
        "strings": len(strings_list),
        "resources": len(resources_list),
        "xrefs": 0,
        "native_libs": len(native_libs),
        "entry_points": 0,
        "dependencies": 0,
    }

    # Classes
    cls_file = idx_dir / "classes.jsonl"
    if cls_file.is_file():
        batch = []
        with cls_file.open("r", encoding="utf-8") as f:
            for line in f:
                if not line.strip():
                    continue
                o = json.loads(line)
                batch.append((
                    o["fullName"], o["rawName"], o["pkg"], o["shortName"],
                    o["superClass"], json.dumps(o["interfaces"]), o["access"],
                    1 if o["obfuscated"] else 0, 1 if o["isAppPkg"] else 0,
                    o["methods"], o["fields"],
                ))
                counts["classes"] += 1
                if len(batch) >= 5000:
                    cur.executemany("INSERT OR REPLACE INTO classes VALUES (?,?,?,?,?,?,?,?,?,?,?)", batch)
                    batch.clear()
        if batch:
            cur.executemany("INSERT OR REPLACE INTO classes VALUES (?,?,?,?,?,?,?,?,?,?,?)", batch)

    # Methods
    mth_file = idx_dir / "methods.jsonl"
    if mth_file.is_file():
        batch = []
        with mth_file.open("r", encoding="utf-8") as f:
            for line in f:
                if not line.strip():
                    continue
                o = json.loads(line)
                batch.append((o["cls"], o["name"], o["shortId"], o["ret"], o["access"]))
                counts["methods"] += 1
                if len(batch) >= 10000:
                    cur.executemany("INSERT INTO methods VALUES (?,?,?,?,?)", batch)
                    batch.clear()
        if batch:
            cur.executemany("INSERT INTO methods VALUES (?,?,?,?,?)", batch)

    # Fields
    fld_file = idx_dir / "fields.jsonl"
    if fld_file.is_file():
        batch = []
        with fld_file.open("r", encoding="utf-8") as f:
            for line in f:
                if not line.strip():
                    continue
                o = json.loads(line)
                batch.append((o["cls"], o["name"], o["type"], o["access"]))
                counts["fields"] += 1
                if len(batch) >= 10000:
                    cur.executemany("INSERT INTO fields VALUES (?,?,?,?)", batch)
                    batch.clear()
        if batch:
            cur.executemany("INSERT INTO fields VALUES (?,?,?,?)", batch)

    # Strings
    if strings_list:
        cur.executemany("INSERT INTO strings VALUES (?,?)", strings_list)

    # Resources
    if resources_list:
        cur.executemany("INSERT INTO resources VALUES (?,?,?)", resources_list)

    # Xrefs
    xref_file = idx_dir / "xrefs.jsonl"
    if xref_file.is_file():
        batch = []
        with xref_file.open("r", encoding="utf-8") as f:
            for line in f:
                if not line.strip():
                    continue
                o = json.loads(line)
                batch.append((o["target"], o["useInCount"], json.dumps(o["sampleCallers"])))
                counts["xrefs"] += 1
        if batch:
            cur.executemany("INSERT OR REPLACE INTO xrefs VALUES (?,?,?)", batch)

    # Native libs
    if native_libs:
        cur.executemany(
            "INSERT INTO native_libs VALUES (?,?,?,?,?)",
            [(n["abi"], n["libName"], n["sizeBytes"], n["elfArch"], json.dumps(n["sampleJniExports"])) for n in native_libs],
        )

    # Entry points
    ep_batch = []
    if manifest_info.get("applicationName"):
        ep_batch.append(("application", manifest_info["applicationName"], 0, "[]"))
    for ctype, key in (("activity", "activities"), ("service", "services"), ("receiver", "receivers"), ("provider", "providers")):
        for item in manifest_info.get(key, []):
            ep_batch.append((ctype, item["name"], 1 if item["exported"] else 0, json.dumps(item["actions"])))
    counts["entry_points"] = len(ep_batch)
    if ep_batch:
        cur.executemany("INSERT INTO entry_points VALUES (?,?,?,?)", ep_batch)

    # Dependencies
    dep_doc = load_json(idx_dir / "dependencies.json", {})
    edges = dep_doc.get("edges", [])
    counts["dependencies"] = len(edges)
    if edges:
        cur.executemany("INSERT INTO dependencies VALUES (?,?,?)", [(e["from"], e["to"], e["weight"]) for e in edges])

    cur.executescript("""
        CREATE INDEX idx_classes_pkg ON classes(pkg);
        CREATE INDEX idx_classes_short ON classes(short_name);
        CREATE INDEX idx_methods_cls ON methods(cls);
        CREATE INDEX idx_methods_name ON methods(name);
        CREATE INDEX idx_fields_cls ON fields(cls);
        CREATE INDEX idx_fields_name ON fields(name);
        CREATE INDEX idx_strings_cat ON strings(category);
        CREATE INDEX idx_resources_name ON resources(res_name);
        CREATE INDEX idx_resources_id ON resources(res_id);
        CREATE INDEX idx_ep_type ON entry_points(component_type);
    """)
    conn.commit()
    conn.close()
    return counts


def evaluate_patch_compatibility(app_out: pathlib.Path, patch_refs: Dict[str, Any]) -> Dict[str, Any]:
    """Cross-reference KazeXor Kotlin patch targets against the new stock APK SQLite index."""
    db_path = app_out / "indexes" / "rea_index.sqlite"
    conn = sqlite3.connect(str(db_path))
    cur = conn.cursor()

    existing_classes: Set[str] = set()
    for full_name, raw_name in cur.execute("SELECT full_name, raw_name FROM classes"):
        if full_name:
            existing_classes.add(full_name)
            existing_classes.add(full_name.split("$")[0])
        if raw_name:
            existing_classes.add(raw_name)
            existing_classes.add(raw_name.replace("$", "."))
            existing_classes.add(raw_name.split("$")[0])
    conn.close()

    file_reports: List[Dict[str, Any]] = []
    total_refs = 0
    matched_refs = 0
    missing_refs_all: List[str] = []
    optional_fallback_all: List[str] = []

    for f in patch_refs.get("files", []):
        refs = f["referencedClasses"]
        has_opt = bool(f.get("hasOptionalFallbackGuard"))
        matched = [c for c in refs if c in existing_classes or c.replace("$", ".") in existing_classes]
        unmatched = [c for c in refs if c not in existing_classes and c.replace("$", ".") not in existing_classes]
        total_refs += len(refs)
        matched_refs += len(matched)
        if has_opt:
            optional_fallback_all.extend(unmatched)
            missing = []
        else:
            missing = unmatched
            missing_refs_all.extend(missing)
        if not refs:
            status = "RUNTIME_OR_CONFIG_ONLY"
        elif not unmatched:
            status = "VERIFIED_SYMBOLS_PRESENT"
        elif has_opt and not missing:
            status = "OPTIONAL_MULTIGEN_FALLBACK_GUARDED"
        else:
            status = "NEEDS_REVIEW_MISSING_SYMBOLS"
        file_reports.append({
            "file": f["relPath"],
            "patchNames": f["patchNames"],
            "status": status,
            "matchedCount": len(matched),
            "missingCount": len(missing),
            "missingClasses": missing,
            "optionalFallbackClasses": unmatched if has_opt else [],
        })

    unique_missing = sorted(set(missing_refs_all))
    unique_optional = sorted(set(optional_fallback_all))
    if total_refs == 0 or not unique_missing:
        risk = "LOW"
    elif len(unique_missing) <= 3:
        risk = "MEDIUM"
    else:
        risk = "HIGH"

    return {
        "totalPatchFiles": len(file_reports),
        "totalReferencedClasses": total_refs,
        "matchedReferencedClasses": matched_refs,
        "optionalLegacyFallbackCount": len(unique_optional),
        "optionalLegacyFallbackClasses": unique_optional,
        "missingUniqueClassesCount": len(unique_missing),
        "missingUniqueClasses": unique_missing,
        "compatibilityRisk": risk,
        "files": file_reports,
    }


def write_app_architecture_md(
    app_spec: Dict[str, Any],
    jadx_summary: Dict[str, Any],
    manifest_info: Dict[str, Any],
    dep_doc: Dict[str, Any],
    native_libs: List[Dict[str, Any]],
    compat_report: Dict[str, Any],
    out_path: pathlib.Path,
) -> None:
    obf_pct = round(jadx_summary.get("obfuscationRatio", 0.0) * 100.0, 2)
    top_pkgs = dep_doc.get("topPackages", [])[:15]
    top_native = native_libs[:12]

    lines = [
        f"# {app_spec['appName']} — Clean REA Architecture Baseline",
        "",
        f"- **Package:** `{app_spec['packageName']}`",
        f"- **Baseline Version:** `{app_spec['versionName']}` (versionCode `{app_spec['versionCode']}`)",
        f"- **Base APK SHA-256:** `{app_spec['sha256']}`",
        f"- **SDK Range:** minSdk `{app_spec.get('minSdk')}` · targetSdk `{app_spec.get('targetSdk')}`",
        f"- **DEX / Splits:** `{app_spec['totalDexCount']}` DEX files · `{app_spec['splitCount']}` split APKs · ABIs `{', '.join(app_spec.get('abis') or ['none'])}`",
        f"- **Application Class:** `{manifest_info.get('applicationName') or 'default android.app.Application'}`",
        f"- **Launchable Activity:** `{app_spec.get('launchableActivity') or 'unknown'}`",
        "",
        "## Codebase & Obfuscation Metrics",
        "",
        f"| Metric | Value |",
        f"|---|---|",
        f"| Total Classes | {jadx_summary.get('totalClasses', 0):,} |",
        f"| Total Methods | {jadx_summary.get('totalMethods', 0):,} |",
        f"| Total Fields | {jadx_summary.get('totalFields', 0):,} |",
        f"| App-Package Classes | {jadx_summary.get('appPackageClasses', 0):,} |",
        f"| Obfuscated Classes (heuristic) | {jadx_summary.get('obfuscatedClasses', 0):,} ({obf_pct}%) |",
        f"| Priority Java Decompiled | {jadx_summary.get('decompiledJavaFiles', 0)} (errors: {jadx_summary.get('decompileErrors', 0)}) |",
        f"| Priority Smali Disassembled | {jadx_summary.get('smaliFiles', 0)} (errors: {jadx_summary.get('smaliErrors', 0)}) |",
        f"| Activities / Services / Receivers / Providers | {len(manifest_info.get('activities', []))} / {len(manifest_info.get('services', []))} / {len(manifest_info.get('receivers', []))} / {len(manifest_info.get('providers', []))} |",
        f"| Native Libraries (.so) | {len(native_libs)} |",
        "",
        "## Top Package Modules",
        "",
        "| Package Prefix | Classes |",
        "|---|---:|",
    ]
    for p in top_pkgs:
        lines.append(f"| `{p['package']}` | {p['classCount']:,} |")

    lines.extend(["", "## Top Native Libraries", ""])
    if top_native:
        lines.extend(["| Library | ABI | Size (KB) | JNI Exports |", "|---|---|---:|---:|"])
        for n in top_native:
            lines.append(f"| `{n['libName']}` | `{n['abi']}` | {round(n['sizeBytes'] / 1024, 1)} | {n['jniExportCount']} |")
    else:
        lines.append("No native `.so` libraries detected in base or split APKs.")

    lines.extend([
        "",
        "## Patch Compatibility Baseline (Static Symbol Cross-Reference)",
        "",
        f"- **Risk Rating:** `{compat_report['compatibilityRisk']}`",
        f"- **Patch Kotlin Files Audited:** `{compat_report['totalPatchFiles']}`",
        f"- **Referenced Host Classes Matched:** `{compat_report['matchedReferencedClasses']}/{compat_report['totalReferencedClasses']}`",
        f"- **Missing Unique Classes:** `{compat_report['missingUniqueClassesCount']}`",
    ])
    if compat_report["missingUniqueClasses"]:
        lines.append("")
        lines.append("### Missing / Renamed Class Symbols to Review")
        for c in compat_report["missingUniqueClasses"][:30]:
            lines.append(f"- `{c}`")

    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def analyze_app(app_spec: Dict[str, Any], force: bool, max_decompile: int, max_smali: int, timeout_sec: int, xmx: str = "2g") -> Dict[str, Any]:
    slug = app_spec["slug"]
    app_out = ROOT / "rea" / "apps" / slug
    t0 = time.time()

    patch_refs = collect_patch_references(slug)
    targets_csv = ",".join(patch_refs["targetClasses"][:120])

    apk_path = ROOT / app_spec["apkRelPath"]
    cp = f"{ENGINE_DIR};{JADX_JAR}"
    cmd = [
        "java", f"-Xmx{xmx}", "-cp", cp, "ReaExtractor",
        "--apk", str(apk_path),
        "--out", str(app_out),
        "--app-pkg", app_spec["packageName"],
        "--threads", "4",
        "--max-decompile", str(max_decompile),
        "--max-smali", str(max_smali),
    ]
    if targets_csv:
        cmd.extend(["--targets", targets_csv])

    proc = subprocess.run(
        cmd,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        timeout=timeout_sec,
    )
    if proc.returncode != 0:
        return {
            "slug": slug,
            "status": "FAIL",
            "error": (proc.stderr or proc.stdout)[-500:],
            "elapsedSec": round(time.time() - t0, 2),
        }

    # Parse manifest, DEX strings, resources, native libs
    manifest_info = parse_manifest(app_out / "metadata" / "manifest.xml", app_spec["packageName"])
    save_json(app_out / "metadata" / "apk_metadata.json", {
        **app_spec,
        "manifest": {
            "applicationName": manifest_info["applicationName"],
            "debuggable": manifest_info["debuggable"],
            "allowBackup": manifest_info["allowBackup"],
            "usesCleartextTraffic": manifest_info["usesCleartextTraffic"],
            "networkSecurityConfig": manifest_info["networkSecurityConfig"],
            "deepLinkSchemes": manifest_info["deepLinkSchemes"],
            "activitiesCount": len(manifest_info["activities"]),
            "servicesCount": len(manifest_info["services"]),
            "receiversCount": len(manifest_info["receivers"]),
            "providersCount": len(manifest_info["providers"]),
        },
    })
    save_json(app_out / "indexes" / "entry_points.json", {
        "application": manifest_info["applicationName"],
        "launchableActivity": app_spec.get("launchableActivity"),
        "deepLinkSchemes": manifest_info["deepLinkSchemes"],
        "activities": manifest_info["activities"],
        "services": manifest_info["services"],
        "receivers": manifest_info["receivers"],
        "providers": manifest_info["providers"],
    })

    strings_list = extract_dex_strings(apk_path)
    resources_list = parse_public_resources(app_out / "resources")

    all_apks = [apk_path] + [ROOT / sp["relPath"] for sp in app_spec.get("splits", [])]
    native_libs = inspect_native_libs(all_apks)
    save_json(app_out / "native" / "native_libs.json", {
        "packageName": app_spec["packageName"],
        "versionName": app_spec["versionName"],
        "versionCode": app_spec["versionCode"],
        "sha256": app_spec["sha256"],
        "abis": app_spec.get("abis", []),
        "totalLibraries": len(native_libs),
        "libraries": native_libs,
    })

    sqlite_counts = build_sqlite_index(app_out, strings_list, resources_list, native_libs, manifest_info)
    compat_report = evaluate_patch_compatibility(app_out, patch_refs)
    save_json(app_out / "compatibility" / "compatibility.json", {
        "packageName": app_spec["packageName"],
        "versionName": app_spec["versionName"],
        "versionCode": app_spec["versionCode"],
        "sha256": app_spec["sha256"],
        **compat_report,
    })

    jadx_summary = load_json(app_out / "indexes" / "jadx_summary.json", {})
    dep_doc = load_json(app_out / "indexes" / "dependencies.json", {})
    arch_map = {
        "slug": slug,
        "appName": app_spec["appName"],
        "packageName": app_spec["packageName"],
        "versionName": app_spec["versionName"],
        "versionCode": app_spec["versionCode"],
        "sha256": app_spec["sha256"],
        "applicationClass": manifest_info.get("applicationName"),
        "launchableActivity": app_spec.get("launchableActivity"),
        "obfuscationRatio": jadx_summary.get("obfuscationRatio", 0.0),
        "topPackages": dep_doc.get("topPackages", [])[:25],
        "counts": sqlite_counts,
        "compatibilityRisk": compat_report["compatibilityRisk"],
    }
    save_json(app_out / "indexes" / "architecture_map.json", arch_map)
    write_app_architecture_md(
        app_spec, jadx_summary, manifest_info, dep_doc, native_libs, compat_report,
        app_out / "architecture" / "ARCHITECTURE.md",
    )

    elapsed = round(time.time() - t0, 2)
    summary = {
        "slug": slug,
        "appName": app_spec["appName"],
        "packageName": app_spec["packageName"],
        "versionName": app_spec["versionName"],
        "versionCode": app_spec["versionCode"],
        "sha256": app_spec["sha256"],
        "status": "PASS",
        "elapsedSec": elapsed,
        "jadx": jadx_summary,
        "indexCounts": sqlite_counts,
        "compatibilityRisk": compat_report["compatibilityRisk"],
        "missingPatchClasses": compat_report["missingUniqueClassesCount"],
        "completedUtc": datetime.now(timezone.utc).isoformat(),
    }
    save_json(app_out / "indexes" / "summary.json", summary)
    return summary


def main() -> int:
    parser = argparse.ArgumentParser(description="Run KazeXor Clean REA Pipeline across baseline APKs")
    parser.add_argument("--inventory", default="rea/APK_INVENTORY.json")
    parser.add_argument("--app", default=None, help="Analyze a single app slug (e.g. locket)")
    parser.add_argument("--workers", type=int, default=2, help="Parallel app workers (keep 1-2 for 16GB RAM)")
    parser.add_argument("--force", action="store_true", help="Re-analyze even if SHA-256 checkpoint matches")
    parser.add_argument("--max-decompile", type=int, default=120, help="Max priority Java classes per app")
    parser.add_argument("--max-smali", type=int, default=60, help="Max priority Smali classes per app")
    parser.add_argument("--timeout", type=int, default=600, help="Per-app timeout in seconds")
    parser.add_argument("--xmx", default="2g", help="JVM max heap size (e.g. 2g, 6g)")
    parser.add_argument("--compat-only", action="store_true", help="Re-evaluate patch compatibility against existing SQLite indexes")
    args = parser.parse_args()

    inv = load_json(ROOT / args.inventory)
    if not inv or not inv.get("apps"):
        print("ERROR: Missing or empty APK_INVENTORY.json. Run scripts/rea_verify_apks.py first.", file=sys.stderr)
        return 2

    ckpt_path = ROOT / "rea" / "state" / "checkpoints.json"
    checkpoints: Dict[str, Any] = load_json(ckpt_path, {"schemaVersion": 1, "apps": {}})
    apps_ckpt = checkpoints.setdefault("apps", {})

    targets = inv["apps"]
    if args.app:
        targets = [a for a in targets if a["slug"] == args.app]
        if not targets:
            print(f"ERROR: Unknown app slug: {args.app}", file=sys.stderr)
            return 2

    if args.compat_only:
        for a in targets:
            slug = a["slug"]
            app_out = ROOT / "rea" / "apps" / slug
            if not (app_out / "indexes" / "rea_index.sqlite").is_file():
                print(f"[MISS] {slug}: missing rea_index.sqlite", file=sys.stderr)
                return 1
            patch_refs = collect_patch_references(slug)
            compat_report = evaluate_patch_compatibility(app_out, patch_refs)
            save_json(app_out / "compatibility" / "compatibility.json", {
                "packageName": a["packageName"],
                "versionName": a["versionName"],
                "versionCode": a["versionCode"],
                "sha256": a["sha256"],
                **compat_report,
            })
            summary_path = app_out / "indexes" / "summary.json"
            summary = load_json(summary_path, {})
            if summary:
                summary["compatibilityRisk"] = compat_report["compatibilityRisk"]
                summary["missingPatchClasses"] = compat_report["missingUniqueClassesCount"]
                save_json(summary_path, summary)
                if slug in apps_ckpt:
                    apps_ckpt[slug]["compatibilityRisk"] = compat_report["compatibilityRisk"]
                    apps_ckpt[slug]["missingPatchClasses"] = compat_report["missingUniqueClassesCount"]
            print(
                f"[COMPAT] {slug:12s} | matched={compat_report['matchedReferencedClasses']}/{compat_report['totalReferencedClasses']} "
                f"| optFallback={compat_report['optionalLegacyFallbackCount']} | missing={compat_report['missingUniqueClassesCount']} "
                f"| risk={compat_report['compatibilityRisk']}"
            )
        save_json(ckpt_path, checkpoints)
        return 0

    to_run = []
    skipped = 0
    for a in targets:
        prev = apps_ckpt.get(a["slug"])
        db_ok = (ROOT / "rea" / "apps" / a["slug"] / "indexes" / "rea_index.sqlite").is_file()
        if not args.force and prev and prev.get("sha256") == a["sha256"] and prev.get("status") == "PASS" and db_ok:
            skipped += 1
            print(f"[SKIP] {a['slug']:12s} (SHA-256 unchanged: {a['sha256'][:12]})")
        else:
            to_run.append(a)

    print(f"REA Pipeline: {len(to_run)} to analyze, {skipped} up-to-date, workers={args.workers}")
    failed = 0
    with ThreadPoolExecutor(max_workers=max(1, args.workers)) as pool:
        futs = {
            pool.submit(analyze_app, a, args.force, args.max_decompile, args.max_smali, args.timeout, args.xmx): a
            for a in to_run
        }
        for fut in as_completed(futs):
            a = futs[fut]
            try:
                res = fut.result()
            except Exception as exc:
                res = {"slug": a["slug"], "status": "FAIL", "error": str(exc)}
            apps_ckpt[a["slug"]] = res
            save_json(ckpt_path, checkpoints)
            if res["status"] == "PASS":
                jc = res.get("indexCounts", {})
                print(
                    f"[PASS] {a['slug']:12s} | v={a['versionName']:20s} | "
                    f"cls={jc.get('classes',0):6d} mth={jc.get('methods',0):7d} "
                    f"str={jc.get('strings',0):5d} res={jc.get('resources',0):5d} "
                    f"so={jc.get('native_libs',0):3d} | risk={res.get('compatibilityRisk')} | {res.get('elapsedSec')}s"
                )
            else:
                failed += 1
                print(f"[FAIL] {a['slug']:12s} | {res.get('error', 'unknown error')}")

    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
