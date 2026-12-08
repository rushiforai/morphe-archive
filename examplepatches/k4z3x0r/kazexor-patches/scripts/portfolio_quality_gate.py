#!/usr/bin/env python3
"""
KazeXor Patches — Automated Portfolio Quality, Security, Non-Root & Android 7-18 Gate.

Checks all production source files (shared-ui/, extensions/, patches/src/main/) plus
repo-wide secret hygiene across scripts, workflows, Gradle, and worker configs:
  1. Non-root purity (zero su, Magisk, KernelSU, APatch, Zygisk, Xposed, LSPosed, Runtime.exec).
  2. Zero forbidden permission additions (SYSTEM_ALERT_WINDOW, WRITE_SETTINGS, QUERY_ALL_PACKAGES,
     MANAGE_EXTERNAL_STORAGE) without an overbroad file-level exemption.
  3. Repo-wide secret hygiene (AWS, GitHub classic/fine-grained PATs, AIza, OpenAI/Anthropic, private/PGP keys).
  4. Bundled native .so 16 KB ELF PT_LOAD alignment check (Android 15-18 compliance).
  5. Android 7-18 (API 24-38) compatibility hazards:
     - API 24-25: no unguarded API 26+ constants in shared-ui/aurora.
     - API 31-38: no START_STICKY in FOREGROUND_SERVICE_TYPE_LOCATION services; PendingIntent mutability.
     - API 33-38: registerReceiver export flags (word-bounded, comment-stripped).
     - API 35-38: no LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES without ALWAYS guard.
     - API 37-38: System.load() / MessageQueue / unmodifiable static final hazards; EXTRA_STREAM URI grants.
"""
from __future__ import annotations

import argparse
import json
import pathlib
import re
import struct
import sys
from typing import Any, Dict, List

FORBIDDEN_PROD_PATTERNS = [
    ("ROOT_SU_CMD", re.compile(r'"(?:su -c|/system/bin/su|/system/xbin/su|/vendor/bin/su|/su/bin/su|/data/local/bin/su)"')),
    ("ROOT_PROCESS_BUILDER", re.compile(r'ProcessBuilder\s*\([^)]*"(?:su|sh|logcat)"')),
    ("ROOT_PB_COMMAND", re.compile(r'\.command\s*\([^)]*"(?:su|logcat)"')),
    ("ROOT_RUNTIME_EXEC", re.compile(r'\bRuntime\.getRuntime\(\)\.exec\s*\(')),
    ("ROOT_MAGISK_KERNELSU_XPOSED", re.compile(
        r'\b(?:libmagisk|XposedBridge|de\.robv\.android\.xposed|LSPosed|KernelSU|me\.weishu\.kernelsu|APatch|Zygisk|SuperSU)\b'
    )),
]

FORBIDDEN_PERMS = [
    ("FORBIDDEN_PERM_OVERLAY", "android.permission.SYSTEM_ALERT_WINDOW"),
    ("FORBIDDEN_PERM_WRITE_SETTINGS", "android.permission.WRITE_SETTINGS"),
    ("FORBIDDEN_PERM_QUERY_ALL", "android.permission.QUERY_ALL_PACKAGES"),
    ("FORBIDDEN_PERM_MANAGE_STORAGE", "android.permission.MANAGE_EXTERNAL_STORAGE"),
]

SECRET_PATTERNS = [
    ("SECRET_PRIVATE_KEY", re.compile(r'-----BEGIN (?:RSA |EC |OPENSSH |DSA |ENCRYPTED |PGP )?PRIVATE KEY(?: BLOCK)?-----')),
    ("SECRET_GH_TOKEN", re.compile(r'\b(?:ghp|gho|ghu|ghs|ghr)_[A-Za-z0-9]{36}\b')),
    ("SECRET_GH_PAT", re.compile(r'\bgithub_pat_[A-Za-z0-9_]{22,}\b')),
    ("SECRET_AWS_KEY", re.compile(r'\b(?:AKIA|ASIA)[0-9A-Z]{16}\b')),
    ("SECRET_GOOGLE_API_KEY", re.compile(r'\bAIza[0-9A-Za-z\-_]{35}\b')),
    ("SECRET_OPENAI_ANTHROPIC", re.compile(r'\bsk-(?:proj-|svcacct-|ant-)?[A-Za-z0-9_-]{24,}\b')),
    ("SECRET_WEBHOOK", re.compile(r'https://(?:hooks\.slack\.com/services/|discord(?:app)?\.com/api/webhooks/)[A-Za-z0-9/_-]+')),
]

ANDROID17_HAZARDS = [
    ("A17_MSG_QUEUE_REFLECT", re.compile(r'MessageQueue\.class\.getDeclared(?:Field|Method)\s*\(\s*"mMessages"')),
    ("A17_FINAL_MODIFIERS_REFLECT", re.compile(r'Field\.class\.getDeclaredField\s*\(\s*"(?:modifiers|accessFlags)"\s*\)')),
    ("A17_SYSTEM_LOAD_PATH", re.compile(r'\bSystem\.load\s*\(')),
]

# String-literal-aware comment stripper (preserves URLs like "https://..." inside quotes).
_COMMENT_OR_STRING_RE = re.compile(
    r'"""[\s\S]*?"""'
    r'|"(?:\\.|[^"\\\n])*"'
    r"|'(?:\\.|[^'\\\n])*'"
    r'|/\*[\s\S]*?\*/'
    r'|//[^\n]*'
)

SECRET_SCAN_EXTS = {
    ".java", ".kt", ".kts", ".xml", ".py", ".js", ".ts", ".mjs", ".cjs",
    ".toml", ".yml", ".yaml", ".properties", ".json", ".env", ".pem", ".key", ".sh", ".cmd",
}
SKIP_DIRS = {".git", ".gradle", "build", "node_modules", "__pycache__", ".idea"}


def strip_comments(text: str) -> str:
    """Strips // and /* */ comments while leaving string/char literals untouched."""
    def _repl(m: re.Match[str]) -> str:
        tok = m.group(0)
        if tok.startswith("//"):
            return ""
        if tok.startswith("/*"):
            return "\n" * tok.count("\n")
        return tok
    return _COMMENT_OR_STRING_RE.sub(_repl, text)


def strip_comments_and_strings(text: str) -> str:
    """Strips //, /* */, and quoted string/char literals for pure code AST/regex checks."""
    def _repl(m: re.Match[str]) -> str:
        tok = m.group(0)
        return "\n" * tok.count("\n")
    return _COMMENT_OR_STRING_RE.sub(_repl, text)


def check_elf_16kb(path: pathlib.Path) -> Dict[str, Any]:
    data = path.read_bytes()
    if len(data) < 64 or data[:4] != b"\x7fELF":
        return {"file": str(path), "elf": False, "ok_16kb": False}
    ei_class = data[4]
    if ei_class != 2:
        return {"file": str(path), "elf": True, "bits": 32, "ok_16kb": True}
    e_phoff = struct.unpack_from("<Q", data, 32)[0]
    e_phentsize, e_phnum = struct.unpack_from("<HH", data, 54)
    aligns: List[int] = []
    for i in range(e_phnum):
        off = e_phoff + i * e_phentsize
        if off + 56 > len(data):
            break
        p_type = struct.unpack_from("<I", data, off)[0]
        p_align = struct.unpack_from("<Q", data, off + 48)[0]
        if p_type == 1:
            aligns.append(p_align)
    return {
        "file": str(path),
        "elf": True,
        "bits": 64,
        "load_aligns": aligns,
        "ok_16kb": bool(aligns) and all(a >= 16384 for a in aligns),
    }


def check_forbidden_permissions(
    rel: str, suffix: str, code: str, blockers: List[Dict[str, Any]]
) -> None:
    lines = code.splitlines()
    for name, perm in FORBIDDEN_PERMS:
        if perm not in code:
            continue
        for idx, line in enumerate(lines, start=1):
            if perm not in line:
                continue
            # Line-scoped check: allow only explicit manifest removal lists (e.g., RemovePermissionsPatch)
            # where the surrounding 5-line block explicitly strips/removes rather than adds the permission.
            if suffix == ".kt":
                ctx = "\n".join(lines[max(0, idx - 5):min(len(lines), idx + 5)])
                is_strip_only = (
                    ("REMOVE" in ctx.upper() or "STRIP" in ctx.upper() or "INVASIVE" in ctx.upper())
                    and "createElement" not in ctx
                    and "appendChild" not in ctx
                    and "setAttribute" not in ctx
                    and "uses-permission" not in ctx
                )
                if is_strip_only:
                    continue
            blockers.append({"check": name, "file": rel, "line": idx, "match": perm})


def scan_android_compat_heuristics(
    rel: str, code_no_comments: str, blockers: List[Dict[str, Any]], warnings: List[Dict[str, Any]]
) -> None:
    lines = code_no_comments.splitlines()
    # Blocker A15_CUTOUT_SHORT_EDGES: Android 15-18 (API 35-38) rejects SHORT_EDGES on non-floating windows
    if "LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES" in code_no_comments:
        if "LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS" not in code_no_comments:
            blockers.append({
                "check": "A15_CUTOUT_SHORT_EDGES",
                "file": rel,
                "match": "LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES without API 30+/35+ ALWAYS guard",
            })
    # Blocker A12_FGS_START_STICKY: Android 12-18 crashes if START_STICKY location FGS restarts in background
    if "FOREGROUND_SERVICE_TYPE_LOCATION" in code_no_comments and "START_STICKY" in code_no_comments:
        blockers.append({
            "check": "A12_FGS_START_STICKY",
            "file": rel,
            "match": "START_STICKY in FOREGROUND_SERVICE_TYPE_LOCATION service (use START_NOT_STICKY)",
        })

    file_has_immutable_helper = (
        "FLAG_IMMUTABLE" in code_no_comments and re.search(r'\bflags\s*\(\s*\)', code_no_comments) is not None
    )
    receiver_call_re = re.compile(r'(?<!un)\bregisterReceiver\s*\(')
    receiver_null_re = re.compile(r'\bregisterReceiver\s*\(\s*null\s*,')
    receiver_guard_re = re.compile(
        r'\b(?:RECEIVER_NOT_EXPORTED|RECEIVER_EXPORTED|0x0*[24])\b|Build\.VERSION\.SDK_INT\s*>=\s*33\b'
    )
    pi_mutability_re = re.compile(r'\b(?:FLAG_IMMUTABLE(?:_COMPAT)?|FLAG_MUTABLE|0x0*4000000)\b')

    for idx, line in enumerate(lines, start=1):
        stripped = line.strip()
        if not stripped:
            continue
        # 1. registerReceiver (qualified or bare inside Activity/Service) without export flag nearby
        if receiver_call_re.search(line) and "private " not in line and "public " not in line and "void registerReceiver" not in line:
            if receiver_null_re.search(line):
                continue
            window = "\n".join(lines[max(0, idx - 12):min(len(lines), idx + 12)])
            if not receiver_guard_re.search(window):
                warnings.append({
                    "check": "A13_REGISTER_RECEIVER",
                    "file": rel,
                    "line": idx,
                    "snippet": stripped[:120],
                })
        # 2. PendingIntent.get* without FLAG_IMMUTABLE / FLAG_MUTABLE nearby
        if re.search(r'PendingIntent\.get(?:Activity|Broadcast|Service|ForegroundService)\s*\(', line):
            window = "\n".join(lines[max(0, idx - 8):min(len(lines), idx + 8)])
            if not pi_mutability_re.search(window) and not (file_has_immutable_helper and "flags()" in line):
                warnings.append({
                    "check": "A12_PENDING_INTENT_MUTABILITY",
                    "file": rel,
                    "line": idx,
                    "snippet": stripped[:120],
                })
        # 3. Android 18 EXTRA_STREAM content URI shares missing explicit FLAG_GRANT_READ_URI_PERMISSION
        if "EXTRA_STREAM" in line:
            near = "\n".join(lines[max(0, idx - 3):min(len(lines), idx + 2)])
            if "putExtra" in near or "putParcelableArrayListExtra" in near:
                window = "\n".join(lines[max(0, idx - 4):min(len(lines), idx + 12)])
                if "FLAG_GRANT_READ_URI_PERMISSION" not in window:
                    warnings.append({
                        "check": "A18_IMPLICIT_URI_GRANT",
                        "file": rel,
                        "line": idx,
                        "snippet": stripped[:120],
                    })


def run_gate(root: pathlib.Path) -> Dict[str, Any]:
    blockers: List[Dict[str, Any]] = []
    warnings: List[Dict[str, Any]] = []
    so_reports: List[Dict[str, Any]] = []

    prod_dirs = [
        root / "shared-ui" / "src" / "main",
        root / "extensions",
        root / "patches" / "src" / "main",
    ]
    bare_case_re = re.compile(r'\.(?:toLowerCase|toUpperCase)\s*\(\s*\)')
    scanned_files = 0
    for base in prod_dirs:
        if not base.exists():
            continue
        for p in sorted(base.rglob("*")):
            if not p.is_file():
                continue
            rel = p.relative_to(root).as_posix()
            if "/build/" in f"/{rel}/" or "/src/test/" in f"/{rel}/":
                continue
            if p.suffix == ".so":
                rep = check_elf_16kb(p)
                so_reports.append(rep)
                if not rep["ok_16kb"]:
                    blockers.append({"check": "A15_16KB_ELF", "file": rel, "detail": rep})
                continue
            if p.suffix not in {".java", ".kt", ".xml"}:
                continue
            scanned_files += 1
            raw = p.read_text(encoding="utf-8", errors="replace")
            code = strip_comments(raw) if p.suffix in {".java", ".kt"} else raw

            for name, pat in FORBIDDEN_PROD_PATTERNS:
                m = pat.search(code)
                if m:
                    blockers.append({"check": name, "file": rel, "match": m.group(0)})

            check_forbidden_permissions(rel, p.suffix, code, blockers)

            if p.suffix in {".java", ".kt"}:
                for name, pat in ANDROID17_HAZARDS:
                    m = pat.search(code)
                    if m:
                        blockers.append({"check": name, "file": rel, "match": m.group(0)})
                if p.suffix == ".java":
                    scan_android_compat_heuristics(rel, code, blockers, warnings)
                    code_no_strings = strip_comments_and_strings(raw)
                    if bare_case_re.search(code_no_strings):
                        blockers.append({
                            "check": "I18N_BARE_CASE_FOLD",
                            "file": rel,
                            "match": "Bare .toLowerCase()/.toUpperCase() without Locale.ROOT breaks Turkish I/i",
                        })

    # Repo-wide secret scan (including scripts/, .github/, feedback-worker/, gradle, json, toml, yaml, tests)
    secret_scanned_files = 0
    for p in sorted(root.rglob("*")):
        if not p.is_file():
            continue
        if any(part in SKIP_DIRS for part in p.relative_to(root).parts):
            continue
        if p.suffix.lower() not in SECRET_SCAN_EXTS and p.name != ".env":
            continue
        rel = p.relative_to(root).as_posix()
        if rel == "scripts/portfolio_quality_gate.py":
            continue  # Skip self regex pattern definitions
        secret_scanned_files += 1
        raw = p.read_text(encoding="utf-8", errors="replace")
        for name, pat in SECRET_PATTERNS:
            if pat.search(raw):
                blockers.append({"check": name, "file": rel, "match": "<redacted>"})

    # Aurora shared-ui API 24 purity guard (no direct API 26+/28+ fields/constants outside outlined helper)
    aurora_dir = root / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora"
    if aurora_dir.is_dir():
        for p in sorted(aurora_dir.glob("*.java")):
            rel = p.relative_to(root).as_posix()
            code = strip_comments(p.read_text(encoding="utf-8", errors="replace"))
            for sym, msg in (
                ("SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR", "SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR (use guarded 0x10 for API 24-25)"),
                ("LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES", "LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES (use resolveCutoutMode() + Api28Cutout)"),
            ):
                if sym in code:
                    blockers.append({"check": "A7_AURORA_API_PURITY", "file": rel, "match": msg})

    return {
        "root": str(root),
        "scanned_production_files": scanned_files,
        "secret_scanned_files": secret_scanned_files,
        "bundled_so_checked": len(so_reports),
        "bundled_so_reports": so_reports,
        "blockers_count": len(blockers),
        "warnings_count": len(warnings),
        "blockers": blockers,
        "warnings": warnings,
        "status": "PASS" if not blockers else "FAIL",
    }


def main() -> int:
    ap = argparse.ArgumentParser(description="KazeXor Portfolio Automated Quality & Android 7-18 Gate")
    ap.add_argument("--root", default=".", help="Repository root directory")
    ap.add_argument("--json-out", default="", help="Optional path to write full JSON report")
    ap.add_argument("--strict-warnings", action="store_true", help="Fail if compatibility warnings exist")
    args = ap.parse_args()

    report = run_gate(pathlib.Path(args.root).resolve())
    if args.json_out:
        out_p = pathlib.Path(args.json_out)
        out_p.parent.mkdir(parents=True, exist_ok=True)
        out_p.write_text(json.dumps(report, indent=2), encoding="utf-8")

    print(
        f"[QUALITY GATE] status={report['status']} "
        f"prod_files={report['scanned_production_files']} "
        f"secret_files={report['secret_scanned_files']} "
        f"so_16kb={sum(1 for s in report['bundled_so_reports'] if s['ok_16kb'])}/{report['bundled_so_checked']} "
        f"blockers={report['blockers_count']} warnings={report['warnings_count']}"
    )
    for b in report["blockers"][:25]:
        print(f"  [BLOCKER] {b['check']} | {b['file']} | {b.get('match') or b.get('detail')}")
    for w in report["warnings"][:35]:
        print(f"  [WARN]    {w['check']} | {w['file']}:{w['line']} | {w['snippet']}")

    if report["blockers_count"] > 0:
        return 1
    if args.strict_warnings and report["warnings_count"] > 0:
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
