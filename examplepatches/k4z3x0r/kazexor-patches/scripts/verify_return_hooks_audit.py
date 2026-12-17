#!/usr/bin/env python3
"""
Static Return-Site Parameter Clobber Auditor for KazeXor Patches (all 15 apps).

Prevents Issue #22-class ART VerifyError bugs where D8/R8 reuses parameter registers
(p0, p1, ...) inside a method body before a RETURN_VOID / RETURN* instruction, and
a bytecode patch injects an invoke-* referencing p0..pN right at the return site
without either:
  1. Verifying that the parameter register is never overwritten in the method body
     (setsRegister / requireThisIntact / clobber check), OR
  2. Capturing the parameter at method entry (index 0) into a ThreadLocal/holder.

Usage:
  python scripts/verify_return_hooks_audit.py --root . [--strict] [--json out.json]
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from typing import Any

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")

RETURN_SITE_RE = re.compile(
    r"Opcode\.RETURN(?:_VOID|_OBJECT|_WIDE)?\b"
)
PARAM_INVOKE_RE = re.compile(
    r"invoke-(?:static|virtual|direct|interface|super)(?:/range)?\s*\{([^}\n]*)\}"
)
PARAM_REG_RE = re.compile(r"\bp([0-9]+)\b")
CLOBBER_GUARD_RE = re.compile(
    r"\b(?:setsRegister|setsWideRegister|requireThisIntact|p[0-9]Clobbered|lpClobbered|paramClobbered|isParamIntact|isParamIntactBefore|overwritesRegister|isParamRegisterClobbered|insertSafeReturnVoidHook|writesAnyRegister|writesRegister)\b"
)
BOUNDARY_RE = re.compile(r"^\s*(?:(?:private|internal|public|override|suspend)\s+)*(?:fun|val\s+[A-Za-z0-9_]+\s*=\s*patch|object\s+|class\s+)\b")


def strip_comments(text: str) -> str:
    """Strip /* ... */ block comments and // inline comments outside string literals while preserving line count."""
    out: list[str] = []
    i = 0
    n = len(text)
    in_str = False
    in_triple = False
    in_block = False
    in_line = False
    while i < n:
        ch = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if in_block:
            if ch == "*" and nxt == "/":
                in_block = False
                out.append("  ")
                i += 2
            else:
                out.append("\n" if ch == "\n" else " ")
                i += 1
            continue
        if in_line:
            if ch == "\n":
                in_line = False
                out.append("\n")
            else:
                out.append(" ")
            i += 1
            continue
        if in_triple:
            if text[i : i + 3] == '"""':
                in_triple = False
                out.append('"""')
                i += 3
            else:
                out.append(ch)
                i += 1
            continue
        if in_str:
            out.append(ch)
            if ch == "\\" and i + 1 < n:
                out.append(nxt)
                i += 2
                continue
            if ch == '"':
                in_str = False
            i += 1
            continue
        if text[i : i + 3] == '"""':
            in_triple = True
            out.append('"""')
            i += 3
            continue
        if ch == '"':
            in_str = True
            out.append(ch)
            i += 1
            continue
        if ch == "/" and nxt == "*":
            in_block = True
            out.append("  ")
            i += 2
            continue
        if ch == "/" and nxt == "/":
            in_line = True
            out.append("  ")
            i += 2
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def audit_kotlin_file(path: Path, root: Path) -> list[dict[str, Any]]:
    raw = path.read_text(encoding="utf-8", errors="replace")
    clean = strip_comments(raw)
    lines = clean.splitlines()
    findings: list[dict[str, Any]] = []

    rel = path.relative_to(root).as_posix()
    app = rel.split("/")[5] if len(rel.split("/")) > 5 else "unknown"

    for i, line in enumerate(lines):
        if not RETURN_SITE_RE.search(line):
            continue

        # Scope strictly to enclosing function/patch block (stop at next fun/patch/class boundary)
        block_start = max(0, i - 60)
        for k in range(i - 1, block_start - 1, -1):
            if BOUNDARY_RE.search(lines[k]):
                block_start = k
                break
        block_end = min(len(lines), i + 30)
        for k in range(i + 1, block_end):
            if BOUNDARY_RE.search(lines[k]):
                block_end = k
                break

        after_lines = lines[i:block_end]
        after_text = "\n".join(after_lines)
        if not re.search(
            r"\b(?:addInstruction|addInstructions|addInstructionsWithLabels|replaceInstruction)\s*\(",
            after_text,
        ):
            continue

        for m in PARAM_INVOKE_RE.finditer(after_text):
            regs = [f"p{r}" for r in PARAM_REG_RE.findall(m.group(1))]
            if not regs:
                continue
            hit_offset = after_text[: m.start()].count("\n")
            hit_line_idx = i + hit_offset
            # Ignore multi-line entry hooks placed explicitly at index 0 or synthetic writeStub bridges
            preceding_snippet = "\n".join(lines[max(block_start, hit_line_idx - 10) : hit_line_idx + 1])
            if re.search(
                r"(?:addInstruction|addInstructions|addInstructionsWithLabels)\s*\(\s*0\s*,|\bwriteStub\s*\(",
                preceding_snippet,
            ):
                continue

            guard_window = "\n".join(lines[block_start : min(block_end, hit_line_idx + 10)])
            guarded = bool(CLOBBER_GUARD_RE.search(guard_window))

            findings.append(
                {
                    "file": rel,
                    "app": app,
                    "return_anchor_line": i + 1,
                    "invoke_line": hit_line_idx + 1,
                    "param_reg": regs[0],
                    "param_regs": regs,
                    "invoke": m.group(0).strip(),
                    "guarded": guarded,
                    "severity": "INFO" if guarded else "HIGH",
                }
            )
    return findings


def run_audit(root: Path) -> dict[str, Any]:
    kt_root = root / "patches" / "src" / "main" / "kotlin"
    kt_files = sorted(kt_root.rglob("*.kt"))
    all_findings: list[dict[str, Any]] = []
    for f in kt_files:
        all_findings.extend(audit_kotlin_file(f, root))

    # Deduplicate by (file, invoke_line, invoke)
    seen: set[tuple[str, int, str]] = set()
    deduped: list[dict[str, Any]] = []
    for item in all_findings:
        key = (item["file"], item["invoke_line"], item["invoke"])
        if key not in seen:
            seen.add(key)
            deduped.append(item)

    unguarded = [f for f in deduped if not f["guarded"]]
    guarded = [f for f in deduped if f["guarded"]]
    return {
        "scanned_files": len(kt_files),
        "total_return_param_hooks": len(deduped),
        "unguarded_high_risk": len(unguarded),
        "guarded_safe": len(guarded),
        "findings": deduped,
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Audit return-site p0..pN bytecode hooks across all patches.")
    parser.add_argument("--root", default=".", help="Repository root directory")
    parser.add_argument("--strict", action="store_true", help="Exit non-zero if any unguarded HIGH risk hooks exist")
    parser.add_argument("--json", dest="json_out", default="", help="Optional JSON report output path")
    args = parser.parse_args()

    root = Path(args.root).resolve()
    report = run_audit(root)

    if args.json_out:
        out_path = Path(args.json_out)
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    print(
        f"[RETURN-HOOK AUDIT] Scanned {report['scanned_files']} Kotlin patch files: "
        f"{report['unguarded_high_risk']} unguarded HIGH-risk, {report['guarded_safe']} guarded SAFE."
    )
    for f in report["findings"]:
        tag = "HIGH/UNGUARDED" if not f["guarded"] else "SAFE/GUARDED"
        print(f"  [{tag}] {f['file']}:{f['invoke_line']} (ret L{f['return_anchor_line']}, {f['param_reg']}) -> {f['invoke']}")

    if args.strict and report["unguarded_high_risk"] > 0:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
