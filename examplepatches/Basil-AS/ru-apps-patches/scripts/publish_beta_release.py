#!/usr/bin/env python3
"""Publish the tested beta artifact; never publish APKs or mark a release latest."""

import argparse
import base64
import hashlib
import json
import os
import re
import subprocess
import tempfile
from pathlib import Path

from prepare_beta_release import BETA_VERSION


ARCHIVE_MARKER = "<!-- beta-stability-notice -->"
ARCHIVE_NOTICE = (
    ARCHIVE_MARKER + "\n"
    "> **Historical / unverified.** This release is retained for reproducibility. "
    "It is not a recommendation of stable APK behaviour. Current work is beta-only; "
    "see [beta status](https://github.com/Basil-AS/ru-apps-patches/blob/main/docs/ru/beta-status.md) "
    "and enable Pre-release patches in Morphe for the current channel.\n\n"
)


def gh(*args: str, payload: dict | None = None) -> str:
    command = ["gh", *args]
    result = subprocess.run(
        command + (["--input", "-"] if payload is not None else []),
        input=json.dumps(payload) if payload is not None else None,
        text=True, capture_output=True, check=True,
    )
    return result.stdout


def api(path: str, payload: dict | None = None, method: str | None = None) -> dict:
    args = ["api", path]
    if method:
        args += ["--method", method]
    return json.loads(gh(*args, payload=payload))


def tag_commit(repository: str, tag: str) -> str | None:
    try:
        obj = api(f"repos/{repository}/git/ref/tags/{tag}")["object"]
    except subprocess.CalledProcessError as exc:
        if "HTTP 404" in (exc.stderr or ""):
            return None
        raise
    # Annotated tags can point at another tag. Reject non-commit or excessive chains.
    for _ in range(10):
        if obj["type"] == "commit":
            return obj["sha"]
        if obj["type"] != "tag":
            break
        obj = api(f"repos/{repository}/git/tags/{obj['sha']}")["object"]
    raise ValueError("Release tag does not resolve to a commit")


def ensure_source_tag(repository: str, tag: str, source_sha: str) -> None:
    commit = tag_commit(repository, tag)
    if commit is None:
        api(f"repos/{repository}/git/refs", {"ref": f"refs/tags/{tag}", "sha": source_sha}, method="POST")
        commit = tag_commit(repository, tag)
    if commit != source_sha:
        raise ValueError("Release tag does not point to the tested source commit; bump the beta version")


def checked_assets(directory: Path, source_sha: str) -> tuple[dict, list[Path]]:
    metadata = json.loads((directory / "patches-bundle.json").read_text())
    version = metadata.get("version", "")
    if not BETA_VERSION.fullmatch(version) or metadata.get("prerelease") is not True:
        raise ValueError("Refusing a non-beta release")
    if metadata.get("source_commit") != source_sha:
        raise ValueError("Artifact does not belong to this tested source commit")
    expected = {f"patches-{version}.mpp", "patches-list.json", "patches-bundle.json", "beta-status.md", "SHA256SUMS"}
    actual = {file.name for file in directory.iterdir()}
    if actual != expected:
        raise ValueError("Public artifact allowlist mismatch; APKs and unrelated files cannot be published")
    checksums = {}
    for line in (directory / "SHA256SUMS").read_text().splitlines():
        digest, name = line.split("  ", 1)
        if name not in expected - {"SHA256SUMS"} or name in checksums:
            raise ValueError("Unexpected checksum entry")
        if not re.fullmatch(r"[0-9a-f]{64}", digest):
            raise ValueError("Invalid checksum")
        checksums[name] = digest
    if set(checksums) != expected - {"SHA256SUMS"}:
        raise ValueError("Missing checksum entry")
    for name, digest in checksums.items():
        if hashlib.sha256((directory / name).read_bytes()).hexdigest() != digest:
            raise ValueError(f"Checksum mismatch: {name}")
    if metadata["sha256"] != checksums[f"patches-{version}.mpp"]:
        raise ValueError("Bundle checksum disagrees with feed")
    return metadata, [directory / name for name in sorted(expected)]


def update_feed(repository: str, branch: str, metadata: dict) -> None:
    path = f"repos/{repository}/contents/patches-bundle.json"
    current = api(f"{path}?ref={branch}")
    content = json.dumps(metadata, ensure_ascii=False, indent=2) + "\n"
    if base64.b64decode(current["content"]).decode() == content:
        return
    api(path, {
        "message": f"chore: publish {metadata['version']} beta feed [skip ci]",
        "branch": branch,
        "sha": current["sha"],
        "content": base64.b64encode(content.encode()).decode(),
    }, method="PUT")


def publish(directory: Path) -> None:
    repository = os.environ["GITHUB_REPOSITORY"]
    source_sha = os.environ["SOURCE_SHA"]
    if os.environ.get("GITHUB_REF") != "refs/heads/beta" or not re.fullmatch(r"[0-9a-f]{40}", source_sha):
        raise ValueError("Publishing is restricted to the tested beta branch commit")
    metadata, assets = checked_assets(directory, source_sha)
    tag = "v" + metadata["version"]
    ensure_source_tag(repository, tag, source_sha)
    releases = json.loads(gh("release", "list", "--repo", repository, "--limit", "100", "--json", "tagName"))
    exists = any(release["tagName"] == tag for release in releases)
    with tempfile.TemporaryDirectory() as temp:
        temp_path = Path(temp)
        notes = temp_path / "release-notes.md"
        notes.write_text(
            f"# {tag} — beta\n\n"
            "Experimental patch bundle. Stable app operation is not established by compilation, "
            "patch application or APK signing. Runtime results are recorded per app below.\n\n"
            "Only patch code, metadata and checksums are published. Original and patched APKs are private.\n\n"
            "In Morphe Sources, enable **Pre-release patches** for this source and refresh it. "
            "The `dev` and `beta` JSON feeds are updated only after this prerelease is published.\n\n"
            f"Source commit: `{source_sha}`. Patcher: `{metadata.get('patcher_version')}`.\n\n"
            + (directory / "beta-status.md").read_text()
        )
        if exists:
            release = json.loads(gh("release", "view", tag, "--repo", repository,
                                    "--json", "isDraft,isPrerelease,assets"))
            if not release["isPrerelease"]:
                raise ValueError("Existing release belongs to the stable channel; bump the beta version")
            if release["isDraft"]:
                gh("release", "upload", tag, *map(str, assets), "--repo", repository, "--clobber")
            else:
                # A full workflow retry can rebuild different ZIP timestamps. Preserve
                # the already published bytes for this exact tag/source, and verify
                # their public manifest before retrying only the feed updates.
                expected_names = {asset.name for asset in assets}
                if {asset["name"] for asset in release["assets"]} != expected_names:
                    raise ValueError("Published release assets do not match the public allowlist")
                published = temp_path / "published"
                published.mkdir()
                patterns = [value for name in sorted(expected_names) for value in ("--pattern", name)]
                gh("release", "download", tag, "--repo", repository, *patterns, "--dir", str(published))
                metadata, _ = checked_assets(published, source_sha)
                if metadata["version"] != tag.removeprefix("v"):
                    raise ValueError("Published metadata version does not match the release tag")
        else:
            gh("release", "create", tag, *map(str, assets), "--repo", repository,
               "--verify-tag", "--target", source_sha, "--title", f"{tag} (beta)", "--notes-file", str(notes),
               "--draft", "--prerelease", "--latest=false")
        gh("release", "edit", tag, "--repo", repository, "--draft=false", "--prerelease", "--latest=false")
    for branch in ("dev", "beta"):
        update_feed(repository, branch, metadata)
    # Preserve the old release and its assets, adding only one factual status notice.
    old = api(f"repos/{repository}/releases/tags/v1.4.0")
    body = old.get("body") or ""
    if ARCHIVE_MARKER not in body:
        api(f"repos/{repository}/releases/{old['id']}", {"body": ARCHIVE_NOTICE + body}, method="PATCH")
    print(f"Published {tag} as a prerelease; updated dev/beta feeds; no APK assets published")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--artifacts", type=Path, required=True)
    publish(parser.parse_args().artifacts)


if __name__ == "__main__":
    main()
