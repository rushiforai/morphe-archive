#!/usr/bin/env python3
"""Aggregate and triage Android 15 persona UX reports plus cross-surface parity."""
import argparse, glob, json, os, pathlib, re, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from adb_e2e_common import sanitize_md, write_json  # noqa: E402

def sanitize_markdown(text: str) -> str:
    return sanitize_md(text, collapse_ws=True)

def format_finding_detail(finding: dict) -> str:
    raw = str(finding.get("detail") or "")
    if str(finding.get("type") or "") != "agent_device_audit":
        return sanitize_markdown(raw)
    try:
        item = json.loads(raw)
    except Exception:
        return sanitize_markdown(raw)
    if not isinstance(item, dict):
        return sanitize_markdown(raw)
    kind = sanitize_markdown(str(item.get("kind") or "audit"))
    parts = [f"{k}=`{sanitize_markdown(str(v).lstrip('@'))}`" for k in ("role", "label", "ref") if (v := item.get(k))]
    det = item.get("detail")
    if isinstance(det, dict):
        if "width" in det and "height" in det:
            unit, rec = sanitize_markdown(str(det.get("unit") or "dp")), det.get("recommendedSize")
            parts.append(f"`{det['width']}x{det['height']}{unit}" + (f" < {rec}{unit}" if rec is not None else "") + "`")
        elif "name" in det and "count" in det:
            parts.append(f"name=`{sanitize_markdown(str(det['name']))}` x{det['count']}")
    return f"`{kind}`" + (f" ({', '.join(parts)})" if parts else "")

def main() -> int:
    ap = argparse.ArgumentParser(description="Triage Android persona UX reports.")
    for f, k in (("--reports-glob", {"required": True}), ("--expected-personas", {"default": ""}), ("--bundle-json", {"default": "patches-bundle.json"}),
                 ("--expected-version", {"default": ""}), ("--out-md", {"required": True}), ("--out-json", {"required": True})):
        ap.add_argument(f, **k)
    args = ap.parse_args()
    if not (paths := sorted(glob.glob(args.reports_glob, recursive=True))):
        raise SystemExit(f"No persona report.json files matched: {args.reports_glob}")
    bundle_ver = str(json.loads(pathlib.Path(args.bundle_json).read_text(encoding="utf-8")).get("version", "")).strip()
    expected_ver = args.expected_version.strip().lstrip("v") or bundle_ver
    reports = [json.loads(pathlib.Path(p).read_text(encoding="utf-8")) for p in paths]

    seen_ids = {r.get("persona", {}).get("id") for r in reports}
    missing_ids = [x.strip() for x in args.expected_personas.split(",") if x.strip() and x.strip() not in seen_ids]
    tot_block = sum(len(r.get("blocking_bugs", [])) for r in reports)
    tot_adv = sum(len(r.get("advisory_findings", [])) for r in reports)
    tot_filt = sum(len(r.get("false_positives_filtered", [])) for r in reports)
    all_done = all(bool(r.get("journey_completed")) for r in reports) and not missing_ids

    chk_about = any(r.get("persona", {}).get("journey") == "onboarding_and_voice_selector" for r in reports)
    about_ver = m.group(1) if (m := re.search(r"(\d+\.\d+\.\d+)", " ".join(t for r in reports for t in r.get("telemetry", {}).get("about_patch_version_texts", [])))) else None
    parity_ok = (about_ver == expected_ver) if chk_about else True
    parity_status = ("OK" if parity_ok else ("MISSING" if about_ver is None else "MISMATCH")) if chk_about else "not checked"
    passed = all_done and tot_block == 0 and parity_ok

    summary = {
        "passed": passed, "personas_run": len(reports), "missing_personas": missing_ids, "all_journeys_completed": all_done,
        "total_blocking_bugs": tot_block, "total_advisory_findings": tot_adv, "total_false_positives_filtered": tot_filt,
        "bundle_version": bundle_ver, "expected_version": expected_ver, "android_about_version": about_ver,
        "cross_surface_parity_ok": parity_ok, "cross_surface_parity_status": parity_status, "personas": reports,
    }
    md = [
        "## Android 15 Agentic End-User UX Matrix Report", "",
        f"- **Verdict:** **{'PASS' if passed else 'FAIL'}**",
        f"- **Personas Executed:** {len(reports)} | **Missing:** `{missing_ids or 'none'}` | **All Journeys Completed:** `{all_done}`",
        f"- **High-Confidence Blocking Bugs:** `{tot_block}` | **Advisory UX/A11y Findings:** `{tot_adv}` | **Filtered False Positives:** `{tot_filt}`",
        f"- **Cross-Surface Version Parity (`About` vs Expected Release):** Android=`{about_ver or 'not captured'}`, Expected=`{expected_ver}`, Bundle=`{bundle_ver}` -> `{parity_status}`",
        "", "| Persona | Device | Locale / RTL | Font / Contrast | Theme / Net | Journey | Blocking | Advisory | Result |",
        "| --- | --- | --- | --- | --- | --- | ---: | ---: | --- |",
    ] + [
        f"| `{p['id']}` | `{p['profile']}` | `{p['locale']}` / `{p['force_rtl']}` | `{p['font_scale']}x` / `{p['high_contrast']}` | `{p['theme']}` / `{p['network']}` | `{p['journey']}` | {len(r.get('blocking_bugs', []))} | {len(r.get('advisory_findings', []))} | **{'PASS' if r.get('passed') else 'FAIL'}** |"
        for r in reports for p in (r["persona"],)
    ]
    for r in reports:
        if r.get("blocking_bugs") or r.get("advisory_findings"):
            md += ["", f"### Findings for `{r['persona']['id']}`"]
            md += [f"- **BLOCKING** `{b['type']}` ({b.get('screen', '')}): {format_finding_detail(b)}" for b in r.get("blocking_bugs", [])]
            md += [f"- **Advisory** `{f['type']}` ({f.get('screen', '')}): {format_finding_detail(f)}" for f in r.get("advisory_findings", [])[:12]]
    out_md = pathlib.Path(args.out_md); out_md.parent.mkdir(parents=True, exist_ok=True); out_md.write_text("\n".join(md) + "\n", encoding="utf-8")
    write_json(args.out_json, summary); print("\n".join(md), flush=True)
    return 0 if passed else 1

if __name__ == "__main__":
    raise SystemExit(main())
