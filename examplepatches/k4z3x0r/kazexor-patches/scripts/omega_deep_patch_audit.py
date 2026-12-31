#!/usr/bin/env python3
"""
KazeXor Omega Deep Forensic Patch Auditor (active patch catalog).

Cross-checks:
  - HEAD:patches-list.json vs current patches-list.json
  - git diff --name-only HEAD
  - Every Kotlin patch declaration in patches/src/main/kotlin/app/zaxor/patches/**
  - Java references in extensions/<app>/src/main/java/** (static evidence only)
  - Deferred controls against Kotlin defaults and catalog metadata

Outputs build/omega-pipeline/reports/deep_forensic_audit.json and prints a brutally honest
per-app breakdown distinguishing:
  - NEW vs IMPROVED vs EXISTING vs REMOVED
  - HOST_BYTECODE_OR_RESOURCE_HOOK vs RUNTIME_WIRED_BEHAVIOR vs IN_APP_STUDIO_TOOL vs SETTINGS_ONLY_CONTROL
  - Security/policy-flagged legacy patches (e.g. SSL pinning / Play Integrity / Gold UI)
  - Test source references, without claiming device coverage
"""
from __future__ import annotations

import json
import pathlib
import re
import subprocess
import sys
from collections import Counter, defaultdict
from typing import Any, Dict, List, Optional, Set, Tuple

ROOT = pathlib.Path(__file__).resolve().parents[1]
PATCHES_DIR = ROOT / "patches" / "src" / "main" / "kotlin" / "app" / "zaxor" / "patches"
EXTENSIONS_DIR = ROOT / "extensions"
OUT_PATH = ROOT / "build" / "omega-pipeline" / "reports" / "deep_forensic_audit.json"

PKG_TO_SLUG = {
    "com.cloudflare.onedotonedotonedotone": "warp1111",
    "com.booking": "booking",
    "com.duolingo": "duolingo",
    "com.facebook.katana": "facebook",
    "com.facebook.lite": "fblite",
    "com.google.android.apps.maps": "maps",
    "com.google.android.apps.photos": "photos",
    "com.google.android.gm": "gmail",
    "com.instagram.android": "instagram",
    "com.locket.Locket": "locket",
    "com.facebook.orca": "messenger",
    "com.netflix.mediaclient": "netflix",
    "com.reddit.frontpage": "reddit",
    "com.soundcloud.android": "soundcloud",
    "com.spotify.music": "spotify",
    "com.instagram.barcelona": "threads",
    "com.tinder": "tinder",
    "com.waze": "waze",
    "com.zing.zalo": "zalo",
}

DIRECT_MUTATION_MARKERS = [
    "addInstructions",
    "addInstruction",
    "replaceInstruction",
    "removeInstruction",
    "injectSafe",
    "injectStaticGuard",
    "injectVoid",
    "document(",
    "resourceFile(",
    "xmlEditor",
    "changePackageName",
    "hookId(",
    "hookMethod",
    "hookPluginGates(",
    "mutableClassDefBy",
    "classDefForEach",
    "fingerprint",
    "ensure",
    "ZaloPolicyKernel",
    "applyManifest",
    "setAttribute",
    "addMethods",
    "applyClone",
    "applyCustomApp",
    "queueBundleMutations",
    ".prepend(",
    ".returnFalse(",
    ".returnNothing(",
    "applySuitePatchDefault",
    "replaceMethod",
    "addStaticField",
    "androidManifest",
    "res/",
]

SETTINGS_ONLY_FILE_PATTERNS = (
    "PatchFeature.java",
    "Settings.java",
    "SettingsDialog.java",
    "SettingsActivity.java",
    "SettingsPage.java",
    "SettingsScreen.java",
    "SettingsMenu.java",
    "Prefs.java",
    "AuroraAppL10nGenerated.java",
    "I18n.java",
    "Strings.java",
)

STUDIO_FILE_PATTERNS = (
    "Studio.java",
    "Dialog.java",
    "Overlay.java",
    "Toolkit.java",
    "Sheet.java",
    "Viewer.java",
    "Editor.java",
    "Manager.java",
    "Vault.java",
    "Hud.java",
    "Inspector.java",
    "Calculator.java",
    "Browser.java",
    "Explorer.java",
    "Radar.java",
    "Calendar.java",
    "Wrapped.java",
    "Queue.java",
)

POLICY_SENSITIVE_KEYWORDS = (
    "ssl pinning",
    "certificate pinning",
    "play integrity",
    "locket gold",
    "unlock gold",
    "celebrity star",
    "bypass",
    "spoof",
)


def extract_balanced_block(src: str, open_brace_idx: int) -> str:
    depth = 0
    i = open_brace_idx
    n = len(src)
    in_str = False
    while i < n:
        ch = src[i]
        if ch == '"' and (i == 0 or src[i - 1] != '\\'):
            in_str = not in_str
        elif not in_str:
            if ch == '{':
                depth += 1
            elif ch == '}':
                depth -= 1
                if depth == 0:
                    return src[open_brace_idx : i + 1]
        i += 1
    return src[open_brace_idx:]


def has_local_bytecode_mutation(src: str, execute: str) -> bool:
    """Recognize a direct call to a same-file helper that edits its method body."""
    non_code = re.compile(r'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|/\*[\s\S]*?\*/|//[^\n]*')

    def without_non_code(text: str) -> str:
        return non_code.sub(lambda match: re.sub(r"[^\n]", " ", match.group()), text)

    source = without_non_code(src)
    execution = without_non_code(execute)
    helper = re.compile(
        r"^(?:(?:private|internal) +)?fun +(\w+)\s*\(\s*(\w+)\s*:\s*"
        r"MutableMethodImplementation\s*\)\s*(?::\s*Unit\s*)?\{",
        re.MULTILINE,
    )
    for match in helper.finditer(source):
        name, parameter = match.groups()
        if not re.search(rf"(?<![\w.]){name}\s*\(", execution):
            continue
        body = extract_balanced_block(source, match.end() - 1)
        if re.search(rf"\b{parameter}\s*\.\s*(?:add|remove|replace)Instruction\s*\(", body):
            return True
    return False


def parse_kotlin_patches() -> Tuple[Dict[str, Dict[str, Any]], Dict[str, Dict[str, Any]]]:
    """Return (by_patch_name, by_var_name) with full metadata & body analysis."""
    decl_re = re.compile(
        r'val\s+([A-Za-z0-9_]+)(?:\s*:\s*[A-Za-z0-9_]+)?\s*=\s*(bytecodePatch|resourcePatch|patch)\s*(?:\((.*?)\))?\s*\{',
        re.DOTALL,
    )
    name_re = re.compile(r'name\s*=\s*"([^"]+)"')
    desc_re = re.compile(r'description\s*=\s*"([^"]+)"')
    default_re = re.compile(r'default\s*=\s*(true|false)')
    dep_re = re.compile(r'dependsOn\s*\(([^)]+)\)')
    feat_re = re.compile(r'([A-Za-z0-9_]+FeatureId|Feature|PatchFeature|ZaloPolicyKernel|PatchId)\.([A-Z0-9_]+)')
    mark_str_re = re.compile(r'(?:mark[A-Za-z0-9_]*Applied|registerApplied)\s*\(\s*"([A-Z0-9_]+)"')
    mark_enum_re = re.compile(r'(?:mark[A-Za-z0-9_]*Applied|registerApplied)\s*\(\s*(?:[A-Za-z0-9_]+\.)?([A-Z0-9_]+)')
    ensure_re = re.compile(r'\b(ensure[A-Za-z0-9_]+)\s*\(')

    by_name: Dict[str, Dict[str, Any]] = {}
    by_var: Dict[str, Dict[str, Any]] = {}
    # Messenger patches declared through a factory helper; each helper body injects code or edits the manifest.
    factory_re = re.compile(
        r'val\s+([A-Za-z0-9_]+)\s*=\s*(?:pluginGroupPatch|windowPatch|notificationPatch|manifestPatch)\(\s*"([^"]+)"'
    )

    for kt in sorted(PATCHES_DIR.rglob("*.kt")):
        rel = kt.relative_to(ROOT).as_posix()
        parts = kt.relative_to(PATCHES_DIR).parts
        app_slug = parts[0] if parts else "shared"
        src = kt.read_text(encoding="utf-8", errors="replace")
        for m in factory_re.finditer(src):
            rec = {
                "varName": m.group(1), "patchName": m.group(2), "patchKind": "patch", "appSlug": app_slug,
                "filePath": rel, "line": src[: m.start()].count("\n") + 1, "description": "",
                "defaultInKt": False, "dependsOnVars": [], "featureIds": [], "ensureHooks": [],
                "hasDirectMutation": True, "hasEnsureHook": False,
            }
            for store, key in ((by_var, m.group(1)), (by_name, m.group(2))):
                store[f"{app_slug}:{key}"] = store[key] = rec
        for m in decl_re.finditer(src):
            var_name = m.group(1)
            kind = m.group(2)
            hdr = m.group(3) or ""
            body = extract_balanced_block(src, m.end() - 1)
            line_no = src[: m.start()].count("\n") + 1

            nm_m = name_re.search(hdr)
            p_name = nm_m.group(1) if nm_m else None
            d_m = desc_re.search(hdr)
            def_m = default_re.search(hdr)

            deps: List[str] = []
            for dm in dep_re.finditer(body):
                dep_block = re.sub(r'//[^\n]*', '', dm.group(1))
                for tok in dep_block.split(","):
                    t = tok.strip()
                    if t and re.fullmatch(r"[A-Za-z0-9_]+", t):
                        deps.append(t)

            feat_ids: List[str] = []
            for fm in feat_re.finditer(body):
                feat_ids.append(fm.group(2))
            for fm in mark_str_re.finditer(body):
                feat_ids.append(fm.group(1))
            for fm in mark_enum_re.finditer(body):
                feat_ids.append(fm.group(1))
            feat_ids = sorted(set(feat_ids))

            ensure_calls = sorted(set(ensure_re.findall(body)))

            # Check if execute block does direct bytecode/resource mutation (beyond markApplied)
            exec_idx = body.find("execute")
            exec_body = body[exec_idx:] if exec_idx >= 0 else ""
            stripped_exec = re.sub(r'mark[A-Za-z0-9_]*Applied\s*\([^)]*\)', '', exec_body)
            has_direct_mutation = any(mk in stripped_exec for mk in DIRECT_MUTATION_MARKERS)
            if not has_direct_mutation and stripped_exec:
                has_direct_mutation = has_local_bytecode_mutation(src, stripped_exec)
            has_ensure_hook = bool(ensure_calls)

            rec = {
                "varName": var_name,
                "patchName": p_name,
                "patchKind": kind,
                "appSlug": app_slug,
                "filePath": rel,
                "line": line_no,
                "description": d_m.group(1) if d_m else "",
                "defaultInKt": def_m.group(1) == "true" if def_m else True,
                "dependsOnVars": deps,
                "featureIds": feat_ids,
                "ensureHooks": ensure_calls,
                "hasDirectMutation": has_direct_mutation or (kind == "resourcePatch"),
                "hasEnsureHook": has_ensure_hook,
            }
            by_var[f"{app_slug}:{var_name}"] = rec
            by_var[var_name] = rec
            if p_name:
                by_name[f"{app_slug}:{p_name}"] = rec
                by_name[p_name] = rec

    return by_name, by_var


def scan_extension_consumers(slug: str) -> Dict[str, Dict[str, List[str]]]:
    """
    For a given extension app slug, index every UPPER_SNAKE identifier referenced in
    extensions/<slug>/src/main/java/**, separated into:
      - runtimeFiles: hook/runtime/engine/interceptor/filter files (NOT Settings/Feature-enum)
      - studioFiles: interactive Studio/Dialog/Overlay/Toolkit/Vault files
      - settingsFiles: SettingsDialog/PatchFeature/Prefs files
      - testFiles: extensions/<slug>/src/test/java/**
    """
    ext_root = EXTENSIONS_DIR / slug
    idx: Dict[str, Dict[str, Set[str]]] = defaultdict(
        lambda: {"runtimeFiles": set(), "studioFiles": set(), "settingsFiles": set(), "testFiles": set()}
    )
    token_re = re.compile(r'\b([A-Z][A-Z0-9_]{3,})\b')

    main_dir = ext_root / "src" / "main" / "java"
    if main_dir.is_dir():
        for jf in main_dir.rglob("*.java"):
            fname = jf.name
            rel = jf.relative_to(ROOT).as_posix()
            if fname == "AuroraAppL10nGenerated.java":
                continue
            txt = jf.read_text(encoding="utf-8", errors="replace")
            tokens = set(token_re.findall(txt))
            is_settings = any(fname.endswith(sfx) for sfx in SETTINGS_ONLY_FILE_PATTERNS)
            is_studio = (not is_settings) and any(fname.endswith(sfx) for sfx in STUDIO_FILE_PATTERNS)
            bucket = "settingsFiles" if is_settings else ("studioFiles" if is_studio else "runtimeFiles")
            for tok in tokens:
                idx[tok][bucket].add(rel)
            # Detect real interactive studio buttons embedded directly inside *SettingsDialog.java
            # (e.g., if (f == MessengerPatchFeature.X0R_CHAT_QR_VIETQR_BRIDGE) { ... setOnClickListener ... })
            if fname.endswith("SettingsDialog.java") or fname.endswith("PatchesDialog.java"):
                for sm in re.finditer(r'==\s*[A-Za-z0-9_]+Feature\.([A-Z0-9_]+)\s*\)\s*\{', txt):
                    blk = txt[sm.end() : sm.end() + 900]
                    if "setOnClickListener" in blk or "show(" in blk or "launch" in blk or "Studio" in blk or "Helpers." in blk:
                        idx[sm.group(1)]["studioFiles"].add(rel)

    test_dir = ext_root / "src" / "test" / "java"
    if test_dir.is_dir():
        for jf in test_dir.rglob("*.java"):
            rel = jf.relative_to(ROOT).as_posix()
            txt = jf.read_text(encoding="utf-8", errors="replace")
            for tok in set(token_re.findall(txt)):
                idx[tok]["testFiles"].add(rel)

    return {
        tok: {k: sorted(v) for k, v in buckets.items()}
        for tok, buckets in idx.items()
    }


def pending_controls(slug: str) -> Set[str]:
    """Chỉ lấy các nhánh bị chặn ngay khi đăng ký công tắc."""
    pending = set()
    for source in (EXTENSIONS_DIR / slug / "src/main/java").rglob("*PatchFeature.java"):
        code = source.read_text(encoding="utf-8")
        match = re.search(r"boolean\s+hasRuntimeControl\(\)\s*\{", code)
        if match:
            body = extract_balanced_block(code, match.end() - 1)
            cases, sep, _ = body.partition("return false;")
            if sep:
                pending.update(re.findall(r"case\s+([A-Z0-9_]+)\s*:", cases))
    if pending:
        guarded = False
        for source in (EXTENSIONS_DIR / slug / "src/main/java").rglob("*Settings.java"):
            code = source.read_text(encoding="utf-8")
            mark = re.search(r"void\s+markApplied\(String featureId\)\s*\{", code)
            if not mark:
                continue
            body = extract_balanced_block(code, mark.end() - 1)
            guarded = ("if (!feature.hasRuntimeControl()) return;" in body
                       or "&& feature.hasRuntimeControl()) APPLIED_IDS.add(feature.id);" in body)
            if guarded:
                break
        if not guarded:
            raise ValueError(f"{slug}: deferred controls lack a markApplied guard")
    return pending


def studio_entry(slug: str, features: List[str]) -> Optional[str]:
    """Đối chiếu công cụ gọi trực tiếp hoặc qua mã ô trên giao diện."""
    entries = {
        "fblite": ("FbLite", "COLDSTART_DEV_LAB", "showColdStartLab(activity, brand, vi)"),
        "photos": ("Photos", "IMMICH_WEBDAV_NAS_BRIDGE", "openNasBridgeDialog(host)"),
        "spotify": ("Spotify", "PERSONAL_TRACK_NOTES_VAULT", "v -> showNotesVaultDialog()"),
    }
    if slug not in entries:
        return None
    prefix, feature, call = entries[slug]
    if feature not in features:
        return None
    for source in (EXTENSIONS_DIR / slug / "src/main/java").rglob(prefix + "SettingsDialog.java"):
        code = source.read_text(encoding="utf-8")
        if f"isApplied({prefix}PatchFeature.{feature})" in code and call in code:
            return source.relative_to(ROOT).as_posix()
    return None


def main() -> int:
    head_plist = json.loads(
        subprocess.check_output(["git", "show", "HEAD:patches-list.json"], cwd=str(ROOT), text=True, encoding="utf-8")
    )
    cur_plist = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
    git_changed_files = set(
        subprocess.check_output(["git", "diff", "--name-only", "HEAD"], cwd=str(ROOT), text=True, encoding="utf-8")
        .strip()
        .splitlines()
    )
    untracked_files = set(
        subprocess.check_output(
            ["git", "ls-files", "--others", "--exclude-standard"], cwd=str(ROOT), text=True, encoding="utf-8"
        )
        .strip()
        .splitlines()
    )
    all_touched_files = git_changed_files | untracked_files

    head_by_pkg_name: Dict[Tuple[str, str], Dict[str, Any]] = {}
    for p in head_plist.get("patches", []):
        for cp in p.get("compatiblePackages") or []:
            head_by_pkg_name[(cp["packageName"], p["name"])] = p

    by_name, by_var = parse_kotlin_patches()

    # Pre-scan extension Java consumers for the active apps
    ext_consumers: Dict[str, Dict[str, Dict[str, List[str]]]] = {
        slug: scan_extension_consumers(slug) for slug in sorted(set(PKG_TO_SLUG.values()))
    }

    pending = {slug: pending_controls(slug) for slug in ext_consumers}
    unmatched = {slug: ids.copy() for slug, ids in pending.items()}
    violations: List[str] = []

    # Resolve transitive dependencies for each Kotlin patch
    def collect_transitive_info(slug: str, rec: Optional[Dict[str, Any]]) -> Dict[str, Any]:
        if not rec:
            return {
                "files": [],
                "featureIds": [],
                "ensureHooks": [],
                "hasDirectMutation": False,
                "dependsOnNames": [],
            }
        visited: Set[str] = set()
        stack = [rec]
        files: Set[str] = set()
        feat_ids: Set[str] = set()
        ensures: Set[str] = set()
        direct_mut = False
        dep_names: List[str] = []

        while stack:
            cur = stack.pop()
            key = f"{cur['appSlug']}:{cur['varName']}"
            if key in visited:
                continue
            visited.add(key)
            files.add(cur["filePath"])
            feat_ids.update(cur["featureIds"])
            ensures.update(cur["ensureHooks"])
            if cur["hasDirectMutation"] or cur["hasEnsureHook"]:
                direct_mut = True
            for dv in cur["dependsOnVars"]:
                # Skip shared hub/settings base patch so we don't falsely credit hub's own hook to every dependent patch!
                dep_rec = by_var.get(f"{slug}:{dv}")
                if any(h in dv.lower() for h in ("settingshub", "settingsmenu", "zaxorsettings", "extensionpatch", "hookengine")):
                    if dep_rec and dep_rec.get("patchName"):
                        dep_names.append(dep_rec["patchName"])
                    continue
                if dep_rec:
                    if dep_rec.get("patchName"):
                        dep_names.append(dep_rec["patchName"])
                    stack.append(dep_rec)

        return {
            "files": sorted(files),
            "featureIds": sorted(feat_ids),
            "ensureHooks": sorted(ensures),
            "hasDirectMutation": direct_mut,
            "dependsOnNames": sorted(set(dep_names)),
        }

    records: List[Dict[str, Any]] = []
    cur_pkg_names: Set[Tuple[str, str]] = set()

    for p in cur_plist.get("patches", []):
        p_name = p["name"]
        p_desc = p.get("description") or ""
        p_use = bool(p.get("default", p.get("use", True)))
        compat = p.get("compatiblePackages") or []
        if not compat:
            continue
        pkg = compat[0]["packageName"]
        slug = PKG_TO_SLUG.get(pkg, "unknown")
        ver = (compat[0].get("targets") or [{}])[0].get("version", "")
        cur_pkg_names.add((pkg, p_name))

        kt_rec = by_name.get(f"{slug}:{p_name}") or by_name.get(p_name)
        trans = collect_transitive_info(slug, kt_rec)

        # Trace Java runtime/studio/test consumers for every featureId referenced by this patch
        consumers_map = ext_consumers.get(slug, {})
        runtime_files: Set[str] = set()
        studio_files: Set[str] = set()
        settings_files: Set[str] = set()
        test_files: Set[str] = set()
        unconsumed_features: List[str] = []

        for fid in trans["featureIds"]:
            c = consumers_map.get(fid)
            if not c:
                unconsumed_features.append(fid)
                continue
            rf = c["runtimeFiles"]
            sf = c["studioFiles"]
            stf = c["settingsFiles"]
            tf = c["testFiles"]
            runtime_files.update(rf)
            studio_files.update(sf)
            settings_files.update(stf)
            test_files.update(tf)
            if not rf and not sf:
                unconsumed_features.append(fid)

        entry = studio_entry(slug, trans["featureIds"])
        if entry:
            studio_files.add(entry)
        # Determine implementationKind with ZERO inflation
        is_hub_patch = any(
            k in p_name.lower()
            for k in ("settings hub", "settings menu", "settings entry", "settings page", "aurora hub")
        )
        if trans["hasDirectMutation"] or runtime_files:
            impl_kind = "REAL_BEHAVIOR_MODIFICATION"
        elif studio_files:
            impl_kind = "IN_APP_STUDIO_OR_OVERLAY_TOOL"
        elif is_hub_patch:
            impl_kind = "SETTINGS_HUB_INFRASTRUCTURE"
        elif trans["featureIds"] and not runtime_files and not studio_files:
            impl_kind = "SETTINGS_ONLY_CONTROL"
        elif kt_rec and kt_rec["patchKind"] == "resourcePatch":
            impl_kind = "REAL_BEHAVIOR_MODIFICATION"
        else:
            impl_kind = "NEEDS_MANUAL_REVIEW"

        flagged = p_desc.startswith("Experimental registration only.")
        hidden = pending.get(slug, set()).intersection(trans["featureIds"])
        if flagged or hidden:
            if (not flagged or p.get("default") is not False or not hidden or hidden != set(trans["featureIds"])
                    or impl_kind != "SETTINGS_ONLY_CONTROL" or not kt_rec or kt_rec["defaultInKt"]
                    or kt_rec["description"] != p_desc):
                violations.append(f"{slug}: inconsistent registration for {p_name}")
            else:
                unmatched[slug].difference_update(hidden)
                impl_kind = "DEFERRED_REGISTRATION"
        elif impl_kind in ("SETTINGS_ONLY_CONTROL", "NEEDS_MANUAL_REVIEW"):
            violations.append(f"{slug}: review runtime entry for {p_name}")

        # Determine overhaul changeStatus (NEW vs IMPROVED vs EXISTING)
        in_head = (pkg, p_name) in head_by_pkg_name
        all_impl_files = set(trans["files"]) | runtime_files | studio_files
        touched_in_overhaul = bool(all_impl_files & all_touched_files)
        # Also check if app's HookEngine or Runtime was modified AND this patch uses it
        if not in_head:
            change_status = "NEW"
        elif touched_in_overhaul:
            change_status = "IMPROVED"
        else:
            change_status = "EXISTING"

        # Flag any policy/security sensitive legacy patches transparently
        low_blob = f"{p_name} {p_desc}".lower()
        policy_flags = [kw for kw in POLICY_SENSITIVE_KEYWORDS if kw in low_blob]

        records.append({
            "slug": slug,
            "packageName": pkg,
            "targetVersion": ver,
            "patchId": kt_rec["varName"] if kt_rec else p_name,
            "patchName": p_name,
            "description": p_desc,
            "defaultEnabled": p_use,
            "changeStatus": change_status,
            "implementationKind": impl_kind,
            "kotlinFiles": trans["files"],
            "runtimeJavaFiles": sorted(runtime_files),
            "studioJavaFiles": sorted(studio_files),
            "settingsJavaFiles": sorted(settings_files),
            "unitTestFiles": sorted(test_files),
            "featureIds": trans["featureIds"],
            "unconsumedFeatureIds": unconsumed_features,
            "ensureHooks": trans["ensureHooks"],
            "dependsOn": trans["dependsOnNames"],
            "policyFlags": policy_flags,
        })

    # Find REMOVED patches (in HEAD, absent in CUR)
    removed = []
    for (pkg, nm), hp in sorted(head_by_pkg_name.items()):
        if (pkg, nm) not in cur_pkg_names:
            removed.append({
                "slug": PKG_TO_SLUG.get(pkg, pkg),
                "packageName": pkg,
                "patchName": nm,
                "description": hp.get("description", ""),
            })

    # Legacy hasRuntimeControl=false enum keys whose Kotlin stub patches were removed
    # are intentionally preserved in Java for preference-key stability and hidden in UI.
    if len(records) != len(cur_plist["patches"]) or any(r["slug"] == "unknown" for r in records):
        violations.append("Some catalog entries lack an application mapping")
    summary = {
        "controlViolations": violations,
        "headPatchCount": len(head_plist.get("patches", [])),
        "currentPatchCount": len(records),
        "removedCount": len(removed),
        "byChangeStatus": dict(Counter(r["changeStatus"] for r in records)),
        "byImplementationKind": dict(Counter(r["implementationKind"] for r in records)),
        "policyFlaggedCount": sum(1 for r in records if r["policyFlags"]),
        "unitTestReferencedCount": sum(1 for r in records if r["unitTestFiles"]),
        "perApp": {},
    }

    by_app: Dict[str, List[Dict[str, Any]]] = defaultdict(list)
    for r in records:
        by_app[r["slug"]].append(r)

    print(f"=== OMEGA DEEP FORENSIC AUDIT (HEAD={summary['headPatchCount']} -> CUR={summary['currentPatchCount']}) ===")
    print(f"Change Status:       {summary['byChangeStatus']}")
    print(f"Implementation Kind: {summary['byImplementationKind']}")
    print(f"Removed Patches:     {removed}")
    print()
    print(f"{'APP':12s} | {'TOT':>3s} | {'NEW':>3s} | {'IMP':>3s} | {'EXS':>3s} | {'REAL':>4s} | {'STUD':>4s} | {'HUB':>3s} | {'SETONLY':>7s} | {'PENDING':>7s} | {'REV':>3s} | {'POL':>3s}")
    print("-" * 94)
    for slug in sorted(by_app):
        lst = by_app[slug]
        cs = Counter(r["changeStatus"] for r in lst)
        ik = Counter(r["implementationKind"] for r in lst)
        pol = sum(1 for r in lst if r["policyFlags"])
        summary["perApp"][slug] = {
            "total": len(lst),
            "changeStatus": dict(cs),
            "implementationKind": dict(ik),
            "policyFlagged": pol,
        }
        print(
            f"{slug:12s} | {len(lst):3d} | {cs['NEW']:3d} | {cs['IMPROVED']:3d} | {cs['EXISTING']:3d} | "
            f"{ik['REAL_BEHAVIOR_MODIFICATION']:4d} | {ik['IN_APP_STUDIO_OR_OVERLAY_TOOL']:4d} | "
            f"{ik['SETTINGS_HUB_INFRASTRUCTURE']:3d} | {ik['SETTINGS_ONLY_CONTROL']:7d} | {ik['DEFERRED_REGISTRATION']:7d} | "
            f"{ik['NEEDS_MANUAL_REVIEW']:3d} | {pol:3d}"
        )

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATH.write_text(
        json.dumps({"summary": summary, "removed": removed, "patches": records}, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
        newline="\n",
    )
    print(f"\nSaved full audit to {OUT_PATH.relative_to(ROOT)}")
    for problem in violations:
        print(problem, file=sys.stderr)
    return int(bool(violations) and "--strict" in sys.argv)


if __name__ == "__main__":
    sys.exit(main())
