#!/usr/bin/env python3
"""
Generates the patches section of README.md from patches-list.json
and injects it between <!-- PATCHES_START --> / <!-- PATCHES_END --> markers.

The README section has an "All apps" table with one row per app and its highlights,
then a section for each app with a table of its patches. Each app section has an
`#### App (package)` heading so anchors are unique and deep links work.

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md]
"""

import json
import re
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from html import escape, unescape
from pathlib import Path

from app_versions import date_label, latest_label, release_dates

#
# Add the Play Store app icons to the generated README.
# Set this to true if you want to display app icons in your readme patches list.
#
INCLUDE_APP_ICONS = True

#
# Icons to use instead of the Play Store icon, keyed by package name.
# Add an icon here for apps that have no icon, such as apps not on the Play Store,
# or to replace an icon. The icon can be a URL, or a path relative to README.md
# such as ".github/assets/my-app-icon.svg".
# The "universal" entry is the icon of the universal patches.
#
ICON_OVERRIDES = {
    "universal": ".github/assets/universal-icon.svg",
    # "com.example.app": "https://example.com/icon.png",
}

#
# A few words on what the patches of each app do, keyed by package name.
# Shown in the "All apps" table. Apps without highlights show a dash.
#
HIGHLIGHTS = {
    "com.myfitnesspal.android": "Classic UI, hide ads",
    "com.yahoo.mobile.client.android.fantasyfootball": "Classic UI, hide ads and specific sports",
    "com.google.android.apps.chromecast.app": "Longer video event retention",
    "org.prowl.torque": "Modernization (modern SDK, arm64, edge-to-edge etc)",
    "org.prowl.torquefree": "Modernization, fix theme browser, hide ads",
}

#
# Patches left out of the README: setup patches that most people do not need to read
# about, and universal patches. Apps without other patches are left out too.
#
HIDDEN_PATCHES = {
    "Allow side-by-side install",
    "Clone app",
    "Custom app name",
    "GmsCore support",
    "Support cloned app sign-in",
}
INCLUDE_UNIVERSAL = False

# Source of the patches, to link each patch to its file.
PATCHES_SOURCE = Path("patches/src/main/kotlin")


if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [README]")
    sys.exit(1)

repo_full = sys.argv[1]
branch = sys.argv[2]
json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")

if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

owner, repo = repo_full.split("/", 1)

# Redirects /<package name> to the Play Store icon of the app, a 404 if the Play Store does not have it.
PLAY_STORE_ICON_URL = "https://publicmetadata.co.uk"

# Icon of apps the Play Store does not have. Relative to README.md.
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
    if patch["name"] in HIDDEN_PATCHES:
        continue
    compatible_packages = patch.get("compatiblePackages")
    if not compatible_packages:
        if not INCLUDE_UNIVERSAL:
            continue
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


def version_labels(targets, package_name):
    """Supported versions of a package as markdown, experimental ones flagged, each followed
    by its release date in brackets if readme/release-dates.json has it."""
    labels = []
    for target in targets:
        version = target.get("version")
        if version is None:
            continue
        label = f"`{escape('experimental ' + version if target.get('isExperimental') else version)}`"
        released = release_dates().get(package_name, {}).get(version)
        if released:
            label += f" ({date_label(released)})"
        else:
            sys.stderr.write(f"No release date for {package_name} {version} in readme/release-dates.json\n")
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


def app_source_dirs(package_name):
    """Source folders of an app's patches: those whose Constants.kt names the package.
    The universal patches (no package) are in the "all" folder."""
    if not package_name:
        return [PATCHES_SOURCE / "app/morphe/patches/all"]
    return [
        constants.parent.parent
        for constants in PATCHES_SOURCE.glob("app/morphe/patches/*/shared/Constants.kt")
        if f'"{package_name}"' in constants.read_text(encoding="utf-8")
    ]


def patch_source(patch_name, package_name):
    """Path of the file that declares a patch, or None if it is not found."""
    declaration = re.compile(rf'^\s*name = "{re.escape(patch_name)}",?\s*$', re.MULTILINE)
    for folder in app_source_dirs(package_name):
        for path in sorted(folder.rglob("*.kt")):
            if declaration.search(path.read_text(encoding="utf-8")):
                return path.as_posix()
    return None


def patches_table(patches, package_name):
    """Render a sorted markdown table of patches with full descriptions."""
    rows = [
        "| Patch | Details |",
        "|---|---|",
    ]

    for patch in sorted(patches, key=lambda p: p["name"]):
        description = clean_description(patch.get("description") or "")
        details = markdown_cell(description) + options_summary(patch.get("options") or [])
        name = f"**{markdown_cell(patch['name'])}**"
        source = patch_source(patch["name"], package_name)
        if source:
            name = f"[{name}]({source})"
        rows.append(f"| {name} | {details} |")

    return "\n".join(rows)


def versions_line(targets, package_name):
    """Render supported versions as compact inline code badges."""
    labels = version_labels(targets, package_name)
    if not labels:
        return ""
    return "**Supported versions:** " + ", ".join(labels)


def index_row(index, app_name, package_name, count, labels, versions):
    """One row of the "All apps" table."""
    app_cell = f"[**{markdown_cell(app_name)}**](#{app_anchor(app_name, package_name)})"
    icon = app_icon(package_name, 24, inline=True)
    if icon:
        app_cell = f"{icon} {app_cell}"
    version_cell = ", ".join(labels) if labels else "—"
    package_cell = (
        f"[`{escape(package_name, quote=False)}`]({play_store_link(package_name)})"
        if package_name
        else "—"
    )
    highlights = markdown_cell(HIGHLIGHTS.get(package_name, "")) or "—"
    latest = latest_label(package_name, versions)
    return f"| {index} | {app_cell} | {highlights} | {count} | {version_cell} | {latest} | {package_cell} |"


def build_readme_section():
    """Build the "All apps" table and a patches table for each app."""
    lines = [
        f"> `{branch}`&nbsp;&nbsp;&middot;&nbsp;&nbsp;{totals_label()}",
        "",
        "### All apps",
        "",
        "| # | App | Highlights | Patches | Version | Latest | Package |",
        "|---|---|---|---|---|---|---|",
    ]

    for index, entry in enumerate(sorted_packages, start=1):
        patches = list(entry["patches"].values())
        lines.append(
            index_row(
                index,
                entry["name"],
                entry["package"],
                len(patches),
                version_labels(entry["targets"], entry["package"]),
                [target["version"] for target in entry["targets"] if target.get("version")],
            )
        )

    if universal:
        lines.append(index_row(len(sorted_packages) + 1, "Universal", "", len(universal), [], []))

    lines += ["", "### Patches by app", ""]

    for entry in sorted_packages:
        package_name = entry["package"]
        lines.append(f"#### {entry['name']} ({package_name})")
        lines.append("")
        lines.extend(icon_lines(package_name))
        versions = versions_line(entry["targets"], package_name)
        if versions:
            lines.append(versions)
            lines.append("")
        lines.append(patches_table(list(entry["patches"].values()), package_name))
        lines.append("")

    if universal:
        lines.append("#### Universal")
        lines.append("")
        lines.append("Patches for any app.")
        lines.append("")
        lines.append(patches_table(list(universal.values()), ""))
        lines.append("")

    return "\n".join(lines).rstrip()


def icon_lines(package_name):
    """Icon below an app section heading, or nothing if there is no icon.

    Not in the heading, which would change its anchor.
    """
    icon = app_icon(package_name, 48)
    return [icon, ""] if icon else []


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
    print(f"No patches list markers in {readme_path}, left the patches list as is")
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
print(
    f"Injected patches section into {readme_path} "
    f"(v{ver}, branch={branch}, {total} patches, {len(sorted_packages)} apps)"
)