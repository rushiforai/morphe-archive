"""The Maintenance dashboard issue: one issue, edited in place, state embedded in a hidden block."""
from . import classify as C
from . import state as S

MARKER = "<!-- heval-maintenance:dashboard -->"
TITLE = "Maintenance dashboard"
ATTENTION = (C.NEWER_CONFIRMED, C.NEWER_REPORTED)
UNCLEAR = (C.AMBIGUOUS, C.PROVIDER_FAILED, C.UNKNOWN)


def _cell(text):
    return str(text if text is not None else "").replace("|", "\\|").replace("\n", " ")[:120]


def _verify_text(app):
    v = app.get("verify") or {}
    if not v:
        return "queued" if app.get("status") in ATTENTION else ""
    text = v.get("status", "")
    levels = v.get("evidence") or {}
    # The cloud's matcher evidence is the CLI's --validate uniqueness check, not the full fingerprint probe.
    label = {"matcher": "unique matches" if levels.get("matcher_source") else "matcher"}
    passed = [label.get(k, k) for k in C.EVIDENCE_LEVELS if levels.get(k) == "PASS"]
    if passed:
        text += " (" + ", ".join(passed) + ")"
    if v.get("not_run"):
        text += ", not run: " + ", ".join(v["not_run"])
    return text


def render(state, names, run=None):
    apps = state["apps"]
    rows = {status: [] for status in C.DISCOVERY}
    for constant, app in sorted(apps.items(), key=lambda kv: names.get(kv[0], kv[0]).lower()):
        rows.setdefault(app.get("status") or C.UNKNOWN, []).append((constant, app))
    mirror = sum(C.mirror_only(app) for app in apps.values())
    counts = ", ".join(f"{len(rows[s])} {s.lower().replace('_', ' ')}" +
                       (f" ({mirror} by a mirror only)" if s == C.CURRENT and mirror else "")
                       for s in C.DISCOVERY if rows.get(s))
    lines = [MARKER, f"# {TITLE}", ""]
    meta = [f"Updated {state.get('updated') or '-'}"]
    if run:
        meta.append(f"[run]({run['url']})" if run.get("url") else "")
        meta.append(f"{run.get('checked', 0)} checked this run")
    lines += [" · ".join(m for m in meta if m), "", f"**{len(apps)} targets:** {counts or 'none yet'}", ""]
    unread = [names.get(c, c) for c, a in apps.items() if a.get("unread")]
    if unread:
        lines += [f"**{len(unread)} store pages could not be read** (another page format, not \"no version shown\"): "
                  + ", ".join(sorted(unread, key=str.lower)), ""]
    relisted = [f"{names.get(c, c)} ({a['relisted'][:10]})" for c, a in apps.items() if a.get("relisted")]
    if relisted:
        lines += ["Store page updated under the same version name, maybe a rebuild (only a hint): "
                  + ", ".join(sorted(relisted, key=str.lower)), ""]
    lines += ["An update listed here has been seen, not verified. Verification levels are shown separately; "
              "`APPLIES_CLEAN` means the patches applied, not that the app works.", ""]

    attention = [r for s in ATTENTION for r in rows.get(s, [])]
    lines += ["## Needs attention", ""]
    if attention:
        lines += ["| App | Verified | Seen | Source | Status | Since | Verification | Note |",
                  "|---|---|---|---|---|---|---|---|"]
        for constant, app in attention:
            lines.append("| " + " | ".join(_cell(x) for x in (
                names.get(constant, constant), app.get("verified"), app.get("version"), app.get("source"),
                app.get("status"), (app.get("first_seen") or "")[:10], _verify_text(app), app.get("note"))) + " |")
    else:
        lines.append("Nothing new.")
    lines.append("")

    unclear = [r for s in UNCLEAR for r in rows.get(s, [])]
    if unclear:
        lines += [f"<details><summary>Unclear ({len(unclear)})</summary>", "",
                  "| App | Verified | Status | Note |", "|---|---|---|---|"]
        for constant, app in unclear:
            lines.append("| " + " | ".join(_cell(x) for x in (
                names.get(constant, constant), app.get("verified"), app.get("status"), app.get("note"))) + " |")
        lines += ["", "</details>", ""]

    behind = rows.get(C.SOURCE_BEHIND, [])
    if behind:
        lines += [f"<details><summary>Source behind ({len(behind)}): an update would not be seen here</summary>", "",
                  "| App | Verified | Source shows | Source |", "|---|---|---|---|"]
        for constant, app in behind:
            lines.append("| " + " | ".join(_cell(x) for x in (
                names.get(constant, constant), app.get("verified"), app.get("version"), app.get("source"))) + " |")
        lines += ["", "</details>", ""]

    metrics = state.get("metrics") or []
    if metrics:
        lines += [f"<details><summary>Recent runs ({len(metrics)} kept)</summary>", "",
                  "| Run | Mode | Seconds | Due | Checked | Answered | Newer | Cloud verified | Notified | Caught up |",
                  "|---|---|---|---|---|---|---|---|---|---|"]
        for m in metrics[-10:][::-1]:
            lead = f" (median {m['lead_days']} d)" if m.get("lead_days") is not None else ""
            lines.append("| " + " | ".join(_cell(x) for x in (
                m["at"][:16].replace("T", " "), m["mode"] + (" partial" if m.get("partial") else ""),
                m.get("seconds"), m.get("due"), m.get("checked"), m.get("answered"), m.get("newer"),
                f"{m.get('verify_ok', 0)}/{m.get('verified', 0)}", m.get("notified"),
                f"{m.get('caught_up', 0)}{lead}")) + " |")
        lines += ["", "</details>", ""]

    current = rows.get(C.CURRENT, [])
    if current:
        lines += [f"<details><summary>Up to date ({len(current)})</summary>", "",
                  ", ".join(f"{names.get(c, c)} {a.get('verified')}" + (" (mirror only)" if C.mirror_only(a) else "")
                            for c, a in current), "", "</details>", ""]
    excluded = rows.get(C.EXCLUDED, [])
    if excluded:
        lines += [f"<details><summary>Excluded ({len(excluded)})</summary>", ""]
        lines += [f"- {names.get(c, c)}: {a.get('note')}" for c, a in excluded]
        lines += ["", "</details>", ""]

    providers = state.get("providers") or {}
    if providers:
        lines += ["<details><summary>Sources</summary>", "", "| Source | Requests | Answers | Failures | State |",
                  "|---|---|---|---|---|"]
        for name, p in sorted(providers.items()):
            lines.append(f"| {name} | {p.get('requests', 0)} | {p.get('ok', 0)} | {p.get('failed', 0)} | "
                         f"{_cell(p.get('open') or 'ok')} |")
        lines += ["", "</details>", ""]
    lines += ["_Updated automatically by the App maintenance workflow; edits to this issue are overwritten._", "",
              S.encode(state)]
    return "\n".join(lines)


BOT = "github-actions[bot]"


def find(issues):
    """The bot's open dashboard (lowest number when there are several). Issues by anyone else that copy the marker
    are ignored: only the bot's own issue is ever read as state or edited."""
    boards = [i for i in issues if MARKER in (i.get("body") or "") and i.get("state", "open") == "open"
              and ((i.get("user") or {}).get("login") in (None, BOT))]
    return min(boards, key=lambda i: i.get("number") or 0) if boards else None
