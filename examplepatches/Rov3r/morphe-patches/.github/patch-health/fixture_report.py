"""Publish only complete, repeated, version-specific fixture observations."""
import json
import os
import re
import subprocess

from fixture_features import CHECKS, STATUSES
from report import VERSION, gh


def validate(value):
    records = json.loads(value)
    if not isinstance(records, list) or not 0 < len(records) <= 100 * len(CHECKS):
        raise ValueError("Invalid fixture result count.")
    versions = {}
    for item in records:
        if (not isinstance(item, dict) or set(item) != {"version", "supported", "feature", "status"}
                or not isinstance(item["version"], str) or not VERSION.fullmatch(item["version"])
                or type(item["supported"]) is not bool
                or not isinstance(item["feature"], str) or item["feature"] not in CHECKS
                or not isinstance(item["status"], str) or item["status"] not in STATUSES):
            raise ValueError("Invalid fixture result.")
        supported, seen = versions.setdefault(item["version"], (item["supported"], set()))
        if supported != item["supported"] or item["feature"] in seen:
            raise ValueError("Inconsistent fixture result.")
        seen.add(item["feature"])
    if any(seen != set(CHECKS) for _, seen in versions.values()):
        raise ValueError("Incomplete fixture results.")
    return records


def report():
    records = validate(os.environ["FIXTURE_FEATURE_RESULTS"])
    # Unsupported versions remain advisory; existing coarse compatibility
    # reporting handles candidates. Do not manufacture seventeen bug issues.
    failed = [item for item in records if item["supported"] and item["status"] == "failed"]
    if not failed:
        return
    repo = "Rov3r/morphe-patches"
    sha = os.environ["GITHUB_SHA"]
    run_id = os.environ["GITHUB_RUN_ID"]
    if not re.fullmatch(r"[a-f0-9]{40}", sha) or not re.fullmatch(r"[0-9]+", run_id):
        raise ValueError("Invalid run metadata.")
    pages = json.loads(gh("api", "--paginate", "--slurp", f"repos/{repo}/issues?state=open&per_page=100"))
    existing = [item for page in pages for item in page if "pull_request" not in item]
    for item in failed:
        version, feature = item["version"], item["feature"]
        marker = f"<!-- patch-fixture-feature:vsco:{version}:{feature}:failed -->"
        if any(marker in (issue.get("body") or "") for issue in existing):
            print(f"VSCO {version} {feature}: existing fixture issue retained")
            continue
        body = (
            f"{marker}\n\nThe **{feature}** scoped fixture check failed twice for declared supported "
            f"VSCO **{version}** after stock and all-selected patched launch checks passed. "
            "This is a reproducible observation, not a root cause or proof that a live authenticated feature is broken.\n\n"
            f"Revision: `{sha}`\n\nWorkflow: https://github.com/{repo}/actions/runs/{run_id}\n\n"
            "Reproduce with the authorized fixture. No APK, raw logs, host code, UI data or credentials are published."
        )
        gh("api", "--method", "POST", f"repos/{repo}/issues", "--input", "-",
           input_text=json.dumps({"title": f"Patch fixture health: VSCO {version} {feature}", "body": body}))


if __name__ == "__main__":
    try:
        report()
    except (ValueError, KeyError, TypeError, OSError, subprocess.SubprocessError):
        raise SystemExit("Fixture feature reporting failed; check configuration.") from None
