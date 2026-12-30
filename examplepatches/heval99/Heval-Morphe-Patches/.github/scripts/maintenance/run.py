"""App maintenance runner.

    python -m maintenance.run discover --repo OWNER/REPO [--mode dry-run|live] [--only pkg,..] [--force-all]
                                       [--state-file F] [--cache-dir D] [--out D] [--budget-s N]
    python -m maintenance.run report   --repo OWNER/REPO --out D [--mode dry-run|live] [--state-file F]

discover: checks the targets that are due on public sources, classifies them and writes out/report.json,
out/state.json, out/summary.md and out/verify-matrix.json (developer-distributed apps with a confirmed update).
report: merges out/verify-*.json into the state, then (live) edits the dashboard and links user issues, or
(dry-run) only writes the summary with the planned GitHub actions. Run from .github/scripts (or with it on PYTHONPATH).
Exit codes: 0 ok, 10 partial (time budget or open source breakers), 2 usage/config error, 3 state conflict.
"""
import argparse
import hashlib
import json
import os
import sys
import time
from pathlib import Path

if __package__ in (None, ""):
    sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
    __package__ = "maintenance"

from . import classify as C  # noqa: E402
from . import config as config_file  # noqa: E402
from . import dashboard, issues, sources  # noqa: E402
from . import state as S  # noqa: E402
from .github_api import GitHub  # noqa: E402
from .net import Client, HttpError  # noqa: E402
from .targets import CONSTANTS, artifact_key, parse_constants  # noqa: E402

EXIT_PARTIAL, EXIT_USAGE, EXIT_CONFLICT = 10, 2, 3


def load_config(path=None):
    return config_file.load(path)


def entries_by_constant(constants_path):
    entries = [e for e in parse_constants(constants_path) if e["package"]]
    return {e["constant"]: e for e in entries}


def display_names(entries):
    """Constant -> name; variants sharing a name (Brave and Brave experimental) get the constant's suffix."""
    by_name = {}
    for c, e in entries.items():
        by_name.setdefault(e["name"], []).append(c)
    out = {}
    for name, consts in by_name.items():
        consts.sort(key=len)
        for i, c in enumerate(consts):
            extra = c.removeprefix(consts[0]).strip("_").replace("_", " ").lower() if i else ""
            out[c] = f"{name} ({extra or c.removeprefix('COMPATIBILITY_').lower()})" if i else name
    return out


def write_json(path, doc):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    tmp = path.with_suffix(path.suffix + ".part")
    tmp.write_text(json.dumps(doc, indent=2, sort_keys=True), encoding="utf-8")
    os.replace(tmp, path)


def body_digest(issue):
    return hashlib.sha256((issue.get("body") or "").encode()).hexdigest() if issue else None


def read_state_file(state_file):
    """The Actions-cache copy of the state (sanitised like the dashboard), or None."""
    if not state_file or not Path(state_file).is_file():
        return None
    try:
        doc = json.loads(Path(state_file).read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return None
    if not isinstance(doc, dict) or doc.get("schema") != S.SCHEMA or not isinstance(doc.get("apps"), dict):
        return None
    return S.sanitize(doc)[0]


def for_mode(state, live):
    """A dry run only planned its notifications. When a live run starts from a dry-run state, those markers are
    dropped so the first live run really posts them (once)."""
    if live and state.get("mode") != "live":
        for app in state["apps"].values():
            app.pop("notified", None)
        state.pop("links", None)
    return state


def load_state(gh, state_file):
    """(state, dashboard issue or None, note). Live: the bot's dashboard is the source of truth; when its state block
    is missing, edited or corrupt, the Actions-cache copy is used instead (else a fresh state: one full check).
    Dry run: the cache copy first, so dry runs never depend on the dashboard."""
    board = None
    try:
        board = dashboard.find(gh.bot_issues())
    except HttpError as e:
        if not state_file:
            raise
        print(f"dashboard lookup failed ({e}); using the state file", file=sys.stderr)
    cached = read_state_file(state_file)
    if board and gh.live:
        state, why = S.decode(board.get("body"))
        if state["apps"] or why is None or why.startswith("dropped"):
            return state, board, why
        if cached:
            return for_mode(cached, True), board, f"dashboard state unusable ({why}); recovered from the cache copy"
        return state, board, f"dashboard state unusable ({why}); starting fresh"
    if cached:
        return for_mode(cached, gh.live), board, None
    if board:
        state, why = S.decode(board.get("body"))
        return state, board, why
    return S.empty(), None, "first run"


class Lookups:
    """Source lookups for one run: per-package cache, breakers, per-source stats."""

    def __init__(self, client, config, play=None, apkpure=None):
        self.client, self.config = client, config
        self.breaker = sources.Breaker()
        self.cache = {}
        self.stats = {}
        self.play = play or sources.play_lookup
        self.apkpure = apkpure or sources.apkpure_lookup

    def _ask(self, name, fn):
        stat = self.stats.setdefault(name, {"requests": 0, "ok": 0, "failed": 0})
        if not self.breaker.allowed(name):
            return {"kind": "unavailable", "source": name, "error": f"skipped: {self.breaker.open[name]}"}
        stat["requests"] += 1
        rec = fn()
        self.breaker.record(name, rec)
        if rec.get("kind") == "ok":
            stat["ok"] += 1
        elif rec.get("kind") in ("error", "rate-limited"):
            stat["failed"] += 1
        if name in self.breaker.open:
            stat["open"] = self.breaker.open[name]
        return rec

    def get(self, package):
        if package in self.cache:
            return self.cache[package]
        cfg = self.config.get("github", {}).get(package)
        found = []
        if cfg:
            found.append(self._ask("github", lambda: sources.github_lookup(self.client, package, cfg)))
        if not any(r.get("kind") == "ok" for r in found) and self.config.get("play_public", True):
            country = self.config.get("play_country", {}).get(package, "us")
            found.append(self._ask("play", lambda: self.play(package, country=country)))
        developer_answered = any(r.get("kind") == "ok" and r.get("developer") for r in found)
        if not developer_answered:
            if package in self.config.get("fdroid", []):
                found.append(self._ask("fdroid", lambda: sources.fdroid_lookup(self.client, package)))
            if self.config.get("apkpure", True):
                found.append(self._ask("apkpure", lambda: self.apkpure(package)))
        self.cache[package] = found
        return found


def rejudge(state, entries, at, excluded=()):
    """Judge every stored answer against today's targets, without a request. Returns the constants that changed."""
    changed = []
    for constant, e in entries.items():
        app = state["apps"].get(constant)
        result = C.rejudge(e, app) if app and e["package"] not in excluded else None
        if result:
            state["apps"][constant] = S.rejudge_app(app, result, at)
            changed.append(constant)
    return changed


def discover(args, gh=None, lookups=None, clock=time.monotonic):
    try:
        config = load_config(args.config)
    except ValueError as err:
        print(f"source map {err}: nothing was looked up", file=sys.stderr)
        return 2
    entries = entries_by_constant(args.constants)
    cache_dir = Path(args.cache_dir) if args.cache_dir else None
    etags = {}
    if cache_dir and (cache_dir / "etags.json").is_file():
        try:
            etags = json.loads((cache_dir / "etags.json").read_text(encoding="utf-8"))
        except (OSError, ValueError):
            etags = {}
    client = Client(token=os.environ.get("GITHUB_TOKEN"), etags=etags)
    gh = gh or GitHub(client, args.repo, live=args.mode == "live")
    state, board, why = load_state(gh, args.state_file)
    if why:
        print(f"state: {why}", file=sys.stderr)
    S.prune(state, entries)
    lookups = lookups or Lookups(client, config)
    only = {p.strip() for p in (args.only or "").split(",") if p.strip()}
    at = S.now()
    start = clock()
    excluded = config.get("excluded", {})
    rejudged = rejudge(state, entries, at, excluded)
    todo = [c for c, e in entries.items()
            if (not only or e["package"] in only or c in only)
            and S.due(state["apps"].get(c), at, force=args.force_all or bool(only))]
    todo.sort(key=lambda c: (state["apps"].get(c) or {}).get("next_due") or "")
    checked, stopped = [], False
    for constant in todo:
        if clock() - start > args.budget_s:
            stopped = True
            break
        e = entries[constant]
        found = [] if e["package"] in excluded else lookups.get(e["package"])
        result = C.keep_known(state["apps"].get(constant), C.discovery(e, found, excluded.get(e["package"])),
                              {r.get("source") for r in found if not (r.get("kind") == "no-data" and r.get("whole"))})
        state["apps"][constant] = S.update_app(state["apps"].get(constant), result, at)
        checked.append(constant)
    state["providers"] = lookups.stats
    state["updated"] = S.iso(at)
    names = display_names(entries)
    matrix = verify_matrix(state, entries, checked, lookups.cache)
    out = Path(args.out)
    report = {"mode": args.mode, "checked": len(checked), "due": len(todo), "targets": len(entries),
              "stopped_early": stopped, "open_breakers": dict(lookups.breaker.open),
              "seconds": round(clock() - start, 1), "requests": client.requests,
              "answered": sum(1 for c in checked if state["apps"][c].get("version")),
              "unread": sum(1 for c in checked if state["apps"][c].get("unread")),
              "statuses": _count(state["apps"][c]["status"] for c in checked), "state_note": why,
              "dashboard": board.get("number") if board else None, "revision": state.get("revision", 0),
              "dashboard_digest": body_digest(board), "rejudged": len(rejudged),
              "caught_up": [dict(state["apps"][c]["caught_up"], constant=c) for c in dict.fromkeys(rejudged + checked)
                            if state["apps"][c].get("caught_up")]}
    write_json(out / "report.json", report)
    write_json(out / "state.json", state)
    write_json(out / "verify-matrix.json", {"include": matrix})
    if cache_dir:
        write_json(cache_dir / "etags.json", client.etags)
    (out / "summary.md").write_text(_summary(state, names, report, []), encoding="utf-8")
    print(json.dumps(report, sort_keys=True))
    return EXIT_PARTIAL if stopped or lookups.breaker.open else 0


MAX_VERIFY_ATTEMPTS = 3


def verify_matrix(state, entries, checked, cache):
    """One cloud verification per artifact and version: developer-published APK, confirmed newer, not yet verified.
    Twins built from the same APK (Brave and Brave experimental) share the run; other form factors and per-ABI
    targets are different builds and are only verified with a release asset configured for them."""
    jobs = {}
    for c in checked:
        app = state["apps"][c]
        if app.get("status") != C.NEWER_CONFIRMED or app.get("source") != "github":
            continue
        v = app.get("verify") or {}
        if v.get("version") == app["version"] and not (
                v.get("status") == C.INCOMPLETE and (v.get("attempts") or 1) < MAX_VERIFY_ATTEMPTS):
            continue  # final for this version; an INCOMPLETE run (tooling, network) is retried a few times
        pkg = entries[c]["package"]
        key = artifact_key(entries[c])
        if key[1:] != ("MOBILE", ()):
            continue  # a TV/Wear or per-ABI build: the phone asset is not its APK
        rec = next((r for r in cache.get(pkg, []) if r.get("source") == "github" and r.get("kind") == "ok"), None)
        if not rec or not rec.get("asset"):
            continue
        job = jobs.setdefault((key, app["version"]), {"package": pkg, "version": app["version"], "asset": rec["asset"],
                                                      "constants": []})
        job["constants"].append(c)
    return [dict(j, constants=",".join(j["constants"]), id=j["package"].replace(".", "-")) for j in jobs.values()]


def _count(values):
    out = {}
    for v in values:
        out[v] = out.get(v, 0) + 1
    return out


def _summary(state, names, report, planned):
    body = dashboard.render(state, names, {"checked": report.get("checked", 0), "url": _run_url()})
    body = body.rsplit("\n", 1)[0]  # no state block in the step summary
    lines = [body, "", "### Run", "", "```json", json.dumps(report, indent=2, sort_keys=True), "```"]
    if planned is not None:
        lines += ["", f"### GitHub actions ({'sent' if report.get('mode') == 'live' else 'planned, dry run'})", ""]
        lines += [f"- {p['action']} {p['path']} {json.dumps({k: v for k, v in p.items() if k not in ('action', 'path')})}"
                  for p in planned] or ["- none"]
    return "\n".join(lines) + "\n"


def _run_url():
    server, repo, run = (os.environ.get(k) for k in ("GITHUB_SERVER_URL", "GITHUB_REPOSITORY", "GITHUB_RUN_ID"))
    return f"{server}/{repo}/actions/runs/{run}" if server and repo and run else None


def merge_verifications(state, out):
    """Attach this run's cloud verification results; returns their statuses (one per verify job)."""
    statuses = []
    for path in sorted(Path(out).glob("verify-*.json")):
        if path.name == "verify-matrix.json":
            continue
        try:
            res = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, ValueError):
            continue
        for constant in res.get("constants") or [res.get("constant")]:
            app = state["apps"].get(constant)
            if app and res.get("version") == app.get("version"):
                old = app.get("verify") or {}
                attempts = (old.get("attempts") or 1) + 1 if old.get("version") == res.get("version") else 1
                app["verify"] = {k: res.get(k) for k in ("status", "version", "versionCode", "evidence", "reason",
                                                         "applied", "failed", "not_run", "signer", "at")}
                app["verify"]["attempts"] = attempts
        statuses.append(res.get("status"))
    return statuses


def record_metrics(state, run_report, verified, notified, mode, partial):
    """One compact line per run, kept in the dashboard state (last 60 runs) for performance over time."""
    statuses = run_report.get("statuses") or {}
    lead = [c["days"] for c in run_report.get("caught_up") or []]
    m = {"at": S.iso(S.now()), "mode": mode, "partial": bool(partial or run_report.get("stopped_early")),
         "seconds": run_report.get("seconds") or 0, "targets": run_report.get("targets", 0),
         "due": run_report.get("due", 0), "checked": run_report.get("checked", 0),
         "answered": run_report.get("answered", 0),
         "newer": statuses.get(C.NEWER_CONFIRMED, 0) + statuses.get(C.NEWER_REPORTED, 0),
         "unknown": statuses.get(C.UNKNOWN, 0) + statuses.get(C.AMBIGUOUS, 0),
         "requests": sum((run_report.get("requests") or {}).values()), "verified": len(verified),
         "verify_ok": sum(1 for v in verified if v == C.APPLIES_CLEAN), "notified": notified,
         "caught_up": len(lead), "unread": run_report.get("unread", 0)}
    if lead:
        m["lead_days"] = sorted(lead)[len(lead) // 2]
    state["metrics"] = (state.get("metrics") or [])[-(S.METRICS - 1):] + [m]


def report(args, gh=None):
    out = Path(args.out)
    state = json.loads((out / "state.json").read_text(encoding="utf-8"))
    run_report = json.loads((out / "report.json").read_text(encoding="utf-8"))
    verified_now = merge_verifications(state, out)
    entries = entries_by_constant(args.constants)
    names = display_names(entries)
    packages = {c: e["package"] for c, e in entries.items()}
    client = Client(token=os.environ.get("GITHUB_TOKEN"))
    gh = gh or GitHub(client, args.repo, live=args.mode == "live")
    rc = 0
    try:
        board = dashboard.find(gh.bot_issues())
    except HttpError as e:
        print(f"cannot read issues: {e}", file=sys.stderr)
        board = None
        rc = EXIT_PARTIAL
    # Concurrent writer check: the dashboard must be exactly as this run found it (any edit or a second run in
    # between, including a dashboard created meanwhile, stops the write; the next run starts from the new state).
    if gh.live and body_digest(board) != run_report.get("dashboard_digest"):
        print("state conflict: the dashboard changed since discovery; not writing", file=sys.stderr)
        return EXIT_CONFLICT
    # Notify once per new actionable fingerprint.
    fresh = []
    for constant, app in state["apps"].items():
        fp = C.notification_fingerprint(app)
        if fp and fp != app.get("notified"):
            fresh.append((constant, app))
            app["notified"] = fp
        elif fp is None:
            app.pop("notified", None)
    state["mode"] = "live" if gh.live else "dry-run"
    # Before rendering: the dashboard body carries the state, metrics included.
    record_metrics(state, run_report, verified_now, len(fresh), args.mode, rc == EXIT_PARTIAL)
    state["revision"] = state.get("revision", 0) + 1
    body = dashboard.render(state, names, {"checked": run_report.get("checked", 0), "url": _run_url()})
    number = board.get("number") if board else None
    if board is None:
        created = gh.create_issue(dashboard.TITLE, body, labels=[issues.LABEL])
        # Dry run: nothing was created; the planned digest still shows where it would go.
        number = (created or {}).get("number") or (None if gh.live else "new-dashboard")
    elif (board.get("body") or "") != body:
        gh.edit_issue(board["number"], body)
    if fresh and number:
        lines, seen = ["New since the last run:", ""], set()
        for constant, app in sorted(fresh, key=lambda kv: names.get(kv[0], kv[0]).lower()):
            key = (packages.get(constant), app.get("version"), app.get("status"))
            if key in seen:  # variants of one package: one line
                continue
            seen.add(key)
            v = app.get("verify") or {}
            lines.append(f"- **{names.get(constant, constant)}** {app.get('verified')} → {app.get('version')} "
                         f"({app.get('status')}, {app.get('source')})" + (f", {v.get('status')}" if v else ""))
        gh.comment(number, "\n".join(lines) + "\n\n<!-- heval-maintenance:digest -->")
    try:
        open_issues = gh.open_issues()
        linked = issues.sync(gh, state, names, packages, open_issues, number)
    except HttpError as e:
        print(f"issue sync skipped: {e}", file=sys.stderr)
        linked, rc = [], EXIT_PARTIAL
    run_report["linked_issues"] = linked
    run_report["planned_actions"] = len(gh.planned)
    write_json(out / "state.json", state)
    write_json(out / "report.json", run_report)
    if args.state_file:
        write_json(args.state_file, state)
    (out / "summary.md").write_text(_summary(state, names, run_report, gh.planned), encoding="utf-8")
    print(json.dumps({"planned": gh.planned, "fresh": [c for c, _ in fresh]}, indent=1))
    return rc


def main(argv=None):
    p = argparse.ArgumentParser(prog="maintenance.run")
    sub = p.add_subparsers(dest="cmd", required=True)
    for name in ("discover", "report"):
        s = sub.add_parser(name)
        s.add_argument("--repo", required=True)
        s.add_argument("--mode", choices=("dry-run", "live"), default="dry-run")
        s.add_argument("--out", default="maintenance-out")
        s.add_argument("--state-file")
        s.add_argument("--constants", default=str(CONSTANTS))
        s.add_argument("--config")
    d = sub.choices["discover"]
    d.add_argument("--only")
    d.add_argument("--force-all", action="store_true")
    d.add_argument("--cache-dir")
    d.add_argument("--budget-s", type=float, default=1500)
    args = p.parse_args(argv)
    if args.cmd == "discover":
        return discover(args)
    return report(args)


if __name__ == "__main__":
    sys.exit(main())
