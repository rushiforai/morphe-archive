#!/usr/bin/env python3
"""
Generates the patches section of README.md from patches-list.json
and injects it between <!-- PATCHES_START --> / <!-- PATCHES_END --> markers.

Spoilers are expanded (open by default) if:
  1. Total patch count <= AUTO_EXPAND_THRESHOLD.
  2. The README marker explicitly says: <!-- PATCHES_START EXPANDED -->

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md]
"""

import json
import re
import sys
from pathlib import Path


if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [readme]")
    sys.exit(1)

repo_full   = sys.argv[1]
branch      = sys.argv[2]
json_path   = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")


if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")


with open(json_path, encoding="utf-8") as f:
    data = json.load(f)


def pkg_icon(name):
    """The app's round Lurk launcher icon from bin/app-icon, else its README preview in assets/
    (apps whose icon patch recolors the Lurk logo while patching), else a package emoji."""
    slug = re.sub(r"[^a-z0-9]+", "", name.lower())
    for icon in (f"patches/src/main/resources/{slug}/icon/mipmap-xxxhdpi/ic_launcher_round.webp",
                 f"assets/{slug}-icon-round.webp"):
        if (readme_path.parent / icon).is_file():
            return f'<img src="{icon}" width="28" height="28" align="center" alt="">'
    return "📦"

# Group patches by package; patches with no compatiblePackages are universal.
# JSON structure: compatiblePackages is a list of objects with
# { packageName, name, targets: [{ version, isExperimental, description }] }
by_pkg = {}   # packageName -> { name, icon, patches, targets }
universal = {}

for patch in data["patches"]:
    cp = patch.get("compatiblePackages")
    if not cp:
        # Deduplicate universal patches by name
        if patch["name"] not in universal:
            universal[patch["name"]] = patch
        continue
    for pkg_entry in cp:
        pkg  = pkg_entry["packageName"]
        name = pkg_entry.get("name") or pkg  # fall back to package name if no label
        if pkg not in by_pkg:
            by_pkg[pkg] = {
                "name":    name,
                "icon":    pkg_icon(name),
                "patches": {},
                "targets": pkg_entry.get("targets", []),
            }
        # Deduplicate patches that appear across multiple packages
        if patch["name"] not in by_pkg[pkg]["patches"]:
            by_pkg[pkg]["patches"][patch["name"]] = patch


def patches_table(patches):
    rows = ["| Patch | What it does |", "| --- | --- |"]
    for patch in sorted(patches, key=lambda patch: patch["name"]):
        description = (patch.get("description") or "").replace("\n", "<br>")
        rows.append(f"| {patch['name']} | {description} |")
    return "\n".join(rows)


def spoiler(label, count, targets, tbl, expanded=False):
    versions = []
    for target in targets or []:
        version = target.get("version")
        if version:
            if target.get("isExperimental"):
                version += " (experimental)"
            versions.append(version)
    heading = f"{label} {', '.join(versions)}".rstrip()
    notes = [target["description"] for target in targets or [] if target.get("description")]
    body = "\n\n".join([*notes, tbl])
    noun = "patch" if count == 1 else "patches"
    tag = "<details open>" if expanded else "<details>"
    return f"{tag}\n<summary>{heading} · {count} {noun}</summary>\n\n{body}\n\n</details>"


def build_content(expanded=False):
    """Build the full generated patches section."""
    lines = []
    for entry in sorted(by_pkg.values(), key=lambda entry: entry["name"]):
        patches = list(entry["patches"].values())
        label = f'{entry["icon"]} <b>{entry["name"]}</b>'
        lines.append(spoiler(label, len(patches), entry["targets"], patches_table(patches), expanded))
        lines.append("")

    if universal:
        patches = list(universal.values())
        lines.append(spoiler("Universal", len(patches), [], patches_table(patches), expanded))
        lines.append("")

    return "\n".join(lines)


# Build and inject
raw_ver = data["version"]
# Strip leading "v" if present
ver   = raw_ver.lstrip("v")
total = sum(len(e["patches"]) for e in by_pkg.values()) + len(universal)

readme = readme_path.read_text(encoding="utf-8")

# Marker pattern — matches both <!-- PATCHES_START --> and <!-- PATCHES_START EXPANDED -->
START_PATTERN = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
END_MARKER    = "<!-- PATCHES_END -->"

marker_match = re.search(START_PATTERN, readme)

if not marker_match or END_MARKER not in readme:
    # Fallback: print to stdout so CI can catch the issue
    print(build_content(expanded=False))
    sys.stderr.write(
        f"⚠️  Markers <!-- PATCHES_START [EXPANDED] --> / {END_MARKER} not found in {readme_path}. "
        "Printed to stdout instead.\n"
    )
    sys.exit(1)

actual_start = marker_match.group(0)

# Auto-expand threshold
AUTO_EXPAND_THRESHOLD = 20

# Spoilers are expanded if:
# 1. Total patch count is small (≤ AUTO_EXPAND_THRESHOLD)
#    with only a few patches where collapsing adds no benefit.
# 2. The README marker explicitly requests it: <!-- PATCHES_START EXPANDED -->
expanded = (
    total <= AUTO_EXPAND_THRESHOLD or
    "EXPANDED" in actual_start
)

generated  = build_content(expanded=expanded)

# Replace template links if present
readme = readme.replace("https://morphe.software/add-source?github=xyz-user/xyz-patches", f"https://morphe.software/add-source?github={repo_full}")
readme = readme.replace("https://github.com/xyz-user/xyz-patches", f"https://github.com/{repo_full}")

# A function replacement, so backslashes in descriptions aren't read as group references.
new_readme = re.sub(
    rf"{START_PATTERN}.*?{re.escape(END_MARKER)}",
    lambda _: f"{actual_start}\n{generated}\n{END_MARKER}",
    readme,
    flags=re.DOTALL,
)
readme_path.write_text(new_readme, encoding="utf-8")
print(f"✅ Injected patches section into {readme_path} (v{ver}, branch={branch}, {total} patches, expanded={expanded})")
