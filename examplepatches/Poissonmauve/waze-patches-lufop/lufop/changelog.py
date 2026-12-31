"""Writes a release into CHANGELOG.md, in the form Morphe Manager shows, and prints its text for the release page.

Arguments: this repo, the folder of the channel (its CHANGELOG.md and its previous patches-bundle.json), the new
version, its page, Forsigh's version. What we changed comes from the lines "feat: ..." and "fix: ..." of our commits
since the previous release; the countries of exceptions.txt and Forsigh's own changes are worked out.
"""
import datetime, json, pathlib, re, subprocess, sys

FORSIGH = "https://github.com/Forsigh/waze-patches"


def git(repo, *args):
    return subprocess.run(["git", "-C", repo, *args], capture_output=True, text=True).stdout


def countries(text):
    return " ".join(sorted(set(re.findall(r"[A-Z]+", re.sub(r"#.*", "", text).upper())))) or "no country"


def entry(version, page, day, forsigh, before, messages, paused, paused_before):
    parts = [f"# [{version}]({page}) ({day})"]
    for title, tag in (("Features", "feat"), ("Bug Fixes", "fix")):
        lines = [m.group(1).strip() for m in re.finditer(rf"^\s*{tag}(?:\([^)]*\))?: (.+)$", messages, re.M)]
        if lines:
            parts.append(f"### {title}\n\n" + "\n".join("* " + line for line in dict.fromkeys(lines)))
    other = []
    if paused != paused_before:
        other.append(f"* Blitzer.de is paused by default in: {paused}")
    if forsigh != before:
        other.append(f"* Forsigh {forsigh}" + (f" (was {before})" if before else "") + f": [its changes]({FORSIGH}/blob/dev/CHANGELOG.md)")
    if other or len(parts) == 1:
        parts.append("### Other\n\n" + "\n".join(other or [f"* Rebuilt on Forsigh {forsigh}"]))
    return "\n\n".join(parts)


if __name__ == "__main__":
    repo, folder, version, page, forsigh = sys.argv[1:]
    folder = pathlib.Path(folder)
    old = json.loads((folder / "patches-bundle.json").read_text()) if (folder / "patches-bundle.json").exists() else {}
    since = old.get("commit", "")
    messages = git(repo, "log", "--reverse", "--format=%B", (since + "..HEAD") if since else "HEAD~1..HEAD")
    text = entry(version, page, datetime.date.today().isoformat(), forsigh, old.get("forsigh", ""), messages,
                 countries(git(repo, "show", "HEAD:lufop/exceptions.txt")),
                 countries(git(repo, "show", (since or "HEAD") + ":lufop/exceptions.txt")))
    file = folder / "CHANGELOG.md"
    past = re.split(r"^(?=# )", file.read_text(encoding="utf-8") if file.exists() else "", flags=re.M)
    file.write_text("\n\n".join([text] + [p.strip() for p in past if p.strip()][:49]) + "\n", encoding="utf-8")
    print(text.split("\n\n", 1)[1])
