#!/usr/bin/env python3
"""
Audit every APK, APKS, APKM, and XAPK under apks/ against the active baseline.
Identifies exact packageName, versionName, versionCode, SHA-256, and whether any
file differs from the selected version.
"""
from __future__ import annotations

import argparse
import json
import pathlib
import re
import subprocess
import sys
import tempfile
import zipfile
from typing import Any, Dict, List

from repo_paths import ROOT, inventory_path
from rea_verify_apks import find_sdk_tool, run_aapt2_badging, sha256_file  # noqa: E402


def inspect_bundle_or_apk(aapt2: str, path: pathlib.Path) -> Dict[str, Any]:
    ext = path.suffix.lower()
    display_path = path.relative_to(ROOT).as_posix() if path.is_relative_to(ROOT) else str(path)
    if ext == ".apk":
        b = run_aapt2_badging(aapt2, path)
        return {
            "relPath": display_path,
            "type": "apk",
            "sizeMB": round(path.stat().st_size / (1024 * 1024), 2),
            "sha256": sha256_file(path),
            "packageName": b.get("packageName"),
            "versionName": b.get("versionName"),
            "versionCode": b.get("versionCode"),
        }
    # .apks / .apkm / .xapk -> extract base.apk to temp dir and run aapt2
    with tempfile.TemporaryDirectory() as td:
        td_path = pathlib.Path(td)
        base_extracted = None
        try:
            with zipfile.ZipFile(path, "r") as zf:
                names = zf.namelist()
                target = next((n for n in names if n.endswith("base.apk")), None)
                if not target:
                    target = next((n for n in names if n.endswith(".apk") and "split_" not in n), None)
                if target:
                    base_extracted = td_path / "base.apk"
                    base_extracted.write_bytes(zf.read(target))
        except Exception as exc:
            return {
                "relPath": display_path,
                "type": ext.lstrip("."),
                "sizeMB": round(path.stat().st_size / (1024 * 1024), 2),
                "sha256": sha256_file(path),
                "error": str(exc),
            }
        if not base_extracted:
            return {
                "relPath": display_path,
                "type": ext.lstrip("."),
                "sizeMB": round(path.stat().st_size / (1024 * 1024), 2),
                "sha256": sha256_file(path),
                "error": "No base.apk inside archive",
            }
        b = run_aapt2_badging(aapt2, base_extracted)
        return {
            "relPath": display_path,
            "type": ext.lstrip("."),
            "sizeMB": round(path.stat().st_size / (1024 * 1024), 2),
            "sha256": sha256_file(path),
            "packageName": b.get("packageName"),
            "versionName": b.get("versionName"),
            "versionCode": b.get("versionCode"),
        }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apks-dir', type=pathlib.Path, default=ROOT / 'apks')
    parser.add_argument('--inventory', help='Explicit inventory relative to repository root')
    args = parser.parse_args()
    aapt2 = find_sdk_tool("aapt2")
    if not aapt2:
        print("ERROR: aapt2 not found", file=sys.stderr)
        return 2
    path = inventory_path(args.inventory)
    try:
        inv = json.loads(path.read_bytes())['apps']
        active_by_pkg = {a['packageName']: a for a in inv if a.get('status') == 'PASS'}
        if not active_by_pkg or len(active_by_pkg) != len(inv):
            raise ValueError('empty, duplicate or failed inventory')
        if not args.inventory and path.parent != ROOT / "rea":
            # Public inventories may predate the active release portfolio.
            baseline = json.loads((ROOT / 'docs/compatibility/app-baseline.json').read_bytes())
            active_by_pkg = {a['packageName']: a['activeBaseline'] for a in baseline['apps']}
        print(f'Inventory: {path} ({len(inv)} records), active packages: {len(active_by_pkg)}')
    except (OSError, ValueError, KeyError, TypeError) as exc:
        print(f'ERROR: {path}: {exc}', file=sys.stderr)
        return 2

    apks_dir = args.apks_dir.resolve()
    if not apks_dir.is_dir():
        print(f'ERROR: missing {apks_dir}', file=sys.stderr)
        return 2
    files = sorted(
        p for p in apks_dir.rglob("*")
        if p.is_file() and p.suffix.lower() in (".apk", ".apks", ".apkm", ".xapk")
    )

    records: List[Dict[str, Any]] = []
    for f in files:
        # Skip active split_config / split_*.apk inside active 19 app dirs (already verified)
        if f.parent.parent == apks_dir and f.name.startswith("split_"):
            continue
        rec = inspect_bundle_or_apk(aapt2, f)
        pkg = rec.get("packageName")
        ver = rec.get("versionName")
        vc = rec.get("versionCode")
        if "patches-" in f.name.lower():
            rec["classification"] = "PATCHED_OUTPUT_APK"
        elif pkg in active_by_pkg:
            act = active_by_pkg[pkg]
            if ver == act["versionName"] and vc == act["versionCode"]:
                expected = act.get('baseApkSha256') or act.get('sha256')
                if rec['type'] != 'apk':
                    rec['classification'] = 'VERSION_MATCH_BUNDLE'
                elif not expected:
                    rec['classification'] = 'VERSION_MATCH_UNVERIFIED'
                elif rec['sha256'] != expected:
                    rec['classification'] = 'BASE_HASH_MISMATCH'
                else:
                    rec['classification'] = 'ACTIVE_BASELINE_STOCK'
            else:
                rec["classification"] = ("OLD_VERSION_APK" if isinstance(vc, int)
                                         and isinstance(act["versionCode"], int) and vc < act["versionCode"]
                                         else "VERSION_MISMATCH")
                rec["activeVersionName"] = act["versionName"]
                rec["activeVersionCode"] = act["versionCode"]
        else:
            rec["classification"] = "SUPPORT_OR_OTHER_APK"
        records.append(rec)
        print(
            f"[{rec['classification']:22s}] {rec['relPath']:62s} | "
            f"{str(pkg):36s} | v={str(ver):22s} ({vc}) | {rec['sizeMB']} MB"
        )

    out_path = ROOT / "rea" / "state" / "apk_audit.json"
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps({"records": records}, indent=2) + "\n", encoding="utf-8")
    old_count = sum(1 for r in records if r["classification"] == "OLD_VERSION_APK")
    print(f"\nTotal audited: {len(records)} | OLD_VERSION_APK: {old_count}")
    return 0 if records and all(r.get('packageName') and r['classification'] != 'BASE_HASH_MISMATCH'
                                for r in records) else 1


if __name__ == "__main__":
    sys.exit(main())
