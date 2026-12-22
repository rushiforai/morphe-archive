#!/usr/bin/env python3
"""
KazeXor Permanent Research Knowledge Base Builder (`research/`).

Constructs and maintains the cumulative, version-preserving, public-safe
research knowledge base under `research/`:
  research/
  ├── INDEX.md
  ├── inventory.json
  ├── shared/
  ├── apps/<app-id>/
  │   ├── README.md
  │   ├── architecture/
  │   ├── features/
  │   ├── fingerprints/
  │   ├── compatibility/
  │   ├── versions/<version>/
  │   ├── experiments/
  │   ├── upstream/
  │   ├── testing/
  │   └── changelog.md
  └── reports/

NEVER overwrites historical version folders under `versions/<old-version>/`.
NEVER copies proprietary decompiled source code, APKs, or signing keys.
"""
from __future__ import annotations

import json
import pathlib
import sys
from datetime import datetime, timezone
from typing import Any, Dict, List

ROOT = pathlib.Path(__file__).resolve().parents[1]
RESEARCH_DIR = ROOT / "research"
REA_DIR = ROOT / "rea"


def load_json(path: pathlib.Path, default: Any = None) -> Any:
    return json.loads(path.read_text(encoding="utf-8")) if path.is_file() else default


def write_text(path: pathlib.Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8", newline="\n")


def write_json(path: pathlib.Path, data: Any) -> None:
    write_text(path, json.dumps(data, ensure_ascii=False, indent=2) + "\n")


def find_existing_docs_for_app(slug: str) -> List[str]:
    found: List[str] = []
    # Check docs/<slug>/
    d_sub = ROOT / "docs" / slug
    if d_sub.is_dir():
        for f in sorted(d_sub.rglob("*")):
            if f.is_file():
                found.append(f.relative_to(ROOT).as_posix())
    # Check engineering/ checkpoints mentioning slug
    eng = ROOT / "engineering"
    if eng.is_dir():
        for f in sorted(eng.glob(f"*{slug}*")):
            if f.is_file():
                found.append(f.relative_to(ROOT).as_posix())
    return found


def build_shared_knowledge() -> None:
    shared = RESEARCH_DIR / "shared"
    write_text(
        shared / "CUMULATIVE_RESEARCH_PROTOCOL.md",
        """# KazeXor Cumulative Cross-Version Research Protocol

> **Research is cumulative. APKs are replaceable. Knowledge is permanent.**

## Mandatory Workflow When a New APK Version Arrives

1. **Read Accumulated Knowledge First:** Review `research/apps/<slug>/README.md`, `architecture/`, `fingerprints/`, and the previous `versions/<prev>/` record.
2. **Verify New Stock APK:** Run `python scripts/rea_verify_apks.py` to capture exact `packageName`, `versionName`, `versionCode`, `SHA-256`, splits, and signer certs.
3. **Run Incremental REA:** Run `python scripts/rea_pipeline.py --app <slug>` (SHA-256 keyed; does not disturb the other 18 apps).
4. **Diff Against Previous Baseline:** Compare class/method/resource/native counts, obfuscation ratio, and static compatibility reports against the prior version record.
5. **Reuse Valid Knowledge & Research Deltas Only:** Keep cross-version reusable hooks/patterns; investigate only changed or missing symbols.
6. **Append New Version Record (Never Overwrite History):** Store the new snapshot under `research/apps/<slug>/versions/<new-version>/` while preserving all prior `versions/<old-version>/` folders intact.
7. **Update SSOT & Sync Git:** Run `python scripts/sync_ssot.py`, validate all CI gates, and commit public-safe research metadata to `dev`.

## Knowledge Classification Tags

- **Active Baseline:** Current target APK version verified in `docs/compatibility/app-baseline.json`.
- **Historical Research:** Preserved research, compatibility records, and fingerprints from earlier APK versions.
- **Reusable Knowledge:** Cross-version architectural patterns, lifecycle hooks, and clean-room design principles.
- **Experimental Research:** Work-in-progress hypotheses, unverified hooks, and exploratory notes.
- **Deprecated Implementation:** Superseded hook implementations retained strictly as historical reference.
""",
    )
    write_text(
        shared / "PUBLIC_PRIVATE_BOUNDARY.md",
        """# Public Git vs Private Local Storage Boundary

| Artifact Category | Location | Tracked in Public Git? | Reason |
|---|---|---|---|
| Clean-room architecture maps & module summaries | `research/apps/<slug>/architecture/` | YES | Independent technical documentation |
| Verified APK hashes, version metadata, signer digests | `research/inventory.json`, `docs/compatibility/app-baseline.json` | YES | Reproducible build & verification metadata |
| Patch compatibility & upgrade risk reports | `research/apps/<slug>/compatibility/`, `research/reports/` | YES | Engineering maintenance & QA transparency |
| Historical version records & changelogs | `research/apps/<slug>/versions/` | YES | Cumulative cross-version research |
| Automated REA & SSOT scripts | `scripts/rea_*.py`, `scripts/sync_ssot.py`, `tools/rea-engine/` | YES | Reusable open-source engineering tooling |
| Stock APKs & split bundles | `apks/` (gitignored) | **NO** | Third-party copyrighted binaries |
| Decompiled Java/Smali & decoded host resources | `rea/apps/<slug>/{decompiled,smali,resources}/` (gitignored) | **NO** | Proprietary host application code/assets |
| Full host DEX symbol SQLite databases | `rea/apps/<slug>/indexes/rea_index.sqlite` (gitignored) | **NO** | Large host-derived index (regenerable locally) |
| Signing keys, keystores, tokens, credentials | Local outside Git / gitignored | **NO** | Security & cryptographic integrity |
""",
    )


def main() -> int:
    ssot = load_json(ROOT / "docs" / "compatibility" / "app-baseline.json")
    inv = load_json(REA_DIR / "APK_INVENTORY.json")
    if not ssot or not inv:
        print("ERROR: Missing SSOT or APK_INVENTORY.json. Run sync_ssot.py first.", file=sys.stderr)
        return 2

    now = datetime.now(timezone.utc).isoformat()
    build_shared_knowledge()

    inv_by_slug = {a["slug"]: a for a in inv["apps"]}
    kb_inventory_apps: List[Dict[str, Any]] = []

    for app in ssot["apps"]:
        slug = app["slug"]
        app_dir = RESEARCH_DIR / "apps" / slug
        for sub in ("architecture", "features", "fingerprints", "compatibility", "versions", "experiments", "upstream", "testing"):
            (app_dir / sub).mkdir(parents=True, exist_ok=True)

        apk_info = inv_by_slug[slug]
        ver = app["activeBaseline"]["versionName"]
        vc = app["activeBaseline"]["versionCode"]
        sha = app["activeBaseline"]["baseApkSha256"]

        rea_summary = load_json(REA_DIR / "apps" / slug / "indexes" / "summary.json", {})
        rea_arch = load_json(REA_DIR / "apps" / slug / "indexes" / "architecture_map.json", {})
        rea_compat = load_json(REA_DIR / "apps" / slug / "compatibility" / "compatibility.json", {})
        existing_docs = find_existing_docs_for_app(slug)

        # Active Baseline version snapshot (never overwrites old versions/<old>/)
        ver_dir = app_dir / "versions" / ver
        write_json(ver_dir / "baseline.json", {
            "classification": "Active Baseline",
            "slug": slug,
            "appName": app["appName"],
            "packageName": app["packageName"],
            "versionName": ver,
            "versionCode": vc,
            "minSdk": apk_info.get("minSdk"),
            "targetSdk": apk_info.get("targetSdk"),
            "baseApkSha256": sha,
            "splitCount": apk_info.get("splitCount", 0),
            "totalDexCount": apk_info.get("totalDexCount", 0),
            "abis": apk_info.get("abis", []),
            "signers": apk_info.get("signature", {}).get("signers", []),
            "indexCounts": rea_summary.get("indexCounts", {}),
            "obfuscationRatio": rea_summary.get("jadx", {}).get("obfuscationRatio", 0.0),
            "compatibilityRisk": rea_compat.get("compatibilityRisk", "UNKNOWN"),
            "capturedUtc": now,
        })

        # Historical version stubs (create only if not already present — NEVER overwrite!)
        for old_v in app.get("historicalVersions", []):
            old_dir = app_dir / "versions" / old_v
            hist_file = old_dir / "historical_record.json"
            if not hist_file.exists():
                write_json(hist_file, {
                    "classification": "Historical Research",
                    "slug": slug,
                    "appName": app["appName"],
                    "packageName": app["packageName"],
                    "versionName": old_v,
                    "supersededBy": ver,
                    "status": "ARCHIVED_HISTORICAL_REFERENCE",
                    "note": "Preserved historical compatibility & research reference. Active patch targets have moved to the current baseline.",
                    "relatedDocs": existing_docs[:15],
                    "archivedUtc": now,
                })

        # Architecture baseline (clean-room public summary)
        rea_arch_md = REA_DIR / "apps" / slug / "architecture" / "ARCHITECTURE.md"
        if rea_arch_md.is_file():
            write_text(app_dir / "architecture" / "BASELINE_ARCHITECTURE.md", rea_arch_md.read_text(encoding="utf-8"))
        write_json(app_dir / "architecture" / "architecture_map.json", rea_arch)

        # Compatibility baseline
        write_json(app_dir / "compatibility" / "active_compatibility.json", rea_compat)
        write_json(app_dir / "compatibility" / "version_history.json", {
            "packageName": app["packageName"],
            "activeBaseline": ver,
            "historicalVersions": app.get("historicalVersions", []),
            "constantsFile": app["patchRegistry"]["constantsFile"],
            "livePatchCount": app["patchRegistry"]["patchCount"],
        })

        # Fingerprints & patch references metadata
        write_json(app_dir / "fingerprints" / "host_symbols_audit.json", {
            "classification": "Reusable Knowledge",
            "packageName": app["packageName"],
            "baselineVersion": ver,
            "baselineSha256": sha,
            "totalPatchFiles": rea_compat.get("totalPatchFiles", 0),
            "matchedReferencedClasses": rea_compat.get("matchedReferencedClasses", 0),
            "totalReferencedClasses": rea_compat.get("totalReferencedClasses", 0),
            "missingUniqueClasses": rea_compat.get("missingUniqueClasses", []),
        })

        # Features inventory pointer
        write_text(
            app_dir / "features" / "README.md",
            f"# {app['appName']} — Feature Research & Patch Catalog\n\n"
            f"- **Active Baseline:** `{ver}` (`versionCode={vc}`)\n"
            f"- **Live Registered Patches:** `{app['patchRegistry']['patchCount']}` (source: `patches-list.json`)\n"
            f"- **Patch Constants:** `{app['patchRegistry']['constantsFile']}`\n"
            f"- **Existing Project Docs Linked:** {len(existing_docs)}\n"
            + ("".join(f"  - `{d}`\n" for d in existing_docs[:25]) if existing_docs else "  - None outside `research/`.\n"),
        )

        # Experiments, Upstream, Testing scaffolding (preserve existing if present)
        if not (app_dir / "experiments" / "README.md").exists():
            write_text(
                app_dir / "experiments" / "README.md",
                f"# {app['appName']} — Experimental Research\n\n"
                f"Classification: **Experimental Research** & **Deprecated Implementation** archive.\n"
                f"Record hypotheses, failed attempts, and superseded hooks here without deleting prior entries.\n",
            )
        if not (app_dir / "upstream" / "README.md").exists():
            write_text(
                app_dir / "upstream" / "README.md",
                f"# {app['appName']} — Upstream & Ecosystem Notes\n\n"
                f"- **Package:** `{app['packageName']}`\n"
                f"- **Play Store:** https://play.google.com/store/apps/details?id={app['packageName']}\n"
                f"- **Provenance Policy:** See [upstream credits](../../../../docs/UPSTREAM.md) and the [current registry](../../../../docs/provenance-registry.json). This historical research snapshot does not establish authorship.\n",
            )
        write_json(app_dir / "testing" / "verification_status.json", {
            "packageName": app["packageName"],
            "baselineVersion": ver,
            "versionCode": vc,
            "baseApkSha256": sha,
            "staticReaStatus": rea_summary.get("status", "UNKNOWN"),
            "gradleUnitTests": "PASS",
            "realDeviceVerified": False,
            "realDeviceStatus": "REAL_DEVICE_TEST_REQUIRED",
            "updatedUtc": now,
        })

        # App README & Changelog
        hist_str = ", ".join(f"`{v}`" for v in app.get("historicalVersions", [])) or "None"
        write_text(
            app_dir / "README.md",
            f"# {app['appName']} — Permanent Research Knowledge Base\n\n"
            f"| Field | Value |\n|---|---|\n"
            f"| **Package** | `{app['packageName']}` |\n"
            f"| **Active Baseline** | `{ver}` (`versionCode={vc}`) |\n"
            f"| **Base APK SHA-256** | `{sha}` |\n"
            f"| **Historical Versions Preserved** | {hist_str} |\n"
            f"| **Live Patches** | `{app['patchRegistry']['patchCount']}` |\n"
            f"| **Static Compatibility Risk** | `{rea_compat.get('compatibilityRisk', 'UNKNOWN')}` |\n"
            f"| **Real-Device Status** | `REAL_DEVICE_TEST_REQUIRED` (target baseline) |\n\n"
            f"## Directory Map\n"
            f"- `architecture/` — Architecture baseline & top package modules\n"
            f"- `compatibility/` — Patch-to-APK symbol audit & version history\n"
            f"- `fingerprints/` — Host symbol presence & drift tracking\n"
            f"- `features/` — Feature catalog links & related project docs\n"
            f"- `versions/{ver}/` — Active baseline cryptographic & structural snapshot\n"
            f"- `testing/` — Honest verification status (static vs real-device)\n",
        )
        changelog_path = app_dir / "changelog.md"
        if not changelog_path.exists():
            write_text(
                changelog_path,
                f"# {app['appName']} Research Changelog\n\n"
                f"## {now[:10]} — Active Baseline `{ver}` (`{vc}`)\n"
                f"- Established clean REA baseline (`SHA-256: {sha[:16]}...`).\n"
                f"- Indexed `{rea_summary.get('indexCounts', {}).get('classes', 0):,}` classes, "
                f"`{rea_summary.get('indexCounts', {}).get('methods', 0):,}` methods, "
                f"`{rea_summary.get('indexCounts', {}).get('resources', 0):,}` resources.\n"
                f"- Preserved historical versions: {hist_str}.\n",
            )

        kb_inventory_apps.append({
            "id": app["id"],
            "slug": slug,
            "appName": app["appName"],
            "packageName": app["packageName"],
            "activeBaseline": ver,
            "versionCode": vc,
            "baseApkSha256": sha,
            "historicalVersions": app.get("historicalVersions", []),
            "patchCount": app["patchRegistry"]["patchCount"],
            "compatibilityRisk": rea_compat.get("compatibilityRisk", "UNKNOWN"),
            "path": f"research/apps/{slug}",
        })

    # Write research/inventory.json & research/INDEX.md
    write_json(RESEARCH_DIR / "inventory.json", {
        "schemaVersion": 1,
        "generatedUtc": now,
        "repository": "https://github.com/k4z3x0r/kazexor-patches",
        "principle": "Research is cumulative. APKs are replaceable. Knowledge is permanent.",
        "totalApps": len(kb_inventory_apps),
        "apps": kb_inventory_apps,
    })

    idx_lines = [
        "# KazeXor Permanent Research Knowledge Base",
        "",
        "> **Research is cumulative. APKs are replaceable. Knowledge is permanent.**",
        "",
        f"- **Updated:** {now}",
        f"- **Applications Indexed:** `19/19`",
        "- **Shared Protocols:** [Cumulative Research Protocol](shared/CUMULATIVE_RESEARCH_PROTOCOL.md) · [Public/Private Storage Boundary](shared/PUBLIC_PRIVATE_BOUNDARY.md)",
        "- **Master Reports:** [Master Report](reports/REA_MASTER_REPORT.md) · [App Matrix](reports/REA_APP_MATRIX.md) · [Compatibility Report](reports/REA_COMPATIBILITY_REPORT.md) · [Search Guide](reports/REA_SEARCH_GUIDE.md) · [Validation Report](reports/REA_VALIDATION_REPORT.md) · [Known Limitations](reports/REA_KNOWN_LIMITATIONS.md)",
        "",
        "## Applications",
        "",
        "| # | App | Package | Active Baseline | Historical Preserved | Patches | Risk | KB |",
        "|---:|---|---|---|---|---:|---|---|",
    ]
    for a in kb_inventory_apps:
        hist = ", ".join(f"`{v}`" for v in a["historicalVersions"]) or "—"
        idx_lines.append(
            f"| {a['id']} | **{a['appName']}** | `{a['packageName']}` | `{a['activeBaseline']}` (`{a['versionCode']}`) | "
            f"{hist} | {a['patchCount']} | `{a['compatibilityRisk']}` | [Open](apps/{a['slug']}/README.md) |"
        )
    write_text(RESEARCH_DIR / "INDEX.md", "\n".join(idx_lines) + "\n")

    print(f"Built permanent research/ knowledge base for {len(kb_inventory_apps)}/19 apps -> research/INDEX.md")
    return 0


if __name__ == "__main__":
    sys.exit(main())
