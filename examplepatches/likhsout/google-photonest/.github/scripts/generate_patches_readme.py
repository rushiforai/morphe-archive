#!/usr/bin/env python3
"""Generates the README patches index and PATCHES.md reference from patches-list.json."""
import json
import re
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from html import escape, unescape
from pathlib import Path

INCLUDE_APP_ICONS = False
ICON_OVERRIDES = {"universal": ".github/assets/universal-icon.svg"}
PLAY_STORE_ICON_URL = "https://publicmetadata.co.uk"
BLANK_ICON_PATH = ".github/assets/blank-app-icon.svg"

if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [README] [PATCHES]")
    sys.exit(1)

repo_full, branch = sys.argv[1], sys.argv[2]
if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")
owner, repo = repo_full.split("/", 1)
json_path = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
patches_path = Path(sys.argv[5]) if len(sys.argv) > 5 else Path("PATCHES.md")

data = json.loads(json_path.read_text(encoding="utf-8"))
by_pkg, universal = {}, {}
for patch in data["patches"]:
    pkgs = patch.get("compatiblePackages")
    if not pkgs:
        universal.setdefault(patch["name"], patch)
        continue
    for entry in pkgs:
        pkg = entry["packageName"]
        slot = by_pkg.setdefault(pkg, {"name": entry.get("name") or pkg, "patches": {}, "targets": entry.get("targets", [])})
        slot["patches"].setdefault(patch["name"], patch)

anchor = lambda s: re.sub(r"-+", "-", re.sub(r"[^\w\-]+", "", re.sub(r"\s+", "-", s.lower()))).strip("-")
clean_desc = lambda t: re.sub(r"\s+", " ", (t or "")).strip()
md_cell = lambda t: escape(t, quote=False).replace("|", "\\|").replace("\n", "<br>")


class _NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args, **kwargs):
        return None


_opener = urllib.request.build_opener(_NoRedirect)


def resolve_icons(package_names, readme_text):
    existing = {}
    for line in readme_text.splitlines():
        img = re.search(r'<img src="([^"]*)"', line)
        pkg = re.search(r"\[`([^`]+)`\]\(https://play\.google\.com/", line)
        if img and pkg:
            existing[unescape(pkg.group(1))] = unescape(img.group(1))

    def _one(pkg):
        if pkg in ICON_OVERRIDES:
            return ICON_OVERRIDES[pkg]
        if pkg in existing:
            return existing[pkg]
        req = urllib.request.Request(f"{PLAY_STORE_ICON_URL}/{pkg}", method="HEAD", headers={"User-Agent": "patches-readme-generator"})
        try:
            with _opener.open(req, timeout=15) as r:
                code = r.status
        except urllib.error.HTTPError as ex:
            code = ex.code
        except OSError:
            code = None
        if code is not None and 300 <= code < 400:
            return f"{PLAY_STORE_ICON_URL}/{pkg}"
        return BLANK_ICON_PATH if code == 404 else None

    with ThreadPoolExecutor(max_workers=8) as ex:
        return dict(zip(package_names, ex.map(_one, package_names)))


def app_icon(pkg, size, icons):
    if not INCLUDE_APP_ICONS:
        return ""
    src = icons.get(pkg) if pkg else ICON_OVERRIDES.get("universal")
    return f'<img src="{escape(src)}" width="{size}" height="{size}" alt="">' if src else ""


def version_labels(targets):
    return [f"experimental {t['version']}" if t.get("isExperimental") else t["version"] for t in targets if t.get("version") is not None]


def format_index_versions(targets):
    if not targets:
        return "—"
    if len(targets) <= 2:
        return ", ".join(f"`{escape(l)}`" for l in version_labels(targets))
    stables = [t["version"] for t in targets if not t.get("isExperimental") and t.get("version")]
    exps = [t["version"] for t in targets if t.get("isExperimental") and t.get("version")]
    parts = [", ".join(f"`{escape(s)}`" for s in stables) + " (stable)"] if stables else []
    if exps:
        f, l = ".".join(exps[0].split(".")[:2]), ".".join(exps[-1].split(".")[:2])
        parts.append(f"<sub>+ {len(exps)} experimental ({f'`{l}`–`{f}`' if f != l else f'`{f}`'})</sub>")
    return "<br>".join(parts) if parts else "—"


def patches_table(patches):
    rows = ["| Patch | Details |", "|---|---|"]
    for p in sorted(patches, key=lambda x: x["name"]):
        titles = [o.get("title") or o.get("key") for o in p.get("options") or [] if (o.get("title") or o.get("key"))]
        opts = ""
        if titles:
            summary = ", ".join(escape(t, quote=False) for t in titles[:3]) + (f", +{len(titles) - 3} more" if len(titles) > 3 else "")
            opts = f"<br><sub>Options: {summary}</sub>"
        rows.append(f"| **{escape(p['name'], quote=False)}** | {md_cell(clean_desc(p.get('description') or ''))}{opts} |")
    return "\n".join(rows)


ver = data["version"].lstrip("v")
total = sum(len(e["patches"]) for e in by_pkg.values()) + len(universal)
sorted_pkgs = sorted(by_pkg.items(), key=lambda kv: kv[1]["name"].lower())
readme = readme_path.read_text(encoding="utf-8")
icons = resolve_icons([p for p, _ in sorted_pkgs], readme) if INCLUDE_APP_ICONS else {}

rows = [
    "| # | App | Patches | Versions | Package |",
    "|---:|---|---:|---|---|",
]
for i, (pkg, entry) in enumerate(sorted_pkgs, 1):
    ic = app_icon(pkg, 24, icons)
    heading = f"{entry['name']} ({pkg})"
    app_cell = f"{ic + ' ' if ic else ''}[**{escape(entry['name'], quote=False)}**](PATCHES.md#{anchor(heading)})"
    pkg_cell = f"[`{escape(pkg, quote=False)}`](https://play.google.com/store/apps/details?id={pkg})"
    rows.append(f"| {i} | {app_cell} | {len(entry['patches'])} | {format_index_versions(entry['targets'])} | {pkg_cell} |")
if universal:
    rows.append(f"| {len(sorted_pkgs) + 1} | [**Universal**](PATCHES.md#universal) | {len(universal)} | — | — |")

pkg_word = "package" if len(sorted_pkgs) == 1 else "packages"
readme_section = "\n".join([
    f"Currently **`{total}` patches** across **{len(sorted_pkgs)} {pkg_word}** — full details and options in [**`PATCHES.md`**](PATCHES.md). · **v{ver}** (`{branch}`)",
    "",
] + rows)

sections = [
    "# Patches", "",
    f"> Generated from `patches-list.json` — **v{ver}** (`{branch}`) · **{total} patches** across **{len(sorted_pkgs)} {'app' if len(sorted_pkgs) == 1 else 'apps'}** · back to [README](README.md)",
    "", "---", "",
]
for pkg, entry in sorted_pkgs:
    sections += [f"## {entry['name']} ({pkg})", ""]
    ic = app_icon(pkg, 48, icons)
    if ic:
        sections += [ic, ""]
    labels = version_labels(entry["targets"])
    if labels:
        sections += ["**Supported versions:** " + " ".join(f"`{escape(l)}`" for l in labels), ""]
    sections += [patches_table(entry["patches"].values()), "", "---", ""]
if universal:
    sections += ["## Universal", "", patches_table(universal.values()), ""]

START_RE, END_MARK = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->", "<!-- PATCHES_END -->"
m = re.search(START_RE, readme)
if not m or END_MARK not in readme:
    print(readme_section)
    sys.stderr.write(f"Markers <!-- PATCHES_START [EXPANDED] --> / {END_MARK} not found in {readme_path}.\n")
    sys.exit(1)

readme_path.write_text(re.sub(rf"{START_RE}.*?{re.escape(END_MARK)}", f"{m.group(0)}\n{readme_section}\n{END_MARK}", readme, flags=re.DOTALL), encoding="utf-8")
patches_path.write_text("\n".join(sections).rstrip() + "\n", encoding="utf-8")
print(f"Injected patches section into {readme_path} and wrote {patches_path} (v{ver}, branch={branch}, {total} patches, {len(sorted_pkgs)} apps)")
