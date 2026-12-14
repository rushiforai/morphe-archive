#!/usr/bin/env python3
"""Summarize JUnit-related packages and incoming edges in resolved Gradle snapshots."""
import json
import pathlib
import re

files = sorted(pathlib.Path("dependency-graph-reports").glob("*.json"))
if not files:
    raise SystemExit("No dependency snapshots generated")
pattern = re.compile(r"junit|opentest4j|apiguardian", re.I)
for path in files:
    data = json.loads(path.read_text())
    manifests = data["manifests"]
    if not manifests:
        raise SystemExit("Empty dependency snapshot")
    for name, manifest in sorted(manifests.items()):
        resolved = manifest["resolved"]
        hits = {key for key, value in resolved.items()
                if pattern.search(key + " " + value.get("package_url", ""))}
        print(f"{name}: {len(resolved)} resolved packages; {len(hits)} JUnit-related")
        for key in sorted(hits):
            value = resolved[key]
            parents = sorted(k for k, v in resolved.items()
                             if key in (v.get("dependencies") or []))
            print(json.dumps({"key": key, "package_url": value.get("package_url"),
                              "relationship": value.get("relationship"),
                              "scope": value.get("scope"), "parents": parents},
                             ensure_ascii=True))
