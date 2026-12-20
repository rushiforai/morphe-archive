#!/usr/bin/env python3
"""Cross-surface parity checker across Morphe .mpp, APK manifests, docs/, and Web Clipboard SPA."""
import argparse, json, os, re
from pathlib import Path

def read_text(path: str) -> str: return Path(path).read_text(encoding="utf-8")

def main() -> int:
    ap = argparse.ArgumentParser(description="Verify cross-surface version and feature parity.")
    ap.add_argument("--morphe-list-output", default=""); ap.add_argument("--out-md", required=True); ap.add_argument("--out-json", required=True)
    args = ap.parse_args(); findings: list[dict] = []
    add_finding = lambda check, detail: findings.append({"severity": "blocking", "check": check, "detail": detail})

    gradle_m = re.search(r"^version\s*=\s*([^\s#]+)", read_text("gradle.properties"), re.M)
    updater_m = re.search(r'CURRENT_VERSION\s*=\s*"([^"]+)"', read_text("extensions/rambler-enhancements/src/main/java/dev/abotmaker/ramblerenhancements/RamblerAutoUpdater.java"))
    bundle, patch_list = json.loads(read_text("patches-bundle.json")), json.loads(read_text("patches-list.json"))
    gradle_ver, patch_count = (gradle_m.group(1) if gradle_m else ""), len(patch_list.get("patches", []))
    versions = {"gradle.properties": gradle_ver, "RamblerAutoUpdater.java": (updater_m.group(1) if updater_m else ""),
                "patches-bundle.json": str(bundle.get("version", "")), "patches-list.json": str(patch_list.get("version", ""))}
    if len(set(versions.values())) != 1 or not gradle_ver: add_finding("version_parity", f"Version mismatch: {versions}")

    docs_active, readme_active = read_text("docs/index.html").split('<section id="roadmap"', 1)[0], read_text("README.md").split("## Roadmap", 1)[0]
    for label, text in (("docs/index.html", docs_active), ("README.md", readme_active)):
        if f"v{gradle_ver}" not in text: add_finding("docs_version", f"{label} missing v{gradle_ver}")
    if re.search(r"\b56\s+(?:total\s+visualizer\s+styles|zero-alloc(?:ation)?\s+waveforms)", docs_active, re.I) and re.search(r"\b26\s+waveforms\b", docs_active, re.I):
        add_finding("docs_waveform_count_contradiction", "docs/index.html active copy contradicts itself: claims 56 waveforms in Features while Architecture (#how) still says '26 waveforms'")
    if re.search(r"\b56\b", readme_active) and re.search(r"\b26\s+waveforms\b", readme_active, re.I):
        add_finding("readme_waveform_count_contradiction", "README.md active copy contradicts itself with stale '26 waveforms'")

    wc_root = "patches/src/main/resources/web-clipboard-assets"
    refs = re.findall(r'(?:src|href)="/([^"]+)"', read_text(os.path.join(wc_root, "index.html")))
    missing_assets = [r for r in refs if not r.startswith("favicon") and not os.path.isfile(os.path.join(wc_root, r))]
    if missing_assets: add_finding("web_clipboard_spa_assets", f"index.html references missing SPA bundle files: {missing_assets}")

    cli_patch_names = []
    if args.morphe_list_output and os.path.isfile(args.morphe_list_output):
        cli_patch_names = re.findall(r"^(?:INFO:\s*)?Name:\s*(.+)$", read_text(args.morphe_list_output), re.M)
        if len(cli_patch_names) != patch_count: add_finding("morphe_cli_patch_count", f"morphe-cli list-patches reported {len(cli_patch_names)} patches vs {patch_count} in patches-list.json")

    passed = not findings
    report = {"passed": passed, "version": gradle_ver, "patches_list_count": patch_count,
              "morphe_cli_patch_count": len(cli_patch_names) if args.morphe_list_output else None, "web_clipboard_refs": refs, "findings": findings}
    md = [
        "## Cross-Surface & Morphe CLI Consumer Parity Report", "", f"- **Verdict:** **{'PASS' if passed else 'FAIL'}**",
        f"- **Version:** `{gradle_ver}` (`gradle.properties`, `RamblerAutoUpdater.java`, `patches-bundle.json`, `patches-list.json`)",
        f"- **Patch Count:** `patches-list.json`=`{patch_count}`" + (f", `morphe-cli list-patches`=`{len(cli_patch_names)}`" if args.morphe_list_output else ""),
        f"- **Web Clipboard SPA Asset References:** `{len(refs)}` checked (`missing={len(missing_assets)}`)",
    ] + (["", "### Findings"] + [f"- **{f['severity'].upper()}** `{f['check']}`: {f['detail']}" for f in findings] if findings else [])
    for path, content in ((args.out_md, "\n".join(md) + "\n"), (args.out_json, json.dumps(report, indent=2, ensure_ascii=False))):
        p = Path(path); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(content, encoding="utf-8")
    print("\n".join(md), flush=True); return 0 if passed else 1

if __name__ == "__main__":
    raise SystemExit(main())
