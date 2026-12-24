#!/usr/bin/env python3
"""Writes patches-bundle.json, the metadata Morphe Manager reads for a remote source.

Usage: write-bundle-metadata.py <version> <owner/repo> [description]

The release workflow runs this after building, so download_url always points at the .mpp that was
just attached to the release.
"""
import datetime
import json
import pathlib
import sys

if len(sys.argv) < 3:
    sys.exit(__doc__)

version, repo = sys.argv[1].removeprefix("v"), sys.argv[2]
description = sys.argv[3] if len(sys.argv) > 3 else f"Google Photos patches v{version}"

bundle = {
    "created_at": datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S"),
    "description": description,
    "download_url": f"https://github.com/{repo}/releases/download/v{version}/patches-{version}.mpp",
    "signature_download_url": "",
    "version": version,
}
path = pathlib.Path(__file__).resolve().parent.parent / "patches-bundle.json"
path.write_text(json.dumps(bundle, indent=2) + "\n")
print(f"wrote {path.name} for v{version}")
