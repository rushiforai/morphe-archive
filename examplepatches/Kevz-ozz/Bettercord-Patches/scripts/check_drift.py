#!/usr/bin/env python3
"""Lightweight JS function drift checker to prevent silent reverts during lab -> dev promotion.

Usage:
  python3 scripts/check_drift.py --base . --target ../other-tree
  python3 scripts/check_drift.py --base . --patch ../v0.0.14-beta.patch
  python3 scripts/check_drift.py --self-test
"""
import argparse
import hashlib
import re
import sys
import tempfile
from pathlib import Path

JS_REL = Path("patches/src/main/js")

FUNC_PATTERNS = [
    re.compile(r"^\s*(?:async\s+)?function\s+([A-Za-z_$][\w$]*)\s*\("),
    re.compile(r"^\s*(?:const|let|var)\s+([A-Za-z_$][\w$]*)\s*=\s*(?:async\s+)?function\b"),
    re.compile(r"^\s*(?:const|let|var)\s+([A-Za-z_$][\w$]*)\s*=\s*(?:async\s+)?\([^)]*\)\s*=>"),
    re.compile(r"^\s*([A-Za-z_$][\w$]*)\s*\([^;=]*\)\s*\{\s*$"),
]
SKIP_NAMES = {"if", "for", "while", "switch", "catch", "try", "else", "do"}


def extract_functions(text: str) -> dict[str, tuple[str, int]]:
    """Extract function-like blocks mapped to (sha256_short, line_count)."""
    lines = text.splitlines()
    funcs: dict[str, tuple[str, int]] = {}
    i = 0
    while i < len(lines):
        line = lines[i]
        name = None
        for pat in FUNC_PATTERNS:
            m = pat.match(line)
            if m and m.group(1) not in SKIP_NAMES:
                name = m.group(1)
                break
        if not name:
            i += 1
            continue
        start = i
        depth = 0
        seen_brace = False
        while i < len(lines):
            depth += lines[i].count("{") - lines[i].count("}")
            if "{" in lines[i]:
                seen_brace = True
            i += 1
            if seen_brace and depth <= 0:
                break
            if not seen_brace and i - start > 3:
                break
        block = "\n".join(ln.rstrip() for ln in lines[start:i])
        digest = hashlib.sha256(block.encode("utf-8")).hexdigest()[:12]
        key = name
        n = 2
        while key in funcs:
            key = f"{name}#{n}"
            n += 1
        funcs[key] = (digest, i - start)
    return funcs


def diff_trees(base_dir: Path, target_dir: Path) -> dict[str, dict[str, list[str]]]:
    base_js = base_dir / JS_REL if (base_dir / JS_REL).is_dir() else base_dir
    target_js = target_dir / JS_REL if (target_dir / JS_REL).is_dir() else target_dir
    files = sorted({p.name for p in base_js.glob("*.js")} | {p.name for p in target_js.glob("*.js")})
    report: dict[str, dict[str, list[str]]] = {}
    for fname in files:
        bp, tp = base_js / fname, target_js / fname
        bf = extract_functions(bp.read_text(encoding="utf-8", errors="replace")) if bp.is_file() else {}
        tf = extract_functions(tp.read_text(encoding="utf-8", errors="replace")) if tp.is_file() else {}
        removed = sorted(k for k in bf if k not in tf)
        added = sorted(k for k in tf if k not in bf)
        modified = sorted(k for k in bf if k in tf and bf[k][0] != tf[k][0])
        if removed or added or modified:
            report[fname] = {"removed": removed, "modified": modified, "added": added}
    return report


def parse_patch_js_changes(patch_path: Path) -> list[str]:
    """Quick scan of a unified .patch file listing touched JS files and function lines."""
    touched: dict[str, set[str]] = {}
    cur = None
    for line in patch_path.read_text(encoding="utf-8", errors="replace").splitlines():
        if line.startswith("+++ b/"):
            p = line[6:].strip()
            cur = p if p.startswith("patches/src/main/js/") and p.endswith(".js") else None
            if cur:
                touched.setdefault(cur, set())
        elif cur and (line.startswith("@@ ") or ((line.startswith("+") or line.startswith("-")) and not line.startswith(("+++", "---")))):
            if line.startswith("@@ "):
                parts = line.split("@@")
                if len(parts) >= 3 and parts[2].strip():
                    touched[cur].add(f"ctx: {parts[2].strip()[:80]}")
            else:
                body = line[1:]
                for pat in FUNC_PATTERNS:
                    m = pat.match(body)
                    if m and m.group(1) not in SKIP_NAMES:
                        sign = "added" if line.startswith("+") else "removed"
                        touched[cur].add(f"{sign}: {m.group(1)}")
                        break
    out = []
    for fname in sorted(touched):
        out.append(f"{fname}:")
        for item in sorted(touched[fname]):
            out.append(f"  - {item}")
    return out


def self_test() -> int:
    with tempfile.TemporaryDirectory() as td:
        root = Path(td)
        a, b = root / "a", root / "b"
        a.mkdir()
        b.mkdir()
        (a / "sample.js").write_text(
            "function keep() {\n  return 1;\n}\nfunction changeMe() {\n  return 'old';\n}\nfunction dropMe() {\n  return 0;\n}\n",
            encoding="utf-8",
        )
        (b / "sample.js").write_text(
            "function keep() {\n  return 1;\n}\nfunction changeMe() {\n  return 'new';\n}\nfunction addMe() {\n  return 2;\n}\n",
            encoding="utf-8",
        )
        rep = diff_trees(a, b)
        assert rep["sample.js"]["removed"] == ["dropMe"], rep
        assert rep["sample.js"]["modified"] == ["changeMe"], rep
        assert rep["sample.js"]["added"] == ["addMe"], rep
    print("PASS: check_drift.py self-test (removed/modified/added detected)")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description="Check JS function drift between two trees or inside a .patch file")
    parser.add_argument("--base", type=Path, default=Path("."), help="Base repo or JS directory")
    parser.add_argument("--target", type=Path, help="Target repo or JS directory to compare against --base")
    parser.add_argument("--patch", type=Path, help="Unified .patch file to scan for touched JS functions")
    parser.add_argument("--strict", action="store_true", help="Exit 1 if any function is removed or modified")
    parser.add_argument("--self-test", action="store_true", help="Run built-in unit self-test")
    args = parser.parse_args()

    if args.self_test:
        return self_test()

    if args.patch:
        if not args.patch.is_file():
            print(f"ERROR: patch not found: {args.patch}", file=sys.stderr)
            return 2
        lines = parse_patch_js_changes(args.patch)
        if not lines:
            print("No patches/src/main/js/*.js changes found in patch.")
            return 0
        print("\n".join(lines))
        return 0

    if not args.target:
        parser.error("Provide --target <dir>, --patch <file>, or --self-test")

    rep = diff_trees(args.base, args.target)
    if not rep:
        print("OK: zero JS function drift detected.")
        return 0

    has_risk = False
    for fname, d in rep.items():
        print(f"{fname}:")
        for kind in ("removed", "modified", "added"):
            if d[kind]:
                if kind in ("removed", "modified"):
                    has_risk = True
                print(f"  {kind} ({len(d[kind])}): {', '.join(d[kind])}")
    return 1 if (args.strict and has_risk) else 0


if __name__ == "__main__":
    raise SystemExit(main())
