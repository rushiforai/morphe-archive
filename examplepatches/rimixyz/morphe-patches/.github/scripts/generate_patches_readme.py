#!/usr/bin/env python3
"""
Generates the patches overview tables in README.md (between
<!-- PATCHES_START --> / <!-- PATCHES_END --> markers) and the full
per-app patch reference in PATCHES.md from patches-list.json.

Usage:
    python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md] [PATCHES.md]
"""

import json
import re
import sys
from pathlib import Path

PLAY_STORE_ICON_URL = "https://publicmetadata.co.uk"
PLAY_STORE_APP_URL = "https://play.google.com/store/apps/details?id="
MAX_PKG_DISPLAY_LEN = 28

FORM_FACTORS = {
    "TV": ("📺", "Android TV"),
    "WEARABLE": ("⌚", "Wear OS"),
    "AUTOMOTIVE": ("🚗", "Android Automotive"),
}

SCRIPT_DIR = Path(__file__).resolve().parent
REPO_ROOT = SCRIPT_DIR.parent.parent
DEFAULT_METADATA_PATH = SCRIPT_DIR.parent / "apps-metadata.json"


def github_anchor(heading: str) -> str:
    """Match GitHub's Markdown heading anchor algorithm."""
    slug = heading.strip().lower()
    slug = re.sub(r"[^\w\s-]", "", slug)
    slug = re.sub(r"\s+", "-", slug)
    return slug


def load_metadata(path: Path) -> dict:
    if not path.exists():
        return {"maintained": [], "iconOverrides": {}}
    return json.loads(path.read_text(encoding="utf-8"))


def index_patch_sources(repo_root: Path) -> dict[tuple[str | None, str], str]:
    """Map (compat_const_or_none, patch_name) and patch_name -> relative .kt path."""
    patches_root = repo_root / "patches" / "src" / "main" / "kotlin"
    if not patches_root.exists():
        return {}

    # Extract COMPATIBILITY_* -> packageName from Constants.kt
    compat_to_pkg: dict[str, str] = {}
    for const_file in patches_root.rglob("Constants.kt"):
        text = const_file.read_text(encoding="utf-8")
        for m in re.finditer(
            r"val\s+(COMPATIBILITY_[A-Z0-9_]+)\s*=\s*Compatibility\((.*?)\n    \)",
            text,
            re.DOTALL,
        ):
            const_name, body = m.group(1), m.group(2)
            pkg_m = re.search(r'packageName\s*=\s*"([^"]+)"', body)
            if pkg_m:
                compat_to_pkg[const_name] = pkg_m.group(1)

    source_map: dict[tuple[str | None, str], str] = {}
    patch_decl_re = re.compile(
        r'\b(?:bytecode|resource|rawResource)?[Pp]atch\s*\(\s*(?:[^)]*?\n\s*)?name\s*=\s*"([^"]+)"',
        re.DOTALL,
    )
    compat_ref_re = re.compile(r"compatibleWith\(([^)]+)\)")

    for kt_file in sorted(patches_root.rglob("*Patch.kt")):
        rel = kt_file.relative_to(repo_root).as_posix()
        text = kt_file.read_text(encoding="utf-8")
        patch_names = patch_decl_re.findall(text)
        if not patch_names:
            continue
        compat_m = compat_ref_re.search(text)
        pkg = None
        if compat_m:
            ref = compat_m.group(1).strip()
            for const_name, mapped_pkg in sorted(
                compat_to_pkg.items(), key=lambda kv: len(kv[0]), reverse=True
            ):
                if re.search(rf"\b{re.escape(const_name)}\b", ref):
                    pkg = mapped_pkg
                    break
        for patch_name in patch_names:
            source_map[(pkg, patch_name)] = rel

    return source_map


def pkg_label(name: str, form_factor: str | None) -> str:
    suffix = FORM_FACTORS.get(form_factor or "", (None, None))[1]
    return f"{name} ({suffix})" if suffix else name


def app_icon_url(pkg: str, icon_overrides: dict[str, str]) -> str:
    return icon_overrides.get(pkg) or f"{PLAY_STORE_ICON_URL}/{pkg}"


def format_versions_compact(targets: list[dict]) -> str:
    if not targets:
        return "Any"
    pills = []
    for t in targets:
        ver = t.get("version")
        if not ver:
            continue
        label = f"🧪 `{ver}`" if t.get("isExperimental") else f"`{ver}`"
        pills.append(label)
    if not pills:
        return "Any"
    if len(pills) <= 2:
        return ", ".join(pills)
    return f"{pills[0]}, {pills[1]}&nbsp;+{len(pills) - 2}"


def format_package_cell(pkg: str) -> str:
    url = f"{PLAY_STORE_APP_URL}{pkg}"
    if len(pkg) > MAX_PKG_DISPLAY_LEN:
        short = pkg[: MAX_PKG_DISPLAY_LEN - 1] + "…"
        return f'[`{short}`]({url} "{pkg}")'
    return f"[`{pkg}`]({url})"


def render_app_table(entries: list[dict], icon_overrides: dict[str, str], patches_doc: str) -> str:
    rows = [
        "| App | Patches | Version | Package |",
        "|---|:---:|---|---|",
    ]
    for entry in entries:
        pkg = entry["package"]
        heading = f"{entry['name']} ({pkg})"
        anchor = github_anchor(heading)
        icon = app_icon_url(pkg, icon_overrides)
        count = len(entry["patches"])
        versions = format_versions_compact(entry["targets"])
        pkg_cell = format_package_cell(pkg)
        rows.append(
            f'| <img src="{icon}" width="24" height="24" align="top" alt=""> '
            f"[**{entry['name']}**]({patches_doc}#{anchor}) | {count} | {versions} | {pkg_cell} |"
        )
    return "\n".join(rows)


def render_universal_table(uni_patches: list[dict], patches_doc: str) -> str:
    rows = [
        "| Patch | Details |",
        "|---|---|",
    ]
    for p in sorted(uni_patches, key=lambda x: x["name"].lower()):
        anchor = github_anchor(f"universal-{p['name']}")
        desc = (p.get("description") or "").replace("\n", "<br>")
        rows.append(f"| [**{p['name']}**]({patches_doc}#{anchor}) | {desc} |")
    return "\n".join(rows)


def build_readme_section(
    owner: str,
    repo: str,
    branch: str,
    ver: str,
    maintained_entries: list[dict],
    as_is_entries: list[dict],
    uni_patches: list[dict],
    icon_overrides: dict[str, str],
    patches_doc: str,
) -> str:
    app_count = len(maintained_entries) + len(as_is_entries)
    total_patches = (
        sum(len(e["patches"]) for e in maintained_entries)
        + sum(len(e["patches"]) for e in as_is_entries)
        + len(uni_patches)
    )
    lines = [
        f"> **[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;`{branch}`"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;**{total_patches} patches** across **{app_count} apps**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details]({patches_doc})"
    ]

    if maintained_entries:
        lines.extend(
            [
                "",
                "### ⭐ Actively Maintained",
                "",
                "<sub>Apps I use regularly and keep updated.</sub>",
                "",
                render_app_table(maintained_entries, icon_overrides, patches_doc),
            ]
        )

    if as_is_entries:
        lines.extend(
            [
                "",
                "### 📦 One-off / As-is",
                "",
                "<sub>Patched once with no guaranteed schedule — though I may still update an app if it's quick or I start using it again.<br>"
                f"Need an update for one of these? <a href=\"https://github.com/{owner}/{repo}/issues/new?template=app_update_request.yml\">Open an issue</a>.</sub>",
                "",
                render_app_table(as_is_entries, icon_overrides, patches_doc),
            ]
        )

    if uni_patches:
        lines.extend(
            [
                "",
                "### 🌐 Universal",
                "",
                "<sub>Patches that can be applied to any compatible Android app.</sub>",
                "",
                render_universal_table(uni_patches, patches_doc),
            ]
        )

    return "\n".join(lines)


def versions_table(targets: list[dict]) -> str:
    if not targets:
        return ""
    cells = []
    descs = []
    for t in targets:
        ver = t.get("version")
        if ver is None:
            continue
        cells.append(f"🧪&nbsp;{ver}" if t.get("isExperimental") else ver)
        descs.append((t.get("description") or "").replace("\n", "<br>"))
    if not cells:
        return ""
    rows = [
        "| " + " | ".join(cells) + " |",
        "| " + " | ".join(":---:" for _ in cells) + " |",
    ]
    if any(descs):
        rows.append("| " + " | ".join(descs) + " |")
    return "\n".join(rows)


def render_patches_detail_table(
    pkg: str | None,
    anchor_prefix: str,
    patches: list[dict],
    source_map: dict[tuple[str | None, str], str],
) -> str:
    sorted_patches = sorted(patches, key=lambda x: x["name"].lower())
    has_options = any(p.get("options") for p in sorted_patches)
    if has_options:
        rows = ["| Patch | Details | Options |", "|---|---|---|"]
    else:
        rows = ["| Patch | Details |", "|---|---|"]

    for p in sorted_patches:
        pname = p["name"]
        pid = github_anchor(f"{anchor_prefix}-{pname}")
        src = source_map.get((pkg, pname))
        label = f"[**{pname}**]({src})" if src else f"**{pname}**"
        desc = (p.get("description") or "").replace("\n", "<br>")
        if has_options:
            opts = p.get("options") or []
            opts_cell = "<br>".join(f"• {o.get('title') or o.get('key') or ''}" for o in opts)
            rows.append(f'| <a id="{pid}"></a>{label} | {desc} | {opts_cell} |')
        else:
            rows.append(f'| <a id="{pid}"></a>{label} | {desc} |')
    return "\n".join(rows)


def build_patches_md(
    owner: str,
    repo: str,
    branch: str,
    ver: str,
    all_entries: list[dict],
    maintained_pkgs: set[str],
    uni_patches: list[dict],
    icon_overrides: dict[str, str],
    source_map: dict[tuple[str | None, str], str],
) -> str:
    total_patches = sum(len(e["patches"]) for e in all_entries) + len(uni_patches)
    lines = [
        "# Patches",
        "",
        f"> Generated from `patches-list.json` for **[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver})** (`{branch}`)"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;**{total_patches} patches** across **{len(all_entries)} apps**"
        f"&nbsp;&nbsp;&middot;&nbsp;&nbsp;back to [README](README.md)",
    ]

    for entry in all_entries:
        pkg = entry["package"]
        icon = app_icon_url(pkg, icon_overrides)
        status_label = "⭐ Actively Maintained" if pkg in maintained_pkgs else "📦 One-off / As-is"
        vtbl = versions_table(entry["targets"])
        ptbl = render_patches_detail_table(
            pkg, entry["name"], list(entry["patches"].values()), source_map
        )

        lines.extend(
            [
                "",
                "---",
                "",
                f"## {entry['name']} ({pkg})",
                "",
                f'<img src="{icon}" width="48" height="48" align="top" alt="">',
                "",
                f"**Status:** {status_label}&nbsp;&nbsp;&middot;&nbsp;&nbsp;"
                f"[Play Store]({PLAY_STORE_APP_URL}{pkg})",
            ]
        )
        if vtbl:
            lines.extend(["", "**Supported versions:**", "", vtbl])
        lines.extend(["", ptbl])

    if uni_patches:
        lines.extend(
            [
                "",
                "---",
                "",
                "## Universal",
                "",
                render_patches_detail_table(None, "universal", uni_patches, source_map),
            ]
        )

    return "\n".join(lines) + "\n"


def generate(
    repo_full: str,
    branch: str,
    json_path: Path,
    readme_path: Path,
    patches_md_path: Path | None = None,
    metadata_path: Path = DEFAULT_METADATA_PATH,
    repo_root: Path = REPO_ROOT,
) -> None:
    if "/" not in repo_full:
        raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")
    owner, repo = repo_full.split("/", 1)

    data = json.loads(json_path.read_text(encoding="utf-8"))
    metadata = load_metadata(metadata_path)
    maintained_pkgs = set(metadata.get("maintained") or [])
    icon_overrides = metadata.get("iconOverrides") or {}
    source_map = index_patch_sources(repo_root)

    by_pkg: dict[tuple[str, str | None], dict] = {}
    universal: dict[str, dict] = {}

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
                    "name": pkg_label(name, form_factor),
                    "package": pkg,
                    "patches": {},
                    "targets": pkg_entry.get("targets", []),
                }
            by_pkg[key]["patches"].setdefault(patch["name"], patch)

    all_entries = sorted(by_pkg.values(), key=lambda e: e["name"].lower())
    maintained_entries = [e for e in all_entries if e["package"] in maintained_pkgs]
    as_is_entries = [e for e in all_entries if e["package"] not in maintained_pkgs]
    uni_patches = sorted(universal.values(), key=lambda p: p["name"].lower())

    ver = str(data["version"]).lstrip("v")
    patches_doc = patches_md_path.name if patches_md_path else "PATCHES.md"

    readme_section = build_readme_section(
        owner,
        repo,
        branch,
        ver,
        maintained_entries,
        as_is_entries,
        uni_patches,
        icon_overrides,
        patches_doc,
    )

    readme = readme_path.read_text(encoding="utf-8")
    start_pattern = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
    end_marker = "<!-- PATCHES_END -->"
    marker_match = re.search(start_pattern, readme)
    if not marker_match or end_marker not in readme:
        sys.stderr.write(
            f"⚠️  Markers <!-- PATCHES_START --> / {end_marker} not found in {readme_path}.\n"
        )
        sys.exit(1)

    actual_start = marker_match.group(0)
    new_readme = re.sub(
        rf"{start_pattern}.*?{re.escape(end_marker)}",
        f"{actual_start}\n{readme_section}\n{end_marker}",
        readme,
        flags=re.DOTALL,
    )
    readme_path.write_text(new_readme, encoding="utf-8")

    if patches_md_path is not None:
        patches_md = build_patches_md(
            owner,
            repo,
            branch,
            ver,
            all_entries,
            maintained_pkgs,
            uni_patches,
            icon_overrides,
            source_map,
        )
        patches_md_path.write_text(patches_md, encoding="utf-8")

    total = sum(len(e["patches"]) for e in all_entries) + len(uni_patches)
    print(
        f"✅ Generated {readme_path} & {patches_md_path or '(no PATCHES.md)'} "
        f"(v{ver}, branch={branch}, {total} patches across {len(all_entries)} apps)"
    )


def main() -> None:
    if len(sys.argv) < 3:
        print(
            "Usage: generate_patches_readme.py <owner/repo> <branch> "
            "[patches-list.json] [README.md] [PATCHES.md]"
        )
        sys.exit(1)

    repo_full = sys.argv[1]
    branch = sys.argv[2]
    json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
    readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
    patches_md_path = Path(sys.argv[5]) if len(sys.argv) > 5 else Path("PATCHES.md")
    generate(repo_full, branch, json_path, readme_path, patches_md_path)


if __name__ == "__main__":
    main()
