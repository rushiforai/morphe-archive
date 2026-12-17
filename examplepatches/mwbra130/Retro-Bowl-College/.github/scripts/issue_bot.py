#!/usr/bin/env python3
"""Issue-form validation, deterministic titles, labels, and lightweight triage."""
import hashlib
import json
import os
import re
import urllib.error
import urllib.request
from datetime import datetime, timezone

API = os.environ.get("GITHUB_API_URL", "https://api.github.com")
REPO = os.environ.get("GITHUB_REPOSITORY", "")
TOKEN = os.environ.get("GITHUB_TOKEN", "")
EVENT_NAME = os.environ.get("EVENT_NAME", "")
EVENT_PATH = os.environ.get("GITHUB_EVENT_PATH", "")

BUG_FIELDS = [
    "App name",
    "Android package name",
    "Morphe patch name",
    "App version installed",
    "What happened?",
    "Steps to reproduce",
]
FEATURE_FIELDS = ["App name", "Feature requested"]
NEW_APP_FIELDS = ["App name", "App URL", "Patches wanted"]
NEW_PATCH_FIELDS = ["App name", "App URL", "Patch wanted"]
QUESTION_FIELDS = ["Question"]

LABELS = {
    "app-update": ("ededed", "A supported app has a newer version available"),
    "bug": ("d73a4a", "Something is not working as expected"),
    "new-patch": ("1d76db", "Request a new patch or patch improvement"),
    "new-app": ("0e8a16", "Request support for a new app"),
    "question": ("d876e3", "A question or more information is needed"),
}
MEDIA = re.compile(
    r"https?://(?:github\.com/user-attachments/assets/|user-images\.githubusercontent\.com/|"
    r"private-user-images\.githubusercontent\.com/|media\.githubusercontent\.com/)[^\s)]+",
    re.I,
)
URL = re.compile(r"https://[^\s<>]+", re.I)
PLACEHOLDERS = {"_no response_", "n/a", "none", "not provided", "no response", "unknown"}


def api(path, method="GET", data=None):
    raw = json.dumps(data).encode() if data is not None else None
    request = urllib.request.Request(
        API.rstrip("/") + "/repos/" + REPO + path,
        data=raw,
        method=method,
        headers={
            "Authorization": "Bearer " + TOKEN,
            "Accept": "application/vnd.github+json",
            "Content-Type": "application/json",
            "User-Agent": "morphe-issue-bot",
            "X-GitHub-Api-Version": "2022-11-28",
        },
    )
    with urllib.request.urlopen(request, timeout=25) as response:
        payload = response.read()
        return json.loads(payload) if payload else {}


def ensure_labels():
    """Create the five supported issue labels; existing labels are left unchanged."""
    for name, (color, description) in LABELS.items():
        try:
            api("/labels", "POST", {"name": name, "color": color, "description": description})
        except urllib.error.HTTPError as error:
            # GitHub returns 422 when a label with this name already exists.
            if error.code != 422:
                raise


def section(body, name):
    match = re.search(
        r"(?ims)^###\s+" + re.escape(name) + r"\s*\n(.*?)(?=^###\s+|\Z)",
        body or "",
    )
    if not match:
        return ""
    value = match.group(1).strip()
    return "" if value.lower() in PLACEHOLDERS else value


def clean_summary(value, limit=90):
    lines = (value or "").splitlines()
    selected = ""
    for line in lines:
        line = re.sub(r"^\s*(?:[-*]\s*)?", "", line.strip())
        line = re.sub(r"^\((.*)\)$", r"\1", line).strip()
        if not line or URL.fullmatch(line):
            continue
        if re.fullmatch(r"\[[^]]+\]\(https?://[^)]+\)", line, re.I):
            continue
        selected = line
        break
    value = re.sub(r"\s+", " ", selected).strip()
    value = re.sub(r"^[\s:—–-]+|[\s.]+$", "", value)
    value = re.sub(r"^\*\*(.*)\*\*$", r"\1", value)
    return value[:limit].rstrip()


def legacy_form(issue, issue_type):
    body = issue.get("body") or ""
    if issue_type == "bug":
        return bool(section(body, "Bug description") and not section(body, "What happened?"))
    if issue_type == "feature":
        return bool(section(body, "Feature description") and not section(body, "Feature requested"))
    return False


def app_name(body):
    return clean_summary(section(body, "App name"), 70)


def package_name(body):
    return section(body, "Android package name").strip().lower()


def patch_name(body):
    return re.sub(r"\s+", " ", section(body, "Morphe patch name")).strip().lower()


def issue_kind(issue):
    names = {label.get("name", "").lower() for label in issue.get("labels", [])}
    title = (issue.get("title") or "").strip().lower()
    if "app-update" in names:
        return "app-update"
    if "bug" in names or title.startswith("bug:"):
        return "bug"
    if "new-app" in names or title.startswith("new-app:"):
        return "new-app"
    if title.startswith("feat:") or "enhancement" in names:
        return "feature"
    if title.startswith("new-patch:"):
        return "new-patch"
    if "new-patch" in names:
        return "new-patch"
    if "question" in names or title.startswith("question:"):
        return "question"
    return "other"


def required_fields(kind):
    return {
        "bug": BUG_FIELDS,
        "feature": FEATURE_FIELDS,
        "new-app": NEW_APP_FIELDS,
        "new-patch": NEW_PATCH_FIELDS,
        "question": QUESTION_FIELDS,
    }.get(kind, [])


def missing(body, fields=None):
    """Return only missing required fields, plus URL/attachment format errors when supplied."""
    fields = BUG_FIELDS if fields is None else fields
    absent = [name for name in fields if not section(body, name)]
    app_url = section(body, "App URL")
    if app_url and not URL.search(app_url):
        absent.append("A valid HTTPS URL for the app")
    source = section(body, "APK download source and direct link")
    if source and not URL.search(source):
        absent.append("A direct URL to the APK source")
    evidence = section(body, "Screenshot or screen recording")
    if evidence and not MEDIA.search(evidence):
        absent.append("A GitHub screenshot/video attachment URL")
    return list(dict.fromkeys(absent))


def format_title(issue, issue_type):
    """Build a stable title from the issue form, not from an untrusted free-form prefix."""
    body = issue.get("body") or ""
    app = app_name(body)
    old_title = (issue.get("title") or "").strip()
    old_tail = re.sub(r"^(?:bug|feat|new-app|new-patch|question)\s*:\s*", "", old_title, flags=re.I)
    summaries = {
        "bug": section(body, "What happened?") or section(body, "Morphe patch name"),
        "feature": section(body, "Feature requested"),
        "new-app": section(body, "Patches wanted"),
        "new-patch": section(body, "Patch wanted"),
        "question": section(body, "Question"),
    }
    summary = clean_summary(summaries.get(issue_type, ""), 90) or clean_summary(old_tail, 90)
    prefixes = {
        "bug": "bug:",
        "feature": "feat:",
        "new-app": "new-app:",
        "new-patch": "new-patch:",
        "question": "question:",
    }
    prefix = prefixes.get(issue_type)
    if not prefix:
        return old_title
    if issue_type == "question":
        result = prefix + (" " + summary if summary else "")
    else:
        result = prefix + (" " + app if app else "")
        if summary and summary.lower() != app.lower():
            result += (" - " if app else " ") + summary
    return result.strip()[:180]


def set_labels(issue, add=(), remove=()):
    current = [item.get("name", "") for item in issue.get("labels", [])]
    updated = list(dict.fromkeys([name for name in current if name not in remove] + list(add)))
    if current != updated:
        api("/issues/" + str(issue["number"]), "PATCH", {"labels": updated})
        issue["labels"] = [{"name": name} for name in updated]


def post_comment(issue_number, text):
    return api("/issues/" + str(issue_number) + "/comments", "POST", {"body": text})


def ensure_missing_comment(issue, absent):
    digest = hashlib.sha256("\n".join(absent).encode()).hexdigest()[:12]
    marker = "<!-- morphe-issue-bot:missing:" + digest + " -->"
    comments = api("/issues/" + str(issue["number"]) + "/comments?per_page=100")
    if any(marker in item.get("body", "") for item in comments):
        return
    heading = "Please edit this issue and add the missing required information:"
    body = heading + "\n\n" + "\n".join("- " + item for item in absent)
    body += "\n\nEdit the original issue rather than opening a second report."
    body += "\n\n" + marker
    post_comment(issue["number"], body)


def duplicate_candidates(issue):
    body = issue.get("body") or ""
    package = package_name(body)
    patch = patch_name(body)
    if not package or not patch:
        return []
    issues = api("/issues?state=all&per_page=100&sort=updated&direction=desc")
    matches = []
    for candidate in issues:
        if candidate.get("number") == issue.get("number") or "pull_request" in candidate:
            continue
        if package_name(candidate.get("body") or "") == package and patch_name(candidate.get("body") or "") == patch:
            matches.append(candidate)
        if len(matches) == 3:
            break
    return matches


def suggest_duplicates(issue):
    matches = duplicate_candidates(issue)
    if not matches:
        return
    comments = api("/issues/" + str(issue["number"]) + "/comments?per_page=100")
    if any("morphe-issue-bot:duplicate-suggestion" in item.get("body", "") for item in comments):
        return
    links = "\n".join(
        "- #" + str(item["number"]) + ": " + item["title"] + " — " + item["html_url"]
        for item in matches
    )
    body = "Possible duplicates for the same app and patch:\n\n" + links
    body += "\n\nIf one describes the same problem, reply /duplicate #NUMBER. Similarity alone never closes an issue."
    body += "\n\n<!-- morphe-issue-bot:duplicate-suggestion -->"
    post_comment(issue["number"], body)


def handle_issue(issue):
    kind = issue_kind(issue)
    if kind in {"other", "app-update"}:
        return
    body = issue.get("body") or ""
    category_label = {
        "bug": "bug",
        "feature": "new-patch",
        "new-app": "new-app",
        "new-patch": "new-patch",
        "question": "question",
    }[kind]
    set_labels(issue, [category_label], ["enhancement"])

    # Existing reports created with the old forms use different headings.
    # Keep them intact instead of incorrectly requesting fields they never had.
    if legacy_form(issue, kind):
        set_labels(issue, (), ["question"])
        return

    title = format_title(issue, kind)
    if title and title != issue.get("title"):
        api("/issues/" + str(issue["number"]), "PATCH", {"title": title})
        issue["title"] = title

    absent = missing(body, required_fields(kind))
    if absent:
        if kind != "question":
            set_labels(issue, ["question"])
        ensure_missing_comment(issue, absent)
        return
    if kind != "question":
        set_labels(issue, (), ["question"])
    if kind == "bug":
        suggest_duplicates(issue)


def confirm_duplicate(issue, comment):
    match = re.fullmatch(r"/duplicate\s+#?(\d+)", (comment.get("body") or "").strip(), re.I)
    if not match or comment.get("user", {}).get("login") != issue.get("user", {}).get("login"):
        return
    number = int(match.group(1))
    if number == issue["number"]:
        return
    target = api("/issues/" + str(number))
    if "pull_request" in target:
        return
    if package_name(issue.get("body") or "") != package_name(target.get("body") or ""):
        return
    if patch_name(issue.get("body") or "") != patch_name(target.get("body") or ""):
        return
    post_comment(issue["number"], "Duplicate confirmed. Continue in #" + str(number) + ": " + target["html_url"])
    api("/issues/" + str(issue["number"]), "PATCH", {"state": "closed", "state_reason": "duplicate"})
    latest = api("/issues/" + str(issue["number"]))
    set_labels(latest, ["duplicate"], ["question"])


def confirm_duplicate_reactions():
    for issue in api("/issues?state=open&per_page=100"):
        if "pull_request" in issue or issue_kind(issue) != "bug":
            continue
        for item in api("/issues/" + str(issue["number"]) + "/comments?per_page=100"):
            if "morphe-issue-bot:duplicate-suggestion" not in item.get("body", ""):
                continue
            reactions = api("/issues/comments/" + str(item["id"]) + "/reactions")
            reporter = issue.get("user", {}).get("login")
            if any(r.get("content") == "+1" and r.get("user", {}).get("login") == reporter for r in reactions):
                numbers = re.findall(r"(?m)^- #([0-9]+):", item.get("body", ""))
                if numbers:
                    confirm_duplicate(issue, {"body": "/duplicate #" + numbers[0], "user": {"login": reporter}})
                break


def reconcile_existing():
    for issue in api("/issues?state=open&per_page=100"):
        if "pull_request" not in issue and issue_kind(issue) in {"bug", "feature", "new-app", "new-patch", "question"}:
            handle_issue(issue)


def remove_legacy_labels():
    try:
        api("/labels/enhancement", "DELETE")
    except urllib.error.HTTPError as error:
        if error.code != 404:
            raise


def close_stale_incomplete():
    for issue in api("/issues?state=open&labels=question&per_page=100"):
        if "pull_request" in issue:
            continue
        kind = issue_kind(issue)
        if kind == "question" or kind in {"other", "app-update"}:
            continue
        if not missing(issue.get("body") or "", required_fields(kind)):
            continue
        updated = datetime.fromisoformat(issue["updated_at"].replace("Z", "+00:00"))
        if (datetime.now(timezone.utc) - updated).total_seconds() < 7 * 24 * 60 * 60:
            continue
        post_comment(issue["number"], "Closing because the required details were not added within 7 days. Submit a complete report if you still need help.")
        api("/issues/" + str(issue["number"]), "PATCH", {"state": "closed", "state_reason": "not_planned"})
        latest = api("/issues/" + str(issue["number"]))
        set_labels(latest, (), ["question"])


def main():
    if not REPO or not TOKEN:
        raise RuntimeError("GITHUB_REPOSITORY and GITHUB_TOKEN are required")
    ensure_labels()
    event = {}
    if EVENT_PATH and os.path.isfile(EVENT_PATH) and os.path.getsize(EVENT_PATH):
        with open(EVENT_PATH, encoding="utf-8") as stream:
            event = json.load(stream)

    if EVENT_NAME in {"schedule", "workflow_dispatch", "push"}:
        reconcile_existing()
        confirm_duplicate_reactions()
        close_stale_incomplete()
        remove_legacy_labels()
        return
    if EVENT_NAME == "issues":
        issue = event.get("issue")
        if not issue or "pull_request" in issue:
            return
        if event.get("action") == "closed":
            if issue_kind(issue) != "question":
                set_labels(issue, (), ["question"])
        elif event.get("action") in {"opened", "edited", "reopened"}:
            handle_issue(issue)
    elif EVENT_NAME == "issue_comment":
        issue = event.get("issue") or {}
        comment = event.get("comment") or {}
        if "pull_request" not in issue and comment.get("user", {}).get("login") == issue.get("user", {}).get("login"):
            confirm_duplicate(issue, comment)


if __name__ == "__main__":
    main()
