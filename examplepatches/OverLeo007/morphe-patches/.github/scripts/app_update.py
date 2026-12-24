"""Verify per-app APKs in isolated jobs. Stage only validated version changes."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
from urllib.parse import urlparse
import zipfile

APPS = Path(".github/apps")
SOURCES = Path("patches/src/main/kotlin/local")
DESKTOP_SHA256 = "7d6a28a58bd772f80646f6c4aa3bf5fae7836ded0702705750a5bd5d6144b583"
SHA256 = r"[0-9a-f]{64}"
PART = r"(?:0|[1-9][0-9]{0,8})"


def require(ok, message):
    if not ok:
        raise ValueError(message)


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def summary(text):
    print(text, flush=True)
    if os.getenv("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as out:
            print(text, file=out)


def output(**values):
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as out:
        for key, value in values.items():
            text = value if isinstance(value, str) else json.dumps(value, separators=(",", ":"))
            require("\n" not in text and "\r" not in text, "Invalid workflow output")
            print(f"{key}={text}", file=out)


def load_app(slug):
    require(re.fullmatch(r"[a-z][a-z0-9_]*", slug), "Invalid app id")
    app = json.loads((APPS / f"{slug}.json").read_text(encoding="utf-8"))
    app["id"] = slug
    app["target"] = SOURCES / slug / "Target.kt"
    url = urlparse(app["apkUrl"])
    require(url.scheme == "https" and url.hostname and not url.username and not url.password,
            f"Expected HTTPS APK URL for {slug}")
    require(re.fullmatch(SHA256, app["signerSha256"]) and app["package"] and app["name"]
            and 1 <= app["versionParts"] <= 6 and app["minSdk"] > 0, f"Invalid metadata for {slug}")
    names = app["patches"]
    require(isinstance(names, list) and names and len(names) == len(set(names)),
            f"Missing or duplicate patch names for {slug}")
    return app


def discover(selected=""):
    slugs = sorted(p.stem for p in APPS.glob("*.json"))
    require(slugs and (not selected or selected in slugs), "No matching app configuration")
    return [selected] if selected else slugs


def details(app, version, code):
    pattern = r"\.".join([PART] * app["versionParts"])
    require(re.fullmatch(pattern, version) and re.fullmatch(r"[1-9][0-9]{0,9}", code)
            and int(code) <= 2_100_000_000, "Unexpected version or versionCode")
    return version, int(code)


def render(app, version, code):
    return (f'package local.{app["id"]}\n'
            f'internal const val VERSION = "{version}"\n'
            f'internal const val CODE = {code}\n')


def current(app):
    source = app["target"].read_text(encoding="utf-8")
    match = re.fullmatch(r'package local\.([a-z0-9_]+)\ninternal const val VERSION = "([^"]+)"\n'
                         r'internal const val CODE = ([0-9]+)\n?', source)
    require(match and match[1] == app["id"], f"Unexpected {app['target']}, review it manually")
    return details(app, match[2], match[3])


def newer(old, candidate):
    if old == candidate:
        return False
    version, code = candidate
    require(code > old[1] and tuple(map(int, version.split("."))) >= tuple(map(int, old[0].split("."))),
            "Older or conflicting APK, refusing automatic release")
    return True


def tool_output(*args):
    return subprocess.check_output(args, encoding="utf-8", timeout=150)


def inspect_apk(app, apk, tools, original):
    if original:
        cert = tool_output("java", "-jar", tools / "lib/apksigner.jar", "verify", "--print-certs", apk)
        signers = re.findall(r"^Signer #[0-9]+ certificate SHA-256 digest: ([0-9a-f]{64})$", cert, re.M)
        require(signers == [app["signerSha256"]], "APK signing certificate did not match")
    aapt = tools / ("aapt2.exe" if os.name == "nt" else "aapt2")
    info = tool_output(aapt, "dump", "badging", apk)
    match = re.search(r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", info, re.M)
    require(match and match[1] == app["package"], "Wrong package")
    sdk = re.search(r"^(?:minSdkVersion|sdkVersion):'([0-9]+)'$", info, re.M)
    require(sdk and int(sdk[1]) == app["minSdk"], "Minimum SDK changed, review Compatibility")
    require(" split='" not in info.splitlines()[0], "Expected a full APK")
    return details(app, match[3], match[2])


def check_catalog(app, catalog, candidate):
    # A patch can target several packages. Ignore unrelated and universal entries.
    matches = [(entry["name"], compat) for entry in catalog["patches"]
               for compat in entry.get("compatiblePackages") or []
               if compat["packageName"] == app["package"]]
    require(sorted(name for name, _ in matches) == sorted(app["patches"]),
            f"Unexpected patch list for {app['package']}")
    for name, compat in matches:
        target, = compat["targets"]
        require(compat["apkFileType"] == "APK" and target["version"] == candidate[0]
                and target["minSdk"] == app["minSdk"] and target["isExperimental"] is False
                and set(target["versionCodes"].values()) == {candidate[1]},
                f"Incompatible Manager metadata for {name}")


def check_report(app, report, version):
    require(report.get("success") is True and report.get("packageName") == app["package"]
            and report.get("packageVersion") == version and report.get("failedPatches") == []
            and sorted(report.get("appliedPatches", [])) == sorted(app["patches"]),
            f"Expected each {app['name']} patch exactly once and no failures")
    steps = report.get("stepResults", [])
    require(all(step.get("success") is True for step in steps)
            and {step.get("step") for step in steps} >= {"PATCHING", "REBUILDING"},
            "Patching or rebuilding incomplete")


def android_bundle(directory):
    bundles = [p for p in directory.glob("patches-*.mpp")
               if not p.stem.endswith(("-sources", "-javadoc"))]
    require(len(bundles) == 1, f"Expected one Android MPP, found {[p.name for p in bundles]}")
    return bundles[0]


def validate(app, apk, tools, desktop, bundle, work, candidate):
    require(digest(desktop) == DESKTOP_SHA256, "Morphe Desktop SHA-256 did not match")
    with zipfile.ZipFile(bundle) as archive:
        required = {"classes.dex", *app.get("extensions", [])}
        require(not archive.testzip() and required <= set(archive.namelist()), "Incomplete MPP")
    patched, report = work / "patched.apk", work / "result.json"
    require(not patched.exists() and not report.exists(), "Use a fresh work directory")
    subprocess.run(["java", "-Xmx5g", "-jar", desktop, "patch", "--validate", "--unsigned",
                    "-p", bundle, "-o", patched, "-r", report, apk], check=True, timeout=600)
    check_report(app, json.loads(report.read_text(encoding="utf-8")), candidate[0])
    require(inspect_apk(app, patched, tools, False) == candidate, "Rebuilt APK metadata changed")
    with zipfile.ZipFile(patched) as archive:
        require(not archive.testzip() and {"AndroidManifest.xml", "classes.dex"} <= set(archive.namelist()),
                "Rebuilt APK is incomplete")
        for marker in app.get("requiredClasses", []):
            require(any(marker.encode() in archive.read(name) for name in archive.namelist()
                        if re.fullmatch(r"classes[0-9]*\.dex", name)), f"Missing {marker} in rebuilt APK")
    summary(f"{app['name']}: {len(app['patches'])} patches passed Morphe --validate. "
            "Rebuilt APK verified. No device UI test.")


def checked_updates(records, sha):
    """Treat the read-only jobs' results as data, never as commands or paths."""
    seen = set()
    updates = []
    for record in records:
        slug = record["app"]
        require(record["commit"] == sha and slug not in seen and re.fullmatch(SHA256, record["sha256"]),
                "Stale, duplicate or invalid validation result")
        seen.add(slug)
        app = load_app(slug)
        candidate = details(app, record["version"], str(record["code"]))
        require(newer(current(app), candidate), "Already on this version")
        updates.append((app, candidate, record["sha256"]))
    return updates


def stage(updates):
    require(updates, "No validated updates to stage")
    titles, notes, files = [], [], []
    for app, (version, code), sha in updates:
        app["target"].write_text(render(app, version, code), encoding="utf-8")
        files.append(str(app["target"]))
        titles.append(f"{app['name']} {version} ({code})")
        notes.append(f"{app['name']} APK SHA-256 {sha}")
    subprocess.run(["git", "commit", "-m", "bump: support " + ", ".join(titles),
                    "-m", "\n".join(notes), "--", *files], check=True)


def check_release():
    catalog = json.loads(Path("patches-list.json").read_text(encoding="utf-8"))
    for slug in discover():
        app = load_app(slug)
        check_catalog(app, catalog, current(app))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["discover", "url", "probe", "validate", "collect", "stage", "catalog"])
    parser.add_argument("--app", default="")
    opts = parser.parse_args()
    if opts.action == "discover":
        output(apps=discover(opts.app))
        return
    if opts.action == "catalog":
        check_release()
        return
    if opts.action == "collect":
        directory = Path(os.environ["RUNNER_TEMP"]) / "verified"
        records = [json.loads(p.read_text(encoding="utf-8")) for p in sorted(directory.glob("*.json"))]
        checked_updates(records, os.environ["GITHUB_SHA"])
        output(updates=records)
        return
    if opts.action == "stage":
        stage(checked_updates(json.loads(os.environ["UPDATES"]), os.environ["GITHUB_SHA"]))
        return

    app = load_app(opts.app)
    if opts.action == "url":
        output(url=app["apkUrl"])
        return

    work = Path(os.environ["RUNNER_TEMP"]) / "candidate"
    tools = Path(os.environ["APK_BUILD_TOOLS"])
    apk = work / "stock.apk"
    old = current(app)
    candidate = inspect_apk(app, apk, tools, True)
    version, code = candidate
    sha = digest(apk)
    if opts.action == "probe":
        update = newer(old, candidate)
        summary(f"Verified {app['name']} {version} ({code}). Current target {old[0]} ({old[1]}). "
                f"New build: {update}. APK SHA-256: {sha}")
        if update:
            app["target"].write_text(render(app, version, code), encoding="utf-8")
        output(update=update, sha256=sha)
        return

    require(old == candidate and sha == os.environ["APK_SHA256"], "Candidate changed")
    check_catalog(app, json.loads(Path("patches-list.json").read_text(encoding="utf-8")), candidate)
    bundle = android_bundle(Path("patches/build/libs"))
    validate(app, apk, tools, work / "desktop.jar", bundle, work, candidate)
    record = dict(app=opts.app, commit=os.environ["GITHUB_SHA"], version=version, code=code, sha256=sha)
    (work / f"{opts.app}.json").write_text(json.dumps(record), encoding="utf-8")


if __name__ == "__main__":
    main()
