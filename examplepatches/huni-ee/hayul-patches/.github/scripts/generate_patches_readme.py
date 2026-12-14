#!/usr/bin/env python3

import json
import re
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from html import escape, unescape
from pathlib import Path

INCLUDE_APP_ICONS = False

ICON_OVERRIDES = {
    "universal": ".github/assets/universal-icon.svg",
}


if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [README] [PATCHES] [additional README ...]")
    sys.exit(1)

repo_full = sys.argv[1]
branch = sys.argv[2]
json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
patches_path = Path(sys.argv[5]) if len(sys.argv) > 5 else Path("PATCHES.md")
readme_paths = [readme_path, *map(Path, sys.argv[6:])]

if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

owner, repo = repo_full.split("/", 1)

PLAY_STORE_ICON_URL = "https://publicmetadata.co.uk"

BLANK_ICON_PATH = ".github/assets/blank-app-icon.svg"

with open(json_path, encoding="utf-8") as f:
    data = json.load(f)


by_pkg = {}
universal = {}

for patch in data["patches"]:
    compatible_packages = patch.get("compatiblePackages")
    if not compatible_packages:
        if patch["name"] not in universal:
            universal[patch["name"]] = patch
        continue

    for pkg_entry in compatible_packages:
        package_name = pkg_entry["packageName"]
        app_name = pkg_entry.get("name") or package_name
        if package_name not in by_pkg:
            by_pkg[package_name] = {
                "name": app_name,
                "patches": {},
                "targets": pkg_entry.get("targets", []),
            }

        if patch["name"] not in by_pkg[package_name]["patches"]:
            by_pkg[package_name]["patches"][patch["name"]] = patch


def anchor(name):
    slug = re.sub(r"\s+", "-", name.lower())
    slug = re.sub(r"[^\w\-]+", "", slug)
    slug = re.sub(r"-+", "-", slug)
    return slug.strip("-")


def play_store_link(package_name):
    return f"https://play.google.com/store/apps/details?id={package_name}"


def app_icon(package_name, size):
    if not INCLUDE_APP_ICONS:
        return ""
    src = icons.get(package_name) if package_name else ICON_OVERRIDES.get("universal")
    if not src:
        return ""
    return f'<img src="{escape(src)}" width="{size}" height="{size}" alt="">'


class _NoRedirectHandler(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args, **kwargs):
        return None


_no_redirect_opener = urllib.request.build_opener(_NoRedirectHandler)


def icon_api_status(url):
    request = urllib.request.Request(
        url, method="HEAD", headers={"User-Agent": "patches-readme-generator"}
    )
    try:
        with _no_redirect_opener.open(request, timeout=15) as response:
            return response.status
    except urllib.error.HTTPError as ex:
        return ex.code
    except OSError as ex:
        sys.stderr.write(f"Icon lookup failed for {url}: {ex}\n")
        return None


def existing_icons(readme_text):
    found = {}
    for line in readme_text.splitlines():
        img = re.search(r'<img src="([^"]*)"', line)
        package = re.search(r"\[`([^`]+)`\]\(https://play\.google\.com/", line)
        if img and package:
            found[unescape(package.group(1))] = unescape(img.group(1))
    return found


def resolve_icon(package_name, existing):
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

    sys.stderr.write(f"Icon lookup failed for {package_name} (HTTP {status}), will retry next run\n")
    return None


def resolve_icons(package_names, existing):
    with ThreadPoolExecutor(max_workers=8) as executor:
        resolved = executor.map(lambda name: resolve_icon(name, existing), package_names)
        return dict(zip(package_names, resolved))


def app_anchor(app_name, package_name):
    return anchor(f"{app_name} ({package_name})")


def version_labels(targets):
    labels = []
    for target in targets:
        version = target.get("version")
        if version is None:
            continue
        label = f"experimental {version}" if target.get("isExperimental") else version
        labels.append(label)
    return labels


def clean_description(text):
    return re.sub(r"\s+", " ", (text or "")).strip()


def markdown_cell(text):
    text = escape(text, quote=False)
    return text.replace("|", "\\|").replace("\n", "<br>")


def options_summary(options, visible=3):
    titles = [opt.get("title") or opt.get("key") for opt in options or []]
    titles = [title for title in titles if title]
    if not titles:
        return ""

    shown = titles[:visible]
    remaining = len(titles) - len(shown)
    summary = ", ".join(escape(title, quote=False) for title in shown)
    if remaining > 0:
        summary += f", +{remaining} more"
    return f"<br><sub>Options: {summary}</sub>"


def patches_table(patches):
    rows = [
        "| Patch | Details |",
        "|---|---|",
    ]

    for patch in sorted(patches, key=lambda p: p["name"]):
        description = clean_description(patch.get("description") or "")
        details = markdown_cell(description) + options_summary(patch.get("options") or [])
        rows.append(f"| **{escape(patch['name'], quote=False)}** | {details} |")

    return "\n".join(rows)


def versions_line(targets):
    labels = version_labels(targets)
    if not labels:
        return ""
    return "**Supported versions:** " + " ".join(f"`{escape(label)}`" for label in labels)


def index_row(index, app_name, package_name, count, labels):
    app_cell = f"[**{escape(app_name, quote=False)}**](PATCHES.md#{app_anchor(app_name, package_name)})"
    icon = app_icon(package_name, 24)
    if icon:
        app_cell = f"{icon} {app_cell}"
    version_cell = ", ".join(f"`{escape(label)}`" for label in labels) if labels else "—"
    package_cell = (
        f"[`{escape(package_name, quote=False)}`]({play_store_link(package_name)})"
        if package_name
        else "—"
    )
    return f"| {index} | {app_cell} | {count} | {version_cell} | {package_cell} |"


def build_readme_section(header):
    lines = [
        f"> **[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver})** · "
        f"`{branch}` · [PATCHES.md](PATCHES.md)",
        "",
        header,
        "|---|---|---|---|---|",
    ]

    for index, (package_name, entry) in enumerate(sorted_packages, start=1):
        patches = list(entry["patches"].values())
        lines.append(
            index_row(
                index,
                entry["name"],
                package_name,
                len(patches),
                version_labels(entry["targets"]),
            )
        )

    if universal:
        lines.append(index_row(len(sorted_packages) + 1, "Universal", "", len(universal), []))

    return "\n".join(lines)


def icon_lines(package_name):
    icon = app_icon(package_name, 48)
    return [icon, ""] if icon else []


def build_patches_doc():
    sections = [
        "# Patches",
        "",
        f"> Generated from `patches-list.json` — **v{ver}** (`{branch}`) · "
        f"**{total} patches** across **{len(sorted_packages)} apps** · "
        "[Korean](README.md) · [English](README.en.md)",
        "",
        "---",
        "",
    ]

    for package_name, entry in sorted_packages:
        patches = list(entry["patches"].values())
        sections.append(f"## {entry['name']} ({package_name})")
        sections.append("")
        sections.extend(icon_lines(package_name))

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
        sections.extend(icon_lines(""))
        sections.append(patches_table(list(universal.values())))
        sections.append("")

    return "\n".join(sections).rstrip() + "\n"


raw_ver = data["version"]
ver = raw_ver.lstrip("v")
total = len(data["patches"])
sorted_packages = sorted(by_pkg.items(), key=lambda item: item[1]["name"].lower())

readmes = {path: path.read_text(encoding="utf-8") for path in readme_paths}

icons = (
    resolve_icons([package_name for package_name, _ in sorted_packages], existing_icons(readmes[readme_path]))
    if INCLUDE_APP_ICONS
    else {}
)

START_PATTERN = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
END_MARKER = "<!-- PATCHES_END -->"

for path, readme in readmes.items():
    start = re.search(START_PATTERN, readme)
    end = readme.find(END_MARKER)
    if not start or end < start.end():
        sys.exit(f"Missing or misplaced patch markers in {path}.")

    section = readme[start.end():end]
    header = next(
        (line for line in section.splitlines() if line.startswith("| # |")),
        "| # | App | Patches | Version | Package |",
    )
    generated = build_readme_section(header)
    readmes[path] = f"{readme[:start.end()]}\n\n{generated}\n\n{readme[end:]}"

for path, readme in readmes.items():
    path.write_text(readme, encoding="utf-8")
patches_path.write_text(build_patches_doc(), encoding="utf-8")
print(
    f"Updated {', '.join(map(str, readme_paths))} and wrote {patches_path} "
    f"(v{ver}, branch={branch}, {total} patches, {len(sorted_packages)} apps)"
)
