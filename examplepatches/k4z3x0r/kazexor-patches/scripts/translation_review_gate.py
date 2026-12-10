#!/usr/bin/env python3
"""Validate native translation review records against the current locale files."""
from __future__ import annotations

import argparse
import datetime
import hashlib
import json
import pathlib
import sys
from typing import Any, Dict, List


def inspect(root: pathlib.Path) -> Dict[str, Any]:
    manifest_path = root / "shared-ui" / "l10n" / "manifest.json"
    status_path = root / "docs" / "l10n" / "translation-review-status.json"
    errors: List[str] = []
    if not manifest_path.is_file():
        errors.append(f"Missing locale manifest: {manifest_path}")
        return {"errors": errors, "reviewed": 0, "unreviewed": 0, "locales": []}
    if not status_path.is_file():
        errors.append(f"Missing review status registry: {status_path}")
        return {"errors": errors, "reviewed": 0, "unreviewed": 0, "locales": []}

    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    status = json.loads(status_path.read_text(encoding="utf-8"))
    if status.get("schemaVersion") != 1 or status.get("reviewPolicy") != "catalog-sha256-native-review":
        errors.append("Review status must use schemaVersion 1 and catalog-sha256-native-review")
    locales = manifest.get("locales")
    if not isinstance(locales, list):
        errors.append("Locale manifest 'locales' must be an array")
        locales = []
    records = status.get("locales")
    if not isinstance(records, list):
        errors.append("Review status 'locales' must be an array")
        records = []

    locale_meta = {entry.get("code"): entry for entry in locales if isinstance(entry, dict) and entry.get("code")}
    records_by_code: Dict[str, Dict[str, Any]] = {}
    for record in records:
        if not isinstance(record, dict):
            errors.append("Review status contains a non-object record")
            continue
        code = record.get("code")
        if not isinstance(code, str) or code not in locale_meta:
            errors.append(f"Review record references unknown locale: {code!r}")
        elif code in records_by_code:
            errors.append(f"Duplicate review record: {code}")
        else:
            records_by_code[code] = record

    reviewed: List[str] = []
    unreviewed: List[str] = []
    for code, meta in sorted(locale_meta.items()):
        if (meta.get("distinctLanguage") or code.split("-")[0]) == "en":
            continue
        record = records_by_code.get(code)
        if record is None:
            unreviewed.append(code)
            continue
        if record.get("status") != "reviewed":
            errors.append(f"[{code}] record status must be reviewed")
            continue
        reviewer = record.get("reviewer")
        date_value = record.get("reviewedAt")
        digest = record.get("catalogSha256")
        if not isinstance(reviewer, str) or not reviewer.strip():
            errors.append(f"[{code}] reviewer is required")
        if not isinstance(date_value, str):
            errors.append(f"[{code}] reviewedAt must use YYYY-MM-DD")
        else:
            try:
                datetime.date.fromisoformat(date_value)
            except ValueError:
                errors.append(f"[{code}] reviewedAt must be a valid YYYY-MM-DD date")
        locale_path = root / "shared-ui" / "l10n" / "locales" / f"{code}.json"
        current_digest = hashlib.sha256(locale_path.read_bytes()).hexdigest() if locale_path.is_file() else ""
        if not isinstance(digest, str) or digest != current_digest:
            errors.append(f"[{code}] catalogSha256 is missing or stale")
        elif isinstance(reviewer, str) and reviewer.strip() and isinstance(date_value, str):
            reviewed.append(code)

    return {
        "errors": errors,
        "reviewed": len(reviewed),
        "reviewed_locales": reviewed,
        "unreviewed": len(unreviewed),
        "unreviewed_locales": unreviewed,
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate native translation reviews and catalog hashes")
    parser.add_argument("--root", default=".", help="Repository root")
    parser.add_argument("--require-reviewed", action="store_true", help="Fail if any non-English locale remains unreviewed")
    parser.add_argument("--json", action="store_true", help="Emit machine-readable output")
    args = parser.parse_args()
    report = inspect(pathlib.Path(args.root).resolve())
    failed = bool(report["errors"]) or (args.require_reviewed and report["unreviewed"] > 0)
    if args.json:
        print(json.dumps(report, ensure_ascii=False, indent=2))
    else:
        print(
            f"[translation_review_gate] {'FAIL' if failed else 'PASS'} - "
            f"human_reviewed={report['reviewed']}, human_unreviewed={report['unreviewed']}, "
            f"invalid_records={len(report['errors'])}"
        )
        for error in report["errors"]:
            print(f"ERROR: {error}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
