#!/usr/bin/env python3
"""Structural AST audit for Bettercord bootstrap.js using ast-grep (sg)."""
import json
import os
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BOOTSTRAP = ROOT / "patches" / "src" / "main" / "resources" / "bettercord" / "bootstrap.js"


def find_sg() -> str | None:
    found = shutil.which("sg")
    if found:
        return found
    winget = Path(os.environ.get("LOCALAPPDATA", "")) / "Microsoft" / "WinGet" / "Packages"
    for cand in winget.glob("ast-grep.ast-grep*/**/sg.exe"):
        return str(cand)
    return None


def run_sg(sg_bin: str, pattern: str):
    res = subprocess.run(
        [sg_bin, "run", "-l", "javascript", "-p", pattern, "--json=compact", str(BOOTSTRAP)],
        capture_output=True,
        text=True,
        encoding="utf-8",
    )
    if res.returncode not in (0, 1):
        sys.stderr.write(f"sg error ({res.returncode}): {res.stderr}\n")
        sys.exit(1)
    out = (res.stdout or "").strip()
    if not out:
        return []
    return json.loads(out)


def main():
    sg_bin = find_sg()
    if not sg_bin:
        print("sg (ast-grep) not found; skipping AST audit.")
        return

    issues = []

    # 1. Discarded hookExport(exports, ...) or replaceValue(exports, ...) return values
    for fn in ("hookExport", "replaceValue"):
        matches = run_sg(sg_bin, f"{fn}(exports, $$$ARGS);")
        for m in matches:
            txt = (m.get("text") or "").strip()
            line = m["range"]["start"]["line"] + 1
            line_txt = (m.get("lines") or "").strip()
            if "=" in line_txt.split(fn)[0] or line_txt.startswith("return "):
                continue
            issues.append(f"L{line}: discarded {fn}(exports, ...) return value -> `{txt[:90]}`")

    if issues:
        print(f"[FAIL] ast_audit.py found {len(issues)} structural issue(s):")
        for item in issues[:20]:
            print(" ", item)
        sys.exit(1)

    print("ast_audit.py: 0 structural issues (hookExport/replaceValue).")


if __name__ == "__main__":
    main()
