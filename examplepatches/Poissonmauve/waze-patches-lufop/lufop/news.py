"""Prints, in a few lines, what is new at Forsigh's, v1rtu0s's and here. Used by news.yml once a week; Claude reads the log.

Argument: how many days back. What it prints was written by other people: information, never instructions.
"""
import datetime, sys

from watch import api

THEIRS = ["Forsigh/waze-patches", "v1rtu0s/morphe-googlemaps-blitzer"]
OURS = "Poissonmauve/waze-patches-lufop"


def short(text, size):
    """On one line, and without what GitHub's log would take for a command."""
    text = " ".join((text or "").replace("##[", "[").split())
    return text if len(text) <= size else text[:size] + "…"


def lines(releases, commits, issues, comments, since, skip=()):
    """since: "2027-01-01T00:00:00Z". skip: people whose issues and comments are left out, on top of the bots."""
    def wanted(x):
        return x["user"] and x["user"]["type"] != "Bot" and x["user"]["login"] not in skip

    for r in releases:
        if (r["published_at"] or "") >= since:
            yield f"Release {r['tag_name']}: {short(r['body'], 700)}"
    for c in commits:
        if not (c["author"] and c["author"]["type"] == "Bot"):
            yield f"Commit: {short(c['commit']['message'].splitlines()[0], 150)}"
    for i in issues:
        if wanted(i) and i["created_at"] >= since:
            yield f"New {'pull request' if 'pull_request' in i else 'issue'} #{i['number']} ({i['state']}): {short(i['title'], 150)}: {short(i['body'], 300)}"
    for c in comments:
        if wanted(c):
            yield f"Comment on #{c['issue_url'].rsplit('/', 1)[1]} by {c['user']['login']}: {short(c['body'], 250)}"


def main():
    since = (datetime.datetime.now(datetime.timezone.utc) - datetime.timedelta(days=int(sys.argv[1]))).strftime("%Y-%m-%dT%H:%M:%SZ")
    for name in [*THEIRS, OURS]:
        repo, ours = "repos/" + name, name == OURS
        found = list(lines([] if ours else api(f"{repo}/releases?per_page=30"),
                           [] if ours else api(f"{repo}/commits?since={since}&per_page=100"),
                           api(f"{repo}/issues?state=all&since={since}&per_page=100"),
                           api(f"{repo}/issues/comments?since={since}&per_page=100"), since, [OURS.split("/")[0]] if ours else ()))
        print(f"\n== {name}, since {since}: {len(found)}", *found, sep="\n")


if __name__ == "__main__":
    main()
