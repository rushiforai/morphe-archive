#!/usr/bin/env python3
"""
Generates a compact patches summary table in README.md (between
<!-- PATCHES_START --> and <!-- PATCHES_END -->) and writes full
per-app patch details to PATCHES.md from patches-list.json.

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md] [PATCHES.md]
"""

import json
import re
import sys
from pathlib import Path


FORM_FACTORS = {
    "TV": "Android TV",
    "WEARABLE": "Wear OS",
    "AUTOMOTIVE": "Android Automotive",
}

START_PATTERN = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
END_MARKER = "<!-- PATCHES_END -->"


def pkg_label(name, form_factor):
    """Return the app name, appending the form factor if non-mobile and not already present."""
    suffix = FORM_FACTORS.get(form_factor)
    if suffix and suffix.lower() not in name.lower():
        return f"{name} ({suffix})"
    return name


def github_slug(heading):
    """Convert a Markdown heading to its GitHub anchor slug."""
    return re.sub(r"[^a-z0-9 _-]", "", heading.lower()).replace(" ", "-")


def version_sort_key(version):
    """Sort version strings numerically where possible."""
    return [int(part) if part.isdigit() else part for part in re.split(r"([0-9]+)", version)]


def version_summary(targets):
    """Format a compact supported-version cell for the README summary table."""
    versions = list(dict.fromkeys(t["version"] for t in targets if t.get("version")))
    if not versions:
        return "`Any`"
    ordered = sorted(versions, key=version_sort_key)
    if len(ordered) == 1:
        return f"`{ordered[0]}`"
    if len(ordered) == 2:
        return f"`{ordered[0]}`, `{ordered[1]}`"
    return f"`{ordered[0]}–{ordered[-1]}`"


def patches_table(patches):
    """Render a sorted Markdown table of patches with name, description, and options."""
    rows = [
        "| Patch | Description | Options |",
        "|---|---|---|",
    ]
    for p in sorted(patches, key=lambda x: x["name"].lower()):
        options = p.get("options") or []
        if options:
            parts = [opt.get("title") or opt.get("key") or "" for opt in options]
            opts_cell = "<br>".join(f"• {t}" for t in parts)
        else:
            opts_cell = ""
        desc = (p.get("description") or "").replace("\n", "<br>")
        rows.append(f"| **{p['name']}** | {desc} | {opts_cell} |")
    return "\n".join(rows)


def versions_table(targets):
    """Render a Markdown table of supported versions, or empty string if version-agnostic."""
    if not targets:
        return ""
    concrete = [t for t in targets if t.get("version") is not None]
    if not concrete:
        return ""

    cells = [
        f"🧪&nbsp;{t['version']}" if t.get("isExperimental") else t["version"]
        for t in concrete
    ]
    rows = [
        "| " + " | ".join(cells) + " |",
        "| " + " | ".join(":---:" for _ in cells) + " |",
    ]
    descs = [(t.get("description") or "").replace("\n", "<br>") for t in concrete]
    if any(descs):
        rows.append("| " + " | ".join(descs) + " |")
    return "\n".join(rows)


def collect_apps(data):
    """Group patches by (packageName, formFactor) and collect universal patches."""
    by_pkg = {}
    universal = {}
    for patch in data["patches"]:
        cp = patch.get("compatiblePackages")
        if not cp:
            universal.setdefault(patch["name"], patch)
            continue
        for pkg_entry in cp:
            pkg = pkg_entry["packageName"]
            name = pkg_entry.get("name") or pkg
            form_factor = pkg_entry.get("formFactor")
            key = (pkg, form_factor)
            if key not in by_pkg:
                by_pkg[key] = {
                    "pkg": pkg,
                    "name": pkg_label(name, form_factor),
                    "patches": {},
                    "targets": pkg_entry.get("targets", []),
                }
            by_pkg[key]["patches"].setdefault(patch["name"], patch)

    apps = sorted(by_pkg.values(), key=lambda e: e["name"].lower())
    return apps, list(universal.values())


def compatibility_note(owner, repo):
    """Explain which catalog to use for a selected release or preview."""
    return (
        "These tables describe the stable release linked above. For the exact compatibility "
        "of any selected bundle, including development previews, open its tag's source tree "
        f"from [Releases](https://github.com/{owner}/{repo}/releases) and use that tag's "
        "`patches-list.json`. Check the app version and, where declared, the version code for your ABI."
    )


def build_readme_summary(owner, repo, branch, ver, apps, universal_patches):
    """Build the compact summary table for README.md."""
    total = sum(len(a["patches"]) for a in apps) + len(universal_patches)
    app_noun = "app" if len(apps) == 1 else "apps"
    patch_noun = "patch" if total == 1 else "patches"
    lines = [
        f"> **[{f'v{ver}'}](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;`{branch}`&nbsp;&nbsp;&middot;&nbsp;&nbsp;"
        f"**{total} {patch_noun}** across **{len(apps)} {app_noun}**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)",
        "",
        compatibility_note(owner, repo),
        "",
        "| # | App | Patches | Version | Package |",
        "|---|---|---|---|---|",
    ]
    for idx, entry in enumerate(apps, start=1):
        heading = f"{entry['name']} (`{entry['pkg']}`)"
        anchor = github_slug(heading)
        play_url = f"https://play.google.com/store/apps/details?id={entry['pkg']}"
        count = len(entry["patches"])
        ver_cell = version_summary(entry["targets"])
        lines.append(
            f"| {idx} | [**{entry['name']}**](PATCHES.md#{anchor}) | {count} | {ver_cell} | [`{entry['pkg']}`]({play_url}) |"
        )
    if universal_patches:
        idx = len(apps) + 1
        lines.append(
            f"| {idx} | [**Universal**](PATCHES.md#universal) | {len(universal_patches)} | — | — |"
        )
    return "\n".join(lines)


def build_patches_doc(owner, repo, branch, ver, apps, universal_patches):
    """Build the full per-app PATCHES.md document."""
    total = sum(len(a["patches"]) for a in apps) + len(universal_patches)
    app_noun = "app" if len(apps) == 1 else "apps"
    patch_noun = "patch" if total == 1 else "patches"
    lines = [
        "# Patches",
        "",
        "[← Back to README](README.md)",
        "",
        f"> **[{f'v{ver}'}](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;`{branch}`&nbsp;&nbsp;&middot;&nbsp;&nbsp;"
        f"**{total} {patch_noun}** across **{len(apps)} {app_noun}**",
        "",
        compatibility_note(owner, repo),
        "",
    ]
    for entry in apps:
        heading = f"{entry['name']} (`{entry['pkg']}`)"
        play_url = f"https://play.google.com/store/apps/details?id={entry['pkg']}"
        lines.append(f"## {heading}")
        lines.append("")
        lines.append(f"**Play Store:** [`{entry['pkg']}`]({play_url})")
        lines.append("")
        vtbl = versions_table(entry["targets"])
        if vtbl:
            lines.append("**Supported versions:**")
            lines.append("")
            lines.append(vtbl)
        else:
            lines.append("**Supported versions:** Any")
        lines.append("")
        lines.append(patches_table(list(entry["patches"].values())))
        lines.append("")

    if universal_patches:
        lines.append("## Universal")
        lines.append("")
        lines.append(patches_table(universal_patches))
        lines.append("")

    return "\n".join(lines)


def generate(repo_full, branch, json_path, readme_path, patches_md_path=None):
    """Update README.md summary table and write PATCHES.md from patches-list.json."""
    if "/" not in repo_full:
        raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")
    owner, repo = repo_full.split("/", 1)
    patches_md_path = patches_md_path or readme_path.with_name("PATCHES.md")

    data = json.loads(Path(json_path).read_text(encoding="utf-8"))
    ver = data["version"].lstrip("v")
    apps, universal_patches = collect_apps(data)

    readme = Path(readme_path).read_text(encoding="utf-8")
    marker_match = re.search(START_PATTERN, readme)
    if not marker_match or END_MARKER not in readme:
        raise ValueError(
            f"Markers <!-- PATCHES_START --> / {END_MARKER} not found in {readme_path}"
        )

    summary = build_readme_summary(owner, repo, branch, ver, apps, universal_patches)
    readme = readme.replace(
        "https://morphe.software/add-source?github=xyz-user/xyz-patches",
        f"https://morphe.software/add-source?github={repo_full}",
    )
    readme = readme.replace(
        "https://github.com/xyz-user/xyz-patches",
        f"https://github.com/{repo_full}",
    )
    new_readme = re.sub(
        rf"{START_PATTERN}.*?{re.escape(END_MARKER)}",
        f"<!-- PATCHES_START -->\n{summary}\n{END_MARKER}",
        readme,
        flags=re.DOTALL,
    )
    Path(readme_path).write_text(new_readme, encoding="utf-8")

    patches_doc = build_patches_doc(owner, repo, branch, ver, apps, universal_patches)
    Path(patches_md_path).write_text(patches_doc, encoding="utf-8")

    total = sum(len(a["patches"]) for a in apps) + len(universal_patches)
    print(f"Updated {readme_path} and {patches_md_path} (v{ver}, branch={branch}, {total} patches, {len(apps)} apps)")


def main():
    if len(sys.argv) < 3:
        print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [readme] [patches_md]")
        sys.exit(1)
    repo_full = sys.argv[1]
    branch = sys.argv[2]
    json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
    readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
    patches_md_path = Path(sys.argv[5]) if len(sys.argv) > 5 else readme_path.with_name("PATCHES.md")
    generate(repo_full, branch, json_path, readme_path, patches_md_path)


if __name__ == "__main__":
    main()
