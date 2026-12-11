"""Upload and verify every asset first; create the release, which exposes them, last."""
import hashlib
import json
import os
from pathlib import Path
import gitlab_api
from upstream import published_waze_releases, release_plan


def main():
    root = Path("dist/nightly")
    info = json.loads((root / "build-info.json").read_text())
    tag = os.environ["RELEASE_TAG"]
    if tag != info["tag"]:
        raise ValueError("Release tag does not match validated input")
    if info.get("publish") is not True:
        print("Build is artifacts only; publishing was not requested by the upstream check.")
        return
    plan = release_plan(info, published_waze_releases())
    if not plan["publish"]:
        print(plan["reason"])
        return
    required = [f"waze-{info['version']}-original-arm64{info['extension']}",
                f"waze-{info['version']}-patched-arm64.apk",
                f"waze-theme-selector-{info['bundle_version']}.mpp",
                "SHA256SUMS.txt", "build-info.json", "patch-report.json", "native-profile.json"]
    for name in required:
        if not (root / name).is_file():
            raise ValueError(f"Missing release asset: {name}")
    notes = Path("build/release-notes.md")
    notes.write_text(f"""Waze {info['version']} ({info['version_code']}), ARM64.

Assets: untouched original {info['extension']} package, signed pre-patched APK,
and Morphe bundle {info['bundle_version']} with eight independent options:
selectable themes, selectable report icon packs, detailed report icon sizing,
local rank badge selector, driver moods, Android Auto setup, adjustable police alert distance, and speed camera sound below the speed limit.

{info.get('changes', '')}

All eight patches applied; bundle structure, signing, version metadata and
16 KiB ZIP alignment were checked. Automated builds are not device-runtime tested.
Inspect build-info.json, patch-report.json and SHA256SUMS.txt for the exact inputs.

The original split package needs a split-package installer or Morphe.
The patched APK uses this repository's persistent signing key; an existing
installation signed by another key cannot be updated with it.

Original source: {info['variant_url']}
Source commit: {info['source_commit']}
""")
    # GitLab has no draft releases. Assets go to the package registry first and
    # are verified there; creating the release is the single step that exposes
    # them. A retry after an interrupted upload simply uploads again.
    if gitlab_api.release(tag) is not None:
        raise ValueError(f"Release {tag} already exists but the history check did not see it")
    stored = gitlab_api.package_files(gitlab_api.RELEASE_PACKAGE, tag)
    links = []
    for name in required:
        path = root / name
        with path.open("rb") as source:
            digest = hashlib.file_digest(source, "sha256").hexdigest()
        if stored.get(name, {}).get("sha256") == digest:
            print(f"Already uploaded: {name}", flush=True)
        else:
            print(f"Uploading {name} ({path.stat().st_size:,} bytes)", flush=True)
            if gitlab_api.upload(gitlab_api.RELEASE_PACKAGE, tag, path) != digest:
                raise ValueError(f"Package registry checksum mismatch: {name}")
        links.append({"name": name, "url": gitlab_api.package_url(gitlab_api.RELEASE_PACKAGE, tag, name, public=True),
                      "direct_asset_path": "/" + name,
                      "link_type": "package" if name.endswith((".apk", ".apkm", ".mpp")) else "other"})
    gitlab_api.create_release(tag, info["source_commit"], f"Waze {info['version']} - Morphe patches",
                              notes.read_text(), links)
    print(f"Published release {tag}")

if __name__ == "__main__":
    main()
