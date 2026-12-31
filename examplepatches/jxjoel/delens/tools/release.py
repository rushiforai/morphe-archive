"""Bind the README and verify official release metadata before publishing."""
import json
import os
from pathlib import Path
import re
import sys
from datetime import datetime

version = sys.argv[1]
repo = os.environ["GITHUB_REPOSITORY"]
if not re.fullmatch(r"\d+\.\d+\.\d+(?:-dev\.\d+)?", version):
    raise SystemExit("Unexpected release version")
if not re.fullmatch(r"[a-zA-Z0-9-]+/[a-zA-Z0-9_.-]+", repo):
    raise SystemExit("Expected owner/repository")
link = "https://morphe.software/add-source?github=" + repo
readme = Path("README.md")
properties = Path("gradle.properties")
metadata = json.loads(Path("patches-bundle.json").read_text())
filename = f"lens-enhanced-{version}.mpp"
if metadata["version"] != version or metadata["download_url"] != (
    f"https://github.com/{repo}/releases/download/v{version}/{filename}"
):
    raise SystemExit("Bundle metadata does not match this release")
datetime.fromisoformat(metadata["created_at"])
if not metadata["description"].strip():
    raise SystemExit("Missing release notes")
if "--verify" not in sys.argv:
    updated, n = re.subn(r"(?m)^version\s*=.*$", "version = " + version, properties.read_text())
    if n != 1:
        raise SystemExit("Expected one Gradle version")
    properties.write_text(updated)
    updated, n = re.subn(r"(?m)^.*<!-- source-link -->$",
                         f"**[Add to Morphe]({link})** <!-- source-link -->", readme.read_text())
    if n != 1:
        raise SystemExit("Expected one README source link marker")
    readme.write_text(updated)
else:
    if link not in readme.read_text() or not (Path("patches/build/libs") / filename).is_file():
        raise SystemExit("Missing release link or asset")
    catalog = json.loads(Path("patches-list.json").read_text())
    if catalog["version"] != version:
        raise SystemExit("Stale patch list")
    for patch in catalog["patches"]:
        default = "On" if patch["default"] else "Off"
        row = f'| {patch["name"]} | {patch["description"]} | {default} |'
        if row not in readme.read_text():
            raise SystemExit("Update README patch table before release")
