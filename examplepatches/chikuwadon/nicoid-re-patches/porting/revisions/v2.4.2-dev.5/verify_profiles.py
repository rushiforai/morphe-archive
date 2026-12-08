#!/usr/bin/env python3
"""Verify the optional Cast cleanup profiles against their emitted APKs."""
import runpy
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
base = runpy.run_path(str(HERE.parent / "v2.4.2-dev.4/verify_rebuild.py"))
inventory = base["inventory"]
require = base["require"]
from audit_back_abi import audit as audit_back

baseline, normal, partial, rollback = map(Path, sys.argv[1:])
base_types, manifest, resources = inventory(baseline)
normal_types, normal_manifest, normal_resources = inventory(normal / "patched.apk")
require(base_types == normal_types, "Optimized class inventory changed")
require((manifest, resources) == (normal_manifest, normal_resources), "Optimized resources changed")

for directory, retained, messages in (
    (partial, 82, ("Injected optional residual cleanup skip",
                   "Cast cleanup with partial optimization verified: 16925 -> 11507")),
    (rollback, 1132, ("injected optimized cleanup failure",
                      "Required Cast cleanup verified: 16925 -> 12557")),
):
    types, other_manifest, other_resources = inventory(directory / "patched.apk")
    require(normal_types < types and len(types - normal_types) == retained, "Unexpected retained classes")
    require((other_manifest, other_resources) == (manifest, resources), "Fallback resources changed")
    log = (directory / "apply.log").read_text()
    require(all(message in log for message in messages), "Expected cleanup route not exercised")
    require("Legacy SDK helper relocation verified: profile=reviewed, references=294" in log,
            "Cast SDK relocation missing")
    if directory == partial:
        require("Retrying with only the required Cast migration cleanup" not in log,
                "Partial cleanup unexpectedly repeated the mandatory cleanup")
original_back = audit_back(baseline)["manifest_activity_scope"]
for directory in (normal, partial, rollback):
    require(audit_back(directory / "patched.apk")["manifest_activity_scope"] == original_back,
            "Back manifest declarations or inherited hooks changed")
print("PASS: optimized, partial and rollback paths, Cast types and Back Activity scope")
