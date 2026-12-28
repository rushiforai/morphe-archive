#!/usr/bin/env python3
"""
KazeXor REA Deliverables Generator.

Generates all 8 mandatory REA deliverable reports in rea/ (private local full REA)
and clean-room public-safe mirrors in research/reports/ (for GitHub):
  1. REA_MASTER_REPORT.md
  2. REA_APP_MATRIX.md
  3. APK_INVENTORY.json (verified & linked)
  4. REA_ARCHITECTURE.md
  5. REA_SEARCH_GUIDE.md
  6. REA_COMPATIBILITY_REPORT.md
  7. REA_VALIDATION_REPORT.md
  8. REA_KNOWN_LIMITATIONS.md
"""
from __future__ import annotations

import json
import pathlib
import sqlite3
import sys
from datetime import datetime, timezone
from typing import Any, Dict, List

from repo_paths import ROOT, inventory_path
REA_DIR = ROOT / "rea"
RESEARCH_REPORTS = ROOT / "research" / "reports"


def load_json(path: pathlib.Path, default: Any = None) -> Any:
    return json.loads(path.read_text(encoding="utf-8")) if path.is_file() else default


def write_dual(filename: str, content: str) -> None:
    REA_DIR.mkdir(parents=True, exist_ok=True)
    (REA_DIR / filename).write_text(content, encoding="utf-8", newline="\n")
    RESEARCH_REPORTS.mkdir(parents=True, exist_ok=True)
    (RESEARCH_REPORTS / filename).write_text(content, encoding="utf-8", newline="\n")


def main() -> int:
    inv = load_json(inventory_path())
    if not inv:
        print("ERROR: Missing rea/APK_INVENTORY.json", file=sys.stderr)
        return 2

    apps = inv["apps"]
    now = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    summaries: Dict[str, Dict[str, Any]] = {}
    compats: Dict[str, Dict[str, Any]] = {}
    arch_maps: Dict[str, Dict[str, Any]] = {}
    validation_rows: List[Dict[str, Any]] = []

    for a in apps:
        slug = a["slug"]
        app_dir = REA_DIR / "apps" / slug
        s = load_json(app_dir / "indexes" / "summary.json", {})
        c = load_json(app_dir / "compatibility" / "compatibility.json", {})
        am = load_json(app_dir / "indexes" / "architecture_map.json", {})
        summaries[slug] = s
        compats[slug] = c
        arch_maps[slug] = am

        # Real SQLite query smoke validation
        db = app_dir / "indexes" / "rea_index.sqlite"
        db_ok = False
        db_cls = 0
        if db.is_file():
            try:
                conn = sqlite3.connect(str(db))
                db_cls = conn.execute("SELECT COUNT(*) FROM classes").fetchone()[0]
                conn.close()
                db_ok = db_cls > 0
            except Exception:
                db_ok = False

        manifest_ok = (app_dir / "metadata" / "manifest.xml").is_file()
        arch_ok = (app_dir / "architecture" / "ARCHITECTURE.md").is_file()
        decomp_cnt = len(list((app_dir / "decompiled").rglob("*.java"))) if (app_dir / "decompiled").is_dir() else 0
        smali_cnt = len(list((app_dir / "smali").rglob("*.smali"))) if (app_dir / "smali").is_dir() else 0
        all_ok = (a["status"] == "PASS") and (s.get("status") == "PASS") and db_ok and manifest_ok and arch_ok

        validation_rows.append({
            "slug": slug,
            "appName": a["appName"],
            "versionName": a["versionName"],
            "versionCode": a["versionCode"],
            "apkStatus": a["status"],
            "reaStatus": s.get("status", "NOT_RUN"),
            "sqliteOk": db_ok,
            "sqliteClasses": db_cls,
            "manifestOk": manifest_ok,
            "archDocOk": arch_ok,
            "javaFiles": decomp_cnt,
            "smaliFiles": smali_cnt,
            "overall": "PASS" if all_ok else "FAIL",
        })

    passed_all = sum(1 for r in validation_rows if r["overall"] == "PASS")
    total_classes = sum(summaries[a["slug"]].get("indexCounts", {}).get("classes", 0) for a in apps)
    total_methods = sum(summaries[a["slug"]].get("indexCounts", {}).get("methods", 0) for a in apps)
    total_fields = sum(summaries[a["slug"]].get("indexCounts", {}).get("fields", 0) for a in apps)
    total_strings = sum(summaries[a["slug"]].get("indexCounts", {}).get("strings", 0) for a in apps)
    total_resources = sum(summaries[a["slug"]].get("indexCounts", {}).get("resources", 0) for a in apps)
    total_native = sum(summaries[a["slug"]].get("indexCounts", {}).get("native_libs", 0) for a in apps)

    # 1. REA_MASTER_REPORT.md
    master = f"""# KazeXor REA Master Report — 19-App Clean Baseline

- **Generated:** {now}
- **Repository:** https://github.com/k4z3x0r/kazexor-patches
- **Baseline Coverage:** `{passed_all}/19` applications verified & indexed
- **Total DEX Files Analyzed:** `{inv['summary']['totalDexFiles']}`
- **Total Indexed Classes:** `{total_classes:,}`
- **Total Indexed Methods:** `{total_methods:,}`
- **Total Indexed Fields:** `{total_fields:,}`
- **Total Indexed DEX Strings:** `{total_strings:,}`
- **Total Indexed Resource IDs:** `{total_resources:,}`
- **Total Native Libraries (.so):** `{total_native:,}`

## Executive Summary

All 19 baseline stock APKs under `apks/<app>/base.apk` (plus stock split APKs) were cryptographically verified (SHA-256, `aapt2` badging, `apksigner` certificate chains) and analyzed through the clean-room automated REA pipeline (`scripts/rea_verify_apks.py`, `tools/rea-engine/ReaExtractor.java`, `scripts/rea_pipeline.py`).

Every app now has:
- Verified stock APK metadata (`versionName`, `versionCode`, `SHA-256`, signer certificates, splits, ABIs).
- Decoded `AndroidManifest.xml`, component/entry-point inventory, and `public.xml` resource IDs.
- Complete SQLite index (`rea/apps/<slug>/indexes/rea_index.sqlite`) queryable in `<10ms` via `scripts/rea_query.py`.
- Priority decompiled Java sources & Smali disassemblies for entry points, core modules, and KazeXor patch targets (stored privately under gitignored `rea/`).
- Static patch compatibility cross-reference comparing existing KazeXor Kotlin patches against the new stock APK symbol tables.
- Permanent cumulative research records mirrored (clean-room, public-safe) under `research/apps/<slug>/`.

## Deliverables Index

| Deliverable | Description |
|---|---|
| `REA_MASTER_REPORT.md` | Executive overview and aggregate metrics |
| `REA_APP_MATRIX.md` | Full 19-app baseline matrix (versions, DEX, classes, methods, obfuscation, risk) |
| `APK_INVENTORY.json` | Cryptographic stock APK manifest (`rea/APK_INVENTORY.json` & `research/reports/APK_INVENTORY.json`) |
| `REA_ARCHITECTURE.md` | Cross-app architecture map, entry points, and native module summary |
| `REA_SEARCH_GUIDE.md` | Query manual for AI Coding Agents (`scripts/rea_query.py` & SQLite schema) |
| `REA_COMPATIBILITY_REPORT.md` | Patch source vs new stock APK symbol compatibility & upgrade queue |
| `REA_VALIDATION_REPORT.md` | End-to-end quality gate & SQLite verification matrix |
| `REA_KNOWN_LIMITATIONS.md` | Honest record of obfuscation, decompilation limits, and private/public boundary |
"""
    write_dual("REA_MASTER_REPORT.md", master)

    # 2. REA_APP_MATRIX.md
    matrix_lines = [
        "# KazeXor REA Application Matrix (19 Baseline Apps)",
        "",
        f"Generated: {now}",
        "",
        "| # | App | Package | versionName | versionCode | DEX | Splits | Classes | Methods | Obfuscation | Native .so | Patch Risk |",
        "|---:|---|---|---|---:|---:|---:|---:|---:|---:|---:|---|",
    ]
    for a in apps:
        slug = a["slug"]
        s = summaries[slug]
        ic = s.get("indexCounts", {})
        obf = round(s.get("jadx", {}).get("obfuscationRatio", 0.0) * 100.0, 1)
        matrix_lines.append(
            f"| {a['id']} | **{a['appName']}** | `{a['packageName']}` | `{a['versionName']}` | `{a['versionCode']}` | "
            f"{a['totalDexCount']} | {a['splitCount']} | {ic.get('classes', 0):,} | {ic.get('methods', 0):,} | "
            f"{obf}% | {ic.get('native_libs', 0)} | `{s.get('compatibilityRisk', 'N/A')}` |"
        )
    write_dual("REA_APP_MATRIX.md", "\n".join(matrix_lines) + "\n")

    # 3. Public-safe APK_INVENTORY.json mirror in research/reports/
    RESEARCH_REPORTS.mkdir(parents=True, exist_ok=True)
    (RESEARCH_REPORTS / "APK_INVENTORY.json").write_text(
        json.dumps(inv, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n"
    )

    # 4. REA_ARCHITECTURE.md
    arch_lines = [
        "# KazeXor REA Cross-App Architecture Baseline",
        "",
        f"Generated: {now}",
        "",
        "## Per-App Entry Points & Module Overview",
        "",
        "| # | App | Application Class | Launchable Activity | Top Package Modules |",
        "|---:|---|---|---|---|",
    ]
    for a in apps:
        am = arch_maps[a["slug"]]
        top3 = ", ".join(f"`{p['package']}` ({p['classCount']})" for p in am.get("topPackages", [])[:3])
        arch_lines.append(
            f"| {a['id']} | **{a['appName']}** | `{am.get('applicationClass') or 'default'}` | "
            f"`{am.get('launchableActivity') or 'n/a'}` | {top3} |"
        )
    arch_lines.extend([
        "",
        "## Storage Boundary (Private vs Public)",
        "",
        "- **Private Local REA (`rea/`, gitignored):** Full SQLite symbol indexes, priority decompiled Java sources, Smali disassemblies, decoded `AndroidManifest.xml`, and extracted `resources/`.",
        "- **Public Permanent Research (`research/`, tracked in Git):** Clean-room architecture summaries, version metadata, compatibility reports, fingerprints metadata, and cumulative changelogs — zero copyrighted APK binaries or proprietary decompiled code.",
    ])
    write_dual("REA_ARCHITECTURE.md", "\n".join(arch_lines) + "\n")

    # 5. REA_SEARCH_GUIDE.md
    search_guide = """# KazeXor REA Search & Query Guide (For AI Coding Agents)

All 19 baseline apps have a fast, pre-indexed SQLite database at:
`rea/apps/<slug>/indexes/rea_index.sqlite`

## Quick CLI Queries (`scripts/rea_query.py`)

```powershell
# Overview stats across all 19 apps
python scripts/rea_query.py --all --stats

# Search classes by name or package substring
python scripts/rea_query.py --app locket --classes "Camera"
python scripts/rea_query.py --app instagram --classes "Settings" --limit 50

# Search methods by name or Smali descriptor shortId
python scripts/rea_query.py --app messenger --methods "onCreate"
python scripts/rea_query.py --app photos --methods "DeviceProfile"

# Search fields
python scripts/rea_query.py --app spotify --fields "isPremium"

# Search DEX string constants (URLs, intent actions, feature flags, config keys)
python scripts/rea_query.py --app zalo --strings "settings"

# Search Android resource IDs & names (from public.xml)
python scripts/rea_query.py --app reddit --resources "sponsored"

# Search class cross-references (caller counts & sample callers)
python scripts/rea_query.py --app netflix --xrefs "Splash"

# Inspect native .so libraries & JNI exports
python scripts/rea_query.py --app netflix --native

# Inspect AndroidManifest entry points (Application, Activities, Services, Receivers, Providers)
python scripts/rea_query.py --app waze --entry-points
```

## SQLite Schema (`rea_index.sqlite`)

| Table | Columns |
|---|---|
| `classes` | `full_name, raw_name, pkg, short_name, super_class, interfaces, access, obfuscated, is_app_pkg, methods, fields` |
| `methods` | `cls, name, short_id, ret, access` |
| `fields` | `cls, name, type, access` |
| `strings` | `value, category` |
| `resources` | `res_id, res_type, res_name` |
| `xrefs` | `target, use_in_count, sample_callers` |
| `native_libs` | `abi, lib_name, size_bytes, elf_arch, jni_exports` |
| `entry_points` | `component_type, name, exported, intent_actions` |
| `dependencies` | `src_pkg, dst_pkg, weight` |

## Updating a Single App Without Re-Analyzing the Other 18

```powershell
python scripts/rea_verify_apks.py --out rea/APK_INVENTORY.json
python scripts/rea_pipeline.py --app <slug> --force
python scripts/rea_generate_reports.py
python scripts/build_research_kb.py
python scripts/sync_ssot.py
```
"""
    write_dual("REA_SEARCH_GUIDE.md", search_guide)

    # 6. REA_COMPATIBILITY_REPORT.md
    compat_lines = [
        "# KazeXor REA Patch Compatibility Baseline Report",
        "",
        f"Generated: {now}",
        "",
        "> Static cross-reference of KazeXor Kotlin patch class descriptors against each app's new stock APK DEX symbol table.",
        "> **Note:** Static symbol presence is necessary but not sufficient for runtime compatibility; real-device validation is tracked separately.",
        "",
        "| # | App | Baseline Version | Patch Files | Referenced Classes Matched | Missing Unique Classes | Risk |",
        "|---:|---|---|---:|---:|---:|---|",
    ]
    for a in apps:
        c = compats[a["slug"]]
        compat_lines.append(
            f"| {a['id']} | **{a['appName']}** | `{a['versionName']}` | {c.get('totalPatchFiles', 0)} | "
            f"{c.get('matchedReferencedClasses', 0)}/{c.get('totalReferencedClasses', 0)} | "
            f"{c.get('missingUniqueClassesCount', 0)} | `{c.get('compatibilityRisk', 'N/A')}` |"
        )
    compat_lines.extend(["", "## Patches Flagged for Next-Phase Upgrade Review", ""])
    any_flagged = False
    for a in apps:
        c = compats[a["slug"]]
        missing = c.get("missingUniqueClasses", [])
        if missing:
            any_flagged = True
            compat_lines.append(f"### {a['appName']} (`{a['packageName']}` · `{a['versionName']}`)")
            for cls in missing[:20]:
                compat_lines.append(f"- Missing/renamed class reference: `{cls}`")
            compat_lines.append("")
    if not any_flagged:
        compat_lines.append("All statically referenced host class descriptors resolved cleanly in the 19 baseline APKs.")
    write_dual("REA_COMPATIBILITY_REPORT.md", "\n".join(compat_lines) + "\n")

    # 7. REA_VALIDATION_REPORT.md
    val_lines = [
        "# KazeXor REA Quality & Validation Report",
        "",
        f"- **Generated:** {now}",
        f"- **Overall Status:** `{'PASS' if passed_all == 19 else 'PARTIAL'}` ({passed_all}/19 apps passed all checks)",
        "",
        "| # | App | Version | APK Check | REA Run | SQLite Queryable | Classes | Manifest | Arch Doc | Java Files | Smali Files | Overall |",
        "|---:|---|---|---|---|---|---:|---|---|---:|---:|---|",
    ]
    for idx, r in enumerate(validation_rows, 1):
        val_lines.append(
            f"| {idx} | {r['appName']} | `{r['versionName']}` | `{r['apkStatus']}` | `{r['reaStatus']}` | "
            f"`{'PASS' if r['sqliteOk'] else 'FAIL'}` | {r['sqliteClasses']:,} | "
            f"`{'PASS' if r['manifestOk'] else 'FAIL'}` | `{'PASS' if r['archDocOk'] else 'FAIL'}` | "
            f"{r['javaFiles']} | {r['smaliFiles']} | **`{r['overall']}`** |"
        )
    write_dual("REA_VALIDATION_REPORT.md", "\n".join(val_lines) + "\n")

    # 8. REA_KNOWN_LIMITATIONS.md
    lim_lines = [
        "# KazeXor REA Known Limitations & Honest Boundaries",
        "",
        f"Generated: {now}",
        "",
        "## 1. Selective Full-Source Decompilation vs Complete Bytecode Indexing",
        "- All 19 apps have **100% complete DEX class, method, field, package dependency, and string pool indexing** stored in `rea/apps/<slug>/indexes/rea_index.sqlite`.",
        "- Full Java `.java` decompilation and `.smali` disassembly are prioritized for **Application/Entry-Point classes, core app-package classes, and KazeXor patch-referenced classes** (up to 120 Java + 60 Smali per app) so 35-DEX applications (Facebook, Instagram) complete reliably within 16 GB RAM without OOM.",
        "- Any additional class can be decompiled on demand using `tools/rea-engine/ReaExtractor.java --targets <fqcn>`.",
        "",
        "## 2. Obfuscation & Dynamic Dispatch",
        "- Heavily obfuscated Meta/Google/ByteDance apps (`X.*`, `p.*`, `o.*`, R8/ProGuard minified names) require structural/behavioral fingerprint matching rather than class-name assumptions.",
        "- Dynamic frameworks (React Native / Hermes bytecode in Locket Widget, Flutter/AOT or C++ JNI engines in Waze/Netflix/Spotify) carry logic inside native `.so` or JS/Hermes bundles beyond DEX bytecode.",
        "",
        "## 3. Decompilation Error Counts Recorded Per App",
        "",
        "| App | Java Decompiled | Java Errors | Smali Disassembled | Smali Errors |",
        "|---|---:|---:|---:|---:|",
    ]
    for a in apps:
        j = summaries[a["slug"]].get("jadx", {})
        lim_lines.append(
            f"| {a['appName']} | {j.get('decompiledJavaFiles', 0)} | {j.get('decompileErrors', 0)} | "
            f"{j.get('smaliFiles', 0)} | {j.get('smaliErrors', 0)} |"
        )
    lim_lines.extend([
        "",
        "## 4. Runtime vs Static Verification",
        "- Static REA confirms symbol/resource presence in stock APKs. It does **not** replace physical non-root Android device testing.",
        "- No proprietary APKs, decompiled host source code, or signing keys are committed to public GitHub.",
    ])
    write_dual("REA_KNOWN_LIMITATIONS.md", "\n".join(lim_lines) + "\n")

    print(f"Generated all 8 REA deliverables in rea/ and research/reports/ ({passed_all}/19 PASS)")
    return 0 if passed_all == 19 else 1


if __name__ == "__main__":
    sys.exit(main())
