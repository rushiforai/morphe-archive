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
from html import escape
from pathlib import Path


if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [README] [PATCHES]")
    sys.exit(1)

repo_full = sys.argv[1]
branch = sys.argv[2]
json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
patches_path = Path(sys.argv[5]) if len(sys.argv) > 5 else Path("PATCHES.md")

if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

owner, repo = repo_full.split("/", 1)

with open(json_path, encoding="utf-8") as f:
    data = json.load(f)


# App name suffix of each form factor. Mobile and unspecified have no suffix.
FORM_FACTORS = {
    "TV": "Android TV",
    "WEARABLE": "Wear OS",
    "AUTOMOTIVE": "Android Automotive",
}

# Group patches by package and form factor; patches with no compatiblePackages are universal.
# The same package name can be used by different apps for each form factor.
# JSON structure: compatiblePackages is a list of objects with
# { packageName, name, formFactor, targets: [{ version, isExperimental, description }] }
by_pkg = {}  # (packageName, form factor suffix) -> { name, package, patches, targets }
universal = {}

for patch in data["patches"]:
    compatible_packages = patch.get("compatiblePackages")
    if not compatible_packages:
        # Deduplicate universal patches by name.
        if patch["name"] not in universal:
            universal[patch["name"]] = patch
        continue

    for pkg_entry in compatible_packages:
        package_name = pkg_entry["packageName"]
        app_name = pkg_entry.get("name") or package_name
        suffix = FORM_FACTORS.get(pkg_entry.get("formFactor"))
        key = (package_name, suffix)
        if key not in by_pkg:
            by_pkg[key] = {
                "name": f"{app_name} ({suffix})" if suffix else app_name,
                "package": package_name,
                "patches": {},
                "targets": pkg_entry.get("targets") or [],
            }

        # Deduplicate patches that appear across multiple packages.
        if patch["name"] not in by_pkg[key]["patches"]:
            by_pkg[key]["patches"][patch["name"]] = patch


def anchor(name):
    """Convert a heading to a GitHub-compatible anchor slug (github-slugger rules).

    All characters except word characters, hyphens and spaces (dots, parens,
    slashes, etc.) are removed, then each space becomes a hyphen, so
    `## 1.1.1.1 (com.foo.bar)` anchors as `#1111-comfoobar`. Like GitHub, runs of
    hyphens are kept and nothing is trimmed: `## Foo - Bar` anchors as `#foo---bar`.
    """
    slug = re.sub(r"[^\w\- ]", "", name.lower())
    return slug.replace(" ", "-")


def play_store_link(package_name):
    """Generate Google Play Store URL from package name."""
    return f"https://play.google.com/store/apps/details?id={package_name}"


def app_anchor(app_name, package_name):
    """Unique anchor for an app section heading: `## Name (package)`, or `## Name`
    for the universal patches, which have no package."""
    return anchor(f"{app_name} ({package_name})" if package_name else app_name)


def version_labels(targets):
    """Supported version labels for a package, experimental ones flagged."""
    labels = []
    for target in targets:
        version = target.get("version")
        if version is None:
            continue
        label = f"experimental {version}" if target.get("isExperimental") else version
        labels.append(label)
    return labels


def count_label(count, singular, plural):
    """Count followed by its noun, such as "1 patch" or "2 patches"."""
    return f"{count} {singular if count == 1 else plural}"


def totals_label():
    """Total patch and app counts."""
    return (
        f"**{count_label(total, 'patch', 'patches')}** across "
        f"**{count_label(len(sorted_packages), 'app', 'apps')}**"
    )


def clean_description(text):
    """Collapse all whitespace in a description into single spaces."""
    return re.sub(r"\s+", " ", (text or "")).strip()


def markdown_cell(text):
    """Escape HTML and markdown table syntax for use inside a table cell."""
    text = escape(text, quote=False)
    return text.replace("|", "\\|").replace("\n", "<br>")


def options_summary(options, visible=3):
    """Render a compact options summary for a table details cell."""
    titles = [opt.get("title") or opt.get("key") for opt in options or []]
    titles = [title for title in titles if title]
    if not titles:
        return ""

    shown = titles[:visible]
    remaining = len(titles) - len(shown)
    summary = ", ".join(markdown_cell(clean_description(title)) for title in shown)
    if remaining > 0:
        summary += f", +{remaining} more"
    return f"<br><sub>Options: {summary}</sub>"


def patches_table(patches):
    """Render a sorted markdown table of patches with full descriptions."""
    rows = [
        "| Patch | Details |",
        "|---|---|",
    ]

    for patch in sorted(patches, key=lambda p: p["name"]):
        description = clean_description(patch.get("description") or "")
        details = markdown_cell(description) + options_summary(patch.get("options") or [])
        rows.append(f"| **{markdown_cell(patch['name'])}** | {details} |")

    return "\n".join(rows)


def versions_line(targets):
    """Render supported versions as compact inline code badges."""
    labels = version_labels(targets)
    if not labels:
        return ""
    return "**Supported versions:** " + " ".join(f"`{escape(label)}`" for label in labels)


def index_row(index, app_name, package_name, count, labels):
    """One row of the compact README index table."""
    app_cell = f"[**{markdown_cell(app_name)}**](PATCHES.md#{app_anchor(app_name, package_name)})"
    version_cell = ", ".join(f"`{escape(label)}`" for label in labels) if labels else "—"
    package_cell = (
        f"[`{escape(package_name, quote=False)}`]({play_store_link(package_name)})"
        if package_name
        else "—"
    )
    return f"| {index} | {app_cell} | {count} | {version_cell} | {package_cell} |"


def build_readme_section():
    """Build the compact app index table for the README."""
    lines = [
        f"> **[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;`{branch}`&nbsp;&nbsp;&middot;&nbsp;&nbsp;"
        f"{totals_label()}"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)",
        "",
        "| # | App | Patches | Version | Package |",
        "|---|---|---|---|---|",
    ]

    for index, entry in enumerate(sorted_packages, start=1):
        patches = list(entry["patches"].values())
        lines.append(
            index_row(
                index,
                entry["name"],
                entry["package"],
                len(patches),
                version_labels(entry["targets"]),
            )
        )

    if universal:
        lines.append(index_row(len(sorted_packages) + 1, "Universal", "", len(universal), []))

    return "\n".join(lines)


def build_patches_doc():
    """Build the full PATCHES.md reference with one section per app."""
    sections = [
        "# Patches",
        "",
        f"> Generated from `patches-list.json` — **v{ver}** (`{branch}`) · "
        f"{totals_label()} · "
        f"back to [README](README.md)",
        "",
        "---",
        "",
    ]

    for entry in sorted_packages:
        package_name = entry["package"]
        patches = list(entry["patches"].values())
        sections.append(f"## {entry['name']} ({package_name})")
        sections.append("")

        versions = versions_line(entry["targets"])
        if versions:
            sections.append(versions)
            sections.append("")

        sections.append(patches_table(patches))
        sections.append("")
        sections.append("---")
        sections.append("")

    if universal:
        sections.append("## Universal")
        sections.append("")
        sections.append(patches_table(list(universal.values())))
        sections.append("")

    return "\n".join(sections).rstrip() + "\n"


# Build and inject.
raw_ver = data["version"]
ver = raw_ver.lstrip("v")
total = sum(len(entry["patches"]) for entry in by_pkg.values()) + len(universal)
sorted_packages = sorted(by_pkg.values(), key=lambda entry: entry["name"].lower())

readme = readme_path.read_text(encoding="utf-8")

# Replace the template links if present.
readme = readme.replace(
    "https://morphe.software/add-source?github=xyz-user/xyz-patches",
    f"https://morphe.software/add-source?github={repo_full}",
)
readme = readme.replace("https://github.com/xyz-user/xyz-patches", f"https://github.com/{repo_full}")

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

generated = build_readme_section()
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