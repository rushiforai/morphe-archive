"""Report repeated synthetic runtime failures separately from APK compatibility."""
import json
import os
import re
import subprocess

from features import FEATURES, STATUSES
from report import gh


def validate(value):
    records = json.loads(value)
    if not isinstance(records, list) or len(records) != len(FEATURES):
        raise ValueError("Incomplete feature records")
    seen = set()
    for item in records:
        if (not isinstance(item, dict) or set(item) != {"feature", "status"}
                or not isinstance(item["feature"], str) or item["feature"] not in FEATURES
                or item["feature"] in seen or not isinstance(item["status"], str)
                or item["status"] not in STATUSES):
            raise ValueError("Invalid feature record")
        seen.add(item["feature"])
    return records


def report_features():
    records = validate(os.environ["FEATURE_RESULTS"])
    failed = [item["feature"] for item in records if item["status"] == "failed"]
    if not failed:
        return
    repo = "Rov3r/morphe-patches"
    sha = os.environ["GITHUB_SHA"]
    run_id = os.environ["GITHUB_RUN_ID"]
    if not re.fullmatch(r"[a-f0-9]{40}", sha) or not re.fullmatch(r"[0-9]+", run_id):
        raise ValueError("Invalid run metadata")
    pages = json.loads(gh("api", "--paginate", "--slurp",
                          f"repos/{repo}/issues?state=open&per_page=100"))
    issues = [i for page in pages for i in page if "pull_request" not in i]
    for feature in failed:
        marker = f"<!-- patch-feature:vsco:{feature}:failed -->"
        if any(marker in (issue.get("body") or "") for issue in issues):
            print(f"VSCO {feature}: existing feature issue retained")
            continue
        body = (f"{marker}\n\nThe **{feature}** synthetic Android regression probe failed "
                "in two clean-data runs. This tests the public runtime extension on synthetic "
                "inputs, not a specific VSCO APK or live screen.\n\n"
                f"Revision: `{sha}`\n\n"
                f"Workflow: https://github.com/{repo}/actions/runs/{run_id}\n\n"
                "Review and reproduce before changing patch source. No private data or logs are published.")
        gh("api", "--method", "POST", f"repos/{repo}/issues", "--input", "-",
           input_text=json.dumps({"title": f"Patch feature health: VSCO {feature}", "body": body}))


if __name__ == "__main__":
    try:
        report_features()
    except (ValueError, KeyError, TypeError, OSError, subprocess.SubprocessError):
        raise SystemExit("Feature reporting failed; check configuration.") from None
