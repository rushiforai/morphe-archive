#!/usr/bin/env python3
"""Verify that COMPONENTS.md stays in sync with rifpatch manifests and CI config.

Checks:
  - gradle/wrapper/gradle-wrapper.properties (Gradle version)
  - settings.gradle.kts (app.morphe.patches plugin version)
  - gradle/libs.versions.toml (all library modules and versions)
  - .gitlab-ci.yml (CI container images)

Exits 0 when every component and version is documented in COMPONENTS.md,
or 1 with a detailed list of missing/drifted items.
"""

from __future__ import annotations

import re
import sys
import tomllib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
COMPONENTS_PATH = ROOT / "COMPONENTS.md"
LIBS_TOML_PATH = ROOT / "gradle" / "libs.versions.toml"
WRAPPER_PATH = ROOT / "gradle" / "wrapper" / "gradle-wrapper.properties"
SETTINGS_PATH = ROOT / "settings.gradle.kts"
GITLAB_CI_PATH = ROOT / ".gitlab-ci.yml"


def has_row_pair(doc: str, name: str, version: str) -> bool:
    pattern = re.compile(
        r"\|\s*`" + re.escape(name) + r"`\s*\|\s*`" + re.escape(version) + r"`\s*\|"
    )
    return bool(pattern.search(doc))


def has_token(doc: str, token: str) -> bool:
    return f"`{token}`" in doc


def main() -> int:
    if not COMPONENTS_PATH.exists():
        print(f"ERROR: {COMPONENTS_PATH} not found.", file=sys.stderr)
        return 1

    doc = COMPONENTS_PATH.read_text(encoding="utf-8")
    errors: list[str] = []

    # 1. Gradle wrapper version
    wrapper_text = WRAPPER_PATH.read_text(encoding="utf-8")
    m = re.search(r"gradle-([0-9.]+)-(?:bin|all)\.zip", wrapper_text)
    gradle_ver = m.group(1) if m else None
    if gradle_ver and not has_row_pair(doc, "gradle", gradle_ver):
        errors.append(f"gradle wrapper version missing/drifted: gradle {gradle_ver}")

    # 2. Morphe patches plugin version in settings.gradle.kts
    settings_text = SETTINGS_PATH.read_text(encoding="utf-8")
    m = re.search(r'id\("app\.morphe\.patches"\)\s+version\s+"([^"]+)"', settings_text)
    morphe_plugin_ver = m.group(1) if m else None
    if morphe_plugin_ver and not has_row_pair(doc, "app.morphe.patches", morphe_plugin_ver):
        errors.append(f"settings.gradle.kts plugin missing/drifted: app.morphe.patches {morphe_plugin_ver}")

    # 3. gradle/libs.versions.toml libraries & plugins
    toml_data = tomllib.loads(LIBS_TOML_PATH.read_text(encoding="utf-8"))
    versions = toml_data.get("versions", {})
    libs = toml_data.get("libraries", {})
    plugins = toml_data.get("plugins", {})

    lib_count = 0
    for alias, entry in libs.items():
        if isinstance(entry, dict):
            module = entry.get("module")
            if "version.ref" in entry:
                ver = versions.get(entry["version.ref"])
            elif isinstance(entry.get("version"), dict) and "ref" in entry["version"]:
                ver = versions.get(entry["version"]["ref"])
            else:
                ver = entry.get("version")
            if module and ver:
                lib_count += 1
                if not has_row_pair(doc, module, str(ver)):
                    errors.append(f"libs.versions.toml library missing/drifted: {module} {ver}")

    for alias, entry in plugins.items():
        if isinstance(entry, dict):
            pid = entry.get("id")
            if "version.ref" in entry:
                ver = versions.get(entry["version.ref"])
            elif isinstance(entry.get("version"), dict) and "ref" in entry["version"]:
                ver = versions.get(entry["version"]["ref"])
            else:
                ver = entry.get("version")
            if pid and ver and not has_row_pair(doc, pid, str(ver)):
                errors.append(f"libs.versions.toml plugin missing/drifted: {pid} {ver}")

    # 4. .gitlab-ci.yml container images
    ci_text = GITLAB_CI_PATH.read_text(encoding="utf-8")
    inline_images = re.findall(r"^[ \t]*image:[ \t]+([^\s#]+)", ci_text, re.MULTILINE)
    block_images = re.findall(r"^[ \t]*image:[ \t]*\n[ \t]+name:[ \t]+([^\s#]+)", ci_text, re.MULTILINE)
    images = sorted(set(inline_images + block_images))
    for img in images:
        if not has_token(doc, img):
            errors.append(f".gitlab-ci.yml image missing/drifted: {img}")

    if errors:
        print("COMPONENTS.md drift detected:", file=sys.stderr)
        for err in errors:
            print(f"  - {err}", file=sys.stderr)
        return 1

    print(
        f"COMPONENTS.md is in sync (gradle={gradle_ver}, "
        f"{lib_count} libraries, {len(images)} CI images)."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
