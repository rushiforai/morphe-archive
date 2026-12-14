"""Link detected updates to existing user issues instead of opening duplicates. Never closes an issue."""
import re

from . import classify as C

LABEL = "app-update"
MAX_COMMENTS_PER_RUN = 5
SKIP_LABELS = {"wontfix", "invalid", "duplicate"}


def marker(package, version):
    return f"<!-- heval-maintenance:pkg={package}:v={version} -->"


def _mentions(issue, name, package):
    title = issue.get("title") or ""
    text = f"{title}\n{issue.get('body') or ''}"
    if package and package in text:
        return True
    words = [w for w in re.split(r"[^A-Za-z0-9]+", name) if len(w) > 2]
    if not words:
        return False
    return re.search(r"\b" + r"\W+".join(map(re.escape, words)) + r"\b", title, re.I) is not None


def _is_update_request(issue, version):
    title = (issue.get("title") or "").lower()
    return "update" in title or "version" in title or (version and version in title)


def candidates(issues, name, package, version, dashboard_number=None):
    out = []
    for issue in issues:
        if issue.get("number") == dashboard_number or "pull_request" in issue:
            continue
        labels = {l["name"] if isinstance(l, dict) else l for l in issue.get("labels", [])}
        if labels & SKIP_LABELS:
            continue
        if _mentions(issue, name, package) and (LABEL in labels or _is_update_request(issue, version)):
            out.append(issue)
    return out


def sync(gh, state, names, packages, issues, dashboard_number=None, budget=MAX_COMMENTS_PER_RUN):
    """For each confirmed update, label matching open user issues and leave one short note per issue, package and
    version (marker-deduplicated across runs; variants of one package count once). Mirror-only reports stay on the
    dashboard: mirrors lag and reorder, so they never notify users. Returns a summary list."""
    summary, labelled, noted = [], set(), set()
    links = state.setdefault("links", {})  # issue number -> markers already posted (also covers dry runs)
    for constant, app in sorted(state["apps"].items()):
        if app.get("status") != C.NEWER_CONFIRMED or not app.get("version"):
            continue
        name, package, version = names.get(constant, constant), packages.get(constant), app["version"]
        for issue in candidates(issues, name, package, version, dashboard_number):
            labels = {l["name"] if isinstance(l, dict) else l for l in issue.get("labels", [])}
            if LABEL not in labels and issue["number"] not in labelled:
                gh.add_labels(issue["number"], [LABEL])
                labelled.add(issue["number"])
            tag = marker(package, version)
            if (issue["number"], tag) in noted or tag in links.get(str(issue["number"]), []):
                continue
            noted.add((issue["number"], tag))
            if any(tag in (c.get("body") or "") for c in gh.comments(issue["number"])):
                continue
            if budget <= 0:
                summary.append({"issue": issue["number"], "app": name, "skipped": "comment budget"})
                continue
            body = (f"{name} {version} has been released (seen via {app.get('source')}). It is on the maintenance queue; support is added once "
                    f"the patches are verified against that version.\n\n{tag}")
            gh.comment(issue["number"], body)
            links.setdefault(str(issue["number"]), []).append(tag)
            links[str(issue["number"])] = links[str(issue["number"])][-5:]
            budget -= 1
            summary.append({"issue": issue["number"], "app": name, "version": version})
    return summary
