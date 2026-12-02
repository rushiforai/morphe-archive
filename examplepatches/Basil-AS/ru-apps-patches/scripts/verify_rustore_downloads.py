#!/usr/bin/env python3
"""Validate RuStore downloader output without executing downloaded files."""

import argparse
import csv
import hashlib
import json
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path


REQUIRED_COLUMNS = {
    "package",
    "app_name",
    "source_version",
    "version_code",
    "split_set",
    "sha256",
    "acquisition_status",
}
SHA256_RE = re.compile(r"^[0-9a-f]{64}$")
VERSION_CODE_RE = re.compile(r"^[0-9]+$")
PACKAGE_KEYS = ("packageName", "package", "package_name", "applicationPackageName")
VERSION_KEYS = ("versionName", "version_name", "appVersionName")
VERSION_CODE_KEYS = ("versionCode", "version_code", "appVersionCode")


class MatrixError(ValueError):
    """Raised when the matrix or downloader evidence is invalid."""


def load_matrix(path: Path) -> list[dict[str, str]]:
    with path.open(newline="", encoding="utf-8") as stream:
        reader = csv.DictReader(stream, delimiter="\t")
        columns = set(reader.fieldnames or ())
        missing = REQUIRED_COLUMNS - columns
        if missing:
            raise MatrixError("missing required columns: " + ", ".join(sorted(missing)))

        rows = []
        packages = set()
        for line_number, row in enumerate(reader, start=2):
            package = row["package"].strip()
            if not package:
                raise MatrixError(f"line {line_number}: package is empty")
            if package in packages:
                raise MatrixError(f"line {line_number}: duplicate package {package}")
            packages.add(package)
            status = row["acquisition_status"].strip()
            version_code = row["version_code"].strip()
            if version_code and not VERSION_CODE_RE.fullmatch(version_code):
                raise MatrixError(f"line {line_number}: invalid version_code")
            if status == "verified" and not version_code:
                raise MatrixError(f"line {line_number}: verified row has invalid version_code")
            digest = row["sha256"].strip().lower()
            if status == "verified" and not SHA256_RE.fullmatch(digest):
                raise MatrixError(f"line {line_number}: verified row has invalid sha256")
            if status != "verified" and digest and not SHA256_RE.fullmatch(digest):
                raise MatrixError(f"line {line_number}: invalid sha256")
            rows.append({key: value.strip() for key, value in row.items()})
        return rows


def _value(info: dict, keys: tuple[str, ...]) -> str | None:
    for key in keys:
        value = info.get(key)
        if value is not None and str(value).strip():
            return str(value).strip()
    return None


def _artifact_digest(apk_files: list[Path]) -> tuple[str, dict[str, str]]:
    file_hashes = {
        file.name: hashlib.sha256(file.read_bytes()).hexdigest()
        for file in apk_files
    }
    if len(file_hashes) == 1:
        return next(iter(file_hashes.values())), file_hashes
    manifest = "".join(f"{name}\t{file_hashes[name]}\n" for name in sorted(file_hashes))
    return hashlib.sha256(manifest.encode("utf-8")).hexdigest(), file_hashes


def read_apk_manifest(apk_file: Path, aapt2: str | None = None) -> dict:
    tool = aapt2 or shutil.which("aapt2")
    if not tool:
        raise MatrixError("aapt2 is required to verify the real AndroidManifest.xml")
    try:
        result = subprocess.run([tool, "dump", "badging", str(apk_file)], capture_output=True,
                                text=True, timeout=60, check=True)
    except (OSError, subprocess.SubprocessError) as exc:
        raise MatrixError(f"{apk_file.name}: aapt2 could not read the APK manifest") from exc
    package_line = next((line for line in result.stdout.splitlines() if line.startswith("package:")), "")
    attrs = dict(re.findall(r"(\w+)='([^']*)'", package_line))
    if not attrs.get("name") or not VERSION_CODE_RE.fullmatch(attrs.get("versionCode", "")):
        raise MatrixError(f"{apk_file.name}: missing package/versionCode in APK manifest")
    native_line = next((line for line in result.stdout.splitlines() if line.startswith("native-code:")), "")
    return {
        "package": attrs["name"],
        "version_name": attrs.get("versionName", ""),
        "version_code": attrs["versionCode"],
        "split": attrs.get("split", ""),
        "abis": re.findall(r"'([^']+)'", native_line),
        "requires_splits": re.findall(r"(?m)^uses-split: name='([^']+)'", result.stdout),
    }


def read_apk_signers(apk_file: Path, apksigner: str) -> list[str]:
    try:
        result = subprocess.run([apksigner, "verify", "--print-certs", str(apk_file)],
                                capture_output=True, text=True, timeout=60, check=True)
    except (OSError, subprocess.SubprocessError) as exc:
        raise MatrixError(f"{apk_file.name}: APK signature verification failed") from exc
    signers = re.findall(r"(?m)^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]{64})$", result.stdout)
    if not signers:
        raise MatrixError(f"{apk_file.name}: no signing certificate found")
    return sorted(set(digest.lower() for digest in signers))


def verify_download(row: dict[str, str], downloads_root: Path, *,
                    aapt2: str | None = None, apksigner: str | None = None) -> dict:
    package = row["package"]
    package_dir = downloads_root / package
    info_path = package_dir / "info.json"
    if not info_path.is_file():
        raise MatrixError(f"{package}: missing info.json")
    try:
        info = json.loads(info_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise MatrixError(f"{package}: invalid info.json: {exc}") from exc
    identity = _value(info, PACKAGE_KEYS)
    if identity != package:
        raise MatrixError(f"{package}: package identity mismatch ({identity!r})")
    expected_version = row["source_version"]
    actual_version = _value(info, VERSION_KEYS)
    if not expected_version or not actual_version or expected_version != actual_version:
        raise MatrixError(
            f"{package}: version mismatch ({actual_version!r} != {expected_version!r})"
        )
    expected_version_code = row["version_code"]
    actual_version_code = _value(info, VERSION_CODE_KEYS)
    if (
        not actual_version_code
        or not VERSION_CODE_RE.fullmatch(actual_version_code)
        or expected_version_code != actual_version_code
    ):
        raise MatrixError(
            f"{package}: versionCode mismatch "
            f"({actual_version_code!r} != {expected_version_code!r})"
        )

    apk_files = sorted(package_dir.glob("*.apk"))
    if not apk_files:
        raise MatrixError(f"{package}: no APK files")
    for apk_file in apk_files:
        if not zipfile.is_zipfile(apk_file):
            raise MatrixError(f"{package}: {apk_file.name} is not a valid ZIP/APK")
        try:
            with zipfile.ZipFile(apk_file) as archive:
                if "AndroidManifest.xml" not in archive.namelist():
                    raise MatrixError(f"{package}: {apk_file.name} has no AndroidManifest.xml")
                broken_member = archive.testzip()
        except (OSError, zipfile.BadZipFile) as exc:
            raise MatrixError(f"{package}: invalid APK archive {apk_file.name}: {exc}") from exc
        if broken_member is not None:
            raise MatrixError(f"{package}: corrupted APK member {apk_file.name}:{broken_member}")
    digest, file_hashes = _artifact_digest(apk_files)
    if row["sha256"] != digest:
        raise MatrixError(f"{package}: sha256 mismatch ({digest} != {row['sha256']})")
    expected_splits = [part for part in row["split_set"].split(",") if part]
    actual_splits = [file.stem for file in apk_files]
    if expected_splits and expected_splits != actual_splits:
        raise MatrixError(
            f"{package}: split set mismatch ({actual_splits!r} != {expected_splits!r})"
        )
    manifests = {file.name: read_apk_manifest(file, aapt2) for file in apk_files}
    for filename, manifest in manifests.items():
        if manifest["package"] != package:
            raise MatrixError(f"{package}: APK manifest package mismatch in {filename}")
        if manifest["version_code"] != expected_version_code:
            raise MatrixError(f"{package}: APK manifest versionCode mismatch in {filename}")
        if manifest["version_name"] and manifest["version_name"] != expected_version:
            raise MatrixError(f"{package}: APK manifest version mismatch in {filename}")
    bases = [manifest for manifest in manifests.values() if not manifest["split"]]
    if len(bases) != 1 or bases[0]["version_name"] != expected_version:
        raise MatrixError(f"{package}: exactly one matching base APK is required")
    splits = [manifest["split"] for manifest in manifests.values()]
    if len(set(splits)) != len(splits):
        raise MatrixError(f"{package}: duplicate manifest split names")
    for manifest in manifests.values():
        if set(manifest["requires_splits"]) - set(splits):
            raise MatrixError(f"{package}: required manifest split is missing")
    abis = sorted({abi for manifest in manifests.values() for abi in manifest["abis"]})
    expected_abis = sorted(filter(None, row.get("abis", "").split(",")))
    if expected_abis and expected_abis != abis:
        raise MatrixError(f"{package}: APK native ABI mismatch")
    signer_sets = [read_apk_signers(file, apksigner) for file in apk_files] if apksigner else []
    if signer_sets and any(signers != signer_sets[0] for signers in signer_sets):
        raise MatrixError(f"{package}: split APK certificates do not match")
    expected_signers = sorted(filter(None, row.get("signer_sha256", "").lower().split(",")))
    if expected_signers and (not signer_sets or signer_sets[0] != expected_signers):
        raise MatrixError(f"{package}: signing certificate does not match the pinned source")
    return {
        "package": package,
        "version": actual_version,
        "version_code": int(actual_version_code),
        "sha256": digest,
        "apk_files": [file.name for file in apk_files],
        "file_sha256": file_hashes,
        "manifest_verified": True,
        "manifest_splits": sorted(splits),
        "abis": abis,
        "signatures_verified": bool(signer_sets),
        "signer_sha256": signer_sets[0] if signer_sets else [],
        "runtime_install_verified": False,
        "runtime_launch_verified": False,
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--matrix", type=Path, default=Path("research/ru_apps_expansion.tsv"))
    parser.add_argument("--downloads", type=Path, default=Path("/tmp/rustore-downloads"))
    parser.add_argument("--strict", action="store_true", help="fail for pending/unavailable rows")
    parser.add_argument("--aapt2", help="path to Android SDK aapt2 (required for manifest verification)")
    parser.add_argument("--apksigner", help="path to Android SDK apksigner (required in strict mode)")
    args = parser.parse_args(argv)
    if args.strict and not args.apksigner:
        parser.error("--strict requires --apksigner to verify APK signatures")

    try:
        rows = load_matrix(args.matrix)
    except (OSError, MatrixError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 2

    evidence = []
    failures = 0
    for row in rows:
        status = row["acquisition_status"]
        if status != "verified":
            evidence.append({"package": row["package"], "status": status})
            if args.strict:
                failures += 1
            continue
        try:
            evidence.append({"status": "verified", **verify_download(row, args.downloads, aapt2=args.aapt2, apksigner=args.apksigner)})
        except MatrixError as exc:
            print(f"ERROR: {exc}", file=sys.stderr)
            failures += 1
    print(json.dumps(evidence, ensure_ascii=False, indent=2))
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
