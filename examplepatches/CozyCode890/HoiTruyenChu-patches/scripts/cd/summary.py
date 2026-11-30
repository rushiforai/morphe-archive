"""Prints the results of the CD steps (build/cd/report/*.json) as Markdown.

    python scripts/cd/summary.py >> "$GITHUB_STEP_SUMMARY"     (CI)
    python scripts/cd/summary.py                                (local: same table in the console)

Exit code 1 if a step failed or an expected step has no report (it did not run).
"""
import glob
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import REPORT  # noqa: E402

ORDER = ["static", "unit", "patch", "smoke"]
ICON = {"pass": "✅", "fail": "❌", "skip": "⏭️", "warn": "⚠️"}


def main():
    expected = [a for a in sys.argv[1:] if not a.startswith("-")] or ORDER
    reports = []
    for path in glob.glob(os.path.join(REPORT, "*.json")):
        try:
            reports.append(json.load(open(path, encoding="utf-8")))
        except Exception:
            pass
    reports.sort(key=lambda r: (next((i for i, o in enumerate(ORDER) if r["name"].startswith(o)), 99), r["name"]))
    failed = False
    lines = ["## CD: basic tests", "", "| Step | Result | Checks |", "|---|---|---|"]
    for r in reports:
        n = {s: sum(1 for c in r["checks"] if c["status"] == s) for s in ICON}
        failed |= r["failed"]
        counts = ", ".join(f"{v} {k}" for k, v in n.items() if v)
        lines.append(f"| {r['title']} | {'❌ failed' if r['failed'] else '✅ passed'} | {counts} |")
    for name in expected:
        if not any(r["name"].startswith(name) for r in reports):
            failed = True
            lines.append(f"| {name} | ❌ did not run | |")
    for r in reports:
        lines += ["", f"<details{' open' if r['failed'] else ''}><summary>{r['title']}</summary>", ""]
        for c in r["checks"]:
            detail = c["detail"].replace("\n", "<br>").replace("|", "\\|")
            lines.append(f"- {ICON[c['status']]} **{c['label']}**" + (f": {detail}" if detail else ""))
        lines += ["", "</details>"]
    print("\n".join(lines))
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    for stream in (sys.stdout,):
        try:
            stream.reconfigure(encoding="utf-8")
        except Exception:
            pass
    main()
