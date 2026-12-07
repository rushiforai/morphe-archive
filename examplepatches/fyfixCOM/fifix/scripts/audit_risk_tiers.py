#!/usr/bin/env python3
"""Safe / Client-only / Account risk has to mean the same thing in three places, or a warning stops being read.

1. The three lists in the runtime (`RISKY_FEATURES`, `CLIENT_ONLY_FEATURES`, `NETWORK_FEATURES`).
2. The "Account risk:" / "Client-only:" prefix of the matching patch in DiscordPatches.kt.
3. patches-list.json, which is what README's counts are checked against.

A switch tagged one way in the app and another way in the list is the kind of thing nobody notices until a
screenshot of the app contradicts the release page.

    python3 scripts/audit_risk_tiers.py
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
KOTLIN = ROOT / "patches/src/main/kotlin/app/fifix/patches/DiscordPatches.kt"
LIST = ROOT / "patches-list.json"

TAG = {"risky": "Account risk:", "client_only": "Client-only:"}


def runtime_groups():
    source = RUNTIME.read_text(encoding="utf-8")
    groups = {}
    for name, tag in (("RISKY_FEATURES", "risky"), ("CLIENT_ONLY_FEATURES", "client_only"),
                      ("NETWORK_FEATURES", "network")):
        found = re.search(r"const %s = \{(.*?)\};" % name, source, re.S)
        if not found:
            sys.exit(f"runtime: {name} is gone")
        groups[tag] = set(re.findall(r"(\w+)\s*(?::|:)\s*1|(\w+):\s*\(\)", found.group(1)))
        groups[tag] = {a or b for a, b in groups[tag]}
    return groups


def kotlin_tiers():
    """key -> tier, for every patch that turns a runtime switch on (both declaration styles)."""
    source = KOTLIN.read_text(encoding="utf-8")
    tiers = {}
    # bundledPlugin("key", "Title", "<tier>desc") - the key is the runtime key.
    for key, start in re.findall(r'bundledPlugin\("([\w\\]+)", "[^"]*",\s*"(Account risk:|Client-only:)?', source):
        key = key.replace(chr(92), "")
        tiers[key] = {v: k for k, v in TAG.items()}.get(start, "safe")
    # bytecodePatch / rawResourcePatch(name = "Title", description = "<tier>desc") that also selects a runtime
    # key, either by name (additionalSelections += "x", selectRuntimeFeature("x")) or by its own flag
    # (freeNitroSelected = true).
    for declaration, body in re.findall(r'val (\w+) = (?:bytecodePatch|rawResourcePatch)\((.*?)\n\}\n', source, re.S):
        starts = re.findall(r'description =\s*"(Account risk:|Client-only:)?', body)
        tier = {v: k for k, v in TAG.items()}.get((starts or [""])[0], "safe")
        keys = re.findall(r'(?:selectRuntimeFeature|additionalSelections \+=)\s*\(?"?(\w+)"?\)?', body)
        flags = re.findall(r'(\w+)Selected = true', body)
        named = []
        for flag in flags:
            named += [k for k in re.findall(r'"(\w+)"', source) if k.lower() == flag.lower()]
            named.append(flag)
        for key in set(keys) | set(named):
            tiers[key] = tier
    return tiers


def main():
    groups = runtime_groups()
    tiers = kotlin_tiers()
    listed = {p["name"]: p.get("description") or "" for p in json.loads(LIST.read_text())["patches"]}
    problems = []
    for tag, keys in groups.items():
        for key in sorted(keys):
            if key not in tiers:
                problems.append(f"{key} is {tag} in the runtime but has no patch")
            elif tag in TAG and tiers[key] != tag:
                problems.append(f"{key} is {tag} in the runtime but '{TAG[tag]}' is missing from its patch")
            elif tag == "network" and tiers[key] != "safe" and tiers[key] != "client_only":
                problems.append(f"{key} reaches the network but is tagged {tiers[key]}")
    # Safe, Client-only and Account risk are one axis; "Uses the internet" is a second one, so a switch may be
    # Client-only and reach the internet at the same time (Tenor, link previews).
    seen = {}
    for tag, keys in groups.items():
        if tag == "network":
            continue
        for key in keys:
            if key in seen:
                problems.append(f"{key} is in both {seen[key]} and {tag}")
            seen[key] = tag
    # every patch's own prefix has to match patches-list.json (README counts come from there)
    for key, tier in tiers.items():
        if tier == "safe":
            continue
        if not any(desc.startswith(TAG[tier]) for desc in listed.values() if desc.startswith(("Account risk:", "Client-only:"))):
            problems.append(f"{key}: no matching entry in patches-list.json")
    risky = sorted(groups["risky"])
    client = sorted(groups["client_only"])
    network = sorted(groups["network"])
    print(f"Account risk: {len(risky)} | Client-only: {len(client)} | Uses the internet: {len(network)}")
    print("  risk: " + ", ".join(risky))
    print("  client-only: " + ", ".join(client))
    print("  internet: " + ", ".join(network))
    if problems:
        print("\n== mismatches:")
        for p in problems:
            print("   " + p)
        return 1
    print("\nevery switch is tagged the same way in the app, the patch and the list")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
