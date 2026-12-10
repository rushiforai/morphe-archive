#!/usr/bin/env python3
"""Provenance, Morphe file-level attribution, and policy-exclusion CI gate.

Validates:
1. Every genuinely modified upstream-derived main Kotlin/Java source file retains its
   upstream attribution and carries the exact Morphe line:
       Modified by https://github.com/k4z3x0r/kazexor-patches
2. Zero duplicate `Modified by` lines in any source file.
3. Zero unresolved placeholder tokens (`<20xx-xx-xx>`, `VERIFIED_UPSTREAM_SOURCE`,
   `VERIFIED_ACTUAL_MODIFICATION`) in source files or core governance docs.
4. Verbatim unmodified framework templates (e.g. `PatchListGenerator.kt`) do NOT
   carry a false `Modified by` claim.
5. None of the permanently removed Section 19 policy-violating patches reappear in
   `patches-list.json`.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from typing import Any

MORPHE_MODIFIED_BY = "Modified by https://github.com/k4z3x0r/kazexor-patches"
KAZEXOR_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches"
COPYRIGHT_RE = re.compile(r"Copyright\s*(?:\(c\)|©)", re.IGNORECASE)

REQUIRED_NOTICE_CLAUSES = (
    "KazeXor NOTICE",
    "7b. Mandatory Attribution & Legal Notice Preservation",
    "7c. KazeXor Name & Branding Restriction",
    KAZEXOR_REPO_URL,
)

# Upstream derivation markers in file-level headers (before `package `).
DERIVATION_RE = re.compile(
    r"(derived from|portions derived from|ported and adapted|ported from|adapted from|"
    r"forked from|gpl-3\.0\s*(?:credits|upstream credit|source|derived|adapted)|"
    r"upstream credit|upstream source|source:\s*https?://)",
    re.IGNORECASE,
)

# Clean-room inspiration comments that explicitly state independent clean-room origin.
CLEAN_ROOM_INSPIRED_RE = re.compile(
    r"clean-room\s+(?:dynamic\s+fingerprint\s+patch|implementation|architecture)\s+inspired\s+by",
    re.IGNORECASE,
)

PLACEHOLDER_RE = re.compile(
    r"<20\d\d-\d\d-\d\d>|VERIFIED_UPSTREAM_SOURCE|VERIFIED_ACTUAL_MODIFICATION"
)

VERBATIM_UNMODIFIED_FILES = {
    "patches/src/main/kotlin/util/PatchListGenerator.kt",
}

FORBIDDEN_POLICY_PATCHES: dict[str, set[str]] = {
    "com.instagram.barcelona": {
        "Disable screenshot detection",
    },
    "com.instagram.android": {
        "Save deleted and unsent DM messages",
    },
    "com.netflix.mediaclient": {
        "Bypass SSL pinning",
        "Allow UI screenshots",
    },
    "com.facebook.orca": {
        "Keep unsent messages",
        "Message log",
        "Export message log (TXT & JSON)",
    },
    "com.zing.zalo": {
        "Bypass conversation protection",
        "Keep disappearing messages",
        "Keep recalled messages",
        "Chat reaction picker",
    },
    "com.locket.Locket": {
        "Unlock Gold",
        "Locket Gold ring & badge",
        "Upload videos from camera roll",
        "Bypass SSL pinning",
        "Bypass remaining reCAPTCHA gates",
        "Anti-unsend (keep retracted messages)",
        "Keep deleted Lockets",
        "Screenshot & recording privacy",
    },
    "com.google.android.apps.photos": {
        "Spoof features",
        "Spoof Google Photos features",
    },
}

REQUIRED_DOCS = (
    "README.md",
    "NOTICE",
    "THIRD_PARTY_NOTICES.md",
    "AGENTS.md",
    "docs/PROVENANCE.md",
    "docs/UPSTREAM.md",
)


def extract_pre_package_comments(lines: list[str]) -> list[str]:
    pkg_idx = None
    for i, ln in enumerate(lines[:80]):
        if ln.lstrip().startswith("package "):
            pkg_idx = i
            break
    if pkg_idx is None:
        return []
    out: list[str] = []
    for ln in lines[:pkg_idx]:
        s = ln.strip()
        if s.startswith("//") or s.startswith("/*") or s.startswith("*") or s.endswith("*/"):
            out.append(ln)
    return out


def audit_repository(root: Path) -> dict[str, Any]:
    errors: list[str] = []
    warnings: list[str] = []

    total_sources = 0
    derived_with_modified_by = 0
    missing_modified_by: list[str] = []
    duplicate_modified_by: list[str] = []
    false_verbatim_modified_by: list[str] = []
    missing_copyright_header: list[str] = []
    placeholder_hits: list[str] = []

    source_roots = [
        root / "patches" / "src" / "main",
        root / "extensions",
        root / "shared-ui" / "src" / "main",
    ]

    for sroot in source_roots:
        if not sroot.exists():
            continue
        for p in sorted(sroot.rglob("*")):
            if not p.is_file() or p.suffix not in {".kt", ".java"}:
                continue
            rel = p.relative_to(root).as_posix()
            if "/src/test/" in rel or "/build/" in rel:
                continue
            total_sources += 1
            text = p.read_text(encoding="utf-8", errors="replace")

            if PLACEHOLDER_RE.search(text):
                placeholder_hits.append(rel)

            mod_count = text.count(MORPHE_MODIFIED_BY)
            if mod_count > 1:
                duplicate_modified_by.append(f"{rel} (count={mod_count})")

            if rel in VERBATIM_UNMODIFIED_FILES:
                if mod_count > 0:
                    false_verbatim_modified_by.append(rel)
                continue

            header_block = "\n".join(text.splitlines()[:40])
            if not COPYRIGHT_RE.search(header_block) or KAZEXOR_REPO_URL not in header_block:
                missing_copyright_header.append(rel)

            if mod_count == 1:
                derived_with_modified_by += 1
                continue

            pre_comments = extract_pre_package_comments(text.splitlines())
            joined_pre = "\n".join(pre_comments)
            if DERIVATION_RE.search(joined_pre) and not CLEAN_ROOM_INSPIRED_RE.search(joined_pre):
                missing_modified_by.append(rel)

    for rel in missing_modified_by:
        errors.append(f"Missing exact Morphe attribution line ({MORPHE_MODIFIED_BY}): {rel}")
    for hit in duplicate_modified_by:
        errors.append(f"Duplicate Morphe attribution line: {hit}")
    for rel in false_verbatim_modified_by:
        errors.append(f"Verbatim unmodified upstream template must not carry Modified by: {rel}")
    for rel in missing_copyright_header:
        errors.append(
            f"Missing Copyright & {KAZEXOR_REPO_URL} attribution header in source file: {rel}"
        )
    for rel in placeholder_hits:
        errors.append(f"Unresolved attribution placeholder token in source: {rel}")

    # Check core governance docs exist & contain zero placeholders
    for doc_rel in REQUIRED_DOCS:
        doc_path = root / doc_rel
        if not doc_path.is_file() or doc_path.stat().st_size == 0:
            errors.append(f"Missing or empty required governance/attribution document: {doc_rel}")
            continue
        doc_text = doc_path.read_text(encoding="utf-8", errors="replace")
        if PLACEHOLDER_RE.search(doc_text):
            errors.append(f"Unresolved placeholder token in {doc_rel}")
        if doc_rel == "NOTICE":
            for clause in REQUIRED_NOTICE_CLAUSES:
                if clause not in doc_text:
                    errors.append(f"NOTICE missing required GPL-3.0 §7(b)/(c) clause: {clause}")

    # Check patches-list.json for forbidden Section 19 policy patches
    plist_path = root / "patches-list.json"
    forbidden_found: list[str] = []
    live_patch_count = 0
    if plist_path.is_file():
        data = json.loads(plist_path.read_text(encoding="utf-8"))
        patches = data.get("patches") or []
        live_patch_count = len(patches)
        for patch in patches:
            pname = (patch.get("name") or "").strip()
            for cp in patch.get("compatiblePackages") or []:
                pkg = (cp.get("packageName") or "").strip()
                if pname in FORBIDDEN_POLICY_PATCHES.get(pkg, set()):
                    forbidden_found.append(f"{pkg} :: {pname}")
    else:
        warnings.append("patches-list.json not found; skipped policy patch check")

    for hit in forbidden_found:
        errors.append(f"Forbidden Section 19 policy patch present in patches-list.json: {hit}")

    return {
        "status": "PASS" if not errors else "FAIL",
        "total_main_sources": total_sources,
        "attributed_modified_sources": derived_with_modified_by,
        "live_patches_checked": live_patch_count,
        "errors": errors,
        "warnings": warnings,
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Validate KazeXor provenance, Morphe Modified-by attribution, and policy exclusions.")
    parser.add_argument("--root", type=Path, default=Path("."), help="Repository root directory")
    parser.add_argument("--strict", action="store_true", help="Fail on warnings as well as errors")
    parser.add_argument("--json", action="store_true", help="Output machine-readable JSON")
    args = parser.parse_args(argv)

    result = audit_repository(args.root.resolve())
    if args.json:
        print(json.dumps(result, indent=2, ensure_ascii=False))
    else:
        print(
            f"[PROVENANCE GATE] status={result['status']} "
            f"sources={result['total_main_sources']} "
            f"modified_by={result['attributed_modified_sources']} "
            f"patches={result['live_patches_checked']} "
            f"errors={len(result['errors'])} warnings={len(result['warnings'])}"
        )
        for w in result["warnings"]:
            print(f"  WARN: {w}")
        for e in result["errors"][:50]:
            print(f"  ERROR: {e}")

    if result["errors"] or (args.strict and result["warnings"]):
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
