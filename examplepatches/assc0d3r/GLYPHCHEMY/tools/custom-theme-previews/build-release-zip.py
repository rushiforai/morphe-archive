#!/usr/bin/env python3
"""Builds the custom theme preview bundle deterministically with Python's zipfile.

Produces byte-identical output on Windows and Linux, unlike .NET ZipArchive whose
compressed bytes differ between platforms. Usage:

    build-release-zip.py <preview-dir> <catalog.json> <output-dir> [version]

Writes <output-dir>/custom-theme-previews-<version>.zip and its sidecar manifest.
"""
import json
import os
import sys
import zipfile
from pathlib import Path

FIXED_DATE_TIME = (2000, 1, 1, 0, 0, 0)


def fail(message):
    print(f"error: {message}", file=sys.stderr)
    sys.exit(1)


def main():
    if len(sys.argv) < 4:
        fail("usage: build-release-zip.py <preview-dir> <catalog.json> <output-dir> [version]")

    preview_root = Path(sys.argv[1]).resolve()
    catalog_file = Path(sys.argv[2]).resolve()
    output_root = Path(sys.argv[3]).resolve()
    version = sys.argv[4] if len(sys.argv) > 4 else "v1"

    if not preview_root.is_dir():
        fail(f"preview directory not found: {preview_root}")
    if not catalog_file.is_file():
        fail(f"catalog not found: {catalog_file}")

    output_root.mkdir(parents=True, exist_ok=True)

    # Collect preview files, sorted by relative path for deterministic entry order.
    preview_files = sorted(
        (p for p in preview_root.rglob("*") if p.is_file()
         and p.suffix.lower() in {".jpg", ".jpeg", ".png", ".webp"}),
        key=lambda p: p.relative_to(preview_root).as_posix(),
    )
    if not preview_files:
        fail(f"no preview images were found under {preview_root}")

    # Load catalog and cross-check referenced previews.
    with catalog_file.open("r", encoding="utf-8") as f:
        catalog = json.load(f)

    referenced = sorted({
        str(theme["preview"])[len("gboard-custom-themes/"):]
        for pack in catalog.get("packs", [])
        for theme in pack.get("themes", [])
        if theme.get("preview") and theme["preview"] != "null"
        and str(theme["preview"]).startswith("gboard-custom-themes/previews/")
    })

    available = sorted(
        "previews/" + p.relative_to(preview_root).as_posix()
        for p in preview_files
    )

    missing = [r for r in referenced if r not in available]
    unreferenced = [a for a in available if a not in referenced]
    if missing or unreferenced:
        fail(
            f"catalog/preview mismatch: missing={len(missing)}, unreferenced={len(unreferenced)}"
        )

    total_bytes = sum(p.stat().st_size for p in preview_files)

    # Internal manifest written inside the zip.
    internal_manifest = {
        "schemaVersion": 1,
        "bundleVersion": version,
        "previewCount": len(preview_files),
        "totalUncompressedBytes": total_bytes,
        "source": str(catalog.get("source", "")),
        "sourceCommit": str(catalog.get("commit", "")),
        "attribution": "Rboard PackRepo theme previews, redistributed with permission.",
    }
    internal_manifest_json = json.dumps(internal_manifest, indent=4) + "\n"

    bundle_name = f"custom-theme-previews-{version}"
    archive_path = output_root / f"{bundle_name}.zip"
    if archive_path.exists():
        archive_path.unlink()

    # Build the zip deterministically: fixed timestamps, sorted entries, no extras.
    # ZIP_STORED avoids zlib deflate, whose compressed bytes differ between Windows and Linux
    # even at the same compress level. Preview images are already-compressed JPEGs/PNGs, so
    # deflate adds little space savings but introduces cross-platform byte differences.
    with zipfile.ZipFile(archive_path, "w", compression=zipfile.ZIP_STORED) as zf:
        manifest_info = zipfile.ZipInfo("manifest.json", date_time=FIXED_DATE_TIME)
        manifest_info.compress_type = zipfile.ZIP_STORED
        manifest_info.create_system = 0
        manifest_info.external_attr = 0o600 << 16
        manifest_info.flag_bits = 0x0000  # no UTF-8 flag needed for ASCII manifest name
        zf.writestr(manifest_info, internal_manifest_json.encode("utf-8"))

        for p in preview_files:
            rel = "previews/" + p.relative_to(preview_root).as_posix()
            info = zipfile.ZipInfo(rel, date_time=FIXED_DATE_TIME)
            info.compress_type = zipfile.ZIP_STORED
            info.create_system = 0
            info.external_attr = 0o600 << 16
            info.flag_bits = 0x0800  # UTF-8 filename flag
            with p.open("rb") as f:
                zf.writestr(info, f.read())

    archive_sha256 = __import__("hashlib").sha256(archive_path.read_bytes()).hexdigest()
    compressed_bytes = archive_path.stat().st_size

    release_manifest = {
        "schemaVersion": 1,
        "bundleVersion": version,
        "asset": archive_path.name,
        "sha256": archive_sha256,
        "compressedBytes": compressed_bytes,
        "previewCount": len(preview_files),
        "totalUncompressedBytes": total_bytes,
        "source": str(catalog.get("source", "")),
        "sourceCommit": str(catalog.get("commit", "")),
        "attribution": "Rboard PackRepo theme previews, redistributed with permission.",
    }
    manifest_path = output_root / f"{bundle_name}-manifest.json"
    with manifest_path.open("w", encoding="utf-8", newline="\n") as f:
        json.dump(release_manifest, f, indent=4)
        f.write("\n")

    print(f"Archive : {archive_path}")
    print(f"Manifest: {manifest_path}")
    print(f"Sha256  : {archive_sha256}")
    print(f"CompressedBytes : {compressed_bytes}")
    print(f"PreviewCount    : {len(preview_files)}")
    print(f"TotalUncompressedBytes : {total_bytes}")


if __name__ == "__main__":
    main()
