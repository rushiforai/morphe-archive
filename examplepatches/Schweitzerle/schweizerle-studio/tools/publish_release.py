"""Publish the staged release to the public source repository that Morphe reads.

The private repository keeps the history. The public one only receives the checked source archive.
Without --publish everything stays on this computer.
"""
import json
import re
import shutil
import subprocess
import sys
import time
from pathlib import Path
from zipfile import ZipFile

ATTEMPTS = 3
RETRY_SECONDS = 15

root = Path(__file__).resolve().parents[1]
version = json.loads((root / "patches-list.json").read_text())["version"]
staged = root / "build/release" / version
metadata = json.loads((staged / "patches-bundle.json").read_text())
repo = re.fullmatch(r"https://github\.com/([\w.-]+/[\w.-]+)/releases/download/.+", metadata["download_url"])[1]
tag = f"v{version}"
public = root / "build/public"
publish = "--publish" in sys.argv[1:]
notes = re.search(rf"^## {re.escape(version)} \([\d-]+\)\n(.*?)(?=^## |\Z)", (root / "CHANGELOG.md").read_text(), re.MULTILINE | re.DOTALL)
if not notes:
    raise ValueError(f"No changelog entry for {version}")


def run(*command: str, cwd: Path = public) -> str:
    return subprocess.run(command, cwd=cwd, check=True, text=True, stdout=subprocess.PIPE).stdout.strip()


def create_release(*arguments: str) -> None:
    """Create the release. A network error is tried again, but only while GitHub holds nothing of it."""
    for attempt in range(ATTEMPTS):
        if subprocess.run(["gh", "release", "create", tag, *arguments, "--repo", repo], cwd=public, check=False).returncode == 0:
            return
        time.sleep(RETRY_SECONDS)
        if tag in run("gh", "api", f"repos/{repo}/releases", "--jq", ".[].tag_name").splitlines():
            raise RuntimeError(f"{tag} is only half there. Compare its files with {staged} before you go on")
    raise RuntimeError(f"No release after {ATTEMPTS} attempts. The tag {tag} is pushed, main is not")


subprocess.run(["sha256sum", "--check", "--quiet", "SHA256SUMS"], cwd=staged, check=True)
account = json.loads(run("gh", "api", "user", cwd=root))
if account["login"] != repo.split("/")[0]:
    raise ValueError(f"Signed in as {account['login']}, not as the owner of {repo}")
exists = subprocess.run(["gh", "repo", "view", repo, "--json", "visibility"], capture_output=True, check=False).returncode == 0

shutil.rmtree(public, ignore_errors=True)
if exists:
    run("gh", "repo", "clone", repo, str(public), cwd=root)
else:
    public.mkdir(parents=True)
    run("git", "init", "--quiet", "--initial-branch=main")
    run("git", "remote", "add", "origin", f"https://github.com/{repo}.git")
for path in public.iterdir():
    if path.name != ".git":
        shutil.rmtree(path) if path.is_dir() else path.unlink()
with ZipFile(staged / f"Schweizerle-Patches-{version}-source.zip") as archive:
    archive.extractall(public)
(public / "gradlew").chmod(0o755)
# GitHub's private address, so no personal mail address becomes public.
run("git", "config", "user.name", account["login"])
run("git", "config", "user.email", f"{account['id']}+{account['login']}@users.noreply.github.com")
run("git", "add", "--all")
run("git", "commit", "--quiet", "--message", f"chore: release {tag}")
run("git", "tag", tag)
author = run("git", "log", "-1", "--format=%an <%ae>")
print(f"{repo} {tag}: {len(run('git', 'ls-files').splitlines())} files, commit by {author}")
if not publish:
    print(f"Dry run. Check {public.relative_to(root)}, then repeat with --publish.")
    sys.exit()

if not exists:
    run("gh", "repo", "create", repo, "--public", "--description", metadata["description"], cwd=root)
# The download goes first: Morphe must never see a manifest whose file is missing.
run("git", "push", "--quiet", "origin", tag)
assets = [str(path) for path in sorted(staged.iterdir()) if path.name != "patches-bundle.json"]
create_release(*assets, "--verify-tag", "--title", tag, "--notes", notes[1].strip())
run("git", "push", "--quiet", "origin", "main")
print(f"Published https://github.com/{repo}/releases/tag/{tag}")
