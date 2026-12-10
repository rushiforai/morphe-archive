#!/usr/bin/env python3
"""Validate and summarize the app/version compatibility declared by patches-list.json."""
from __future__ import annotations

import argparse
import json
import os
import pathlib
import sys
from collections import defaultdict
from typing import Any, Dict, List
from urllib.parse import parse_qs, urlparse


def build_report(root: pathlib.Path) -> Dict[str, Any]:
    source = root / "patches-list.json"
    if not source.is_file():
        return {"errors": [f"Missing patch catalog: {source}"]}
    catalog = json.loads(source.read_text(encoding="utf-8"))
    packages: Dict[str, Dict[str, Any]] = defaultdict(lambda: {
        "packageName": "",
        "appName": "",
        "patchNames": set(),
        "stableVersions": [],
        "experimentalVersions": [],
        "anyVersionTargets": 0,
        "missingVersionTargets": 0,
        "targetRecords": 0,
        "patchTargets": {},
    })
    universal_patches = 0
    errors: List[str] = []
    warnings: List[str] = []

    for patch in catalog.get("patches") or []:
        patch_name = patch.get("name")
        compatible = patch.get("compatiblePackages") or []
        if not compatible:
            universal_patches += 1
            continue
        for app in compatible:
            package_name = app.get("packageName")
            if not isinstance(package_name, str) or not package_name.strip():
                errors.append(f"Patch {patch_name!r} has a compatible package without packageName")
                continue
            item = packages[package_name]
            item["packageName"] = package_name
            item["appName"] = item["appName"] or app.get("name") or package_name
            if isinstance(patch_name, str) and patch_name.strip():
                item["patchNames"].add(patch_name)
                patch_item = item["patchTargets"].setdefault(patch_name, {
                    "stableVersions": [],
                    "experimentalVersions": [],
                    "anyVersionTarget": False,
                    "missingVersionTargets": 0,
                })
            else:
                errors.append(f"Package {package_name} contains a patch without a name")
                patch_item = None

            targets = app.get("targets")
            if not isinstance(targets, list) or not targets:
                item["missingVersionTargets"] += 1
                if patch_item is not None:
                    patch_item["missingVersionTargets"] += 1
                continue
            for target in targets:
                if not isinstance(target, dict):
                    errors.append(f"{package_name}/{patch_name}: compatibility target must be an object")
                    item["missingVersionTargets"] += 1
                    if patch_item is not None:
                        patch_item["missingVersionTargets"] += 1
                    continue
                item["targetRecords"] += 1
                version = target.get("version")
                if target.get("isExperimental", False):
                    if isinstance(version, str) and version.strip() and version not in item["experimentalVersions"]:
                        item["experimentalVersions"].append(version)
                    if isinstance(version, str) and version.strip() and patch_item is not None and version not in patch_item["experimentalVersions"]:
                        patch_item["experimentalVersions"].append(version)
                elif isinstance(version, str) and version.strip():
                    if version not in item["stableVersions"]:
                        item["stableVersions"].append(version)
                    if patch_item is not None and version not in patch_item["stableVersions"]:
                        patch_item["stableVersions"].append(version)
                else:
                    # Morphe uses a null stable version as an intentional wildcard target.
                    item["anyVersionTargets"] += 1
                    if patch_item is not None:
                        patch_item["anyVersionTarget"] = True

    apps: List[Dict[str, Any]] = []
    for package_name, raw in sorted(packages.items(), key=lambda entry: (-len(entry[1]["patchNames"]), entry[0])):
        if raw["missingVersionTargets"]:
            errors.append(f"{package_name} has {raw['missingVersionTargets']} compatibility record(s) without a version target")
        if not raw["stableVersions"] and not raw["anyVersionTargets"]:
            warnings.append(f"{package_name} has no stable declared version target")
        apps.append({
            "packageName": package_name,
            "appName": raw["appName"],
            "patchCount": len(raw["patchNames"]),
            "stableVersions": raw["stableVersions"],
            "experimentalVersions": raw["experimentalVersions"],
            "anyVersionTargets": raw["anyVersionTargets"],
            "targetRecords": raw["targetRecords"],
            "patches": [
                {"name": name, **targets}
                for name, targets in sorted(raw["patchTargets"].items())
            ],
        })

    source_path = root / "docs" / "compatibility" / "version-sources.json"
    source_count = 0
    if not source_path.is_file():
        errors.append(f"Missing upstream version source registry: {source_path}")
    else:
        source_doc = json.loads(source_path.read_text(encoding="utf-8"))
        source_entries = source_doc.get("packageChannels")
        if source_doc.get("schemaVersion") != 1 or source_doc.get("source") != "public-app-listings":
            errors.append("version-sources.json must use schemaVersion 1 and public-app-listings")
        if not isinstance(source_entries, list):
            errors.append("version-sources.json 'packageChannels' must be an array")
            source_entries = []
        seen_sources = set()
        for entry in source_entries:
            if not isinstance(entry, dict):
                errors.append("version-sources.json contains a non-object package source")
                continue
            package_name = entry.get("packageName")
            if not isinstance(package_name, str) or package_name not in packages:
                errors.append(f"Version source references unknown package: {package_name!r}")
                continue
            if package_name in seen_sources:
                errors.append(f"Duplicate version source: {package_name}")
                continue
            seen_sources.add(package_name)
            source_type = entry.get("sourceType")
            parsed = urlparse(entry.get("url", ""))
            if source_type == "google-play":
                app_id = parse_qs(parsed.query).get("id", [None])[0]
                if parsed.scheme != "https" or parsed.netloc != "play.google.com" or parsed.path != "/store/apps/details" or app_id != package_name:
                    errors.append(f"[{package_name}] version source URL does not match its Google Play package")
            elif source_type == "meta-store":
                if parsed.scheme != "https" or parsed.netloc != "www.meta.com" or "/experiences/" not in parsed.path:
                    errors.append(f"[{package_name}] version source is not a Meta Quest Store experience URL")
            elif source_type == "official-page":
                download = urlparse(entry.get("downloadUrl", ""))
                if parsed.scheme != "https" or parsed.netloc != "telegram.org" or download.netloc != "telegram.org":
                    errors.append(f"[{package_name}] version source is not an official Telegram page and download")
            else:
                errors.append(f"[{package_name}] has unsupported sourceType: {source_type!r}")
        missing_sources = sorted(set(packages) - seen_sources)
        if missing_sources:
            errors.append(f"Missing public app version source(s) for {len(missing_sources)} package channel(s): {missing_sources}")
        source_count = len(seen_sources)

    return {
        "schemaVersion": 1,
        "source": "patches-list.json",
        "catalogVersion": catalog.get("version"),
        "summary": {
            "packageChannels": len(apps),
            "versionSources": source_count,
            "patches": len(catalog.get("patches") or []),
            "universalPatches": universal_patches,
            "packagesWithoutExplicitStableVersions": sum(not app["stableVersions"] for app in apps),
        },
        "apps": apps,
        "errors": errors,
        "warnings": warnings,
    }


def markdown(report: Dict[str, Any], limit: int = 15) -> str:
    summary = report.get("summary", {})
    lines = [
        "### Patch compatibility inventory",
        f"Catalog `{report.get('catalogVersion', 'unknown')}`: {summary.get('packageChannels', 0)} package channels, "
        f"{summary.get('versionSources', 0)} version sources, {summary.get('patches', 0)} patches, "
        f"{summary.get('universalPatches', 0)} universal patches.",
        "",
        "| App | Package | Patches | Declared stable versions | Any-version targets | Experimental versions |",
        "| :--- | :--- | ---: | :--- | ---: | ---: |",
    ]
    for app in report.get("apps", [])[:limit]:
        stable = ", ".join(f"`{version}`" for version in app["stableVersions"]) or "—"
        lines.append(
            f"| {app['appName']} | `{app['packageName']}` | {app['patchCount']} | {stable} | "
            f"{app['anyVersionTargets']} | {len(app['experimentalVersions'])} |"
        )
    if len(report.get("apps", [])) > limit:
        lines.extend(["", f"Showing the {limit} highest patch-count apps."])
    lines.extend(["", "This inventory reports declared support versions; it does not infer the newest upstream app release."])
    if report.get("warnings"):
        lines.extend(["", "**Warnings**"])
        lines.extend(f"- {warning}" for warning in report["warnings"])
    if report.get("errors"):
        lines.extend(["", "**Errors**"])
        lines.extend(f"- {error}" for error in report["errors"])
    return "\n".join(lines) + "\n"


def main() -> int:
    parser = argparse.ArgumentParser(description="Audit and summarize declared patch app/version compatibility")
    parser.add_argument("--root", default=".", help="Repository root")
    parser.add_argument("--json", action="store_true", help="Emit JSON instead of the Markdown inventory")
    parser.add_argument("--limit", type=int, default=15, help="Apps shown in the Markdown report")
    args = parser.parse_args()
    if args.limit < 1:
        parser.error("--limit must be at least 1")
    report = build_report(pathlib.Path(args.root).resolve())
    output = json.dumps(report, ensure_ascii=False, indent=2) + "\n" if args.json else markdown(report, args.limit)
    print(output, end="")
    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path and not args.json:
        with open(summary_path, "a", encoding="utf-8") as stream:
            stream.write(output)
    return 1 if report.get("errors") else 0


if __name__ == "__main__":
    sys.exit(main())
