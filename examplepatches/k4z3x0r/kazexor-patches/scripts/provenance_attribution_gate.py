#!/usr/bin/env python3
"""Permanent Automated Provenance, Attribution & License Compliance Gate.

Validates:
1. Machine-readable provenance registry (`docs/provenance-registry.json`) covers 100% of
   active distributable applications in `patches-list.json`, with valid evidence-backed
   classifications (`VERIFIED_ORIGINAL`, `VERIFIED_UPSTREAM_DERIVED`, `VERIFIED_INDEPENDENT`)
   and zero `UNVERIFIED` or `LICENSE_CONFLICT` components in distributable bundles.
2. Every `VERIFIED_UPSTREAM_DERIVED` file listed in the registry preserves its upstream
   attribution and carries `Modified by https://github.com/k4z3x0r/kazexor-patches` (GPL-3.0 §5(a)).
   MIT-derived files (`QWEA0/Liquid-Glass-Android`) preserve `Copyright (c) 2025-2026 pandadog`
   and MIT permission notices verbatim.
3. Zero improperly imposed KazeXor-specific GPL-3.0 Section 7(b) or 7(c) notices in any
   source file, `NOTICE`, `README.md`, `THIRD_PARTY_NOTICES.md`, or `docs/REDISTRIBUTION.md`.
4. Morphe's valid GPL-3.0 §7(c) Project Name Restriction is preserved verbatim in `NOTICE`.
5. Zero unsupported `100% clean-room` or `modified_by = 0` claims in core governance docs
   or upstream-derived source files.
6. Zero `DEFERRED_REGISTRATION` / `"Experimental registration only."` no-op stub patches
   in `patches-list.json`.
7. Zero unresolved placeholder tokens (`<20xx-xx-xx>`, `VERIFIED_UPSTREAM_SOURCE`,
   `VERIFIED_ACTUAL_MODIFICATION`) or duplicate `Modified by` lines.
"""

from __future__ import annotations

import argparse
from repo_paths import ROOT, exclusions, filtered
import json
import re
import sys
from pathlib import Path
from typing import Any

MORPHE_MODIFIED_BY = "Modified by https://github.com/k4z3x0r/kazexor-patches"
KAZEXOR_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches"
COPYRIGHT_RE = re.compile(r"Copyright\s*(?:\(c\)|©)", re.IGNORECASE)

ALLOWED_DISTRIBUTABLE_CLASSES = {
    "VERIFIED_ORIGINAL",
    "VERIFIED_UPSTREAM_DERIVED",
    "VERIFIED_INDEPENDENT",
}

ALL_VALID_CLASSES = ALLOWED_DISTRIBUTABLE_CLASSES | {
    "REDUNDANT",
    "UNVERIFIED",
    "LICENSE_CONFLICT",
}

GPL3_COMPATIBLE_LICENSES = {
    "GPL-3.0",
    "GPL-3.0-only",
    "GPL-3.0-or-later",
    "LGPL-3.0",
    "LGPL-3.0-only",
    "LGPL-3.0-or-later",
    "MIT",
    "Apache-2.0",
    "BSD-2-Clause",
    "BSD-3-Clause",
    "ISC",
    "CC0-1.0",
    "Unicode-3.0",
}

REQUIRED_MORPHE_NOTICE_CLAUSES = (
    "Morphe NOTICE",
    "7c. Project Name Restriction",
    'This license does not grant permission to use the name "Morphe"',
)

FORBIDDEN_KAZEXOR_SEC7_PATTERNS = (
    re.compile(r"KazeXor NOTICE\s*\(GNU GPL-3\.0 Section 7", re.IGNORECASE),
    re.compile(r"7b\.\s*Mandatory Attribution\s*&\s*Legal Notice Preservation", re.IGNORECASE),
    re.compile(r"7c\.\s*KazeXor Name\s*&\s*Branding Restriction", re.IGNORECASE),
    re.compile(r"Subject to GPL-3\.0 Section 7\(b\)\s*&\s*7\(c\)", re.IGNORECASE),
    re.compile(r"GPL-3\.0\s*\+\s*§7\(b\)\(c\)", re.IGNORECASE),
    re.compile(r"GPL--3\.0_%2B_%C2%A77\(b\)\(c\)", re.IGNORECASE),
)

UNSUPPORTED_CLEANROOM_PATTERNS = (
    re.compile(r"\b100%\s+(?:original\s+)?clean[\s-]room\b", re.IGNORECASE),
    re.compile(r"\bmodified_by\s*=\s*0\b", re.IGNORECASE),
    re.compile(r"\bbuilt\s+clean[\s-]room\s+for\s+Morphe\b", re.IGNORECASE),
)

DERIVATION_RE = re.compile(
    r"(derived from|portions derived from|ported and adapted|ported from|adapted from|"
    r"forked from|gpl-3\.0\s*(?:credits|upstream credit|source|derived|adapted)|"
    r"upstream credit|upstream source|source:\s*https?://)",
    re.IGNORECASE,
)

PLACEHOLDER_RE = re.compile(
    r"<20\d\d-\d\d-\d\d>|VERIFIED_UPSTREAM_SOURCE|VERIFIED_ACTUAL_MODIFICATION"
)

GOVERNANCE_DOCS = (
    "README.md",
    "NOTICE",
    "THIRD_PARTY_NOTICES.md",
    "AGENTS.md",
    "docs/REDISTRIBUTION.md",
    "docs/UPSTREAM.md",
    "docs/PROVENANCE_AUDIT.md",
    "docs/LICENSE_COMPLIANCE.md",
    "docs/REMEDIATION_REPORT.md",
    "docs/PATCH_INVENTORY.md",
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


PATCH_CLASSES = {"ORIGINAL", "UPSTREAM_SUBSTANTIALLY_MODIFIED", "UPSTREAM_PERMITTED"}
PINNED_SOURCE = re.compile(r"https://github\.com/[\w.-]+/[\w.-]+/(?:blob/[a-f0-9]{40}/[^\s]+|tree/[a-f0-9]{40})")


def check_patch_records(root: Path, records: list, patches: list, errors: list[str]) -> int:
    """Check identity and source anchors even on shallow CI checkouts."""
    catalog = [(pkg.get("packageName"), p.get("name")) for p in patches
               for pkg in p.get("compatiblePackages") or []]
    expected = set(catalog)
    if not expected or len(expected) != len(catalog):
        errors.append("Empty or duplicate catalog identities")
    seen: set[tuple] = set()
    sources: dict[str, list[str]] = {}
    if not isinstance(records, list):
        errors.append("Missing per-patch provenance records")
        return 0
    for row in records:
        if not isinstance(row, dict):
            errors.append("Invalid patch provenance record")
            continue
        key = row.get("packageName"), row.get("name")
        if key not in expected or key in seen:
            errors.append(f"Unknown or duplicate patch provenance: {key}")
        seen.add(key)
        cls = row.get("classification")
        if cls not in PATCH_CLASSES:
            errors.append(f"Unresolved patch classification: {key}")
        links = row.get("upstream", [])
        if not isinstance(links, list) or any(not isinstance(u, str) or not PINNED_SOURCE.fullmatch(u) for u in links):
            errors.append(f"Invalid upstream reference: {key}")
        elif cls == "ORIGINAL" and links:
            errors.append(f"Original record has upstream implementation: {key}")
        elif cls != "ORIGINAL" and not links:
            errors.append(f"Missing upstream reference: {key}")
        elif cls == "UPSTREAM_SUBSTANTIALLY_MODIFIED" and (
            not any("/blob/" in link for link in links) or not str(row.get("modification") or "").strip()
        ):
            errors.append(f"Missing file comparison or modification: {key}")
        elif cls == "UPSTREAM_PERMITTED" and not str(row.get("permission") or "").strip():
            errors.append(f"Missing permission basis: {key}")
        implementation = row.get("implementation")
        if not isinstance(implementation, list) or not implementation:
            errors.append(f"Missing implementation: {key}")
            implementation = []
        for index, site in enumerate([row.get("declaration"), *implementation]):
            if not isinstance(site, dict):
                errors.append(f"Missing evidence: {key}")
                continue
            path, line, anchor = site.get("path"), site.get("line"), site.get("anchor")
            if (not isinstance(path, str) or not path.startswith(("patches/src/main/", "extensions/"))
                    or not (root / path).resolve().is_relative_to(root.resolve())
                    or not (root / path).is_file() or not isinstance(line, int) or line < 1
                    or not isinstance(anchor, str) or not anchor.strip()
                    or not re.fullmatch(r"[a-f0-9]{40}", str(site.get("commit")))
                    or not isinstance(site.get("originalLine"), int) or site["originalLine"] < 1):
                errors.append(f"Invalid source evidence: {key}")
                continue
            if path not in sources:
                sources[path] = (root / path).read_text(encoding="utf-8").splitlines()
            lines = sources[path]
            if line > len(lines) or lines[line - 1].strip() != anchor:
                errors.append(f"Stale source evidence: {path}:{line}")
            if index == 0 and f'"{key[1]}"' not in anchor:
                errors.append(f"Declaration does not name patch: {key}")
    for key in expected - seen:
        errors.append(f"Missing patch provenance: {key}")
    return len(expected & seen)


def audit_repository(root: Path, *, review_only: bool = False, excluded=frozenset()) -> dict[str, Any]:
    errors: list[str] = []
    warnings: list[str] = []

    total_sources = 0
    derived_with_modified_by = 0
    missing_modified_by: list[str] = []
    duplicate_modified_by: list[str] = []
    missing_license_header: list[str] = []
    improper_sec7_hits: list[str] = []
    placeholder_hits: list[str] = []

    # 1. Load and validate machine-readable provenance registry
    registry_path = root / "docs" / "provenance-registry.json"
    release_holds: list[str] = []
    reg = {}
    registry_apps: dict[str, Any] = {}
    registry_derived_files: dict[str, dict[str, Any]] = {}
    if not registry_path.is_file():
        errors.append("Missing machine-readable provenance registry: docs/provenance-registry.json")
    else:
        try:
            reg = json.loads(registry_path.read_text(encoding="utf-8"))
        except Exception as exc:
            errors.append(f"Invalid JSON in docs/provenance-registry.json: {exc}")
            reg = {}
        for app_entry in reg.get("applications", []):
            pkg = app_entry.get("packageName")
            if pkg in excluded:
                continue
            cls = app_entry.get("classification")
            lic = app_entry.get("license")
            if pkg:
                registry_apps[pkg] = app_entry
            if (review_only and cls == "UNVERIFIED" and pkg == "com.locket.Locket"
                    and app_entry.get("historicalAttribution", {}).get("repository")
                    == "https://github.com/toidicakhia/morphe-app-patches"):
                release_holds.append(pkg)
            elif cls not in ALLOWED_DISTRIBUTABLE_CLASSES:
                errors.append(
                    f"Non-distributable or invalid classification '{cls}' for active app {pkg} in provenance-registry.json"
                )
            if lic not in GPL3_COMPATIBLE_LICENSES:
                errors.append(
                    f"Incompatible or unknown license '{lic}' for app {pkg} in provenance-registry.json"
                )
        for f_entry in reg.get("upstreamDerivedFiles", []):
            fpath = f_entry.get("path")
            cls = f_entry.get("classification")
            lic = f_entry.get("license")
            if not isinstance(fpath, str) or not fpath.strip():
                errors.append("Missing derived file path in provenance registry")
                continue
            if fpath in registry_derived_files:
                errors.append(f"Duplicate derived file in provenance registry: {fpath}")
                continue
            registry_derived_files[fpath] = f_entry
            if cls not in ALLOWED_DISTRIBUTABLE_CLASSES:
                errors.append(f"Invalid classification '{cls}' for derived file {fpath}")
            if lic not in GPL3_COMPATIBLE_LICENSES:
                errors.append(f"Incompatible license '{lic}' for derived file {fpath}")
            if not f_entry.get("upstreamRepos"):
                errors.append(f"Missing upstreamRepos for derived file {fpath}")

        declared_count = reg.get("summary", {}).get("upstreamDerivedSourceFiles")
        if declared_count is not None and declared_count != len(registry_derived_files):
            errors.append(f"upstreamDerivedSourceFiles={declared_count}, "
                          f"found {len(registry_derived_files)} distinct paths")

    # 2. Scan all production source files
    source_roots = [
        root / "patches" / "src" / "main",
        root / "extensions",
        root / "shared-ui" / "src" / "main",
        root / "native",
    ]

    for sroot in source_roots:
        if not sroot.exists():
            continue
        for p in sorted(sroot.rglob("*")):
            if not p.is_file() or p.suffix not in {".kt", ".java", ".c", ".h"}:
                continue
            rel = p.relative_to(root).as_posix()
            if "/src/test/" in rel or "/build/" in rel:
                continue
            total_sources += 1
            text = p.read_text(encoding="utf-8", errors="replace")

            if PLACEHOLDER_RE.search(text):
                placeholder_hits.append(rel)

            for pat in FORBIDDEN_KAZEXOR_SEC7_PATTERNS:
                if pat.search(text):
                    improper_sec7_hits.append(rel)
                    break

            mod_count = text.count(MORPHE_MODIFIED_BY)
            if mod_count > 1:
                duplicate_modified_by.append(f"{rel} (count={mod_count})")

            header_block = "\n".join(text.splitlines()[:45])
            has_valid_header = (
                (COPYRIGHT_RE.search(header_block) is not None or "SPDX-License-Identifier:" in header_block)
                and (KAZEXOR_REPO_URL in header_block or "Portions derived from" in header_block or "Derived from" in header_block)
            )
            if not has_valid_header:
                missing_license_header.append(rel)

            if mod_count == 1:
                derived_with_modified_by += 1
                if rel not in registry_derived_files:
                    errors.append(f"Source with Modified by is not registered: {rel}")
            else:
                pre_comments = extract_pre_package_comments(text.splitlines())
                joined_pre = "\n".join(pre_comments)
                if DERIVATION_RE.search(joined_pre):
                    missing_modified_by.append(rel)

    # 3. Verify every registered upstream-derived file still exists and keeps its required attribution
    for rel, meta in sorted(registry_derived_files.items()):
        fp = root / rel
        if not fp.is_file():
            errors.append(f"Registered upstream-derived file not found on disk: {rel}")
            continue
        head = "\n".join(fp.read_text(encoding="utf-8", errors="replace").splitlines()[:45])
        if MORPHE_MODIFIED_BY not in head:
            errors.append(f"Registered upstream-derived file stripped of Modified by line: {rel}")
        for repo in meta.get("upstreamRepos", []):
            if repo not in head:
                errors.append(f"Missing registered upstream {repo} in header of {rel}")
        if meta.get("license") == "MIT":
            req_notice = meta.get("requiredCopyright", "Copyright (c) 2025-2026 pandadog")
            if req_notice not in head:
                errors.append(f"MIT-derived file missing required copyright '{req_notice}': {rel}")
        for pat in UNSUPPORTED_CLEANROOM_PATTERNS:
            if pat.search(head):
                errors.append(f"Upstream-derived file contains unsupported clean-room claim: {rel}")
                break

    for rel in missing_modified_by:
        errors.append(f"Missing exact Morphe attribution line ({MORPHE_MODIFIED_BY}): {rel}")
    for hit in duplicate_modified_by:
        errors.append(f"Duplicate Morphe attribution line: {hit}")
    for rel in missing_license_header:
        errors.append(f"Missing SPDX/Copyright attribution header in source file: {rel}")
    for rel in improper_sec7_hits:
        errors.append(f"Improperly imposed KazeXor GPL-3.0 Section 7(b)/(c) notice in source: {rel}")
    for rel in placeholder_hits:
        errors.append(f"Unresolved attribution placeholder token in source: {rel}")

    # 4. Validate governance docs: no KazeXor §7(b)/(c), no unsupported clean-room claims, Morphe §7(c) intact
    for doc_rel in GOVERNANCE_DOCS:
        doc_path = root / doc_rel
        if not doc_path.is_file() or doc_path.stat().st_size == 0:
            errors.append(f"Missing or empty required governance/audit document: {doc_rel}")
            continue
        doc_text = doc_path.read_text(encoding="utf-8", errors="replace")
        if PLACEHOLDER_RE.search(doc_text):
            errors.append(f"Unresolved placeholder token in {doc_rel}")
        if doc_rel == "NOTICE":
            for clause in REQUIRED_MORPHE_NOTICE_CLAUSES:
                if clause not in doc_text:
                    errors.append(f"NOTICE missing required Morphe §7(c) clause: {clause}")
        if doc_rel in {"NOTICE", "README.md", "THIRD_PARTY_NOTICES.md", "docs/REDISTRIBUTION.md"}:
            for pat in FORBIDDEN_KAZEXOR_SEC7_PATTERNS:
                if pat.search(doc_text):
                    errors.append(f"Improper KazeXor GPL-3.0 §7(b)/(c) clause in {doc_rel}: {pat.pattern}")
        if doc_rel in {"NOTICE", "README.md", "THIRD_PARTY_NOTICES.md", "docs/UPSTREAM.md"}:
            for pat in UNSUPPORTED_CLEANROOM_PATTERNS:
                if pat.search(doc_text):
                    errors.append(f"Unsupported clean-room claim in {doc_rel}: {pat.pattern}")

    # 5. Cross-check patches-list.json against registry & forbid no-op deferred registrations
    plist_path = root / "patches-list.json"
    classified_count = 0
    live_patch_count = 0
    if plist_path.is_file():
        data = json.loads(plist_path.read_text(encoding="utf-8"))
        patches = filtered(data.get("patches") or [], excluded)
        live_patch_count = len(patches)
        records = reg.get("patches")
        if excluded and isinstance(records, list):
            records = [r for r in records if not isinstance(r, dict) or r.get('packageName') not in excluded]
        classified_count = check_patch_records(root, records, patches, errors)
        seen_pkgs: set[str] = set()
        noop_stubs: list[str] = []
        for patch in patches:
            desc = patch.get("description") or ""
            if "Experimental registration only." in desc:
                noop_stubs.append(patch.get("name", "<unnamed>"))
            for compat in patch.get("compatiblePackages") or []:
                if isinstance(compat, dict) and compat.get("packageName"):
                    seen_pkgs.add(compat["packageName"])
        if noop_stubs:
            errors.append(
                f"Found {len(noop_stubs)} no-op deferred stub patches in patches-list.json (sample: {noop_stubs[:5]})"
            )
        if registry_apps:
            unclassified = sorted(seen_pkgs - set(registry_apps.keys()))
            if unclassified:
                errors.append(
                    f"Unclassified distributable app(s) in patches-list.json missing from provenance-registry.json: {unclassified}"
                )
    else:
        warnings.append("patches-list.json not found; skipped patch catalog compliance checks")

    return {
        "status": "PASS" if not errors else "FAIL",
        "total_main_sources": total_sources,
        "attributed_modified_sources": derived_with_modified_by,
        "release_holds": release_holds,
        "registered_apps": len(registry_apps),
        "registered_derived_files": len(registry_derived_files),
        "live_patches_checked": live_patch_count,
        "patch_records": classified_count,
        "errors": errors,
        "warnings": warnings,
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Validate KazeXor provenance registry, upstream attributions, and GPL-3.0 compliance."
    )
    parser.add_argument("--root", type=Path, default=ROOT, help="Repository root directory")
    parser.add_argument("--strict", action="store_true", help="Fail on warnings as well as errors")
    parser.add_argument("--json", action="store_true", help="Output machine-readable JSON")
    parser.add_argument("--review-only", action="store_true",
                        help="Check the working tree while reporting the documented Locket distribution hold")
    parser.add_argument("--exclude-packages", type=exclusions, default=set())
    args = parser.parse_args(argv)

    result = audit_repository(args.root.resolve(), review_only=args.review_only, excluded=args.exclude_packages)
    result["excludedPackages"] = sorted(args.exclude_packages)
    if args.json:
        print(json.dumps(result, indent=2, ensure_ascii=False))
    else:
        print(
            f"[PROVENANCE GATE] status={result['status']} "
            f"sources={result['total_main_sources']} "
            f"modified_by={result['attributed_modified_sources']} "
            f"apps={result['registered_apps']} "
            f"patches={result['live_patches_checked']} "
            f"records={result['patch_records']} "
            f"errors={len(result['errors'])} warnings={len(result['warnings'])}"
        )
        for pkg in result["release_holds"]:
            print(f"  RELEASE BLOCKED: {pkg} remains UNVERIFIED")
        for w in result["warnings"]:
            print(f"  WARN: {w}")
        for e in result["errors"][:50]:
            print(f"  ERROR: {e}")

    if result["errors"] or (args.strict and result["warnings"]):
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
