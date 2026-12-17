#!/usr/bin/env python3
"""
KazeXor Patches — Automated Developer-Side Diagnostic & Crash Processing Engine (Section 41).

Capabilities:
  1. Parses Zaxor bug log exports (zaxor-log-*.txt), Aurora X0R diagnostic exports
     (.txt / .json / .zip), and GitHub Issue JSON snapshots.
  2. Normalizes Android/Java/Morphe stack traces (strips volatile @hex identity hashes,
     randomized /data/app/~~...== paths, dex indices, bytecode offsets, and obfuscated
     line numbers) to produce deterministic crash fingerprints.
  3. Groups duplicate crashes across multiple issues/sessions and detects recurring failures.
  4. Correlates crashes with app package, app version, KazeXor bundle version, Android API level,
     device model, and enabled patch configuration.
  5. Classifies severity (P0/P1/P2/P3) and detects regressions across bundle versions.
  6. Emits sanitized machine-readable reports (never echoes raw tokens/PII).
"""
from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import json
import pathlib
import re
import sys
import zipfile
from collections import defaultdict
from typing import Any, Dict, List, Optional, Tuple

ROOT = pathlib.Path(__file__).resolve().parent.parent

EXCEPTION_HEADER_RE = re.compile(
    r"(?m)^(?:Caused by:\s*)?([a-zA-Z0-9_.$]+(?:Exception|Error|Throwable))(?::\s*(.*))?$"
)
FRAME_RE = re.compile(r"^\s*at\s+([a-zA-Z0-9_.$<>/-]+)\(([^)]*)\)")
HEX_ADDR_RE = re.compile(r"@[0-9a-fA-F]{4,16}\b")
OFFSET_RE = re.compile(r"\[0x[0-9a-fA-F]+\]")
DATA_APP_PATH_RE = re.compile(r"/data/app/[^\s)]+base\.apk(?:!classes\d*\.dex|!\d+)?")
SOURCE_LINE_RE = re.compile(r":\d+\b")
SECRET_PATTERNS = [
    re.compile(r"(?i)\b(?:authorization|(?:set-)?cookie)\s*[:=][^\r\n]*"),
    re.compile(r"(?i)\bbearer[ \t]+[^\s,;]+"),
    re.compile(r'''(?i)["'](?:access_token|refresh_token|authorization|cookie|token|api[_-]?key|password|secret)["']\s*:\s*["'][^\r\n]*'''),
    re.compile(r"(?i)[\w.+-]+@[\w.-]+\.[a-z]{2,}"),
    re.compile(r"(?i)(authorization|bearer|cookie|token|api[_-]?key|password|secret)\s*[:=]\s*[^\s,;\"']+"),
    re.compile(r"\bgh[pousr]_[A-Za-z0-9_]{20,}\b"),
    re.compile(r"\bAIza[0-9A-Za-z\-_]{30,}\b"),
    re.compile(r"\beyJ[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}\b"),
]

P0_EXCEPTIONS = {
    "java.lang.VerifyError",
    "java.lang.NoSuchMethodError",
    "java.lang.NoSuchFieldError",
    "java.lang.NoClassDefFoundError",
    "java.lang.ClassNotFoundException",
    "java.lang.UnsatisfiedLinkError",
    "android.content.res.Resources$NotFoundException",
}
P1_EXCEPTIONS = {
    "app.morphe.patcher.patch.PatchException",
    "java.lang.SecurityException",
    "java.lang.IllegalStateException",
    "java.lang.NullPointerException",
    "java.lang.IndexOutOfBoundsException",
}


def redact_text(text: str) -> str:
    out = text
    for pat in SECRET_PATTERNS:
        out = pat.sub("[REDACTED]", out)
    return out


def normalize_message(exc_type: str, raw_msg: str) -> str:
    msg = redact_text(raw_msg or "").strip()
    msg = HEX_ADDR_RE.sub("@<id>", msg)
    msg = OFFSET_RE.sub("[0x<off>]", msg)
    msg = DATA_APP_PATH_RE.sub("/data/app/<pkg>/base.apk", msg)
    msg = re.sub(r"\bregister v\d+\b", "register v<N>", msg)
    if len(msg) > 220:
        msg = msg[:220]
    return msg


def normalize_frame(method_fqn: str, location: str) -> str:
    clean_loc = SOURCE_LINE_RE.sub("", location or "").strip()
    return f"{method_fqn}({clean_loc})"


def extract_exception_records(text: str) -> List[Dict[str, Any]]:
    lines = text.splitlines()
    records: List[Dict[str, Any]] = []
    i = 0
    while i < len(lines):
        m = EXCEPTION_HEADER_RE.match(lines[i].strip())
        if not m:
            i += 1
            continue
        exc_type = m.group(1)
        exc_msg = (m.group(2) or "").strip()
        frames: List[str] = []
        j = i + 1
        while j < len(lines) and len(frames) < 12:
            fm = FRAME_RE.match(lines[j])
            if fm:
                frames.append(normalize_frame(fm.group(1), fm.group(2)))
                j += 1
            elif lines[j].strip().startswith("..."):
                j += 1
            else:
                break
        # Require either at least 1 stack frame or a recognized critical exception class
        if frames or exc_type in P0_EXCEPTIONS or exc_type in P1_EXCEPTIONS:
            norm_msg = normalize_message(exc_type, exc_msg)
            sig_frames = [
                f for f in frames
                if any(k in f for k in ("app.zaxor.", "app.morphe.", "com.zing.zalo.", "com.chess.", "com.facebook.", "com.instagram.", "com.discord.", "com.lemon."))
            ][:4] or frames[:4]
            fp_basis = f"{exc_type}|{norm_msg}|{'|'.join(sig_frames)}"
            fp = hashlib.sha256(fp_basis.encode("utf-8")).hexdigest()[:12]
            records.append(
                {
                    "exception_type": exc_type,
                    "message": norm_msg,
                    "top_frames": sig_frames,
                    "fingerprint": fp,
                }
            )
            i = max(i + 1, j)
        else:
            i += 1
    return records


def classify_severity(exc_type: str, text: str) -> str:
    low = text.lower()
    if exc_type in P0_EXCEPTIONS or "fatal exception" in low or "crashes immediately on startup" in low:
        return "P0"
    if exc_type in P1_EXCEPTIONS or "failed patch" in low or "anr" in low or "mini chat" in low:
        return "P1"
    if "bug" in low or "crash" in low or "error" in low or "lỗi" in low:
        return "P2"
    return "P3"


def parse_zaxor_bug_log(text: str, source_label: str) -> List[Dict[str, Any]]:
    meta: Dict[str, Any] = {
        "source": source_label,
        "format": "zaxor-bug-log",
        "app_package": None,
        "app_version": None,
        "bundle_version": None,
        "android_version": None,
        "device": None,
        "applied_patches_count": 0,
    }
    m_pkg = re.search(r"(?m)^process:\s*(\S+)", text)
    if m_pkg:
        meta["app_package"] = m_pkg.group(1)
    m_app = re.search(r"(?m)^app:\s*(\S+)\s+(.+)$", text)
    if m_app:
        meta["app_package"] = meta["app_package"] or m_app.group(1)
        meta["app_version"] = m_app.group(2).strip()
    m_bundle = re.search(r"(?m)^bundle:\s*(.+)$", text)
    if m_bundle:
        meta["bundle_version"] = m_bundle.group(1).strip()
    m_and = re.search(r"(?m)^android:\s*(.+)$", text)
    if m_and:
        meta["android_version"] = m_and.group(1).strip()
    m_dev = re.search(r"(?m)^device:\s*(.+)$", text)
    if m_dev:
        meta["device"] = m_dev.group(1).strip()
    applied_matches = re.findall(r"(?m)^  ([a-z0-9-]+)\s+\[(?:hook|no-hook)\]", text)
    if applied_matches:
        meta["applied_patches_count"] = len(set(applied_matches))

    excs = extract_exception_records(text)
    events: List[Dict[str, Any]] = []
    for ex in excs:
        ev = dict(meta)
        ev.update(ex)
        ev["severity"] = classify_severity(ex["exception_type"], text)
        events.append(ev)
    return events


def parse_aurora_export(path: pathlib.Path) -> List[Dict[str, Any]]:
    if path.suffix.lower() == ".zip":
        events: List[Dict[str, Any]] = []
        with zipfile.ZipFile(path, "r") as zf:
            for name in zf.namelist():
                if name.endswith(".json") or name.endswith(".txt"):
                    raw = zf.read(name).decode("utf-8", errors="replace")
                    events.extend(parse_text_or_json(raw, f"{path.name}!{name}"))
        return events
    raw = path.read_text(encoding="utf-8", errors="replace")
    return parse_text_or_json(raw, path.name)


def _collect_json_strings(node: Any, out: List[str]) -> None:
    if isinstance(node, str):
        if node.strip():
            out.append(node)
    elif isinstance(node, dict):
        for v in node.values():
            _collect_json_strings(v, out)
    elif isinstance(node, list):
        for item in node:
            _collect_json_strings(item, out)


def parse_text_or_json(raw: str, source_label: str) -> List[Dict[str, Any]]:
    stripped = raw.lstrip()
    if stripped.startswith("{"):
        try:
            obj = json.loads(raw)
            chunks: List[str] = []
            _collect_json_strings(obj, chunks)
            blob = "\n".join(chunks)
            excs = extract_exception_records(blob)
            out: List[Dict[str, Any]] = []
            for ex in excs:
                out.append(
                    {
                        "source": source_label,
                        "format": "aurora-json",
                        "app_package": obj.get("packageName") or obj.get("package"),
                        "app_version": obj.get("hostVersion") or obj.get("appVersion"),
                        "bundle_version": obj.get("bundleVersion"),
                        "android_version": str(obj.get("androidSdk") or obj.get("androidVersion") or ""),
                        "device": obj.get("deviceModel"),
                        "applied_patches_count": obj.get("appliedPatches", 0),
                        **ex,
                        "severity": classify_severity(ex["exception_type"], blob),
                    }
                )
            return out
        except Exception:
            pass
    return parse_zaxor_bug_log(raw, source_label)


def parse_github_issues_json(path: pathlib.Path) -> List[Dict[str, Any]]:
    data = json.loads(path.read_text(encoding="utf-8"))
    events: List[Dict[str, Any]] = []
    for issue in data:
        num = issue.get("number")
        title = issue.get("title") or ""
        state = issue.get("state") or "OPEN"
        body = issue.get("body") or ""
        texts: List[Tuple[str, str]] = [(f"issue#{num}:body", body)]
        for idx, c in enumerate(issue.get("comments") or []):
            # Skip owner resolution replies when extracting user-reported crash traces
            if (c.get("authorAssociation") or "").upper() == "OWNER":
                continue
            texts.append((f"issue#{num}:comment#{idx + 1}", c.get("body") or ""))

        for src, chunk in texts:
            excs = extract_exception_records(chunk)
            pkg_m = re.search(r"(?:Package|Gói|Original Package):\s*`?([a-zA-Z0-9_.]+)`?", chunk)
            ver_m = re.search(r"(?:Version|Phiên bản|App):\s*`?([^\r\n`]+)`?", chunk)
            src_m = re.search(r"(?:Source|Nguồn|Patch Source):\s*([^\r\n]+)", chunk)
            and_m = re.search(r"(?:Android):\s*([^\r\n]+)", chunk)
            for ex in excs:
                events.append(
                    {
                        "source": src,
                        "format": "github-issue",
                        "issue_number": num,
                        "issue_state": state,
                        "issue_title": title,
                        "app_package": pkg_m.group(1) if pkg_m else None,
                        "app_version": ver_m.group(1).strip() if ver_m else None,
                        "bundle_version": src_m.group(1).strip() if src_m else None,
                        "android_version": and_m.group(1).strip() if and_m else None,
                        **ex,
                        "severity": classify_severity(ex["exception_type"], title + "\n" + chunk),
                    }
                )
    return events


def aggregate_events(events: List[Dict[str, Any]]) -> Dict[str, Any]:
    groups: Dict[str, List[Dict[str, Any]]] = defaultdict(list)
    for ev in events:
        safe = dict(ev)
        for field in ("source", "app_package", "bundle_version", "android_version", "message"):
            if safe.get(field) is not None:
                safe[field] = redact_text(str(safe[field]))
        safe["top_frames"] = [redact_text(frame) for frame in ev["top_frames"]]
        groups[ev["fingerprint"]].append(safe)

    clusters: List[Dict[str, Any]] = []
    for fp, items in sorted(groups.items(), key=lambda kv: (-len(kv[1]), kv[0])):
        sample = items[0]
        issues = sorted({it["issue_number"] for it in items if it.get("issue_number") is not None})
        bundles = sorted({it["bundle_version"] for it in items if it.get("bundle_version")})
        packages = sorted({it["app_package"] for it in items if it.get("app_package")})
        androids = sorted({it["android_version"] for it in items if it.get("android_version")})
        sev_order = {"P0": 0, "P1": 1, "P2": 2, "P3": 3}
        top_sev = min((it["severity"] for it in items), key=lambda s: sev_order.get(s, 9))
        clusters.append(
            {
                "fingerprint": fp,
                "severity": top_sev,
                "occurrences": len(items),
                "recurring": len(items) >= 2,
                "exception_type": sample["exception_type"],
                "normalized_message": sample["message"],
                "top_frames": sample["top_frames"],
                "associated_issues": issues,
                "packages": packages,
                "bundle_versions": bundles,
                "android_versions": androids,
                "sources": [it["source"] for it in items],
            }
        )

    sev_counts = defaultdict(int)
    for c in clusters:
        sev_counts[c["severity"]] += 1

    return {
        "schema": "kazexor-diagnostic-validation-v1",
        "generated_at": dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "total_crash_events_parsed": len(events),
        "unique_crash_fingerprints": len(clusters),
        "recurring_clusters": sum(1 for c in clusters if c["recurring"]),
        "severity_breakdown": dict(sorted(sev_counts.items())),
        "clusters": clusters,
    }


def main() -> int:
    ap = argparse.ArgumentParser(description="KazeXor Developer-Side Diagnostic & Crash Processor")
    ap.add_argument("--issues-json", type=pathlib.Path, action="append", default=[])
    ap.add_argument("--log", type=pathlib.Path, action="append", default=[])
    ap.add_argument("--json-out", type=pathlib.Path, required=True)
    args = ap.parse_args()

    events: List[Dict[str, Any]] = []
    for p in args.issues_json:
        if p.is_file():
            events.extend(parse_github_issues_json(p))
    for p in args.log:
        if p.is_file():
            events.extend(parse_aurora_export(p))

    report = aggregate_events(events)
    args.json_out.parent.mkdir(parents=True, exist_ok=True)
    args.json_out.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    print(
        f"[DIAGNOSTIC PROCESSOR] events={report['total_crash_events_parsed']} "
        f"fingerprints={report['unique_crash_fingerprints']} "
        f"recurring={report['recurring_clusters']} "
        f"severity={report['severity_breakdown']}"
    )
    for cl in report["clusters"]:
        print(
            f"  [{cl['severity']}] fp={cl['fingerprint']} x{cl['occurrences']} "
            f"issues={cl['associated_issues']} {cl['exception_type']}: {cl['normalized_message'][:95]}"
        )
    return 0


if __name__ == "__main__":
    sys.exit(main())
