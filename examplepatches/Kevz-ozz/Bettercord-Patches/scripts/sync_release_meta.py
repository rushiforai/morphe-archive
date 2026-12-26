#!/usr/bin/env python3
"""Verify release metadata parity across gradle.properties, patches-list.json, PATCHES.md, and README.md.

Usage:
  python3 scripts/sync_release_meta.py --check
  python3 scripts/sync_release_meta.py --self-test
"""
from __future__ import annotations

import argparse
import json
import re
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def read_gradle_version(repo: Path) -> str:
    gp = repo / "gradle.properties"
    if not gp.is_file():
        return ""
    m = re.search(r"^version\s*=\s*(\S+)", gp.read_text(encoding="utf-8", errors="replace"), re.M)
    return m.group(1) if m else ""


def check_repo_meta(repo: Path) -> list[str]:
    issues: list[str] = []
    ver = read_gradle_version(repo)
    plist_path = repo / "patches-list.json"
    patches_md = repo / "PATCHES.md"
    readme = repo / "README.md"

    if not ver:
        issues.append("gradle.properties missing version=")
    if not plist_path.is_file():
        issues.append("patches-list.json missing")
        return issues

    data = json.loads(plist_path.read_text(encoding="utf-8"))
    if isinstance(data, dict):
        pl_ver = str(data.get("version", ""))
        patches = data.get("patches", [])
    else:
        pl_ver = ""
        patches = data
    total = len(patches)

    if ver and pl_ver and pl_ver != ver:
        issues.append(f"patches-list.json version ({pl_ver}) != gradle.properties ({ver})")

    if patches_md.is_file():
        rows = sum(1 for ln in patches_md.read_text(encoding="utf-8").splitlines() if ln.startswith("| `"))
        if rows != total:
            issues.append(f"PATCHES.md row count ({rows}) != patches-list.json ({total})")

    if readme.is_file() and ver and f"v{ver}" not in readme.read_text(encoding="utf-8"):
        issues.append(f"README.md missing current version reference v{ver}")

    return issues


def self_test() -> int:
    with tempfile.TemporaryDirectory() as td:
        r = Path(td)
        (r / "gradle.properties").write_text("version = 0.0.14\n", encoding="utf-8")
        (r / "patches-list.json").write_text(
            json.dumps({"version": "0.0.14", "patches": [{"name": "A", "default": True}]}),
            encoding="utf-8",
        )
        (r / "PATCHES.md").write_text("| `A` | Safe | Off | desc |\n", encoding="utf-8")
        (r / "README.md").write_text("Current release: v0.0.14\n", encoding="utf-8")
        assert check_repo_meta(r) == []
        (r / "patches-list.json").write_text(
            json.dumps({"version": "0.0.13", "patches": [{"name": "A", "default": True}]}),
            encoding="utf-8",
        )
        assert any("version" in i for i in check_repo_meta(r))
    print("sync_release_meta.py self-test: PASS")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description="Check release metadata parity")
    parser.add_argument("--check", action="store_true", help="Check current repo metadata")
    parser.add_argument("--self-test", action="store_true", help="Run built-in self-test")
    args = parser.parse_args()
    if args.self_test:
        return self_test()
    issues = check_repo_meta(ROOT)
    if issues:
        for i in issues:
            print(f"[FAIL] {i}")
        return 1
    print(f"sync_release_meta.py: PASS (v{read_gradle_version(ROOT)})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
