#!/usr/bin/env python3
"""Keep the Fifix runtime from growing without anyone noticing.

Fifix starts inside Discord, so every kilobyte of bootstrap.js costs the same on a cheap phone as on a fast one.
This checks the two things that grow on their own: the runtime source and the 29 language files. Each one is
gzipped, so it is measured the way it travels, and compared to a checked-in baseline.

    python3 scripts/check_size_budget.py             # fails when either number is over its budget
    python3 scripts/check_size_budget.py --update    # writes today's numbers as the new baseline
    python3 scripts/check_size_budget.py --report    # prints the numbers and the room left, never fails

data/size_budget.json holds the baseline and the allowance. Raise the allowance only on purpose; updating the
baseline is what a normal release does, and the reason belongs in the commit message.
"""
import gzip
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
I18N = ROOT / "patches/src/main/resources/fifix/i18n"
BUDGET = ROOT / "data/size_budget.json"


def gzip_bytes(path):
    return len(gzip.compress(path.read_bytes(), 9))


def measure():
    languages = sorted(path for path in I18N.glob("*.json"))
    return {
        "bootstrap_gzip": gzip_bytes(RUNTIME),
        "i18n_gzip": sum(gzip_bytes(path) for path in languages),
        "languages": len(languages),
    }


def load():
    if not BUDGET.exists():
        sys.exit(f"{BUDGET.relative_to(ROOT)} is missing: run python3 scripts/check_size_budget.py --update")
    data = json.loads(BUDGET.read_text(encoding="utf-8"))
    for key in ("bootstrap_gzip", "i18n_gzip", "allow_percent"):
        if key not in data:
            sys.exit(f"{BUDGET.relative_to(ROOT)} has no {key}")
    return data


def save(now, allow):
    BUDGET.parent.mkdir(parents=True, exist_ok=True)
    BUDGET.write_text(json.dumps({
        "bootstrap_gzip": now["bootstrap_gzip"],
        "i18n_gzip": now["i18n_gzip"],
        "allow_percent": allow,
        "note": "Baseline of the gzipped runtime and all language files; --update after a release.",
    }, indent=2) + "\n", encoding="utf-8")


def main(argv):
    update = "--update" in argv
    report = "--report" in argv or update
    now, budget = measure(), None if update else load()
    allow = 0 if update else budget["allow_percent"]
    over = []
    lines = []
    for key, label in (("bootstrap_gzip", "runtime"), ("i18n_gzip", "languages")):
        base = now[key] if update else budget[key]
        limit = int(base * (1 + allow / 100))
        room = limit - now[key]
        room_percent = (now[key] - base) / base * 100 if base else 0
        lines.append(f"{label}: {now[key]:,} bytes gzip, baseline {base:,}, budget {limit:,} "
                     f"({room:+,} left, {room_percent:+.2f}% used)")
        if not update and now[key] > limit:
            over.append(f"{label} is {now[key] - limit:,} bytes over its {allow}% budget")
    if update:
        save(now, 3)
        lines.append(f"wrote {BUDGET.relative_to(ROOT)}")
    for line in lines:
        print(line)
    if over:
        print("FAILED: " + "; ".join(over) + ". Shrink the change, or raise allow_percent in data/size_budget.json")
        return 1
    if report:
        return 0
    print(f"OK: runtime and {now['languages']} language files are inside their {allow}% budget")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
