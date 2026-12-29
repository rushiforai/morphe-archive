#!/usr/bin/env python3
"""Issue-form validation, deterministic titles, labels, and lightweight triage."""
import hashlib
import json
import os
import re
import urllib.error
import time
import urllib.request
from datetime import datetime, timezone

API = os.environ.get("GITHUB_API_URL", "https://api.github.com")
REPO = os.environ.get("GITHUB_REPOSITORY", "")
TOKEN = os.environ.get("GITHUB_TOKEN", "")
EVENT_NAME = os.environ.get("EVENT_NAME", "")
EVENT_PATH = os.environ.get("GITHUB_EVENT_PATH", "")
AI_API_KEY = os.environ.get("AI_API_KEY", "")
AI_BASE_URL = os.environ.get("AI_BASE_URL", "https://text.pollinations.ai/v1").rstrip("/")
AI_MIN_INTERVAL = float(os.environ.get("AI_MIN_INTERVAL", "0"))
AI_PATH = os.environ.get("AI_PATH", "/chat/completions")
AI_DEBUG = os.environ.get("AI_DEBUG", "") == "1"
AI_VISION = os.environ.get("AI_VISION", "0") == "1"
AI_MODEL = os.environ.get("AI_MODEL", "")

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


def clean_context(text):
    text = re.sub(r"<!--.*?-->", "", text or "", flags=re.S)
    text = re.sub(r"!\[[^]]*\]\([^)]*\)", "", text)
    text = re.sub(r"<img[^>]*>", "", text, flags=re.I)
    text = re.sub(r"(?ims)^###\s+Acknowledgements\s*\n.*?(?=^###\s+|\Z)", "", text)
    text = re.sub(r"(?im)^_No response_\s*$", "", text)
    return re.sub(r"\n{3,}", "\n\n", text).strip()


_last_ai_call = 0.0


def call_ai(prompt, image_urls):
    """One AI call with rate-limit/transient retries. Raw text or None."""
    global _last_ai_call
    for attempt in range(3):
        wait = AI_MIN_INTERVAL - (time.time() - _last_ai_call)
        if _last_ai_call and wait > 0:
            time.sleep(wait)
        content = prompt
        if image_urls:
            content = [{"type": "text", "text": prompt + "\n\nScreenshots from the issue are attached; use what they show as context too."}]
            content += [{"type": "image_url", "image_url": {"url": url}} for url in image_urls]
        payload = {
            "model": AI_MODEL,
            "messages": [{"role": "user", "content": content}],
            "temperature": 0,
            "max_tokens": 1024,
        }
        headers = {"Content-Type": "application/json", "User-Agent": "morphe-issue-bot"}
        if AI_API_KEY:
            headers["Authorization"] = "Bearer " + AI_API_KEY
        request = urllib.request.Request(
            AI_BASE_URL + AI_PATH,
            data=json.dumps(payload).encode(),
            method="POST",
            headers=headers,
        )
        try:
            _last_ai_call = time.time()
            with urllib.request.urlopen(request, timeout=90) as response:
                data = json.loads(response.read())
            text = data["choices"][0]["message"]["content"]
        except urllib.error.HTTPError as error:
            if AI_DEBUG:
                print("AI HTTP", error.code, error.headers.get("Retry-After") if error.headers else None)
            if error.code in (402, 429, 500, 503) and attempt < 2:
                retry = error.headers.get("Retry-After") if error.headers else None
                time.sleep(min(float(retry), 120) if retry and retry.isdigit() else (46 if error.code in (402, 429) else 10))
                continue
            return None
        except Exception as error:
            if AI_DEBUG:
                print("AI error:", type(error).__name__, error)
            return None
        if AI_DEBUG:
            print("AI raw:", repr(text))
        return text
    return None


def ai_summary(issue, issue_type):
    """Two passes: extract the facts from full context, then title from the facts."""
    if not AI_MODEL:
        return None
    raw_body = issue.get("body") or ""
    body = clean_context(raw_body)[:6000]
    image_urls = []
    if AI_VISION:
        seen = set()
        for url in re.findall(r"https://[^\s)\]\"']+\.(?:png|jpe?g|webp|gif)(?:\?[^\s)\]\"']*)?", raw_body, re.I) + \
                re.findall(r"https://github\.com/user-attachments/assets/[^\s)\]\"']+", raw_body):
            if url not in seen:
                seen.add(url)
                image_urls.append(url)
        image_urls = image_urls[:4]
    comments = ""
    try:
        for item in api("/issues/" + str(issue["number"]) + "/comments?per_page=100"):
            if item.get("user", {}).get("type") == "Bot":
                continue
            if AI_VISION:
                for url in re.findall(r"https://github\.com/user-attachments/assets/[^\s)\]\"']+", item.get("body") or ""):
                    if url not in image_urls and len(image_urls) < 4:
                        image_urls.append(url)
            text = clean_context(item.get("body") or "")
            if text:
                comments += "\n\nComment by " + item["user"]["login"] + ":\n" + text[:2000]
    except Exception:
        comments = ""
    labels = ", ".join(label.get("name", "") for label in issue.get("labels", []))
    context = (
        "Issue type: " + issue_type + "\n"
        "Labels: " + labels + "\n"
        "Current title: " + (issue.get("title") or "") + "\n\n"
        "Issue body:\n" + body + ("\n\nComments:" + comments[:6000] if comments else "")
    )
    facts = call_ai(
        "Read this GitHub issue and every comment. In 3 to 5 short sentences, "
        "state only the facts: the app (correct spelling; the product is Morphe, "
        "never Morph), whether this is a bug symptom or a request for something "
        "that does not exist yet, exactly what happens or exactly what is being "
        "asked for, the most specific details given (named language, version, "
        "package, setting, error text, limits), and any status the comments "
        "establish, and which ask is the main one versus optional or secondary "
        "(words like if possible mark secondary). Do not invent anything. "
        "Start with one line exactly like "
        "'TYPE: bug' choosing the type yourself from the content, not the "
        "labels: bug (something existing is broken or behaves wrong after "
        "patching, even if phrased as a request to hide or remove it), "
        "feature (improve or "
        "update an existing patch), new-app (patch an app with no patches "
        "yet or the text says no patches exist), new-patch (add a patch to an "
        "already supported app), or "
        "question (asking for information). Second line exactly like "
        "'LABELS: bug' listing every label that fits from only: bug, "
        "new-app, new-patch, question, app-update (asking to update "
        "patches for a newer app version), accessibility, documentation, "
        "invalid (spam, empty, or off-topic), help wanted, good first "
        "issue. Then the facts.\n\n" + context,
        image_urls,
    )
    if not facts:
        return None
    kind_match = re.search(r"(?im)^TYPE:\s*(bug|feature|new-app|new-patch|question)\b", facts)
    if kind_match:
        issue_type = kind_match.group(1)
    allowed = {'bug', 'new-app', 'new-patch', 'question', 'app-update',
               'accessibility', 'documentation', 'invalid', 'help wanted',
               'good first issue'}
    labels_match = re.search(r'(?im)^LABELS:\s*(.+)$', facts)
    ai_labels = []
    if labels_match:
        ai_labels = [x.strip().lower() for x in labels_match.group(1).split(',')
                     if x.strip().lower() in allowed]
    prompt = (
        "Write a title summary for a GitHub issue in exactly 5 to 7 words, "
        "using these facts. Name the app and the actual problem or request. "
        "Include the most specific detail in the facts instead of generic "
        "filler words like app, feature, process, or integration. For a bug, "
        "describe the symptom. For a request, phrase it as the thing being "
        "asked for (for example starting with Add, Unlock, Update, or Support), "
        "never as something failing. Do not waste words on patch, requested, "
        "request, or please. If the facts ask for two things, name both and "
        "drop filler to fit, main ask first; an optional secondary ask never "
        "replaces the main ask. Only include a package name if the issue is "
        "about the package itself. Keep version numbers written normally, "
        "like 8.0. Plain words only, no prefix like bug: or feat:, "
        "no quotes, no trailing period, no explanation. Reply with only the "
        "summary.\n\nFacts:\n" + facts.strip()
    )
    app_text = app_name(raw_body)
    if not app_text:
        tail = re.sub(r"^(?:bug|feat|new-app|new-patch|question)\s*:\s*", "", issue.get("title") or "", flags=re.I)
        app_text = tail.split(" - ")[0]
    if "." in app_text and " " not in app_text.strip():
        app_text = ""
    app_words = [w for w in re.findall(r"[A-Za-z0-9]+", app_text.lower()) if len(w) > 2]
    for attempt in range(3):
        text = call_ai(prompt, [])
        if not text:
            return None
        text = re.sub(r"\s+", " ", text).strip().strip("\"'`")
        text = re.sub(r"^(?:bug|feat|new-app|new-patch|question)\s*:\s*", "", text, flags=re.I)
        text = text.rstrip(".").strip()
        words_ok = 5 <= len(text.split()) <= 7
        needed = min(len(app_words), 2)
        app_ok = not app_words or sum(w in text.lower() for w in app_words) >= needed
        negation_ok = not (re.search(r'\b(no|remove|without)\s+ads?\b', facts, re.I)
                           and re.search(r'\bads?\b', text, re.I)
                           and not re.search(r'\b(no|remove|adfree|ad-free)\b', text, re.I))
        package_ok = negation_ok and not re.search(r"\b[a-z][a-z0-9_]*(?:\.[a-z][a-z0-9_]*){2,}\b", text)
        if words_ok and app_ok and package_ok:
            verdict = call_ai(
                "Facts about a GitHub issue:\n" + facts.strip() + "\n\n"
                "Proposed title summary: " + text + "\n\n"
                "Check the title against the facts. It must name the app with "
                "its correct name, cover the main ask or symptom (not only a "
                "secondary one), and contain nothing the facts contradict or "
                "do not support. If it passes, reply with only OK. If it "
                "fails, reply with only a corrected title summary of exactly "
                "5 to 7 words, no prefix, no quotes, no explanation.",
                [],
            )
            if verdict and verdict.strip().upper().startswith("OK"):
                return issue_type, text, ai_labels
            if verdict:
                fixed = re.sub(r"\s+", " ", verdict).strip().strip("\"'`").rstrip(".").strip()
                fixed = re.sub(r"^(?:bug|feat|new-app|new-patch|question)\s*:\s*", "", fixed, flags=re.I)
                if 5 <= len(fixed.split()) <= 7 and \
                        (not app_words or sum(w in fixed.lower() for w in app_words) >= needed) and \
                        not re.search(r"\b[a-z][a-z0-9_]*(?:\.[a-z][a-z0-9_]*){2,}\b", fixed):
                    return issue_type, fixed, ai_labels
            prompt += "\n\nThat title did not match the facts. Reply again with exactly 5 to 7 words naming the app correctly and covering the main ask or symptom."
            continue
        prompt += "\n\nYour last reply was not 5 to 7 words naming the app correctly, or it used a package name. Reply again with exactly 5 to 7 words only, naming the app (shorten a long app name if needed) and the problem or request, no package name."
    return None


def format_title(issue, issue_type):
    """Prefix plus an AI-picked 5-7 word summary; keep the user's title if AI fails."""
    prefixes = {
        "bug": "bug:",
        "feature": "feat:",
        "new-app": "new-app:",
        "new-patch": "new-patch:",
        "question": "question:",
    }
    prefix = prefixes.get(issue_type)
    old_title = (issue.get("title") or "").strip()
    result = ai_summary(issue, issue_type)
    if result:
        ai_kind, summary, ai_labels = result
        issue['_ai_kind'] = ai_kind
        issue['_ai_labels'] = ai_labels
        if issue_type in {'bug', 'question'}:
            ai_kind = issue_type
        return (prefixes.get(ai_kind, prefix or "feat:") + " " + summary)[:180]
    if not prefix:
        return old_title
    # No AI result: never overwrite a real title with description text.
    tail = re.sub(r"^(?:bug|feat|new-app|new-patch|question)\s*:\s*", "", old_title, flags=re.I).strip()
    if tail:
        return old_title
    app = app_name(issue.get("body") or "")
    return (prefix + (" " + app if app else "")).strip()[:180]


def set_labels(issue, add=(), remove=()):
    current = [item.get("name", "") for item in issue.get("labels", [])]
    updated = list(dict.fromkeys([name for name in current if name not in remove] + list(add)))
    if current != updated:
        api("/issues/" + str(issue["number"]), "PATCH", {"labels": updated})
        issue["labels"] = [{"name": name} for name in updated]


def post_comment(issue_number, text):
    return api("/issues/" + str(issue_number) + "/comments", "POST", {"body": text})


def duplicate_candidates(issue):
    body = issue.get("body") or ""
    package = package_name(body)
    patch = patch_name(body)
    issues = api("/issues?state=all&per_page=100&sort=updated&direction=desc")
    matches = []
    for candidate in issues:
        if candidate.get("number") == issue.get("number") or "pull_request" in candidate:
            continue
        if package and patch and package_name(candidate.get("body") or "") == package and patch_name(candidate.get("body") or "") == patch:
            matches.append(candidate)
        if len(matches) == 3:
            break
    if matches or not AI_MODEL:
        return matches
    app = app_name(body).lower()
    app_word = app.split()[0] if app.split() else ""
    pool = [c for c in issues
            if c.get("number") != issue.get("number") and "pull_request" not in c
            and (not app_word or app_word in (c.get("title") or "").lower()
                 or app_word in (c.get("body") or "").lower())][:15]
    if not pool:
        return []
    listing = "\n".join(
        "#" + str(c["number"]) + " " + (c.get("title") or "") + " | "
        + clean_context(c.get("body") or "")[:300].replace("\n", " ")
        for c in pool)
    verdict = call_ai(
        "New GitHub issue:\n" + (issue.get("title") or "") + "\n"
        + clean_context(body)[:1500]
        + "\n\nExisting issues:\n" + listing
        + "\n\nReply with only the numbers of existing issues that are "
        "duplicates of the new one: same app AND the same specific "
        "symptom or same specific request. A different bug or different "
        "request for the same app is not a duplicate. When unsure, NONE. "
        "request. Same app alone is not a duplicate. Comma-separated, or "
        "NONE.",
        [],
    )
    if not verdict or verdict.strip().upper().startswith("NONE"):
        return []
    numbers = {int(n) for n in re.findall(r"\d+", verdict)}
    confirmed = []
    for candidate in [c for c in pool if c["number"] in numbers][:3]:
        check = call_ai(
            "Issue A:\n" + (issue.get("title") or "") + "\n"
            + clean_context(body)[:1000]
            + "\n\nIssue B:\n" + (candidate.get("title") or "") + "\n"
            + clean_context(candidate.get("body") or "")[:1000]
            + "\n\nAre A and B the same specific problem or same specific "
            "request for the same app? Different bugs or different requests "
            "for the same app are not duplicates. Reply with only YES or NO.",
            [],
        )
        if check and check.strip().upper().startswith("YES"):
            confirmed.append(candidate)
    return confirmed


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


def apply_ai_labels(issue, kind):
    """Labels from the AI classification; category label as fallback."""
    category = {
        "bug": "bug", "feature": "new-patch", "new-app": "new-app",
        "new-patch": "new-patch", "question": "question",
        "app-update": "app-update",
    }.get(issue.get("_ai_kind") or kind)
    labels = list(issue.get("_ai_labels") or [])
    if category and category not in labels:
        labels.append(category)
    if kind in {"bug", "question"} and kind not in labels:
        labels.append(kind)
    if labels:
        conflicts = [x for x in ("bug", "new-app", "new-patch", "question", "app-update")
                     if x not in labels]
        set_labels(issue, labels, ["enhancement"] + conflicts)


def handle_issue(issue, rename=False, triage=False):
    kind = issue_kind(issue)
    if rename:
        title = format_title(issue, kind)
        if title and title != issue.get("title"):
            api("/issues/" + str(issue["number"]), "PATCH", {"title": title})
            issue["title"] = title
    apply_ai_labels(issue, kind)
    if triage and kind not in {"other"}:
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


def reconcile_existing(rename=False):
    for issue in api("/issues?state=open&per_page=100"):
        if "pull_request" not in issue:
            handle_issue(issue, rename=rename, triage=rename)


def remove_legacy_labels():
    try:
        api("/labels/enhancement", "DELETE")
    except urllib.error.HTTPError as error:
        if error.code != 404:
            raise


def main():
    if not REPO or not TOKEN:
        raise RuntimeError("GITHUB_REPOSITORY and GITHUB_TOKEN are required")
    ensure_labels()
    event = {}
    if EVENT_PATH and os.path.isfile(EVENT_PATH) and os.path.getsize(EVENT_PATH):
        with open(EVENT_PATH, encoding="utf-8") as stream:
            event = json.load(stream)

    if EVENT_NAME in {"schedule", "workflow_dispatch", "push"}:
        reconcile_existing(rename=EVENT_NAME == "workflow_dispatch")
        confirm_duplicate_reactions()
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
            handle_issue(issue, rename=event.get("action") == "opened", triage=event.get("action") == "opened")
    elif EVENT_NAME == "issue_comment":
        issue = event.get("issue") or {}
        comment = event.get("comment") or {}
        if "pull_request" not in issue and comment.get("user", {}).get("login") == issue.get("user", {}).get("login"):
            confirm_duplicate(issue, comment)


if __name__ == "__main__":
    main()
