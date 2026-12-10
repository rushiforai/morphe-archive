#!/usr/bin/env python3
"""Generate the README patch overview from the release catalog.

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md]
"""

import json
import re
import sys
from pathlib import Path


START_PATTERN = r"(<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->)"
END_MARKER = "<!-- PATCHES_END -->"


def table_cell(text):
    return text.replace("\\", "\\\\").replace("|", r"\|").replace("\n", "<br>")


def build_overview(data, repo_full, branch):
    apps = {}
    universal = set()
    for patch in data["patches"]:
        packages = patch.get("compatiblePackages")
        if not packages:
            universal.add(patch["name"])
            continue

        for package in packages:
            package_name = package["packageName"]
            app = apps.setdefault(package_name, {
                "name": package.get("name") or package_name,
                "versions": {},
                "patches": set(),
            })
            app["patches"].add(patch["name"])
            versions = app["versions"]
            for target in package.get("targets") or []:
                version = target.get("version")
                if version is not None:
                    versions[version] = versions.get(version, False) or target.get("isExperimental", False)

    entries = sorted(apps.values(), key=lambda app: app["name"].casefold())
    if universal:
        entries.append({"name": "Universal", "versions": {}, "patches": universal})

    tag = f"v{data['version'].lstrip('v')}"
    patch_count = len(data["patches"])
    noun = "patch" if patch_count == 1 else "patches"
    branch_label = f" · `{branch}`" if branch != "main" else ""
    rows = [
        f"**Bundle:** [{tag}](https://github.com/{repo_full}/releases/tag/{tag}) · {patch_count} {noun}{branch_label}",
        "",
        "| App | Supported versions | Patches |",
        "| --- | --- | --- |",
    ]
    for app in entries:
        versions = "<br>".join(
            f"{'🧪 ' if experimental else ''}`{table_cell(version)}`"
            for version, experimental in app["versions"].items()
        ) or "—"
        patches = "<br>".join(table_cell(name) for name in sorted(app["patches"], key=str.casefold))
        rows.append(f"| **{table_cell(app['name'])}** | {versions} | {patches} |")

    if any(any(app["versions"].values()) for app in entries):
        rows.extend(["", "🧪 Experimental support."])
    return "\n".join(rows)


def main():
    if len(sys.argv) < 3:
        sys.exit("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [readme]")

    repo_full, branch = sys.argv[1:3]
    json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
    readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
    if "/" not in repo_full:
        raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

    data = json.loads(json_path.read_text(encoding="utf-8"))
    overview = build_overview(data, repo_full, branch)
    readme = readme_path.read_text(encoding="utf-8")
    new_readme, replaced = re.subn(
        rf"{START_PATTERN}.*?{re.escape(END_MARKER)}",
        lambda match: f"{match[1]}\n{overview}\n{END_MARKER}",
        readme,
        count=1,
        flags=re.DOTALL,
    )
    if not replaced:
        print(overview)
        sys.exit(f"Patch overview markers not found in {readme_path}. Printed to stdout instead.")

    new_readme = new_readme.replace(
        "https://morphe.software/add-source?github=xyz-user/xyz-patches",
        f"https://morphe.software/add-source?github={repo_full}",
    ).replace("https://github.com/xyz-user/xyz-patches", f"https://github.com/{repo_full}")
    readme_path.write_text(new_readme, encoding="utf-8")
    print(f"Updated the patch overview in {readme_path}.")


if __name__ == "__main__":
    main()
