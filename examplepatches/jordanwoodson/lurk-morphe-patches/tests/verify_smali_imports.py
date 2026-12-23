#!/usr/bin/env python3
"""Fail on a patch that inserts smali through Morphe's own functions instead of the checked ones.

Morphe's own functions take a line the smali compiler rejects (a register above v15 in a four-bit form,
mostly) and rewrite the code around it, or drop the line without an error before patcher 2.9.
patches/shared/Smali.kt wraps addInstruction, addInstructions, addInstructionsWithLabels and
replaceInstruction so that such a line fails the patch; this lists every Kotlin file under patches/src
that imports Morphe's versions (or its smali compiler) anyway. Only Smali.kt itself may.

    python3 tests/verify_smali_imports.py
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ALLOWED = "patches/src/main/kotlin/io/github/jordanwoodson/patches/shared/Smali.kt"
# Everything of Morphe's that compiles a smali string. getInstruction, instructions and the remove
# functions compile nothing and stay allowed.
UNCHECKED = re.compile(
    r"^\s*import\s+app\.morphe\.patcher\."
    r"(?:extensions\.InstructionExtensions\.(?:\*|addInstructions?(?:WithLabels)?|replaceInstructions?)"
    r"|extensions\.InstructionExtensions|extensions\.\*"
    r"|util\.smali\.(?:\*|toInstructions?|InlineSmaliCompiler))"
    r"(?:\s+as\s+\w+)?\s*$"
)


def offenders(root: Path = ROOT) -> list[tuple[str, int, str]]:
    found = []
    for path in sorted((root / "patches/src").rglob("*.kt")):
        relative = path.relative_to(root).as_posix()
        if relative == ALLOWED:
            continue
        for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if UNCHECKED.match(line):
                found.append((relative, number, line.strip()))
    return found


def main() -> int:
    found = offenders()
    if found:
        print(f"Unchecked smali insertions (import the function from patches/shared instead): {len(found)}")
        for path, number, line in found:
            print(f"  {path}:{number}: {line}")
        print(f"FAIL: {len(found)} imports of Morphe's unchecked smali insertions")
        return 1
    print("PASS: every smali insertion goes through patches/shared/Smali.kt")
    return 0


if __name__ == "__main__":
    sys.exit(main())
