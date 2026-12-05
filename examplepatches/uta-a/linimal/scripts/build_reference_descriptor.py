#!/usr/bin/env python3
"""ローカル APKM 原本から reference descriptor JSON を生成します。

Python 標準ライブラリと Android SDK の apksigner のみを使用します。
APKM 原本は変更せず、署名確認用の一時展開は終了時にすべて削除します。
"""

from __future__ import annotations

import argparse
from datetime import date
import json
from pathlib import Path
import re
import subprocess
import sys
import tempfile
from typing import Any
import zipfile

import preflight_reference as preflight

SCHEMA_URL = "https://json-schema.org/draft/2020-12/schema"
DEFAULT_SECURITY = {
    "maxContainerEntries": 32,
    "maxContainerEntryUncompressedBytes": 268435456,
    "maxContainerUncompressedBytes": 536870912,
    "maxContainerCompressionRatio": 100,
}
ABI_SPLITS = {
    "config.arm64_v8a": "arm64-v8a",
    "config.armeabi_v7a": "armeabi-v7a",
    "config.x86": "x86",
    "config.x86_64": "x86_64",
}
DENSITY_SPLITS = {
    "config.ldpi": "ldpi",
    "config.mdpi": "mdpi",
    "config.tvdpi": "tvdpi",
    "config.hdpi": "hdpi",
    "config.xhdpi": "xhdpi",
    "config.xxhdpi": "xxhdpi",
    "config.xxxhdpi": "xxxhdpi",
}
SCHEME_LABELS = (
    ("v1", "using v1 scheme (JAR signing)"),
    ("v2", "using v2 scheme (APK Signature Scheme v2)"),
    ("v3", "using v3 scheme (APK Signature Scheme v3)"),
    ("v3.1", "using v3.1 scheme (APK Signature Scheme v3.1)"),
    ("v3.2", "using v3.2 scheme (APK Signature Scheme v3.2)"),
    ("v4", "using v4 scheme (APK Signature Scheme v4)"),
    ("sourceStamp", "for SourceStamp"),
)


def classify_split(apk_name: str, split_name: str | None) -> dict[str, Any]:
    if apk_name == "base.apk":
        return {"kind": "base"}
    if not split_name:
        preflight.fail(f"{apk_name} has no manifest split attribute")
    if split_name in ABI_SPLITS:
        return {"splitName": split_name, "kind": "abi", "abi": ABI_SPLITS[split_name]}
    if split_name in DENSITY_SPLITS:
        return {"splitName": split_name, "kind": "density", "density": DENSITY_SPLITS[split_name]}
    return {"splitName": split_name, "kind": "other"}


def parse_signature_metadata(output: str, apk_name: str) -> tuple[dict[str, Any], str | None]:
    signer_count_match = re.search(r"^Number of signers: (\d+)$", output, re.MULTILINE)
    if signer_count_match is None:
        preflight.fail(f"apksigner output did not report signer count for {apk_name}")
    verified_schemes: dict[str, bool] = {}
    for key, label in SCHEME_LABELS:
        value = preflight.bool_in_apksigner_output(output, label)
        if value is None:
            preflight.fail(f"apksigner output did not report {key} for {apk_name}")
        verified_schemes[key] = value

    records = sorted(preflight.signer_records(output), key=lambda item: (item[1], item[2], item[0]))
    if not records:
        preflight.fail(f"apksigner output did not report v3 signer lineage for {apk_name}")
    lineage = [
        {
            "scheme": scheme,
            "minSdkVersion": minimum,
            "maxSdkVersion": maximum,
            "certificateSha256": digest,
        }
        for scheme, minimum, maximum, digest in records
    ]

    stamp_match = re.search(
        r"^Source Stamp Signer: certificate SHA-256 digest: ([0-9a-f]{64})$",
        output,
        re.MULTILINE,
    )
    if stamp_match is None:
        preflight.fail(f"apksigner output did not report Source Stamp signer for {apk_name}")

    root_sha1_match = re.search(
        r"^V3\.0 Signer: \(minSdkVersion=\d+, maxSdkVersion=\d+\) certificate SHA-1 digest: ([0-9a-f]{40})$",
        output,
        re.MULTILINE,
    )
    root_sha1 = root_sha1_match.group(1).upper() if root_sha1_match else None

    signature = {
        "numberOfSigners": int(signer_count_match.group(1)),
        "verifiedSchemes": verified_schemes,
        "lineage": lineage,
        "sourceStampCertificateSha256": stamp_match.group(1),
    }
    return signature, root_sha1


def build_descriptor(
    apkm_path: Path,
    apksigner_path: str | None,
    *,
    release_date: str | None = None,
    acquired_at: str | None = None,
    source: str = "APKMirror",
    source_url: str = "https://www.apkmirror.com/",
) -> tuple[dict[str, Any], str | None]:
    if not apkm_path.is_file():
        preflight.fail(f"APKM does not exist: {apkm_path}")

    apksigner = preflight.find_apksigner(apksigner_path)
    apkm_sha256 = preflight.sha256_path(apkm_path)
    limits = preflight.ArchiveLimits(
        max_entries=DEFAULT_SECURITY["maxContainerEntries"],
        max_entry_uncompressed_bytes=DEFAULT_SECURITY["maxContainerEntryUncompressedBytes"],
        max_total_uncompressed_bytes=DEFAULT_SECURITY["maxContainerUncompressedBytes"],
        max_compression_ratio=float(DEFAULT_SECURITY["maxContainerCompressionRatio"]),
    )

    with zipfile.ZipFile(apkm_path) as archive:
        infos = archive.infolist()
        container_entries = [entry.filename for entry in infos]
        if len(set(container_entries)) != len(container_entries):
            preflight.fail("APKM contains duplicate entries")
        preflight.validate_archive_members(infos, set(container_entries), limits)

        apk_names = [name for name in container_entries if name.endswith(".apk")]
        if "base.apk" not in apk_names:
            preflight.fail("APKM does not contain base.apk")

        with tempfile.TemporaryDirectory(prefix="linimal-build-desc-") as temp_dir:
            temp_path = Path(temp_dir)
            extracted: dict[str, Path] = {}
            splits: dict[str, dict[str, Any]] = {}
            for name in apk_names:
                out_file = temp_path / name
                with archive.open(name) as src, out_file.open("wb") as dst:
                    while chunk := src.read(preflight.CHUNK_SIZE):
                        dst.write(chunk)
                extracted[name] = out_file

            base_manifest_doc = preflight.parse_binary_manifest(extracted["base.apk"])
            base_manifest = base_manifest_doc["manifest"]
            uses_sdk = base_manifest_doc.get("uses-sdk", {})
            package_name = preflight.require_string(base_manifest.get("package"), "base package")
            version_name = preflight.require_string(base_manifest.get("versionName"), "base versionName")
            version_code = preflight.require_int(base_manifest.get("versionCode"), "base versionCode")
            min_sdk = preflight.require_int(uses_sdk.get("minSdkVersion"), "base minSdkVersion")
            target_sdk = preflight.require_int(uses_sdk.get("targetSdkVersion"), "base targetSdkVersion")
            required_split_types = [
                item.strip()
                for item in preflight.require_string(
                    base_manifest.get("requiredSplitTypes"), "base requiredSplitTypes"
                ).split(",")
                if item.strip()
            ]

            arm64_split_name: str | None = None
            density_splits: list[str] = []
            for name in apk_names:
                parsed = preflight.parse_binary_manifest(extracted[name])
                manifest = parsed["manifest"]
                preflight.expect_equal(manifest.get("package"), package_name, f"{name} package")
                preflight.expect_equal(manifest.get("versionCode"), version_code, f"{name} versionCode")
                entry = {"sha256": preflight.sha256_path(extracted[name])}
                meta = classify_split(name, manifest.get("split"))
                entry.update(meta)
                splits[name] = entry
                if meta.get("abi") == "arm64-v8a":
                    arm64_split_name = name
                if meta.get("kind") == "density":
                    density_splits.append(name)

            if arm64_split_name is None:
                preflight.fail("APKM does not contain an arm64-v8a split")

            with zipfile.ZipFile(extracted["base.apk"]) as base_zip:
                dex_count = sum(
                    item.filename.startswith("classes") and item.filename.endswith(".dex")
                    for item in base_zip.infolist()
                )
            with zipfile.ZipFile(extracted[arm64_split_name]) as arm64_zip:
                native_count = sum(
                    item.filename.startswith("lib/") and item.filename.endswith(".so")
                    for item in arm64_zip.infolist()
                )

            signature: dict[str, Any] | None = None
            root_sha1: str | None = None
            for name in apk_names:
                completed = subprocess.run(
                    [str(apksigner), "verify", "--verbose", "--print-certs", str(extracted[name])],
                    stdin=subprocess.DEVNULL,
                    stdout=subprocess.PIPE,
                    stderr=subprocess.PIPE,
                    text=True,
                    check=False,
                )
                output = completed.stdout + completed.stderr
                if completed.returncode != 0:
                    preflight.fail(f"apksigner verification failed for {name}: {output.strip()}")
                current_sig, current_sha1 = parse_signature_metadata(output, name)
                if signature is None:
                    signature = current_sig
                    root_sha1 = current_sha1
                elif current_sig != signature:
                    preflight.fail(f"{name} signature metadata differs from base.apk")

    assert signature is not None
    apkm_section: dict[str, Any] = {
        "fileName": apkm_path.name,
        "sha256": apkm_sha256,
        "source": source,
        "sourceUrl": source_url,
        "acquiredAt": acquired_at or date.today().isoformat(),
    }
    if release_date:
        apkm_section["releaseDate"] = release_date

    descriptor: dict[str, Any] = {
        "$schema": SCHEMA_URL,
        "schemaVersion": 1,
        "referenceId": f"line-{version_name}-arm64-v8a",
        "apkm": apkm_section,
        "package": {
            "name": package_name,
            "versionName": version_name,
            "versionCode": version_code,
            "minSdk": min_sdk,
            "targetSdk": target_sdk,
        },
        "containerEntries": container_entries,
        "splits": splits,
        "requiredSplits": {
            "baseRequiredSplitTypes": required_split_types,
            "arm64V8a": arm64_split_name,
            "density": sorted(density_splits),
        },
        "apkContents": {
            "base": {"dexCount": dex_count},
            "arm64V8a": {"nativeLibraryCount": native_count},
        },
        "signature": signature,
        "security": dict(DEFAULT_SECURITY),
    }
    return descriptor, root_sha1


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apkm", type=Path, help="read-only APKM input")
    parser.add_argument("--out", type=Path, default=None, help="output descriptor JSON path (default: stdout)")
    parser.add_argument("--apksigner", help="Android SDK apksigner executable")
    parser.add_argument("--release-date", help="optional releaseDate (YYYY-MM-DD)")
    parser.add_argument("--acquired-at", help="optional acquiredAt (YYYY-MM-DD, default: today)")
    arguments = parser.parse_args(argv)

    try:
        descriptor, root_sha1 = build_descriptor(
            arguments.apkm,
            arguments.apksigner,
            release_date=arguments.release_date,
            acquired_at=arguments.acquired_at,
        )
    except preflight.PreflightError as error:
        print(f"build_reference_descriptor failed: {error}", file=sys.stderr)
        return 1

    rendered = json.dumps(descriptor, indent=2) + "\n"
    if arguments.out is not None:
        arguments.out.write_text(rendered, encoding="utf-8")
        print(f"wrote {arguments.out}", file=sys.stderr)
    else:
        sys.stdout.write(rendered)
    if root_sha1:
        print(f"root V3.0 certificate SHA-1: {root_sha1}", file=sys.stderr)
    return 0


if __name__ == "__main__":
    sys.exit(main())
