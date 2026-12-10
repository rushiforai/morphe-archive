#!/usr/bin/env python3
"""Zero-mistake Bettercord feature scaffolder (bootstrap.js + DiscordPatches.kt + feature_hooks.cjs)."""
import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BOOTSTRAP = ROOT / "patches" / "src" / "main" / "resources" / "bettercord" / "bootstrap.js"
DISCORD_PATCHES = ROOT / "patches" / "src" / "main" / "kotlin" / "app" / "bettercord" / "patches" / "DiscordPatches.kt"
FEATURE_HOOKS = ROOT / "tests" / "feature_hooks.cjs"
PATCH_CONTRACTS = ROOT / "tests" / "patch_contracts.json"
VALID_CATEGORIES = ("appearance", "messages", "sending", "people", "servers", "quests", "advanced")


def insert_before(text: str, marker: str, addition: str, label: str) -> str:
    idx = text.find(marker)
    if idx < 0:
        raise SystemExit(f"Anchor not found for {label}: {marker!r}")
    return text[:idx] + addition + text[idx:]


def main():
    p = argparse.ArgumentParser(description="Scaffold a new Bettercord feature safely across JS, Kotlin, and tests")
    p.add_argument("--key", required=True, help="camelCase feature key (e.g. myNewFeature)")
    p.add_argument("--title", required=True, help="Human-readable title shown in Bettercord settings")
    p.add_argument("--desc", required=True, help="Short 1-sentence description")
    p.add_argument("--category", required=True, choices=VALID_CATEGORIES, help="Valid Bettercord settings category")
    p.add_argument("--modules", required=True, help="Comma-separated Metro module IDs (e.g. 1388,5155)")
    p.add_argument("--with-options", action="store_true", help="Scaffold a withOptions() page instead of a simple toggle()")
    p.add_argument("--dry-run", action="store_true", help="Preview insertions without modifying files")
    args = p.parse_args()

    key = args.key.strip()
    if not re.match(r"^[a-z][a-zA-Z0-9]*$", key):
        raise SystemExit(f"Invalid camelCase key: {key}")
    mod_ids = [int(m.strip()) for m in args.modules.split(",") if m.strip()]
    if not mod_ids:
        raise SystemExit("Provide at least one Metro module ID.")

    bs_src = BOOTSTRAP.read_text(encoding="utf-8")
    dp_src = DISCORD_PATCHES.read_text(encoding="utf-8")
    fh_src = FEATURE_HOOKS.read_text(encoding="utf-8")

    if re.search(rf"\bfeatures\.{re.escape(key)}\b", bs_src[:16000]) or re.search(rf'bundledPlugin\("{re.escape(key)}"', dp_src):
        raise SystemExit(f"Feature key `{key}` already exists!")

    # 1. selectModules (<16KB window)
    mod_arr = f"[{', '.join(str(m) for m in mod_ids)}]"
    sel_line = (
        f"    if (features.{key}) targetModules[{mod_ids[0]}] = 1;\n"
        if len(mod_ids) == 1
        else f"    if (features.{key}) selectModules({mod_arr});\n"
    )
    bs_next = insert_before(bs_src, '    const revision = "', sel_line, "selectModules")

    # 2. settings default
    bs_next = insert_before(bs_next, "    function defaultSettings() {", f"    settings.{key} = false;\n", "settings default")

    # 3. UI registration (toggle or withOptions)
    upper_key = key.upper()
    pascal_key = key[0].upper() + key[1:]
    if args.with_options:
        ui_code = (
            f"    function {pascal_key}Settings() {{\n"
            f'        useSettings("{key}");\n'
            f"        useLanguage();\n"
            f"        const ui = reviewUI();\n"
            f"        if (!React || !RN) return null;\n"
            f'        return settingsBody(ui, [\n'
            f'            footnote("note", tr({args.desc!r}))\n'
            f"        ]);\n"
            f"    }}\n"
            f'    withOptions("{args.category}", "{key}", "BETTERCORD_{upper_key}", "{args.title}", "{args.desc}", "{args.title}", {pascal_key}Settings);\n'
        )
    else:
        ui_code = f'    toggle("{args.category}", "{key}", "{args.title}", "{args.desc}");\n'
    bs_next = insert_before(bs_next, "    function ExtensionsSettings()", ui_code, "UI registration")

    # 4. tests/patch_contracts.json
    contracts = [[m, "default"] for m in mod_ids]
    pc_obj = json.loads(PATCH_CONTRACTS.read_text(encoding="utf-8"))
    pc_obj[key] = contracts

    # 5. activatePlugins case stubs for any module ID not already handled
    act_idx = bs_next.find("function activatePlugins(")
    act_slice = bs_next[act_idx:]
    new_cases = ""
    for m in mod_ids:
        if not re.search(rf"\bcase\s+{m}\s*:", act_slice):
            new_cases += (
                f"            case {m}:\n"
                f"                // TODO({key}): verify export via bc_inspect.py hbc-mod {m}\n"
                f"                return features.{key} ? exports : exports;\n"
            )
    if new_cases:
        bs_next = insert_before(bs_next, "            default:\n                return exports;", new_cases, "activatePlugins")

    # 6. DiscordPatches.kt bundledPlugin
    dp_line = f'\n@Suppress("unused")\nval {key}Patch = bundledPlugin("{key}", "{args.title}",\n    "{args.desc}")\n'
    dp_next = dp_src.rstrip() + "\n" + dp_line

    # 7. tests/feature_hooks.cjs starter test
    fh_stub = (
        f'\ntest("{key}: OFF passthrough", () => {{\n'
        f'    assert.strictEqual(typeof settings.{key}, "boolean");\n'
        f"}});\n"
    )
    fh_next = fh_src.rstrip() + "\n" + fh_stub

    if args.dry_run:
        print(f"[DRY RUN] Scaffold preview for `{key}`:")
        print("  bootstrap.js:")
        print("   +", sel_line.strip())
        print("   +", f"settings.{key} = false;")
        print("   +", ui_code.strip().splitlines()[-1])
        print("   +", f"{key}:[{contracts}],")
        if new_cases:
            print("   + activatePlugins cases:", [m for m in mod_ids if f"case {m}:" in new_cases])
        print("  DiscordPatches.kt:")
        print("   +", dp_line.strip())
        print("  tests/feature_hooks.cjs:")
        print("   + OFF passthrough test")
        return

    BOOTSTRAP.write_text(bs_next, encoding="utf-8", newline="\n")
    PATCH_CONTRACTS.write_text(json.dumps(pc_obj, indent=2) + "\n", encoding="utf-8", newline="\n")
    DISCORD_PATCHES.write_text(dp_next, encoding="utf-8", newline="\n")
    FEATURE_HOOKS.write_text(fh_next, encoding="utf-8", newline="\n")
    subprocess.run(["node", "--check", str(BOOTSTRAP)], check=True)
    print(f"Scaffolded `{key}` cleanly! Next: implement the hook in bootstrap.js and run `python scripts/test_all.py --fast`.")


if __name__ == "__main__":
    main()
