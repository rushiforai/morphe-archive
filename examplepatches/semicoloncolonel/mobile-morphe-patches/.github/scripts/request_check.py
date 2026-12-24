#!/usr/bin/env python3
"""Cross-references the Morphe community requests feed with the supported apps.

The Morphe patch site publishes an RSS feed of community requests at
https://morphe-patches.software/requests.xml. Each run fetches the feed,
keeps the open "App request" and "Patch request" items whose package this
repository already patches, and records them in one tracking issue titled
"Community requests for supported apps".

The feed holds only the fifty most recent items and turns over in about half
a day, so a single snapshot is not enough: the issue is the state. Every
request is keyed by its permanent feed guid, so a request that persists across
runs is never added twice and never notified twice. When the site marks a
request fulfilled (its guid gains a "-done" twin in the feed), the matching
row moves to the resolved section instead of being deleted.

A request that has been tried and cannot be done is marked by hand: set its
record's "not_doable" field in the issue's state block to the reason. The row
then moves to the not doable section, keeps its place across runs, and is
never announced again.

    python3 .github/scripts/request_check.py --repo . --issues

Without --issues the script prints the matches it found and makes no change,
which is useful for a manual run or a dry run in the workflow.
"""

import argparse
import json
import re
import subprocess
import sys
import time
import urllib.error
import urllib.request
from datetime import datetime, timezone
from email.utils import parsedate_to_datetime
from pathlib import Path
from urllib.parse import parse_qs, urlparse
from xml.etree import ElementTree

FEED_URL = "https://morphe-patches.software/requests.xml"
ISSUE_TITLE = "Community requests for supported apps"
ISSUE_LABEL = "type: request"

# The visible table is rendered fresh every run from this block, which is the
# authoritative machine state. A JSON blob in an HTML comment survives a
# round-trip through the GitHub issue body without the fragile Markdown parsing
# a rendered table would need.
STATE_START = "<!-- request-check-state"
STATE_END = "request-check-state -->"

# Title prefixes the feed uses. Only the first two are open requests worth
# acting on; "Has patches now" and "Updated" are the site announcing that a
# request was fulfilled, usually by another patch author.
OPEN_TYPES = {"App request": "app", "Patch request": "patch"}


def fetch_feed(url=FEED_URL, attempts=3):
    """The feed's raw XML bytes, or None when the site cannot be reached."""
    last = None
    for attempt in range(1, attempts + 1):
        try:
            request = urllib.request.Request(url, headers={"User-Agent": "morphe-request-check"})
            with urllib.request.urlopen(request, timeout=60) as response:
                return response.read()
        except (urllib.error.URLError, TimeoutError, OSError) as error:
            last = error
            if attempt < attempts:
                time.sleep(5 * attempt)
    print(f"Could not fetch {url}: {last}", file=sys.stderr)
    return None


def package_of(item):
    """The package name of a feed item, from its link, then its description."""
    link = item.findtext("link") or ""
    app = parse_qs(urlparse(link).query).get("app")
    if app and app[0]:
        return app[0].strip()
    # The description starts with the package name, for example
    # "com.dramawave.app · 3 votes".
    first = (item.findtext("description") or "").split()
    return first[0] if first else ""


def votes_of(item):
    """The vote count in an item's description, or 0 when it has none."""
    match = re.search(r"(\d+)\s+votes?\b", item.findtext("description") or "")
    return int(match.group(1)) if match else 0


def parse_feed(raw):
    """(open_matchable, done_guids) from the feed's XML bytes.

    open_matchable is a list of request dicts for the open "App request" and
    "Patch request" items. done_guids is the set of guids the feed marks
    fulfilled, which always end in "-done".
    """
    # The feed is untrusted external data. Every XML entity-expansion and
    # external-entity attack needs a document type declaration, so a feed that
    # carries one is rejected before it reaches the parser. A real RSS feed has
    # none. This keeps the script on the standard library, which the scripts
    # here are limited to, with no defusedxml dependency.
    head = raw[:4096].lstrip()
    if b"<!DOCTYPE" in head.upper() or b"<!ENTITY" in raw.upper():
        raise ElementTree.ParseError("feed carries a document type declaration")
    channel = ElementTree.fromstring(raw).find("channel")
    items = channel.findall("item") if channel is not None else []
    open_matchable, done_guids = [], set()
    for item in items:
        guid_el = item.find("guid")
        guid = guid_el.text if guid_el is not None else None
        if not guid:
            continue
        if guid.endswith("-done"):
            done_guids.add(guid)
            continue
        title = item.findtext("title") or ""
        prefix = title.split(":", 1)[0]
        kind = OPEN_TYPES.get(prefix)
        if not kind:
            continue
        open_matchable.append({
            "guid": guid,
            "kind": kind,
            "title": title,
            "package": package_of(item),
            "votes": votes_of(item),
            "link": item.findtext("link") or "",
        })
    return open_matchable, done_guids, len(items)


def supported_apps(repo):
    """{package: app name} from the patches' Constants.kt files.

    The package name is the reliable key: an app's display name varies, but
    its package name is what both the patches and the feed identify it by.
    This is the same source the update checker reads in app_updates.py.
    """
    names = {}
    pattern = re.compile(r'name\s*=\s*"([^"]+)"\s*,\s*packageName\s*=\s*("[^"]+"|[A-Z_]+)', re.S)
    for path in sorted(Path(repo, "patches/src/main/kotlin").rglob("Constants.kt")):
        text = path.read_text()
        for name, package in pattern.findall(text):
            if not package.startswith('"'):
                # packageName = PACKAGE_NAME, a constant in the same file.
                constant = re.search(rf'{package}\s*=\s*"([^"]+)"', text)
                if not constant:
                    continue
                package = constant.group(1)
            names.setdefault(package.strip('"'), name)
    return names


def done_twin(guid):
    """The fulfilled-request guid that corresponds to an open request's guid."""
    return guid + "-done"


def merge(state, open_matches, done_guids, now):
    """Fold this run's feed matches into the saved records. Returns (records, new).

    records is the full, de-duplicated list keyed by guid. new is the subset
    added on this run, which is what the run reports and comments about.
    """
    by_guid = {record["guid"]: record for record in state}
    current = {match["guid"]: match for match in open_matches}
    new = []

    for guid, match in current.items():
        record = by_guid.get(guid)
        if record is None:
            record = {**match, "first_seen": now, "resolved": False, "resolved_at": None,
                      "notified": False}
            by_guid[guid] = record
            new.append(record)
        elif not record["resolved"]:
            # Keep the vote count and title current while the request is open.
            record["votes"] = match["votes"]
            record["title"] = match["title"]

    # A request is resolved once the feed carries its "-done" twin.
    for guid, record in by_guid.items():
        if not record["resolved"] and done_twin(guid) in done_guids:
            record["resolved"] = True
            record["resolved_at"] = now

    records = sorted(by_guid.values(), key=lambda r: (section_of(r), -r["votes"], r["guid"]))
    return records, new


def section_of(record):
    """0 for an open request, 1 for one marked not doable, 2 for a resolved one."""
    if record["resolved"]:
        return 2
    if record.get("not_doable"):
        return 1
    return 0


def render_body(records, now):
    """The issue body Markdown for the current records."""
    kind_label = {"app": "App request", "patch": "Patch request"}
    open_rows, not_doable_rows, done_rows = [], [], []
    for record in records:
        app = f"[{record['package']}]({record['link']})" if record["link"] else record["package"]
        wanted = record["title"].split(":", 1)[1].strip() if ":" in record["title"] else record["title"]
        row = (f"| {app} | {kind_label[record['kind']]} | {wanted} | {record['votes']} |"
               f" <!-- {record['guid']} -->")
        section = section_of(record)
        if section == 1:
            reason = str(record["not_doable"]) if record["not_doable"] is not True else ""
            not_doable_rows.append(row.replace(" |" + f" <!-- {record['guid']} -->",
                                               f" | {reason} | <!-- {record['guid']} -->"))
        else:
            (done_rows if section == 2 else open_rows).append(row)

    lines = [
        f"# {ISSUE_TITLE}",
        "",
        "This issue is kept up to date by the community request check. It lists the",
        "open requests on the Morphe patch site for apps this repository already",
        "patches. A new row means someone has asked for an app or a patch that fits",
        "an app we support, so it is a candidate worth a look. The check never",
        "reopens or duplicates a row, and it moves a request to the resolved section",
        "once the site marks it fulfilled. A request that cannot be done is marked",
        "by hand and moves to the not doable section.",
        "",
        "## Open requests",
        "",
    ]
    if open_rows:
        lines += ["| App | Request | What was asked for | Votes |", "|-----|---------|--------------------|-------|", *open_rows]
    else:
        lines.append("None right now.")
    if not_doable_rows:
        lines += [
            "",
            "## Not doable",
            "",
            "These were tried and cannot be done with a patch.",
            "",
            "| App | Request | What was asked for | Votes | Why |",
            "|-----|---------|--------------------|-------|-----|",
            *not_doable_rows,
        ]
    if done_rows:
        lines += [
            "",
            "## Resolved",
            "",
            "The site has marked these fulfilled since they were added.",
            "",
            "| App | Request | What was asked for | Votes |",
            "|-----|---------|--------------------|-------|",
            *done_rows,
        ]
    lines += [
        "",
        f"_Last checked {now}._",
        "",
        STATE_START,
        json.dumps(records, separators=(",", ":")),
        STATE_END,
    ]
    return "\n".join(lines)


def read_state(body):
    """The saved records parsed from an issue body, or [] when there are none."""
    if not body or STATE_START not in body:
        return []
    start = body.index(STATE_START) + len(STATE_START)
    end = body.index(STATE_END, start)
    try:
        return json.loads(body[start:end].strip())
    except json.JSONDecodeError:
        return []


def gh(*args, stdin=None):
    result = subprocess.run(["gh", *args], input=stdin, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(f"gh {' '.join(args)} failed: {result.stderr.strip()}")
    return result.stdout.strip()


def find_issue():
    """The open tracking issue's {number, body}, or None when none exists."""
    raw = gh("issue", "list", "--label", ISSUE_LABEL, "--state", "open", "--limit", "200",
             "--json", "number,title,body") or "[]"
    for issue in json.loads(raw):
        if issue["title"] == ISSUE_TITLE:
            return issue
    return None


def comment_for(new):
    kind_label = {"app": "App request", "patch": "Patch request"}
    lines = ["New community requests for apps we support:", ""]
    for record in sorted(new, key=lambda r: -r["votes"]):
        wanted = record["title"].split(":", 1)[1].strip() if ":" in record["title"] else record["title"]
        lines.append(f"- **{record['package']}** ({kind_label[record['kind']]}, {record['votes']} votes): {wanted}")
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", default=".", help="repository root (default: .)")
    parser.add_argument("--issues", action="store_true", help="create, update, and comment on the GitHub issue")
    parser.add_argument("--feed", default=FEED_URL, help="feed URL (default: the live feed)")
    parser.add_argument("--feed-file", help="read the feed from a file instead of the network")
    args = parser.parse_args()

    if args.feed_file:
        raw = Path(args.feed_file).read_bytes()
    else:
        raw = fetch_feed(args.feed)
    if raw is None:
        # A feed outage is not a failure of this repository. Skip the run and
        # leave the issue untouched rather than emailing a red run for a blip.
        print("Feed unreachable; skipping this run.")
        return 0

    try:
        open_matchable, done_guids, total = parse_feed(raw)
    except ElementTree.ParseError as error:
        print(f"Feed did not parse as XML; skipping this run: {error}", file=sys.stderr)
        return 0

    # Guard against a silent schema change. If almost no item yields a package,
    # the feed's shape has changed; do not act on what we cannot read.
    with_package = sum(1 for match in open_matchable if match["package"])
    if total and open_matchable and with_package < len(open_matchable) / 2:
        print("Feed schema looks different (few packages parsed); skipping this run.", file=sys.stderr)
        return 0

    names = supported_apps(args.repo)
    matches = [match for match in open_matchable if match["package"] in names]
    for match in matches:
        match["name"] = names[match["package"]]
    print(f"Feed: {total} items, {len(open_matchable)} open requests, {len(matches)} for apps we support.")
    for match in matches:
        print(f"  [{match['kind']}] {match['package']} ({match['name']}, {match['votes']} votes): {match['title']}")

    if not args.issues:
        return 0

    issue = find_issue()
    state = read_state(issue["body"] if issue else "")
    now = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    records, new = merge(state, matches, done_guids, now)

    if not records:
        print("No matches to track and no existing issue; nothing to do.")
        return 0

    # The notification is the comment, and it is only recorded as sent once it
    # has been sent. A row stays unnotified until its comment succeeds, so a
    # transient API failure means the alert is retried on the next run rather
    # than lost. This can repeat a comment if the process dies between the
    # comment and the body save, but a repeated alert is better than a dropped
    # one.
    to_notify = [r for r in records if section_of(r) == 0 and not r.get("notified")]

    if issue:
        number = issue["number"]
        saved = issue["body"]
    else:
        # Create first, so there is an issue to comment on. New rows are not yet
        # marked notified, so a failed comment below leaves them to retry.
        url = gh("issue", "create", "--title", ISSUE_TITLE, "--label", ISSUE_LABEL,
                 "--body-file", "-", stdin=render_body(records, now))
        number = url.rstrip("/").rsplit("/", 1)[-1]
        saved = render_body(records, now)
        print(f"Created issue {url}.")

    if to_notify:
        try:
            gh("issue", "comment", str(number), "--body-file", "-", stdin=comment_for(to_notify))
            for record in to_notify:
                record["notified"] = True
            print(f"Commented about {len(to_notify)} match(es).")
        except RuntimeError as error:
            print(f"Comment failed; will retry next run: {error}", file=sys.stderr)

    body = render_body(records, now)
    if body != saved:
        gh("issue", "edit", str(number), "--body-file", "-", stdin=body)
        print(f"Updated issue #{number}.")
    else:
        print(f"Issue #{number} already current.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
