#!/usr/bin/env python3
"""Validate the built beta bundle and stage only public patch artifacts."""

import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import zipfile
from datetime import datetime, timezone
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
BETA_VERSION = re.compile(r"^\d+\.\d+\.\d+-beta\.[1-9]\d*$")


def bundle_manifest(path: Path) -> dict[str, str]:
    with zipfile.ZipFile(path) as archive:
        if archive.testzip() is not None:
            raise ValueError("Patch bundle ZIP integrity check failed")
        if "classes.dex" not in archive.namelist():
            raise ValueError("Patch bundle has no Android DEX")
        raw = archive.read("META-INF/MANIFEST.MF")
    # JAR manifests fold at byte boundaries, including inside a UTF-8 character.
    # Join continuation bytes before decoding the header values.
    unfolded = re.sub(rb"(?:\r\n|\n|\r) ", b"", raw).decode("utf-8")
    return dict(line.split(": ", 1) for line in unfolded.splitlines() if ": " in line)


def validate_bundle(path: Path, version: str, patch_list: dict) -> dict[str, str]:
    if not BETA_VERSION.fullmatch(version):
        raise ValueError("Only explicit X.Y.Z-beta.N versions may be published")
    manifest = bundle_manifest(path)
    if manifest.get("Version") != version or patch_list.get("version") != version:
        raise ValueError("Gradle, bundle and patch-list versions must agree")
    patches = patch_list.get("patches")
    if not patches:
        raise ValueError("Patch list is empty")
    identities = [patch.get("id") for patch in patches]
    if not all(identities) or len(identities) != len(set(identities)):
        raise ValueError("Patch identities must be present and unique")
    return manifest


def source_timestamp(root: Path, source_sha: str) -> str:
    epoch = os.environ.get("SOURCE_DATE_EPOCH") or subprocess.check_output(
        ["git", "show", "-s", "--format=%ct", source_sha], cwd=root, text=True,
    ).strip()
    if not re.fullmatch(r"[0-9]+", epoch):
        raise ValueError("Invalid source commit timestamp")
    # Morphe ReleaseAsset uses LocalDateTime.parse and interprets that value as
    # UTC. Keep the source instant, but encode ISO_LOCAL_DATE_TIME without Z or
    # an offset; otherwise the prerelease manifest is rejected by the client.
    return datetime.fromtimestamp(int(epoch), timezone.utc).replace(tzinfo=None).isoformat(timespec="seconds")


def prepare(output: Path, root: Path = ROOT) -> dict:
    match = re.search(r"(?m)^version\s*=\s*(\S+)\s*$", (root / "gradle.properties").read_text())
    if match is None:
        raise ValueError("Missing Gradle version")
    version = match.group(1)
    bundle = root / "patches/build/libs" / f"patches-{version}.mpp"
    patch_list_path = root / "patches-list.json"
    patch_list = json.loads(patch_list_path.read_text())
    manifest = validate_bundle(bundle, version, patch_list)
    repository = os.environ.get("GITHUB_REPOSITORY", "Basil-AS/ru-apps-patches")
    source_sha = os.environ.get("SOURCE_SHA", "")
    if not re.fullmatch(r"[0-9a-f]{40}", source_sha):
        raise ValueError("SOURCE_SHA must identify the exact tested source commit")
    output.mkdir(parents=True, exist_ok=True)
    if any(output.iterdir()):
        raise ValueError("Output directory must be empty")
    digest = hashlib.sha256(bundle.read_bytes()).hexdigest()
    metadata = {
        "version": version,
        "created_at": source_timestamp(root, source_sha),
        "download_url": f"https://github.com/{repository}/releases/download/v{version}/{bundle.name}",
        "signature_download_url": "",
        "description": "BETA — experimental patch bundle. APK installation, startup and application behaviour require separate per-app verification. See the beta status report; no blanket stability claim.",
        "prerelease": True,
        "channel": "beta",
        "sha256": digest,
        "source_commit": source_sha,
        "patcher_version": manifest.get("Patcher-Version"),
        "page_url": f"https://github.com/{repository}/releases/tag/v{version}",
    }
    shutil.copyfile(bundle, output / bundle.name)
    shutil.copyfile(patch_list_path, output / "patches-list.json")
    shutil.copyfile(root / "docs/ru/beta-status.md", output / "beta-status.md")
    (output / "patches-bundle.json").write_text(json.dumps(metadata, ensure_ascii=False, indent=2) + "\n")
    names = sorted(file.name for file in output.iterdir())
    (output / "SHA256SUMS").write_text("".join(
        f"{hashlib.sha256((output / name).read_bytes()).hexdigest()}  {name}\n" for name in names
    ))
    print(f"Prepared {version}: {len(patch_list['patches'])} patch definitions; runtime status is recorded separately")
    return metadata


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    prepare(args.output)


if __name__ == "__main__":
    main()
