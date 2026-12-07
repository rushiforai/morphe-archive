#!/usr/bin/env python3
"""Fail the build if one switch statement declares the same `case N:` twice.

A JavaScript switch stops at the first matching label, so a second block for the same Metro id is dead code that looks
alive. 0.1.0 shipped exactly that: `case 5060`/`case 10081` appeared twice in the dispatcher, the first one returned
early, and every hook in the later one - Free Nitro's capability gates, Nitro client themes, stream quality, the
soundboard - never ran, with no error anywhere. There is no JavaScript linting in this build (the runtime is shipped as
text inside the bundle), so it is checked here, mechanically.

Run: python3 scripts/audit_switches.py
"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"


def switches(source):
    """(start, end) of every `switch (...) { ... }` body, matched by braces."""
    out = []
    for match in re.finditer(r"switch \([^)]*\) \{", source):
        depth, i = 0, match.start()
        while i < len(source):
            if source[i] == "{":
                depth += 1
            elif source[i] == "}":
                depth -= 1
                if depth == 0:
                    out.append((match.start(), i))
                    break
            i += 1
    return out


def main():
    source = RUNTIME.read_text(encoding="utf-8")
    problems = []
    for start, end in switches(source):
        seen = {}
        for match in re.finditer(r"case (\d+):", source[start:end]):
            seen.setdefault(int(match.group(1)), 0)
            seen[int(match.group(1))] += 1
        for cid, count in sorted(seen.items()):
            if count > 1:
                problems.append((source.count("\n", 0, start) + 1, cid, count))
    if problems:
        print("duplicate case labels (the later block can never run):")
        for line, cid, count in problems:
            print(f"   switch at line {line}: case {cid} appears {count} times")
        return 1
    print("switch labels: no duplicates")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
