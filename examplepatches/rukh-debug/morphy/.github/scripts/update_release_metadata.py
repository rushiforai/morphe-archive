#!/usr/bin/env python3
"""Verify a built Morphe .mpp bundle and update release metadata files.

Updates:
- patches-bundle.json (and stable/patches-bundle.json for non-prereleases)
- patches-list.json version field (if present)
- Optional release notes markdown file extracted from CHANGELOG.md
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import zipfile
from datetime import datetime, timezone
from pathlib import Path


def parse_manifest(raw: str) -> dict[str, str]:
    unfolded: list[str] = []
    for line in raw.replace("\r\n", "\n").split("\n"):
        if line.startswith(" ") and unfolded:
            unfolded[-1] += line[1:]
        elif line.strip():
            unfolded.append(line)

    headers: dict[str, str] = {}
    for entry in unfolded:
        if ":" in entry:
            key, val = entry.split(":", 1)
            headers[key.strip()] = val.strip()
    return headers


def verify_mpp(mpp_path: Path, expected_version: str) -> dict[str, str]:
    if not mpp_path.is_file():
        raise FileNotFoundError(f"Bundle not found: {mpp_path}")

    with zipfile.ZipFile(mpp_path, "r") as zf:
        names = set(zf.namelist())
        if "classes.dex" not in names:
            raise RuntimeError(
                f"{mpp_path.name} is missing classes.dex (did buildAndroid run?)"
            )
        if "META-INF/MANIFEST.MF" not in names:
            raise RuntimeError(f"{mpp_path.name} is missing META-INF/MANIFEST.MF")

        manifest = parse_manifest(zf.read("META-INF/MANIFEST.MF").decode("utf-8"))
        dex_size = zf.getinfo("classes.dex").file_size

    actual_version = manifest.get("Version", "").lstrip("v")
    if actual_version != expected_version:
        raise RuntimeError(
            f"Manifest Version mismatch: expected {expected_version!r}, got {actual_version!r}"
        )

    print(
        f"Verified {mpp_path.name}: Name={manifest.get('Name')!r}, "
        f"Version={actual_version}, classes.dex={dex_size} bytes, "
        f"total={mpp_path.stat().st_size} bytes"
    )
    return manifest


def extract_changelog_section(changelog_path: Path, version: str) -> tuple[str, str]:
    fallback_notes = f"Morphy patches release v{version}."
    fallback_desc = f"Morphy patches v{version}"

    if not changelog_path.is_file():
        return fallback_notes, fallback_desc

    text = changelog_path.read_text(encoding="utf-8").replace("\r\n", "\n")
    heading_re = re.compile(
        rf"^##\s+\[?v?{re.escape(version)}\]?(?:\([^)]*\))?(?:\s|\(|$).*$",
        re.MULTILINE,
    )
    match = heading_re.search(text)
    if not match:
        return fallback_notes, fallback_desc

    rest = text[match.end() :]
    next_heading = re.search(r"^##\s+", rest, re.MULTILINE)
    body = rest[: next_heading.start()] if next_heading else rest
    body = body.strip()
    if not body:
        return fallback_notes, fallback_desc

    # Build a crisp single-line summary from the first paragraph/bullet.
    first_block = re.split(r"\n\s*\n", body, maxsplit=1)[0].strip()
    first_line = re.sub(r"\s+", " ", first_block)
    first_line = re.sub(r"^[-*]\s+", "", first_line)
    first_line = first_line.replace("**", "").strip()
    if len(first_line) > 240:
        first_line = first_line[:237].rstrip() + "..."

    return body, first_line or fallback_desc


def write_bundle_json(
    path: Path,
    repo: str,
    version: str,
    asset_name: str,
    description: str,
    created_at: str,
) -> None:
    payload = {
        "created_at": created_at,
        "description": description,
        "download_url": f"https://github.com/{repo}/releases/download/v{version}/{asset_name}",
        "signature_download_url": "",
        "version": version,
        "page_url": f"https://github.com/{repo}/releases/tag/v{version}",
    }
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")
    print(f"Updated {path}")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", required=True, help="GitHub owner/repo")
    parser.add_argument("--version", required=True, help="Bundle version (e.g. 0.30.74)")
    parser.add_argument("--mpp", required=True, help="Path to built .mpp file")
    parser.add_argument("--changelog", default="CHANGELOG.md", help="Path to CHANGELOG.md")
    parser.add_argument("--patches-list", default="patches-list.json", help="Path to patches-list.json")
    parser.add_argument("--notes-out", default="", help="Optional path to write GitHub release notes")
    parser.add_argument("--prerelease", action="store_true", help="Do not update stable/patches-bundle.json")
    parser.add_argument("--verify-only", action="store_true", help="Only verify the .mpp bundle")
    args = parser.parse_args()

    version = args.version.strip().lstrip("v")
    mpp_path = Path(args.mpp)

    verify_mpp(mpp_path, version)
    if args.verify_only:
        return 0

    notes, description = extract_changelog_section(Path(args.changelog), version)

    # Morphe Manager parses created_at without a trailing Z timezone suffix.
    created_at = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")

    write_bundle_json(
        Path("patches-bundle.json"),
        args.repo,
        version,
        mpp_path.name,
        description,
        created_at,
    )
    if not args.prerelease:
        write_bundle_json(
            Path("stable/patches-bundle.json"),
            args.repo,
            version,
            mpp_path.name,
            description,
            created_at,
        )

    patches_list_path = Path(args.patches_list)
    if patches_list_path.is_file():
        data = json.loads(patches_list_path.read_text(encoding="utf-8"))
        if data.get("version") != version:
            data["version"] = version
            patches_list_path.write_text(
                json.dumps(data, indent=2, ensure_ascii=False) + "\n",
                encoding="utf-8",
            )
            print(f"Synced version in {patches_list_path} -> {version}")

    if args.notes_out:
        Path(args.notes_out).write_text(notes + "\n", encoding="utf-8")
        print(f"Wrote release notes to {args.notes_out}")

    return 0


if __name__ == "__main__":
    sys.exit(main())
