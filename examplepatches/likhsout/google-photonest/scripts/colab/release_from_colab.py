"""Colab release fallback runner replicating release.yml when hosted runners are unavailable."""
import hashlib
import json
import os
import re
import subprocess
import urllib.error
import urllib.request

TOKEN, VERSION, BRANCH = os.environ["GITHUB_TOKEN"], os.environ["VERSION"], os.environ.get("BRANCH", "main")
OWNER, REPO, WORK = "likhsout", "google-photonest", "/content/gphotos-ultimate"


def sh(cmd):
    print(f"\n$ {cmd.replace(TOKEN, '***')}", flush=True)
    p = subprocess.Popen(cmd, shell=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, executable="/bin/bash")
    for ln in p.stdout:
        print(ln.replace(TOKEN, "***"), end="", flush=True)
    if p.wait() != 0:
        raise SystemExit(f"FAILED: {cmd.replace(TOKEN, '***')}")


def api(path, method="GET", payload=None, data=None, ctype="application/json"):
    hdrs = {"Authorization": f"token {TOKEN}", "Accept": "application/vnd.github+json", "User-Agent": "gphotos-ultimate-release"}
    body = json.dumps(payload).encode() if payload is not None else data
    if body is not None:
        hdrs["Content-Type"] = ctype
    url = path if path.startswith("http") else f"https://api.github.com{path}"
    try:
        with urllib.request.urlopen(urllib.request.Request(url, data=body, method=method, headers=hdrs), timeout=600) as r:
            raw = r.read()
            return r.status, (json.loads(raw) if raw else None)
    except urllib.error.HTTPError as e:
        print(f"API {method} {path} -> {e.code}: {e.read().decode()[:300]}", flush=True)
        return e.code, None


os.environ.update({"JAVA_HOME": "/usr/lib/jvm/java-17-openjdk-amd64", "ANDROID_HOME": "/content/android-sdk",
                   "ANDROID_SDK_ROOT": "/content/android-sdk", "PATH": "/usr/lib/jvm/java-17-openjdk-amd64/bin:" + os.environ["PATH"]})
sh(f"rm -rf {WORK} && git clone --depth 1 -b {BRANCH} https://x-access-token:{TOKEN}@github.com/{OWNER}/{REPO}.git {WORK}")
os.chdir(WORK)
commit = subprocess.check_output("git rev-parse HEAD", shell=True, text=True).strip()
props = re.sub(r"^version\s*=.*$", f"version = {VERSION}", open("gradle.properties").read(), flags=re.M)
open("gradle.properties", "w").write(props)

sh(f"./gradlew --no-daemon --console=plain check :patches:buildAndroid generatePatchesList -Pgpr.user=likhsout -Pgpr.key={TOKEN} 2>&1 | tail -25")
art = f"patches/build/libs/patches-{VERSION}.mpp"
if not os.path.isfile(art):
    art = next((p for p in subprocess.check_output("ls patches/build/libs/*.mpp", shell=True, text=True).split() if "sources" not in p and "javadoc" not in p), "")
if not art:
    raise SystemExit("NO_MPP_PRODUCED")

sha = hashlib.sha256(open(art, "rb").read()).hexdigest()
open("/content/SHA256SUMS", "w").write(f"{sha}  {os.path.basename(art)}\n")
tag, name = f"v{VERSION}", os.path.basename(art)
bundle = {
    "created_at": subprocess.check_output("date -u +%Y-%m-%dT%H:%M:%S", shell=True, text=True).strip(),
    "description": f"Google Photonest {tag} — built at {commit[:7]}.",
    "download_url": f"https://github.com/{OWNER}/{REPO}/releases/download/{tag}/{name}",
    "signature_download_url": "", "version": VERSION,
}
open("patches-bundle.json", "w").write(json.dumps(bundle, indent=2))

st, _ = api(f"/repos/{OWNER}/{REPO}/git/refs", "POST", {"ref": f"refs/tags/{tag}", "sha": commit})
if st not in (201, 422):
    raise SystemExit(f"tag failed: {st}")
_, rel = api(f"/repos/{OWNER}/{REPO}/releases", "POST", {
    "tag_name": tag, "name": tag, "target_commitish": commit,
    "body": f"Colab release runner build of `{BRANCH}` @ {commit[:7]}.\n\nArtifact: `{name}`\nSHA256: `{sha}`",
    "prerelease": BRANCH != "main",
})
if not rel:
    _, rel = api(f"/repos/{OWNER}/{REPO}/releases/tags/{tag}")
if not rel:
    raise SystemExit("release creation failed")

for path in (art, "/content/SHA256SUMS"):
    api(rel["upload_url"].replace("{?name,label}", f"?name={os.path.basename(path)}"), "POST", data=open(path, "rb").read(), ctype="application/octet-stream")
print(f"RELEASE_URL={rel['html_url']}\nRELEASE_DONE", flush=True)
