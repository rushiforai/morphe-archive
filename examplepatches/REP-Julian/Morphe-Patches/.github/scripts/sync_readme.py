#!/usr/bin/env python3
"""Sync README.md version badge and Featured apps versions from gradle.properties and Kotlin patches."""

import glob
import os
import re

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
GRADLE_PROPS = os.path.join(ROOT, "gradle.properties")
README_PATH = os.path.join(ROOT, "README.md")
PATCHES_GLOB = os.path.join(ROOT, "patches", "src", "main", "kotlin", "**", "*.kt")


def get_bundle_version() -> str:
    with open(GRADLE_PROPS, "r", encoding="utf-8") as f:
        for line in f:
            m = re.match(r"^\s*version\s*=\s*([^\s]+)", line)
            if m:
                return m.group(1)
    raise RuntimeError("version not found in gradle.properties")


def get_app_versions() -> dict[str, str]:
    """Parse Compatibility(name = "...", ..., targets = listOf(...)) from Kotlin patch files."""
    compat_re = re.compile(
        r'Compatibility\s*\(\s*name\s*=\s*"([^"]+)".*?targets\s*=\s*listOf\s*\((.*?)\)\s*,?\s*\)',
        re.DOTALL,
    )
    target_re = re.compile(r'AppTarget\s*\(\s*version\s*=\s*"([^"]+)"')
    apps: dict[str, list[str]] = {}

    for path in glob.glob(PATCHES_GLOB, recursive=True):
        with open(path, "r", encoding="utf-8") as f:
            src = f.read()
        for m in compat_re.finditer(src):
            app_name = m.group(1)
            body = m.group(2)
            versions = target_re.findall(body)
            if versions:
                apps.setdefault(app_name, [])
                for v in versions:
                    if v not in apps[app_name]:
                        apps[app_name].append(v)

    formatted: dict[str, str] = {}
    for app_name, versions in apps.items():
        latest = max(versions, key=lambda v: tuple(int(x) for x in re.findall(r"\d+", v)))
        formatted[app_name] = f"v{latest}"
    return formatted


def sync_readme() -> bool:
    bundle_ver = get_bundle_version()
    app_versions = get_app_versions()

    with open(README_PATH, "r", encoding="utf-8") as f:
        original = f.read()

    updated = original
    updated = re.sub(r"\?v=[0-9]+\.[0-9]+\.[0-9]+", f"?v={bundle_ver}", updated)
    updated = re.sub(
        r"\[v[0-9]+\.[0-9]+\.[0-9]+\]\(https://github\.com/REP-Julian/Morphe-Patches/releases/latest\)",
        f"[v{bundle_ver}](https://github.com/REP-Julian/Morphe-Patches/releases/latest)",
        updated,
    )

    for app_name, ver_str in app_versions.items():
        pattern = re.compile(
            rf"(<b>{re.escape(app_name)}</b></a>\s*<br/>\s*<sub><code>)([^<]+)(</code>)",
            re.DOTALL,
        )
        updated = pattern.sub(rf"\g<1>{ver_str}\g<3>", updated)

    if updated == original:
        print("README.md already up to date.")
        return False

    with open(README_PATH, "w", encoding="utf-8") as f:
        f.write(updated)
    print(f"Updated README.md (bundle v{bundle_ver}).")
    return True


if __name__ == "__main__":
    sync_readme()
