#!/usr/bin/env python3
"""Lint extension sources: broad catch blocks must log through VibeGramLog (or rethrow).

Rule: an extension error must never crash Telegram, but it must never disappear silently
either. Narrow exceptions used for control flow (e.g. NoSuchFieldException) are allowed.
"""

from __future__ import annotations

import os
import re
import sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), os.pardir)
SRC_DIR = os.path.join(ROOT, "extensions", "extension", "src", "main", "java")

# The logger itself must be able to swallow its own failures.
ALLOWED_FILES = {"VibeGramLog.java"}

BROAD_CATCH = re.compile(r"catch\s*\(\s*(?:java\.lang\.)?(Throwable|Exception|RuntimeException|Error)\s+\w+\s*\)\s*\{")


def find_violations(text: str) -> list[int]:
    """Return 1-based line numbers of broad catch blocks without VibeGramLog/throw."""
    violations: list[int] = []
    for match in BROAD_CATCH.finditer(text):
        depth = 1
        pos = match.end()
        while pos < len(text) and depth > 0:
            ch = text[pos]
            if ch == "{":
                depth += 1
            elif ch == "}":
                depth -= 1
            pos += 1
        body = text[match.end() : pos - 1]
        if "VibeGramLog.warn" not in body and not re.search(r"\bthrow\b", body):
            violations.append(text.count("\n", 0, match.start()) + 1)
    return violations


def main() -> int:
    failures: list[str] = []
    for dirpath, _dirs, files in os.walk(SRC_DIR):
        for name in sorted(files):
            if not name.endswith(".java") or name in ALLOWED_FILES:
                continue
            path = os.path.join(dirpath, name)
            with open(path, "r", encoding="utf-8") as f:
                text = f.read()
            for line in find_violations(text):
                rel = os.path.relpath(path, ROOT)
                failures.append(f"{rel}:{line}: broad catch without VibeGramLog.warn")
    if failures:
        print("Silent catch blocks found:", file=sys.stderr)
        for item in failures:
            print(f"  {item}", file=sys.stderr)
        return 1
    print("Extension lint passed: no silent broad catch blocks.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
