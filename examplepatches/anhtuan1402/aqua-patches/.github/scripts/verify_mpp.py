#!/usr/bin/env python3
"""Smoke-test a built .mpp patch bundle with Morphe Desktop CLI.

Catches runtime loader failures that Gradle compilation cannot detect, such as:
- Duplicate AppTarget entries causing ExceptionInInitializerError in <clinit>
- Broken or empty classes.dex / MANIFEST.MF
- Missing packages in the loaded patch list
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
import zipfile
from pathlib import Path

PATCHES_DIR = Path("patches/src/main/kotlin/app/aqua/patches")


def discover_expected_packages(repo_root: Path) -> list[str]:
    base = repo_root / PATCHES_DIR
    if not base.is_dir():
        return []
    packages: list[str] = []
    seen: set[str] = set()
    for path in sorted(base.rglob("Constants.kt")):
        text = path.read_text(encoding="utf-8")
        const_map = dict(re.findall(r'const\s+val\s+(\w+)\s*=\s*"([^"]+)"', text))
        for block in text.split("Compatibility(")[1:]:
            pkg_m = re.search(r'packageName\s*=\s*(?:"([^"]+)"|(\w+))', block)
            if not pkg_m:
                continue
            pkg = pkg_m.group(1) or const_map.get(pkg_m.group(2), "")
            if pkg and pkg not in seen:
                seen.add(pkg)
                packages.append(pkg)
    return packages


def check_archive_structure(mpp_path: Path) -> None:
    if not mpp_path.is_file():
        raise SystemExit(f"[verify_mpp] ERROR: file not found: {mpp_path}")
    if mpp_path.stat().st_size < 10_000:
        raise SystemExit(f"[verify_mpp] ERROR: .mpp file is unexpectedly small ({mpp_path.stat().st_size} bytes)")
    try:
        with zipfile.ZipFile(mpp_path) as zf:
            names = set(zf.namelist())
            if "classes.dex" not in names:
                raise SystemExit(f"[verify_mpp] ERROR: missing classes.dex in {mpp_path}")
            if "META-INF/MANIFEST.MF" not in names:
                raise SystemExit(f"[verify_mpp] ERROR: missing META-INF/MANIFEST.MF in {mpp_path}")
            manifest = zf.read("META-INF/MANIFEST.MF").decode("utf-8", "replace")
            if not re.search(r"^Version:\s*\S+", manifest, re.MULTILINE):
                raise SystemExit(f"[verify_mpp] ERROR: missing Version header in MANIFEST.MF of {mpp_path}")
    except zipfile.BadZipFile as exc:
        raise SystemExit(f"[verify_mpp] ERROR: invalid zip archive {mpp_path}: {exc}") from exc


def run_morphe_load_check(mpp_path: Path, morphe_jar: Path, expected_packages: list[str]) -> None:
    cmd = ["java", "-jar", str(morphe_jar), "list-patches", "--patches", str(mpp_path), "--with-packages"]
    proc = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    combined = (proc.stdout or "") + "\n" + (proc.stderr or "")
    if proc.returncode != 0:
        print(combined, file=sys.stderr)
        raise SystemExit(f"[verify_mpp] ERROR: morphe-desktop exited with code {proc.returncode}")
    if re.search(r"Exception in thread|ExceptionInInitializerError|IllegalArgumentException", combined):
        print(combined, file=sys.stderr)
        raise SystemExit("[verify_mpp] ERROR: morphe-desktop reported a patch loader exception")

    patch_count = len(re.findall(r"(?m)^(?:INFO:\s*)?Index:\s*\d+\b", combined))
    if patch_count == 0:
        print(combined, file=sys.stderr)
        raise SystemExit(f"[verify_mpp] ERROR: 0 patches loaded from {mpp_path}")

    missing = [pkg for pkg in expected_packages if pkg not in combined]
    if missing:
        print(combined, file=sys.stderr)
        raise SystemExit(f"[verify_mpp] ERROR: missing expected package(s) in .mpp: {', '.join(missing)}")

    print(
        f"[verify_mpp] OK: {mpp_path.name} loaded {patch_count} patch(es) "
        f"covering {len(expected_packages)} expected package(s)."
    )


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate a built .mpp patch bundle with morphe-desktop CLI.")
    parser.add_argument("mpp", type=Path, help="Path to the .mpp file to verify")
    parser.add_argument("--morphe-jar", type=Path, required=True, help="Path to morphe-desktop-*-all.jar")
    parser.add_argument("--repo-root", type=Path, default=Path("."), help="Repository root for Constants.kt discovery")
    args = parser.parse_args()

    check_archive_structure(args.mpp)
    expected = discover_expected_packages(args.repo_root)
    run_morphe_load_check(args.mpp, args.morphe_jar, expected)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
