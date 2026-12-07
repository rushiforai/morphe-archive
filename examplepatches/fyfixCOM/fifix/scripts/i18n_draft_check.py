#!/usr/bin/env python3
"""Structural QA for the five complete localization review drafts.

This does not judge translation fluency or activate the drafts. Run from any cwd:
    python3 scripts/i18n_draft_check.py
"""
from __future__ import annotations

import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "scripts"))
import i18n_review as review  # noqa: E402

DRAFTS = ("ar", "ms", "fil", "bn", "he")


def no_duplicate_keys(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError(f"duplicate JSON key: {key!r}")
        result[key] = value
    return result


def values(value):
    return value.values() if isinstance(value, dict) else (value,)


def check(code: str) -> list[str]:
    path = ROOT / "work" / "i18n" / f"{code}-review.json"
    errors: list[str] = []
    try:
        data = json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=no_duplicate_keys)
    except (OSError, json.JSONDecodeError, ValueError) as exc:
        return [f"{code}: cannot read clean JSON: {exc}"]

    keys = list(data)
    if keys != review.KEYS:
        first = next((i for i, (got, want) in enumerate(zip(keys, review.KEYS)) if got != want), None)
        if first is None:
            first = min(len(keys), len(review.KEYS))
        errors.append(f"{code}: key set/order mismatch at index {first}; got {len(keys)}, expected {len(review.KEYS)}")

    for index, key in enumerate(review.KEYS):
        if key not in data:
            continue
        for value in values(data[key]):
            if not isinstance(value, str) or not value.strip():
                errors.append(f"{code}[{index}]: empty or non-text translation for {key!r}")
                continue
            if review.ph(key) != review.ph(value):
                errors.append(f"{code}[{index}]: placeholder mismatch for {key!r}")
            missing = [token for token in review.KEEP if token in key and token not in value]
            if missing:
                errors.append(f"{code}[{index}]: lost protected token(s) {missing!r} for {key!r}")
    return errors


def main() -> int:
    failures = []
    for code in DRAFTS:
        path = ROOT / "work" / "i18n" / f"{code}-review.json"
        try:
            data = json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=no_duplicate_keys)
            count = len(data)
        except Exception as exc:
            failures.append(f"{code}: {exc}")
            continue
        errors = check(code)
        if errors:
            failures.extend(errors)
            print(f"{code}: FAIL ({len(errors)} issue(s))")
        else:
            print(f"{code}: PASS ({count}/{len(review.KEYS)} keys; ordered; no duplicates, blanks, placeholder or protected-token issues)")
    if failures:
        print("\n".join(failures), file=sys.stderr)
        return 1
    print("Structural draft QA passed. Translation quality still requires linguistic review.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
