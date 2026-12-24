"""Build step: turn CHANGELOG.md's "# Unreleased" section into this version's heading and write its text to
release-notes.md for the GitHub release. Morphe Manager reads CHANGELOG.md from main as the changelog.
Usage: release_notes.py VERSION PREVIOUS_TAG REPO"""
import datetime, re, sys

version, prev, repo = sys.argv[1], sys.argv[2], sys.argv[3]
path = "CHANGELOG.md"
text = open(path, encoding="utf-8").read()
lines = text.split("\n")
start = next((i for i, l in enumerate(lines) if l.strip().lower() == "# unreleased"), None)
heading = re.compile(r"^#{1,3}\s+(?:\[[^]]+\]\([^)]*\)|\S+)\s+\(\d{4}-\d{2}-\d{2}\)")
body = []
if start is not None:
    end = next((j for j in range(start + 1, len(lines)) if heading.match(lines[j])), len(lines))
    body = lines[start + 1:end]
    if any(l.strip() for l in body):
        date = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%d")
        title = (f"# [{version}](https://github.com/{repo}/compare/{prev}...v{version}) ({date})" if prev
                 else f"# {version} ({date})")
        lines[start + 1:start + 1] = ["", title]
        open(path, "w", encoding="utf-8").write("\n".join(lines))
    else:
        body = []
notes = "\n".join(body).strip() or "No patch changes in this build."
open("release-notes.md", "w", encoding="utf-8").write(notes + "\n")
print(notes)
