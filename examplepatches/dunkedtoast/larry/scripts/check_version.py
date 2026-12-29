#!/usr/bin/env python3
"""Tries every Larry patch on a new version of X and lists what broke.

    scripts/check_version.py X.apkm

Needs a built patch file (./gradlew buildAndroid) and the Morphe desktop jar. The jar is found through --morphe or the
MORPHE_JAR variable, and Java through --java or JAVA_HOME. X comes from APKMirror, which has to be downloaded by hand.

It checks two things:
- Patches that no longer apply. They fail with an error.
- Switches of X that Larry sets and that X renamed or removed. Those fail silently, because nothing reads them any more.

A clean result means the version is worth trying on a phone. It does not replace trying it.
"""
import argparse
import io
import json
import os
import pathlib
import re
import subprocess
import sys
import tempfile
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
PATCHES = ROOT / "patches/src/main/kotlin/app/crimera/patches/newx"
CONSTANTS = PATCHES / "utils/Constants.kt"
HIDDEN_FEATURES = ROOT / "extensions/newx/src/main/java/app/morphe/extension/newx/featureswitches/HiddenFeatures.java"

# Only versions before 12.54.3 have these. They stay for those versions and do nothing on newer ones.
ONLY_IN_OLDER_VERSIONS = {
    "android_x_lite_persistent_bottom_nav_enabled",
    "x_lite_profile_photos_videos_tabs_enabled",
    "x_lite_share_post_screenshot_enabled",
}


def switches():
    """Every switch of X that Larry sets, with the file that sets it."""
    found = {}
    for path in [*PATCHES.rglob("*.kt"), HIDDEN_FEATURES]:
        text = re.sub(r"(?m)^\s*(?:\*|//).*$", "", path.read_text())  # examples in comments do not count
        names = re.findall(r'setNewXFeatureFlag\(\s*"([a-z0-9_]+)"', text) + re.findall(r'case "([a-z0-9_]+)" ->', text)
        for block in re.findall(r"val NAGS\b.*?\n    \)", text, re.S):
            names += re.findall(r'"([a-z0-9_]+)"', block)
        for name in set(names) - ONLY_IN_OLDER_VERSIONS:
            found.setdefault(name, path.name)
    return found


def base_apk(package):
    """The main APK, which holds all the code, from a bundle or a plain APK."""
    if "base.apk" in package.namelist():
        return zipfile.ZipFile(io.BytesIO(package.read("base.apk")))
    return package


def x_version(package):
    if "info.json" in package.namelist():
        info = json.loads(package.read("info.json"))
        return info.get("release_version") or info.get("versionname") or info.get("version")
    return None


def missing_switches(package, names):
    """Names are stored as they are in the code, so a plain search finds them."""
    base = base_apk(package)
    left = set(names)
    for entry in base.namelist():
        if left and re.fullmatch(r"classes\d*\.dex", entry):
            code = base.read(entry)
            left = {name for name in left if b"\x00" + name.encode() + b"\x00" not in code and chr(len(name)).encode() + name.encode() + b"\x00" not in code}
    return sorted(left)


def run_patches(java, morphe, patches, package, folder):
    result = pathlib.Path(folder) / "result.json"
    command = [java, "-Xmx4g", "-jar", morphe, "patch", "-p", str(patches), "--force", "--continue-on-error", "--unsigned",
               "-r", str(result), "-o", str(pathlib.Path(folder) / "patched.apk"), "-t", str(pathlib.Path(folder) / "tmp"), str(package)]
    log = subprocess.run(command, capture_output=True, text=True)
    if not result.exists():
        sys.exit("The patch tool stopped before it finished:\n" + (log.stdout + log.stderr)[-2000:])
    return json.loads(result.read_text())


def report(version, result, missing, sources):
    failed = result.get("failedPatches") or []
    print(f"X {version or 'of an unknown version'}: {len(result.get('appliedPatches') or [])} patches applied, {len(failed)} failed")
    for patch in failed:
        print(f"  FAILED  {patch['name']}\n          {(patch.get('error') or 'no reason given').strip().splitlines()[0][:300]}")
    if not failed and not result.get("success"):
        print(f"  FAILED  putting the app back together\n          {str(result.get('failureReason'))[:300]}")
    print(f"Switches that X no longer has: {len(missing)}")
    for name in missing:
        print(f"  GONE    {name} ({sources[name]})")
    clean = not failed and not missing and bool(result.get("success"))
    if clean and version:
        if f'"{version}"' in CONSTANTS.read_text():
            print("Everything works, and this version is already listed as supported.")
        else:
            print(f'Everything works. Try it on a phone, then add AppTarget(version = "{version}", minSdk = 29) to {CONSTANTS.relative_to(ROOT)}.')
    return clean


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("package", type=pathlib.Path, help="X as .apkm or .apk")
    parser.add_argument("--morphe", default=os.environ.get("MORPHE_JAR"), help="the Morphe desktop jar")
    parser.add_argument("--java", default=os.path.join(os.environ["JAVA_HOME"], "bin/java") if os.environ.get("JAVA_HOME") else "java")
    parser.add_argument("--patches", type=pathlib.Path, help="the .mpp file, by default the newest one that was built")
    options = parser.parse_args()
    if not options.morphe:
        parser.error("say where the Morphe desktop jar is, with --morphe or MORPHE_JAR")
    if not options.package.is_file():
        parser.error(f"{options.package} does not exist")
    built = sorted((path for path in (ROOT / "patches/build/libs").glob("patches-*.mpp") if re.fullmatch(r"patches-[\d.]+\.mpp", path.name)),
                   key=lambda path: path.stat().st_mtime)
    patches = options.patches or (built[-1] if built else None)
    if not patches:
        parser.error("build the patches first, with ./gradlew buildAndroid")

    sources = switches()
    with zipfile.ZipFile(options.package) as package, tempfile.TemporaryDirectory(prefix="larry-check-") as folder:
        print(f"Trying {patches.name} on {options.package.name}. This takes a minute or less.")
        clean = report(x_version(package), run_patches(options.java, options.morphe, patches, options.package, folder),
                       missing_switches(package, sources), sources)
    sys.exit(0 if clean else 1)


if __name__ == "__main__":
    main()
