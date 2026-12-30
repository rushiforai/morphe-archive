"""Patch a fresh, verified APK once for each selected top-level feature.

The patcher still resolves dependencies. No generated TikTok APK leaves the runner.
"""
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import zipfile


def run_one(name, bundle):
    with tempfile.TemporaryDirectory() as output:
        out = Path(output)
        result = out / "result.json"
        apk = out / "test.apk"
        command = [
            "java", "-Xmx6g", "-jar", "morphe-desktop.jar", "patch",
            "--exclusive", "-p", str(bundle), "-e", name, "--unsigned",
            "--result-file", str(result), "-o", str(apk), "candidate.apk",
        ]
        run = subprocess.run(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                             text=True, errors="replace", timeout=240, check=False)
        data = json.loads(result.read_text()) if result.exists() else {}
        applied = [p if isinstance(p, str) else p["name"] for p in data.get("appliedPatches", [])]
        success = (run.returncode == 0 and data.get("success") is True
                   and data.get("packageName") == "com.zhiliaoapp.musically"
                   and data.get("packageVersion") == "48.4.2" and not data.get("failedPatches")
                   and name in applied and zipfile.is_zipfile(apk))
        if not success:
            print(run.stdout[-2600:], flush=True)
        return {"name": name, "success": success, "applied": applied, "failed": data.get("failedPatches")}


def main(part, total):
    metadata = json.loads(Path("bundle/patches-list.json").read_text())
    own = sorted(p["name"] for p in metadata["patches"])
    if len(set(own)) != 43 or len(own) != 43 or not 0 <= part < total:
        raise ValueError("Invalid catalog or shard")
    targets = [(name, "bundle/blueit.mpp") for name in own]
    targets += [(name, "morphe-extra-patches.mpp") for name in
                ("Change installer source", "Disable Play Store updates")]
    rows = []
    for name, bundle in targets[part::total]:
        try:
            row = run_one(name, bundle)
        except (OSError, ValueError, subprocess.TimeoutExpired) as error:
            row = {"name": name, "success": False, "error": str(error)}
        print("ISOLATED", "PASS" if row["success"] else "FAIL", name, flush=True)
        rows.append(row)
        Path(f"isolated-{part}.json").write_text(json.dumps(rows, indent=2))
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a") as summary:
        for row in rows:
            print("-", "PASS" if row["success"] else "FAIL", row["name"], file=summary)
    return 0 if all(row["success"] for row in rows) else 1


if __name__ == "__main__":
    sys.exit(main(*map(int, sys.argv[1:])))
