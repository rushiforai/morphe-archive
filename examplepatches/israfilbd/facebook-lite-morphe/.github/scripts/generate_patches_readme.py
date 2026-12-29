#!/usr/bin/env python3
"""
Injects a plain-text patches list into README.md (between <!-- PATCHES_START --> and
<!-- PATCHES_END -->) from patches-list.json.

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md]
"""

import json
import re
import sys
import urllib.parse
from pathlib import Path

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

PATCHES_SRC = Path("patches/src/main/kotlin")


def balanced(text, start):
    depth = 0
    for i in range(start, len(text)):
        if text[i] == "(":
            depth += 1
        elif text[i] == ")":
            depth -= 1
            if depth == 0:
                return text[start + 1:i]
    return ""


def build_source_index():
    """(patch name, packageName) -> source file, plus name -> files fallback."""
    if not PATCHES_SRC.is_dir():
        return {}, {}

    files = {p: p.read_text(encoding="utf-8") for p in PATCHES_SRC.rglob("*.kt")}

    const_pkg = {}
    for path, text in files.items():
        for m in re.finditer(r"val (\w+)\s*=\s*Compatibility\(", text):
            body = balanced(text, m.end() - 1)
            pkg = re.search(r'packageName\s*=\s*"([^"]+)"', body)
            if pkg:
                const_pkg[(path, m.group(1))] = pkg.group(1)

    def resolve(path, const):
        if (path, const) in const_pkg:
            return const_pkg[(path, const)]
        for (p, c), pkg in const_pkg.items():
            if c == const and p.parent == path.parent:
                return pkg
        for (p, c), pkg in const_pkg.items():
            if c == const:
                return pkg
        return None

    exact, by_name = {}, {}
    for path, text in files.items():
        names = re.findall(r'^\s{4}name\s*=\s*"([^"]+)"', text, re.MULTILINE)
        names += re.findall(r'\w+Patch\(\s*"([^"]+)"', text)
        if not names:
            continue
        str_consts = dict(re.findall(r'const val (\w+)\s*=\s*"([^"]+)"', text))
        pkgs = set()
        for m in re.finditer(r"compatibleWith\(", text):
            body = balanced(text, m.end() - 1)
            pkgs.update(re.findall(r'packageName\s*=\s*"([^"]+)"', body))
            for ident in re.findall(r'packageName\s*=\s*([A-Z][A-Z0-9_]*)\b', body):
                if ident in str_consts:
                    pkgs.add(str_consts[ident])
            for const in re.findall(r"\b([A-Z][A-Z0-9_]*)\b", body):
                pkg = resolve(path, const)
                if pkg:
                    pkgs.add(pkg)
        for name in names:
            key = name.lower()
            by_name.setdefault(key, []).append(path.as_posix())
            for pkg in pkgs or [None]:
                exact.setdefault((key, pkg), path.as_posix())
    return exact, by_name


SOURCES, SOURCES_BY_NAME = build_source_index()


def source_for(name, pkgs):
    key = name.lower()
    path = None
    for pkg in pkgs:
        path = SOURCES.get((key, pkg))
        if path:
            break
    if not path:
        candidates = SOURCES_BY_NAME.get(key, [])
        path = candidates[0] if len(set(candidates)) == 1 else None
    return urllib.parse.quote(path) if path else None


patches = sorted(data["patches"], key=lambda x: x["name"])
ver = data["version"].lstrip("v")
total = len(patches)


def build_content():
    lines = [
        f"[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver}) (`{branch}`, {total} patches)",
        "",
    ]
    for patch in patches:
        cp = patch.get("compatiblePackages") or []
        pkgs = [entry["packageName"] for entry in cp]
        src = source_for(patch["name"], pkgs)
        if src:
            lines.append(f'- [{patch["name"]}]({src})')
        else:
            lines.append(f'- {patch["name"]}')
    return "\n".join(lines)


readme = readme_path.read_text(encoding="utf-8")
START = "<!-- PATCHES_START -->"
END = "<!-- PATCHES_END -->"

if START not in readme or END not in readme:
    print(build_content())
    sys.stderr.write(f"Markers {START} / {END} not found in {readme_path}.\n")
    sys.exit(1)

new_readme = re.sub(
    rf"{re.escape(START)}.*?{re.escape(END)}",
    lambda _: f"{START}\n{build_content()}\n{END}",
    readme,
    flags=re.DOTALL,
)
readme_path.write_text(new_readme, encoding="utf-8")
print(f"Injected patches section into {readme_path} (v{ver}, {branch}, {total} patches)")
