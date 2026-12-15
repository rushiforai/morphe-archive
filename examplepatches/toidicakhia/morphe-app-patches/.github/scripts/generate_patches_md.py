#!/usr/bin/env python3
"""
Generates PATCHES.md from patches-list.json.

The document follows the layout used by rushiranpise/morphe-patches: one
heading per app, a supported-versions line, and a two-column patch table.
Each heading includes the bundled app icon when one is available.

Every app section gets an explicit anchor so the app table in README.md can link
straight to it, for example docs/PATCHES.md#vtvgo-vnvtvvtvgo.

python3 generate_patches_md.py <owner/repo> <branch> [patches-list.json] [PATCHES.md]
"""

import json
import re
import sys
import os
from pathlib import Path


if len(sys.argv) < 3:
    print("Usage: generate_patches_md.py <owner/repo> <branch> [json] [patches.md]")
    sys.exit(1)

repo_full   = sys.argv[1]
branch      = sys.argv[2]
json_path   = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
output_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("docs/PATCHES.md")

# Prefix that leads from the output file's directory back to the repo root
# (e.g. "../" when the output lives in docs/), so relative links and app
# icon paths in the generated document keep resolving.
try:
    _out_dir = output_path.resolve().parent.relative_to(Path.cwd().resolve())
    _depth = 0 if str(_out_dir) == "." else len(_out_dir.parts)
except ValueError:
    _depth = 0
REPO_PREFIX = "../" * _depth


if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

owner, repo = repo_full.split("/", 1)


with open(json_path, encoding="utf-8") as f:
    data = json.load(f)


# Emoji and label suffix for each form factor. Mobile and unspecified use no suffix.
FORM_FACTORS = {
    "TV":         ("📺", "Android TV"),
    "WEARABLE":   ("⌚", "Wear OS"),
    "AUTOMOTIVE": ("🚗", "Android Automotive"),
}

# Relative paths to app icons shown in the generated patches list.
APP_ICONS = {
    "com.ezviz": ".github/assets/apps/com.ezviz.png",
    "com.cloudflare.onedotonedotonedotone": ".github/assets/apps/com.cloudflare.onedotonedotonedotone.png",
    "com.camel.corp.universalcopy": ".github/assets/apps/com.camel.corp.universalcopy.png",
    "cz.mroczis.netmonster": ".github/assets/apps/cz.mroczis.netmonster.png",
    "com.anetcapture.mock": ".github/assets/apps/com.anetcapture.mock.png",
    "vn.vtv.vtvgo": ".github/assets/apps/vn.vtv.vtvgo.png",
    "com.locket.Locket": ".github/assets/apps/com.locket.Locket.png",
    "com.pioneerdj.WeDJ": ".github/assets/apps/com.pioneerdj.WeDJ.png",
    "com.dubox.drive": ".github/assets/apps/com.dubox.drive.png",
    "com.proxyman.proxymanandroid": ".github/assets/apps/com.proxyman.proxymanandroid.png",
    "advanced.scientific.calculator.calc991.plus": ".github/assets/apps/advanced.scientific.calculator.calc991.plus.png",
    "com.halo.wifikey.wifilocating": ".github/assets/apps/com.halo.wifikey.wifilocating.png",
    "com.w3schools.app.prod": ".github/assets/apps/com.w3schools.app.prod.png",
}


def pkg_emoji(form_factor):
    """Return the emoji for a form factor, or a standard package emoji."""
    return FORM_FACTORS.get(form_factor, ("📦", None))[0]


def pkg_icon(pkg, form_factor):
    """Return an <img> tag for a bundled app icon, or a form-factor emoji."""
    icon = APP_ICONS.get(pkg)
    if icon:
        return f'<img src="{REPO_PREFIX}{icon}" alt="" height="24">'
    return pkg_emoji(form_factor)


def pkg_label(name, form_factor):
    """Return the app name, with the form factor appended if it is not mobile."""
    suffix = FORM_FACTORS.get(form_factor, (None, None))[1]
    return f"{name} ({suffix})" if suffix else name


# Group patches by package and form factor; patches with no compatiblePackages are universal.
# The same package name can be used by different apps for each form factor.
# JSON structure: compatiblePackages is a list of objects with
# { packageName, name, formFactor, targets: [{ version, isExperimental, description }] }
by_pkg = {}   # (packageName, formFactor) -> { name, emoji, patches, targets }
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
        form_factor = pkg_entry.get("formFactor")
        key  = (pkg, form_factor)
        if key not in by_pkg:
            by_pkg[key] = {
                "name":    pkg_label(name, form_factor),
                "icon":    pkg_icon(pkg, form_factor),
                "pkg":     pkg,
                "patches": {},
                "targets": list(pkg_entry.get("targets", [])),
            }
        else:
            # The same app can declare several Compatibility entries (for
            # example APK and APKM builds); merge their supported versions.
            for target in pkg_entry.get("targets", []):
                if target not in by_pkg[key]["targets"]:
                    by_pkg[key]["targets"].append(target)
        # Deduplicate patches that appear across multiple packages
        if patch["name"] not in by_pkg[key]["patches"]:
            by_pkg[key]["patches"][patch["name"]] = patch


def slug(text):
    """Build a stable app anchor, e.g. 'VTVGo vn.vtv.vtvgo' -> vtvgo-vnvtvvtvgo."""
    stripped = re.sub(r"[^\w\s]", "", text.lower())
    return re.sub(r"[^a-z0-9]+", "-", stripped).strip("-")


def patches_table(patches):
    """Render a sorted two-column markdown table of patches."""
    rows = ["| Patch | Details |", "|---|---|"]
    for p in sorted(patches, key=lambda x: x["name"].lower()):
        desc = (p.get("description") or "").replace("\n", "<br>").replace("|", "\\|")
        options = p.get("options") or []
        if options:
            # Show only option titles, inline under the description
            parts = [opt.get("title") or opt.get("key") or "" for opt in options]
            desc += f"<br><sub>Options: {', '.join(parts)}</sub>"
        name = p["name"].replace("|", "\\|")
        rows.append(f"| **{name}** | {desc} |")
    return "\n".join(rows)


def versions_line(targets):
    """Render the supported versions as a single line.
    Experimental versions get a 🧪 prefix; target descriptions are kept inline.
    """
    parts = []
    seen = set()
    for t in targets:
        ver = t.get("version")
        if ver is None:
            continue
        label = f"`{ver}`"
        if t.get("isExperimental"):
            label = f"🧪 {label}"
        desc = (t.get("description") or "").replace("\n", " ").strip()
        if desc:
            label = f"{label} ({desc})"
        # The same version can appear in several Compatibility entries
        # (e.g. XAPK and APKS builds differing only in minSdk); list it once.
        if label not in seen:
            seen.add(label)
            parts.append(label)
    return f"**Supported versions:** {', '.join(parts)}" if parts else ""


def build_content():
    """Build the full generated patches section, one heading per app."""
    sections = []

    # One section per app, sorted alphabetically by app name
    for entry in sorted(by_pkg.values(), key=lambda e: e["name"].lower()):
        patches   = list(entry["patches"].values())
        anchor_id = slug(f"{entry['name']} {entry['pkg']}")
        block = [
            f'<a id="{anchor_id}"></a>',
            "",
            f"## {entry['icon']} {entry['name']} ({entry['pkg']})",
            "",
        ]
        versions = versions_line(entry["targets"])
        if versions:
            block += [versions, ""]
        block.append(patches_table(patches))
        sections.append("\n".join(block))

    # Universal patches (no specific app)
    if universal:
        sections.append("\n".join([
            "## Universal",
            "",
            patches_table(list(universal.values())),
        ]))

    return "\n\n---\n\n".join(sections)


# Build the standalone document
raw_ver = data["version"]
# Strip leading "v" if present
ver   = raw_ver.lstrip("v")
total = sum(len(e["patches"]) for e in by_pkg.values()) + len(universal)

header = (
    "# Patches\n\n"
    f"> Generated from `patches-list.json` — **v{ver}** (`{branch}`) · "
    f"**{total} patches** across **{len(by_pkg)} apps** · "
    f"back to [README]({REPO_PREFIX}README.md)\n\n"
    "---\n\n"
)

content = build_content()

output_path.write_text(header + content + "\n", encoding="utf-8")
print(f"Wrote {output_path} (v{ver}, branch={branch}, {total} patches)")
