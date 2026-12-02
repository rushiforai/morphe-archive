"""Writes the dev -> main pull request description from the commits that main lacks.

Usage: python3 pr_body.py <base> <head>  (prints Markdown)
Commit subjects follow Conventional Commits; commit bodies are kept as the explanation.
"""
import re
import subprocess
import sys

base, head = sys.argv[1], sys.argv[2]
SEP, END = "\x1f", "\x1e"
log = subprocess.run(
    ["git", "log", "--no-merges", "--reverse", f"--format=%h{SEP}%s{SEP}%b{END}", f"{base}..{head}"],
    check=True, capture_output=True, text=True,
).stdout

SECTIONS = [
    ("feat", "✨ New"),
    ("fix", "🐛 Fixes"),
    ("perf", "⚡ Performance"),
    ("docs", "📝 Documentation"),
    ("other", "🧹 Maintenance"),
]
groups = {key: [] for key, _ in SECTIONS}


def patch_id(diff_args):
    """Stable patch id of a diff, or None for an empty diff."""
    diff = subprocess.run(["git", "diff", *diff_args], check=True, capture_output=True).stdout
    out = subprocess.run(["git", "patch-id", "--stable"], input=diff, check=True, capture_output=True).stdout
    return out.split()[0].decode() if out.strip() else None


def cancelled_commits(shas):
    """Commits undone by a later commit in the range (e.g. a patch added, then removed): both are left out."""
    forward = {sha: patch_id([f"{sha}^", sha]) for sha in shas}
    backward = {sha: patch_id([sha, f"{sha}^"]) for sha in shas}
    cancelled = set()
    for i, earlier in enumerate(shas):
        for later in shas[i + 1:]:
            if later not in cancelled and forward[earlier] and forward[earlier] == backward[later]:
                cancelled |= {earlier, later}
                break
    return cancelled


entries = [(entry.strip("\n").split(SEP) + ["", ""])[:3] for entry in filter(str.strip, log.split(END))]
cancelled = cancelled_commits([sha for sha, _, _ in entries])

for sha, subject, body in entries:
    if subject.startswith("chore: Release") or sha in cancelled:
        continue
    m = re.match(r"(\w+)(\([^)]*\))?(!)?: (.*)", subject)
    kind, text = (m.group(1), m.group(4)) if m else ("other", subject)
    if m and (m.group(2) or "").startswith("(deps"):
        body = ""  # Dependabot bodies are release-note boilerplate.
    body = "\n".join(
        line for line in body.strip().splitlines()
        if not re.match(r"(Co-Authored-By|Signed-off-by):", line, re.I)
    ).strip()
    groups[kind if kind in groups else "other"].append((sha, text, body))

out = ["Merging this pull request publishes a new stable release with the changes below.", ""]
for key, title in SECTIONS:
    if not groups[key]:
        continue
    out += [f"### {title}", ""]
    for sha, text, body in groups[key]:
        out.append(f"- **{text}** ({sha})")
        if body:
            out += [f"  > {line}" if line else "  >" for line in body.splitlines()]
    out.append("")
print("\n".join(out).rstrip())
