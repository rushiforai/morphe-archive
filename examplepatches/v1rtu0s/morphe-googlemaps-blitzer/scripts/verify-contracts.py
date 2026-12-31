#!/usr/bin/env python3
"""
Fast, zero-dependency static contract & regression verifier for Google Maps Blitzer.de modules.
Runs locally and in CI before JDK/D8/Kotlin build:
  1. Verifies balanced braces/parens across all production Java & test files.
  2. Verifies D8/dex safety (zero lambdas & zero anonymous inner classes in core Blitzer modules).
  3. Extracts Kotlin -> Java extension hooks (direct smali signatures, helper calls, markPatched)
     and verifies target classes, method signatures, parameter/return types, and public visibility.
  4. Verifies cameraSpec() & travelModeSpec() spec-key alignment and AndroidManifest requirements.
  5. Enforces critical regression invariants (Transit/non-driving suppression, SavedOnMap generator
     persistence, BlitzerApiClient defaults, and cross-module symbol resolution).
"""

import glob
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
EXT_JAVA_DIR = os.path.join(ROOT, "extensions", "extension", "src", "main", "java", "org", "ungoogled", "ui")
PATCH_KT_DIR = os.path.join(ROOT, "patches", "src", "main", "kotlin")

STRICT_NO_LAMBDA_NO_ANON_FILES = {
    "BlitzerApiClient.java",
    "BlitzerCarOverlay.java",
    "CameraScreenProjector.java",
    "Chime.java",
    "MapsCameraBridge.java",
    "MobileCameraOverlay.java",
    "MobileSpeedCameras.java",
    "MobileWatcherService.java",
    "NavMute.java",
    "OsmRoadMatcher.java",
    "SavedOnMap.java",
}

errors = []
checks_run = 0


def check(cond, msg):
    global checks_run
    checks_run += 1
    if not cond:
        errors.append(msg)


def strip_comments_and_strings(src):
    out = []
    i = 0
    n = len(src)
    while i < n:
        c = src[i]
        nxt = src[i + 1] if i + 1 < n else ""
        if c == "/" and nxt == "/":
            out.append("  ")
            i += 2
            while i < n and src[i] != "\n":
                i += 1
        elif c == "/" and nxt == "*":
            out.append("  ")
            i += 2
            while i + 1 < n and not (src[i] == "*" and src[i + 1] == "/"):
                if src[i] == "\n":
                    out.append("\n")
                i += 1
            i += 2
        elif c == '"':
            out.append('""')
            i += 1
            while i < n:
                if src[i] == "\\":
                    i += 2
                    continue
                if src[i] == '"':
                    i += 1
                    break
                i += 1
        elif c == "'":
            out.append("''")
            i += 1
            while i < n:
                if src[i] == "\\":
                    i += 2
                    continue
                if src[i] == "'":
                    i += 1
                    break
                i += 1
        else:
            out.append(c)
            i += 1
    return "".join(out)


def check_balanced_braces(path, stripped):
    depth = 0
    for ch in stripped:
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth < 0:
                check(False, f"{os.path.relpath(path, ROOT)}: unmatched closing '}}'")
                return
    check(depth == 0, f"{os.path.relpath(path, ROOT)}: unclosed brace depth={depth}")


def descriptor_to_java_base(desc):
    # Strip array dimensions
    arr = ""
    while desc.startswith("["):
        arr += "[]"
        desc = desc[1:]
    prim = {
        "V": "void",
        "Z": "boolean",
        "B": "byte",
        "S": "short",
        "C": "char",
        "I": "int",
        "J": "long",
        "F": "float",
        "D": "double",
    }
    if desc in prim:
        return prim[desc] + arr
    if desc.startswith("L") and desc.endswith(";"):
        fq = desc[1:-1].replace("/", ".")
        return fq.split(".")[-1].split("$")[-1] + arr
    return desc + arr


def split_smali_params(param_str):
    params = []
    i = 0
    n = len(param_str)
    while i < n:
        start = i
        while i < n and param_str[i] == "[":
            i += 1
        if i >= n:
            break
        if param_str[i] == "L":
            end = param_str.find(";", i)
            if end < 0:
                break
            i = end + 1
        else:
            i += 1
        params.append(param_str[start:i])
    return params


def normalize_java_type(t):
    t = re.sub(r"<[^>]+>", "", t).strip()
    t = re.sub(r"\s+", "", t)
    # Collapse qualified names like android.location.Location -> Location, java.lang.Object -> Object
    if "." in t:
        dims = ""
        while t.endswith("[]"):
            dims += "[]"
            t = t[:-2]
        t = t.split(".")[-1] + dims
    return t


def parse_top_level_class_members(java_src, stripped_src):
    """Extracts top-level methods and fields with visibility and erased types."""
    methods = {}  # name -> list of (is_public, is_static, ret_type, [param_types])
    fields = {}   # name -> (is_public, is_static, field_type)

    # Scan stripped_src character-by-character tracking brace & paren depth
    # Top-level class members start at brace depth 1.
    depth = 0
    i = 0
    n = len(stripped_src)
    while i < n:
        ch = stripped_src[i]
        if ch == "{":
            depth += 1
            i += 1
        elif ch == "}":
            depth -= 1
            i += 1
        elif depth == 1 and not ch.isspace() and ch != ";":
            # Skip annotations at depth 1
            if ch == "@":
                i += 1
                while i < n and (stripped_src[i].isalnum() or stripped_src[i] in "_."):
                    i += 1
                if i < n and stripped_src[i] == "(":
                    pdepth = 1
                    i += 1
                    while i < n and pdepth > 0:
                        if stripped_src[i] == "(":
                            pdepth += 1
                        elif stripped_src[i] == ")":
                            pdepth -= 1
                        i += 1
                continue

            # Skip static/instance initializer blocks
            start = i
            pdepth = 0
            bdepth = 0
            in_eq = False
            while i < n:
                c = stripped_src[i]
                if c == "(":
                    pdepth += 1
                elif c == ")" and pdepth > 0:
                    pdepth -= 1
                elif c == "{":
                    if not in_eq and pdepth == 0:
                        # Method body or initializer block starts
                        header = stripped_src[start:i].strip()
                        # Advance past matching '}'
                        depth += 1
                        i += 1
                        while i < n and depth > 1:
                            if stripped_src[i] == "{":
                                depth += 1
                            elif stripped_src[i] == "}":
                                depth -= 1
                            i += 1
                        break
                    bdepth += 1
                elif c == "}":
                    bdepth -= 1
                elif c == "=" and pdepth == 0 and bdepth == 0:
                    in_eq = True
                elif c == ";" and pdepth == 0 and bdepth == 0:
                    header = stripped_src[start:i].strip()
                    i += 1
                    in_eq_decl = header
                    header = None
                    # Process field declaration(s)
                    clean_f = re.sub(
                        r"\b(public|private|protected|static|final|transient|volatile)\b",
                        "",
                        in_eq_decl,
                    ).strip()
                    # Drop generics like List<Foo> -> List
                    while re.search(r"<[^<>]*>", clean_f):
                        clean_f = re.sub(r"<[^<>]*>", "", clean_f)
                    tokens_mod = in_eq_decl.split()
                    is_public = "public" in tokens_mod
                    is_static = "static" in tokens_mod
                    mf = re.match(r"^([\w.$<>\[\]?]+)\s+(.+)$", clean_f, re.S)
                    if mf:
                        f_type = normalize_java_type(mf.group(1))
                        rest = mf.group(2)
                        # Split comma-separated declarators at parens/brackets depth 0
                        pieces = []
                        cur = []
                        pd = 0
                        bd = 0
                        for rc in rest:
                            if rc == "(":
                                pd += 1
                            elif rc == ")":
                                pd -= 1
                            elif rc == "{":
                                bd += 1
                            elif rc == "}":
                                bd -= 1
                            if rc == "," and pd == 0 and bd == 0:
                                pieces.append("".join(cur))
                                cur = []
                            else:
                                cur.append(rc)
                        if cur:
                            pieces.append("".join(cur))
                        for piece in pieces:
                            lhs = piece.split("=", 1)[0].strip()
                            f_name = re.sub(r"[\[\]\s]+", "", lhs)
                            if f_name and re.match(r"^\w+$", f_name):
                                fields[f_name] = (is_public, is_static, f_type)
                    header = None
                    break
                i += 1
            else:
                header = None

            if header:
                if header.startswith("static") and "(" not in header:
                    continue
                if header.startswith("final ") or " class " in f" {header} " or " interface " in f" {header} " or " enum " in f" {header} ":
                    if " class " in f" {header} " or " interface " in f" {header} " or " enum " in f" {header} ":
                        continue
                # Method signature: strip trailing throws clause outside parens
                last_rp = header.rfind(")")
                if last_rp > 0:
                    header_sig = header[:last_rp + 1].strip()
                    tokens_mod = header_sig.split()
                    is_public = "public" in tokens_mod
                    is_static = "static" in tokens_mod
                    cleaned = re.sub(
                        r"\b(public|private|protected|static|final|synchronized|native|strictfp|abstract)\b",
                        "",
                        header_sig,
                    ).strip()
                    mm = re.match(r"^(?:<[^>]+>\s+)?([\w.$<>\[\]?]+)\s+(\w+)\s*\((.*)\)$", cleaned, re.S)
                    if mm:
                        ret_t = normalize_java_type(mm.group(1))
                        m_name = mm.group(2)
                        raw_params = mm.group(3).strip()
                        p_types = []
                        if raw_params:
                            p_parts = []
                            cur = []
                            gdepth = 0
                            for pc in raw_params:
                                if pc == "<":
                                    gdepth += 1
                                elif pc == ">":
                                    gdepth -= 1
                                if pc == "," and gdepth == 0:
                                    p_parts.append("".join(cur).strip())
                                    cur = []
                                else:
                                    cur.append(pc)
                            if cur:
                                p_parts.append("".join(cur).strip())
                            for pp in p_parts:
                                pp = re.sub(r"\bfinal\b", "", pp).strip()
                                toks = pp.rsplit(None, 1)
                                if toks:
                                    p_types.append(normalize_java_type(toks[0]))
                        methods.setdefault(m_name, []).append((is_public, is_static, ret_t, p_types))
        else:
            i += 1
    return methods, fields


def load_all_java_modules():
    modules = {}
    java_files = sorted(glob.glob(os.path.join(EXT_JAVA_DIR, "*.java")))
    check(len(java_files) >= 40, f"Expected >=40 extension java files, found {len(java_files)}")
    for jf in java_files:
        name = os.path.basename(jf)
        cls_name = name[:-5]
        raw = open(jf, encoding="utf-8").read()
        stripped = strip_comments_and_strings(raw)
        check_balanced_braces(jf, stripped)
        if name in STRICT_NO_LAMBDA_NO_ANON_FILES:
            lam_count = len(re.findall(r"->", stripped))
            check(lam_count == 0, f"{name}: found {lam_count} Java lambdas (banned for D8 safety)")
            anon_count = len(re.findall(r"new\s+[\w.]+\s*\([^;{)]*\)\s*\{", stripped))
            check(anon_count == 0, f"{name}: found {anon_count} anonymous inner classes (banned for D8 safety)")
        methods, fields = parse_top_level_class_members(raw, stripped)
        modules[cls_name] = {
            "path": jf,
            "raw": raw,
            "stripped": stripped,
            "methods": methods,
            "fields": fields,
        }
    return modules


def verify_kotlin_patch_contracts(modules):
    kt_files = sorted(glob.glob(os.path.join(PATCH_KT_DIR, "**", "*.kt"), recursive=True))
    check(len(kt_files) >= 3, f"Expected Kotlin patch files under {PATCH_KT_DIR}")

    var_bindings = {
        "MOBILE_CAMERAS": "MobileSpeedCameras",
        "steerType": "Steer",
        "savedOnMap": "SavedOnMap",
    }

    method_ref_re = re.compile(
        r"(Lorg/ungoogled/ui/([A-Za-z0-9_]+);|\$(?:MOBILE_CAMERAS|steerType|savedOnMap))->([A-Za-z0-9_]+)\(([^)]*)\)([\[A-Za-z0-9_/$;]+)"
    )
    field_ref_re = re.compile(
        r"(Lorg/ungoogled/ui/([A-Za-z0-9_]+);|\$(?:MOBILE_CAMERAS|steerType|savedOnMap))->([A-Za-z0-9_]+):([\[A-Za-z0-9_/$;]+)"
    )

    verified_refs = 0
    for kt in kt_files:
        rel_kt = os.path.relpath(kt, ROOT)
        src = open(kt, encoding="utf-8").read()

        # Check markPatched("fooPatched") against Shapes.java
        for mp in re.finditer(r'markPatched\(\s*"([A-Za-z0-9_]+)"\s*\)', src):
            m_name = mp.group(1)
            verified_refs += 1
            check(
                m_name in modules["Shapes"]["methods"],
                f"{rel_kt}: markPatched(\"{m_name}\") has no matching method in Shapes.java",
            )

        # Check all smali method calls into Lorg/ungoogled/ui/...
        for mm in method_ref_re.finditer(src):
            owner_tok, direct_cls, m_name, raw_params, raw_ret = mm.groups()
            cls_name = direct_cls or var_bindings[owner_tok[1:]]
            expected_ret = descriptor_to_java_base(raw_ret)
            expected_params = [descriptor_to_java_base(d) for d in split_smali_params(raw_params)]
            verified_refs += 1

            check(cls_name in modules, f"{rel_kt}: missing target class {cls_name}.java")
            if cls_name not in modules:
                continue
            cands = modules[cls_name]["methods"].get(m_name, [])
            matched = [
                sig for sig in cands
                if sig[2] == expected_ret and sig[3] == expected_params
            ]
            check(
                len(matched) >= 1,
                f"{rel_kt}: smali call {cls_name}->{m_name}({','.join(expected_params)}){expected_ret} "
                f"does not match any method in {cls_name}.java (found: {cands})",
            )
            if matched:
                line_start = src.rfind("\n", 0, mm.start()) + 1
                line_end = src.find("\n", mm.end())
                line = src[line_start:line_end if line_end >= 0 else len(src)]
                if "invoke-static" in line and not (cls_name == "Steer" and m_name == "travelModeSpec"):
                    check(
                        any(sig[0] for sig in matched),
                        f"{rel_kt}: injected Maps hook {cls_name}.{m_name} MUST be public for cross-package ART access",
                    )

        for fm in field_ref_re.finditer(src):
            owner_tok, direct_cls, f_name, raw_f_type = fm.groups()
            cls_name = direct_cls or var_bindings[owner_tok[1:]]
            expected_ft = descriptor_to_java_base(raw_f_type)
            verified_refs += 1
            check(cls_name in modules, f"{rel_kt}: missing target class {cls_name}.java")
            if cls_name in modules:
                finfo = modules[cls_name]["fields"].get(f_name)
                check(
                    finfo is not None and finfo[2] == expected_ft,
                    f"{rel_kt}: smali field {cls_name}->{f_name}:{expected_ft} not found/mismatched ({finfo})",
                )

    check(verified_refs >= 12, f"Expected >=12 Kotlin->Java hook references verified, only found {verified_refs}")

    mpkt = open(
        os.path.join(PATCH_KT_DIR, "org", "ungoogled", "patches", "maps", "ui", "speed", "MobileSpeedCamerasPatch.kt"),
        encoding="utf-8",
    ).read()
    for spec_key in ("zf=", "tf=", "tm=", "bf=", "tlf=", "crx=", "crd=", "cm=", "pm=", "fm=", "nm=", "cmg=", "gts=", "stg=", "aoqaf=", "bc=", "bds=", "ll=", "cp="):
        check(spec_key in mpkt, f"MobileSpeedCamerasPatch.kt missing cameraSpec key {spec_key}")
    for steer_key in ("rtm=", "ttm=", "req=", "sess=", "rec=", "sub="):
        check(steer_key in mpkt, f"MobileSpeedCamerasPatch.kt missing travelModeSpec key {steer_key}")
    for bridge_key in ('"zf"', '"tf"', '"tm"', '"bf"', '"tlf"', '"crx"', '"crd"', '"cm"', '"gts"', '"stg"', '"bc"', '"bds"', '"ll"', '"cp"'):
        check(
            bridge_key in modules["MapsCameraBridge"]["raw"],
            f"MapsCameraBridge.java missing cameraSpec parser key {bridge_key}",
        )
    for msc_key in ('"pm"', '"fm"'):
        check(
            msc_key in modules["MobileSpeedCameras"]["raw"],
            f"MobileSpeedCameras.java missing cameraSpec parser key {msc_key}",
        )
    for steer_parse_key in ('"rtm"', '"ttm"', '"req"', '"sess"', '"rec"'):
        check(
            steer_parse_key in modules["Steer"]["raw"],
            f"Steer.java missing travelModeSpec parser key {steer_parse_key}",
        )

    check("org.ungoogled.ui.MobileWatcherService" in mpkt, "MobileSpeedCamerasPatch.kt missing MobileWatcherService manifest entry")
    check("com.google.android.gms.car.application" in mpkt, "MobileSpeedCamerasPatch.kt missing Android Auto car metadata")
    check('<uses name="notification" />' in mpkt, "MobileSpeedCamerasPatch.kt missing Android Auto notification capability")
    check("Lorg/ungoogled/car/FrameRelay;" in mpkt and "drawFrame" in mpkt and "onFrameRelay" in mpkt,
          "MobileSpeedCamerasPatch.kt missing FrameRelay -> BlitzerCarOverlay hook")
    check("0x7f" not in mpkt, "MobileSpeedCamerasPatch.kt must resolve resource IDs via mapsId() with zero hardcoded 0x7f hex IDs")

    car_kt = os.path.join(PATCH_KT_DIR, "org", "ungoogled", "patches", "maps", "car", "CarAppServicePatch.kt")
    check(os.path.isfile(car_kt), "CarAppServicePatch.kt missing from patches/")
    if os.path.isfile(car_kt):
        car_src = open(car_kt, encoding="utf-8").read()
        check("androidx.car.app.CarAppService" in car_src and "default = true" in car_src,
              "CarAppServicePatch.kt must enable Android Auto Car App Library service by default")

    hide_ai_asks = modules.get("HideAi", {}).get("methods", {}).get("askMaps", [])
    check(
        any(sig[0] and sig[1] and sig[2] == "boolean" and sig[3] == ["boolean"] for sig in hide_ai_asks),
        "HideAi.java missing public static boolean askMaps(boolean) required by upstream HideAiPatch",
    )


def verify_cross_module_java_references(modules):
    for cls_name, info in modules.items():
        stripped = info["stripped"]
        for target in ("BlitzerApiClient", "BlitzerCarOverlay", "OsmRoadMatcher", "MapsCameraBridge", "CameraScreenProjector",
                       "MobileSpeedCameras", "SavedOnMap", "Steer", "Chime", "NavMute", "Shapes"):
            for m in re.finditer(rf"\b{target}\.([A-Za-z_][A-Za-z0-9_]*)\b", stripped):
                member = m.group(1)
                if member == "class":
                    continue
                tgt = modules[target]
                # Could be a method, field, or nested static class
                nested_cls = bool(re.search(rf"\b(?:class|interface|enum)\s+{re.escape(member)}\b", tgt["stripped"]))
                is_method = member in tgt["methods"]
                is_field = member in tgt["fields"]
                check(
                    is_method or is_field or nested_cls,
                    f"{cls_name}.java references unknown member {target}.{member}",
                )


def verify_regression_invariants(modules):
    saved = modules["SavedOnMap"]["stripped"]
    steer = modules["Steer"]["stripped"]
    msc = modules["MobileSpeedCameras"]["stripped"]
    api = modules["BlitzerApiClient"]["raw"]

    # Invariant 1: SavedOnMap.keepGeneratorEnabledOnRoute() must NOT depend on transit suppression
    # (Returning false causes Maps' route toggle controller to call owner.disable(), hiding browse pins permanently)
    m_keep = re.search(r"keepGeneratorEnabledOnRoute\s*\(\s*\)\s*\{([^}]*)\}", saved, re.S)
    check(m_keep is not None, "SavedOnMap.keepGeneratorEnabledOnRoute() not found")
    if m_keep:
        body = m_keep.group(1)
        check(
            "isNonDrivingNavSuppressed" not in body and "navNonDrivingHint" not in body,
            "REGRESSION: SavedOnMap.keepGeneratorEnabledOnRoute() must never depend on Steer transit state!",
        )

    # Invariant 2: Steer.isNonDrivingNavSuppressed() must fail open outside nav and respect live driving signals
    m_sup = re.search(r"isNonDrivingNavSuppressed\s*\(\s*\)\s*\{([^}]*)\}", steer, re.S)
    check(m_sup is not None, "Steer.isNonDrivingNavSuppressed() not found")
    if m_sup:
        body = m_sup.group(1)
        check("if (!nav) return false;" in re.sub(r"\s+", " ", body),
              "REGRESSION: Steer.isNonDrivingNavSuppressed() must return false when !nav")
        check("lastLiveDrivingSignalElapsed" in body and "navSessionStartElapsed" in body,
              "REGRESSION: Steer.isNonDrivingNavSuppressed() must yield to live driving signals")

    # Invariant 3: Steer.navigation(false) must reset transit/mode state and clear SavedOnMap route state
    m_nav = re.search(r"static void navigation\s*\(\s*boolean on\s*\)\s*\{(.*?)\n    \}", steer, re.S)
    check(m_nav is not None, "Steer.navigation(boolean) not found")
    if m_nav:
        body = m_nav.group(1)
        for token in ("navNonDrivingHint = false;", "directionsMode = -1;",
                      "routeClosedSinceSession = true;", "SavedOnMap.clearRouteDrawn();"):
            check(token in body, f"REGRESSION: Steer.navigation(boolean) missing '{token}' on nav exit")

    # Invariant 4: MobileSpeedCameras.applyNavigatingState must sync Steer, invalidate cache, reset alert, refresh SavedOnMap
    m_apply = re.search(r"applyNavigatingState\s*\(\s*boolean on\s*\)\s*\{(.*?)\n    \}", msc, re.S)
    check(m_apply is not None, "MobileSpeedCameras.applyNavigatingState(boolean) not found")
    if m_apply:
        body = m_apply.group(1)
        for token in ("Steer.navigation(on);", "invalidateMemoizedLists();",
                      "resetActiveNavAlert();", "SavedOnMap.refreshNow();"):
            check(token in body, f"REGRESSION: MobileSpeedCameras.applyNavigatingState() missing '{token}'")

    # Invariant 5: Production endpoints intact in BlitzerApiClient defaults
    check('BLITZER_BASE = "https://www.blitzer.de";' in api,
          "BlitzerApiClient.BLITZER_BASE default was altered from production URL")
    check("https://lz4.overpass-api.de/api/interpreter" in api,
          "BlitzerApiClient.OVERPASS_SERVERS default lost production endpoints")

    # Invariant 6: Multi-layer pin-layer safety mechanism (anti-disable + LRU + watchdog + overlay failsafe)
    overlay = modules["MobileCameraOverlay"]["stripped"]
    m_ov = re.search(r"overrideShown\s*\([^)]*\)\s*\{(.*?)\n    \}", saved, re.S)
    check(m_ov is not None, "SavedOnMap.overrideShown() not found")
    if m_ov:
        ov_body = m_ov.group(1)
        check("keepGeneratorEnabledOnRoute()" in ov_body,
              "REGRESSION: SavedOnMap.overrideShown() must block disable calls whenever keepGeneratorEnabledOnRoute() is true")
    check("MAX_GENERATORS = 12;" in saved and "evictIdx" in saved,
          "REGRESSION: SavedOnMap.trackGenerator() must preserve active generators with LRU eviction")
    check("!route || !maps.isEmpty() || !mapsPlaces.containsKey(labels)" in saved,
          "REGRESSION: SavedOnMap.withLocal() must not overwrite saved Maps places with an empty route list")
    for token in ("runSafetyWatchdog()", "schedulePostTransitionVerify()", "isNativePinsFailsafeActive()"):
        check(token in saved, f"REGRESSION: SavedOnMap missing safety mechanism '{token}'")
    check("SavedOnMap.runSafetyWatchdog()" in overlay,
          "REGRESSION: MobileCameraOverlay must invoke SavedOnMap.runSafetyWatchdog()")
    check("SavedOnMap.isNativePinsFailsafeActive()" in overlay,
          "REGRESSION: MobileCameraOverlay must engage overlay failsafe via SavedOnMap.isNativePinsFailsafeActive()")
    check("SavedOnMap.schedulePostTransitionVerify()" in steer,
          "REGRESSION: Steer must trigger SavedOnMap.schedulePostTransitionVerify() when closing routes/transit")
    check("isRealNavPinOverlayActive" in modules["MobileSpeedCameras"]["methods"],
          "REGRESSION: MobileSpeedCameras.isRealNavPinOverlayActive() not found")
    check(overlay.count("MobileSpeedCameras.isRealNavPinOverlayActive()") >= 2,
          "REGRESSION: MobileCameraOverlay must check MobileSpeedCameras.isRealNavPinOverlayActive() in syncNavViews() and syncMinModeNavViews()")
    m_mode_active = re.search(r"private boolean isModeActive\s*\(\s*\)\s*\{([^}]*(?:\{[^}]*\}[^}]*)*)\}", overlay, re.S)
    check(m_mode_active is not None, "NavRoadMarkersView.isModeActive() not found")
    if m_mode_active:
        ma_body = m_mode_active.group(1)
        check("MobileSpeedCameras.isNavigating()" in ma_body and "MobileSpeedCameras.NAV || MobileSpeedCameras.MAP" in ma_body,
              "REGRESSION: NavRoadMarkersView.isModeActive() must stay active during driving nav for NAV or MAP regardless of RENDER_MODE")
    check(overlay.count("SavedOnMap.runSafetyWatchdog()") >= 2,
          "REGRESSION: MobileCameraOverlay must call SavedOnMap.runSafetyWatchdog() in both browse and active navigation")
    check("MobileSpeedCameras.isRealNavPinOverlayActive()" in saved,
          "REGRESSION: SavedOnMap must coordinate with MobileSpeedCameras.isRealNavPinOverlayActive()")

    # Invariant 7: Check all test & shim Java files for balanced braces and valid cross-module references
    test_dir = os.path.join(ROOT, "extensions", "extension", "src", "test")
    for tf in sorted(glob.glob(os.path.join(test_dir, "**", "*.java"), recursive=True)):
        raw = open(tf, encoding="utf-8").read()
        stripped = strip_comments_and_strings(raw)
        check_balanced_braces(tf, stripped)
        if os.path.join("src", "test", "java") in tf:
            name = os.path.basename(tf)
            for target in ("BlitzerApiClient", "BlitzerCarOverlay", "OsmRoadMatcher", "MapsCameraBridge", "CameraScreenProjector",
                           "MobileSpeedCameras", "SavedOnMap", "Steer", "Chime", "NavMute", "Shapes"):
                for m in re.finditer(rf"\b{target}\.([A-Za-z_][A-Za-z0-9_]*)\b", stripped):
                    member = m.group(1)
                    if member == "class":
                        continue
                    tgt = modules[target]
                    nested_cls = bool(re.search(rf"\b(?:class|interface|enum)\s+{re.escape(member)}\b", tgt["stripped"]))
                    is_method = member in tgt["methods"]
                    is_field = member in tgt["fields"]
                    check(
                        is_method or is_field or nested_cls,
                        f"test/{name} references unknown member {target}.{member}",
                    )

    # Invariant 7: Icon sets must be unique across all 8 slots, never collide REDLIGHT with MOBILE/STOP,
    # never use road-closed glyphs (⛔, 🚫, ❌, 🚧), and browse mode must not aggressively cull/collapse pins.
    msc_raw = modules["MobileSpeedCameras"]["raw"]
    forbidden_glyphs = {"\\u26D4", "\\uD83D\\uDEAB", "\\u274C", "\\uD83D\\uDEA7"}
    m_preset = re.search(r"static String presetEmojiForSlot\s*\([^)]*\)\s*\{(.*?)\n    \}", msc_raw, re.S)
    check(m_preset is not None, "MobileSpeedCameras.presetEmojiForSlot() not found")
    if m_preset:
        pbody = m_preset.group(1)
        style_blocks = re.split(r"\bcase ICON_STYLE_[A-Z]+:[^\n]*|\bdefault:\s*//\s*ICON_STYLE_[A-Z]+[^\n]*", pbody)
        style_blocks = [b for b in style_blocks if "ICON_SLOT_REDLIGHT" in b]
        check(len(style_blocks) == 4, f"Expected 4 icon style blocks in presetEmojiForSlot, found {len(style_blocks)}")
        for idx, blk in enumerate(style_blocks):
            slot_map = {}
            for sm in re.finditer(r"case (ICON_SLOT_[A-Z]+):\s*return\s*\"([^\"]+)\"", blk):
                slot_map[sm.group(1)] = sm.group(2)
            md = re.search(r"default:\s*return\s*\"([^\"]+)\"", blk)
            if md:
                slot_map["ICON_SLOT_MOBILE"] = md.group(1)
            check(len(slot_map) == 8, f"Icon style block {idx} expected 8 slots, found {len(slot_map)}: {sorted(slot_map.keys())}")
            vals = list(slot_map.values())
            check(len(set(vals)) == len(vals), f"REGRESSION: Icon style block {idx} has duplicate emojis: {slot_map}")
            for slot_name, glyph in slot_map.items():
                check(glyph not in forbidden_glyphs, f"REGRESSION: Icon style block {idx} {slot_name} uses road-closed glyph {glyph}")
            check(slot_map.get("ICON_SLOT_REDLIGHT") != slot_map.get("ICON_SLOT_MOBILE"),
                  f"REGRESSION: Icon style block {idx} red-light collides with mobile")
            check(slot_map.get("ICON_SLOT_REDLIGHT") != slot_map.get("ICON_SLOT_STOP"),
                  f"REGRESSION: Icon style block {idx} red-light collides with stop")

    sc_src = modules["SpeedCameras"]["raw"]
    m_sc_fb = re.search(r"Fallback when SpeedCameras patch is installed without MobileSpeedCameras(.*?)\n    \}", sc_src, re.S)
    check(m_sc_fb is not None, "SpeedCameras fallback emoji block not found")
    if m_sc_fb:
        fb = m_sc_fb.group(1)
        for bad in forbidden_glyphs:
            check(bad not in fb, f"REGRESSION: SpeedCameras fallback uses road-closed glyph {bad}")
        fb_red = re.search(r'case RED_LIGHT:\s*return\s*"([^"]+)"', fb)
        fb_stop = re.search(r'case STOP:\s*return\s*"([^"]+)"', fb)
        check(fb_red and fb_stop and fb_red.group(1) != fb_stop.group(1),
              "REGRESSION: SpeedCameras fallback red-light collides with stop")

    m_max_norm = re.search(r"MAX_NORMAL_PINS\s*=\s*(\d+);", msc_raw)
    check(m_max_norm is not None and int(m_max_norm.group(1)) >= 2000,
          "REGRESSION: MobileSpeedCameras.MAX_NORMAL_PINS too low (causes pins to vanish on zoom/pan)")
    check("AUTO_LOAD_MIN_ZOOM" in msc_raw,
          "REGRESSION: MobileSpeedCameras.AUTO_LOAD_MIN_ZOOM missing (passive auto-load must cap when zoomed out too far)")
    check("slotExtra" not in modules["MobileCameraOverlay"]["raw"],
          "REGRESSION: MobileCameraOverlay must not collapse pins into +N clusters on zoom")
    check("ungoogled:mobile:v3:" in msc_raw and "ungoogled:cameras:v3:" in sc_src,
          "List ID version should be :v3: with icon hash so Google Maps refreshes preset and custom icon edits immediately")
    check("ICON_OVERRIDE_GEN" in msc_raw and "CUSTOM_ICON_OVERRIDES" in msc_raw,
          "MobileSpeedCameras custom icon override tracking missing")

    # Ensure all in-process test-drive / spoof / overlay symbols were completely removed from Maps
    mpkt_src = open(
        os.path.join(PATCH_KT_DIR, "org", "ungoogled", "patches", "maps", "ui", "speed", "MobileSpeedCamerasPatch.kt"),
        encoding="utf-8",
    ).read()
    check("GpsSpoofer" not in modules, "GpsSpoofer.java must not exist inside Google Maps extension")
    check("GpsSpoofer" not in mpkt_src and "LmHookSpec" not in mpkt_src,
          "MobileSpeedCamerasPatch.kt must not contain GPS spoofing or LocationManager hook specs")
    for mod_name in ("MobileSpeedCameras", "MobileCameraOverlay", "CustomizationActivity", "Steer", "SavedOnMap", "MapsCameraBridge", "Shapes"):
        mod_stripped = modules[mod_name]["stripped"]
        for legacy in ("DebugSimRoadView", "DebugNavBarView", "debugNavActive", "isNavOrDebugActive", "stopDebugNav", "requestStartDebugNav",
                       "SpoofControlBarView", "PAGE_SPOOF", "GpsSpoofer"):
            check(legacy not in mod_stripped, f"Legacy test-drive/spoof symbol '{legacy}' still present in {mod_name}.java")


def main():
    modules = load_all_java_modules()
    verify_kotlin_patch_contracts(modules)
    verify_cross_module_java_references(modules)
    verify_regression_invariants(modules)

    if errors:
        print(f"CONTRACT CHECK FAILED ({len(errors)} error(s) across {checks_run} checks):", file=sys.stderr)
        for e in errors:
            print(f"  FAIL: {e}", file=sys.stderr)
        sys.exit(1)

    print(f"ALL CONTRACTS PASSED ({checks_run} checks across {len(modules)} Java modules & Kotlin patches)")


if __name__ == "__main__":
    main()
