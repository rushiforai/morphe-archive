"""Release runner used when hosted GitHub runners are unavailable.

Does exactly what the `release.yml` workflow does, in one place:
  1. clone the target branch at a known commit
  2. set the bundle version (semantic-release's equivalent of the gradle bump)
  3. build the .mpp
  4. write patches-bundle.json with a resolvable download_url
  5. create tag + release, upload .mpp and SHA256SUMS

Env: GITHUB_TOKEN (silo token, contents:write), VERSION, BRANCH (default main).
Run inside the Colab session:  colab exec -s gphotos-build -f scripts/colab/release_from_colab.py
"""
import hashlib
import json
import os
import re
import subprocess
import sys

TOKEN = os.environ["GITHUB_TOKEN"]
VERSION = os.environ["VERSION"]
BRANCH = os.environ.get("BRANCH", "main")
OWNER, REPO = "mjyoke1111", "gphotos-ultimate"
WORK = "/content/gphotos-ultimate"


def sh(cmd, check=True, mask=None):
    shown = cmd.replace(mask, "***") if mask else cmd
    print(f"\n$ {shown}", flush=True)
    p = subprocess.Popen(cmd, shell=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                         text=True, bufsize=1, executable="/bin/bash")
    for line in p.stdout:
        print(line.replace(mask, "***") if mask else line, end="", flush=True)
    rc = p.wait()
    if check and rc != 0:
        raise SystemExit(f"FAILED rc={rc}: {shown}")
    return rc


def api(path, method="GET", payload=None, upload=None):
    import urllib.request
    url = f"https://api.github.com{path}"
    data = None
    headers = {"Authorization": f"token {TOKEN}", "Accept": "application/vnd.github+json",
               "User-Agent": "gphotos-ultimate-release"}
    if payload is not None:
        data = json.dumps(payload).encode()
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, method=method, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=180) as r:
            body = r.read()
            return r.status, (json.loads(body) if body else None)
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        print(f"API {method} {path} -> {e.code}: {body[:400]}", flush=True)
        return e.code, None


def upload_asset(upload_url, path):
    import urllib.request
    name = os.path.basename(path)
    url = upload_url.replace("{?name,label}", f"?name={name}")
    with open(path, "rb") as fh:
        data = fh.read()
    req = urllib.request.Request(url, data=data, method="POST", headers={
        "Authorization": f"token {TOKEN}",
        "Content-Type": "application/octet-stream",
        "User-Agent": "gphotos-ultimate-release",
    })
    with urllib.request.urlopen(req, timeout=600) as r:
        print(f"uploaded {name} -> {r.status} ({len(data)} bytes)", flush=True)
        return json.loads(r.read())


# 1. clone
os.environ["JAVA_HOME"] = "/usr/lib/jvm/java-17-openjdk-amd64"
os.environ["PATH"] = os.environ["JAVA_HOME"] + "/bin:" + os.environ["PATH"]
os.environ["ANDROID_HOME"] = "/content/android-sdk"
os.environ["ANDROID_SDK_ROOT"] = "/content/android-sdk"
sh(f"rm -rf {WORK}")
sh(f"git clone --depth 1 -b {BRANCH} https://mjyoke1111:{TOKEN}@github.com/{OWNER}/{REPO}.git {WORK}", mask=TOKEN)
os.chdir(WORK)
commit = subprocess.run("git rev-parse HEAD", shell=True, capture_output=True, text=True).stdout.strip()
print(f"commit={commit}", flush=True)

# 2. version bump (semantic-release equivalent)
props = open("gradle.properties").read()
props = re.sub(r"^version\s*=.*$", f"version = {VERSION}", props, flags=re.M)
open("gradle.properties", "w").write(props)
print(open("gradle.properties").read(), flush=True)

# 3. build
sh("./gradlew --no-daemon --console=plain :patches:buildAndroid generatePatchesList "
   f"-Pgpr.user=mjyoke1111 -Pgpr.key={TOKEN} 2>&1 | tail -20", mask=TOKEN)

art = f"patches/build/libs/patches-{VERSION}.mpp"
if not os.path.isfile(art):
    cands = [p for p in subprocess.run("ls patches/build/libs/*.mpp", shell=True,
                                       capture_output=True, text=True).stdout.split() if "sources" not in p and "javadoc" not in p]
    if not cands:
        raise SystemExit("NO_MPP_PRODUCED")
    art = cands[0]
print(f"artifact={art} bytes={os.path.getsize(art)}", flush=True)
sha = hashlib.sha256(open(art, "rb").read()).hexdigest()
open("/content/SHA256SUMS", "w").write(f"{sha}  {os.path.basename(art)}\n")
print(f"sha256={sha}", flush=True)

# 4. bundle metadata with resolvable download_url
tag = f"v{VERSION}"
asset_name = os.path.basename(art)
dl = f"https://github.com/{OWNER}/{REPO}/releases/download/{tag}/{asset_name}"
bundle = {
    "created_at": subprocess.run("date -u +%Y-%m-%dT%H:%M:%S", shell=True, capture_output=True, text=True).stdout.strip(),
    "description": f"GPhotos Ultimate {tag} — built by the Colab release runner at {commit[:7]}.",
    "download_url": dl,
    "signature_download_url": "",
    "version": VERSION,
}
json.dump(bundle, open("patches-bundle.json", "w"), indent=2)
print(json.dumps(bundle), flush=True)

# 5. tag + release + assets
status, _ = api(f"/repos/{OWNER}/{REPO}/git/refs", "POST",
                {"ref": f"refs/tags/{tag}", "sha": commit})
if status not in (201, 422):
    raise SystemExit(f"tag creation failed: {status}")

status, rel = api(f"/repos/{OWNER}/{REPO}/releases", "POST", {
    "tag_name": tag, "name": tag, "target_commitish": commit,
    "body": f"Colab release runner build of `{BRANCH}` @ {commit[:7]}.\n\n"
            f"Artifact: `{asset_name}`\n\nSHA256: `{sha}`",
    "prerelease": BRANCH != "main",
})
if not rel:
    status, rel = api(f"/repos/{OWNER}/{REPO}/releases/tags/{tag}")
if not rel:
    raise SystemExit("release creation failed")

upload_asset(rel["upload_url"], art)
upload_asset(rel["upload_url"], "/content/SHA256SUMS")
print(f"RELEASE_URL={rel['html_url']}", flush=True)
print("RELEASE_DONE", flush=True)
