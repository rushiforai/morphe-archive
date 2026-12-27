"""Prepare a stable release, keeping the published feed unchanged until upload."""
import datetime
import hashlib
import json
import os
from pathlib import Path
import re
import sys

version = os.environ["VERSION"]
feed = Path("patches-bundle.json")
previous = json.loads(feed.read_text())
if not re.fullmatch(r"(?:0|[1-9][0-9]*)(?:\.(?:0|[1-9][0-9]*)){2}", version):
    sys.exit("Expected a version like 1.0.0")
if previous["version"] and not (os.getenv("REPLACE_CURRENT") == "yes" and version == previous["version"]) and tuple(map(int, version.split("."))) <= tuple(map(int, previous["version"].split("."))):
    sys.exit("Version must increase")
if sys.argv[1] == "configure":
    path = Path("gradle.properties")
    path.write_text(re.sub(r"(?m)^version *=.*$", f"version = {version}", path.read_text()))
    sys.exit()

catalog = json.loads(Path("patches-list.json").read_text())
if catalog["version"] != version:
    sys.exit("Catalog version mismatch")
public = Path("morphe-signing.pub").read_text().strip()
if previous.get("public_key") and previous["public_key"] != public:
    sys.exit("Signing identity changed")
bundle = Path(f"patches/build/libs/patches-{version}.mpp")
digest = hashlib.sha256(bundle.read_bytes()).hexdigest()
now = datetime.datetime.now(datetime.timezone.utc).replace(microsecond=0, tzinfo=None)
notes = os.environ.get("NOTES", "").strip() or f'{len(catalog["patches"])} patches. See [the catalog](https://github.com/{os.environ["GITHUB_REPOSITORY"]}/blob/main/PATCHES.md).'
Path("release-notes.md").write_text(f"{notes}\n\nSHA-256 of `{bundle.name}`\n\n`{digest}`\n")
feed.write_text(json.dumps(dict(
    created_at=now.isoformat(), description=notes,
    download_url=f'https://github.com/{os.environ["GITHUB_REPOSITORY"]}/releases/download/v{version}/{bundle.name}',
    signature_download_url="", public_key=public, version=version
), ensure_ascii=False, indent=2) + "\n")
