#!/usr/bin/env python3
"""Verify an Ayufa Patches JP bundle against the full Piko source snapshot."""

import argparse
import json
import re
import sys
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[1]
SOURCE_ROOT = REPO_ROOT / "sources" / "piko"
EXPECTED_EXTENSIONS = {
    "extensions/all/versioncode/change-version-code.mpe",
    "extensions/instagram.mpe",
    "extensions/newx.mpe",
    "extensions/shared.mpe",
    "extensions/twitter.mpe",
}
JA_STRINGS_ENTRY = "addresources/values-ja-rJP/newx/strings.xml"
ADDITIONAL_JA_STRINGS_ENTRIES = (
    "addresources/values-ja-rJP/instagram/strings.xml",
    "addresources/values-ja-rJP/twitter/strings.xml",
    "addresources/values-ja-rJP/shared/strings.xml",
)
DEX_CODE_MARKERS = [
    b"app/crimera/patches/newx",
    b"app/crimera/patches/twitter",
    b"app/crimera/patches/instagram",
]
PLACEHOLDER_PATTERN = re.compile(r"%(?:\d+\$)?[-+#0,(<]*\d*(?:\.\d+)?[sdif]|%%")


def fail(message: str, failures: list[str]) -> None:
    failures.append(message)
    print(f"FAIL: {message}")


def ok(message: str) -> None:
    print(f"ok: {message}")


def _patches_from_data(data: object) -> list[dict]:
    entries = data.get("patches") if isinstance(data, dict) else data
    if not isinstance(entries, list):
        raise ValueError("patches-list.json does not contain a patches array")
    return [entry for entry in entries if isinstance(entry, dict)]


def _packages(entry: dict) -> tuple[str, ...]:
    compatible = entry.get("compatiblePackages") or []
    if isinstance(compatible, dict):
        return tuple(sorted(str(name) for name in compatible))
    return tuple(sorted(
        str(item["packageName"])
        for item in compatible
        if isinstance(item, dict) and item.get("packageName")
    ))


def _targets(entry: dict) -> tuple[str, ...]:
    result = set()
    compatible = entry.get("compatiblePackages") or []
    if isinstance(compatible, dict):
        compatible = compatible.values()
    for package in compatible:
        if not isinstance(package, dict):
            continue
        for target in package.get("targets") or []:
            if isinstance(target, dict) and target.get("version"):
                result.add(str(target["version"]))
    return tuple(sorted(result))


def _normalize_patch(entry: dict) -> dict:
    return {
        "name": str(entry.get("name", "")),
        "description": entry.get("description"),
        "packages": _packages(entry),
        "targets": _targets(entry),
    }


def _patch_key(entry: dict) -> tuple[str, tuple[str, ...]]:
    return (entry["name"], entry["packages"])


def load_all_patches(path: Path) -> list[dict]:
    data = json.loads(path.read_text(encoding="utf-8"))
    return [_normalize_patch(entry) for entry in _patches_from_data(data)]


def load_newx_patches(path: Path) -> list[dict]:
    return [
        entry
        for entry in load_all_patches(path)
        if entry["name"].startswith("NewX:")
        and "com.twitter.android" in entry["packages"]
    ]


def _count_patch_categories(patches: list[dict]) -> dict[str, int]:
    newx = 0
    twitter = 0
    instagram = 0
    shared = 0
    for entry in patches:
        pkgs = set(entry["packages"])
        if len(pkgs) > 1 or not pkgs:
            shared += 1
        elif entry["name"].startswith("NewX:") and "com.twitter.android" in pkgs:
            newx += 1
        elif pkgs == {"com.twitter.android"}:
            twitter += 1
        elif pkgs == {"com.instagram.android"}:
            instagram += 1
        else:
            shared += 1
    return {
        "total": len(patches),
        "newx": newx,
        "twitter": twitter,
        "instagram": instagram,
        "shared": shared,
    }


def _xml_strings(path: Path) -> tuple[dict[str, str], set[str]]:
    root = ET.parse(path).getroot()
    if root.tag != "resources":
        raise ValueError(f"Expected <resources> root in {path}")
    strings: dict[str, str] = {}
    translatable: set[str] = set()
    for node in root:
        name = node.get("name")
        if node.tag != "string" or not name:
            continue
        if name in strings:
            raise ValueError(f"Duplicate string key {name!r} in {path}")
        strings[name] = "".join(node.itertext())
        if node.get("translatable", "true").lower() != "false":
            translatable.add(name)
    return strings, translatable


def verify_settings(archive: zipfile.ZipFile, failures: list[str], summary: dict, source_root: Path) -> None:
    english_path = source_root / "patches/src/main/resources/addresources/values/newx/strings.xml"
    japanese_path = source_root / "patches/src/main/resources/addresources/values-ja-rJP/newx/strings.xml"
    if JA_STRINGS_ENTRY not in archive.namelist():
        fail(f"Japanese settings resource missing: {JA_STRINGS_ENTRY}", failures)
        return
    if not english_path.is_file() or not japanese_path.is_file():
        fail("Source English/Japanese settings resources are missing", failures)
        return

    # Read directly from the archive; no extraction to a user-controlled path.
    bundled = ET.fromstring(archive.read(JA_STRINGS_ENTRY))
    source_ja = ET.parse(japanese_path).getroot()
    english, translatable = _xml_strings(english_path)

    def string_map(root: ET.Element) -> dict[str, str]:
        values: dict[str, str] = {}
        for node in root:
            name = node.get("name")
            if node.tag == "string" and name:
                if name in values:
                    raise ValueError(f"Duplicate string key {name!r} in bundle")
                values[name] = "".join(node.itertext())
        return values

    actual = string_map(bundled)
    expected = string_map(source_ja)
    if actual != expected:
        fail("Bundled Japanese settings differ from the localized source resource", failures)
    else:
        ok(f"Japanese settings resource matches source ({len(actual)} strings)")
    extra = sorted(set(actual) - set(english))
    if extra:
        fail(f"Japanese settings contain unknown keys: {extra[:10]}", failures)
    changed_nontranslatable = sorted(
        key for key in set(actual) & (set(english) - translatable)
        if actual[key] != english[key]
    )
    if changed_nontranslatable:
        fail(
            f"Non-translatable Japanese settings differ from upstream: {changed_nontranslatable[:10]}",
            failures,
        )
    missing = sorted(translatable - set(actual))
    summary["japanese_settings_strings"] = len(actual)
    summary["japanese_settings_translatable"] = len(translatable)
    summary["japanese_settings_untranslated"] = missing
    for key in sorted(set(english) & set(actual)):
        source_placeholders = sorted(PLACEHOLDER_PATTERN.findall(english[key]))
        translated_placeholders = sorted(PLACEHOLDER_PATTERN.findall(actual[key]))
        if source_placeholders != translated_placeholders:
            fail(f"Japanese setting placeholder mismatch: {key}", failures)

    archive_names = set(archive.namelist())
    for entry in ADDITIONAL_JA_STRINGS_ENTRIES:
        source_file = source_root / "patches/src/main/resources" / entry
        if source_file.is_file() and entry not in archive_names:
            fail(f"Upstream Japanese settings resource missing from bundle: {entry}", failures)


def verify_patch_inventory(
    dex: bytes,
    built_list_path: Path | None,
    upstream_list_path: Path | None,
    failures: list[str],
    summary: dict,
) -> None:
    expected: list[dict] = []
    if upstream_list_path and upstream_list_path.is_file():
        expected = load_all_patches(upstream_list_path)
        if not expected:
            fail("Upstream patch list contains no patches", failures)

    if built_list_path and built_list_path.is_file():
        actual = load_all_patches(built_list_path)
        actual_keys = [_patch_key(entry) for entry in actual]
        if len(set(actual_keys)) != len(actual_keys):
            fail("Built patch list contains duplicate (name, packages) entries", failures)
        actual_by_key = {_patch_key(entry): entry for entry in actual}
        if expected:
            expected_by_key = {_patch_key(entry): entry for entry in expected}
            if actual_by_key != expected_by_key:
                missing = sorted(set(expected_by_key) - set(actual_by_key))
                extra = sorted(set(actual_by_key) - set(expected_by_key))
                changed = sorted(
                    key for key in set(actual_by_key) & set(expected_by_key)
                    if actual_by_key[key] != expected_by_key[key]
                )
                fail(
                    "Built patch list differs from upstream: "
                    f"missing={missing[:10]}, extra={extra[:10]}, changed={changed[:10]}",
                    failures,
                )
            else:
                ok(f"All {len(actual)} patch names, descriptions, and targets match upstream")
        else:
            ok(f"Built patch list contains {len(actual)} patches")
        for entry in actual:
            if entry["name"].encode("utf-8") not in dex:
                fail(f"Listed patch name missing from classes.dex: {entry['name']}", failures)
        counts = _count_patch_categories(actual)
        summary["listed_patch_count"] = counts["total"]
        summary["newx_patch_count"] = counts["newx"]
        summary["twitter_patch_count"] = counts["twitter"]
        summary["instagram_patch_count"] = counts["instagram"]
        summary["shared_patch_count"] = counts["shared"]
        summary["listed_patches"] = actual
    elif expected:
        missing = [entry["name"] for entry in expected if entry["name"].encode("utf-8") not in dex]
        if missing:
            fail(f"Upstream patch names missing from classes.dex: {missing[:10]}", failures)
        else:
            ok(f"All {len(expected)} upstream patch names found in classes.dex")
        counts = _count_patch_categories(expected)
        summary["listed_patch_count"] = counts["total"]
        summary["newx_patch_count"] = counts["newx"]
        summary["twitter_patch_count"] = counts["twitter"]
        summary["instagram_patch_count"] = counts["instagram"]
        summary["shared_patch_count"] = counts["shared"]
        summary["listed_patches"] = expected
    else:
        fail("No patch list was supplied and no upstream inventory is available", failures)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", help="Path to the .mpp bundle")
    parser.add_argument("--version", default=None, help="Expected bundle version")
    parser.add_argument("--patches-list", default=None, help="Patches list generated by this build")
    parser.add_argument("--upstream-patches-list", default=str(SOURCE_ROOT / "patches-list.json"))
    parser.add_argument("--source-dir", default=str(SOURCE_ROOT), help="Synchronized Piko source snapshot")
    parser.add_argument("--summary", default=None, help="Bundle summary JSON output path")
    args = parser.parse_args()

    bundle_path = Path(args.bundle)
    failures: list[str] = []
    summary: dict = {"bundle": bundle_path.name}
    built_list = Path(args.patches_list) if args.patches_list else None
    upstream_list = Path(args.upstream_patches_list) if args.upstream_patches_list else None
    source_root = Path(args.source_dir)

    with zipfile.ZipFile(bundle_path) as archive:
        names = set(archive.namelist())
        present_extensions = names & EXPECTED_EXTENSIONS
        for entry in sorted(EXPECTED_EXTENSIONS):
            if entry in names:
                ok(f"extension payload present: {entry}")
            else:
                fail(f"missing extension payload: {entry}", failures)
        summary["extensions"] = sorted(present_extensions)
        unexpected_extensions = sorted(name for name in names if name.startswith("extensions/") and name.endswith(".mpe") and name not in EXPECTED_EXTENSIONS)
        if unexpected_extensions:
            fail(f"unexpected non-NewX extension payloads: {unexpected_extensions}", failures)

        if "classes.dex" in names:
            dex = archive.read("classes.dex")
            ok("classes.dex present")
        else:
            dex = b""
            fail("classes.dex missing", failures)
        summary["dex_bytes"] = len(dex)
        for marker in DEX_CODE_MARKERS:
            if marker in dex:
                ok(f"dex code marker present: {marker.decode()}")
            else:
                fail(f"dex code marker missing: {marker.decode()}", failures)

        verify_settings(archive, failures, summary, source_root)

        if "META-INF/MANIFEST.MF" not in names:
            fail("MANIFEST.MF missing", failures)
            fields = {}
        else:
            manifest = archive.read("META-INF/MANIFEST.MF").replace(b"\r\n ", b"").replace(b"\n ", b"").decode("utf-8")
            fields = dict(line.split(": ", 1) for line in manifest.splitlines() if ": " in line)
        summary["manifest"] = fields
        if fields.get("Name") == "Ayufa Patches JP":
            ok("MANIFEST Name is Ayufa Patches JP")
        else:
            fail(f"MANIFEST Name is {fields.get('Name')!r}", failures)
        if args.version and fields.get("Version") != args.version:
            fail(f"MANIFEST Version is {fields.get('Version')!r}, expected {args.version!r}", failures)
        if fields.get("Patcher-Version"):
            ok(f"Patcher-Version: {fields['Patcher-Version']}")
        else:
            fail("MANIFEST has no Patcher-Version", failures)

    verify_patch_inventory(dex, built_list, upstream_list, failures, summary)

    summary_path = Path(args.summary) if args.summary else bundle_path.parent / "bundle-summary.json"
    summary_path.write_text(json.dumps(summary, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"summary written: {summary_path}")
    print(
        f"patches: total = {summary.get('listed_patch_count', 0)} "
        f"(NewX = {summary.get('newx_patch_count', 0)}, "
        f"Twitter = {summary.get('twitter_patch_count', 0)}, "
        f"Instagram = {summary.get('instagram_patch_count', 0)}, "
        f"shared = {summary.get('shared_patch_count', 0)})"
    )
    if failures:
        print(f"\n{len(failures)} check(s) FAILED")
        return 1
    print("\nAll bundle checks passed")
    return 0


if __name__ == "__main__":
    sys.exit(main())
