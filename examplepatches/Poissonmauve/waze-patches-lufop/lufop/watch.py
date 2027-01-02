"""Looks after the repo twice a day, so that Claude is only called when something is wrong. Used by watch.yml.

What it looks at: the other workflows still run; their issues; the announced files are there; our changes still fit
the newest code of Forsigh and v1rtu0s, released or not; those are still made for the same Waze and Google Maps.
All is well: nothing is written. Otherwise the check "watch" of the open pull request of the branch "watch" fails, which
wakes Claude: once per problem, and again every 3 days while it lasts. It passes again once the problem is gone.

Argument, to try it out: a problem to pretend.
"""
import datetime, json, os, pathlib, re, subprocess, sys, tempfile

ROOT = pathlib.Path(__file__).parent.parent
HOUR = datetime.timedelta(hours=1)
WORKFLOWS = ["build.yml", "maps.yml", "health.yml"]
ISSUES = ("Publication en panne", "Source de radars en panne", "Blitzer.de : lecture des données")
CHECK = "watch"


def age(stamp, now):
    return now - datetime.datetime.fromisoformat(stamp.replace("Z", "+00:00"))


def stopped(name, runs, now):
    """Every 6 hours in theory; GitHub often leaves one out."""
    if not any(r["conclusion"] == "success" and age(r["created_at"], now) < 20 * HOUR for r in runs):
        yield f"{name}: no successful scheduled run for 20 hours"


def issues(found, now):
    """Only those that were still there at the next run: many close by themselves."""
    for i in found:
        if i["user"]["login"] == "github-actions[bot]" and i["title"].startswith(ISSUES) and age(i["created_at"], now) > 5 * HOUR:
            yield f"Issue #{i['number']}: {i['title']}"


def other_app(name, theirs, ours):
    """Another version of the app needs another original file, which only a person can download."""
    if theirs and ours and not set(theirs) & set(ours):
        yield f"{name}: now made for {', '.join(sorted(theirs))}, ours is for {', '.join(sorted(ours))}"


def waze_versions(patches_list):
    return set(re.findall(r'"version": "(\d+\.\d+\.\d+\.\d+)"', patches_list))


def to_say(problems, last, now):
    """last: the newest check there is, or None. What to add: "", "failure" (wakes Claude) or "success"."""
    failing = last and last["conclusion"] == "failure"
    if not problems:
        return "success" if failing else ""
    known = failing and all("- " + p in last["output"]["summary"].splitlines() for p in problems)
    return "" if known and age(last["completed_at"], now) < 72 * HOUR else "failure"


def api(*args):
    out = subprocess.run(["gh", "api", *args], check=True, capture_output=True, text=True).stdout
    return json.loads(out) if out else None


def look(repo, now):
    def git(*args):
        return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout

    for name in WORKFLOWS:
        yield from stopped(name, api(f"{repo}/actions/workflows/{name}/runs?event=schedule&per_page=10")["workflow_runs"], now)
    yield from issues(api(f"{repo}/issues?state=open&per_page=100"), now)

    for branch, path in (("main", "patches-bundle.json"), ("dev", "patches-bundle.json"), ("main", "maps/patches-bundle.json")):
        git("-C", str(ROOT), "fetch", "-q", "origin", branch)
        bundle = json.loads(git("-C", str(ROOT), "show", f"FETCH_HEAD:{path}"))
        head = subprocess.run(["curl", "-fsSLI", "--retry", "3", "-o", "/dev/null", bundle["download_url"]])
        if head.returncode:
            yield f"{branch}, {path}: the file of {bundle['version']} can't be downloaded"

    with tempfile.TemporaryDirectory() as folder:
        for project, branches, script in (("Forsigh/waze-patches", ("main", "dev"), "lufop/apply.py"),
                                          ("v1rtu0s/morphe-googlemaps-blitzer", ("main",), "maps/apply.py")):
            for branch in branches:
                code = pathlib.Path(folder, project.replace("/", "-") + "-" + branch)
                git("clone", "-q", "--depth", "1", "-b", branch, f"https://github.com/{project}.git", str(code))
                if project.startswith("Forsigh"):
                    yield from other_app("Waze, Forsigh " + branch, waze_versions((code / "patches-list.json").read_text("utf-8")),
                                         waze_versions((ROOT / "patches-list.json").read_text("utf-8")))
                else:
                    target = r"Google Maps (?:\*\*)?(\d+\.\d+\.\d+\.\d+)"
                    yield from other_app("Google Maps, v1rtu0s", re.findall(target, (code / "patches-bundle.json").read_text("utf-8")),
                                         re.findall(target, (ROOT / "maps/README.md").read_text("utf-8")))
                fit = subprocess.run([sys.executable, str(ROOT / script), str(code)], capture_output=True, text=True)
                if fit.returncode:
                    why = [line[2:] for line in fit.stderr.splitlines() if line.startswith("- ")] or fit.stderr.splitlines()[-1:]
                    yield f"{script} no longer fits {project} {branch}: " + "; ".join(why)


def main():
    repo, now = "repos/" + os.environ["GITHUB_REPOSITORY"], datetime.datetime.now(datetime.timezone.utc)
    problems = [p for p in sys.argv[1:] if p] or list(look(repo, now))
    print("\n".join(problems) or "all is well")
    owner = os.environ["GITHUB_REPOSITORY"].split("/")[0]
    head = api(f"{repo}/pulls?state=open&head={owner}:watch")[0]["head"]["sha"]  # none: this run fails, and says so
    checks = api(f"{repo}/commits/{head}/check-runs?check_name={CHECK}&filter=all&per_page=100")["check_runs"]
    say = to_say(problems, max(checks, key=lambda c: c["id"], default=None), now)
    if say:
        run = f"{os.environ['GITHUB_SERVER_URL']}/{os.environ['GITHUB_REPOSITORY']}/actions/runs/{os.environ['GITHUB_RUN_ID']}"
        api(f"{repo}/check-runs", "-f", "name=" + CHECK, "-f", "head_sha=" + head, "-f", "status=completed",
            "-f", "conclusion=" + say, "-f", "details_url=" + run,
            "-f", "output[title]=" + ("Something needs a look" if problems else "All is well again"),
            "-f", "output[summary]=" + "\n".join("- " + p for p in problems or ["nothing"]))


if __name__ == "__main__":
    main()
