#!/usr/bin/env python3
"""Aggregate and triage Android 15 persona UX reports plus cross-surface parity."""

import argparse
import glob
import json
import os
import re
import sys


def sanitize_markdown(text: str) -> str:
    """Collapse whitespace and neutralize raw @mentions so GitHub PR comments never ping users."""
    cleaned = re.sub(r"\s+", " ", str(text or "")).strip()
    return re.sub(r"@([A-Za-z0-9_-]+)", r"ref:\1", cleaned)


def format_finding_detail(finding: dict) -> str:
    """Render structured finding details cleanly without truncated JSON or @mentions."""
    ftype = str(finding.get("type") or "")
    raw_detail = str(finding.get("detail") or "")
    if ftype != "agent_device_audit":
        return sanitize_markdown(raw_detail)
    try:
        item = json.loads(raw_detail)
    except Exception:
        return sanitize_markdown(raw_detail)
    if not isinstance(item, dict):
        return sanitize_markdown(raw_detail)

    kind = sanitize_markdown(str(item.get("kind") or "audit"))
    role = sanitize_markdown(str(item.get("role") or ""))
    label = sanitize_markdown(str(item.get("label") or ""))
    ref = sanitize_markdown(str(item.get("ref") or "").lstrip("@"))
    parts: list[str] = []
    if role:
        parts.append(f"role=`{role}`")
    if label:
        parts.append(f"label=`{label}`")
    if ref:
        parts.append(f"ref=`{ref}`")
    det = item.get("detail")
    if isinstance(det, dict):
        if "width" in det and "height" in det:
            unit = sanitize_markdown(str(det.get("unit") or "dp"))
            rec = det.get("recommendedSize")
            size_str = f"{det['width']}x{det['height']}{unit}"
            if rec is not None:
                size_str += f" < {rec}{unit}"
            parts.append(f"`{size_str}`")
        elif "name" in det and "count" in det:
            parts.append(f"name=`{sanitize_markdown(str(det['name']))}` x{det['count']}")
    suffix = f" ({', '.join(parts)})" if parts else ""
    return f"`{kind}`{suffix}"


def main() -> int:
    parser = argparse.ArgumentParser(description="Triage Android persona UX reports.")
    parser.add_argument("--reports-glob", required=True, help="Glob pattern for persona report.json files")
    parser.add_argument("--expected-personas", default="", help="Comma-separated expected persona IDs")
    parser.add_argument("--bundle-json", default="patches-bundle.json")
    parser.add_argument("--expected-version", default="", help="Expected release version (defaults to bundle version)")
    parser.add_argument("--out-md", required=True)
    parser.add_argument("--out-json", required=True)
    args = parser.parse_args()

    paths = sorted(glob.glob(args.reports_glob, recursive=True))
    if not paths:
        raise SystemExit(f"No persona report.json files matched: {args.reports_glob}")

    with open(args.bundle_json, encoding="utf-8") as fh:
        bundle_ver = str(json.load(fh).get("version", "")).strip()
    expected_ver = args.expected_version.strip().lstrip("v") or bundle_ver

    reports = []
    for p in paths:
        with open(p, encoding="utf-8") as fh:
            reports.append(json.load(fh))

    expected_ids = [x.strip() for x in args.expected_personas.split(",") if x.strip()]
    seen_ids = {r.get("persona", {}).get("id") for r in reports}
    missing_ids = [pid for pid in expected_ids if pid not in seen_ids]

    total_blocking = sum(len(r.get("blocking_bugs", [])) for r in reports)
    total_advisory = sum(len(r.get("advisory_findings", [])) for r in reports)
    total_filtered = sum(len(r.get("false_positives_filtered", [])) for r in reports)
    all_completed = all(bool(r.get("journey_completed")) for r in reports) and not missing_ids

    # Cross-surface parity: Android About Patch Version vs patches-bundle.json version
    checked_about = any(
        r.get("persona", {}).get("journey") == "onboarding_and_voice_selector" for r in reports
    )
    about_texts = []
    for r in reports:
        about_texts.extend(r.get("telemetry", {}).get("about_patch_version_texts", []))
    about_joined = " ".join(about_texts)
    about_match = re.search(r"(\d+\.\d+\.\d+)", about_joined)
    about_ver = about_match.group(1) if about_match else None
    if checked_about:
        cross_surface_parity_ok = about_ver is not None and about_ver == expected_ver
        parity_status = "OK" if cross_surface_parity_ok else ("MISSING" if about_ver is None else "MISMATCH")
    else:
        cross_surface_parity_ok = True
        parity_status = "not checked"

    overall_passed = all_completed and total_blocking == 0 and cross_surface_parity_ok

    summary = {
        "passed": overall_passed,
        "personas_run": len(reports),
        "missing_personas": missing_ids,
        "all_journeys_completed": all_completed,
        "total_blocking_bugs": total_blocking,
        "total_advisory_findings": total_advisory,
        "total_false_positives_filtered": total_filtered,
        "bundle_version": bundle_ver,
        "expected_version": expected_ver,
        "android_about_version": about_ver,
        "cross_surface_parity_ok": cross_surface_parity_ok,
        "cross_surface_parity_status": parity_status,
        "personas": reports,
    }

    md = [
        "## Android 15 Agentic End-User UX Matrix Report",
        "",
        f"- **Verdict:** **{'PASS' if overall_passed else 'FAIL'}**",
        f"- **Personas Executed:** {len(reports)} | **Missing:** `{missing_ids or 'none'}` | **All Journeys Completed:** `{all_completed}`",
        f"- **High-Confidence Blocking Bugs:** `{total_blocking}` | **Advisory UX/A11y Findings:** `{total_advisory}` | **Filtered False Positives:** `{total_filtered}`",
        f"- **Cross-Surface Version Parity (`About` vs Expected Release):** Android=`{about_ver or 'not captured'}`, Expected=`{expected_ver}`, Bundle=`{bundle_ver}` -> `{parity_status}`",
        "",
        "| Persona | Device | Locale / RTL | Font / Contrast | Theme / Net | Journey | Blocking | Advisory | Result |",
        "| --- | --- | --- | --- | --- | --- | ---: | ---: | --- |",
    ]
    for r in reports:
        p = r["persona"]
        md.append(
            f"| `{p['id']}` | `{p['profile']}` | `{p['locale']}` / `{p['force_rtl']}` | "
            f"`{p['font_scale']}x` / `{p['high_contrast']}` | `{p['theme']}` / `{p['network']}` | "
            f"`{p['journey']}` | {len(r.get('blocking_bugs', []))} | {len(r.get('advisory_findings', []))} | "
            f"**{'PASS' if r.get('passed') else 'FAIL'}** |"
        )

    for r in reports:
        p = r["persona"]
        if r.get("blocking_bugs") or r.get("advisory_findings"):
            md.extend(["", f"### Findings for `{p['id']}`"])
            for b in r.get("blocking_bugs", []):
                md.append(f"- **BLOCKING** `{b['type']}` ({b.get('screen', '')}): {format_finding_detail(b)}")
            for f in r.get("advisory_findings", [])[:12]:
                md.append(f"- **Advisory** `{f['type']}` ({f.get('screen', '')}): {format_finding_detail(f)}")

    os.makedirs(os.path.dirname(os.path.abspath(args.out_md)), exist_ok=True)
    with open(args.out_md, "w", encoding="utf-8") as fh:
        fh.write("\n".join(md) + "\n")
    with open(args.out_json, "w", encoding="utf-8") as fh:
        json.dump(summary, fh, indent=2, ensure_ascii=False)

    print("\n".join(md), flush=True)
    return 0 if overall_passed else 1


if __name__ == "__main__":
    raise SystemExit(main())
