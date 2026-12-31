"""One issue per problem, for the workflows: opened or updated while it lasts, closed when it is over.

Arguments: its title, "true" when all is well, the file with its text.
"""
import json, os, pathlib, subprocess, sys

REPO = "repos/" + os.environ["GITHUB_REPOSITORY"]


def api(*args):
    return json.loads(subprocess.run(["gh", "api", *args], check=True, capture_output=True, text=True).stdout)


title, well, body = sys.argv[1], sys.argv[2] == "true", pathlib.Path(sys.argv[3]).read_text(encoding="utf-8")
found = [i["number"] for i in api(f"{REPO}/issues?state=open&per_page=100") if i["title"] == title]
if well:
    for n in found:
        api(f"{REPO}/issues/{n}/comments", "-f", "body=Réparé. / Fixed.")
        api("-X", "PATCH", f"{REPO}/issues/{n}", "-f", "state=closed")
elif found:
    api("-X", "PATCH", f"{REPO}/issues/{found[0]}", "-f", "body=" + body)
else:
    api(f"{REPO}/issues", "-f", "title=" + title, "-f", "body=" + body)
print(title + ": " + ("fine" if well else "reported"))
