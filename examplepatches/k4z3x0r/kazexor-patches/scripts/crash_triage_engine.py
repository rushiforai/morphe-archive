#!/usr/bin/env python3
"""
Developer-Side Crash Triage & Fingerprint Deduplication Engine (Section 41).

Ingests:
  - Zaxor / Aurora X0R diagnostic TXT / JSON / ZIP bundles (e.g. zaxor-log-*.txt)
  - Live GitHub issues JSON exports (`gh issue list --json ...`)
  - Raw Android logcat / tombstones / stack traces

Produces:
  - Normalized exception class, top stack frames, and deterministic SHA-256 crash fingerprint
  - Automatic cross-issue deduplication clusters
  - Severity (P0-P3) and root-cause category classification
  - Machine-readable validation JSON (`docs/registries/diagnostic-validation.json`)
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
import zipfile
import zlib
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")

EXC_RE = re.compile(
    r"(?:^|\n)(?:FATAL EXCEPTION[^\n]*\n(?:Process:[^\n]*\n)?)?"
    r"(?:Caused by:\s*)?"
    r"((?:java|javax|android|androidx|kotlin|kotlinx|dalvik|com|org|app)\.[A-Za-z0-9_.$]*(?:Exception|Error|Throwable))(?::[ \t]*([^\n]*))?"
)
FRAME_RE = re.compile(r"^[ \t]*at[ \t]+([A-Za-z0-9_.$<>/-]+\([^)\n]{0,256}\))", re.MULTILINE)
VERIFY_DETAIL_RE = re.compile(
    r"Verifier rejected class[ \t]+([A-Za-z0-9_.$]+):[^\n]{0,256}?[ \t]([A-Za-z0-9_.$<>]+\([^)\n]{0,256}\))[ \t]+failed to verify",
    re.IGNORECASE,
)
NATIVE_CRASH_RE = re.compile(r"(SIGSEGV|SIGABRT|SIGBUS|SIGILL|SIGFPE)\b[^\n]{0,256}", re.IGNORECASE)
ANR_RE = re.compile(r"(ANR in|Input dispatching timed out|Application Not Responding)", re.IGNORECASE)
ANTI_TAMPER_RE = re.compile(
    r"(không an toàn|not safe|tamper|unofficial|download the latest version from the official|phien ban ung dung nay khong an toan)",
    re.IGNORECASE,
)
HEX_ADDR_RE = re.compile(r"(?:0x[0-9a-fA-F]+|@[0-9a-fA-F]{4,})")
LINE_NUM_RE = re.compile(r":[0-9]+\)")
CLONE_SUFFIX_RE = re.compile(r"\.x0r\b", re.IGNORECASE)
PID_TID_RE = re.compile(r"\b(?:PID|pid|tid|UID|uid)[=:\s]+[0-9]+\b")
EMAIL_RE = re.compile(r"[A-Za-z0-9._%+-]+@(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}")
TOKEN_RE = re.compile(
    r"(?:\b(?:Bearer|Basic)[ \t]+[A-Za-z0-9._~+/=-]{12,}"
    r"|\bgh[pousr]_[A-Za-z0-9]{20,}"
    r"|\bgithub_pat_[A-Za-z0-9_]{20,}"
    r"|\bAKIA[0-9A-Z]{16}\b"
    r"|\bEAA[A-Za-z0-9]{20,}"
    r"|\bmfa\.[A-Za-z0-9_-]{20,}"
    r"|\beyJ[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}"
    r"|\b(?:token|api_key|apikey|access_token|secret)=[A-Za-z0-9._~+/=-]{8,})",
    re.IGNORECASE,
)

MAX_ZIP_ENTRIES = 64
MAX_ENTRY_BYTES = 5 * 1024 * 1024
MAX_TOTAL_BYTES = 20 * 1024 * 1024
MAX_TEXT_FILE_BYTES = 10 * 1024 * 1024

EXT_APP_HINTS = {
    "app.zaxor.extension.zalo": "Zalo",
    "app.zaxor.extension.messenger": "Messenger",
    "app.zaxor.extension.instagram": "Instagram",
    "app.zaxor.extension.facebook": "Facebook",
    "app.zaxor.extension.discord": "Discord",
    "app.zaxor.extension.locket": "Locket Widget",
    "app.zaxor.extension.maps": "Google Maps",
    "app.zaxor.extension.photos": "Google Photos",
    "app.zaxor.extension.spotify": "Spotify",
    "app.zaxor.extension.soundcloud": "SoundCloud",
    "app.zaxor.extension.threads": "Threads",
    "app.zaxor.extension.netflix": "Netflix",
    "app.zaxor.extension.chess": "Chess.com",
    "app.zaxor.extension.tinder": "Tinder",
    "app.zaxor.extension.capcut": "CapCut",
}

APP_HINTS = {
    "com.zing.zalo": "Zalo",
    "com.facebook.orca": "Messenger",
    "com.instagram.android": "Instagram",
    "com.facebook.katana": "Facebook",
    "com.discord": "Discord",
    "com.locket.locket": "Locket Widget",
    "com.google.android.apps.maps": "Google Maps",
    "com.google.android.apps.photos": "Google Photos",
    "com.spotify.music": "Spotify",
    "com.soundcloud.android": "SoundCloud",
    "com.instagram.barcelona": "Threads",
    "com.netflix.mediaclient": "Netflix",
    "com.chess": "Chess.com",
    "com.tinder": "Tinder",
    "com.lemon.lvoverseas": "CapCut",
}


def redact_sensitive(text: str) -> str:
    s = TOKEN_RE.sub("<REDACTED_TOKEN>", text)
    s = EMAIL_RE.sub("<REDACTED_EMAIL>", s)
    return s


def normalize_frame(frame: str) -> str:
    s = CLONE_SUFFIX_RE.sub("", frame.strip())
    s = LINE_NUM_RE.sub(":*)", s)
    s = HEX_ADDR_RE.sub("0x*", s)
    return s


def normalize_message(msg: str) -> str:
    s = redact_sensitive(msg.strip()[:1024])
    s = CLONE_SUFFIX_RE.sub("", s)
    s = HEX_ADDR_RE.sub("0x*", s)
    s = PID_TID_RE.sub("ID=*", s)
    s = re.sub(r"\s+", " ", s)
    return s[:180]


def detect_app(text: str, explicit_app: str = "") -> str:
    if explicit_app:
        return explicit_app
    low = text.lower()
    for pkg, name in APP_HINTS.items():
        if pkg in low:
            return name
    for ext_pkg, name in EXT_APP_HINTS.items():
        if ext_pkg in low:
            return name
    for name in APP_HINTS.values():
        if name == "Threads":
            if "threads x0r" in low or "barcelona" in low:
                return name
            continue
        if name.lower() in low:
            return name
    return "Unknown"


def classify_event(exc_class: str, message: str, raw_text: str) -> tuple[str, str]:
    exc_low = exc_class.lower()
    raw_low = raw_text.lower()
    if "verifyerror" in exc_low or "verifier rejected" in raw_low:
        return "verify_error", "P0"
    if "nosuchmethoderror" in exc_low or "nosuchfielderror" in exc_low or "noclassdeffounderror" in exc_low:
        return "dex_bridge_mismatch", "P0"
    if "outofmemoryerror" in exc_low:
        return "oom", "P1"
    if NATIVE_CRASH_RE.search(raw_text):
        return "native_sigsegv", "P0"
    if ANR_RE.search(raw_text):
        return "anr", "P1"
    if ANTI_TAMPER_RE.search(raw_text):
        return "security_anti_tamper", "P1"
    if "login" in raw_low or "sign in" in raw_low or "đăng nhập" in raw_low:
        return "compat_login", "P1"
    if exc_class:
        return "runtime_exception", "P1"
    return "feature_or_report", "P2"


def extract_crashes_from_text(text: str, source: str, explicit_app: str = "") -> list[dict[str, Any]]:
    app = detect_app(text, explicit_app)
    events: list[dict[str, Any]] = []

    # 1. Check VerifyError / Java/Kotlin exceptions
    for m in EXC_RE.finditer(text):
        exc_class = m.group(1)
        exc_msg = (m.group(2) or "").strip()[:1024]
        tail = text[m.end() : m.end() + 2200]
        caused_idx = tail.find("Caused by:")
        if caused_idx >= 0:
            tail = tail[:caused_idx]
        raw_frames = FRAME_RE.findall(tail)[:6]
        norm_frames = [normalize_frame(fr) for fr in raw_frames]

        verify_target = ""
        ctx_slice = exc_msg + "\n" + text[max(0, m.start() - 400) : min(len(text), m.start() + 800)]
        vm = VERIFY_DETAIL_RE.search(ctx_slice[:1600])
        if vm:
            verify_target = f"{vm.group(1)}.{vm.group(2)}"

        norm_msg = normalize_message(exc_msg)
        category, severity = classify_event(exc_class, norm_msg, exc_class + " " + exc_msg)
        fp_basis = f"{app}|{exc_class}|{verify_target or '|'.join(norm_frames[:3]) or norm_msg[:80]}"
        fp = hashlib.sha256(fp_basis.encode("utf-8")).hexdigest()[:16]

        events.append(
            {
                "source": source,
                "app": app,
                "category": category,
                "severity": severity,
                "exception": exc_class,
                "verify_target": verify_target,
                "message": norm_msg,
                "top_frames": norm_frames,
                "fingerprint": fp,
            }
        )

    # 2. If no Java exception found, check native crash / ANR / anti-tamper / login report
    if not events:
        nm = NATIVE_CRASH_RE.search(text)
        category, severity = classify_event("", "", text)
        headline = normalize_message(nm.group(0) if nm else text.splitlines()[0] if text.strip() else source)
        fp_basis = f"{app}|{category}|{headline[:80]}"
        fp = hashlib.sha256(fp_basis.encode("utf-8")).hexdigest()[:16]
        events.append(
            {
                "source": source,
                "app": app,
                "category": category,
                "severity": severity,
                "exception": nm.group(1).upper() if nm else "",
                "verify_target": "",
                "message": headline,
                "top_frames": [],
                "fingerprint": fp,
            }
        )

    # Deduplicate identical fingerprints within the same source document
    unique: dict[str, dict[str, Any]] = {}
    for ev in events:
        unique.setdefault(ev["fingerprint"], ev)
    return list(unique.values())


def _flatten_json_strings(obj: Any, out: list[str], depth: int = 0) -> None:
    if depth > 8 or len(out) > 2000:
        return
    if isinstance(obj, str):
        out.append(obj)
    elif isinstance(obj, dict):
        for v in obj.values():
            _flatten_json_strings(v, out, depth + 1)
    elif isinstance(obj, list):
        for v in obj:
            _flatten_json_strings(v, out, depth + 1)


def load_diagnostic_bundle(path: Path) -> list[dict[str, Any]]:
    events: list[dict[str, Any]] = []
    try:
        if path.suffix.lower() == ".zip":
            total_bytes = 0
            with zipfile.ZipFile(path, "r") as zf:
                for info in zf.infolist()[:MAX_ZIP_ENTRIES]:
                    if info.is_dir() or not info.filename.endswith((".txt", ".log", ".json")):
                        continue
                    if info.file_size > MAX_ENTRY_BYTES:
                        continue
                    remaining = MAX_TOTAL_BYTES - total_bytes
                    if remaining <= 0:
                        break
                    limit = min(MAX_ENTRY_BYTES, remaining)
                    with zf.open(info, "r") as fh:
                        chunk = fh.read(limit + 1)
                    if len(chunk) > limit:
                        continue
                    total_bytes += len(chunk)
                    raw = chunk.decode("utf-8", errors="replace")
                    events.extend(extract_crashes_from_text(raw, f"{path.name}!/{info.filename}"))
        elif path.suffix.lower() == ".json":
            with path.open("rb") as fh:
                blob = fh.read(MAX_TEXT_FILE_BYTES + 1)
            if len(blob) > MAX_TEXT_FILE_BYTES:
                return events
            data = json.loads(blob.decode("utf-8", errors="replace"))
            if isinstance(data, list):
                for item in data:
                    if not isinstance(item, dict):
                        continue
                    num = item.get("number")
                    title = item.get("title", "")
                    body = item.get("body", "") or ""
                    comments = "\n".join(c.get("body", "") or "" for c in item.get("comments", []) if isinstance(c, dict))
                    combined = f"{title}\n{body}\n{comments}"
                    src = f"issue#{num}" if num is not None else path.name
                    events.extend(extract_crashes_from_text(combined, src))
            elif isinstance(data, dict):
                parts: list[str] = []
                _flatten_json_strings(data, parts)
                events.extend(extract_crashes_from_text("\n".join(parts), path.name))
        else:
            with path.open("rb") as fh:
                blob = fh.read(MAX_TEXT_FILE_BYTES + 1)
            raw = blob[:MAX_TEXT_FILE_BYTES].decode("utf-8", errors="replace")
            events.extend(extract_crashes_from_text(raw, path.name))
    except (zipfile.BadZipFile, json.JSONDecodeError, OSError, zlib.error, RuntimeError, EOFError) as exc:
        print(f"[CRASH TRIAGE] WARN skipping corrupt/unreadable bundle {path.name}: {exc}", file=sys.stderr)
    return events


def cluster_events(events: list[dict[str, Any]]) -> list[dict[str, Any]]:
    groups: dict[str, list[dict[str, Any]]] = defaultdict(list)
    for ev in events:
        groups[ev["fingerprint"]].append(ev)

    clusters = []
    for fp, items in sorted(groups.items(), key=lambda kv: (-len(kv[1]), kv[1][0]["severity"], kv[0])):
        first = items[0]
        clusters.append(
            {
                "fingerprint": fp,
                "count": len(items),
                "app": first["app"],
                "severity": first["severity"],
                "category": first["category"],
                "exception": first["exception"],
                "verify_target": first["verify_target"],
                "message": first["message"],
                "top_frames": first["top_frames"],
                "sources": sorted({it["source"] for it in items}),
            }
        )
    return clusters


def main() -> int:
    parser = argparse.ArgumentParser(description="KazeXor Developer-Side Crash Triage & Deduplication Engine")
    parser.add_argument("--input", action="append", default=[], help="Diagnostic TXT/JSON/ZIP file or directory")
    parser.add_argument("--out", default="", help="Write structured triage report JSON")
    args = parser.parse_args()

    all_events: list[dict[str, Any]] = []
    for raw_inp in args.input:
        p = Path(raw_inp)
        if p.is_dir():
            for child in sorted(p.iterdir()):
                if child.is_file() and child.suffix.lower() in {".txt", ".log", ".json", ".zip"}:
                    all_events.extend(load_diagnostic_bundle(child))
        elif p.is_file():
            all_events.extend(load_diagnostic_bundle(p))

    clusters = cluster_events(all_events)
    report = {
        "schema": "kazexor-crash-triage-v1",
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "total_events": len(all_events),
        "unique_fingerprints": len(clusters),
        "p0_clusters": sum(1 for c in clusters if c["severity"] == "P0"),
        "p1_clusters": sum(1 for c in clusters if c["severity"] == "P1"),
        "clusters": clusters,
    }

    if args.out:
        out_path = Path(args.out)
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    print(
        f"[CRASH TRIAGE] Processed {report['total_events']} event(s) -> "
        f"{report['unique_fingerprints']} unique fingerprint(s) "
        f"(P0={report['p0_clusters']}, P1={report['p1_clusters']})."
    )
    for cl in clusters[:15]:
        print(
            f"  [{cl['severity']}] fp={cl['fingerprint']} x{cl['count']} app={cl['app']} "
            f"cat={cl['category']} exc={cl['exception'] or '-'} target={cl['verify_target'] or '-'} "
            f"sources={','.join(cl['sources'])}"
        )
    return 0


if __name__ == "__main__":
    sys.exit(main())
