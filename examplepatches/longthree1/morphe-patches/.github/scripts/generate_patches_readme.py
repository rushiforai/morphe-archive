#!/usr/bin/env python3
"""
Generates the patches section of README.md from patches-list.json
and injects it between <!-- PATCHES_START [EXPANDED] --> / <!-- PATCHES_END --> markers.

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md]
"""

import json
import re
import sys
from pathlib import Path
from urllib.parse import quote


ANDROID_VERSION_BY_SDK = {
    21: "Android 5.0+",
    22: "Android 5.1+",
    23: "Android 6.0+",
    24: "Android 7.0+",
    25: "Android 7.1+",
    26: "Android 8.0+",
    27: "Android 8.1+",
    28: "Android 9+",
    29: "Android 10+",
    30: "Android 11+",
    31: "Android 12+",
    32: "Android 12L+",
    33: "Android 13+",
    34: "Android 14+",
    35: "Android 15+",
    36: "Android 16+",
}


def escape_cell(text):
    """Escape markdown table delimiters and convert newlines to <br>."""
    return (text or "").replace("|", r"\|").replace("\n", "<br>")


def format_android_sdk(min_sdk):
    if min_sdk is None:
        return None
    return ANDROID_VERSION_BY_SDK.get(min_sdk, f"Android API {min_sdk}+")


def format_target_meta(targets, apk_file_type=None):
    """Format target app version(s), build code, package type, and min Android version."""
    valid_targets = [t for t in (targets or []) if t.get("version") is not None]
    if not valid_targets:
        return f"(`{apk_file_type}`)" if apk_file_type else "(any version)"

    if len(valid_targets) == 1:
        target = valid_targets[0]
        ver_label = f"`{target['version']}`"
        if target.get("isExperimental"):
            ver_label = f"🧪 {ver_label}"

        details = []
        version_codes = target.get("versionCodes") or {}
        unique_codes = sorted({code for code in version_codes.values() if code is not None})
        if len(unique_codes) == 1:
            details.append(f"`{unique_codes[0]}`")
        if apk_file_type:
            details.append(f"`{apk_file_type}`")
        sdk_label = format_android_sdk(target.get("minSdk"))
        if sdk_label:
            details.append(sdk_label)

        return f"{ver_label} ({', '.join(details)})" if details else ver_label

    ver_labels = [
        f"🧪 `{t['version']}`" if t.get("isExperimental") else f"`{t['version']}`"
        for t in valid_targets
    ]
    details = []
    if apk_file_type:
        details.append(f"`{apk_file_type}`")
    sdks = [t["minSdk"] for t in valid_targets if t.get("minSdk") is not None]
    if sdks:
        sdk_label = format_android_sdk(min(sdks))
        if sdk_label:
            details.append(sdk_label)
    joined = ", ".join(ver_labels)
    return f"{joined} ({', '.join(details)})" if details else joined


def format_patch_count(patches):
    total_count = len(patches)
    default_count = sum(1 for p in patches if p.get("default"))
    opt_in_count = total_count - default_count
    noun = "patch" if total_count == 1 else "patches"
    if opt_in_count > 0:
        return f"**{total_count} {noun}** ({default_count} default, {opt_in_count} opt-in)"
    return f"**{total_count} {noun}**"


def patches_table(patches):
    sorted_patches = sorted(patches, key=lambda x: x["name"].lower())
    has_options = any(p.get("options") for p in sorted_patches)

    if has_options:
        rows = [
            "| Patch | Description | Default | Options |",
            "| --- | --- | :---: | --- |",
        ]
    else:
        rows = [
            "| Patch | Description | Default |",
            "| --- | --- | :---: |",
        ]

    for patch in sorted_patches:
        name = escape_cell(patch["name"])
        desc = escape_cell(patch.get("description"))
        default_label = "On" if patch.get("default") else "Off (opt-in)"
        if has_options:
            options = patch.get("options") or []
            if options:
                parts = [escape_cell(opt.get("title") or opt.get("key") or "") for opt in options]
                opts_cell = "<br>".join(f"• {t}" for t in parts)
            else:
                opts_cell = ""
            rows.append(f"| **{name}** | {desc} | {default_label} | {opts_cell} |")
        else:
            rows.append(f"| **{name}** | {desc} | {default_label} |")

    return "\n".join(rows)


def build_content(owner, repo, branch, ver, by_pkg, universal, expanded=False):
    branch_part = f" · `{branch}`" if branch and branch != "main" else ""

    if len(by_pkg) == 1 and not universal:
        entry = next(iter(by_pkg.values()))
        patches = list(entry["patches"].values())
        target_str = format_target_meta(entry["targets"], entry.get("apkFileType"))
        count_str = format_patch_count(patches)
        banner = (
            f"> **Bundle [`v{ver}`](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
            f"{branch_part} · **Target:** {entry['name']} {target_str} · {count_str}"
        )
        return f"{banner}\n\n{patches_table(patches)}"

    all_patches = [p for e in by_pkg.values() for p in e["patches"].values()] + list(universal.values())
    lines = [
        f"> **Bundle [`v{ver}`](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
        f"{branch_part} · {format_patch_count(all_patches)}",
        "",
    ]

    tag = "<details open>" if expanded else "<details>"
    for entry in by_pkg.values():
        patches = list(entry["patches"].values())
        noun = "patch" if len(patches) == 1 else "patches"
        target_str = format_target_meta(entry["targets"], entry.get("apkFileType"))
        lines.append(
            f"{tag}\n"
            f"<summary><strong>{entry['name']}</strong> — {len(patches)} {noun}</summary>\n\n"
            f"**Target:** {target_str}\n\n"
            f"{patches_table(patches)}\n\n"
            f"</details>\n"
        )

    if universal:
        uni_patches = list(universal.values())
        noun = "patch" if len(uni_patches) == 1 else "patches"
        lines.append(
            f"{tag}\n"
            f"<summary><strong>Universal</strong> — {len(uni_patches)} {noun}</summary>\n\n"
            f"{patches_table(uni_patches)}\n\n"
            f"</details>\n"
        )

    return "\n".join(lines).rstrip()


def shields_escape(value):
    """Escape dashes/underscores/spaces for a Shields.io static badge path segment."""
    escaped = value.replace("-", "--").replace("_", "__")
    return quote(escaped, safe=".")


def update_target_badge(readme, by_pkg):
    """Keep the app target version Shields.io badge in sync with patches-list.json."""
    if len(by_pkg) != 1:
        return readme
    entry = next(iter(by_pkg.values()))
    valid_targets = [t for t in entry.get("targets") or [] if t.get("version")]
    if not valid_targets:
        return readme
    short_version = re.sub(r"-release$", "", valid_targets[0]["version"])
    badge_version = shields_escape(short_version)
    app_label = re.escape(shields_escape(entry["name"]))
    return re.sub(
        rf"(https://img\.shields\.io/badge/{app_label}-)[^\"&?]+(-[0-9A-Fa-f]{{3,8}})",
        lambda m: f"{m.group(1)}{badge_version}{m.group(2)}",
        readme,
    )


def main():
    if len(sys.argv) < 3:
        print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [readme]")
        sys.exit(1)

    repo_full = sys.argv[1]
    branch = sys.argv[2]
    json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
    readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")

    if "/" not in repo_full:
        raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

    owner, repo = repo_full.split("/", 1)

    with open(json_path, encoding="utf-8") as f:
        data = json.load(f)

    by_pkg = {}
    universal = {}

    for patch in data["patches"]:
        cp = patch.get("compatiblePackages")
        if not cp:
            if patch["name"] not in universal:
                universal[patch["name"]] = patch
            continue
        for pkg_entry in cp:
            pkg = pkg_entry["packageName"]
            name = pkg_entry.get("name") or pkg
            if pkg not in by_pkg:
                by_pkg[pkg] = {
                    "name": name,
                    "apkFileType": pkg_entry.get("apkFileType"),
                    "patches": {},
                    "targets": pkg_entry.get("targets") or [],
                }
            else:
                if not by_pkg[pkg]["apkFileType"] and pkg_entry.get("apkFileType"):
                    by_pkg[pkg]["apkFileType"] = pkg_entry.get("apkFileType")
                if not by_pkg[pkg]["targets"] and pkg_entry.get("targets"):
                    by_pkg[pkg]["targets"] = pkg_entry.get("targets")
            if patch["name"] not in by_pkg[pkg]["patches"]:
                by_pkg[pkg]["patches"][patch["name"]] = patch

    ver = data["version"].lstrip("v")
    total = sum(len(e["patches"]) for e in by_pkg.values()) + len(universal)
    readme = readme_path.read_text(encoding="utf-8")

    start_pattern = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
    end_marker = "<!-- PATCHES_END -->"
    marker_match = re.search(start_pattern, readme)

    if not marker_match or end_marker not in readme:
        print(build_content(owner, repo, branch, ver, by_pkg, universal, expanded=False))
        sys.stderr.write(
            f"Markers <!-- PATCHES_START [EXPANDED] --> / {end_marker} not found in {readme_path}.\n"
        )
        sys.exit(1)

    actual_start = marker_match.group(0)
    expanded = (total <= 20) or ("EXPANDED" in actual_start)
    generated = build_content(owner, repo, branch, ver, by_pkg, universal, expanded=expanded)

    new_readme = re.sub(
        rf"{start_pattern}.*?{re.escape(end_marker)}",
        lambda _: f"{actual_start}\n{generated}\n{end_marker}",
        readme,
        flags=re.DOTALL,
    )
    new_readme = update_target_badge(new_readme, by_pkg)
    readme_path.write_text(new_readme, encoding="utf-8", newline="\n")
    print(f"Injected patches section into {readme_path} (v{ver}, branch={branch}, {total} patches, expanded={expanded})")


if __name__ == "__main__":
    main()
