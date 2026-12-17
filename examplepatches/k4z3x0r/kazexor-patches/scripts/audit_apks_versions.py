#!/usr/bin/env python3
"""
Audit every APK, APKS, APKM, and XAPK under apks/ against the 19-app active baseline.
Identifies exact packageName, versionName, versionCode, SHA-256, and whether any
file is a verified old-version APK safe to delete.
"""
from __future__ import annotations

import hashlib
import json
import pathlib
import re
import subprocess
import sys
import tempfile
import zipfile
from typing import Any, Dict, List

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
from rea_verify_apks import find_sdk_tool, run_aapt2_badging, sha256_file  # noqa: E402


def inspect_bundle_or_apk(aapt2: str, path: pathlib.Path) -> Dict[str, Any]:
    ext = path.suffix.lower()
    if ext == ".apk":
        b = run_aapt2_badging(aapt2, path)
        return {
            "relPath": path.relative_to(ROOT).as_posix(),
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
                "relPath": path.relative_to(ROOT).as_posix(),
                "type": ext.lstrip("."),
                "sizeMB": round(path.stat().st_size / (1024 * 1024), 2),
                "sha256": sha256_file(path),
                "error": str(exc),
            }
        if not base_extracted:
            return {
                "relPath": path.relative_to(ROOT).as_posix(),
                "type": ext.lstrip("."),
                "sizeMB": round(path.stat().st_size / (1024 * 1024), 2),
                "sha256": sha256_file(path),
                "error": "No base.apk inside archive",
            }
        b = run_aapt2_badging(aapt2, base_extracted)
        return {
            "relPath": path.relative_to(ROOT).as_posix(),
            "type": ext.lstrip("."),
            "sizeMB": round(path.stat().st_size / (1024 * 1024), 2),
            "sha256": sha256_file(path),
            "packageName": b.get("packageName"),
            "versionName": b.get("versionName"),
            "versionCode": b.get("versionCode"),
        }


def main() -> int:
    aapt2 = find_sdk_tool("aapt2")
    if not aapt2:
        print("ERROR: aapt2 not found", file=sys.stderr)
        return 2
    inv = json.loads((ROOT / "rea" / "APK_INVENTORY.json").read_text(encoding="utf-8"))
    active_by_pkg = {a["packageName"]: a for a in inv["apps"]}

    apks_dir = ROOT / "apks"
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
                rec["classification"] = "ACTIVE_BASELINE_STOCK" if rec["type"] == "apk" else "ACTIVE_BASELINE_BUNDLE"
            else:
                rec["classification"] = "OLD_VERSION_APK"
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
    return 0


if __name__ == "__main__":
    sys.exit(main())
