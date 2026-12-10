#!/usr/bin/env python3
"""Build a non-fabricated per-app patch health and ownership report."""
from __future__ import annotations

import argparse
import json
import pathlib
from collections import defaultdict
from datetime import datetime, timezone


def build(root: pathlib.Path) -> dict:
    catalog = json.loads((root / "patches-list.json").read_text(encoding="utf-8"))
    snapshot_path = root / "docs/compatibility/upstream-version-snapshot.json"
    snapshot = json.loads(snapshot_path.read_text(encoding="utf-8")) if snapshot_path.exists() else {}
    owners_path = root / "docs/compatibility/patch-owners.json"
    owners_data = json.loads(owners_path.read_text(encoding="utf-8")) if owners_path.exists() else {}
    owners = owners_data.get("owners", {}) if isinstance(owners_data, dict) else {}
    apps = defaultdict(lambda: {"patches": set(), "target_records": 0, "versions": set(), "missing_versions": 0})
    for patch in catalog.get("patches", []):
        for app in patch.get("compatiblePackages") or []:
            key = app.get("packageName")
            if not key:
                continue
            row = apps[key]
            row["name"] = app.get("name") or key
            row["patches"].add(patch.get("name") or "<unnamed>")
            targets = app.get("targets")
            if not isinstance(targets, list) or not targets:
                row["missing_versions"] += 1
                continue
            for target in targets:
                row["target_records"] += 1
                version = target.get("version") if isinstance(target, dict) else None
                if version:
                    row["versions"].add(version)
                else:
                    row["missing_versions"] += 1
    entries = []
    for package, item in sorted(apps.items()):
        owner = owners.get(package) if isinstance(owners, dict) else None
        if not isinstance(owner, str) or not owner.strip():
            owner = None
        entries.append({"package": package, "app": item["name"], "patch_count": len(item["patches"]),
                        "target_records": item["target_records"], "known_target_versions": sorted(item["versions"]),
                        "targets_without_version": item["missing_versions"], "owner": owner,
                        "ownership_status": "assigned" if owner else "unassigned", "runtime_review": "required"})
    updated = [entry.get("updatedMs") for entry in snapshot.get("entries", [])
               if isinstance(entry, dict) and isinstance(entry.get("updatedMs"), int)]
    last_upstream = datetime.fromtimestamp(max(updated) / 1000, timezone.utc).isoformat() if updated else None
    return {"schema_version": 1, "generated_at": datetime.now(timezone.utc).isoformat(),
            "source_catalog": "patches-list.json", "latest_store_version_update": last_upstream,
            "apps": entries, "summary": {"apps": len(entries), "patches": len(catalog.get("patches", [])),
            "unassigned_owners": sum(item["owner"] is None for item in entries),
            "runtime_reviews_required": len(entries)}}


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--root", type=pathlib.Path, default=pathlib.Path(__file__).resolve().parents[1])
    p.add_argument("--out", type=pathlib.Path)
    args = p.parse_args()
    report = build(args.root)
    payload = json.dumps(report, indent=2, ensure_ascii=False) + "\n"
    if args.out:
        args.out.parent.mkdir(parents=True, exist_ok=True)
        args.out.write_text(payload, encoding="utf-8")
    print(json.dumps(report["summary"], ensure_ascii=False))
    print(f"Apps: {len(report['apps'])}; latest source app version update: {report['latest_store_version_update'] or 'unknown'}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
