#!/usr/bin/env python3
"""
PatchLab Fingerprint Validator (Section 13).
Validates Morphe YouTube patches against a target APK/APKM, detects broken/obsolete/ambiguous
fingerprints, and generates structured JSON & Markdown compatibility reports.
"""
import argparse, datetime, json, os, re, subprocess, sys


def validate(morphe_cli: str, mpp_path: str, apk_path: str, out_dir: str, extra_enable=None):
    os.makedirs(out_dir, exist_ok=True)
    res_json = os.path.join(out_dir, "fingerprint_validation_raw.json")
    probe_out = os.path.join(out_dir, "fingerprint_probe.apk")

    cmd = [
        "java", "-Xmx12g", "-jar", morphe_cli, "patch",
        "-p", mpp_path,
        "--continue-on-error",
        "--validate",
        "-f",
        "-r", res_json,
        "-o", probe_out,
    ]
    for name in (extra_enable or []):
        cmd.extend(["-e", name])
    cmd.append(apk_path)

    r = subprocess.run(cmd, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    log = r.stdout or ""
    with open(os.path.join(out_dir, "fingerprint_validation.log"), "w") as f:
        f.write(log)

    applied = re.findall(r"INFO: Applied: (.+)", log)
    failed = re.findall(r"ERROR: Failed: (.+)", log)
    fp_errors = re.findall(r"Failed to match the fingerprint: ([^\s]+)", log)
    ambiguous = re.findall(r"(?:Multiple|Ambiguous) matches[^\n]+", log, re.I)

    report = {
        "timestamp": datetime.datetime.now(datetime.timezone.utc).isoformat(),
        "mpp": mpp_path,
        "target_apk": apk_path,
        "exit_code": r.returncode,
        "applied_count": len(applied),
        "failed_count": len(failed),
        "applied_patches": applied,
        "failed_patches": failed,
        "broken_fingerprints": fp_errors,
        "ambiguous_warnings": ambiguous,
        "compatible": (len(failed) == 0 and r.returncode == 0),
    }

    json_path = os.path.join(out_dir, "fingerprint_report.json")
    md_path = os.path.join(out_dir, "fingerprint_report.md")
    with open(json_path, "w") as f:
        json.dump(report, f, indent=2)

    lines = [
        "# PatchLab Fingerprint Validation Report",
        "",
        f"- **Timestamp:** `{report['timestamp']}`",
        f"- **Bundle:** `{os.path.basename(mpp_path)}`",
        f"- **Target APK:** `{os.path.basename(apk_path)}`",
        f"- **Status:** `{'PASS' if report['compatible'] else 'FAIL'}`",
        f"- **Applied:** {len(applied)} | **Failed:** {len(failed)} | **Ambiguous:** {len(ambiguous)}",
        "",
        "## Applied Patches",
    ]
    for p in applied:
        lines.append(f"- [x] {p}")
    if failed:
        lines.append("\n## Failed Patches")
        for p in failed:
            lines.append(f"- [ ] {p}")
    if fp_errors:
        lines.append("\n## Broken Fingerprints")
        for fp in fp_errors:
            lines.append(f"- `{fp}`")
    with open(md_path, "w") as f:
        f.write("\n".join(lines) + "\n")

    if os.path.exists(probe_out):
        os.remove(probe_out)

    print(f"Fingerprint validation complete: applied={len(applied)}, failed={len(failed)}, status={'PASS' if report['compatible'] else 'FAIL'}")
    return 0 if report["compatible"] else 1


def main():
    ap = argparse.ArgumentParser(description="PatchLab Fingerprint Validator")
    ap.add_argument("--morphe-cli", required=True)
    ap.add_argument("--mpp", required=True)
    ap.add_argument("--apk", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--enable", action="append", default=[])
    args = ap.parse_args()
    sys.exit(validate(args.morphe_cli, args.mpp, args.apk, args.out, args.enable))


if __name__ == "__main__":
    main()
