#!/usr/bin/env python3
"""Mirror stable crimera/piko main; preserve only the Japanese NewX settings translation."""
from __future__ import annotations

import argparse
from collections import Counter
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Iterable

ROOT = Path(__file__).resolve().parents[1]
SOURCE_DIR = ROOT / "sources" / "piko"
UPSTREAM_URL = "https://github.com/crimera/piko.git"
UPSTREAM_BRANCH = "main"
ENGLISH_STRINGS = "patches/src/main/resources/addresources/values/newx/strings.xml"
JAPANESE_STRINGS = "patches/src/main/resources/addresources/values-ja-rJP/newx/strings.xml"
UPSTREAM_PATCH_LIST = "patches-list.json"
PLACEHOLDER_PATTERN = re.compile(r"%(?:\d+\$)?[-+#0,(<]*\d*(?:\.\d+)?[sdif]|%%")
BASE_COMMIT_PATTERN = re.compile(r"(?m)^- commit:\s*([0-9a-f]{40})\s*$")


def git(*args: str, cwd: Path = ROOT, check: bool = True) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        ["git", *args], cwd=cwd, text=True, stdout=subprocess.PIPE,
        stderr=subprocess.PIPE, check=check,
    )


def parse_base_commit(text: str) -> str:
    match = BASE_COMMIT_PATTERN.search(text)
    if not match:
        raise ValueError("No upstream base commit in sources/piko/UPSTREAM_BASE.md")
    return match.group(1)


def parse_version(properties: str) -> str:
    match = re.search(r"(?m)^\s*version\s*=\s*(\S+)\s*$", properties)
    if not match:
        raise ValueError("Could not find Piko version in gradle.properties")
    return match.group(1)


def parse_patch_list(raw: str) -> list[dict]:
    data = json.loads(raw)
    patches = data.get("patches") if isinstance(data, dict) else data
    if not isinstance(patches, list):
        raise ValueError("Upstream patches-list.json has no patches array")
    return patches


def all_patch_entries(raw: str) -> list[dict]:
    entries = [item for item in parse_patch_list(raw) if isinstance(item, dict)]
    keys = [
        (
            str(item.get("name", "")),
            tuple(sorted(
                str(package["packageName"])
                for package in (item.get("compatiblePackages") or [])
                if isinstance(package, dict) and package.get("packageName")
            )),
        )
        for item in entries
    ]
    if not keys or len(keys) != len(set(keys)):
        raise ValueError("Could not determine a unique patch inventory from upstream")
    return entries


def x_patch_entries(raw: str) -> list[dict]:
    entries = [
        item for item in parse_patch_list(raw)
        if isinstance(item, dict)
        and str(item.get("name", "")).startswith("NewX:")
        and any(
            isinstance(package, dict)
            and package.get("packageName") == "com.twitter.android"
            for package in (item.get("compatiblePackages") or [])
        )
    ]
    names = [str(item.get("name", "")) for item in entries]
    if not names or len(names) != len(set(names)):
        raise ValueError("Could not determine a unique NewX patch inventory from upstream")
    return entries


def xml_root(raw: str) -> ET.Element:
    root = ET.fromstring(raw)
    if root.tag != "resources":
        raise ValueError("String resource root must be <resources>")
    return root


def xml_string_map(raw: str) -> dict[str, str]:
    result: dict[str, str] = {}
    for node in xml_root(raw):
        if node.tag == "string" and node.get("name"):
            name = node.get("name", "")
            if name in result:
                raise ValueError(f"Duplicate string resource key: {name}")
            result[name] = "".join(node.itertext())
    return result


def translatable_string_keys(raw: str) -> set[str]:
    return {
        node.get("name", "") for node in xml_root(raw)
        if node.tag == "string" and node.get("name")
        and node.get("translatable", "true").lower() != "false"
    }


def validate_placeholders(english: dict[str, str], japanese: dict[str, str]) -> None:
    for key in sorted(english.keys() & japanese.keys()):
        source = Counter(PLACEHOLDER_PATTERN.findall(english[key]))
        translated = Counter(PLACEHOLDER_PATTERN.findall(japanese[key]))
        if source != translated:
            raise ValueError(
                f"Placeholder mismatch for string {key}: "
                f"English={sorted(source.elements())}, Japanese={sorted(translated.elements())}"
            )


def _resource_index(root: ET.Element) -> dict[tuple[str, str], ET.Element]:
    result: dict[tuple[str, str], ET.Element] = {}
    for node in root:
        name = node.get("name")
        if name:
            key = (node.tag, name)
            if key in result:
                raise ValueError(f"Duplicate resource entry: {node.tag}/{name}")
            result[key] = node
    return result


def merge_japanese_settings(
    local_raw: str | None,
    english_raw: str,
    upstream_japanese_raw: str | None,
) -> tuple[str, list[str]]:
    """Keep existing Japanese wording and fill new keys from upstream Japanese."""
    english_root = xml_root(english_raw)
    local_root = xml_root(local_raw) if local_raw else ET.Element("resources")
    upstream_root = xml_root(upstream_japanese_raw) if upstream_japanese_raw else ET.Element("resources")
    local_nodes = _resource_index(local_root)
    upstream_nodes = _resource_index(upstream_root)
    english_nodes = _resource_index(english_root)
    merged = ET.Element("resources", dict(upstream_root.attrib))
    missing: list[str] = []

    for source_node in english_root:
        name = source_node.get("name")
        if not name:
            continue
        key = (source_node.tag, name)
        chosen = local_nodes.get(key)
        if chosen is None:
            chosen = upstream_nodes.get(key)
        if chosen is not None:
            merged.append(ET.fromstring(ET.tostring(chosen, encoding="utf-8")))
        elif source_node.tag == "string" and source_node.get("translatable", "true").lower() != "false":
            missing.append(name)

    english = {
        name: "".join(node.itertext())
        for (tag, name), node in english_nodes.items() if tag == "string"
    }
    japanese = xml_string_map(ET.tostring(merged, encoding="unicode"))
    extra = sorted(set(japanese) - set(english))
    if extra:
        raise ValueError(f"Japanese resources contain keys absent upstream: {', '.join(extra)}")
    validate_placeholders(english, japanese)
    ET.indent(merged, space="    ")
    rendered = ET.tostring(merged, encoding="unicode", short_empty_elements=True)
    return '<?xml version="1.0" encoding="utf-8"?>\n' + rendered + "\n", missing


def _sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def _tree_hashes(root: Path, exceptions: set[str] | None = None) -> dict[str, str]:
    ignored = exceptions or set()
    return {
        path.relative_to(root).as_posix(): _sha256(path)
        for path in root.rglob("*")
        if path.is_file() and ".git" not in path.relative_to(root).parts
        and path.relative_to(root).as_posix() not in ignored
    }


def assert_upstream_parity(upstream: Path, staged: Path) -> None:
    exceptions = {"UPSTREAM_BASE.md", JAPANESE_STRINGS}
    expected, actual = _tree_hashes(upstream, exceptions), _tree_hashes(staged, exceptions)
    if expected != actual:
        missing = sorted(set(expected) - set(actual))
        extra = sorted(set(actual) - set(expected))
        changed = sorted(path for path in set(expected) & set(actual) if expected[path] != actual[path])
        raise ValueError(
            "Piko source differs from upstream outside the Japanese settings resource "
            f"and tracking record; missing={missing[:8]}, extra={extra[:8]}, changed={changed[:8]}"
        )


def write_base_record(
    staged: Path, commit: str, commit_date: str, version: str, previous: str, branch: str = UPSTREAM_BRANCH
) -> None:
    (staged / "UPSTREAM_BASE.md").write_text(
        "# Piko upstream base\n\n"
        f"This source snapshot follows the `{branch}` branch of "
        "[crimera/piko](https://github.com/crimera/piko). All upstream patches "
        "(NewX, Twitter, Instagram, and shared) are kept as-is except the Japanese "
        "NewX settings resource, which preserves existing Japanese wording and fills "
        "new keys from upstream Japanese where available.\n\n"
        f"- branch: {branch}\n"
        f"- version: {version}\n"
        f"- commit: {commit}\n"
        f"- commit-date: {commit_date}\n"
        f"- previous-base: {previous}\n"
        f"- localized-file: {JAPANESE_STRINGS}\n"
        "- build-scope: All Piko patches (NewX, Twitter, Instagram, shared)\n",
        encoding="utf-8",
    )


def _read_optional(path: Path) -> str | None:
    return path.read_text(encoding="utf-8") if path.is_file() else None


def _setting_changes(old_raw: str | None, new_raw: str) -> tuple[list[str], list[str], list[str]]:
    old, new = xml_string_map(old_raw) if old_raw else {}, xml_string_map(new_raw)
    return (
        sorted(set(new) - set(old)),
        sorted(set(old) - set(new)),
        sorted(key for key in set(old) & set(new) if old[key] != new[key]),
    )


def _format_keys(title: str, keys: Iterable[str]) -> list[str]:
    items = list(keys)
    return [f"### {title} ({len(items)})", "", *(f"- `{key}`" for key in items)] if items else []


def write_summary(markdown: str) -> None:
    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with open(summary_path, "a", encoding="utf-8") as stream:
            stream.write(markdown.rstrip() + "\n")


def synchronize(
    upstream_url: str = UPSTREAM_URL,
    branch: str = UPSTREAM_BRANCH,
    allow_dirty: bool = False,
) -> int:
    if not allow_dirty:
        status = git("status", "--porcelain").stdout
        if status:
            print("ERROR: working tree must be clean before upstream synchronization:", file=sys.stderr)
            print(status, file=sys.stderr)
            return 2

    base_path = SOURCE_DIR / "UPSTREAM_BASE.md"
    previous_base = parse_base_commit(base_path.read_text(encoding="utf-8"))
    previous_english = _read_optional(SOURCE_DIR / ENGLISH_STRINGS)
    previous_japanese = _read_optional(SOURCE_DIR / JAPANESE_STRINGS)

    with tempfile.TemporaryDirectory(prefix="piko-upstream-") as checkout_dir:
        upstream = Path(checkout_dir) / "piko"
        subprocess.run(
            ["git", "clone", "--depth", "1", "--single-branch", "--branch", branch, upstream_url, str(upstream)],
            check=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
        )
        commit = git("rev-parse", "HEAD", cwd=upstream).stdout.strip()
        commit_date = git("show", "-s", "--format=%cs", "HEAD", cwd=upstream).stdout.strip()
        version = parse_version((upstream / "gradle.properties").read_text(encoding="utf-8"))
        english_raw = (upstream / ENGLISH_STRINGS).read_text(encoding="utf-8")
        upstream_japanese_raw = _read_optional(upstream / JAPANESE_STRINGS)
        english_map = xml_string_map(english_raw)
        translatable = translatable_string_keys(english_raw)
        upstream_patch_list_raw = (upstream / UPSTREAM_PATCH_LIST).read_text(encoding="utf-8")
        all_entries = all_patch_entries(upstream_patch_list_raw)
        patch_entries = x_patch_entries(upstream_patch_list_raw)
        added, removed, changed = _setting_changes(previous_english, english_raw)
        merged_japanese, missing = merge_japanese_settings(
            previous_japanese, english_raw, upstream_japanese_raw
        )

        with tempfile.TemporaryDirectory(prefix=".piko-stage-", dir=ROOT) as stage_dir:
            staged = Path(stage_dir) / "piko"
            shutil.copytree(upstream, staged, ignore=shutil.ignore_patterns(".git"))
            (staged / JAPANESE_STRINGS).parent.mkdir(parents=True, exist_ok=True)
            (staged / JAPANESE_STRINGS).write_text(merged_japanese, encoding="utf-8")
            write_base_record(staged, commit, commit_date, version, previous_base, branch)
            assert_upstream_parity(upstream, staged)

            source_exceptions = {"UPSTREAM_BASE.md"}
            if previous_base == commit and _tree_hashes(SOURCE_DIR, source_exceptions) == _tree_hashes(staged, source_exceptions):
                print(f"Piko {branch} is current at {commit[:7]} (v{version})")
                write_summary(
                    f"## Piko `{branch}` sync\n\nNo source changes; `crimera/piko` `{branch}` is at "
                    f"`{commit[:7]}` (v{version}). Japanese NewX settings: "
                    f"{len(translatable) - len(missing)}/{len(translatable)} translated."
                )
                return 0

            backup = SOURCE_DIR.with_name(".piko-source-backup")
            if backup.exists():
                shutil.rmtree(backup)
            SOURCE_DIR.rename(backup)
            try:
                os.replace(staged, SOURCE_DIR)
            except Exception:
                if SOURCE_DIR.exists():
                    shutil.rmtree(SOURCE_DIR)
                backup.rename(SOURCE_DIR)
                raise
            else:
                shutil.rmtree(backup)

        changed_files = git("status", "--short").stdout.strip().splitlines()
        print(f"Piko {branch}: {previous_base[:7]} -> {commit[:7]} (v{version})")
        print(f"All patches in upstream list: {len(all_entries)} (NewX: {len(patch_entries)})")
        print(f"Japanese NewX settings coverage: {len(translatable) - len(missing)}/{len(translatable)}")
        for key in missing:
            print(f"  untranslated setting (English fallback): {key}")

        summary = [
            f"## Piko `{branch}` sync", "",
            f"Upstream `{branch}`: `{previous_base[:7]}` → `{commit[:7]}` (Piko v{version}).",
            f"Total patches in the upstream list: {len(all_entries)} (NewX: {len(patch_entries)}).",
            "All upstream patches and descriptions are copied from upstream; only the Japanese NewX settings resource is customized.",
            "",
            f"Japanese NewX settings coverage: {len(translatable) - len(missing)}/{len(translatable)} translatable strings.",
        ]
        summary.extend(_format_keys("New setting keys", added))
        summary.extend(_format_keys("Changed English setting values", changed))
        summary.extend(_format_keys("Removed setting keys", removed))
        summary.extend(_format_keys("Untranslated settings (English fallback)", missing))
        summary.extend(["", "### Changed files", "", *(f"- `{line}`" for line in changed_files)])
        write_summary("\n".join(summary))
        print(f"Prepared Piko {branch} update; only settings wording needs review.")
        return 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--upstream-url", default=UPSTREAM_URL, help=argparse.SUPPRESS)
    parser.add_argument("--branch", default=UPSTREAM_BRANCH, help=argparse.SUPPRESS)
    parser.add_argument("--allow-dirty", action="store_true", help=argparse.SUPPRESS)
    args = parser.parse_args()
    return synchronize(args.upstream_url, args.branch, allow_dirty=args.allow_dirty)


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, ValueError, RuntimeError, subprocess.CalledProcessError) as error:
        message = f"Piko stable main sync failed: {error}"
        write_summary(f"## Piko stable main sync failed\n\n{message}")
        print(message, file=sys.stderr)
        raise SystemExit(1)
