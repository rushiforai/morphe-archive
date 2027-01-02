#!/usr/bin/env python3
"""Freeze the staged release MPP before upload and verify the published bytes."""
from __future__ import annotations

from contextlib import ExitStack
import hashlib
import json
import os
import re
import sys
import tempfile
from pathlib import Path
from zipfile import BadZipFile, ZipFile
from verify_android_mpp import validate_manager_dex, validate_manifest_version

ROOT = Path(__file__).resolve().parents[2]
REQUIRED = (
    "classes.dex",
    "META-INF/MANIFEST.MF",
    "nicoid/helpers.mpe",
    "nicoid/method-delta.dex",
    "nicoid/resources.zip",
    "nicoid/input-hashes.txt",
)
V212_MARKERS = (
    b"PlaylistBackup213",
    b"AppResume253",
    b"ResumeModes272",
    b"Media3Diagnostics276",
    b"AmbientCard217",
    b"NativeMylistMove215",
    b"TabFolderNav214",
)
V211_MARKERS = (
    b"NativeMylistMove215",
    b"TabFolderNav214",
    b"AmbientCard217",
    b"MoveConfirm212",
    b"BulkMove211",
)


def require(condition: bool, message: str) -> None:
    if not condition:
        raise ValueError(message)


def sha256(blob: bytes) -> str:
    return hashlib.sha256(blob).hexdigest()


def file_identity(st):
    return st.st_dev, st.st_ino, st.st_size, st.st_mtime_ns, st.st_ctime_ns


def inspect(bundle: Path, version: str, baseline: Path | None = None) -> dict:
    require(bool(re.fullmatch(r"\d+\.\d+\.\d+", version)), "Invalid stable release version")
    require(bundle.is_file(), f"Missing MPP: {bundle}")
    require(bundle.stat().st_size > 0, f"Empty MPP: {bundle}")
    try:
        # Bind the pinned hash and ZIP inspection to the same descriptor and reject
        # replacement or in-place modification. Record/check still run independently.
        with ExitStack() as stack:
            source = stack.enter_context(bundle.open("rb"))
            ident = file_identity(os.fstat(source.fileno()))
            digest = hashlib.sha256()
            for chunk in iter(lambda: source.read(1 << 20), b""):
                digest.update(chunk)
            bundle_sha = digest.hexdigest()
            archive = stack.enter_context(ZipFile(source))
            require(archive.testzip() is None, "Corrupt release MPP ZIP")
            missing = set(REQUIRED) - set(archive.namelist())
            require(not missing, f"Missing MPP entries: {sorted(missing)}")
            if version == "2.7.2":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 156,
                        "Unexpected v2.7.2 package members")
                require(bundle_sha == "b617940948c72e23ea14cc536ff1400ea914a8967e928397958d550eac236c90",
                        "Unreviewed v2.7.2 MPP")
            if version == "2.7.1":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 156,
                        "Unexpected v2.7.1 package members")
                require(bundle_sha == "df5e2433dc3e728d468d175ea678f2e1c9dfb9b92b659f62b4be15f6f70b6b10",
                        "Unreviewed v2.7.1 MPP")
            if version == "2.7.0":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 156,
                        "Unexpected v2.7.0 package members")
                require(bundle_sha == "50c7e03741af8ee0f913411c3b568aa4e8e040c969a681be8ca60a278a9410e7",
                        "Unreviewed v2.7.0 MPP")
            if version == "2.6.7":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 154,
                        "Unexpected v2.6.7 package members")
                require(bundle_sha == "8820177e66efe47005b78d8608646360c12386774b1dfd444fe4769b6517347f",
                        "Unreviewed v2.6.7 MPP")
            if version == "2.6.6":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 154,
                        "Unexpected v2.6.6 package members")
                require(bundle_sha == "e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063",
                        "Unreviewed v2.6.6 MPP")
            if version == "2.6.5":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 154,
                        "Unexpected v2.6.5 package members")
                require(bundle_sha == "bf34b496fe0f1ec6c98193ee6c1981686404df3b32a404c0b1c19502d7263233",
                        "Unreviewed v2.6.5 MPP")
            if version == "2.6.4":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 140,
                        "Unexpected v2.6.4 package members")
                require(bundle_sha == "d4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9",
                        "Unreviewed v2.6.4 MPP")
            if version == "2.6.3":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 140,
                        "Unexpected v2.6.3 package members")
                require(bundle_sha == "1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69",
                        "Unreviewed v2.6.3 MPP")
            if version == "2.6.2":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 99,
                        "Unexpected v2.6.2 package members")
                require(bundle_sha == "18094909059a124aa9300ac52cf8079b94f8024337b7fbb8c1b59f5f7baa5cfd",
                        "Unreviewed v2.6.2 MPP")
            if version == "2.6.1":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 99,
                        "Unexpected v2.6.1 package members")
                require(bundle_sha == "dc93be4ee4562886a41cc256eb482ece869b0099dbae184781d5788555f2adfd",
                        "Unreviewed v2.6.1 MPP")
            if version == "2.6.0":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 97,
                        "Unexpected v2.6.0 package members")
                require(bundle_sha == "69438668d5633b4468a18611fc350dbea679ccd4fc4c2e2b8a94824a5085b955",
                        "Unreviewed v2.6.0 MPP")
            if version == "2.5.6":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 87,
                        "Unexpected v2.5.6 package members")
                require(bundle_sha == "e3dba2b36b6f605aaefaa5971e0325d13ec4fc16fd719f90ff220e3b46fa21b4",
                        "Unreviewed v2.5.6 MPP")
            if version == "2.5.5":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 87,
                        "Unexpected v2.5.5 package members")
                require(bundle_sha == "5fc3770191cb39c9bd80e9753b17a0ca8bae1b47423a4426b9cd2d3b4b782ee0",
                        "Unreviewed v2.5.5 MPP")
            if version == "2.5.3":
                require(bundle_sha == "2e962476d5cb0c377afd347041eff70e242aa3eb1e1f5dd49ec98441b86e622b",
                        "Unreviewed v2.5.3 MPP")
            if version == "2.5.2":
                require(bundle_sha == "8ed0e2a936d4af5c49b9ded6db9eb1c27f396f6fb65f51b4a94a84064b8fb611",
                        "Unreviewed v2.5.2 MPP")
            if version == "2.4.5":
                require(bundle_sha == "de797b43c5bf5d5b15a71e4df3bdf11577925e194bc4f68556d44a4edb3cf37d", "Unreviewed v2.4.5 MPP")
            if version == "2.4.4":
                require(bundle_sha == "3121ad26ca06d3f5fbda57ea68595a79b87ff5a461f71814089185ef131d8e42", "Unreviewed v2.4.4 MPP")
            manager_dex = archive.read("classes.dex")
            validate_manager_dex(manager_dex)
            manifest = archive.read("META-INF/MANIFEST.MF")
            validate_manifest_version(manifest, version)
            helpers = archive.read("nicoid/helpers.mpe")
            native = archive.read("nicoid/method-delta.dex")
            require(helpers.startswith(b"dex\n"), "Invalid helper DEX signature")
            require(native.startswith(b"dex\n"), "Invalid native DEX signature")
            if version == "2.4.0":
                from verify_runtime_inventory import verify_bundle
                require(len(archive.namelist()) == len(set(archive.namelist())) == 87, "Unexpected v2.4.0 package members")
                require(manifest.count(b"Version: 2.4.0\r\n") == 1, "Wrong stable manifest")
                require(b"2.4.0-rc.1" not in helpers and b"v2.4.0 @chikuwadon" in helpers, "Wrong helper version")
                require(int.from_bytes(helpers[96:100], "little") == 8909, "Wrong helper inventory")
                verify_bundle(archive, version)
                require("META-INF/nicoid-cast/NOTICE.txt" in archive.namelist(), "Missing Cast notices")
            if version == "2.3.2":
                require(len(archive.namelist()) == len(set(archive.namelist())) == 87, "Unexpected v2.3.2 package members")
                require(manifest.count(b"Version: 2.3.2\r\n") == 1, "Wrong v2.3.2 manifest")
                require(b"2.3.2-dev.8" not in helpers and b"v2.3.2 @chikuwadon" in helpers, "Development version or missing stable version")
                require(int.from_bytes(helpers[96:100], "little") == 8908, "Unexpected helper class inventory")
                for name, expected in {
                    "classes.dex": "eedffd6a1c062cd7c59c1161b15a0d7c2e52bf631a121a3a78345ab46621435d",
                    "nicoid/method-delta.dex": "a558c05a93c67fbfcbd626465327253d412573cb6196f5ef5f522d91fc9a5ec4",
                    "nicoid/resources.zip": "fa0105bcb7534cddec40913b0b0e0b5b463b094eef17dc8342b1afc318f83138",
                    "nicoid/cast-sdk.zip": "8bd21cfbcea1a38d2117e0306d818e9e92071d64ce805352c1e7c5240c2d35f5",
                }.items():
                    require(sha256(archive.read(name)) == expected, "Unreviewed v2.3.2 member: " + name)
                require("META-INF/nicoid-cast/NOTICE.txt" in archive.namelist(), "Cast notices missing")
            if version == "2.3.1":
                require(bundle_sha == "003c3694a9862c60bf214d91fdd952691185f8f90abf8f8b29f7fc8bc137cad8", "Unreviewed v2.3.1 MPP")
                require(len(archive.namelist()) == len(set(archive.namelist())) == 87, "Unexpected v2.3.1 package members")
                require(manifest.count(b"Version: 2.3.1\r\n") == 1, "Wrong v2.3.1 manifest")
                require("nicoid/cast-sdk.zip" in archive.namelist() and "META-INF/nicoid-cast/NOTICE.txt" in archive.namelist(), "Cast SDK or notices missing")
            if version == "2.3.0":
                require(bundle_sha == "06cfb2479e19e27fa4621fa5a0aa4ca0fbd7a14fedfcaaf35282f79a4cabc662", "Unreviewed v2.3.0 MPP")
                require(len(archive.namelist()) == len(set(archive.namelist())) == 87, "Unexpected v2.3.0 package members")
                require("nicoid/cast-sdk.zip" in archive.namelist() and "META-INF/nicoid-cast/NOTICE.txt" in archive.namelist(), "Cast SDK or notices missing")
            if version == "2.2.0":
                # Reviewed notice-only package. The source/license/release gates are separate.
                require(bundle_sha ==
                        "caa29ae2e567f9799b597b0eb144245421ebca374cb951ff1567ac06726a20f9",
                        "Unreviewed v2.2.0 MPP; exact notice-review candidate required")
                require(len(archive.namelist()) == len(set(archive.namelist())) == 51,
                        "Unexpected v2.2.0 archive members")
                require("META-INF/java-lame-3.98.4-LGPL-3.0.txt" in archive.namelist(),
                        "Missing Java LAME license")
            if version == "2.1.9":
                require(manifest.count(b"Version: 2.1.9\r\n") == 1, "Wrong stable manifest")
                require(len(archive.namelist()) == len(set(archive.namelist())), "Duplicate MPP entry")
                extension = archive.read("extensions/extension.mpe")
                require(extension.startswith(b"dex\n"), "Invalid extension DEX")
                for data in (helpers, extension, native):
                    require(b"2.1.9-dev.7" not in data, "Development version remains")
                require(b"2.1.9" in helpers and b"v2.1.9 @chikuwadon" in helpers, "Stable helper version missing")
                require(b"v2.1.9 @chikuwadon" in extension, "Stable extension version missing")
                for marker in (b"TemporaryCache221", b"PlaylistSort219", b"TabFrame220",
                               b"CommentPresentation", b"PatchVersion237"):
                    require(marker in helpers, f"Missing reviewed v2.1.9 helper: {marker!r}")
                require(b"TemporaryCache221" in native and b"PlaylistSort219" in native, "Reviewed native changes missing")
                layout = json.loads((ROOT / "porting/revisions/v2.1.9-dev.7/approved-layout.json").read_text())
                entries = {x["name"]: x for x in layout["members"]}
                require(set(archive.namelist()) == set(entries), "Unexpected v2.1.9 package layout")
                for name, entry in entries.items():
                    # The three runtime DEX files are verified by normalized class hashes during staging;
                    # the immutable upload lock below freezes their exact rebuilt bytes.
                    if name not in ("nicoid/helpers.mpe", "extensions/extension.mpe", "nicoid/method-delta.dex", "META-INF/MANIFEST.MF"):
                        require(sha256(archive.read(name)) == entry["sha256"], "Reviewed package member changed: " + name)
                approved_manifest = (ROOT / "porting/revisions/v2.1.9-dev.7/approved-manifest.txt").read_bytes()
                require(manifest == approved_manifest.replace(b"Version: 2.1.9-dev.7\r\n", b"Version: 2.1.9\r\n"), "Unreviewed manifest")
            if version == "2.1.8":
                require(b"2.1.8" in helpers, "v2.1.8 runtime version missing")
                require(b"2.1.8-dev.2" not in helpers, "Development version leaked into stable helpers")
                require(b"v2.1.8 @chikuwadon" in helpers, "Shorts helper version not promoted")
                require(b"v2.1.7 @chikuwadon" not in helpers, "Previous version remains in helpers")
                extension = archive.read("extensions/extension.mpe")
                require(extension.startswith(b"dex\n"), "Invalid extension DEX")
                require(b"v2.1.8 @chikuwadon" in extension, "Extension version not promoted")
                require(b"v2.1.8-dev.2 @chikuwadon" not in extension, "Development extension metadata leaked")
                for marker in (
                    b"PausedCenter218", b"canUsePausedFrame", b"PlayerStart215",
                    b"LinkIntentPolicy217", b"NormalVideoInsets", b"FullscreenViewport209",
                    b"CommentPresentation", b"Media3Diagnostics276",
                ):
                    require(marker in helpers, f"Missing reviewed v2.1.8 helper: {marker!r}")
                require(b"v1.5.1" in helpers, "Verified scoped runtime version missing")
                require(b"tryWheelieCrush" in helpers and b"pickupStage" in helpers,
                        "Verified scoped runtime behavior missing")
                require(b"CommentPresentation" in native, "Native drawing pipeline lost")
                require(b"PausedCenter218" not in native, "Unexpected native playback changes")
            if version == "2.1.7":
                require(b"2.1.7" in helpers, "v2.1.7 runtime version missing")
                require(b"2.1.7-dev.2" not in helpers, "Development version leaked into released helper")
                require(b"2.1.7-dev.3" not in helpers, "Validated dev.3 version leaked into release")
                require(b"2.1.7-dev.1" not in helpers, "Previous development version leaked")
                require(b"v2.1.7 @chikuwadon" in helpers, "Shorts has wrong public version")
                require(b"v2.1.6 @chikuwadon" not in helpers, "Previous Shorts version remains")
                extension = archive.read("extensions/extension.mpe")
                require(extension.startswith(b"dex\n"), "Invalid extension DEX")
                require(b"v2.1.7 @chikuwadon" in extension, "Extension shows wrong version")
                require(b"v2.1.7-dev.2 @chikuwadon" not in extension, "Development extension version remains")
                require(b"v2.1.7-dev.3 @chikuwadon" not in extension, "Development extension version remains")
                for marker in (
                    b"LinkIntentPolicy217", b"CommentPresentation", b"PopupSwitch216",
                    b"ScreenOffAudio216", b"LayoutRepair216", b"SettingsDisplay216",
                    b"Media3Diagnostics276", b"NormalVideoInsets", b"FullscreenViewport209",
                ):
                    require(marker in helpers, f"Missing reviewed v2.1.7 helper: {marker!r}")
                require(b"CommentPresentation" in native, "Native drawing pipeline lost")
                require(b"LinkIntentPolicy217" not in native, "Unexpected native playback change")
                previous = baseline or ROOT / "patches/src/main/resources/nicoid/helpers.mpe"
                if previous.is_file() and b"2.1.7" not in previous.read_bytes():
                    require(sha256(helpers) != sha256(previous.read_bytes()),
                            "Staging output was replaced with published baseline")
            if version == "2.1.6":
                require(b"2.1.6" in helpers, "v2.1.6 runtime version missing")
                require(b"2.1.6-dev.5" not in helpers, "Development helper version leaked into release")
                require(b"v2.1.6 @chikuwadon" in helpers, "Shorts displays wrong version")
                require(b"v2.1.5 @chikuwadon" not in helpers, "Obsolete Shorts version")
                extension = archive.read("extensions/extension.mpe")
                require(extension.startswith(b"dex\n"), "Invalid extension DEX")
                require(b"v2.1.6 @chikuwadon" in extension, "Extension displays wrong version")
                require(b"v2.1.6-dev.5 @chikuwadon" not in extension, "Development extension version leaked")
                for marker in (
                    b"CommentPresentation", b"PopupSwitch216", b"ScreenOffAudio216",
                    b"LayoutRepair216", b"SettingsDisplay216", b"Media3Diagnostics276",
                    b"CommentFrames",
                ):
                    require(marker in helpers, f"Missing reviewed v2.1.6 helper: {marker!r}")
                require(b"CommentPresentation" in native, "Native comment presentation hooks missing")
                original = baseline or ROOT / "patches/src/main/resources/nicoid/helpers.mpe"
                if original.is_file() and b"2.1.6" not in original.read_bytes():
                    require(sha256(helpers) != sha256(original.read_bytes()),
                            "Unstaged v2.1.6 helper payload")
            if version == "2.1.5":
                require(b"2.1.5" in helpers, "v2.1.5 runtime version missing")
                require(b"2.1.5-dev.17" not in helpers, "Development version leaked into stable MPP")
                require(b"v2.1.5 @chikuwadon" in helpers, "Shorts still shows older patch version")
                require(b"v2.1.4 @chikuwadon" not in helpers, "Obsolete Shorts version")
                extension = archive.read("extensions/extension.mpe")
                require(extension.startswith(b"dex\n"), "Invalid extension DEX")
                require(b"v2.1.5 @chikuwadon" in extension, "Extension still shows older patch version")
                require(b"v2.1.5-dev.17 @chikuwadon" not in extension, "Development extension version leaked")
                for marker in (
                    b"BulkVideoActions215", b"LocalePatch215", b"CommentFrames",
                    b"CommentFpsSummary211", b"ScrollingComments267",
                    b"ScrollingTimeline267", b"Media3Diagnostics276",
                    b"LocalPlaylists", b"VideoHttpSource",
                ):
                    require(marker in helpers, f"Missing reviewed v2.1.5 helper: {marker!r}")
                original = baseline or ROOT / "patches/src/main/resources/nicoid/helpers.mpe"
                if original.is_file() and b"2.1.5" not in original.read_bytes():
                    require(sha256(helpers) != sha256(original.read_bytes()),
                            "Unstaged v2.1.5 MPP used instead of approved payload")
            if version == "2.1.4":
                require(b"2.1.4" in helpers, "v2.1.4 runtime version missing")
                require(b"2.1.4-dev.3" not in helpers, "Development version leaked into stable MPP")
                require(b"v2.1.4 @chikuwadon" in helpers, "Shorts still displays an obsolete patch version")
                require(b"v2.1.3 @chikuwadon" not in helpers, "v2.1.3 Shorts version remains")
                extension = archive.read("extensions/extension.mpe")
                require(extension.startswith(b"dex\n"), "Invalid extension DEX signature")
                require(b"v2.1.4 @chikuwadon" in extension, "Extension still has obsolete patch version")
                require(b"v2.1.3 @chikuwadon" not in extension, "v2.1.3 extension banner leaked")
                for marker in (
                    b"CommentClock", b"CommentSource280", b"ScrollingComments267",
                    b"ScrollingTimeline267", b"PageCache", b"VideoCounts$CountIcon",
                    b"Media3Diagnostics276", b"AmbientCard217", b"NativeMylistMove215",
                ):
                    require(marker in helpers, f"Missing v2.1.4 helper: {marker!r}")
                original = baseline or ROOT / "patches/src/main/resources/nicoid/helpers.mpe"
                if original.is_file() and not b"2.1.4" in original.read_bytes():
                    require(sha256(helpers) != sha256(original.read_bytes()),
                            "Unstaged v2.1.4 MPP was used instead of approved reviewed payload")
            if version == "2.1.3":
                require(b"2.1.3" in helpers, "v2.1.3 runtime version missing")
                require(b"2.1.3-dev.1" not in helpers, "Development version leaked into v2.1.3 MPP")
                require(b"2.1.0-dev.28" not in helpers, "Reviewed Media3 development version remains")
                for marker in V212_MARKERS:
                    require(marker in helpers, f"Missing v2.1.3 helper: {marker!r}")
                original = baseline or ROOT / "patches/src/main/resources/nicoid/helpers.mpe"
                if original.is_file():
                    require(sha256(helpers) != sha256(original.read_bytes()),
                            "Staged v2.1.3 helper DEX was replaced by repository baseline")
            if version == "2.1.2":
                require(b"2.1.2" in helpers, "v2.1.2 runtime version missing")
                require(b"2.1.2-dev.14" not in helpers, "Development version leaked into v2.1.2 MPP")
                require(b"2.1.0-dev.28" not in helpers, "Reviewed Media3 development version remains")
                for marker in V212_MARKERS:
                    require(marker in helpers, f"Missing v2.1.2 helper: {marker!r}")
                original = baseline or ROOT / "patches/src/main/resources/nicoid/helpers.mpe"
                if original.is_file():
                    require(sha256(helpers) != sha256(original.read_bytes()),
                            "Staged v2.1.2 helper DEX was replaced by repository baseline")
            if version == "2.1.1":
                require(b"2.1.1" in helpers, "v2.1.1 runtime version is missing")
                require(b"2.1.0-dev.28" not in helpers, "Reviewed development version remains")
                for marker in V211_MARKERS:
                    require(marker in helpers, f"Missing v2.1.1 helper: {marker!r}")
                original = baseline or ROOT / "patches/src/main/resources/nicoid/helpers.mpe"
                if original.is_file():
                    require(sha256(helpers) != sha256(original.read_bytes()),
                            "Staged v2.1.1 helper DEX was replaced by repository baseline")
            require(file_identity(os.fstat(source.fileno())) == ident == file_identity(bundle.stat()),
                    "MPP changed during inspection")
    except BadZipFile as exc:
        raise ValueError("Invalid MPP archive") from exc
    return {
        "version": version,
        "sha256": bundle_sha,
        "size": ident[2],
        "manager_dex_sha256": sha256(manager_dex),
        "helper_sha256": sha256(helpers),
        "native_sha256": sha256(native),
    }


def lock_path(version: str) -> Path:
    location = Path(os.environ.get("RUNNER_TEMP") or tempfile.gettempdir())
    return location / f"nicoid-approved-mpp-{version}.json"


def main() -> None:
    require(len(sys.argv) in (3, 4),
            "Usage: verify-release-mpp.py <record|check> <version> [mpp-path]")
    phase, version = sys.argv[1:3]
    require(phase in ("record", "check"), "Unsupported verification phase")
    bundle = Path(sys.argv[3]) if len(sys.argv) == 4 else (
        ROOT / f"patches/build/libs/patches-{version}.mpp")
    actual = inspect(bundle, version)
    stamp = lock_path(version)
    if phase == "record":
        require(not stamp.exists(), f"Stale release lock already exists: {stamp}")
        stamp.write_text(json.dumps(actual, sort_keys=True) + "\n", encoding="utf-8")
        print(f"PASS: locked staged v{version} MPP SHA-256 {actual['sha256']}")
    else:
        require(stamp.is_file(), "Missing recorded release MPP fingerprint")
        expected = json.loads(stamp.read_text(encoding="utf-8"))
        require(actual == expected,
                f"MPP changed after approval: expected {expected}, got {actual}")
        print(f"PASS: identical approved v{version} MPP SHA-256 {actual['sha256']}")


if __name__ == "__main__":
    try:
        main()
    except (ValueError, OSError, KeyError) as exc:
        print(f"::error::{exc}", file=sys.stderr)
        raise SystemExit(1)
