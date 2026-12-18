#!/usr/bin/env python3
"""Cross-surface parity checker across Morphe .mpp, APK manifests, docs/, and Web Clipboard SPA."""

import argparse
import json
import os
import re


def read_text(path: str) -> str:
    with open(path, encoding="utf-8") as fh:
        return fh.read()


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify cross-surface version and feature parity.")
    parser.add_argument("--morphe-list-output", default="", help="Optional stdout/output file from morphe-cli list-patches")
    parser.add_argument("--out-md", required=True)
    parser.add_argument("--out-json", required=True)
    args = parser.parse_args()

    findings: list[dict] = []

    gradle_props = read_text("gradle.properties")
    bundle = json.loads(read_text("patches-bundle.json"))
    patch_list = json.loads(read_text("patches-list.json"))
    updater_java = read_text(
        "extensions/rambler-enhancements/src/main/java/dev/abotmaker/ramblerenhancements/RamblerAutoUpdater.java"
    )
    docs_html = read_text("docs/index.html")
    readme_md = read_text("README.md")

    gradle_ver_m = re.search(r"^version\s*=\s*([^\s#]+)", gradle_props, re.M)
    gradle_ver = gradle_ver_m.group(1) if gradle_ver_m else ""
    updater_ver_m = re.search(r'CURRENT_VERSION\s*=\s*"([^"]+)"', updater_java)
    updater_ver = updater_ver_m.group(1) if updater_ver_m else ""
    bundle_ver = str(bundle.get("version", ""))
    list_ver = str(patch_list.get("version", ""))
    patch_count = len(patch_list.get("patches", []))

    versions = {
        "gradle.properties": gradle_ver,
        "RamblerAutoUpdater.java": updater_ver,
        "patches-bundle.json": bundle_ver,
        "patches-list.json": list_ver,
    }
    if len(set(versions.values())) != 1 or not gradle_ver:
        findings.append({"severity": "blocking", "check": "version_parity", "detail": f"Version mismatch: {versions}"})

    # Check active docs/index.html & README.md sections match current version
    docs_active = docs_html.split('<section id="roadmap"', 1)[0]
    readme_active = readme_md.split("## Roadmap", 1)[0]
    for label, text in (("docs/index.html", docs_active), ("README.md", readme_active)):
        if f"v{gradle_ver}" not in text:
            findings.append({"severity": "blocking", "check": "docs_version", "detail": f"{label} missing v{gradle_ver}"})

    # Check numeric feature consistency inside active docs/index.html & README.md
    if re.search(r"\b56\s+(?:total\s+visualizer\s+styles|zero-alloc(?:ation)?\s+waveforms)", docs_active, re.I):
        if re.search(r"\b26\s+waveforms\b", docs_active, re.I):
            findings.append(
                {
                    "severity": "blocking",
                    "check": "docs_waveform_count_contradiction",
                    "detail": "docs/index.html active copy contradicts itself: claims 56 waveforms in Features while Architecture (#how) still says '26 waveforms'",
                }
            )
    if re.search(r"\b56\b", readme_active) and re.search(r"\b26\s+waveforms\b", readme_active, re.I):
        findings.append(
            {
                "severity": "blocking",
                "check": "readme_waveform_count_contradiction",
                "detail": "README.md active copy contradicts itself with stale '26 waveforms'",
            }
        )

    # Check Web Clipboard bundled SPA asset integrity
    wc_root = "patches/src/main/resources/web-clipboard-assets"
    wc_index = read_text(os.path.join(wc_root, "index.html"))
    refs = re.findall(r'(?:src|href)="/([^"]+)"', wc_index)
    missing_assets = [r for r in refs if not r.startswith("favicon") and not os.path.isfile(os.path.join(wc_root, r))]
    if missing_assets:
        findings.append(
            {
                "severity": "blocking",
                "check": "web_clipboard_spa_assets",
                "detail": f"index.html references missing SPA bundle files: {missing_assets}",
            }
        )

    # Check live morphe-cli list-patches output if provided
    cli_patch_names = []
    if args.morphe_list_output and os.path.isfile(args.morphe_list_output):
        cli_txt = read_text(args.morphe_list_output)
        cli_patch_names = re.findall(r"^(?:INFO:\s*)?Name:\s*(.+)$", cli_txt, re.M)
        if len(cli_patch_names) != patch_count:
            findings.append(
                {
                    "severity": "blocking",
                    "check": "morphe_cli_patch_count",
                    "detail": f"morphe-cli list-patches reported {len(cli_patch_names)} patches vs {patch_count} in patches-list.json",
                }
            )

    passed = len(findings) == 0
    report = {
        "passed": passed,
        "version": gradle_ver,
        "patches_list_count": patch_count,
        "morphe_cli_patch_count": len(cli_patch_names) if args.morphe_list_output else None,
        "web_clipboard_refs": refs,
        "findings": findings,
    }

    md = [
        "## Cross-Surface & Morphe CLI Consumer Parity Report",
        "",
        f"- **Verdict:** **{'PASS' if passed else 'FAIL'}**",
        f"- **Version:** `{gradle_ver}` (`gradle.properties`, `RamblerAutoUpdater.java`, `patches-bundle.json`, `patches-list.json`)",
        f"- **Patch Count:** `patches-list.json`=`{patch_count}`"
        + (f", `morphe-cli list-patches`=`{len(cli_patch_names)}`" if args.morphe_list_output else ""),
        f"- **Web Clipboard SPA Asset References:** `{len(refs)}` checked (`missing={len(missing_assets)}`)",
    ]
    if findings:
        md.append("")
        md.append("### Findings")
        for f in findings:
            md.append(f"- **{f['severity'].upper()}** `{f['check']}`: {f['detail']}")

    os.makedirs(os.path.dirname(os.path.abspath(args.out_md)), exist_ok=True)
    with open(args.out_md, "w", encoding="utf-8") as fh:
        fh.write("\n".join(md) + "\n")
    with open(args.out_json, "w", encoding="utf-8") as fh:
        json.dump(report, fh, indent=2, ensure_ascii=False)

    print("\n".join(md), flush=True)
    return 0 if passed else 1


if __name__ == "__main__":
    raise SystemExit(main())
