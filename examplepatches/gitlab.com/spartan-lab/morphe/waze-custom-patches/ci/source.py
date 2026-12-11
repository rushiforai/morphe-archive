"""Publish Morphe source metadata only for a complete, verified GitLab release."""
import hashlib
import io
import json
import os
import re
import zipfile
from datetime import datetime, timezone
from urllib.error import HTTPError

import gitlab_api

OPTIONS = {"Selectable map themes", "Detailed report icons at normal sizes",
           "Rank badge selector", "Unlock driver moods", "Android Auto setup", "Selectable report icon packs", "Android Auto police alert distance", "Speed camera sound below speed limit"}
REQUIRED = {"build-info.json", "patch-report.json", "SHA256SUMS.txt"}
MIRROR_FILE = "patches-bundle-gitlab-com.json"


def version_tuple(value):
    if not re.fullmatch(r"\d+\.\d+\.\d+", value):
        raise ValueError("Expected a numeric bundle version")
    return tuple(map(int, value.split(".")))


def make_manifest(release, files):
    if release["draft"] or release["prerelease"]:
        raise ValueError("Source must point to a published stable release")
    assets = {asset["name"]: asset for asset in release["assets"]}
    if not REQUIRED <= assets.keys() or not REQUIRED <= files.keys():
        raise ValueError("Release metadata is incomplete")
    checksums = {}
    for line in files["SHA256SUMS.txt"].decode().splitlines():
        digest, name = line.split("  ", 1)
        if not re.fullmatch(r"[a-f0-9]{64}", digest) or name in checksums:
            raise ValueError("Invalid release checksums")
        checksums[name] = digest
    for name, digest in checksums.items():
        asset = assets.get(name)
        if not asset or asset["state"] != "uploaded" or asset.get("digest") != "sha256:" + digest:
            raise ValueError(f"Missing or corrupted release asset: {name}")
        if name in files and hashlib.sha256(files[name]).hexdigest() != digest:
            raise ValueError(f"Downloaded asset checksum mismatch: {name}")
    if not {"build-info.json", "patch-report.json"} <= checksums.keys():
        raise ValueError("Release metadata is not covered by checksums")
    info = json.loads(files["build-info.json"])
    report = json.loads(files["patch-report.json"])
    version_tuple(info["bundle_version"])
    if (info["tag"] != release["tag_name"] or report.get("packageName") != "com.waze"
            or report.get("packageVersion") != info["version"] or report.get("failedPatches")
            or {p["name"] for p in report.get("appliedPatches", [])} != OPTIONS
            or not report.get("patchingSteps")
            or any(not step["success"] for step in report["patchingSteps"])):
        raise ValueError("Release does not contain all eight successful Waze patches")
    bundle = f"waze-theme-selector-{info['bundle_version']}.mpp"
    required = {bundle, f"waze-{info['version']}-original-arm64{info['extension']}",
                f"waze-{info['version']}-patched-arm64.apk"}
    if not required <= checksums.keys() or bundle not in files:
        raise ValueError("Release is missing a required download")
    with zipfile.ZipFile(io.BytesIO(files[bundle])) as archive:
        manifest = archive.read("META-INF/MANIFEST.MF").decode().replace("\r\n ", "")
        if not re.search(r"^Version: " + re.escape(info["bundle_version"]) + r"\s*$", manifest, re.MULTILINE):
            raise ValueError("Bundle manifest version differs from source version")
        for path in ["classes.dex", "extensions/theme-selector.dex", "extensions/badge-selector.dex", "extensions/aa-installer.dex", "extensions/icon-pack.dex", "extensions/alert-distance.dex", "extensions/camera-sound.dex"]:
            if not archive.read(path).startswith(b"dex\n"):
                raise ValueError(f"Bundle is missing Android DEX: {path}")
    # Morphe's third-party source DTO expects a UTC LocalDateTime without a zone suffix.
    timestamp = datetime.fromisoformat(release["published_at"].replace("Z", "+00:00"))
    created_at = timestamp.astimezone(timezone.utc).replace(tzinfo=None).isoformat(timespec="seconds")
    return {
        "version": info["bundle_version"],
        "created_at": created_at,
        "download_url": assets[bundle]["browser_download_url"],
        "page_url": release["html_url"],
        "description": (f"Waze {info['version']} (ARM64). Eight independent options: selectable map themes; selectable report icon packs; detailed report icons at normal sizes; local rank badge selector; unlock driver moods; Android Auto setup; adjustable Android Auto police alert distance; speed camera sound below the speed limit. " + info.get("changes", "")).strip(),
    }


def mirror_manifest(manifest, mirror_release, bundle_name, digest):
    """The same source entry, downloading from the gitlab.com mirror's own copy of the bundle."""
    if mirror_release is None or mirror_release["draft"]:
        raise ValueError("The release is not on the gitlab.com mirror yet")
    asset = next((a for a in mirror_release["assets"] if a["name"] == bundle_name), None)
    if asset is None or asset["state"] != "uploaded" or asset["digest"] != digest:
        raise ValueError("The gitlab.com mirror is missing the verified Morphe bundle")
    return {**manifest, "download_url": asset["browser_download_url"], "page_url": mirror_release["html_url"]}


def next_changelog(current, manifest):
    marker = f"## [{manifest['version']}]"
    if marker in current:
        return current
    entry = f"{marker}({manifest['page_url']}) ({manifest['created_at'][:10]})\n\n{manifest['description']}\n\n"
    return ("# Changelog\n\n" + entry + current.removeprefix("# Changelog").lstrip()).rstrip() + "\n"


def main():
    tag = os.environ["RELEASE_TAG"]
    branch = os.environ.get("CI_DEFAULT_BRANCH", "main")
    if not re.fullmatch(r"waze-[0-9.]+-[0-9]+(?:-patches-[0-9]+\.[0-9]+)?", tag):
        raise ValueError("Invalid release tag")
    release = gitlab_api.release(tag)
    if release is None:
        raise ValueError(f"Release {tag} does not exist")
    bundle_assets = [a for a in release["assets"] if a["name"].endswith(".mpp")]
    if len(bundle_assets) != 1:
        raise ValueError("Expected exactly one released Morphe bundle")
    names = REQUIRED | {bundle_assets[0]["name"]}
    files = {a["name"]: gitlab_api.download(a) for a in release["assets"] if a["name"] in names}
    manifest = make_manifest(release, files)
    content = json.dumps(manifest, indent=2, ensure_ascii=False) + "\n"
    # gitlab.com receives this repository through the push mirror, so it cannot
    # have its own patches-bundle.json. It gets a second file instead.
    mirrored = mirror_manifest(manifest, gitlab_api.mirror().release(tag), bundle_assets[0]["name"],
                               bundle_assets[0]["digest"])
    mirror_content = json.dumps(mirrored, indent=2, ensure_ascii=False) + "\n"
    for attempt in range(3):
        existing, existing_commit = gitlab_api.file_at(branch, "patches-bundle.json")
        if existing and version_tuple(json.loads(existing)["version"]) > version_tuple(manifest["version"]):
            print("Keeping the newer source bundle already published on " + branch)
            return
        existing_mirror, mirror_commit = gitlab_api.file_at(branch, MIRROR_FILE)
        changelog, changelog_commit = gitlab_api.file_at(branch, "CHANGELOG.md")
        updated_changelog = next_changelog(changelog, manifest)
        if existing == content and existing_mirror == mirror_content and changelog == updated_changelog:
            print("Morphe source metadata is already current")
            return
        try:
            result = gitlab_api.commit(branch, f"Update Morphe source to {manifest['version']}", {
                "patches-bundle.json": (content, existing_commit),
                MIRROR_FILE: (mirror_content, mirror_commit),
                "CHANGELOG.md": (updated_changelog, changelog_commit),
            })
            print(f"Published Morphe source {manifest['version']} at {result['id']}")
            return
        except HTTPError as error:
            # 400 with "has been modified" means main moved under us: re-read and retry.
            if attempt == 2 or error.code not in {400, 409}:
                raise
            print(f"Branch moved while committing ({error.code}); retrying", flush=True)
    raise RuntimeError("Could not publish source metadata")

if __name__ == "__main__":
    main()
