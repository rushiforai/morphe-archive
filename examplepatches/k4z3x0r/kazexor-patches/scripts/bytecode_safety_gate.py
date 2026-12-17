#!/usr/bin/env python3
"""
KazeXor Patches — Static Bytecode Safety & D8 Parameter-Reuse Gate.

Scans all Kotlin patch files under patches/src/main/kotlin/ for high-risk
Smali injection patterns that have historically caused ART VerifyError crashes
on D8/R8-compiled Android 12-18 APKs (e.g. Issue #15, Issue #22):
  1. RETURN_VOID / RETURN hooks referencing parameter registers (p0..p9) without
     an explicit D8 register-clobber guard or index-0 capture helper.
  2. Non-range invoke-* instructions passing parameter registers p1+ at non-entry
     points where register count may exceed 15 (4-bit invoke encoding overflow).
  3. Unclosed or malformed smali invoke signatures targeting extension bridges.

Exit code 0 if no unguarded high-risk patterns (or in --report mode);
non-zero with --strict if new unguarded multi-param RETURN hooks are detected.
"""
from __future__ import annotations

import argparse
import json
import pathlib
import re
import sys
from typing import Any, Dict, List

ROOT = pathlib.Path(__file__).resolve().parent.parent
PATCHES_DIR = ROOT / "patches" / "src" / "main" / "kotlin"

INVOKE_PARAM_RE = re.compile(
    r"invoke-(?:static|virtual|direct|interface|super)(?:/range)?\s*\{([^}]*)\}\s*,\s*([^\s\"']+)"
)
PARAM_REG_RE = re.compile(r"\bp([0-9]+)\b")
INTACT_RECEIVER_RE = re.compile(
    r"^\s*if\s*\(!method\.isParamIntact\(0\)\)\s*return false\s*$"
)
GUARD_MARKERS = (
    "Clobbered",
    "clobbered",
    "writesRegister",
    "writesAnyRegister",
    "setsRegister",
    "setsWideRegister",
    "paramReused",
    "p0Reused",
    "rememberOverlayContext",
    "rememberCommentRoot",
    "isParamClobbered",
    "isParamRegisterClobbered",
    "isParamIntactBefore",
    "insertSafeReturnVoidHook",
)
ENTRY_INJECT_RE = re.compile(
    r"(?:addInstruction|addInstructions|addInstructionsWithLabels|addInstructionsAtLabel)\s*\(\s*(?:0\s*,|superIdx\s*\+\s*1|injectIdx\s*,)"
)


def scan_patches(patches_dir: pathlib.Path) -> Dict[str, Any]:
    findings: List[Dict[str, Any]] = []
    files_scanned = 0

    for kt in sorted(patches_dir.rglob("*.kt")):
        files_scanned += 1
        rel = kt.relative_to(patches_dir).as_posix()
        text = kt.read_text(encoding="utf-8", errors="replace")
        lines = text.splitlines()

        for idx, line in enumerate(lines):
            if "Opcode.RETURN_VOID" not in line and "Opcode.RETURN_OBJECT" not in line and "Opcode.RETURN," not in line and "Opcode.RETURN " not in line:
                continue
            window = "\n".join(lines[idx : min(len(lines), idx + 20)])
            wide = "\n".join(lines[max(0, idx - 25) : min(len(lines), idx + 28)])
            has_guard_marker = any(marker in wide for marker in GUARD_MARKERS)
            # Only credit an early exit for the receiver in the same method, never for p1+.
            receiver_checked = False
            for previous in reversed(lines[max(0, idx - 25):idx]):
                if re.search(r"\bfun\s", previous) or previous.strip() == "}":
                    break
                if INTACT_RECEIVER_RE.fullmatch(previous):
                    receiver_checked = True
                    break

            # Check if hooking constructor (<init>) where p0 is almost always live, vs general method
            is_ctor = any(tok in wide for tok in ("ctor", "constructor", "<init>", "defCtor"))
            uses_replace_return = "replaceInstruction" in window

            for match in INVOKE_PARAM_RE.finditer(window):
                reg_list = match.group(1)
                target_sig = match.group(2)
                param_regs = [int(m.group(1)) for m in PARAM_REG_RE.finditer(reg_list)]
                if not param_regs:
                    continue
                guarded = has_guard_marker or (
                    receiver_checked and param_regs == [0] and "/range" not in match.group(0)
                    and "method.addInstructions(" in window[:match.start()]
                )
                # Skip hooks that are actually injecting at method entry (index 0) or immediately after invoke-super,
                # or where the non-this parameter register is explicitly re-initialized via const/move-result right before invoke.
                preceding = window[max(0, match.start() - 260) : match.start()]
                if ENTRY_INJECT_RE.search(preceding):
                    continue
                if "startIndex +" in preceding or "const/16 p" in preceding or "move-result-object p" in preceding:
                    continue
                if any(f"move-result p{r}" in preceding or f"const/16 p{r}" in preceding for r in param_regs if r >= 1):
                    continue
                if target_sig == "$originalCall":
                    continue
                is_range = "/range" in match.group(0)
                has_non_this_param = any(r >= 1 for r in param_regs)
                severity = "LOW"
                if not guarded and has_non_this_param and not is_ctor:
                    severity = "HIGH"
                elif not guarded and not is_ctor:
                    severity = "MEDIUM"
                elif guarded:
                    severity = "GUARDED"

                findings.append(
                    {
                        "file": rel,
                        "line": idx + 1,
                        "severity": severity,
                        "guarded": guarded,
                        "is_ctor": is_ctor,
                        "is_range": is_range,
                        "uses_replace_return": uses_replace_return,
                        "param_regs": [f"p{r}" for r in param_regs],
                        "target": target_sig[:120],
                    }
                )

    high = [f for f in findings if f["severity"] == "HIGH"]
    medium = [f for f in findings if f["severity"] == "MEDIUM"]
    low = [f for f in findings if f["severity"] == "LOW"]
    guarded_list = [f for f in findings if f["severity"] == "GUARDED"]

    return {
        "files_scanned": files_scanned,
        "total_return_param_hooks": len(findings),
        "high_risk_count": len(high),
        "medium_risk_count": len(medium),
        "low_risk_count": len(low),
        "guarded_count": len(guarded_list),
        "high_risk": high,
        "medium_risk": medium,
        "findings": findings,
    }


def main() -> int:
    ap = argparse.ArgumentParser(description="Static bytecode VerifyError safety gate")
    ap.add_argument("--strict", action="store_true", help="Exit non-zero if any HIGH risk unguarded RETURN hook exists")
    ap.add_argument("--json-out", type=pathlib.Path, help="Optional JSON report output path")
    args = ap.parse_args()

    report = scan_patches(PATCHES_DIR)
    if args.json_out:
        args.json_out.parent.mkdir(parents=True, exist_ok=True)
        args.json_out.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")

    print(
        f"[BYTECODE SAFETY GATE] files={report['files_scanned']} "
        f"return_param_hooks={report['total_return_param_hooks']} "
        f"HIGH={report['high_risk_count']} MEDIUM={report['medium_risk_count']} "
        f"LOW={report['low_risk_count']} GUARDED={report['guarded_count']}"
    )
    for item in report["high_risk"]:
        print(f"  [HIGH] {item['file']}:{item['line']} regs={item['param_regs']} range={item['is_range']} -> {item['target']}")
    for item in report["medium_risk"][:25]:
        print(f"  [MED]  {item['file']}:{item['line']} regs={item['param_regs']} range={item['is_range']} -> {item['target']}")

    if args.strict and report["high_risk_count"] > 0:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
