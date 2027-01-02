#!/usr/bin/env python3
"""Fast reconnaissance for a new app version before patching it.

Usage:
    scripts/triage-apk.py [--app <slug>] [--deep] [--json] <apk-or-bundle>

Accepts an APK, XAPK, APKM, APKS, or a directory of split APKs.  It reports:
  * package/version/ABIs and whether an x86_64 split exists (for StrawDroid),
  * PairIP markers (manifest application, libpairipcore.so, VM assets, VMRunner),
  * existing patch support and persistent artifacts under dist/<app>/,
  * a short next-step checklist and the PairIP timebox reminder.

This is deliberately offline, fast, and dependency-light.  It does not patch
anything.  Run it before writing patch code or custom tooling.
"""

from __future__ import annotations

import argparse
import io
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pairip_common  # noqa: E402

REPO = Path(__file__).resolve().parent.parent
PAIRIP_MARKERS = {
    "Application": b"Lcom/pairip/application/Application;",
    "StartupLauncher": b"Lcom/pairip/StartupLauncher;",
    "VMRunner": b"Lcom/pairip/VMRunner;",
    "SignatureCheck": b"Lcom/pairip/SignatureCheck;",
    "LicenseClient": b"Lcom/pairip/licensecheck/LicenseClient;",
}
PAIRIP_ASSET_MAGIC = b"\x00IAP"
DEX_RE = re.compile(r"^classes\d*\.dex$")


def run(cmd: list[str], *, timeout: int = 30) -> subprocess.CompletedProcess[str] | None:
    try:
        return subprocess.run(
            cmd, capture_output=True, text=True, timeout=timeout, check=False
        )
    except (OSError, subprocess.TimeoutExpired):
        return None


def scan_apk_zip(zf: zipfile.ZipFile, state: dict) -> bool:
    """Scan one APK zip in place. Returns True if it has classes*.dex."""
    has_dex = False
    for info in zf.infolist():
        name = info.filename
        if DEX_RE.match(name):
            has_dex = True
            try:
                data = zf.read(name)
            except (KeyError, OSError, zipfile.BadZipFile):
                continue
            for label, marker in PAIRIP_MARKERS.items():
                if marker in data:
                    state["dex_markers"][label] = state["dex_markers"].get(label, 0) + 1
            if b"Lcom/pairip/" in data:
                state["pairip_dex_count"] += 1
        elif name.startswith("lib/") and name.endswith(".so"):
            parts = name.split("/")
            if len(parts) >= 3:
                abi, lib = parts[1], parts[2]
                state["abis"].add(abi)
                state["libs"][abi] = state["libs"].get(abi, 0) + 1
                if lib == "libpairipcore.so":
                    state["pairipcore_abis"].add(abi)
        elif name.startswith("assets/") and not name.endswith("/"):
            try:
                if info.file_size >= len(PAIRIP_ASSET_MAGIC) + 1:
                    with zf.open(info) as fh:
                        head = fh.read(len(PAIRIP_ASSET_MAGIC) + 1)
                        if (
                            len(head) == len(PAIRIP_ASSET_MAGIC) + 1
                            and head[:4] == PAIRIP_ASSET_MAGIC
                            and 1 <= head[4] <= 9
                        ):
                            state["pairip_assets"] += 1
                            state["pairip_asset_versions"].add(head[4])
            except (KeyError, OSError, zipfile.BadZipFile):
                pass
    return has_dex


def scan_apk_bytes(data: bytes, state: dict) -> bool:
    try:
        with zipfile.ZipFile(io.BytesIO(data)) as zf:
            return scan_apk_zip(zf, state)
    except zipfile.BadZipFile:
        return False


def parse_aapt2(base_file: Path) -> dict:
    result: dict = {}
    aapt2 = shutil.which("aapt2")
    if not aapt2:
        return result
    badging = run([aapt2, "dump", "badging", str(base_file)])
    if badging and badging.returncode == 0:
        out = badging.stdout
        m = re.search(
            r"package: name='([^']*)'(?: versionCode='([^']*)')?(?: versionName='([^']*)')?",
            out,
        )
        if m:
            result["package"] = m.group(1)
            result["version_code"] = m.group(2) or ""
            result["version_name"] = m.group(3) or ""
        m = re.search(r"^application-label:'([^']*)'$", out, re.M)
        if m:
            result["label"] = m.group(1)
        m = re.search(r"^minSdkVersion:'([^']*)'$", out, re.M)
        if m:
            result["min_sdk"] = m.group(1)
        m = re.search(r"^native-code:(.*)$", out, re.M)
        if m:
            result["native_code"] = re.findall(r"'([^']+)'", m.group(1))
        m = re.search(r"^launchable-activity: name='([^']*)'", out, re.M)
        if m:
            result["launchable_activity"] = m.group(1)
    xmltree = run([aapt2, "dump", "xmltree", "--file", "AndroidManifest.xml", str(base_file)])
    if xmltree and xmltree.returncode == 0:
        lines = xmltree.stdout.splitlines()
        in_app = False
        for line in lines:
            stripped = line.strip()
            if stripped.startswith("E: "):
                in_app = stripped.startswith("E: application")
                continue
            if in_app and "android:name(" in stripped:
                m = re.search(r'="([^"]+)"', stripped)
                if m:
                    result["application_class"] = m.group(1)
                    break
    return result


def parse_bundle_metadata(outer: zipfile.ZipFile) -> dict:
    """Read XAPK manifest.json / APKM info.json when present."""
    result: dict = {}
    names = outer.namelist()
    for candidate in ("manifest.json", "info.json"):
        if candidate not in names:
            continue
        try:
            data = json.loads(outer.read(candidate))
        except (KeyError, ValueError, OSError):
            continue
        result["metadata_file"] = candidate
        result["package"] = (
            data.get("package_name") or data.get("pname") or result.get("package") or ""
        )
        result["version_name"] = (
            data.get("version_name")
            or data.get("release_version")
            or result.get("version_name")
            or ""
        )
        result["version_code"] = str(
            data.get("version_code")
            or data.get("versioncode")
            or result.get("version_code")
            or ""
        )
        result["label"] = (
            data.get("name") or data.get("apk_title") or data.get("app_name") or ""
        )
        break
    return result


def load_apk_input(path: Path):
    """Yield (label, bytes-or-None, base_path-or-None) for an APK or bundle."""
    if path.is_dir():
        apks = sorted(p for p in path.iterdir() if p.is_file() and p.suffix.lower() == ".apk")
        return "directory", apks, None
    with zipfile.ZipFile(path) as zf:
        inner = [
            n
            for n in zf.namelist()
            if not n.endswith("/") and n.lower().endswith(".apk") and n != path.name
        ]
        if not inner:
            return "apk", [path], None
        metadata = parse_bundle_metadata(zf)
        base_name = None
        if metadata.get("metadata_file") == "manifest.json":
            try:
                mx = json.loads(zf.read("manifest.json"))
                for item in mx.get("split_apks", []):
                    if item.get("id") == "base":
                        base_name = item.get("file")
                        break
            except (KeyError, ValueError, OSError):
                pass
    return "bundle", inner, (str(path), metadata, base_name)


def find_base_name(inner_names: list[str], explicit: str | None, outer_path: str | None) -> str | None:
    if explicit and explicit in inner_names:
        return explicit
    for name in inner_names:
        base = os.path.basename(name)
        if base == "base.apk":
            return name
    scored = []
    for name in inner_names:
        base = os.path.basename(name)
        score = 0
        if base.startswith("config.") or base.startswith("split_"):
            score -= 10
        if "base" in base.lower():
            score += 5
        try:
            src = outer_path
            if outer_path:
                with zipfile.ZipFile(outer_path) as oz:
                    with zipfile.ZipFile(io.BytesIO(oz.read(name))) as iz:
                        files = iz.namelist()
                        if "AndroidManifest.xml" in files:
                            score += 3
                        if any(DEX_RE.match(f) for f in files):
                            score += 5
            else:
                score += 1
        except (OSError, KeyError, zipfile.BadZipFile):
            pass
        scored.append((score, name))
    scored.sort(key=lambda pair: (-pair[0], pair[1]))
    return scored[0][1] if scored else None


def find_constant_file_for_package(package: str) -> tuple[str | None, Path | None]:
    if not package:
        return None, None
    root = REPO / "patches/src/main/kotlin/io/github/slyakotdev/patches"
    for const in sorted(root.glob("*/shared/Constants.kt")):
        try:
            text = const.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue
        if re.search(r'packageName\s*=\s*"' + re.escape(package) + r'"', text):
            return const.parents[1].name, const
    return None, None


def supported_versions(const_file: Path | None) -> list[str]:
    if not const_file:
        return []
    try:
        text = const_file.read_text(encoding="utf-8", errors="ignore")
    except OSError:
        return []
    return re.findall(r'AppTarget\(\s*version\s*=\s*"([^"]+)"', text, re.S)


def inspect_dist(app_slug: str | None, version: str | None) -> dict:
    info: dict = {"dir": None, "slug": app_slug, "files": [], "captures": [], "decompiled": []}
    if not app_slug:
        return info
    resolved_slug, d = pairip_common.find_dist_dir(REPO, app_slug)
    info["slug"] = resolved_slug or app_slug
    info["dir"] = str(d) if d else str(REPO / "dist" / app_slug)
    if not d or not d.is_dir():
        return info
    for p in sorted(d.iterdir()):
        if p.is_file():
            info["files"].append({"name": p.name, "size": p.stat().st_size})
        elif p.is_dir():
            if "capture" in p.name.lower() or any(p.glob("fields*.json")):
                info["captures"].append(p.name)
            if p.name == "decompiled":
                for v in sorted(p.iterdir()):
                    if v.is_dir():
                        info["decompiled"].append(v.name)
    return info


def guess_app_slug(input_path: Path, package: str, explicit: str | None) -> str | None:
    if explicit:
        return explicit
    try:
        rel = input_path.resolve().relative_to(REPO.resolve())
        parts = rel.parts
        if len(parts) >= 2 and parts[0] == "dist":
            return parts[1]
    except (ValueError, OSError):
        pass
    slug, _ = find_constant_file_for_package(package)
    return slug


def deep_scan(apktool_dir: Path, state: dict) -> dict:
    result: dict = {"apktool_dir": str(apktool_dir)}
    t0 = time.time()
    holders = pairip_common.find_holder_classes(apktool_dir)
    result["holder_classes"] = len(holders)
    result["holder_fields"] = sum(len(v) for v in holders.values())
    result["holder_scan_seconds"] = round(time.time() - t0, 2)
    # Count smali files containing VMRunner.invoke (virtualized methods).
    hits = 0
    rg = shutil.which("rg")
    if rg:
        proc = run(
            [
                rg,
                "-l",
                "--glob",
                "*.smali",
                r"Lcom/pairip/VMRunner;->invoke",
                str(apktool_dir),
            ],
            timeout=60,
        )
        if proc and proc.returncode in (0, 1):
            hits = len([line for line in proc.stdout.splitlines() if line.strip()])
    else:
        for smali_dir in pairip_common.find_smali_dirs(apktool_dir):
            for dirpath, _dirs, files in os.walk(smali_dir):
                for fn in files:
                    if not fn.endswith(".smali"):
                        continue
                    try:
                        if "Lcom/pairip/VMRunner;->invoke" in Path(dirpath, fn).read_text(
                            encoding="utf-8", errors="ignore"
                        ):
                            hits += 1
                    except OSError:
                        pass
    result["vmrunner_invoke_files"] = hits
    return result


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Triage an APK/XAPK/APKM before developing patches for it."
    )
    parser.add_argument("input", help="APK, XAPK, APKM, APKS, or a directory of split APKs")
    parser.add_argument("--app", help="app slug under patches/.../ and dist/ (auto-detected)")
    parser.add_argument(
        "--deep",
        action="store_true",
        help="scan the decompiled apktool tree for PairIP holders / VMRunner sites",
    )
    parser.add_argument("--json", action="store_true", help="machine-readable output")
    args = parser.parse_args()

    input_path = Path(args.input).expanduser()
    if not input_path.exists():
        print(f"ERROR: not found: {input_path}", file=sys.stderr)
        return 2
    input_path = input_path.resolve()

    state = {
        "abis": set(),
        "libs": {},
        "pairipcore_abis": set(),
        "dex_markers": {},
        "pairip_dex_count": 0,
        "pairip_assets": 0,
        "pairip_asset_versions": set(),
        "apk_count": 0,
        "base_name": None,
    }
    temp_dir = tempfile.TemporaryDirectory(prefix="triage-apk-")
    try:
        kind, items, outer_info = load_apk_input(input_path)
        meta: dict = {}
        if kind == "apk":
            state["apk_count"] = 1
            with zipfile.ZipFile(input_path) as zf:
                scan_apk_zip(zf, state)
            base_file = input_path
            meta = parse_aapt2(base_file)
        elif kind == "directory":
            state["apk_count"] = len(items)
            for p in items:
                try:
                    with zipfile.ZipFile(p) as zf:
                        scan_apk_zip(zf, state)
                except zipfile.BadZipFile:
                    continue
            base_name = find_base_name([p.name for p in items], None, None)
            base_file = next((p for p in items if p.name == base_name), items[0])
            meta = parse_aapt2(base_file)
        else:
            outer_path, metadata, explicit_base = outer_info
            meta.update(metadata)
            with zipfile.ZipFile(outer_path) as outer:
                inner_names = items
                state["apk_count"] = len(inner_names)
                base_name = find_base_name(inner_names, explicit_base, outer_path)
                state["base_name"] = base_name
                base_bytes = outer.read(base_name) if base_name else None
                for name in inner_names:
                    try:
                        data = outer.read(name)
                    except (KeyError, OSError):
                        continue
                    scan_apk_bytes(data, state)
            if base_bytes is not None:
                base_file = Path(temp_dir.name) / "base.apk"
                base_file.write_bytes(base_bytes)
                aapt_meta = parse_aapt2(base_file)
                # aapt2 is authoritative for package/version when available.
                aapt_meta = {k: v for k, v in aapt_meta.items() if v not in ("", None)}
                meta.update(aapt_meta)
            else:
                meta.setdefault("package", "")
                meta.setdefault("version_name", "")

        package = meta.get("package") or ""
        version = meta.get("version_name") or ""
        version_code = str(meta.get("version_code") or "")
        application_class = meta.get("application_class") or ""
        markers = dict(sorted(state["dex_markers"].items()))
        pairip_core_present = bool(state["pairipcore_abis"])
        manifest_pairip = "pairip" in application_class.lower()
        pairip_detected = bool(markers) or pairip_core_present or state["pairip_assets"] > 0 or manifest_pairip

        app_slug = guess_app_slug(input_path, package, args.app)
        const_slug, const_file = find_constant_file_for_package(package)
        if app_slug and not const_file:
            # If --app was given, still locate its Constants.kt by folder.
            candidate = (
                REPO
                / "patches/src/main/kotlin/io/github/slyakotdev/patches"
                / app_slug
                / "shared/Constants.kt"
            )
            if candidate.is_file():
                const_file = candidate
        if not app_slug:
            app_slug = const_slug
        versions = supported_versions(const_file)
        dist = inspect_dist(app_slug, version)
        dist_slug = dist.get("slug") or app_slug
        dist_dir = Path(dist["dir"]) if dist.get("dir") else None

        # Deep smali scan or existing capture summary.
        deep: dict | None = None
        decompiled_dir = None
        apktool_dir = None
        if dist_dir and version:
            candidate = dist_dir / "decompiled" / version / "apktool"
            if candidate.is_dir():
                apktool_dir = candidate
                decompiled_dir = candidate.parent
        if args.deep and apktool_dir:
            deep = deep_scan(apktool_dir, state)

        captures = []
        x86_capture_hints: list[str] = []
        for cap_name in dist.get("captures", []):
            cap_dir = (dist_dir / cap_name) if dist_dir else None
            if not cap_dir or not cap_dir.is_dir():
                continue
            for item in sorted(cap_dir.iterdir()):
                low = item.name.lower()
                if version and not (
                    pairip_common.version_in_name(version, cap_name)
                    or pairip_common.version_in_name(version, item.name)
                ):
                    continue
                if "x86_64" in low or ("trashbox" in low and low.endswith((".xapk", ".apkm", ".apks"))):
                    x86_capture_hints.append(str(item.relative_to(REPO)))
            for f in sorted(cap_dir.glob("fields*.json")):
                try:
                    data = json.loads(f.read_text(encoding="utf-8"))
                except (OSError, ValueError):
                    continue
                fields = 0
                nulls = 0
                if isinstance(data, dict):
                    for entry in data.values():
                        if not isinstance(entry, dict):
                            continue
                        fields += int(entry.get("count", 0))
                        nulls += int(entry.get("nulls", 0))
                captures.append(
                    {
                        "path": str(f),
                        "dir": cap_name,
                        "classes": len(data) if isinstance(data, dict) else 0,
                        "fields": fields,
                        "nulls": nulls,
                        "size": f.stat().st_size,
                    }
                )

        patched_apks = [
            f["name"]
            for f in dist.get("files", [])
            if "patched" in f["name"].lower() and f["name"].lower().endswith(".apk")
        ]
        version_patched_apks = (
            [name for name in patched_apks if pairip_common.version_in_name(version, name)]
            if version
            else list(patched_apks)
        )
        abis = sorted(state["abis"])
        x86_64 = "x86_64" in state["abis"]

        if pairip_detected:
            passed_captures = [
                c
                for c in captures
                if c["classes"] > 0
                and c["fields"] > 0
                and c["nulls"] == 0
                and (
                    not version
                    or pairip_common.version_in_name(version, c["dir"])
                    or pairip_common.version_in_name(version, Path(c["path"]).name)
                )
            ]
            steps = [
                "Read docs/pairip-patching.md before writing patch code or custom tooling.",
            ]
            if apktool_dir:
                steps.append(
                    f"Reuse existing apktool tree at {apktool_dir.relative_to(REPO)}"
                    + ("" if deep else " (run with --deep to count holders and VMRunner sites).")
                )
            else:
                steps.append(
                    "Decompile to dist/<app>/decompiled/<version>/apktool (one decompiler at a time, capped heap)."
                )
            if passed_captures:
                cap0 = passed_captures[0]
                steps.append(
                    f"Reuse existing capture: {cap0['path']} "
                    f"({cap0['classes']} classes, {cap0['fields']} fields, 0 nulls)."
                )
            else:
                if not x86_64:
                    if x86_capture_hints:
                        steps.append(
                            "No x86_64 libs in this bundle, but existing capture bundle(s) found: "
                            + ", ".join(x86_capture_hints[:3])
                            + ". Prefer those on StrawDroid."
                        )
                    else:
                        steps.append(
                            "No x86_64 libs in this bundle: check for a multi-ABI XAPK/APKM or capture bundle "
                            "under dist/<app>/ (e.g. an APKPure/Trashbox x86_64 bundle) before falling back to "
                            "the established arm64-only workaround or a real arm64 phone. Do not build a custom "
                            "ARM64 emulator."
                        )
                steps.append(
                    "Capture hidden strings on StrawDroid from the ORIGINAL signed app: "
                    "run scripts/pairip-capture.py --install <original-bundle> --apktool-dir <apktool> "
                    "--output dist/<app>/<version>-capture/fields.json (never Frida spawn; expect >0 classes/fields, 0 nulls)."
                )
            steps.append(
                "Generate PairipStringsData/restorer with scripts/pairip-gen-restorer.py, replace "
                "libpairipcore.so with the no-op stub, reconstruct StartupLauncher/VMRunner/virtualized "
                "methods (previous version + runtime trace), then verify 'Restored N PairIP strings' + boot on StrawDroid."
            )
            steps.append(
                "Timebox: after 2 failed attempts on one hypothesis or ~60-90 min without a new "
                "artifact, stop, write the checkpoint, and change approach (no custom emulator/VM "
                "without user approval)."
            )
        else:
            steps = [
                "No PairIP markers. Follow UPDATE.md section 4.2: pick a prior decompiled reference, "
                "write/update fingerprints, run scripts/try-new-version.sh --build, then verify on StrawDroid.",
                "Regenerate patches-list/README/PATCHES tables, rebuild with ./gradlew buildAndroid last, "
                "and test the exact deliverable APK.",
            ]

        report = {
            "input": str(input_path),
            "kind": kind,
            "package": package,
            "version_name": version,
            "version_code": version_code,
            "label": meta.get("label", ""),
            "application_class": application_class,
            "min_sdk": meta.get("min_sdk", ""),
            "launchable_activity": meta.get("launchable_activity", ""),
            "abis": abis,
            "x86_64": x86_64,
            "lib_counts": dict(sorted(state["libs"].items())),
            "pairip": {
                "detected": pairip_detected,
                "manifest_application": manifest_pairip,
                "libpairipcore_abis": sorted(state["pairipcore_abis"]),
                "vm_assets": state["pairip_assets"],
                "vm_asset_versions": sorted(state["pairip_asset_versions"]),
                "dex_markers": markers,
            },
            "app_slug": app_slug,
            "dist_slug": dist_slug,
            "constants_file": str(const_file.relative_to(REPO)) if const_file else None,
            "supported_versions": versions,
            "supported": bool(version and version in versions),
            "dist": dist,
            "patched_apks": patched_apks,
            "version_patched_apks": version_patched_apks,
            "decompiled_apktool": str(apktool_dir.relative_to(REPO)) if apktool_dir else None,
            "deep": deep,
            "captures": captures,
            "next_steps": steps,
        }

        if args.json:
            print(json.dumps(report, indent=2, sort_keys=True))
            return 0

        print("== APK ==")
        print(f"  input:      {input_path}")
        print(f"  package:    {package or '?'}  version: {version or '?'} (code {version_code or '?'})")
        if meta.get("label"):
            print(f"  label:      {meta['label']}")
        if application_class:
            print(f"  app class:  {application_class}")
        print(
            f"  abis:       {', '.join(abis) if abis else '(none)'}"
            f"  [x86_64 for StrawDroid: {'yes' if x86_64 else 'no'}]"
        )
        print("")
        print("== PairIP ==")
        if pairip_detected:
            print("  detected:   YES")
            if state["pairipcore_abis"]:
                print(f"  libpairipcore.so: {', '.join(sorted(state['pairipcore_abis']))}")
            if state["pairip_assets"]:
                ver_str = ", ".join(f"v{v}" for v in sorted(state["pairip_asset_versions"]))
                print(f"  VM asset blobs (00 49 41 50 {ver_str}): {state['pairip_assets']}")
            if markers:
                print("  dex markers: " + ", ".join(f"{k}({v} dex)" for k, v in markers.items()))
            if application_class:
                print(f"  manifest application: {application_class}")
        else:
            print("  detected:   no")
        print("")
        print("== Repo support / artifacts ==")
        print(f"  app slug:   {app_slug or '(unknown)'}")
        if const_file:
            print(f"  constants:  {const_file.relative_to(REPO)}")
        print(
            f"  versions:   {', '.join(versions) if versions else '(no Constants.kt targets found)'}"
            + (f"  [supports {version}: yes]" if report["supported"] else "  [current version not in targets]" if version else "")
        )
        if decompiled_dir:
            print(f"  decompiled: {decompiled_dir.relative_to(REPO)}")
        else:
            print("  decompiled: (not in dist/<app>/decompiled/<version>/)")
        if dist.get("dir"):
            if dist.get("files"):
                print(f"  dist files: {len(dist['files'])} in dist/{dist_slug}/")
            if patched_apks:
                print(f"  patched APKs: {len(patched_apks)} " + ", ".join(patched_apks[:4]) + (" ..." if len(patched_apks) > 4 else ""))
                if len(version_patched_apks) > 1:
                    print(
                        f"  WARNING: {len(version_patched_apks)} *_patched*.apk files for {version or 'this app'}; "
                        "delete/rename stale ones before handing one to the user."
                    )
            if dist.get("decompiled"):
                print("  decompiled versions: " + ", ".join(dist["decompiled"]))
            if dist.get("captures"):
                print("  capture dirs: " + ", ".join(dist["captures"]))
        for cap in captures:
            print(
                f"  capture: {cap['path']} ({cap['classes']} classes, {cap['fields']} fields, {cap['nulls']} nulls)"
            )
        if deep:
            print(
                f"  PairIP holders: {deep['holder_classes']} classes, {deep['holder_fields']} fields"
                f" ({deep['holder_scan_seconds']}s); VMRunner invoke files: {deep['vmrunner_invoke_files']}"
            )
        elif apktool_dir:
            print("  (run with --deep to count PairIP holders in the decompiled smali)")
        print("")
        print("== Next steps ==")
        for i, step in enumerate(steps, 1):
            print(f"  {i}. {step}")
        if len(version_patched_apks) > 1:
            print("")
            print("  Stale-artifact guard: keep one canonical dist/<app>/<App>_<ver>_patched_<bundle>.apk plus .sha256.")
        return 0
    finally:
        temp_dir.cleanup()


if __name__ == "__main__":
    sys.exit(main())
