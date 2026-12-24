#!/usr/bin/env python3
"""
Generates the patches section of README.md from patches-list.json
and injects it between <!-- PATCHES_START --> / <!-- PATCHES_END --> markers.

The README section is a compact one-row-per-app index table. PATCHES.md is
a Bettercord-style single table: version + totals, risk legend and one row
per patch with Risk, Default and Description (option summaries inline).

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
INCLUDE_APP_ICONS = False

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

if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

owner, repo = repo_full.split("/", 1)

# Redirects /<package name> to the Play Store icon of the app, a 404 if the Play Store does not have it.
PLAY_STORE_ICON_URL = "https://publicmetadata.co.uk"

# Icon of apps the Play Store does not have. Relative to README.md and PATCHES.md.
BLANK_ICON_PATH = ".github/assets/blank-app-icon.svg"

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


def app_icon(package_name, size, *, inline=False):
    """Icon of the app, the "universal" override for the universal patches (no package
    name), or an empty string if icons are off or there is no icon.

    The alt text is empty because the app name is always next to the icon.
    """
    if not INCLUDE_APP_ICONS:
        return ""
    src = icons.get(package_name) if package_name else ICON_OVERRIDES.get("universal")
    if not src:
        return ""
    # GitHub preserves this attribute when rendering inline images.
    alignment = ' align="absmiddle"' if inline else ""
    return f'<img src="{escape(src)}" width="{size}" height="{size}"{alignment} alt="">'


class _NoRedirectHandler(urllib.request.HTTPRedirectHandler):
    """Makes a redirect raise an HTTPError instead of being followed."""

    def redirect_request(self, *args, **kwargs):
        return None


_no_redirect_opener = urllib.request.build_opener(_NoRedirectHandler)


def icon_api_status(url):
    """HTTP status of the icon API for a URL, or None if the request failed."""
    # Cloudflare rejects the default Python user agent with a 403.
    request = urllib.request.Request(
        url, method="HEAD", headers={"User-Agent": "patches-readme-generator"}
    )
    try:
        with _no_redirect_opener.open(request, timeout=15) as response:
            return response.status
    except urllib.error.HTTPError as ex:
        # Redirects and error responses are raised, the status is the result.
        return ex.code
    except OSError as ex:
        # Network failures, including timeouts.
        sys.stderr.write(f"Icon lookup failed for {url}: {ex}\n")
        return None


def existing_icons(readme_text):
    """Icon of each package in the README index table, keyed by package name."""
    found = {}
    for line in readme_text.splitlines():
        img = re.search(r'<img src="([^"]*)"', line)
        package = re.search(r"\[`([^`]+)`\]\(https://play\.google\.com/", line)
        if img and package:
            found[unescape(package.group(1))] = unescape(img.group(1))
    return found


def resolve_icon(package_name, existing):
    """Icon of an app, or None if it could not be looked up.

    An icon in ICON_OVERRIDES is always used. Otherwise an icon already in the README
    is kept without a lookup: a verified icon, an icon added by hand, or the blank
    icon of an app the icon API does not have. Only apps without an icon are looked
    up, and None leaves the app without an icon so the next run looks it up again.
    """
    override = ICON_OVERRIDES.get(package_name)
    if override:
        return override

    current = existing.get(package_name)
    if current:
        return current

    api_url = f"{PLAY_STORE_ICON_URL}/{package_name}"
    status = icon_api_status(api_url)
    if status is not None and 300 <= status < 400:
        print(f"Found icon for {package_name}")
        return api_url
    if status == 404:
        print(f"No icon for {package_name}, using the blank icon")
        return BLANK_ICON_PATH

    # Other statuses, such as a Cloudflare 403 or a server error, may be temporary.
    sys.stderr.write(f"Icon lookup failed for {package_name} (HTTP {status}), will retry next run\n")
    return None


def resolve_icons(package_names, existing):
    """Icon of each package, missing icons looked up in parallel."""
    with ThreadPoolExecutor(max_workers=8) as executor:
        resolved = executor.map(lambda name: resolve_icon(name, existing), package_names)
        return dict(zip(package_names, resolved))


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


def total_options_label():
    """Total option count across every listed patch."""
    return f"**{count_label(total_options, 'option', 'options')}**"


def totals_label():
    """Total patch, option and app counts."""
    return (
        f"**{count_label(total, 'patch', 'patches')}** · "
        f"{total_options_label()} across "
        f"**{count_label(len(sorted_packages), 'app', 'apps')}**"
    )


def option_count(patches):
    """Number of options declared by a collection of patches."""
    return sum(len(patch.get("options") or []) for patch in patches)


def clean_description(text):
    """Collapse all whitespace in a description into single spaces."""
    return re.sub(r"\s+", " ", (text or "")).strip()


def markdown_cell(text):
    """Escape HTML and markdown table syntax for use inside a table cell."""
    text = escape(text, quote=False)
    return text.replace("|", "\\|").replace("\n", "<br>")


def option_titles(options):
    """All option titles in declaration order, escaped for a markdown table cell."""
    titles = [opt.get("title") or opt.get("key") or "" for opt in options or []]
    return [markdown_cell(clean_description(title)) for title in titles if title]


def options_cell(options):
    """Render every option title in the Options column, in the style of Morphe Patches."""
    titles = option_titles(options)
    return "<br>".join(f"• {title}" for title in titles) if titles else ""


def option_default_label(option):
    """Human-readable default: On/Off for booleans, the matching choice label for enums."""
    values = option.get("values") or {}
    default = option.get("default")
    type_name = str(option.get("type") or "").lower()
    if values and "boolean" not in type_name:
        for label, value in values.items():
            if str(value) == str(default):
                return markdown_cell(clean_description(str(label)))
        return "—"
    if isinstance(default, bool) or "boolean" in type_name:
        return "On" if default is True else ("Off" if default is False else "—")
    if default is None:
        return "—"
    return markdown_cell(clean_description(str(default)))


def option_choices(option):
    """Allowed enum labels for a choice option, or an empty string."""
    values = option.get("values") or {}
    type_name = str(option.get("type") or "").lower()
    if not values or "boolean" in type_name:
        return ""
    return ", ".join(markdown_cell(clean_description(str(label))) for label in values.keys())


def patches_table(patches):
    """Render a sorted markdown table of patches with description and every option title."""
    rows = [
        f"| Patch | Description | Options ({option_count(patches)}) |",
        "|---|---|---|",
    ]

    for patch in sorted(patches, key=lambda p: p["name"]):
        description = clean_description(patch.get("description") or "")
        options = options_cell(patch.get("options") or [])
        rows.append(f"| **{markdown_cell(patch['name'])}** | {markdown_cell(description)} | {options} |")

    return "\n".join(rows)


def patch_options_table(patches):
    """Render full option documentation: title, key, default, description and choices."""
    rows = [
        "| Option | Key | Default | Description |",
        "|---|---|---|---|",
    ]
    has_options = False
    for patch in sorted(patches, key=lambda p: p["name"]):
        for option in patch.get("options") or []:
            has_options = True
            title = markdown_cell(clean_description(option.get("title") or option.get("key") or ""))
            key = markdown_cell(str(option.get("key") or ""))
            default = option_default_label(option)
            description = clean_description(option.get("description") or "")
            choices = option_choices(option)
            if choices:
                description = f"{description} Choices: {choices}.".strip()
            rows.append(
                f"| **{title}** | `{key}` | {default} | {markdown_cell(description)} |"
            )
    return "\n".join(rows) if has_options else ""


def options_reference(patches):
    """Per-patch option reference blocks for PATCHES.md."""
    blocks = []
    for patch in sorted(patches, key=lambda p: p["name"]):
        options = patch.get("options") or []
        if not options:
            continue
        blocks.append(f"### {patch['name']} options ({len(options)})")
        blocks.append("")
        blocks.append(patch_options_table([patch]))
        blocks.append("")
    return "\n".join(blocks).rstrip()


def versions_line(targets):
    """Render supported versions as compact inline code badges."""
    labels = version_labels(targets)
    if not labels:
        return ""
    return "**Supported versions:** " + " ".join(f"`{escape(label)}`" for label in labels)


def index_row(index, app_name, package_name, count, options_count, labels):
    """One row of the compact README index table."""
    app_cell = f"[**{markdown_cell(app_name)}**](PATCHES.md#{app_anchor(app_name, package_name)})"
    icon = app_icon(package_name, 24, inline=True)
    if icon:
        app_cell = f"{icon} {app_cell}"
    version_cell = ", ".join(f"`{escape(label)}`" for label in labels) if labels else "—"
    package_cell = (
        f"[`{escape(package_name, quote=False)}`]({play_store_link(package_name)})"
        if package_name
        else "—"
    )
    return f"| {index} | {app_cell} | {count} | {options_count} | {version_cell} | {package_cell} |"


def build_readme_section():
    """Build the compact app index table for the README."""
    lines = [
        f"> **[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;`{branch}`&nbsp;&nbsp;&middot;&nbsp;&nbsp;"
        f"{totals_label()}"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)",
        "",
        "| # | App | Patches | Options | Version | Package |",
        "|---|---|---|---|---|---|",
    ]

    for index, entry in enumerate(sorted_packages, start=1):
        patches = list(entry["patches"].values())
        lines.append(
            index_row(
                index,
                entry["name"],
                entry["package"],
                len(patches),
                option_count(patches),
                version_labels(entry["targets"]),
            )
        )

    if universal:
        universal_patches = list(universal.values())
        lines.append(
            index_row(
                len(sorted_packages) + 1,
                "Universal",
                "",
                len(universal_patches),
                option_count(universal_patches),
                [],
            )
        )

    return "\n".join(lines)


def icon_lines(package_name):
    """Icon below an app section heading, or nothing if there is no icon.

    Not in the heading, which would change its anchor.
    """
    icon = app_icon(package_name, 48)
    return [icon, ""] if icon else []


def option_summary(option):
    """One concise per-option fragment for the Bettercord-style PATCHES.md table."""
    title = clean_description(str(option.get("title") or option.get("key") or ""))
    values = option.get("values")
    default = option.get("default")
    if isinstance(values, dict) and values:
        choices = [clean_description(str(v)) for v in values.keys()]
        return f"{title}: " + " / ".join(choices)
    if isinstance(default, bool):
        return f"{title} (on/off)"
    return f"{title} (text)"


def options_summary(options):
    parts = [option_summary(o) for o in options or [] if (o.get("title") or o.get("key"))]
    return ("Options: " + "; ".join(parts) + ".") if parts else ""


def build_patches_doc():
    """Build a Bettercord-style PATCHES.md: version, totals, risk legend and one 4-column table."""
    patches = data["patches"]
    package_name = ""
    versions = []
    for entry in sorted_packages:
        package_name = entry["package"]
        for t in entry["targets"]:
            v = t.get("version")
            if v and v not in versions:
                versions.append(v)
        if package_name:
            break
    target_versions = ", ".join(f"`{v}`" for v in versions)
    target = f"`{package_name}`" + (f" (Snapchat Android {target_versions})" if target_versions else "")
    lines = [
        f"# ChapChap Patches (`v{ver}`)",
        "",
        f"Total patches: **{len(patches)}** \u2014 target app: {target}. Options: **{total_options}**.",
        "",
        "> Risk legend: **Safe** (local UI/QoL/privacy/tools), **Client-Only** (visible only on "
        "your device or local unlock), **Account Risk** (spoofs client state, changes outgoing "
        "requests, or touches sensitive API actions; review before enabling).",
        "",
        "| Patch | Risk | Default | Description |",
        "| --- | --- | --- | --- |",
    ]
    for patch in patches:
        name = str(patch.get("name", "")).replace("|", "\\|")
        desc = clean_description(patch.get("description") or "")
        low = desc.lower()
        if low.startswith("account risk:"):
            risk = "Account Risk"
        elif low.startswith("client-only:"):
            risk = "Client-Only"
        else:
            risk = "Safe"
        default = "On" if patch.get("default", True) else "Off"
        summary = options_summary(patch.get("options") or [])
        if summary:
            if desc and desc[-1] not in ".!?":
                desc += "."
            desc = (desc + " " + summary).strip()
        lines.append(f"| `{name}` | {risk} | {default} | {desc.replace('|', chr(92) + '|')} |")
    lines.append("")
    return "\n".join(lines)


# Build and inject.
raw_ver = data["version"]
ver = raw_ver.lstrip("v")
total = sum(len(entry["patches"]) for entry in by_pkg.values()) + len(universal)
total_options = (
    sum(option_count(list(entry["patches"].values())) for entry in by_pkg.values())
    + option_count(list(universal.values()))
)
sorted_packages = sorted(by_pkg.values(), key=lambda entry: entry["name"].lower())

readme = readme_path.read_text(encoding="utf-8")

# Replace the template links if present.
readme = readme.replace(
    "https://morphe.software/add-source?github=xyz-user/xyz-patches",
    f"https://morphe.software/add-source?github={repo_full}",
)
readme = readme.replace("https://github.com/xyz-user/xyz-patches", f"https://github.com/{repo_full}")

icons = (
    resolve_icons(
        # The same package can be listed for more than one form factor.
        list(dict.fromkeys(entry["package"] for entry in sorted_packages)),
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
    f"(v{ver}, branch={branch}, {total} patches, {total_options} options, {len(sorted_packages)} apps)"
)