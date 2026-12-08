#!/usr/bin/env python3
"""Build the audited Cast inventory and Patcher capability compatibility candidate."""
import argparse
import runpy
from pathlib import Path

REVISION = Path(__file__).resolve().parent
build = runpy.run_path(str(REVISION.parent / "v2.4.2-dev.4/build_candidate.py"))["build"]

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for arg in ("base", "inputs", "gradle_zip", "output"):
        parser.add_argument(arg, type=lambda value: Path(value).resolve())
    tests = parser.add_mutually_exclusive_group()
    tests.add_argument("--exercise-rollback", action="store_true")
    tests.add_argument("--exercise-partial", action="store_true")
    args = parser.parse_args()
    build(args.base, args.inputs, args.gradle_zip, args.output,
          args.exercise_rollback, candidate_version="2.4.2-dev.5",
          exercise_partial=args.exercise_partial)
