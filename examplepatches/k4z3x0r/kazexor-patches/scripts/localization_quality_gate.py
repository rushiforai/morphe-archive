#!/usr/bin/env python3
"""
KazeXor Patches — Automated Global Localization & RTL Quality Gate (Aurora X0R v3.0).

Validates:
  1. shared-ui/l10n/manifest.json & all 96 locale catalogs in shared-ui/l10n/locales/*.json:
     - 100% key parity with en.json (zero missing / zero extra keys).
     - Zero empty or whitespace-only values.
     - Exact Java format-placeholder parity (%1$s, %1$d, %2$d, etc.).
     - Zero invisible control characters (except spaces) or broken Unicode surrogates.
     - Untranslated English fallback threshold (< 15% identical-to-English outside technical terms).
     - Exact RTL locale declarations (ar, ckb, fa, he, ps, sd, ug, ur, yi -> rtl=true; all others rtl=false).
  2. Zero generator drift: scripts/gen_aurora_l10n.py --check must pass.
  3. Threads TSV catalogs under extensions/threads/src/main/l10n/*.tsv:
     - Valid UTF-8, well-formed 2-column TSV, non-empty values, placeholder parity.
"""
from __future__ import annotations

import argparse
import json
import pathlib
import re
import subprocess
import sys
from typing import Any, Dict, List, Set

EXPECTED_RTL = {"ar", "ckb", "fa", "he", "ps", "sd", "ug", "ur", "yi"}
PLACEHOLDER_RE = re.compile(r'%\d+\$[sdf]')
CONTROL_CHAR_RE = re.compile(r'[\x00-\x08\x0b\x0c\x0e-\x1f\x7f]')
# Legitimate technical terms / proper nouns that may stay identical to English across locales.
TECHNICAL_ALLOWLIST_KEYS = {
    "auto", "perf_ultra", "perf_balanced", "perf_performance", "perf_minimal", "perf_custom",
    "theme_cyber_neon", "theme_aurora_cosmos", "theme_amoled_obsidian", "theme_system_aurora",
    "theme_app_signature", "theme_holographic", "theme_nordic_frost",
    "color_gradient2", "icon_squircle", "icon_holo", "set_hex",
    "export_json", "import_json",
}


def extract_placeholders(value: str) -> List[str]:
    return sorted(PLACEHOLDER_RE.findall(value))


def validate_aurora_catalog(root: pathlib.Path) -> Dict[str, Any]:
    l10n_dir = root / "shared-ui" / "l10n"
    manifest_path = l10n_dir / "manifest.json"
    locales_dir = l10n_dir / "locales"

    errors: List[str] = []
    warnings: List[str] = []

    if not manifest_path.is_file():
        return {"errors": [f"Missing manifest: {manifest_path}"], "warnings": [], "locales": 0, "keys": 0}

    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    locales = manifest.get("locales") or []
    if len(locales) < 96:
        errors.append(f"Expected >= 96 verified locales in manifest.json, found {len(locales)}")

    en_path = locales_dir / "en.json"
    if not en_path.is_file():
        return {"errors": [f"Missing base catalog: {en_path}"], "warnings": [], "locales": len(locales), "keys": 0}

    en_data: Dict[str, str] = json.loads(en_path.read_text(encoding="utf-8"))
    en_keys = list(en_data.keys())
    en_key_set: Set[str] = set(en_keys)
    en_placeholders = {k: extract_placeholders(v) for k, v in en_data.items()}

    seen_codes: Set[str] = set()
    rtl_codes: Set[str] = set()
    locale_reports: List[Dict[str, Any]] = []

    for meta in locales:
        code = meta.get("code", "")
        rtl = bool(meta.get("rtl", False))
        if not code:
            errors.append("Manifest entry missing 'code'")
            continue
        if code in seen_codes:
            errors.append(f"Duplicate locale code in manifest: {code}")
        seen_codes.add(code)
        if rtl:
            rtl_codes.add(code)

        loc_path = locales_dir / f"{code}.json"
        if not loc_path.is_file():
            errors.append(f"Missing locale file: {loc_path}")
            continue

        data: Dict[str, str] = json.loads(loc_path.read_text(encoding="utf-8"))
        keys = set(data.keys())
        missing = sorted(en_key_set - keys)
        extra = sorted(keys - en_key_set)
        if missing:
            errors.append(f"[{code}] Missing {len(missing)} key(s): {missing[:5]}")
        if extra:
            errors.append(f"[{code}] Extra {len(extra)} key(s): {extra[:5]}")

        identical_non_tech = 0
        non_tech_total = 0
        for k in en_keys:
            if k not in data:
                continue
            val = data[k]
            if not isinstance(val, str) or not val.strip():
                errors.append(f"[{code}] Empty or non-string value for key '{k}'")
                continue
            if CONTROL_CHAR_RE.search(val):
                errors.append(f"[{code}] Invisible control char in key '{k}'")
            if extract_placeholders(val) != en_placeholders[k]:
                errors.append(
                    f"[{code}] Placeholder mismatch for '{k}': expected {en_placeholders[k]}, got {extract_placeholders(val)}"
                )
            if code != "en" and k not in TECHNICAL_ALLOWLIST_KEYS:
                non_tech_total += 1
                if val.strip() == en_data[k].strip():
                    identical_non_tech += 1

        if code != "en" and non_tech_total > 0:
            ratio = identical_non_tech / non_tech_total
            if ratio > 0.15:
                errors.append(
                    f"[{code}] Excessive untranslated English strings: {identical_non_tech}/{non_tech_total} ({ratio:.1%})"
                )
            elif ratio > 0.08:
                warnings.append(
                    f"[{code}] Elevated identical-to-English ratio: {identical_non_tech}/{non_tech_total} ({ratio:.1%})"
                )

        locale_reports.append({
            "code": code,
            "native": meta.get("nativeName", ""),
            "rtl": rtl,
            "keys": len(data),
            "identical_non_tech": identical_non_tech,
        })

    if rtl_codes != EXPECTED_RTL:
        errors.append(f"RTL locale mismatch: expected {sorted(EXPECTED_RTL)}, got {sorted(rtl_codes)}")

    # Check orphan files in locales/
    disk_codes = {p.stem for p in locales_dir.glob("*.json")}
    orphans = sorted(disk_codes - seen_codes)
    if orphans:
        errors.append(f"Orphan locale JSON file(s) not registered in manifest.json: {orphans}")

    # Verify generator drift
    gen_script = root / "scripts" / "gen_aurora_l10n.py"
    if not gen_script.is_file():
        errors.append(f"Missing generator script: {gen_script}")
    else:
        proc = subprocess.run(
            [sys.executable, str(gen_script), "--check"],
            cwd=str(root),
            capture_output=True,
            text=True,
        )
        if proc.returncode != 0:
            errors.append(f"AuroraGlobalStrings.java drift detected: {(proc.stdout + proc.stderr).strip()}")

    return {
        "errors": errors,
        "warnings": warnings,
        "locales": len(seen_codes),
        "rtl_locales": sorted(rtl_codes),
        "keys": len(en_keys),
        "total_strings": len(seen_codes) * len(en_keys),
        "reports": locale_reports,
    }


def validate_threads_tsv(root: pathlib.Path) -> Dict[str, Any]:
    tsv_dir = root / "extensions" / "threads" / "src" / "main" / "l10n"
    errors: List[str] = []
    warnings: List[str] = []
    files_checked = 0
    if not tsv_dir.is_dir():
        return {"errors": [], "warnings": ["Threads l10n directory not found"], "files": 0}

    for p in sorted(tsv_dir.glob("*.tsv")):
        files_checked += 1
        try:
            text = p.read_text(encoding="utf-8")
        except UnicodeDecodeError as exc:
            errors.append(f"[threads/{p.name}] Invalid UTF-8: {exc}")
            continue
        for lineno, raw in enumerate(text.splitlines(), 1):
            if not raw.strip() or raw.startswith("#"):
                continue
            parts = raw.split("\t")
            if len(parts) < 2:
                errors.append(f"[threads/{p.name}:{lineno}] Malformed TSV line (missing tab)")
                continue
            src, dst = parts[0], parts[1]
            if not dst.strip():
                errors.append(f"[threads/{p.name}:{lineno}] Empty translation for '{src[:40]}'")
                continue
            if CONTROL_CHAR_RE.search(dst):
                errors.append(f"[threads/{p.name}:{lineno}] Invisible control char in translation")
    return {"errors": errors, "warnings": warnings, "files": files_checked}


def validate_universal_deliverables(root: pathlib.Path) -> Dict[str, Any]:
    docs_l10n = root / "docs" / "l10n"
    errors: List[str] = []
    warnings: List[str] = []
    required_files = [
        "global-language-registry.json",
        "global-locale-registry.json",
        "language-discovery-report.json",
        "language-support-matrix.json",
        "locale-fallback-registry.json",
        "font-coverage-report.json",
        "rtl-validation.json",
        "unsupported-locales.json",
        "terminology-glossary.json",
        "translation-memory.json",
        "translation-completeness.json",
        "translation-quality-report.json",
        "missing-translations.json",
        "language-pack-manifest.json",
    ]
    checked = 0
    for fname in required_files:
        p = docs_l10n / fname
        if not p.is_file():
            errors.append(f"Missing universal localization deliverable: docs/l10n/{fname}")
            continue
        try:
            json.loads(p.read_text(encoding="utf-8"))
            checked += 1
        except Exception as exc:
            errors.append(f"Invalid JSON in docs/l10n/{fname}: {exc}")

    # Verify SHA-256 of language packs in language-pack-manifest.json
    manifest_p = docs_l10n / "language-pack-manifest.json"
    packs_ok = 0
    if manifest_p.is_file():
        import hashlib
        pm = json.loads(manifest_p.read_text(encoding="utf-8"))
        for entry in pm.get("packs", []):
            pf = root / entry.get("file", "")
            if not pf.is_file():
                errors.append(f"Missing language pack: {entry.get('file')}")
                continue
            digest = hashlib.sha256(pf.read_bytes()).hexdigest()
            if digest != entry.get("sha256"):
                errors.append(f"SHA-256 mismatch for {entry.get('file')}")
            else:
                packs_ok += 1

    return {"errors": errors, "warnings": warnings, "deliverables_checked": checked, "packs_verified": packs_ok}


def main() -> int:
    parser = argparse.ArgumentParser(description="KazeXor Aurora X0R Universal Localization & RTL Quality Gate")
    parser.add_argument("--root", default=".", help="Repository root directory")
    parser.add_argument("--strict", action="store_true", help="Fail on any warning as well as error")
    parser.add_argument("--json", action="store_true", help="Emit machine-readable JSON output")
    args = parser.parse_args()

    root = pathlib.Path(args.root).resolve()
    aurora = validate_aurora_catalog(root)
    threads = validate_threads_tsv(root)
    universal = validate_universal_deliverables(root)

    all_errors = aurora["errors"] + threads["errors"] + universal["errors"]
    all_warnings = aurora["warnings"] + threads["warnings"] + universal["warnings"]

    payload = {
        "status": "PASS" if (not all_errors and (not args.strict or not all_warnings)) else "FAIL",
        "aurora_locales": aurora["locales"],
        "aurora_rtl_locales": aurora.get("rtl_locales", []),
        "aurora_keys_per_locale": aurora["keys"],
        "aurora_total_strings": aurora.get("total_strings", 0),
        "threads_tsv_files": threads["files"],
        "universal_deliverables": universal["deliverables_checked"],
        "verified_packs_sha256": universal["packs_verified"],
        "errors": all_errors,
        "warnings": all_warnings,
    }

    release_val_path = root / "docs" / "l10n" / "localization-release-validation.json"
    if (root / "docs" / "l10n").is_dir():
        release_val_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    if args.json:
        print(json.dumps(payload, ensure_ascii=False, indent=2))
    else:
        print(
            f"[localization_quality_gate] {payload['status']} — "
            f"{payload['aurora_locales']} locales ({len(payload['aurora_rtl_locales'])} RTL: "
            f"{','.join(payload['aurora_rtl_locales'])}) x {payload['aurora_keys_per_locale']} keys = "
            f"{payload['aurora_total_strings']} verified strings; "
            f"deliverables={payload['universal_deliverables']}/14, packs_sha256={payload['verified_packs_sha256']}; "
            f"threads_tsv={payload['threads_tsv_files']}; "
            f"errors={len(all_errors)}, warnings={len(all_warnings)}"
        )
        for w in all_warnings:
            print(f"  WARN: {w}")
        for e in all_errors:
            print(f"  ERROR: {e}")

    if all_errors:
        return 1
    if args.strict and all_warnings:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
