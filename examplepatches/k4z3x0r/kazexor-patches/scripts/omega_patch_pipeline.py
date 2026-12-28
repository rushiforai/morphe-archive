#!/usr/bin/env python3
# KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
# SPDX-License-Identifier: GPL-3.0-or-later
"""
KazeXor Omega Reproducible APK Input Bundler, Morphe CLI Validator, Patcher & Signer.

Responsibilities:
  1. Verifies each app's stock base.apk SHA-256 against docs/compatibility/app-baseline.json.
  2. Packages deterministic ZIP_STORED .apks split bundles under build/omega-pipeline/inputs/
     whenever split_*.apk files exist alongside base.apk (or uses base.apk directly for single APKs).
  3. Invokes Morphe Desktop CLI (`patch --validate`) with JSON result reporting (`-r`).
  4. Optionally enables the app's Side-by-Side Clone Package patch (`--clone`) for safe non-destructive
     coexistence testing beside stock Play Store installations on physical Android devices.
  5. Runs `zipalign -p 4` alignment verification (or re-aligns + signs with the authorized keystore)
     and verifies v2/v3 APK signatures via `apksigner verify --print-certs`.
  6. Emits machine-readable JSON checkpoint manifests under build/omega-pipeline/reports/.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import time
import zipfile
from datetime import datetime, timezone
from typing import Any, Dict, List, Optional

from repo_paths import ROOT
from anchor_coverage import CONTRACTS, check, digest
SSOT_PATH = ROOT / "docs" / "compatibility" / "app-baseline.json"
PIPELINE_DIR = ROOT / "build" / "omega-pipeline"
INPUTS_DIR = PIPELINE_DIR / "inputs"
OUTPUTS_DIR = PIPELINE_DIR / "outputs"
REPORTS_DIR = PIPELINE_DIR / "reports"
TMP_DIR = PIPELINE_DIR / "tmp"

DEFAULT_MORPHE_JAR = pathlib.Path.home() / ".kazexor" / "tools" / "morphe-desktop-2.7.0-dev.5-all.jar"
DEFAULT_SDK_BUILD_TOOLS = pathlib.Path(os.environ.get("LOCALAPPDATA", "")) / "Android" / "Sdk" / "build-tools" / "36.0.0"
DEFAULT_LOCAL_TEST_KS = pathlib.Path.home() / ".kazexor" / "signing" / "kazexor-local-test.jks"
DEFAULT_LOCAL_TEST_PASS_FILE = pathlib.Path.home() / ".kazexor" / "signing" / "kazexor-local-test.pass"

CLONE_PATCH_NAMES: Dict[str, str] = {
    "warp1111": "WARP Side-by-Side Clone Package",
    "booking": "Booking Isolated Travel Profile",
    "duolingo": "Duolingo Side-by-Side Clone Package",
    "facebook": "Facebook Side-by-Side Clone Package",
    "fblite": "Facebook Lite Side-by-Side Clone Package",
    "maps": "Maps Side-by-Side Clone Package",
    "photos": "Install beside stock Photos (Clone)",
    "instagram": "Instagram Side-by-Side Clone Package",
    "locket": "Locket custom app name",
    "messenger": "Messenger Separate Install",
    "netflix": "Side-by-Side Netflix Clone Package",
    "reddit": "Reddit Side-by-Side Clone Package",
    "soundcloud": "SoundCloud Side-by-Side Clone Package",
    "spotify": "Spotify clone package",
    "threads": "Threads Side-by-Side Clone Package",
    "tinder": "Tinder Side-by-Side Clone Package",
    "waze": "Waze Side-by-Side Clone Package",
    "zalo": "Side-by-side app clone",
}


def sha256_file(path: pathlib.Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def find_latest_mpp() -> pathlib.Path:
    libs_dir = ROOT / "patches" / "build" / "libs"
    candidates = [
        p for p in libs_dir.glob("patches-*.mpp")
        if not p.name.endswith(("-sources.mpp", "-javadoc.mpp"))
    ]
    if not candidates:
        raise FileNotFoundError(f"No compiled patches-*.mpp found in {libs_dir}")
    candidates.sort(key=lambda p: p.stat().st_mtime, reverse=True)
    return candidates[0]


def resolve_clone_patch_name(pkg: str, slug: str) -> Optional[str]:
    if slug in CLONE_PATCH_NAMES:
        return CLONE_PATCH_NAMES[slug]
    plist_path = ROOT / "patches-list.json"
    if plist_path.is_file():
        plist = json.loads(plist_path.read_text(encoding="utf-8"))
        for p in plist.get("patches", []):
            compat = p.get("compatiblePackages") or []
            if any(c.get("packageName") == pkg for c in compat):
                nm = p.get("name", "")
                if "clone" in nm.lower() and not p.get("default", True):
                    return nm
    return None


def prepare_stock_input(app_entry: Dict[str, Any]) -> Dict[str, Any]:
    slug = app_entry["slug"]
    baseline = app_entry["activeBaseline"]
    app_dir = ROOT / "apks" / slug
    base_apk = app_dir / "base.apk"
    if not base_apk.is_file():
        raise FileNotFoundError(f"Missing stock base.apk for {slug}: {base_apk}")

    actual_sha = sha256_file(base_apk)
    expected_sha = baseline["baseApkSha256"]
    if actual_sha.lower() != expected_sha.lower():
        raise RuntimeError(
            f"SHA-256 mismatch on {base_apk}: expected {expected_sha}, got {actual_sha}"
        )

    splits = sorted(p for p in app_dir.glob("split_*.apk") if p.is_file())
    if len(splits) != baseline['splitCount']:
        raise RuntimeError(f'Unexpected split inventory for {slug}')
    if slug == "messenger":
        if [p.name for p in splits] != ["split_executorch.apk"] or sha256_file(splits[0]) != baseline["executorchSha256"]:
            raise RuntimeError("Messenger requires the verified executorch split from the same installation")
    pinned = baseline.get("splitSha256")
    if slug == "booking" and not pinned:
        raise RuntimeError(f"Missing verified {slug} split inventory")
    if pinned is not None:
        if len(splits) != baseline["splitCount"] or {sp.name for sp in splits} != set(pinned):
            raise RuntimeError(f"Unexpected split inventory for {slug}")
        for sp in splits:
            if sha256_file(sp) != pinned[sp.name]:
                raise RuntimeError(f"SHA-256 mismatch on {sp.name}")
    INPUTS_DIR.mkdir(parents=True, exist_ok=True)
    if not splits:
        return {
            "inputPath": base_apk,
            "isSplitBundle": False,
            "splitFiles": [],
            "baseSha256": actual_sha,
        }

    bundle_path = INPUTS_DIR / f"{slug}-{baseline['versionCode']}.apks"
    expected_members = ["base.apk"] + [s.name for s in splits]
    rebuild = pinned is None or not bundle_path.is_file()
    if not rebuild:
        try:
            with zipfile.ZipFile(bundle_path, "r") as zf:
                if sorted(zf.namelist()) != sorted(expected_members):
                    rebuild = True
                elif pinned is not None:
                    for name, digest in {"base.apk": actual_sha, **pinned}.items():
                        with zf.open(name) as member:
                            h = hashlib.sha256()
                            for block in iter(lambda: member.read(1024 * 1024), b""):
                                h.update(block)
                            if h.hexdigest() != digest:
                                rebuild = True
                                break
        except zipfile.BadZipFile:
            rebuild = True

    if rebuild:
        with zipfile.ZipFile(bundle_path, "w", compression=zipfile.ZIP_STORED) as zf:
            zf.write(base_apk, arcname="base.apk")
            for sp in splits:
                zf.write(sp, arcname=sp.name)

    return {
        "inputPath": bundle_path,
        "isSplitBundle": True,
        "splitFiles": [s.name for s in splits],
        "baseSha256": actual_sha,
    }


def align_and_sign_with_local_keystore(
    apk_path: pathlib.Path,
    zipalign_bin: pathlib.Path,
    apksigner_bin: pathlib.Path,
    ks_path: pathlib.Path = DEFAULT_LOCAL_TEST_KS,
    ks_pass_file: pathlib.Path = DEFAULT_LOCAL_TEST_PASS_FILE,
) -> None:
    if not ks_path.is_file() or not ks_pass_file.is_file():
        raise FileNotFoundError("Authorized local test keystore or pass file missing under ~/.kazexor/signing")
    aligned_tmp = apk_path.with_suffix(".aligned.apk")
    if aligned_tmp.exists():
        aligned_tmp.unlink()
    za = subprocess.run(
        [str(zipalign_bin), "-f", "-p", "4", str(apk_path), str(aligned_tmp)],
        capture_output=True,
        text=True,
        timeout=120,
    )
    if za.returncode != 0 or not aligned_tmp.is_file():
        raise RuntimeError(f"zipalign -p 4 failed ({za.returncode}): {za.stderr.strip()[:400]}")
    shutil.move(str(aligned_tmp), str(apk_path))
    idsig = apk_path.with_suffix(apk_path.suffix + ".idsig")
    if idsig.exists():
        idsig.unlink()
    sign = subprocess.run(
        [
            str(apksigner_bin),
            "sign",
            "--v1-signing-enabled", "true",
            "--v2-signing-enabled", "true",
            "--v3-signing-enabled", "true",
            "--ks", str(ks_path),
            "--ks-pass", f"file:{ks_pass_file}",
            str(apk_path),
        ],
        capture_output=True,
        text=True,
        timeout=180,
    )
    if sign.returncode != 0:
        raise RuntimeError(f"apksigner sign failed ({sign.returncode}): {sign.stderr.strip()[:400]}")


def verify_alignment_and_signature(
    apk_path: pathlib.Path,
    zipalign_bin: pathlib.Path,
    apksigner_bin: pathlib.Path,
) -> Dict[str, Any]:
    za = subprocess.run(
        [str(zipalign_bin), "-c", "-p", "4", str(apk_path)],
        capture_output=True,
        text=True,
        timeout=60,
    )
    sig = subprocess.run(
        [str(apksigner_bin), "verify", "--verbose", "--print-certs", str(apk_path)],
        capture_output=True,
        text=True,
        timeout=60,
    )
    cert_sha256 = None
    m = re.search(r"Signer #1 certificate SHA-256 digest:\s*([0-9a-fA-F]+)", sig.stdout)
    if m:
        cert_sha256 = m.group(1).lower()
    v1 = "Verified using v1 scheme (JAR signing): true" in sig.stdout
    v2 = "Verified using v2 scheme (APK Signature Scheme v2): true" in sig.stdout
    v3 = "Verified using v3 scheme (APK Signature Scheme v3): true" in sig.stdout
    return {
        "zipalign4Pass": za.returncode == 0,
        "apksignerPass": sig.returncode == 0,
        "v1Verified": v1,
        "v2Verified": v2,
        "v3Verified": v3,
        "signerCertSha256": cert_sha256,
        "apksignerError": sig.stderr.strip()[:500] if sig.returncode != 0 else None,
    }


def patch_single_app(
    app_entry: Dict[str, Any],
    mpp_path: pathlib.Path,
    morphe_jar: pathlib.Path,
    build_tools: pathlib.Path,
    clone_mode: bool,
    validate: bool,
    extra_enables: List[str],
    extra_disables: List[str],
    timeout_sec: int,
) -> Dict[str, Any]:
    slug = app_entry["slug"]
    pkg = app_entry["packageName"]
    ver = app_entry["activeBaseline"]["versionName"]
    t0 = time.time()

    prep = prepare_stock_input(app_entry)
    OUTPUTS_DIR.mkdir(parents=True, exist_ok=True)
    REPORTS_DIR.mkdir(parents=True, exist_ok=True)
    app_tmp = TMP_DIR / f"{slug}-{'clone' if clone_mode else 'standard'}"
    if app_tmp.exists():
        shutil.rmtree(app_tmp, ignore_errors=True)
    app_tmp.mkdir(parents=True, exist_ok=True)

    mode_tag = "clone" if clone_mode else "standard"
    out_apk = OUTPUTS_DIR / f"{slug}-{mode_tag}-patched.apk"
    morphe_report = REPORTS_DIR / f"{slug}-{mode_tag}-morphe.json"
    if out_apk.exists():
        out_apk.unlink()
    if morphe_report.exists():
        morphe_report.unlink()

    cmd = [
        "java",
        "-Xmx5g",
        "-Dkazexor.anchorCoverage=true",
        "-jar",
        str(morphe_jar),
        "patch",
    ]
    if validate:
        cmd.append("--validate")
    cmd.extend([
        "--save-original=OFF",
        f"-t={app_tmp}",
        f"-o={out_apk}",
        f"-r={morphe_report}",
        f"-p={mpp_path}",
    ])

    clone_patch_used = None
    if clone_mode:
        cp = resolve_clone_patch_name(pkg, slug)
        if cp:
            if slug == "locket":
                cmd.append("-O=clonePackageName=com.locket.Locket.x0r")
            cmd.append(f"-e={cp}")
            clone_patch_used = cp
            if slug == "photos":
                cmd.append("-e=GmsCore / MicroG-RE support")
            if slug == "messenger":
                # Exercise the three opt-in declarations on the isolated QA build only.
                cmd.extend(["-e=Messenger Approximate Location Only", "-e=Messenger Read-only Address Book",
                            "-e=Messenger Advertising ID Opt-out"])

    for en in extra_enables:
        if f"-e={en}" not in cmd:
            cmd.append(f"-e={en}")
    for dis in extra_disables:
        cmd.append(f"-d={dis}")

    cmd.append(str(prep["inputPath"]))

    proc = subprocess.run(
        cmd,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        timeout=timeout_sec,
    )
    shutil.rmtree(app_tmp, ignore_errors=True)

    elapsed = round(time.time() - t0, 2)
    combined_log = (proc.stdout or "") + "\n" + (proc.stderr or "")
    (REPORTS_DIR / f"{slug}-{mode_tag}.log").write_text(combined_log, encoding="utf-8")

    morphe_json = None
    if morphe_report.is_file():
        try:
            morphe_json = json.loads(morphe_report.read_text(encoding="utf-8"))
        except Exception:
            morphe_json = None

    sig_info: Dict[str, Any] = {}
    out_sha256 = None
    out_size = 0
    if out_apk.is_file():
        zipalign_bin = build_tools / ("zipalign.exe" if os.name == "nt" else "zipalign")
        apksigner_bin = build_tools / ("apksigner.bat" if os.name == "nt" else "apksigner")
        if zipalign_bin.is_file() and apksigner_bin.is_file():
            if clone_mode:
                align_and_sign_with_local_keystore(out_apk, zipalign_bin, apksigner_bin)
            sig_info = verify_alignment_and_signature(out_apk, zipalign_bin, apksigner_bin)
            # minSdk < 24 (e.g. minSdk=23) requires v1 JAR MANIFEST.MF in addition to v2/v3
            if not sig_info.get("apksignerPass") and "Missing META-INF/MANIFEST.MF" in (sig_info.get("apksignerError") or ""):
                align_and_sign_with_local_keystore(out_apk, zipalign_bin, apksigner_bin)
                sig_info = verify_alignment_and_signature(out_apk, zipalign_bin, apksigner_bin)
        out_size = out_apk.stat().st_size
        out_sha256 = sha256_file(out_apk)

    output_package = None
    if out_apk.is_file():
        aapt = build_tools / ("aapt2.exe" if os.name == "nt" else "aapt2")
        badging = subprocess.run([str(aapt), "dump", "badging", str(out_apk)],
                                 capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=60)
        match = re.search(r"^package: name='([^']+)'", badging.stdout, re.MULTILINE)
        if badging.returncode == 0 and match:
            output_package = match.group(1)

    # Extract failed patches from Morphe report or stdout/stderr
    failed_steps: List[str] = []
    if isinstance(morphe_json, dict):
        for k in ("failedPatches", "errors"):
            val = morphe_json.get(k)
            if isinstance(val, list):
                failed_steps.extend(str(x) for x in val)
    for line in combined_log.splitlines():
        if any(tok in line for tok in ("PatchException", "SEVERE:", "Failed to apply", "Exception:", "Error:")):
            failed_steps.append(line.strip())

    if not output_package or (not clone_mode and output_package != pkg) or (clone_mode and output_package == pkg):
        failed_steps.append(f'Unexpected output package {output_package!r} for {mode_tag}')

    coverage = {'status': 'NOT_RUN'}
    if out_apk.is_file() and proc.returncode == 0:
        try:
            tool = build_tools / ('dexdump.exe' if os.name == 'nt' else 'dexdump')
            required = {arg[3:] for arg in cmd if arg.startswith('-e=')}
            catalog = json.loads((ROOT / 'patches-list.json').read_bytes())
            required.update(p['name'] for p in catalog['patches'] if p['default'] and p['name'] not in extra_disables
                            and any(cp['packageName'] == pkg and any(t.get('version') in (None, ver)
                                    and not t.get('isExperimental') for t in cp['targets'])
                                    for cp in p['compatiblePackages'] or []))
            coverage = check(app_entry, out_apk, morphe_json, tool, log=combined_log, required=required)
            failed_steps.extend(coverage['errors'])
        except (ValueError, OSError, KeyError, TypeError, zipfile.BadZipFile) as exc:
            coverage = {'status': 'FAIL', 'errors': [str(exc)]}
            failed_steps.append(f'Anchor coverage: {exc}')
    success = (
        coverage['status'] == 'PASS'
        and not failed_steps
        and proc.returncode == 0
        and out_apk.is_file()
        and isinstance(morphe_json, dict)
        and morphe_json.get("success") is True
        and not morphe_json.get("failedPatches")
        and not morphe_json.get("errors")
        and sig_info.get("zipalign4Pass", False)
        and sig_info.get("apksignerPass", False)
    )

    summary = {
        "slug": slug,
        "appName": app_entry["appName"],
        "packageName": pkg,
        "outputPackage": output_package,
        "targetVersion": ver,
        "mode": mode_tag,
        "validateFlag": validate,
        "clonePatchEnabled": clone_patch_used,
        "anchorCoverage": coverage,
        "morpheReportSha256": digest(morphe_report) if morphe_report.is_file() else None,
        "logSha256": digest(REPORTS_DIR / f"{slug}-{mode_tag}.log"),
        "mppArtifact": mpp_path.name,
        "mppSha256": sha256_file(mpp_path),
        "stockSplitSha256": {n: digest(ROOT / 'apks' / slug / n) for n in prep['splitFiles']},
        "stockBaseSha256": prep["baseSha256"],
        "isSplitBundle": prep["isSplitBundle"],
        "splitCount": len(prep["splitFiles"]),
        "exitCode": proc.returncode,
        "status": "PASS" if success else "FAIL",
        "elapsedSec": elapsed,
        "outputApk": out_apk.relative_to(ROOT).as_posix() if out_apk.is_file() else None,
        "outputSizeBytes": out_size,
        "outputSha256": out_sha256,
        "signature": sig_info,
        "failedDiagnostics": failed_steps[:25],
        "timestampUtc": datetime.now(timezone.utc).isoformat(),
    }
    (REPORTS_DIR / f"{slug}-{mode_tag}-summary.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    return summary


def main() -> int:
    ap = argparse.ArgumentParser(description="KazeXor Omega Reproducible Patch, Validate & Sign Pipeline")
    ap.add_argument("--apps", default="all", help="Comma-separated app slugs or 'all'")
    ap.add_argument("--mpp", type=pathlib.Path, help="Explicit .mpp bundle path (defaults to latest in patches/build/libs)")
    ap.add_argument("--morphe-jar", type=pathlib.Path, default=DEFAULT_MORPHE_JAR)
    ap.add_argument("--build-tools", type=pathlib.Path, default=DEFAULT_SDK_BUILD_TOOLS)
    ap.add_argument("--clone", action="store_true", help="Enable the app's Side-by-Side Clone Package patch")
    ap.add_argument("--no-validate", action="store_true", help="Skip --validate flag")
    ap.add_argument("--enable", action="append", default=[], help="Extra patch name to enable")
    ap.add_argument("--disable", action="append", default=[], help="Patch name to disable")
    ap.add_argument("--timeout", type=int, default=420, help="Per-app timeout in seconds")
    ap.add_argument('--coverage-profile', action='store_true', help='Enable the registered reference patch set')
    args = ap.parse_args()

    ssot = json.loads(SSOT_PATH.read_text(encoding="utf-8"))
    mpp_path = args.mpp if args.mpp else find_latest_mpp()
    if not mpp_path.is_file():
        print(f"ERROR: MPP bundle not found: {mpp_path}", file=sys.stderr)
        return 1
    if not args.morphe_jar.is_file():
        print(f"ERROR: Morphe CLI JAR not found: {args.morphe_jar}", file=sys.stderr)
        return 1

    apps_by_slug = {a["slug"]: a for a in ssot["apps"]}
    if args.apps.strip().lower() == "all":
        selected = [a["slug"] for a in ssot["apps"]]
    else:
        selected = [s.strip() for s in args.apps.split(",") if s.strip()]
        unknown = [s for s in selected if s not in apps_by_slug]
        if unknown:
            print(f"ERROR: Unknown app slugs: {unknown}", file=sys.stderr)
            return 1

    if not selected or len(selected) != len(set(selected)):
        ap.error('Empty or duplicate app selection')
    print(f"[OMEGA PIPELINE] MPP={mpp_path.name} | mode={'clone' if args.clone else 'standard'} | validate={not args.no_validate} | apps={len(selected)}")
    results = []
    failures = 0
    for idx, slug in enumerate(selected, 1):
        app_entry = apps_by_slug[slug]
        print(f"  [{idx:02d}/{len(selected):02d}] Patching {app_entry['appName']} ({app_entry['activeBaseline']['versionName']})...", flush=True)
        (REPORTS_DIR / f"{slug}-{'clone' if args.clone else 'standard'}-summary.json").unlink(missing_ok=True)
        try:
            enables = list(args.enable)
            if args.coverage_profile:
                profile = json.loads(CONTRACTS.read_bytes())[app_entry['packageName']]
                profile = profile.get('versions', {}).get(app_entry['activeBaseline']['versionName'], profile)
                enables = sorted(set(enables) | set(profile['requiredPatches']))
            res = patch_single_app(
                app_entry=app_entry,
                mpp_path=mpp_path,
                morphe_jar=args.morphe_jar,
                build_tools=args.build_tools,
                clone_mode=args.clone,
                validate=not args.no_validate,
                extra_enables=enables,
                extra_disables=args.disable,
                timeout_sec=args.timeout,
            )
        except Exception as exc:
            res = {
                "slug": slug,
                "appName": app_entry["appName"],
                "status": "FAIL",
                "failedDiagnostics": [str(exc)],
            }
        results.append(res)
        if res["status"] == "PASS":
            print(
                f"        -> PASS ({res['elapsedSec']}s, {res['outputSizeBytes'] / (1024*1024):.1f} MiB, "
                f"zipalign={res['signature'].get('zipalign4Pass')}, cert={str(res['signature'].get('signerCertSha256'))[:12]})",
                flush=True,
            )
        else:
            failures += 1
            print(f"        -> FAIL: {res.get('failedDiagnostics', [])[:4]}", flush=True)

    REPORTS_DIR.mkdir(parents=True, exist_ok=True)
    roll_path = REPORTS_DIR / f"batch-{'clone' if args.clone else 'standard'}-report.json"
    roll_path.write_text(json.dumps({"results": results}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"[OMEGA PIPELINE] Completed: {len(results) - failures}/{len(results)} PASS, {failures} FAIL -> {roll_path.relative_to(ROOT)}")
    return 0 if failures == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
