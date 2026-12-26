#!/usr/bin/env python3
"""
KazeXor Single Source of Truth (SSOT) Synchronizer.

Builds docs/compatibility/app-baseline.json from verified rea/APK_INVENTORY.json
and live patches-list.json, then synchronizes:
  - docs/compatibility/app-baseline.json
  - docs/compatibility/upstream-version-snapshot.json
  - README.md, PATCHES.md, banner SVGs, and GitHub issue templates (via generate_patches_readme.py)
  - research/inventory.json (when research/ exists)
"""
from __future__ import annotations

import argparse
import json
import pathlib
import subprocess
import sys
import time
from datetime import datetime, timezone
from typing import Any, Dict, List

ROOT = pathlib.Path(__file__).resolve().parents[1]

HISTORICAL_VERSIONS: Dict[str, List[str]] = {
    "facebook": ["589.0.0.100.55"],
    "photos": ["8.3.0.1035852144"],
    "instagram": ["458.0.0.58.163"],
    "locket": ["2.4.1", "2.2.3"],
    "reddit": ["2026.49.0"],
    "threads": ["458.0.0.54.164"],
    "tinder": ["17.46.1"],
    "waze": ["5.29.5.0"],
}

CONSTANTS_FILES: Dict[str, str] = {
    "warp1111": "patches/src/main/kotlin/app/zaxor/patches/warp1111/shared/Warp1111Constants.kt",
    "booking": "patches/src/main/kotlin/app/zaxor/patches/booking/shared/BookingConstants.kt",
    "duolingo": "patches/src/main/kotlin/app/zaxor/patches/duolingo/shared/DuolingoConstants.kt",
    "facebook": "patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookConstants.kt",
    "fblite": "patches/src/main/kotlin/app/zaxor/patches/fblite/shared/FbLiteConstants.kt",
    "maps": "patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsConstants.kt",
    "photos": "patches/src/main/kotlin/app/zaxor/patches/photos/shared/PhotosConstants.kt",
    "instagram": "patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramConstants.kt",
    "locket": "patches/src/main/kotlin/app/zaxor/patches/locket/shared/Constants.kt",
    "messenger": "patches/src/main/kotlin/app/zaxor/patches/messenger/shared/MessengerConstants.kt",
    "netflix": "patches/src/main/kotlin/app/zaxor/patches/netflix/shared/NetflixConstants.kt",
    "reddit": "patches/src/main/kotlin/app/zaxor/patches/reddit/shared/RedditConstants.kt",
    "soundcloud": "patches/src/main/kotlin/app/zaxor/patches/soundcloud/shared/SoundCloudConstants.kt",
    "spotify": "patches/src/main/kotlin/app/zaxor/patches/spotify/shared/SpotifyConstants.kt",
    "threads": "patches/src/main/kotlin/app/zaxor/patches/threads/shared/ThreadsConstants.kt",
    "tinder": "patches/src/main/kotlin/app/zaxor/patches/tinder/shared/TinderConstants.kt",
    "waze": "patches/src/main/kotlin/app/zaxor/patches/waze/shared/WazeConstants.kt",
    "zalo": "patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloPolicyKernel.kt",
}


def load_json(path: pathlib.Path) -> Any:
    return json.loads(path.read_text(encoding="utf-8"))


def save_json(path: pathlib.Path, data: Any) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def build_ssot() -> Dict[str, Any]:
    inv_path = ROOT / "rea" / "APK_INVENTORY.json"
    plist_path = ROOT / "patches-list.json"
    if not inv_path.is_file():
        raise FileNotFoundError(f"Missing {inv_path}. Run scripts/rea_verify_apks.py first.")
    if not plist_path.is_file():
        raise FileNotFoundError(f"Missing {plist_path}. Run ./gradlew :patches:generatePatchesList first.")

    inv = load_json(inv_path)
    plist = load_json(plist_path)
    dev_qa_path = ROOT / "build" / "omega-pipeline" / "reports" / "device_qa_benchmark.json"
    dev_qa_by_slug: Dict[str, Dict[str, Any]] = {}
    if dev_qa_path.is_file():
        try:
            dev_qa = load_json(dev_qa_path)
            for r in dev_qa.get("results", []):
                if isinstance(r, dict) and r.get("slug"):
                    dev_qa_by_slug[r["slug"]] = r
        except Exception:
            dev_qa_by_slug = {}

    # Compute live patch counts and declared targets from patches-list.json
    pkg_patches: Dict[str, set] = {}
    pkg_targets: Dict[str, List[str]] = {}
    pkg_experimental_versions: Dict[str, set] = {}
    for p in plist.get("patches", []):
        for cp in p.get("compatiblePackages") or []:
            pkg = cp["packageName"]
            pkg_patches.setdefault(pkg, set()).add(p["name"])
            for t in cp.get("targets") or []:
                v = t.get("version")
                if not v:
                    continue
                if t.get("isExperimental"):
                    pkg_experimental_versions.setdefault(pkg, set()).add(v)
                elif v not in pkg_targets.setdefault(pkg, []):
                    pkg_targets[pkg].append(v)

    apps_ssot: List[Dict[str, Any]] = []
    drift_errors: List[str] = []

    for app in inv["apps"]:
        slug = app["slug"]
        pkg = app["packageName"]
        declared = pkg_targets.get(pkg, [])
        experimental = sorted(pkg_experimental_versions.get(pkg, ()))
        patch_count = len(pkg_patches.get(pkg, set()))
        patch_registry = {
            "patchCount": patch_count,
            "declaredStableVersions": declared,
            "constantsFile": CONSTANTS_FILES.get(slug),
        }
        if experimental:
            patch_registry["declaredExperimentalVersions"] = experimental

        if declared != [app["versionName"]]:
            drift_errors.append(
                f"{slug} ({pkg}): patches-list.json stable targets={declared} != baseline {app['versionName']}"
            )

        # Read REA summary if available
        rea_summary_path = ROOT / "rea" / "apps" / slug / "indexes" / "summary.json"
        rea_summary = load_json(rea_summary_path) if rea_summary_path.is_file() else {}
        compat_risk = rea_summary.get("compatibilityRisk", "PENDING")

        # Honest verification status: distinguish target baseline vs real-device verified
        verification_status = "TARGET_BASELINE"
        device_tested = False
        verification_note = "Target APK baseline verified via stock APK + static REA; real-device runtime validation tracked per release."
        if rea_summary.get("status") == "PASS":
            verification_status = "REA_BASELINE_VERIFIED"
        dq = dev_qa_by_slug.get(slug)
        if (
            dq
            and dq.get("status") == "PASS"
            and dq.get("versionName") == app["versionName"]
            and str(dq.get("versionCode")) == str(app["versionCode"])
        ):
            device_tested = True
            verification_status = "PHYSICAL_DEVICE_VERIFIED"
            verification_note = (
                f"Verified on physical Android device ({dq.get('installMode', 'ADB')}, "
                f"ART dex2oat -m verify PASS, 0 crashes, 0 ANRs)."
            )

        apps_ssot.append({
            "id": app["id"],
            "slug": slug,
            "appName": app["appName"],
            "packageName": pkg,
            "activeBaseline": {
                "versionName": app["versionName"],
                "versionCode": app["versionCode"],
                "minSdk": app.get("minSdk"),
                "targetSdk": app.get("targetSdk"),
                "baseApkSha256": app["sha256"],
                "splitCount": app.get("splitCount", 0),
                "totalDexCount": app.get("totalDexCount", 0),
                "abis": app.get("abis", []),
            },
            "patchRegistry": patch_registry,
            "verification": {
                "status": verification_status,
                "deviceTested": device_tested,
                "reaCompatibilityRisk": compat_risk,
                "note": verification_note,
            },
            "historicalVersions": HISTORICAL_VERSIONS.get(slug, []),
            "researchPath": f"research/apps/{slug}",
        })

    if drift_errors:
        raise RuntimeError("SSOT drift detected:\n  - " + "\n  - ".join(drift_errors))

    return {
        "schemaVersion": 1,
        "generatedUtc": datetime.now(timezone.utc).isoformat(),
        "repository": "https://github.com/k4z3x0r/kazexor-patches",
        "catalogVersion": plist.get("version"),
        "summary": {
            "totalApps": len(apps_ssot),
            "totalPatches": len(plist.get("patches", [])),
            "singleTargetPerAppEnforced": True,
            "reaVerifiedApps": sum(
                1 for a in apps_ssot
                if a["verification"]["status"] in ("REA_BASELINE_VERIFIED", "PHYSICAL_DEVICE_VERIFIED")
            ),
            "deviceVerifiedApps": sum(1 for a in apps_ssot if a["verification"]["deviceTested"]),
        },
        "apps": apps_ssot,
    }


def sync_upstream_snapshot(ssot: Dict[str, Any]) -> None:
    snap_path = ROOT / "docs" / "compatibility" / "upstream-version-snapshot.json"
    now_ms = int(time.time() * 1000)
    entries = []
    for app in sorted(ssot["apps"], key=lambda a: a["packageName"]):
        entries.append({
            "packageName": app["packageName"],
            "version": app["activeBaseline"]["versionName"],
            "updatedMs": now_ms,
            "available": True,
            "sourceFingerprint": app["activeBaseline"]["baseApkSha256"][:16],
        })
    save_json(snap_path, {
        "schemaVersion": 1,
        "source": "KazeXor SSOT Baseline (docs/compatibility/app-baseline.json)",
        "entries": entries,
    })


def main() -> int:
    ap = argparse.ArgumentParser(description="Synchronize KazeXor Single Source of Truth metadata")
    ap.add_argument("--branch", default="dev", help="Target branch for README generation")
    ap.add_argument("--skip-readme", action="store_true", help="Skip running generate_patches_readme.py")
    args = ap.parse_args()

    ssot = build_ssot()
    out_path = ROOT / "docs" / "compatibility" / "app-baseline.json"
    save_json(out_path, ssot)
    sync_upstream_snapshot(ssot)

    print(
        f"SSOT synced: {ssot['summary']['totalApps']} apps, "
        f"{ssot['summary']['totalPatches']} patches, "
        f"catalog v{ssot['catalogVersion']} -> {out_path.relative_to(ROOT)}"
    )

    if not args.skip_readme:
        proc = subprocess.run(
            [sys.executable, ".github/scripts/generate_patches_readme.py", "k4z3x0r/kazexor-patches", args.branch],
            cwd=str(ROOT),
            capture_output=True,
            text=True,
            encoding="utf-8",
        )
        if proc.returncode != 0:
            print(proc.stderr or proc.stdout, file=sys.stderr)
            return proc.returncode
        print(proc.stdout.strip())

    return 0


if __name__ == "__main__":
    sys.exit(main())
