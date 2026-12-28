#!/usr/bin/env python3
"""
Generates PATCHES.md (full details) and the "All apps" grid of README.md
(between <!-- APPS_START --> / <!-- APPS_END -->) from patches-list.json.
Icons, categories and emojis come from .github/readme-apps.json.

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md]
"""

import json
import re
import sys
import os
from pathlib import Path


if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [readme]")
    sys.exit(1)

repo_full   = sys.argv[1]
branch      = sys.argv[2]
json_path   = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")


if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

owner, repo = repo_full.split("/", 1)


with open(json_path, encoding="utf-8") as f:
    data = json.load(f)


def pkg_emoji(pkg):
    """Return a standard package emoji regardless of the package name."""
    return "📦"

# Some patches declare compatibility with a package but leave the display name
# empty; keep the catalogue readable with a fallback label.
PKG_NAMES = {
    "com.pinterest": "Pinterest",
}

# Group patches by package; patches with no compatiblePackages are universal.
# JSON structure: compatiblePackages is a list of objects with
# { packageName, name, targets: [{ version, isExperimental, description }] }
by_pkg = {}   # packageName -> { name, emoji, patches, targets }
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
        name = pkg_entry.get("name") or PKG_NAMES.get(pkg) or pkg  # fall back to a friendly label
        if pkg not in by_pkg:
            by_pkg[pkg] = {
                "name":    name,
                "emoji":   pkg_emoji(pkg),
                "patches": {},
                "targets": pkg_entry.get("targets", []),
            }
        # Keep every version any patch in this package supports.
        known = {t.get("version") for t in by_pkg[pkg]["targets"]}
        for t in pkg_entry.get("targets", []):
            if t.get("version") not in known:
                by_pkg[pkg]["targets"].append(t)
                known.add(t.get("version"))
        # Deduplicate patches that appear across multiple packages
        if patch["name"] not in by_pkg[pkg]["patches"]:
            by_pkg[pkg]["patches"][patch["name"]] = patch


def anchor(name):
    """Convert a patch name to a GitHub-compatible anchor slug."""
    return re.sub(r"-+", "-", re.sub(r"[^a-z0-9]+", "-", name.lower())).strip("-")


# The "Explore the apps" table links to #app-<slug>. Most slugs match the app
# name, but a few shortcuts are used there.
APP_ANCHORS = {
    "Telegraph (Graph Messenger)": "app-telegraph",
    "Rastreador Correios (Rastreio Black)": "app-rastreador-correios",
    "Rastreio Correios (Lardev)": "app-rastreio-correios",
}


def app_anchor(name):
    return APP_ANCHORS.get(name, "app-" + anchor(name))


def patches_list(patches):
    """Render patches as a markdown list: bold name, description below, options last.

    A list avoids the table problem where GitHub squeezes the Patch column and a long
    name/description wraps across lines, making it hard to tell which description belongs
    to which patch (worse on mobile).
    """
    items = []
    for p in sorted(patches, key=lambda x: x["name"]):
        desc = " ".join((p.get("description") or "").split())
        item = f"- **{p['name']}**"
        if desc:
            item += f"\n  {desc}"
        options = p.get("options") or []
        if options:
            parts = [opt.get("title") or opt.get("key") or "" for opt in options]
            item += "\n  - ⚙️ Options: " + " • ".join(parts)
        items.append(item)
    return "\n".join(items)


def vkey(v):
    return [int(n) for n in re.findall(r"\d+", v)]


def versions(entry):
    """Supported versions, newest first, as (version, is_experimental)."""
    found = {t["version"]: t.get("isExperimental") for t in entry["targets"] or [] if t.get("version")}
    return sorted(found.items(), key=lambda x: vkey(x[0]), reverse=True)


def source_files():
    """Maps each patch name to the .kt file that declares it, only when unambiguous."""
    root = readme_path.parent
    found = {}
    for f in root.glob("patches/src/main/kotlin/**/*.kt"):
        for name in re.findall(r'Patch\(\s*name\s*=\s*"([^"]+)"', f.read_text(encoding="utf-8")):
            found.setdefault(name, set()).add(f.relative_to(root).as_posix())
    return {name: paths.pop() for name, paths in found.items() if len(paths) == 1}


def details():
    sources = source_files()
    total_line = f"**[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver})** · `{branch}` · **{total} patches** across **{len(by_pkg)} apps** · back to [README](README.md)"
    out = ["# Patches", "<!-- Generated by .github/scripts/generate_patches_readme.py. Do not edit. -->", total_line]
    entries = sorted(by_pkg.items(), key=lambda x: x[1]["name"].lower())
    if universal:
        entries.append((None, {"name": "Universal", "patches": universal, "targets": []}))
    for pkg, entry in entries:
        slug = app_anchor(entry["name"])
        out.append(f'---\n\n<a id="{slug}"></a>\n\n## {entry["name"]}')
        icon = meta.get(slug, {}).get("icon")
        if icon:
            out.append(f'<img src="{icon}" width="44" height="44" alt="" />')
        if pkg:
            out.append(f"`{pkg}`")
        found = versions(entry)
        if found:
            out.append("**Supported versions:** " + " · ".join(("🧪 " if exp else "") + f"`{v}`" for v, exp in found))
        rows = ["| Patch | Details |", "|---|---|"]
        for p in sorted(entry["patches"].values(), key=lambda x: x["name"]):
            title = "**" + p["name"].replace(" ", "&nbsp;") + "**"
            if p["name"] in sources:
                title = f"[{title}]({sources[p['name']]})"
            desc = " ".join((p.get("description") or "").split()).replace("|", "\\|")
            options = [o.get("title") or o.get("key") or "" for o in p.get("options") or []]
            if options:
                desc += "<br><sub>⚙️ Options: " + " • ".join(options) + "</sub>"
            rows.append(f"| {title} | {desc} |")
        out.append("\n".join(rows))
    return "\n\n".join(out) + "\n"


def app_notes():
    """Hand-written warnings from .github/patch-notes.md, keyed by app anchor."""
    text = Path(__file__).parent.parent.joinpath("patch-notes.md").read_text(encoding="utf-8")
    parts = re.split(r"(?m)^## (app-[a-z0-9-]+)\s*$", text)
    return {slug: body.strip() for slug, body in zip(parts[1::2], parts[2::2])}


def grid():
    categories = dict.fromkeys(m["category"] for m in meta.values())
    groups = {c: [] for c in categories}
    for entry in by_pkg.values():
        slug = app_anchor(entry["name"])
        info = meta.get(slug, {})
        newest = [v if v[:1] in "Vv" else "v" + v for v, _ in versions(entry)[:2]]
        newest = [v.removesuffix(".0") if entry["name"] == "Pinterest" else v.split("-release")[0].split(" ")[0] for v in newest]
        count = len(entry["patches"])
        lines = [" ← ".join(newest), f"{count} patch{'' if count == 1 else 'es'}", info.get("tags", "")]
        icon = f'<img src="{info["icon"]}" width="44" height="44" alt="" /><br />' if info else ""
        cell = (f'<td align="center" width="25%"><a href="PATCHES.md#{slug}">{icon}<b>{info.get("label", entry["name"])}</b></a>'
                f'<br /><sub>{"<br />".join(x for x in lines if x)}</sub></td>')
        groups.setdefault(info.get("category", "🆕 New"), []).append((slug, cell))
    order = list(meta)
    blocks = []
    for category, cells in groups.items():
        if not cells:
            continue
        cells.sort(key=lambda c: order.index(c[0]) if c[0] in order else len(order))
        rows = ["<tr>\n" + "\n".join(c for _, c in cells[i:i + 4]) + "\n</tr>" for i in range(0, len(cells), 4)]
        blocks.append(f"### {category}\n\n<table>\n" + "\n".join(rows) + "\n</table>")
    return "\n\n".join(blocks)


def catalog():
    apps = []
    for pkg, entry in sorted(by_pkg.items(), key=lambda x: x[1]["name"].lower()):
        info = meta.get(app_anchor(entry["name"]), {})
        apps.append({
            "name": entry["name"],
            "package": pkg,
            "icon": info.get("icon", ""),
            "category": info.get("category", "🆕 New"),
            "tags": info.get("tags", ""),
            "versions": [v for v, _ in versions(entry)],
            "patches": [[p["name"], " ".join((p.get("description") or "").split())]
                        for p in sorted(entry["patches"].values(), key=lambda x: x["name"])],
        })
    if universal:
        apps.append({"name": "Universal", "package": "", "icon": "", "category": "🛠️ Tools & utilities",
                     "tags": "", "versions": [],
                     "patches": [[n, " ".join((p.get("description") or "").split())] for n, p in universal.items()]})
    data = {"repo": f"https://github.com/{repo_full}",
            "assets": f"https://raw.githubusercontent.com/{repo_full}/{branch}/", "apps": apps}
    # "<" is escaped so that no description can close the <script> block.
    payload = json.dumps(data, ensure_ascii=False).replace("<", "\\u003c")
    template = Path(__file__).parent.parent.joinpath("catalog-template.html").read_text(encoding="utf-8")
    return template.replace("__DATA__", payload)


def collapsible():
    """Collapsed per-app patch details for README.md, grouped like the grid."""
    notes = app_notes()
    groups = {m["category"]: [] for m in meta.values()}
    entries = sorted(by_pkg.items(), key=lambda x: x[1]["name"].lower())
    if universal:
        entries.append((None, {"name": "Universal", "patches": universal, "targets": []}))
    for pkg, entry in entries:
        info = meta.get(app_anchor(entry["name"]), {})
        category = info.get("category", "🆕 New") if pkg else "🧩 Universal"
        icon = f'<img src="{info["icon"]}" width="16" height="16" alt="" /> ' if info.get("icon") else ""
        count = len(entry["patches"])
        summary = [f"<b>{entry['name']}</b>", f"{count} patch{'' if count == 1 else 'es'}"]
        if pkg:
            summary.append(f"<code>{pkg}</code>")
        note = notes.pop(app_anchor(entry["name"]), "")
        if note:
            summary.append("⚠️")
        lines = [f"<details>\n<summary>{icon}{' &nbsp;·&nbsp; '.join(summary)}</summary>\n<br>"]
        found = versions(entry)
        if found:
            lines.append("**🎯 Supported versions:** " + " · ".join(("🧪 " if exp else "") + f"`{v}`" for v, exp in found))
        bullets = []
        for p in sorted(entry["patches"].values(), key=lambda x: x["name"]):
            bullet = f"- **{p['name']}**\n  " + " ".join((p.get("description") or "").split())
            options = [o.get("title") or o.get("key") or "" for o in p.get("options") or []]
            if options:
                bullet += "\n  <br><sub>⚙️ Options: " + " • ".join(options) + "</sub>"
            bullets.append(bullet)
        lines.append("\n".join(bullets))
        if note:
            lines.append("> ⚠️ **Important**\n>\n" + "\n".join(f"> {x}".rstrip() for x in note.split("\n")))
        lines.append("</details>")
        groups.setdefault(category, []).append("\n\n".join(lines))
    if notes:
        print(f"⚠️ patch-notes.md has sections that match no app: {', '.join(notes)}", file=sys.stderr)
    return "\n\n".join(f"### {c}\n\n" + "\n".join(items) for c, items in groups.items() if items)


# Build and inject
ver = data["version"].lstrip("v")
total = sum(len(e["patches"]) for e in by_pkg.values()) + len(universal)
meta = json.loads(Path(__file__).parent.parent.joinpath("readme-apps.json").read_text(encoding="utf-8"))

readme = readme_path.read_text(encoding="utf-8")
block = re.compile(r"<!-- APPS_START -->.*?<!-- APPS_END -->", re.DOTALL)
if not block.search(readme):
    sys.exit(f"APPS_START / APPS_END markers not found in {readme_path}")

readme = block.sub(lambda _: f"<!-- APPS_START -->\n{grid()}\n<!-- APPS_END -->", readme)
details_block = re.compile(r"<!-- DETAILS_START -->.*?<!-- DETAILS_END -->", re.DOTALL)
if not details_block.search(readme):
    sys.exit(f"DETAILS_START / DETAILS_END markers not found in {readme_path}")
readme = details_block.sub(lambda _: f"<!-- DETAILS_START -->\n{collapsible()}\n<!-- DETAILS_END -->", readme)
readme = re.sub(r"<b>\d+</b> apps(.*?)<b>\d+</b> patches", lambda m: f"<b>{len(by_pkg)}</b> apps{m[1]}<b>{total}</b> patches", readme)
readme_path.write_text(readme, encoding="utf-8")
readme_path.with_name("PATCHES.md").write_text(details(), encoding="utf-8")
site = readme_path.parent / "build" / "site"
site.mkdir(parents=True, exist_ok=True)
site.joinpath("index.html").write_text(catalog(), encoding="utf-8")
print(f"✅ Updated {readme_path}, PATCHES.md and build/site/index.html (v{ver}, {total} patches)")
