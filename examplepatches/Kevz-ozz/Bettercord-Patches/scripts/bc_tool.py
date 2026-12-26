#!/usr/bin/env python3
"""Developer navigation, modular JS stitch/sync, route validation, and state audit CLI."""
import argparse
import hashlib
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
JS_DIR = ROOT / "patches" / "src" / "main" / "js"
BOOTSTRAP = ROOT / "patches" / "src" / "main" / "resources" / "bettercord" / "bootstrap.js"
EXT_ROOT = ROOT / "extensions"

# 1-based inclusive start lines matched to clean top-level boundaries inside bootstrap.js IIFE.
SPLIT_TARGETS = [
    ("00_core.js", None),
    ("10_ui_and_quests.js", r"^    function cloneTree\("),
    ("20_social_voice_emoji.js", r"^    // Discord design-system parts traced"),
    ("30_themes_shop.js", r"^    function LiveThemeStudioModal\("),
    ("40_features_a.js", r"^    // 1\. Confirm before calling"),
    ("50_features_b.js", r"^    // 69\. Copy Code Blocks"),
    ("60_hub_ai_notify.js", r"^    function BettercordHubPage\("),
    ("70_activate_init.js", r"^    function activatePlugins\("),
]


def _js_parts():
    if not JS_DIR.is_dir():
        return []
    return sorted(p for p in JS_DIR.iterdir() if p.is_file() and p.suffix == ".js")



def gradle_version():
    """Read `version = ...` from gradle.properties if present (single source of truth)."""
    gp = ROOT / "gradle.properties"
    if not gp.is_file():
        return None
    m = re.search(r"^version\s*=\s*(\S+)", gp.read_text(encoding="utf-8"), re.MULTILINE)
    return m.group(1) if m else None


def _sync_revision(text: str, ver: str) -> str:
    return re.sub(
        r'(const revision\s*=\s*")[^"]+(")',
        lambda m: f"{m.group(1)}{ver}{m.group(2)}",
        text,
        count=1,
    )


def stitch(quiet: bool = False) -> bool:
    """Assemble sorted patches/src/main/js/*.js parts cleanly into bootstrap.js.

    Returns True when assembly succeeds (or when JS_DIR does not yet exist).
    """
    parts = _js_parts()
    if not parts:
        return True
    gver = gradle_version()
    chunks = []
    for idx, p in enumerate(parts):
        txt = p.read_text(encoding="utf-8")
        if idx == 0 and gver:
            synced = _sync_revision(txt, gver)
            if synced != txt:
                p.write_text(synced, encoding="utf-8", newline="\n")
                txt = synced
                if not quiet:
                    print(f"Synced revision -> {gver} in {p.relative_to(ROOT)} (from gradle.properties)")
        if txt and not txt.endswith("\n"):
            txt += "\n"
        chunks.append(txt)
    assembled = "".join(chunks)
    existing = BOOTSTRAP.read_text(encoding="utf-8") if BOOTSTRAP.is_file() else None
    if existing != assembled:
        BOOTSTRAP.write_text(assembled, encoding="utf-8", newline="\n")
        if not quiet:
            print(f"Stitched {len(parts)} modules -> {BOOTSTRAP.relative_to(ROOT)} ({len(assembled.splitlines())} lines)")
    elif not quiet:
        print(f"Stitched output already up to date ({len(parts)} modules)")
    return True


def check_sync() -> bool:
    """Verify bootstrap.js matches patches/src/main/js/*.js byte-for-byte."""
    parts = _js_parts()
    if not parts:
        return True
    expected = "".join(
        (t + ("\n" if t and not t.endswith("\n") else ""))
        for t in (p.read_text(encoding="utf-8") for p in parts)
    )
    actual = BOOTSTRAP.read_text(encoding="utf-8") if BOOTSTRAP.is_file() else ""
    if expected != actual:
        print("FAIL: bootstrap.js is out of sync with patches/src/main/js/*.js (run `python scripts/bc_tool.py stitch`)")
        return False
    gver = gradle_version()
    if gver:
        m = re.search(r'const revision\s*=\s*"([^"]+)"', actual)
        if m and m.group(1) != gver:
            print(f"FAIL: bootstrap.js revision {m.group(1)} != gradle.properties version {gver} (run `python scripts/bc_tool.py stitch`)")
            return False
    return True


def split_init(force: bool = False) -> None:
    """Split monolithic bootstrap.js into domain chunks under patches/src/main/js/ cleanly."""
    if _js_parts() and not force:
        raise SystemExit(f"{JS_DIR.relative_to(ROOT)} already populated (pass --force to re-split)")
    raw = BOOTSTRAP.read_text(encoding="utf-8")
    lines = raw.splitlines(keepends=True)
    starts = [0]
    for name, pat in SPLIT_TARGETS[1:]:
        found = None
        for idx in range(starts[-1] + 1, len(lines)):
            if re.search(pat, lines[idx]):
                found = idx
                break
        if found is None:
            raise SystemExit(f"Could not find anchor for {name}: {pat}")
        starts.append(found)
    JS_DIR.mkdir(parents=True, exist_ok=True)
    for idx, (name, _) in enumerate(SPLIT_TARGETS):
        s = starts[idx]
        e = starts[idx + 1] if idx + 1 < len(SPLIT_TARGETS) else len(lines)
        (JS_DIR / name).write_text("".join(lines[s:e]), encoding="utf-8", newline="")
        print(f"  wrote {name:<26} ({e - s:>5} lines)")
    if hashlib.sha256(BOOTSTRAP.read_bytes()).hexdigest() != hashlib.sha256(
        "".join((JS_DIR / n).read_text(encoding="utf-8") for n, _ in SPLIT_TARGETS).encode("utf-8")
    ).hexdigest():
        raise SystemExit("Byte-exact verification failed after split!")
    print("Split verified byte-for-byte against bootstrap.js.")


def cmd_map() -> None:
    """Print compact map of JS modules, key components, and Kotlin/Java extensions."""
    parts = _js_parts() or [BOOTSTRAP]
    print("=== JS Modules ===")
    for p in parts:
        lines = p.read_text(encoding="utf-8", errors="replace").splitlines()
        fns = [
            f"L{i}:{m.group(1)}"
            for i, l in enumerate(lines, 1)
            for m in [re.match(r"^    (?:async )?function ([A-Za-z0-9_]+)\(", l)]
            if m and (m.group(1)[0].isupper() or m.group(1) in ("activatePlugins", "nativeRegistry", "openAiToolsSheet", "aiReplyInvokeEngine", "shopRetryLoad"))
        ]
        print(f"  {p.relative_to(ROOT)} ({len(lines)} lines): " + ", ".join(fns[:18]) + (" ..." if len(fns) > 18 else ""))
    print("\n=== Kotlin / Java Extensions ===")
    for ext in sorted(list(EXT_ROOT.rglob("*.kt")) + list(EXT_ROOT.rglob("*.java"))):
        if "/stubs/" in str(ext).replace("\\", "/"):
            continue
        lines = ext.read_text(encoding="utf-8", errors="replace").splitlines()
        print(f"  {ext.relative_to(ROOT)} ({len(lines)} lines)")


def cmd_read(symbol: str, max_lines: int = 160) -> int:
    """Print source of a function or component across modular JS or extensions."""
    parts = _js_parts() or [BOOTSTRAP]
    pat = re.compile(rf"^\s*(?:async\s+)?(?:function|const|fun|private\s+fun|public\s+static\s+\S+)\s+{re.escape(symbol)}\b")
    search_files = parts + sorted(list(EXT_ROOT.rglob("*.kt")) + list(EXT_ROOT.rglob("*.java")))
    for p in search_files:
        lines = p.read_text(encoding="utf-8", errors="replace").splitlines()
        for i, line in enumerate(lines):
            if pat.search(line):
                indent = len(line) - len(line.lstrip(" "))
                end = min(len(lines), i + max_lines)
                brace_depth = 0
                seen_brace = False
                for j in range(i, end):
                    for ch in lines[j]:
                        if ch == "{":
                            brace_depth += 1
                            seen_brace = True
                        elif ch == "}":
                            brace_depth -= 1
                    if seen_brace and brace_depth <= 0 and j > i:
                        end = j + 1
                        break
                print(f"=== {p.relative_to(ROOT)}:{i+1}-{end} ===")
                for k in range(i, end):
                    print(f"{k+1}: {lines[k]}")
                return 0
    print(f"Symbol not found: {symbol}", file=sys.stderr)
    return 1


def cmd_routes() -> int:
    """Validate Bettercord Settings routes, FEATURE_ICONS, and navigation calls."""
    stitch(quiet=True)
    bs = BOOTSTRAP.read_text(encoding="utf-8", errors="replace")
    reg_routes = set(re.findall(r'(?:route\("|next\.|withOptions\("[^"]+"\s*,\s*"[^"]+"\s*,\s*")(BETTERCORD_[A-Z0-9_]+)', bs))
    if 'const P = "BETTERCORD_PLUGINS"' in bs:
        reg_routes.add("BETTERCORD_PLUGINS")
    open_calls = set(re.findall(r'openSettings\("(BETTERCORD_[A-Z0-9_]+)"', bs))
    go_calls = set(re.findall(r'go\("(BETTERCORD_[A-Z0-9_]+)"', bs))
    errors = []
    # Check static literal calls
    bad_open = sorted((open_calls | go_calls) - reg_routes)
    if bad_open:
        errors.append(f"Unregistered route literals: {bad_open}")
    # Check if dynamic k.toUpperCase() bypass is still used without FEATURE_PAGE_ROUTES
    uses_upper = bool(re.search(r'"BETTERCORD_"\s*\+\s*\w+\.toUpperCase\(\)', bs))
    has_map = "FEATURE_PAGE_ROUTES" in bs
    if uses_upper and not has_map:
        mismatches = []
        for m in re.finditer(r'withOptions\(\s*"[^"]+"\s*,\s*"([^"]+)"\s*,\s*"([^"]+)"', bs):
            if m.group(2) != "BETTERCORD_" + m.group(1).upper():
                mismatches.append(f"{m.group(1)}->{m.group(2)}")
        if mismatches:
            errors.append(f"Dynamic 'BETTERCORD_'+k.toUpperCase() breaks routes: {mismatches}")
    if errors:
        for e in errors:
            print("FAIL:", e)
        return 1
    print(f"OK: {len(reg_routes)} registered BETTERCORD_* routes verified cleanly.")
    return 0


def cmd_state_audit() -> int:
    """Find Settings UI components initializing draft state from settings.* without a syncing useEffect."""
    stitch(quiet=True)
    lines = BOOTSTRAP.read_text(encoding="utf-8", errors="replace").splitlines()
    warnings = []
    cur_fn, fn_start, fn_lines = None, 0, []

    def check_fn():
        if not cur_fn or not cur_fn.endswith("Settings"):
            return
        txt = "\n".join(fn_lines)
        states = re.findall(
            r"const \[([a-zA-Z0-9_]+),\s*set[A-Z][a-zA-Z0-9_]*\]\s*=\s*React\.useState\([^)]*settings\.([a-zA-Z0-9_]+)",
            txt,
        )
        if not states:
            return
        # Collect full useEffect(...) spans (single-line or multi-line)
        effect_chunks = []
        in_eff, depth = False, 0
        for l in fn_lines:
            if not in_eff and "useEffect" in l:
                in_eff = True
                depth = l.count("(") - l.count(")")
                effect_chunks.append(l)
                if depth <= 0:
                    in_eff = False
            elif in_eff:
                effect_chunks.append(l)
                depth += l.count("(") - l.count(")")
                if depth <= 0:
                    in_eff = False
        effect_blob = "\n".join(effect_chunks)
        missing = [f"{st}<-settings.{sk}" for st, sk in states if f"settings.{sk}" not in effect_blob]
        if missing:
            warnings.append(f"{cur_fn} (L{fn_start}): unsynced draft useState -> {missing}")

    for i, line in enumerate(lines, 1):
        m = re.match(r"^\s*function ([A-Z][A-Za-z0-9_]*)\(", line)
        if m:
            check_fn()
            cur_fn, fn_start, fn_lines = m.group(1), i, [line]
        elif cur_fn:
            fn_lines.append(line)
    check_fn()
    if warnings:
        for w in warnings:
            print("WARN:", w)
        return 1
    print("OK: All Settings draft states sync with settings.* via useEffect.")
    return 0


def main() -> None:
    parser = argparse.ArgumentParser(description="Bettercord dev navigation & modular JS tool")
    sub = parser.add_subparsers(dest="cmd", required=True)
    sub.add_parser("map", help="Show modular JS sections and extension sizes")
    p_read = sub.add_parser("read", help="Read a symbol cleanly from modular JS or extensions")
    p_read.add_argument("symbol")
    p_read.add_argument("--max-lines", type=int, default=160)
    sub.add_parser("stitch", help="Assemble patches/src/main/js/*.js into bootstrap.js")
    sub.add_parser("check-sync", help="Check modular JS matches bootstrap.js")
    p_split = sub.add_parser("split-init", help="Split bootstrap.js into patches/src/main/js/*.js")
    p_split.add_argument("--force", action="store_true")
    sub.add_parser("routes", help="Validate BETTERCORD_* route mappings")
    sub.add_parser("state-audit", help="Check Settings components for unsynced useState(settings.*)")
    args = parser.parse_args()

    if args.cmd == "map":
        cmd_map()
    elif args.cmd == "read":
        sys.exit(cmd_read(args.symbol, args.max_lines))
    elif args.cmd == "stitch":
        stitch()
    elif args.cmd == "check-sync":
        sys.exit(0 if check_sync() else 1)
    elif args.cmd == "split-init":
        split_init(force=args.force)
    elif args.cmd == "routes":
        sys.exit(cmd_routes())
    elif args.cmd == "state-audit":
        sys.exit(cmd_state_audit())


if __name__ == "__main__":
    main()
