"""Run-to-run state (schema maintenance-state/v1), stored compressed in the dashboard issue body.

Per COMPATIBILITY constant: the last discovery result, when the candidate version was first seen, a short version
history (release cadence), when the app is next due, the last notification fingerprint and the last verification.
"""
import base64
import hashlib
import json
import re
import statistics
import zlib
from datetime import datetime, timedelta, timezone

SCHEMA = "maintenance-state/v1"
MARKER = "heval-maintenance:state"
# v2 blocks carry a checksum of the compressed payload; v1 blocks (no checksum) are still read.
STATE_RE = re.compile(r"<!-- " + re.escape(MARKER) + r"(?: sha256:([0-9a-f]{16}))? ([A-Za-z0-9+/=]+) -->")
MAX_BLOCK_CHARS = 60_000        # an issue body holds 65 536 characters
MAX_STATE_BYTES = 2_000_000     # decompression limit (a hostile block cannot inflate without bound)
CONSTANT_RE = re.compile(r"COMPATIBILITY_[A-Z0-9_]{1,80}")
MARKER_TEXT_RE = re.compile(r"<!-- heval-maintenance:pkg=[A-Za-z0-9._]{1,120}:v=[^<>\s]{1,80} -->")
STATUSES = {"CURRENT", "SOURCE_BEHIND", "NEWER_REPORTED", "NEWER_CONFIRMED", "AMBIGUOUS", "UNKNOWN", "PROVIDER_FAILED", "EXCLUDED"}
VERIFY_STATUSES = {"ACQUIRED_VERIFIED", "SIGNER_MISMATCH", "ACQUISITION_UNAVAILABLE", "WRONG_ABI_OR_SPLITS",
                   "APPLIES_CLEAN", "COMPATIBLE_EQUIVALENT", "COMPATIBLE_REVIEW", "FINGERPRINT_DRIFT", "REGRESSION",
                   "INCOMPLETE", "KNOWN_BLOCKER"}
TEXT_FIELDS = ("version", "source", "confidence", "note", "verified", "first_seen", "last_checked", "next_due",
               "notified", "listed", "relisted")
INT_FIELDS = ("versionCode", "verifiedCode")
MIN_INTERVAL = timedelta(days=1)
MAX_INTERVAL = timedelta(days=7)
DEFAULT_INTERVAL = timedelta(days=2)
HISTORY = 8
CLOCK_SLACK = timedelta(minutes=10)


def now():
    return datetime.now(timezone.utc).replace(microsecond=0)


def iso(dt):
    return dt.strftime("%Y-%m-%dT%H:%M:%SZ")


def parse_iso(text):
    try:
        return datetime.strptime(text, "%Y-%m-%dT%H:%M:%SZ").replace(tzinfo=timezone.utc)
    except (TypeError, ValueError):
        return None


def in_future(text, at):
    """A date a wrong clock wrote. It is no date: an answer that carries it would never be asked again."""
    when = parse_iso(text)
    return when is not None and when - at > CLOCK_SLACK


def empty():
    return {"schema": SCHEMA, "revision": 0, "updated": None, "apps": {}, "providers": {}}


def encode(state):
    raw = json.dumps(state, separators=(",", ":"), sort_keys=True).encode()
    payload = base64.b64encode(zlib.compress(raw, 9)).decode()
    return f"<!-- {MARKER} sha256:{hashlib.sha256(payload.encode()).hexdigest()[:16]} {payload} -->"


def _text(value, limit=300):
    return value[:limit] if isinstance(value, str) else None


def _int(value):
    return value if isinstance(value, int) and not isinstance(value, bool) and 0 <= value < 10**12 else None


def _clean_app(app):
    """Keep only known fields with the expected types; anything else in the block is dropped."""
    if not isinstance(app, dict) or app.get("status") not in STATUSES:
        return None
    out = {"status": app["status"]}
    for key in TEXT_FIELDS:
        if _text(app.get(key)) is not None:
            out[key] = _text(app[key])
    for key in INT_FIELDS:
        if _int(app.get(key)) is not None:
            out[key] = app[key]
    if app.get("unread") is True:
        out["unread"] = True
    history = app.get("history") if isinstance(app.get("history"), list) else []
    out["history"] = [{"version": _text(h["version"], 80), "seen": h["seen"]} for h in history[-HISTORY:]
                      if isinstance(h, dict) and _text(h.get("version"), 80) and parse_iso(h.get("seen"))]
    verify = app.get("verify")
    if isinstance(verify, dict) and verify.get("status") in VERIFY_STATUSES and _text(verify.get("version")):
        levels = verify.get("evidence") if isinstance(verify.get("evidence"), dict) else {}
        out["verify"] = {"status": verify["status"], "version": _text(verify["version"], 80),
                         "reason": _text(verify.get("reason"), 500), "at": _text(verify.get("at"), 30),
                         "versionCode": _int(verify.get("versionCode")),
                         "attempts": min(_int(verify.get("attempts")) or 1, 99),
                         "evidence": {k: _text(v, 120) for k, v in levels.items()
                                      if isinstance(k, str) and len(k) <= 40 and _text(v, 120)}}
    return out


METRICS = 60
METRIC_INTS = ("targets", "due", "checked", "answered", "newer", "unknown", "requests", "verified", "verify_ok",
               "notified", "caught_up", "unread")
METRIC_FLOATS = ("seconds", "lead_days")


def _clean_metric(m):
    at = _text(m.get("at"), 30)
    if not at or not parse_iso(at):
        return None
    out = {"at": at, "mode": "live" if m.get("mode") == "live" else "dry-run", "partial": m.get("partial") is True}
    for k in METRIC_INTS:
        v = _int(m.get(k))
        if v is not None:
            out[k] = min(max(v, 0), 100000)
    for k in METRIC_FLOATS:
        v = m.get(k)
        if isinstance(v, (int, float)) and not isinstance(v, bool) and 0 <= v < 1e6:
            out[k] = round(float(v), 1)
    return out


def sanitize(state):
    """(clean state, number of dropped entries). The dashboard is an issue anyone with write access can edit, so its
    content is treated as untrusted input: strict schema, bounded sizes, known vocabulary only."""
    clean, dropped = empty(), 0
    clean["revision"] = _int(state.get("revision")) or 0
    clean["updated"] = _text(state.get("updated"), 30)
    clean["mode"] = "live" if state.get("mode") == "live" else "dry-run"
    for constant, app in (state.get("apps") or {}).items():
        good = _clean_app(app) if isinstance(constant, str) and CONSTANT_RE.fullmatch(constant) else None
        if good is None:
            dropped += 1
        else:
            clean["apps"][constant] = good
    links = state.get("links") if isinstance(state.get("links"), dict) else {}
    for number, tags in links.items():
        if isinstance(number, str) and number.isdigit() and isinstance(tags, list):
            ok = [t for t in tags if isinstance(t, str) and MARKER_TEXT_RE.fullmatch(t)][-5:]
            if ok:
                clean.setdefault("links", {})[number] = ok
    clean["metrics"] = [m for m in (_clean_metric(m) for m in (state.get("metrics") or [])[-METRICS:]
                                    if isinstance(m, dict)) if m]
    providers = state.get("providers") if isinstance(state.get("providers"), dict) else {}
    clean["providers"] = {k: {kk: vv for kk, vv in v.items() if isinstance(vv, (int, str)) and len(kk) <= 20}
                          for k, v in providers.items() if isinstance(k, str) and len(k) <= 20 and isinstance(v, dict)}
    return clean, dropped


def decode(body):
    """State from an issue body. A missing, corrupt or foreign block gives a fresh state plus the reason, so a bad
    edit costs one full check, never a crash or a silently wrong history."""
    blocks = STATE_RE.findall(body or "")
    if not blocks:
        return empty(), "no state block"
    if len(blocks) > 1:
        return empty(), "several state blocks"
    checksum, payload = blocks[0]
    if len(payload) > MAX_BLOCK_CHARS:
        return empty(), "state block too large"
    if checksum and hashlib.sha256(payload.encode()).hexdigest()[:16] != checksum:
        return empty(), "state block checksum mismatch (edited by hand?)"
    try:
        inflater = zlib.decompressobj()
        raw = inflater.decompress(base64.b64decode(payload, validate=True), MAX_STATE_BYTES)
        if inflater.unconsumed_tail:
            return empty(), "state block inflates beyond the limit"
        state = json.loads(raw)
    except (ValueError, zlib.error) as e:
        return empty(), f"corrupt state block ({type(e).__name__})"
    if not isinstance(state, dict) or state.get("schema") != SCHEMA or not isinstance(state.get("apps"), dict):
        return empty(), "unknown state schema"
    clean, dropped = sanitize(state)
    return clean, (f"dropped {dropped} invalid app entries" if dropped else None)


def interval(app):
    """Expected time between releases from the observed history: median gap / 3, clamped to 1..7 days."""
    seen = sorted(filter(None, (parse_iso(h.get("seen")) for h in app.get("history", []))))
    gaps = [b - a for a, b in zip(seen, seen[1:]) if b > a]
    if not gaps:
        return DEFAULT_INTERVAL
    guess = statistics.median(gaps) / 3
    return max(MIN_INTERVAL, min(MAX_INTERVAL, guess))


def due(app, at, force=False):
    if force or not app:
        return True
    next_due = parse_iso(app.get("next_due"))
    return next_due is None or next_due <= at or next_due - at > MAX_INTERVAL + CLOCK_SLACK


def update_app(app, result, at):
    """Merge one discovery result into the app's state and schedule its next check."""
    app = dict(app or {})
    moved = any(app.get(k) != result.get(k) for k in ("verified", "verifiedCode"))
    previous = app.get("version")
    was_newer = app.get("status") in ("NEWER_CONFIRMED", "NEWER_REPORTED")
    app.update({k: result.get(k) for k in ("status", "version", "versionCode", "source", "confidence", "note",
                                           "sources", "verified", "verifiedCode")})
    app["last_checked"] = iso(at)
    history = list(app.get("history", []))
    if result.get("version") and result.get("version") != previous and \
            result.get("status") not in ("EXCLUDED", "SOURCE_BEHIND"):  # an older build is no release seen
        seen = next((h["seen"] for h in history if h.get("version") == result["version"]), None)
        if seen is None:
            history.append({"version": result["version"], "seen": iso(at)})
        app["first_seen"] = seen or iso(at)  # a failed check in between does not make it new again
    app["history"] = history[-HISTORY:]
    # Support caught up with an update this workflow had seen: record the lead time (seen -> supported).
    app.pop("caught_up", None)
    if was_newer and moved and result.get("status") == "CURRENT" and result.get("verified"):
        seen = next((parse_iso(h.get("seen")) for h in history if h.get("version") == result["verified"]), None)
        if seen:
            app["caught_up"] = {"version": result["verified"], "days": round((at - seen).total_seconds() / 86400, 1)}
    if result.get("status") == "PROVIDER_FAILED":
        wait = MIN_INTERVAL  # retry soon; the provider breaker decides whether the source is asked at all
    elif result.get("status") == "EXCLUDED":
        wait = MAX_INTERVAL
    else:
        wait = interval(app)
    if result.get("listed"):
        if app.get("listed") and result["listed"] > app["listed"] and result.get("version") == previous:
            app["relisted"], wait = result["listed"], timedelta(0)  # same name, new file? only Play's versionCode tells
        app["listed"] = result["listed"]
    if result.get("version") and result["version"] != previous:
        app.pop("relisted", None)
    app["unread"] = result.get("unread") is True
    app["next_due"] = iso(at + wait)
    # A verification belongs to one version: a new candidate invalidates it.
    if (app.get("verify") or {}).get("version") not in (None, result.get("version")):
        app.pop("verify", None)
    return app


def rejudge_app(app, result, at):
    """Take over a result that came from the stored answer: nothing was asked, so the check dates stay."""
    kept = {k: app.get(k) for k in ("last_checked", "next_due", "unread")}
    if result.get("verified") != app.get("verified") or result.get("verifiedCode") != app.get("verifiedCode"):
        app = {k: v for k, v in app.items() if k != "relisted"}  # the new target was read from the new file
    return dict(update_app(app, result, at), **{k: v for k, v in kept.items() if v})


def prune(state, constants):
    """Drop apps that are no longer supported targets."""
    for key in [k for k in state["apps"] if k not in constants]:
        del state["apps"][key]
    links = state.get("links") or {}
    for key in sorted(links, key=lambda k: int(k) if k.isdigit() else 0)[:-50]:
        del links[key]
