#!/usr/bin/env python3
"""
Cross-platform Discord Android upgrade workbench for Bettercord.

Supports Windows and Unix shells with zero external native tooling dependencies:
  --unpack <path.apkm>              Extract base.apk + assets/index.android.bundle into work/new/
  --diff [bundle_path]              Compare bundle against pinned HbcPrelude/HbcPrivacy/Metro targets
                                    and write work/upgrade_report.json
  --apply-metro-map [report.json]   Remap moved Metro module IDs across JS, scripts & tests
                                    (use --dry-run to preview or --apply to write & stitch)
  --emit-privacy-kt [bundle_path]   Locate HbcPrivacy targets in bundle (compact or expanded) and
                                    emit HbcPrivacy.kt / privacy_targets.py entries (--apply writes)
  --dex-audit [base.apk]            Verify reflection & DEX descriptors in patches/ & extensions/
  --dex-report [base.apk]           Scan base.apk classes*.dex for Discord/R8 anchor strings
  --version-audit                   Report all Discord target version/code occurrences across repo
    --bump <ver> <code> --apply     Update Discord target version & versionCode across all targets
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
WORK_NEW = ROOT / "work" / "new"
DEFAULT_BUNDLE = WORK_NEW / "assets" / "index.android.bundle"
DEFAULT_APK = WORK_NEW / "base.apk"
DEFAULT_REPORT = ROOT / "work" / "upgrade_report.json"

sys.path.insert(0, str(HERE))
from hbc import Bundle  # noqa: E402
from privacy_targets import G as PRIVACY_GROUPS  # noqa: E402
from port_check import BOOTSTRAP_MODULES  # noqa: E402


# Context patterns where Metro module IDs appear safely (never touches icons/timeouts/timestamps).
METRO_CONTEXT_PATTERNS = [
    (re.compile(r"(?<![\w.])(?:inspectedExport|serverStore|serverModule|bcIcon|rowIcon|bettercordIcon|global\.__r|x)\(\s*(\d{2,5})\b"), 1),
    (re.compile(r'\b(?:link|linkRow)\([^;\n]*?,\s*(\d{2,5})\s*,\s*"[A-Za-z0-9_]+Icon"'), 1),
    (re.compile(r'iconId\s*:\s*(\d{2,5})(?=[^}\n]*"[A-Za-z0-9_]+Icon")'), 1),
    (re.compile(r'\b(\d{2,5})\s*,\s*"[A-Za-z0-9_]+Icon"'), 1),
    (re.compile(r"\btargetModules\[\s*(\d{2,5})\s*\]"), 1),
    (re.compile(r"\bid\s*[!=]==?\s*(\d{2,5})\b"), 1),
    (re.compile(r"\bcase\s+(\d+)\s*:"), 1),
]
SELECT_LIST_RE = re.compile(r"(selectModules\(\s*\[|INSTRUMENTED_MODULES\s*=\s*new\s+Set\(\s*\[)([^\]]+)(\]\s*\)?)")
HIDE_HOOKED_RE = re.compile(r"(const\s+HIDE_HOOKED\s*=\s*\{)([^}]+)(\})")
TERNARY_EXPORT_RE = re.compile(r"((?:inspectedExport|bcIcon|rowIcon)\([^)]*?\?)([^)]+)(\))")


def _parse_discord_target() -> tuple[str, str]:
    dp = ROOT / "patches/src/main/kotlin/app/bettercord/patches/DiscordPatches.kt"
    text = dp.read_text(encoding="utf-8", errors="ignore")
    m_ver = re.search(r'version\s*=\s*"([^"]+)"', text)
    m_code = re.search(r"versionCode\s*=\s*(\d+)", text)
    ver = m_ver.group(1).split(" - ")[0].strip() if m_ver else "unknown"
    code = m_code.group(1) if m_code else "0"
    return ver, code


def cmd_unpack(apkm_path: Path) -> int:
    if not apkm_path.is_file():
        print(f"ERROR: APKM/APK not found: {apkm_path}", file=sys.stderr)
        return 1
    WORK_NEW.mkdir(parents=True, exist_ok=True)
    base_apk = DEFAULT_APK
    with zipfile.ZipFile(apkm_path, "r") as zf:
        names = zf.namelist()
        if "base.apk" in names:
            with zf.open("base.apk") as src, open(base_apk, "wb") as dst:
                shutil.copyfileobj(src, dst)
        elif any(n.endswith("AndroidManifest.xml") for n in names):
            shutil.copy2(apkm_path, base_apk)
        else:
            print(f"ERROR: {apkm_path.name} does not contain base.apk or AndroidManifest.xml", file=sys.stderr)
            return 1

    bundle_out = DEFAULT_BUNDLE
    bundle_out.parent.mkdir(parents=True, exist_ok=True)
    stale_cache = bundle_out.with_name(bundle_out.name + ".index.pkl")
    if stale_cache.exists():
        stale_cache.unlink()
    with zipfile.ZipFile(base_apk, "r") as apk_zf:
        if "assets/index.android.bundle" not in apk_zf.namelist():
            print("ERROR: assets/index.android.bundle not found inside base.apk", file=sys.stderr)
            return 1
        with apk_zf.open("assets/index.android.bundle") as src, open(bundle_out, "wb") as dst:
            shutil.copyfileobj(src, dst)

    sha = hashlib.sha256(bundle_out.read_bytes()).hexdigest()
    print(f"Unpacked {apkm_path.name} -> {WORK_NEW}")
    print(f"  base.apk: {base_apk.stat().st_size // 1048576} MB")
    print(f"  index.android.bundle: {bundle_out.stat().st_size // 1048576} MB (sha256={sha})")
    return 0


def cmd_diff(bundle_path: Path, report_path: Path) -> int:
    if not bundle_path.is_file():
        print(f"ERROR: Bundle not found: {bundle_path}. Run --unpack <discord.apkm> first.", file=sys.stderr)
        return 1

    raw = bundle_path.read_bytes()
    bundle_sha256 = hashlib.sha256(raw).hexdigest()
    B = Bundle(str(bundle_path))
    h = B.h
    b = h.b
    f0 = h.func(0)
    g0_sha256 = hashlib.sha256(b[f0["offset"]:f0["offset"] + f0["size"]]).hexdigest()

    def find_str_id(target: str) -> int | None:
        for i in range(h.h["stringCount"]):
            if h.string(i) == target:
                return i
        return None

    constants = {
        "ORIGINAL_SHA256": bundle_sha256,
        "FUNCTION_COUNT": h.h["functionCount"],
        "GLOBAL_OFFSET": f0["offset"],
        "GLOBAL_SIZE": f0["size"],
        "GLOBAL_SHA256": g0_sha256,
        "JOIN_ID": find_str_id("join"),
        "EVAL_ID": find_str_id("eval"),
        "PROMISE_ID": find_str_id("Promise"),
        "RESOLVE_ID": find_str_id("resolve"),
        "EMPTY_STRING_ID": find_str_id(""),
        "frame": f0["frame"],
        "reads": f0["read"],
        "flags": f"0x{f0['flags']:02x}",
    }

    paths = B.paths()
    path_to_mid: dict[str, int] = {}
    for mid, p in paths.items():
        path_to_mid[p] = mid
        path_to_mid[os.path.basename(p)] = mid

    metro_map: dict[str, int] = {}
    unresolved_metro: list[dict] = []
    verified_metro = 0

    for mid, path_hint, exports, desc in BOOTSTRAP_MODULES:
        actual_path = paths.get(mid)
        if mid in B.modules:
            mstrings = B.strs(mid, deep=True)
            if all(e in mstrings for e in exports) and (path_hint is None or actual_path is None or actual_path == path_hint):
                verified_metro += 1
                continue
        candidate = None
        if path_hint and path_hint in path_to_mid:
            candidate = path_to_mid[path_hint]
        elif path_hint and os.path.basename(path_hint) in path_to_mid:
            candidate = path_to_mid[os.path.basename(path_hint)]
        elif exports:
            found = B.find(*exports, deep=True)
            if len(found) == 1:
                candidate = found[0]
        if candidate is not None and candidate != mid:
            cand_strings = B.strs(candidate, deep=True)
            if all(e in cand_strings for e in exports):
                metro_map[str(mid)] = int(candidate)
                continue
        unresolved_metro.append({"oldId": mid, "pathHint": path_hint, "exports": exports, "desc": desc, "candidate": candidate})

    privacy_moved: list[dict] = []
    privacy_ok = 0
    for group, targets in PRIVACY_GROUPS.items():
        for mod_hint, fid, fn_name, promise_idx in targets:
            f = h.func(fid) if fid < h.h["functionCount"] else None
            if f is not None and h.fname(fid) == fn_name and (f["flags"] & 0xC8 == 0):
                privacy_ok += 1
                continue
            cand = None
            expanded = None
            if mod_hint:
                mid = path_to_mid.get(mod_hint) or path_to_mid.get(os.path.basename(mod_hint))
                if mid is not None:
                    matches = [fn for fn in B.tree(mid) if h.fname(fn) == fn_name and (h.func(fn)["flags"] & 0xC8 == 0)]
                    exp_matches = [fn for fn in matches if h.func(fn)["expanded"]]
                    chosen = exp_matches if exp_matches else matches
                    cand = chosen[0] if len(chosen) == 1 else (chosen or None)
                    if isinstance(cand, int):
                        expanded = h.func(cand)["expanded"]
            privacy_moved.append({"group": group, "oldFid": fid, "name": fn_name, "mod": mod_hint, "candidate": cand, "expanded": expanded})

    report = {
        "bundle": str(bundle_path),
        "constants": constants,
        "metroSummary": {"verified": verified_metro, "remapped": len(metro_map), "unresolved": len(unresolved_metro)},
        "metroMap": metro_map,
        "unresolvedMetro": unresolved_metro,
        "privacySummary": {"verified": privacy_ok, "moved": len(privacy_moved)},
        "privacyMoved": privacy_moved,
    }
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")

    print("=== Upgrade Bundle Diff Report ===")
    print(f"Written: {report_path}")
    print(f"HBC Constants: FUNCTION_COUNT={constants['FUNCTION_COUNT']}, GLOBAL_OFFSET={constants['GLOBAL_OFFSET']}, GLOBAL_SIZE={constants['GLOBAL_SIZE']}")
    print(f"Metro Modules: {verified_metro} verified, {len(metro_map)} unambiguous remaps, {len(unresolved_metro)} unresolved")
    print(f"HbcPrivacy Targets: {privacy_ok} verified, {len(privacy_moved)} moved")
    return 0


def cmd_apply_metro_map(report_path: Path, apply: bool) -> int:
    if not report_path.is_file():
        print(f"ERROR: Report/map JSON not found: {report_path}. Run --diff first.", file=sys.stderr)
        return 1
    data = json.loads(report_path.read_text(encoding="utf-8"))
    raw_map = data.get("metroMap", data) if isinstance(data, dict) else {}
    id_map = {str(k): str(v) for k, v in raw_map.items() if str(k).isdigit() and str(v).isdigit() and str(k) != str(v)}
    if not id_map:
        print("OK: 0 moved Metro module IDs to remap.")
        return 0

    targets = (
        sorted((ROOT / "patches/src/main/js").glob("*.js"))
        + [
            HERE / "port_check.py",
            HERE / "signature_audit.py",
            HERE / "runtime_audit.cjs",
            ROOT / "tests/patch_contracts.json",
            ROOT / "tests/feature_hooks.cjs",
            ROOT / "tests/badge_engine.cjs",
            ROOT / "tests/ui/entry.jsx",
        ]
    )
    total_changes = 0
    for fpath in targets:
        if not fpath.is_file():
            continue
        orig = fpath.read_text(encoding="utf-8")
        text = orig

        def _remap_select(m: re.Match) -> str:
            parts = []
            for tok in m.group(2).split(","):
                s = tok.strip()
                parts.append(tok.replace(s, id_map[s], 1) if s in id_map else tok)
            return m.group(1) + ",".join(parts) + m.group(3)

        if fpath.suffix == ".js":
            text = SELECT_LIST_RE.sub(_remap_select, text)
            text = HIDE_HOOKED_RE.sub(lambda m: m.group(1) + re.sub(r"\b(\d{2,5})(\s*:\s*1)", lambda km: f"{id_map.get(km.group(1), km.group(1))}{km.group(2)}", m.group(2)) + m.group(3), text)
            text = re.sub(r"(const MODULE_TELEMETRY\s*=\s*\{)([\s\S]*?)(\};)", lambda m: m.group(1) + re.sub(r"\b(\d{2,5})(\s*:\s*\[)", lambda km: f"{id_map.get(km.group(1), km.group(1))}{km.group(2)}", m.group(2)) + m.group(3), text)
            text = re.sub(r"(const INSTRUMENTED_MODULES\s*=\s*new Set\(\[)([^\]]+)(\]\);)", _remap_select, text)
            text = TERNARY_EXPORT_RE.sub(lambda m: m.group(1) + re.sub(r"\b(\d{3,5})\b", lambda km: id_map.get(km.group(1), km.group(1)), m.group(2)) + m.group(3), text)
            for rx, grp in METRO_CONTEXT_PATTERNS:
                def _sub_js(m: re.Match) -> str:
                    old = m.group(grp)
                    if old not in id_map:
                        return m.group(0)
                    return m.group(0)[: m.start(grp) - m.start(0)] + id_map[old] + m.group(0)[m.end(grp) - m.start(0):]
                text = rx.sub(_sub_js, text)
        elif fpath.name == "port_check.py":
            text = re.sub(r"^(\s*\(\s*)(\d+)(\s*,)", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text, flags=re.MULTILINE)
        elif fpath.name == "signature_audit.py":
            text = re.sub(r"^(\s*)(\d+)(\s*:)", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text, flags=re.MULTILINE)
            text = re.sub(r"(\(\s*)(\d+)(\s*,)", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text)
        elif fpath.name == "patch_contracts.json":
            doc = json.loads(orig)
            changed_doc = {
                feat: [[int(id_map.get(str(mid), str(mid))), exp] for mid, exp in pairs]
                for feat, pairs in doc.items()
            }
            text = json.dumps(changed_doc, indent=2) + "\n"
        elif fpath.name in ("feature_hooks.cjs", "entry.jsx", "runtime_audit.cjs", "badge_engine.cjs"):
            text = re.sub(r"(\bmod(?:s|ules)?\[\s*)(\d+)(\s*\])", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text)
            text = re.sub(r"((?:\.|\b)reg\(\s*|\breq\(\s*)(\d+)(\s*[,)])", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text)
            text = re.sub(r"(\bcase\s+)(\d+)(\s*:)", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text)
            if fpath.name == "badge_engine.cjs":
                text = re.sub(r"(\bid\s*===\s*)(\d+)", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}", text)
            if fpath.name == "runtime_audit.cjs":
                text = re.sub(r"(\b(?:bootSandbox\.__r|factories|req)\(\s*|\bbootSandbox\.__d\([^;\n]*?,\s*)(\d{2,5})(\s*[,)\[])", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text)
                text = re.sub(r"(\bfactories\[\s*)(\d{2,5})(\s*\])", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text)
                text = re.sub(r"(case\\s\+|case\s+)(\d{3,5})(\\s\*|\b)", lambda m: f"{m.group(1)}{id_map.get(m.group(2), m.group(2))}{m.group(3)}", text)
            if fpath.name == "entry.jsx":
                def _sub_arr(m: re.Match) -> str:
                    return m.group(1) + ", ".join(id_map.get(t.strip(), t.strip()) for t in m.group(2).split(",")) + m.group(3)
                text = re.sub(r"(\[)([\d,\s]+)(\]\.concat)", _sub_arr, text)

        if text != orig:
            total_changes += 1
            mode_tag = "APPLIED" if apply else "DRY-RUN"
            print(f"[{mode_tag}] Would update {fpath.relative_to(ROOT)}" if not apply else f"[{mode_tag}] Updated {fpath.relative_to(ROOT)}")
            if apply:
                fpath.write_text(text, encoding="utf-8")

    if apply and total_changes > 0:
        subprocess.run([sys.executable, str(ROOT / "scripts/bc_tool.py"), "stitch"], check=True)
        subprocess.run([sys.executable, str(HERE / "port_check.py"), str(DEFAULT_BUNDLE), "--map"], check=True)
    elif not apply:
        print(f"Dry-run complete ({len(id_map)} map entries, {total_changes} file(s) would change). Pass --apply to write.")
    return 0


DEX_ANCHORS = [
    ("BackgroundMedia", ["PipActivity", "onUserLeaveHint", "setPictureInPictureParams", "MediaSession"]),
    ("ScrollPerf", ["Fresco", "RecyclerView", "SimpleDraweeView"]),
    ("ImageEditor / Upload", ["createDraftMessage", "uploadAttachments", "MediaCompressor"]),
    ("HideUpsells / Billing", ["getSkuDetails", "BillingClient", "launchBillingFlow"]),
    ("AppRestrictions / Play", ["getInstallerPackageName", "com.android.vending"]),
    ("Discord Build / Client", ["ClientInfoModule", "versionCode", "357017"]),
]


def cmd_emit_privacy_kt(bundle_path: Path, apply: bool) -> int:
    if not bundle_path.is_file():
        print(f"ERROR: Bundle not found: {bundle_path}.", file=sys.stderr)
        return 1
    B = Bundle(str(bundle_path))
    h = B.h
    paths = B.paths()
    path_to_mid = {}
    for mid, p in paths.items():
        path_to_mid[p] = mid
        path_to_mid[os.path.basename(p)] = mid

    lines = []
    unresolved = []
    for group, targets in PRIVACY_GROUPS.items():
        lines.append(f"// {group}: {len(targets)}")
        for mod_hint, old_fid, fn_name, promise_arg in targets:
            fid = None
            if old_fid < h.h["functionCount"] and h.fname(old_fid) == fn_name and (h.func(old_fid)["flags"] & 0xC8 == 0):
                fid = old_fid
            elif mod_hint:
                mid = path_to_mid.get(mod_hint) or path_to_mid.get(os.path.basename(mod_hint))
                if mid is not None:
                    matches = [fn for fn in B.tree(mid) if h.fname(fn) == fn_name and (h.func(fn)["flags"] & 0xC8 == 0)]
                    exp = [fn for fn in matches if h.func(fn)["expanded"]]
                    chosen = exp if exp else matches
                    if len(chosen) == 1:
                        fid = chosen[0]
            if fid is None:
                unresolved.append((group, mod_hint, old_fid, fn_name))
                continue
            fh = h.func(fid)
            p_str = "true" if promise_arg else "false"
            lines.append(f'Target({fid}, {fh["offset"]}, {fh["size"]}, {p_str}, "{fn_name}"),')
    print(f"=== Emit HbcPrivacy Targets ({len(lines)} lines, {len(unresolved)} unresolved) ===")
    for item in unresolved:
        print(f"  UNRESOLVED: {item}")
    if apply and not unresolved:
        out_path = ROOT / "work/privacy_targets_emitted.txt"
        out_path.write_text("\n".join(lines) + "\n", encoding="utf-8")
        print(f"Wrote {out_path.relative_to(ROOT)}")
    return 1 if unresolved else 0


def cmd_dex_audit(apk_path: Path) -> int:
    if not apk_path.is_file():
        print(f"ERROR: APK not found: {apk_path}.", file=sys.stderr)
        return 1
    dex_blobs: list[bytes] = []
    with zipfile.ZipFile(apk_path, "r") as zf:
        for name in sorted(zf.namelist()):
            if re.fullmatch(r"classes\d*\.dex", name):
                dex_blobs.append(zf.read(name))
    blob_all = b"\n".join(dex_blobs)
    refl_rx = re.compile(r'Class\.forName\(\s*"([^"]+)"|refreshThemeObjectsIn\(\s*"([^"]+)"|"L([a-z0-9_$/]+);"')
    # Bettercord's own extension classes are added by the patcher, and ReactFontManager is an unminified fallback after the R8 target.
    skip_descriptors = {"Lcom/facebook/react/common/assets/ReactFontManager;"}
    scan_dirs = [ROOT / "extensions", ROOT / "patches/src/main/kotlin/app/bettercord/patches"]
    missing = []
    checked = 0
    for d in scan_dirs:
        if not d.exists():
            continue
        for kt in sorted(d.rglob("*.kt")):
            src = kt.read_text(encoding="utf-8", errors="ignore")
            for m in refl_rx.finditer(src):
                cls = m.group(1) or m.group(2) or m.group(3)
                if not cls or "$" in cls:
                    continue
                desc = ("L" + cls.replace(".", "/") + ";") if not cls.startswith("L") else cls
                if len(desc) < 4 or "/" not in desc or desc.startswith("Lapp/bettercord/") or desc in skip_descriptors:
                    continue
                checked += 1
                if desc.encode("utf-8") not in blob_all:
                    missing.append((str(kt.relative_to(ROOT)), desc))
    print(f"=== DEX Reflection Audit ({checked} descriptors checked in {len(dex_blobs)} DEX files) ===")
    for f, desc in missing:
        print(f"  MISSING: {desc} referenced in {f}")
    return 1 if missing else 0


def cmd_dex_report(apk_path: Path) -> int:
    if not apk_path.is_file():
        print(f"ERROR: APK not found: {apk_path}. Run --unpack <discord.apkm> first.", file=sys.stderr)
        return 1
    dex_blobs: list[tuple[str, bytes]] = []
    with zipfile.ZipFile(apk_path, "r") as zf:
        for name in sorted(zf.namelist()):
            if re.fullmatch(r"classes\d*\.dex", name):
                dex_blobs.append((name, zf.read(name)))
    print(f"=== DEX Anchor Report ({apk_path.name}: {len(dex_blobs)} DEX files) ===")
    for group, needles in DEX_ANCHORS:
        hits = {}
        for n in needles:
            raw_n = n.encode("utf-8")
            hits[n] = [dn for dn, blob in dex_blobs if raw_n in blob]
        summary = ", ".join(f"{k}=[{','.join(v) if v else 'NONE'}]" for k, v in hits.items())
        print(f"  {group}: {summary}")
    return 0


VERSION_FILES = [
    ROOT / "patches/src/main/kotlin/app/bettercord/patches/DiscordPatches.kt",
    ROOT / "patches/src/main/kotlin/app/bettercord/patches/HbcPrelude.kt",
    ROOT / "patches/src/main/kotlin/app/bettercord/patches/HbcPrivacy.kt",
    ROOT / "patches/src/main/js/00_core.js",
    ROOT / "patches/src/main/js/60_hub_ai_notify.js",
    ROOT / "scripts/hbc/signature_audit.py",
    ROOT / "tests/native/VerifyApk.kt",
    ROOT / "tests/ui/discord.jsx",
    ROOT / "README.md",
    ROOT / "CHANGELOG.md",
]


def cmd_version_audit(bump: list[str] | None, apply: bool) -> int:
    cur_ver, cur_code = _parse_discord_target()
    print(f"=== Discord Target Version Audit (current: {cur_ver} / {cur_code}) ===")
    for fpath in VERSION_FILES:
        if not fpath.is_file():
            continue
        lines = fpath.read_text(encoding="utf-8", errors="ignore").splitlines()
        hits = [i + 1 for i, line in enumerate(lines) if cur_ver in line or (cur_code != "0" and cur_code in line)]
        print(f"  {fpath.relative_to(ROOT)}: lines {hits if hits else '[]'}")

    if bump:
        new_ver, new_code = bump[0].strip(), bump[1].strip()
        if not apply:
            print(f"Dry-run bump: {cur_ver} ({cur_code}) -> {new_ver} ({new_code}). Pass --apply to write.")
            return 0
        for fpath in VERSION_FILES:
            if not fpath.is_file():
                continue
            orig = fpath.read_text(encoding="utf-8")
            updated = orig.replace(cur_ver, new_ver).replace(cur_code, new_code)
            if updated != orig:
                fpath.write_text(updated, encoding="utf-8")
                print(f"[BUMPED] {fpath.relative_to(ROOT)}")
        subprocess.run([sys.executable, str(ROOT / "scripts/bc_tool.py"), "stitch"], check=True)
    return 0


def main() -> int:
    ap = argparse.ArgumentParser(description="Bettercord Discord Android upgrade workbench")
    ap.add_argument("--unpack", type=Path, help="Extract base.apk and index.android.bundle into work/new/")
    ap.add_argument("--diff", nargs="?", const=str(DEFAULT_BUNDLE), help="Inspect bundle and write work/upgrade_report.json")
    ap.add_argument("--apply-metro-map", nargs="?", const=str(DEFAULT_REPORT), help="Remap moved Metro IDs from upgrade_report.json")
    ap.add_argument("--emit-privacy-kt", nargs="?", const=str(DEFAULT_BUNDLE), help="Emit HbcPrivacy.kt targets from bundle")
    ap.add_argument("--dex-audit", nargs="?", const=str(DEFAULT_APK), help="Verify Kotlin reflection & DEX types against base.apk")
    ap.add_argument("--dex-report", nargs="?", const=str(DEFAULT_APK), help="Inspect base.apk DEX anchor strings")
    ap.add_argument("--version-audit", action="store_true", help="Scan files referencing current Discord target version/code")
    ap.add_argument("--bump", nargs=2, metavar=("VER", "CODE"), help="Target version + versionCode to replace with --version-audit")
    ap.add_argument("--dry-run", action="store_true", help="Preview changes without modifying files")
    ap.add_argument("--apply", action="store_true", help="Write remapped Metro IDs or bumped versions")
    args = ap.parse_args()

    ran = False
    if args.unpack:
        ran = True
        if cmd_unpack(args.unpack) != 0:
            return 1
    if args.diff is not None:
        ran = True
        if cmd_diff(Path(args.diff), DEFAULT_REPORT) != 0:
            return 1
    if args.apply_metro_map is not None:
        ran = True
        if cmd_apply_metro_map(Path(args.apply_metro_map), apply=args.apply and not args.dry_run) != 0:
            return 1
    if args.emit_privacy_kt is not None:
        ran = True
        if cmd_emit_privacy_kt(Path(args.emit_privacy_kt), apply=args.apply and not args.dry_run) != 0:
            return 1
    if args.dex_audit is not None:
        ran = True
        if cmd_dex_audit(Path(args.dex_audit)) != 0:
            return 1
    if args.dex_report is not None:
        ran = True
        if cmd_dex_report(Path(args.dex_report)) != 0:
            return 1
    if args.version_audit or args.bump:
        ran = True
        if cmd_version_audit(args.bump, apply=args.apply and not args.dry_run) != 0:
            return 1
    if not ran:
        ap.print_help()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
