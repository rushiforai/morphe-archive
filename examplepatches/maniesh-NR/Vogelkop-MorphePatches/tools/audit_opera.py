"""Audit an official standalone APK against its catalog and stock marker baseline."""
import argparse
import json
from pathlib import Path
import re
import subprocess
import zipfile

from compare_stock import compare, read
from inspect_stock_apk import inspect
from check_snapshot_catalog import index

ROOT = Path(__file__).resolve().parents[1]
PACKAGES = {"com.opera.browser": "stable", "com.opera.gx": "gx",
            "com.opera.mini.native": "mini"}


def select(document, package, version):
    if package not in PACKAGES or not re.fullmatch(r"[0-9]+(?:[.][0-9]+)+", version):
        raise ValueError("Unsupported standalone package or version")
    if not isinstance(document, dict) or not isinstance(document.get("version"), str) or not document["version"].strip():
        raise ValueError("Invalid patch catalog version")
    try:
        return select_targets(document, package, version)
    except (KeyError, TypeError, AttributeError, StopIteration) as error:
        raise ValueError("Invalid patch catalog structure") from error


def select_targets(document, package, version):
    groups = {"pinned": [], "wildcard_only": [], "excluded": []}
    for (name, inputs), row in index(document).items():
        if (package, "APK") not in inputs:
            continue
        targets = next(item["targets"] for item in row["compatiblePackages"]
                       if item["packageName"] == package and item["apkFileType"] == "APK")
        if not isinstance(targets, list) or not targets:
            raise ValueError("Invalid patch catalog targets")
        versions = {item["version"] for item in targets}
        if any(value is not None and not isinstance(value, str) for value in versions):
            raise ValueError("Invalid patch catalog target version")
        key = "pinned" if version in versions else "wildcard_only" if None in versions else "excluded"
        groups[key].append(name)
    return groups


def audit(apk, aapt):
    output = subprocess.check_output([aapt, "dump", "badging", str(apk.resolve())], text=True, timeout=60)
    identity = re.search(r"^package: name='([^']+)' .*?versionName='([^']+)'(.*)$", output, re.M)
    if not identity or re.search(r"\ssplit=", identity[0]):
        raise ValueError("Expected a standalone APK with a package and version")
    package, version = identity.group(1, 2)
    catalog = json.loads((ROOT / "patches-list.json").read_text())
    groups = select(catalog, package, version)
    baseline = read(ROOT / "evidence/stock-1.5" / (PACKAGES[package] + ".json"))
    result = compare(baseline, inspect(apk))
    if not isinstance(result, dict) or not {"lost", "added", "baseline", "candidate", "runtime"} <= result.keys():
        raise ValueError("Invalid stock comparison report")
    result.update(package=package, version=version, catalog=catalog["version"], **groups)
    result["needs_review"] = bool(result["lost"] or result["wildcard_only"] or
                                  result["candidate"] != result["baseline"] or not result["pinned"])
    return result


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("--aapt", default="aapt")
    args = parser.parse_args(argv)
    try:
        report = audit(args.apk, args.aapt)
    except (ValueError, OSError, subprocess.SubprocessError, zipfile.BadZipFile) as error:
        parser.error(str(error))
    print(json.dumps(report, indent=2))
    return int(report["needs_review"])


if __name__ == "__main__":
    raise SystemExit(main())
