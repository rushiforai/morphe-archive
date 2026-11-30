#!/usr/bin/env python3
"""Checks the labels and reply Claude proposed for an issue, then applies them.

    python apply_triage.py --check triage/result.json   # clean the file in place, no GitHub access
    python apply_triage.py triage/result.json           # clean it again and apply it to the issue

The proposal is untrusted: the issue it was written from may have tried to steer Claude. This script, not
Claude, decides what reaches GitHub:
- the issue number comes from the ISSUE environment variable, never from the proposal;
- only the labels this workflow manages are added or removed (`app: <name>` for apps in Constants.kt,
  `Bug report`, `Feature request`, `unsupported version`, `needs info`); other labels are never touched;
- `--check` runs before the proposal is uploaded as an artifact (artifacts of a public repository can be
  downloaded by anyone), so a dropped label or reply never leaves the job that wrote it;
- a reply is posted only when REPLY is true, the issue is an open bug report and has no earlier AI reply,
  and only when it passes every check below. A reply that fails a check is dropped, not cleaned up.

Needs the `gh` CLI with GH_TOKEN set.
"""
import json
import os
import re
import subprocess
import sys
from pathlib import Path
from urllib.parse import urlparse

sys.path.insert(0, str(Path(__file__).resolve().parent))
from check_app_versions import supported_apps  # noqa: E402

APP_PREFIX = "app: "
BUG = "Bug report"
FEATURE = "Feature request"
UNSUPPORTED = "unsupported version"
NEEDS_INFO = "needs info"
MARKER = "<!-- issue-triage:ai-reply -->"

STYLE = {
    BUG: ("D73A4A", "Something does not work"),
    FEATURE: ("A2EEEF", "New feature or request"),
    UNSUPPORTED: ("FBCA04", "The reported app version is not one the patches target"),
    NEEDS_INFO: ("D4C5F9", "The report is missing details needed to look into it"),
}
# Labels the script may remove again; the type labels are only ever added.
REMOVABLE = {UNSUPPORTED, NEEDS_INFO}

MAX_REPLY = 2500
ALLOWED_HOSTS = ("github.com", "apkmirror.com")
SECRET_PATTERNS = re.compile(
    r"sk-ant-|gh[opsu]_[A-Za-z0-9]{20,}|github_pat_|-----BEGIN|AKIA[0-9A-Z]{16}|eyJ[A-Za-z0-9_-]{20,}\.")
URL = re.compile(r"(?:https?://|www\.)[^\s)\]>\"']+|\]\(([^)]+)\)", re.I)

FOOTER = ("\n\n---\n<sub>🤖 Automatic first reply written by AI, it may be wrong. A maintainer will take a look. "
          "/ Automatyczna odpowiedź AI, może zawierać błędy. Opiekun projektu też się tym zajmie.</sub>\n" + MARKER)


def gh(*args, check=True):
    return subprocess.run(["gh", *args], check=check, capture_output=True, text=True, encoding="utf-8").stdout


def host_allowed(url):
    if not re.match(r"https?://", url, re.I):
        url = "https://" + url
    host = (urlparse(url).hostname or "").lower()
    return any(host == h or host.endswith("." + h) for h in ALLOWED_HOSTS)


def reply_problems(text):
    """Returns why the reply must not be posted; empty when it is fine."""
    problems = []
    if len(text) > MAX_REPLY:
        problems.append(f"longer than {MAX_REPLY} characters")
    if SECRET_PATTERNS.search(text):
        problems.append("looks like it contains a secret")
    if re.search(r"!\[|<img|<script|<iframe|<a\s", text, re.I):
        problems.append("contains an image or raw HTML")
    if re.search(r"(?<![\w`])@[A-Za-z0-9-]+", text):
        problems.append("mentions a user")
    if MARKER in text or "<!--" in text:
        problems.append("contains an HTML comment")
    # Long unbroken runs of letters and digits outside links: an encoded (base64, hex) secret.
    if re.search(r"[A-Za-z0-9+/=_-]{40,}", URL.sub(" ", text)):
        problems.append("contains a long encoded-looking string")
    for match in URL.finditer(text):
        url = match.group(1) or match.group(0)
        if url.startswith("#"):
            continue
        if not host_allowed(url):
            problems.append(f"links outside the allow-list: {url}")
    return problems


def clean(path):
    """Reads a proposal and returns (labels, reply) with everything that fails a check removed."""
    try:
        proposal = json.loads(Path(path).read_text(encoding="utf-8"))
        labels = proposal.get("labels") or []
        reply = proposal.get("reply")
        if not isinstance(labels, list) or not all(isinstance(l, str) for l in labels):
            raise ValueError("labels is not a list of strings")
        if reply is not None and not isinstance(reply, str):
            raise ValueError("reply is not a string")
    except (OSError, ValueError, AttributeError) as error:
        print(f"Unusable proposal ({error}); nothing will be applied.")
        return [], None

    app_labels = {APP_PREFIX + name for name, _ in supported_apps().values()}
    proposed = {l.strip() for l in labels}
    allowed = app_labels | set(STYLE)
    if proposed - allowed:
        # Names only: they were checked against nothing yet, so keep the log short and plain.
        print(f"Ignoring {len(proposed - allowed)} label(s) this workflow does not manage.")

    reply = (reply or "").strip() or None
    if reply:
        problems = reply_problems(reply)
        if problems:
            print("Reply dropped: " + "; ".join(sorted({p.split(":")[0] for p in problems})))
            reply = None
    return sorted(proposed & allowed), reply


def apply(labels, reply):
    number = int(os.environ["ISSUE"])
    allow_reply = os.environ.get("REPLY") == "true"
    app_labels = {APP_PREFIX + name for name, _ in supported_apps().values()}
    wanted = set(labels)

    issue = json.loads(gh("issue", "view", str(number), "--json", "state,labels,comments"))
    current = {l["name"] for l in issue["labels"]}
    add = wanted - current
    remove = {l for l in current if (l in app_labels or l in REMOVABLE) and l not in wanted}

    print(f"#{number}: add={sorted(add)} remove={sorted(remove)}")
    for name in add:
        color, description = STYLE.get(name, ("1D76DB", "Issue about " + name[len(APP_PREFIX):]))
        gh("label", "create", name, "--color", color, "--description", description, check=False)
    if add or remove:
        args = ["issue", "edit", str(number)]
        for name in sorted(add):
            args += ["--add-label", name]
        for name in sorted(remove):
            args += ["--remove-label", name]
        gh(*args)

    if not reply:
        return
    if not allow_reply:
        print("Replies are off for this run; not posting.")
        return
    if issue["state"] != "OPEN" or BUG not in current | add:
        print("Not an open bug report; not posting.")
        return
    if any(MARKER in (c.get("body") or "") for c in issue["comments"]):
        print("An AI reply is already there; not posting.")
        return
    gh("issue", "comment", str(number), "--body", reply + FOOTER)
    print("Reply posted.")


def main():
    args = sys.argv[1:]
    check_only = args[:1] == ["--check"]
    if check_only:
        args = args[1:]
    if len(args) != 1:
        sys.exit(__doc__)
    labels, reply = clean(args[0])
    if check_only:
        Path(args[0]).write_text(json.dumps({"labels": labels, "reply": reply}, ensure_ascii=False), encoding="utf-8")
        print(f"Checked: {len(labels)} label(s), reply {'kept' if reply else 'none'}.")
    else:
        apply(labels, reply)


if __name__ == "__main__":
    main()
