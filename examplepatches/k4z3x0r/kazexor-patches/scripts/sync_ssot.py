#!/usr/bin/env python3
"""
KazeXor Single Source of Truth (SSOT) Synchronizer.

Builds docs/compatibility/app-baseline.json from verified rea/APK_INVENTORY.json
and live patches-list.json, then synchronizes:
  - docs/compatibility/app-baseline.json
  - Store snapshots are written only by upstream_version_watch.mjs
  - README.md, PATCHES.md, banner SVGs, and GitHub issue templates (via generate_patches_readme.py)

"""
from __future__ import annotations

import argparse
import json
import pathlib
import subprocess
import sys
from datetime import datetime, timezone
from typing import Any, Dict, List

from repo_paths import BASELINE, ROOT, exclusions, filtered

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
    "booking": "patches/src/main/kotlin/app/zaxor/patches/booking/BookingPatches.kt",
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
    if not inv.get('apps') or any(a.get('status') != 'PASS' for a in inv['apps']):
        raise ValueError('Refusing to sync failed or empty inventory')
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

    current = {a['packageName']: a for a in load_json(BASELINE)['apps']}
    if len(inv['apps']) != len(pkg_patches) or {a['packageName'] for a in inv['apps']} != set(pkg_patches):
        raise ValueError('Inventory and catalog package sets differ')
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

        if app["versionName"] not in declared:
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

        prior = current.get(pkg, {})
        previous = prior.get('activeBaseline', {})
        same = previous.get('baseApkSha256') == app['sha256']
        split_hashes = {s['fileName']: s['sha256'] for s in app['splits']}
        if slug == 'messenger' and 'split_executorch.apk' not in split_hashes:
            raise ValueError('Missing Messenger executorch split')
        apps_ssot.append({
            **prior,
            "id": app["id"],
            "slug": slug,
            "appName": app["appName"],
            "packageName": pkg,
            "activeBaseline": {
                **(previous if same else {}),
                "splitSha256": split_hashes,
                **({'executorchSha256': split_hashes['split_executorch.apk']} if slug == 'messenger' else {}),
                "versionName": app["versionName"],
                "versionCode": app["versionCode"],
                "minSdk": app.get("minSdk"),
                "targetSdk": app.get("targetSdk"),
                "baseApkSha256": app["sha256"],
                "splitCount": app.get("splitCount", 0),
                "totalDexCount": app.get("totalDexCount", 0),
                "abis": app.get("abis", []),
            },
            "patchRegistry": {**patch_registry, 'constantsFile': prior.get('patchRegistry', {}).get('constantsFile') or patch_registry['constantsFile']},
            "verification": {
                "status": verification_status,
                "deviceTested": device_tested,
                "reaCompatibilityRisk": compat_risk,
                "note": verification_note,
            },
            "historicalVersions": prior.get("historicalVersions", HISTORICAL_VERSIONS.get(slug, [])),
            "researchPath": prior.get("researchPath", f"research/apps/{slug}"),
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
            "singleTargetPerAppEnforced": all(len(v) == 1 for v in pkg_targets.values()),
            "reaVerifiedApps": sum(
                1 for a in apps_ssot
                if a["verification"]["status"] in ("REA_BASELINE_VERIFIED", "PHYSICAL_DEVICE_VERIFIED")
            ),
            "deviceVerifiedApps": sum(1 for a in apps_ssot if a["verification"]["deviceTested"]),
        },
        "apps": apps_ssot,
    }


def check_ssot(ssot, catalog, excluded=frozenset()):
    patches = filtered(catalog['patches'], excluded)
    apps = [a for a in ssot['apps'] if a['packageName'] not in excluded]
    packages = {a['packageName'] for a in apps}
    seen = {c['packageName'] for p in patches for c in p['compatiblePackages'] or []}
    errors = []
    if not packages or len(packages) != len(apps) or packages != seen:
        errors.append(f'Empty, duplicate or mismatched packages: {sorted(packages ^ seen)}')
    if not excluded and (ssot['summary']['totalApps'], ssot['summary']['totalPatches']) != (len(apps), len(patches)):
        errors.append('SSOT summary totals differ from catalog')
    for app in apps:
        pkg = app['packageName']
        entries = [c for p in patches for c in p['compatiblePackages'] or [] if c['packageName'] == pkg]
        registry = app['patchRegistry']
        if len(entries) != registry['patchCount']:
            errors.append(f'{pkg}: patch count differs')
        for experimental, field in [(False, 'declaredStableVersions'), (True, 'declaredExperimentalVersions')]:
            versions = {t['version'] for c in entries for t in c['targets'] if t.get('version')
                        and bool(t.get('isExperimental')) == experimental}
            if versions != set(registry.get(field, [])):
                errors.append(f'{pkg}: {field} differs, catalog={sorted(versions)}')
            if not experimental and app['activeBaseline']['versionName'] not in versions:
                errors.append(f'{pkg}: active version missing from stable targets')
    return errors


def main() -> int:
    ap = argparse.ArgumentParser(description="Synchronize KazeXor Single Source of Truth metadata")
    ap.add_argument("--branch", default="dev", help="Target branch for README generation")
    ap.add_argument("--skip-readme", action="store_true", help="Skip running generate_patches_readme.py")
    ap.add_argument('--check', action='store_true', help='Read-only catalog and baseline comparison')
    ap.add_argument('--exclude-packages', type=exclusions, default=set())
    args = ap.parse_args()
    if args.check:
        errors = check_ssot(load_json(BASELINE), load_json(ROOT / 'patches-list.json'), args.exclude_packages)
        print('\n'.join(errors) if errors else 'SSOT OK')
        return int(bool(errors))
    if args.exclude_packages:
        ap.error('Filtered checks cannot overwrite the full baseline')

    try:
        ssot = build_ssot()
    except (OSError, ValueError, RuntimeError, KeyError) as exc:
        ap.error(str(exc))
    out_path = ROOT / "docs" / "compatibility" / "app-baseline.json"
    errors = check_ssot(ssot, load_json(ROOT / 'patches-list.json'))
    if errors:
        raise ValueError('\n'.join(errors))
    save_json(out_path, ssot)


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
