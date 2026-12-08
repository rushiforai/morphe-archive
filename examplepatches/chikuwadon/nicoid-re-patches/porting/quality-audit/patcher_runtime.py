#!/usr/bin/env python3
"""Compare patcher timings and verify emitted DEX on one or more Morphe runtimes."""
import argparse
from hashlib import file_digest
import json
from pathlib import Path
import re
import runpy
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile

from device_metrics import summarize

ROOT = Path(__file__).resolve().parents[2]
HARNESS = ROOT / "porting/revisions/v2.3.0-release/tests/harness/AuditBundle27.java"
INVENTORY = ROOT / "porting/revisions/v2.4.2-dev.4/verify_rebuild.py"
STOCK_SHA = "17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce"


def sha(path):
    with path.open("rb") as stream:
        return file_digest(stream, "sha256").hexdigest()


def candidate_version(path):
    with ZipFile(path) as archive:
        manifest = archive.read("META-INF/MANIFEST.MF").decode()
    match = re.search(r"^Version: ([A-Za-z0-9.-]+)\s*$", manifest, re.M)
    if not match:
        raise ValueError(f"Missing MPP version: {path.name}")
    return match[1]


def audit(mppes, runtime, stock, ecj, trials):
    versions = [candidate_version(path) for path in mppes]
    if len(set(versions)) != len(versions):
        raise ValueError("Use distinct MPP versions")
    inventory = runpy.run_path(str(INVENTORY))["inventory"]
    samples = {version: {"patch_ms": [], "compile_package_ms": []} for version in versions}
    with TemporaryDirectory() as directory:
        root = Path(directory)
        subprocess.run(["java", "-jar", str(ecj), "-8", "-proc:none", "-cp", str(runtime),
                        "-d", str(root / "harness"), str(HARNESS)], check=True)
        for trial in range(trials):
            runs = list(zip(versions, mppes))
            if trial % 2:
                runs.reverse()
            for version, candidate in runs:
                out = root / f"{version}-{trial}.apk"
                cmd = ["java", "-Xmx1800m", "-Daudit.version=" + version,
                       "-cp", f"{root / 'harness'}:{runtime}", "AuditBundle27",
                       str(candidate), str(stock), str(out.with_suffix(".work")), str(out), "verify"]
                proc = subprocess.run(cmd, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                      timeout=240, check=False)
                if proc.returncode:
                    raise RuntimeError(proc.stdout)
                match = re.search(r"Phase patch_ms=([\d.]+) compile_package_ms=([\d.]+)", proc.stdout)
                if not match:
                    raise RuntimeError("Patcher phase timings missing")
                inventory(out)
                for key, value in zip(samples[version], match.groups()):
                    samples[version][key].append(float(value))
    return {"runtime": runtime.name, "runtime_sha256": sha(runtime),
            "versions": {version: {metric: summarize(values) for metric, values in metrics.items()}
                         for version, metrics in samples.items()}}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for flag in ("--stock-apk", "--ecj"):
        parser.add_argument(flag, required=True, type=Path)
    parser.add_argument("--runtime", type=Path, action="append", required=True)
    parser.add_argument("--trials", default=3, type=int)
    parser.add_argument("mppes", nargs="+", type=Path)
    args = parser.parse_args()
    if args.trials < 1:
        parser.error("--trials must be positive")
    if sha(args.stock_apk) != STOCK_SHA:
        parser.error("--stock-apk must be the verified original nicoid 6.49 APK")
    print(json.dumps([audit(args.mppes, runtime, args.stock_apk, args.ecj, args.trials)
                      for runtime in args.runtime], indent=2))


if __name__ == "__main__":
    main()
