#!/usr/bin/env python3
"""Guard Aurora's generated localization and offline language-pack size budgets."""
from __future__ import annotations

import argparse
import json
import pathlib
import sys
from typing import Any, Dict, List

MAX_GENERATED_JAVA_BYTES = 1_572_864  # 1.5 MiB
MAX_PACK_BYTES = 65_536  # 64 KiB compressed per locale
MAX_ALL_PACKS_BYTES = 8_388_608  # 8 MiB compressed total
MAX_RELEASE_MPP_BYTES = 83_886_080  # 80 MiB for the generated release bundle


def inspect(root: pathlib.Path) -> Dict[str, Any]:
    errors: List[str] = []
    java_path = root / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora" / "AuroraGlobalStrings.java"
    manifest_path = root / "docs" / "l10n" / "language-pack-manifest.json"
    catalog_path = root / "patches-list.json"
    if not java_path.is_file():
        errors.append(f"Missing generated Aurora strings: {java_path}")
    if not manifest_path.is_file():
        errors.append(f"Missing language pack manifest: {manifest_path}")
    if not catalog_path.is_file():
        errors.append(f"Missing patch catalog: {catalog_path}")
    if errors:
        return {"errors": errors}

    java_bytes = java_path.stat().st_size
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
    release_version = str(catalog.get("version", "")).strip()
    artifact_path = root / "patches" / "build" / "libs" / f"patches-{release_version}.mpp"
    if not release_version:
        errors.append("patches-list.json is missing a release version")
        artifact_bytes = None
    elif not artifact_path.is_file():
        errors.append(f"Missing current release artifact: {artifact_path}")
        artifact_bytes = None
    else:
        artifact_bytes = artifact_path.stat().st_size
        if artifact_bytes > MAX_RELEASE_MPP_BYTES:
            errors.append(f"Release artifact is {artifact_bytes} bytes; budget is {MAX_RELEASE_MPP_BYTES}")
    entries = manifest.get("packs")
    if not isinstance(entries, list):
        return {"errors": ["Language pack manifest 'packs' must be an array"]}

    pack_sizes: List[int] = []
    for entry in entries:
        rel_path = entry.get("file") if isinstance(entry, dict) else None
        pack_path = root / rel_path if isinstance(rel_path, str) else None
        if pack_path is None or not pack_path.is_file():
            errors.append(f"Missing or invalid language pack path: {rel_path!r}")
            continue
        pack_sizes.append(pack_path.stat().st_size)

    pack_count = len(pack_sizes)
    largest_pack = max(pack_sizes, default=0)
    all_packs_bytes = sum(pack_sizes)
    if java_bytes > MAX_GENERATED_JAVA_BYTES:
        errors.append(f"AuroraGlobalStrings.java is {java_bytes} bytes; budget is {MAX_GENERATED_JAVA_BYTES}")
    if largest_pack > MAX_PACK_BYTES:
        errors.append(f"Largest compressed language pack is {largest_pack} bytes; budget is {MAX_PACK_BYTES}")
    if all_packs_bytes > MAX_ALL_PACKS_BYTES:
        errors.append(f"Compressed language packs total {all_packs_bytes} bytes; budget is {MAX_ALL_PACKS_BYTES}")
    if manifest.get("packCount") != pack_count:
        errors.append(f"Manifest packCount is {manifest.get('packCount')!r}, but {pack_count} packs exist")

    return {
        "errors": errors,
        "generated_java_bytes": java_bytes,
        "generated_java_budget_bytes": MAX_GENERATED_JAVA_BYTES,
        "pack_count": pack_count,
        "largest_pack_bytes": largest_pack,
        "pack_budget_bytes": MAX_PACK_BYTES,
        "all_packs_bytes": all_packs_bytes,
        "all_packs_budget_bytes": MAX_ALL_PACKS_BYTES,
        "release_artifact": str(artifact_path.relative_to(root)),
        "release_artifact_bytes": artifact_bytes,
        "release_artifact_budget_bytes": MAX_RELEASE_MPP_BYTES,
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Aurora localization performance and package-size budget gate")
    parser.add_argument("--root", default=".", help="Repository root")
    parser.add_argument("--json", action="store_true", help="Emit JSON output")
    args = parser.parse_args()
    report = inspect(pathlib.Path(args.root).resolve())
    if args.json:
        print(json.dumps(report, ensure_ascii=False, indent=2))
    else:
        status = "FAIL" if report["errors"] else "PASS"
        if not report["errors"]:
            print(
                "[aurora_performance_gate] "
                f"{status} - generatedJava={report['generated_java_bytes']}/{report['generated_java_budget_bytes']} bytes; "
                f"packs={report['pack_count']}; largestPack={report['largest_pack_bytes']}/{report['pack_budget_bytes']} bytes; "
                f"allPacks={report['all_packs_bytes']}/{report['all_packs_budget_bytes']} bytes; "
                f"releaseArtifact={report['release_artifact_bytes']}/{report['release_artifact_budget_bytes']} bytes"
            )
        for error in report["errors"]:
            print(f"ERROR: {error}")
    return 1 if report["errors"] else 0


if __name__ == "__main__":
    sys.exit(main())
