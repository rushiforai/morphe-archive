"""Report only fixed, reproducible failure categories, not model or APK text."""
import json
import os
import re
import subprocess

VERSION = re.compile(r"[0-9]{1,9}(?:\.[0-9]{1,9}){0,3}")
FAILURES = {
    "patch-failed": "Named patch application failed in two attempts.",
    "install-failed": "Stock APK installed and launched; patched APK installation failed twice.",
    "launch-failed": "Stock APK launched; patched APK launch check failed twice.",
}
STATUSES = set(FAILURES) | {"blocked", "patch-only", "smoke-passed"}


def validate(value):
    records = json.loads(value)
    if not isinstance(records, list) or not records or len(records) > 100:
        raise ValueError("Invalid result count")
    seen = set()
    for item in records:
        if (not isinstance(item, dict) or set(item) != {"version", "supported", "status"}
                or not isinstance(item["version"], str)
                or not VERSION.fullmatch(item["version"])
                or type(item["supported"]) is not bool
                or item["status"] not in STATUSES or item["version"] in seen):
            raise ValueError("Invalid patch health result")
        seen.add(item["version"])
    return records


def gh(*args, input_text=None):
    return subprocess.run(["gh", *args], input=input_text, text=True,
                          capture_output=True, check=True, timeout=90).stdout


def report():
    records = validate(os.environ["HEALTH_RESULTS"])
    repo = "Rov3r/morphe-patches"
    sha = os.environ["GITHUB_SHA"]
    run_id = os.environ["GITHUB_RUN_ID"]
    if not re.fullmatch(r"[a-f0-9]{40}", sha) or not run_id.isdecimal():
        raise ValueError("Invalid run metadata")
    issues = json.loads(gh("api", "--paginate", "--slurp",
                           f"repos/{repo}/issues?state=open&per_page=100"))
    existing = [i for page in issues for i in page if "pull_request" not in i]
    for item in records:
        status, version = item["status"], item["version"]
        if status not in FAILURES:
            continue
        marker = f"<!-- patch-health:vsco:{version}:{status} -->"
        if any(marker in (i.get("body") or "") for i in existing):
            print(f"VSCO {version}: existing failure issue retained")
            continue
        title = f"Patch health: VSCO {version} {status}"
        classification = "declared supported version" if item["supported"] else "unverified compatibility candidate"
        body = (f"{marker}\n\n**Scope:** {classification}.\n\n"
                f"**Observed:** {FAILURES[status]}\n\n"
                f"**Patch revision:** `{sha}`\n\n"
                f"**Workflow:** https://github.com/{repo}/actions/runs/{run_id}\n\n"
                "This is an automated compatibility observation, not a verified root cause. "
                "Reproduce locally with the authorized fixture and investigate before changing "
                "fingerprints or supported versions. Raw APKs and logs are not published.\n")
        gh("api", "--method", "POST", f"repos/{repo}/issues", "--input", "-",
           input_text=json.dumps({"title": title, "body": body}))
        print(f"VSCO {version}: created failure issue")


if __name__ == "__main__":
    try:
        report()
    except (ValueError, KeyError, TypeError, OSError, subprocess.SubprocessError):
        raise SystemExit("Patch health reporting failed; check configuration.") from None
