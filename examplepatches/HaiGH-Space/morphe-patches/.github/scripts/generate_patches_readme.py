#!/usr/bin/env python3
"""
Generates the patches section of README.md from patches-list.json
and injects it between <!-- PATCHES_START --> / <!-- PATCHES_END --> markers.

The README section is a compact one-row-per-app index table. The full
per-patch details are written to PATCHES.md, where each app gets its own
`## App (package)` heading so anchors are unique and deep links work.

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md] [PATCHES.md]
"""

import json
import re
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from html import escape, unescape
from pathlib import Path

#
# Add the Play Store app icons to the generated README and PATCHES.md.
# Set this to true if you want to display app icons in your readme patches list.
#
INCLUDE_APP_ICONS = True

#
# Icons to use instead of the Play Store icon, keyed by package name.
# Add an icon here for apps that have no icon, such as apps not on the Play Store,
# or to replace an icon. The icon can be a URL, or a path relative to README.md
# and PATCHES.md such as ".github/assets/my-app-icon.svg".
# The "universal" entry is the icon of the universal patches.
#
ICON_OVERRIDES = {
    "universal": ".github/assets/universal-icon.svg",
    # "com.example.app": "https://example.com/icon.png",
}


if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [README] [PATCHES]")
    sys.exit(1)

repo_full = sys.argv[1]
branch = sys.argv[2]
json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
patches_path = Path(sys.argv[5]) if len(sys.argv) > 5 else Path("PATCHES.md")


def load_patches_list():
    if not json_path.exists():
        sys.stderr.write(f"Error: {json_path} does not exist. Run ./gradlew generatePatchesList first.\n")
        sys.exit(1)

    try:
        return json.loads(json_path.read_text(encoding="utf-8"))
    except json.JSONDecodeError as err:
        sys.stderr.write(f"Error parsing {json_path}: {err}\n")
        sys.exit(1)


def fetch_play_store_icon(pkg):
    if pkg in ICON_OVERRIDES or pkg == "universal":
        return None

    url = f"https://play.google.com/store/apps/details?id={pkg}&hl=en"
    headers = {"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"}

    try:
        req = urllib.request.Request(url, headers=headers)
        with urllib.request.urlopen(req, timeout=10) as resp:
            html = resp.read().decode("utf-8", errors="replace")

        # og:image is usually the high-res app icon on Play Store pages.
        match = re.search(r'<meta\s+property="og:image"\s+content="([^"]+)"', html)
        if match:
            icon_url = unescape(match.group(1))
            # Clean up Google image URL params for a clean 48x48 icon
            icon_url = re.sub(r"=s\d+.*$", "=s96-rw", icon_url)
            return icon_url
    except (urllib.error.URLError, TimeoutError, re.error):
        pass

    return None


def resolve_icons(packages, existing_icons):
    icons = {}
    missing = []

    for pkg in packages:
        if pkg in ICON_OVERRIDES:
            icons[pkg] = ICON_OVERRIDES[pkg]
        elif pkg in existing_icons:
            icons[pkg] = existing_icons[pkg]
        else:
            missing.append(pkg)

    if missing:
        print(f"Fetching icons from Play Store for {len(missing)} apps...")
        with ThreadPoolExecutor(max_workers=5) as executor:
            results = executor.map(fetch_play_store_icon, missing)
            for pkg, icon in zip(missing, results):
                if icon:
                    icons[pkg] = icon

    return icons


def existing_icons(content):
    icons = {}
    for match in re.finditer(r'<img\s+src="([^"]+)"[^>]*alt="([^"]+)"', content):
        src, alt = match.groups()
        if alt != "app-icon":
            icons[alt] = src
    return icons


def group_patches_by_package(data):
    by_pkg = {}
    universal = []

    for patch in data.get("patches", []):
        compats = patch.get("compatiblePackages")
        if compats is None:
            universal.append(patch)
            continue

        for compat in compats:
            pkg = compat["packageName"]
            if pkg not in by_pkg:
                by_pkg[pkg] = {
                    "name": compat.get("name") or pkg,
                    "description": compat.get("description"),
                    "apkFileType": compat.get("apkFileType"),
                    "appIconColor": compat.get("appIconColor"),
                    "signatures": compat.get("signatures"),
                    "formFactor": compat.get("formFactor"),
                    "patches": [],
                    "targets": compat.get("targets", []),
                }
            elif not by_pkg[pkg].get("targets") and compat.get("targets"):
                by_pkg[pkg]["targets"] = compat.get("targets")

            by_pkg[pkg]["patches"].append(patch)

    return by_pkg, universal


def format_icon_html(src, alt="app-icon"):
    return f'<img src="{escape(src)}" width="24" height="24" alt="{escape(alt)}" style="vertical-align: middle;">'


def format_app_cell(app_name, pkg, icon_url):
    name_escaped = escape(app_name)
    pkg_escaped = escape(pkg)

    if icon_url:
        icon_html = format_icon_html(icon_url, pkg)
        return f'{icon_html} **{name_escaped}**<br><code>{pkg_escaped}</code>'

    return f"**{name_escaped}**<br><code>{pkg_escaped}</code>"


def anchor_for_app(app_name, pkg):
    # Matches the slug GitHub generates for `## App Name (package.name)`
    raw = f"{app_name} ({pkg})" if pkg != "universal" else app_name
    slug = raw.lower()
    slug = re.sub(r"[^\w\s-]", "", slug)
    slug = re.sub(r"[\s_]+", "-", slug)
    return f"#{slug.strip('-')}"


def format_targets_summary(targets):
    if not targets:
        return "ALL"

    versions = [t["version"] for t in targets if t.get("version")]
    if not versions:
        return "ALL"

    if len(versions) == 1:
        return f"<code>{escape(versions[0])}</code>"

    return f"<code>{escape(versions[0])}</code> ... <code>{escape(versions[-1])}</code>"


def format_options_summary(options):
    if not options:
        return "-"

    items = []
    for opt in options:
        title = opt.get("title") or opt["key"]
        req = " *(required)*" if opt.get("required") else ""
        items.append(f"<code>{escape(opt['key'])}</code> ({escape(title)}){req}")

    return ", ".join(items)


def build_readme_section(expanded=False):
    data = load_patches_list()
    raw_ver = data.get("version", "unknown")
    ver = raw_ver.lstrip("v")
    by_pkg, universal = group_patches_by_package(data)

    all_packages = sorted(by_pkg.keys())
    if universal:
        all_packages.insert(0, "universal")

    cached_icons = {}
    if patches_path.exists():
        cached_icons.update(existing_icons(patches_path.read_text(encoding="utf-8")))
    cached_icons.update(existing_icons(readme_path.read_text(encoding="utf-8")))

    icons = resolve_icons(all_packages, cached_icons) if INCLUDE_APP_ICONS else {}

    app_count = len(by_pkg)
    total_patches = sum(len(info["patches"]) for info in by_pkg.values()) + len(universal)

    lines = [
        f"**{app_count} apps · {total_patches} patches** (`v{ver}`) — [Full patch details & options →](PATCHES.md)",
        "",
    ]

    if not expanded:
        lines.extend([
            "<details>",
            f"<summary>View all supported apps ({app_count})</summary>",
            "",
        ])

    lines.extend([
        "| App | Patches |",
        "| :--- | :---: |",
    ])

    if universal:
        anchor = anchor_for_app("Universal Patches", "universal")
        icon_url = icons.get("universal")
        if icon_url:
            icon_html = format_icon_html(icon_url, "universal")
            app_cell = f"{icon_html} [**Universal Patches**](PATCHES.md{anchor})"
        else:
            app_cell = f"[**Universal Patches**](PATCHES.md{anchor})"

        lines.append(f"| {app_cell} | {len(universal)} |")

    sorted_pkg_items = sorted(by_pkg.items(), key=lambda item: item[1]["name"].lower())

    for pkg, info in sorted_pkg_items:
        app_name = info["name"]
        patch_count = len(info["patches"])
        anchor = anchor_for_app(app_name, pkg)

        icon_url = icons.get(pkg)
        if icon_url:
            icon_html = format_icon_html(icon_url, pkg)
            app_cell = f"{icon_html} [**{escape(app_name)}**](PATCHES.md{anchor})"
        else:
            app_cell = f"[**{escape(app_name)}**](PATCHES.md{anchor})"

        lines.append(f"| {app_cell} | {patch_count} |")

    if not expanded:
        lines.extend([
            "",
            "</details>",
        ])

    return "\n".join(lines)


def build_patches_doc():
    data = load_patches_list()
    ver = data.get("version", "unknown")
    by_pkg, universal = group_patches_by_package(data)

    all_packages = sorted(by_pkg.keys())
    if universal:
        all_packages.insert(0, "universal")

    icons = resolve_icons(all_packages, existing_icons(patches_path.read_text(encoding="utf-8"))) if INCLUDE_APP_ICONS else {}

    lines = [
        "# 🧩 Patches Reference",
        "",
        f"> Automatically generated for **v{ver}** from `patches-list.json`. Do not edit by hand.",
        "",
    ]

    if universal:
        icon_url = icons.get("universal")
        header = f"## Universal Patches"
        if icon_url:
            header += f' <img src="{escape(icon_url)}" width="28" height="28" alt="universal" style="vertical-align: middle;">'
        lines.append(header)
        lines.append("")
        lines.append("Patches that apply to any package.")
        lines.append("")

        for patch in universal:
            lines.append(f"### {escape(patch.get('name', 'Unnamed'))}")
            if patch.get("description"):
                lines.append(f"*{escape(patch['description'])}*")
                lines.append("")
            lines.append(f"- **Default**: `{patch.get('default', True)}`")
            if patch.get("category"):
                lines.append(f"- **Category**: `{escape(patch['category'])}`")
            opts = patch.get("options", [])
            if opts:
                lines.append(f"- **Options**: {format_options_summary(opts)}")
            lines.append("")

    sorted_pkg_items = sorted(by_pkg.items(), key=lambda item: item[1]["name"].lower())

    for pkg, info in sorted_pkg_items:
        app_name = info["name"]
        icon_url = icons.get(pkg)

        header = f"## {escape(app_name)} (`{escape(pkg)}`)"
        if icon_url:
            header += f' <img src="{escape(icon_url)}" width="28" height="28" alt="{escape(pkg)}" style="vertical-align: middle;">'

        lines.append(header)
        lines.append("")

        if info.get("description"):
            lines.append(f"*{escape(info['description'])}*")
            lines.append("")

        targets = info.get("targets", [])
        if targets:
            versions = [t["version"] for t in targets if t.get("version")]
            if versions:
                v_str = ", ".join(f"`{v}`" for v in versions)
                lines.append(f"**Supported Versions**: {v_str}")
                lines.append("")

        lines.append("### Patches")
        lines.append("")

        for patch in info["patches"]:
            p_name = patch.get("name", "Unnamed")
            lines.append(f"#### {escape(p_name)}")
            if patch.get("description"):
                lines.append(f"*{escape(patch['description'])}*")
                lines.append("")
            lines.append(f"- **Default**: `{patch.get('default', True)}`")
            if patch.get("category"):
                lines.append(f"- **Category**: `{escape(patch['category'])}`")
            opts = patch.get("options", [])
            if opts:
                lines.append(f"- **Options**: {format_options_summary(opts)}")

            lines.append("")

    return "\n".join(lines)


data = load_patches_list()
ver = data.get("version", "unknown")
raw_ver = data.get("version", "unknown")
by_pkg, universal = group_patches_by_package(data)
ver = raw_ver.lstrip("v")
total = sum(len(entry["patches"]) for entry in by_pkg.values()) + len(universal)
sorted_packages = sorted(by_pkg.items(), key=lambda item: item[1]["name"].lower())

readme = readme_path.read_text(encoding="utf-8")

readme = re.sub(
    r"https://github\.com/[^/\s]+/([^/\s]+-patches)",
    rf"https://github.com/{repo_full}",
    readme,
)
readme = readme.replace(
    "https://morphe.software/add-source?github=xyz-user/xyz-patches",
    f"https://morphe.software/add-source?github={repo_full}",
)
readme = readme.replace("https://github.com/xyz-user/xyz-patches", f"https://github.com/{repo_full}")

icons = (
    resolve_icons(
        # The same package can be listed for more than one form factor.
        list(dict.fromkeys(pkg for pkg, _ in sorted_packages)),
        existing_icons(readme),
    )
    if INCLUDE_APP_ICONS
    else {}
)

# EXPANDED has no effect, but the README of older projects can still have it.
START_PATTERN = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
END_MARKER = "<!-- PATCHES_END -->"

marker_match = re.search(START_PATTERN, readme)

if not marker_match and END_MARKER not in readme:
    # Both markers were removed, so the README patches list is updated by hand.
    readme_path.write_text(readme, encoding="utf-8")
    patches_path.write_text(build_patches_doc(), encoding="utf-8")
    print(f"No patches list markers in {readme_path}, only wrote {patches_path}")
    sys.exit(0)

if not marker_match or END_MARKER not in readme:
    # Only one marker is present. Print to stdout so CI can catch the issue.
    print(build_readme_section())
    sys.stderr.write(
        f"Markers <!-- PATCHES_START --> / {END_MARKER} not found in {readme_path}. "
        "Printed to stdout instead.\n"
    )
    sys.exit(1)

actual_start = marker_match.group(0)
is_expanded = "EXPANDED" in actual_start

generated = build_readme_section(expanded=is_expanded)
# A function replacement inserts the section as is: a string replacement would treat
# backslashes in it (e.g. in an app name) as regex escapes.
new_readme = re.sub(
    rf"{START_PATTERN}.*?{re.escape(END_MARKER)}",
    lambda _: f"{actual_start}\n{generated}\n{END_MARKER}",
    readme,
    flags=re.DOTALL,
)
readme_path.write_text(new_readme, encoding="utf-8")
patches_path.write_text(build_patches_doc(), encoding="utf-8")
print(
    f"Injected patches section into {readme_path} and wrote {patches_path} "
    f"(v{ver}, branch={branch}, {total} patches, {len(sorted_packages)} apps)"
)
