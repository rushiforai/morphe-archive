#!/usr/bin/env python3
"""
PatchLab Crash Diagnostics Tool (Section 13).
Parses Android Logcat captures, extracts FATAL/ANR/PatchLab exceptions, maps stack traces
to the relevant PatchLab module, redacts sensitive tokens/keys/emails, and writes reports.
"""
import argparse, json, re, sys

REDACT_PATTERNS = [
    (re.compile(r"(AIza[A-Za-z0-9_\-]{16,})"), "[REDACTED_GEMINI_KEY]"),
    (re.compile(r"(sk-[A-Za-z0-9_\-]{12,})"), "[REDACTED_API_KEY]"),
    (re.compile(r"(lim_[A-Za-z0-9]{16,})"), "[REDACTED_LIMRUN_KEY]"),
    (re.compile(r"(Bearer\s+)[A-Za-z0-9._\-]{8,}", re.I), r"\1[REDACTED]"),
    (re.compile(r"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}"), "[REDACTED_EMAIL]"),
]

MODULE_MAP = [
    ("app.patchlab.youtube.ryd", "Return YouTube Dislike"),
    ("app.patchlab.youtube.perf", "Performance Engine"),
    ("app.patchlab.youtube.player", "Advanced Player"),
    ("app.patchlab.youtube.audio", "Advanced Audio Engine"),
    ("app.patchlab.youtube.feed", "Smart Feed"),
    ("app.patchlab.youtube.ai", "AI Video Assistant"),
    ("app.patchlab.settings", "PatchLab Settings"),
    ("app.patchlab.sponsorblock", "SponsorBlock"),
    ("app.patchlab.video.SpoofVideoStreams", "Spoof Video Streams"),
    ("app.patchlab.ads", "Remove Ads"),
]


def sanitize(text: str) -> str:
    out = text
    for pat, repl in REDACT_PATTERNS:
        out = pat.sub(repl, out)
    return out


def identify_module(block: str) -> str:
    for needle, label in MODULE_MAP:
        if needle in block:
            return label
    return "YouTube Core / External"


def analyze_logcat(logcat_path: str, pkg_filter: str = "app.patchlab.android.youtube"):
    lines = open(logcat_path, encoding="utf-8", errors="replace").read().splitlines()
    fatals = []
    anrs = []
    patchlab_events = []

    i = 0
    while i < len(lines):
        l = lines[i]
        if "FATAL EXCEPTION" in l:
            blk = "\n".join(lines[i:min(len(lines), i + 25)])
            if not pkg_filter or pkg_filter in blk:
                fatals.append({"module": identify_module(blk), "trace": sanitize(blk)})
            i += 15
            continue
        if f"ANR in {pkg_filter}" in l:
            blk = "\n".join(lines[i:min(len(lines), i + 12)])
            anrs.append({"module": identify_module(blk), "trace": sanitize(blk)})
        if "PatchLab" in l:
            patchlab_events.append(sanitize(l))
        i += 1

    return {
        "package": pkg_filter,
        "total_lines": len(lines),
        "fatal_count": len(fatals),
        "anr_count": len(anrs),
        "patchlab_log_count": len(patchlab_events),
        "fatals": fatals,
        "anrs": anrs,
        "sample_patchlab_logs": patchlab_events[:40],
        "healthy": len(fatals) == 0 and len(anrs) == 0,
    }


def main():
    ap = argparse.ArgumentParser(description="PatchLab Crash Diagnostics")
    ap.add_argument("--logcat", required=True)
    ap.add_argument("--package", default="app.patchlab.android.youtube")
    ap.add_argument("--out", default=None)
    args = ap.parse_args()
    res = analyze_logcat(args.logcat, args.package)
    if args.out:
        with open(args.out, "w") as f:
            json.dump(res, f, indent=2)
    print(f"Crash Diagnostics [{args.package}]: fatals={res['fatal_count']}, anrs={res['anr_count']}, patchlab_events={res['patchlab_log_count']}, healthy={res['healthy']}")
    sys.exit(0 if res["healthy"] else 1)


if __name__ == "__main__":
    main()
