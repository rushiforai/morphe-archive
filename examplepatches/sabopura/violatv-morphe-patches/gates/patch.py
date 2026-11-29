"""Patches a Twitch APKM with the newest ViolaTV patches file, the way Morphe users do.

usage: python -I gates/patch.py <twitch.apkm> <out-dir> [--all] [extra Morphe CLI arguments]
--all enables every patch, including those off by default.
Writes <out-dir>/patched.apk, result.json and patch.log. Signs with a key kept only for the gates
(build/gates/test.keystore), which is never used for anything a user installs.
Environment: VIOLATV_MPP (another patches file, such as the coverage build), VIOLATV_MORPHE_CLI (default violatv-tools/morphe-desktop-2.3.0-all.jar beside the repository), JAVA_HOME.
"""
import os
import pathlib
import shutil
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "gates"))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
CLI = os.environ.get("VIOLATV_MORPHE_CLI", str(ROOT.parent / "violatv-tools" / "morphe-desktop-2.3.0-all.jar"))
JAVA = pathlib.Path(os.environ.get("JAVA_HOME", r"C:\Program Files\Android\Android Studio\jbr")) / "bin" / "java"


KEY = "violatv-gates"


def test_keystore():
    """A throwaway signing key for gate builds. Its password is public on purpose: nothing it signs ships."""
    keystore = ROOT / "build" / "gates" / "test.keystore"
    if not keystore.exists():
        keystore.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run([str(JAVA.with_name("keytool")), "-genkeypair", "-keystore", str(keystore), "-storetype", "PKCS12",
                        "-alias", KEY, "-storepass", KEY, "-keypass", KEY, "-keyalg", "RSA", "-keysize", "2048",
                        "-validity", "10000", "-dname", "CN=ViolaTV gates"], check=True, capture_output=True)
    return keystore


def signing():
    """CLI arguments for the signing key: the gates' throwaway key, or VIOLATV_KEYSTORE="path|alias|entry password"
    (with "|store password" after it for a keystore that has one, such as PKCS12), for a test build that must update
    an app already on a phone (Android keeps the data only for the same key)."""
    chosen = os.environ.get("VIOLATV_KEYSTORE")
    if chosen:
        path, alias, password, *store = chosen.split("|")
        return [f"--keystore={path}", f"--keystore-entry-alias={alias}", f"--keystore-entry-password={password}",
                *[f"--keystore-password={value}" for value in store]]
    return [f"--keystore={test_keystore()}", f"--keystore-entry-alias={KEY}", f"--keystore-password={KEY}",
            f"--keystore-entry-password={KEY}"]


def newest_mpp():
    mpps = [p for p in (ROOT / "patches" / "build" / "libs").glob("patches-*.mpp")
            if not p.name.endswith(("-sources.mpp", "-javadoc.mpp"))]
    if not mpps:
        sys.exit("build the patches first: gradlew buildAndroid")
    return max(mpps, key=lambda p: p.stat().st_mtime)


def patch_names(mpp):
    """Names of every patch in a patches file, as Morphe lists them."""
    listing = subprocess.run([str(JAVA), "-jar", CLI, "list-patches", f"--patches={mpp}"],
                             capture_output=True, text=True, check=True).stdout
    return [line[len("Name: "):].strip() for line in listing.splitlines() if line.startswith("Name: ")]


def main(argv):
    if len(argv) < 3:
        sys.exit(__doc__)
    apkm, out, extra = pathlib.Path(argv[1]), pathlib.Path(argv[2]), argv[3:]
    if "--all" in extra:  # every patch, including those Morphe Manager leaves off by default
        mpp = os.environ.get("VIOLATV_MPP") or str(newest_mpp())
        extra = [a for a in extra if a != "--all"] + [arg for name in patch_names(mpp) for arg in ("-e", name)]
    shutil.rmtree(out, ignore_errors=True)
    out.mkdir(parents=True)
    temp = pathlib.Path(os.environ.get("BUILD_TEMP", ROOT / "build" / "tmp"))
    mpp = os.environ.get("VIOLATV_MPP") or str(newest_mpp())
    command = [str(JAVA), "-Xmx4g", f"-Djava.io.tmpdir={temp}", "-jar", CLI, "patch", "-p", mpp,
               "--bytecode-mode=FULL", "-o", str(out / "patched.apk"), "-r", str(out / "result.json"),
               "-t", str(out / "tmp"), *signing(), *extra, str(apkm)]
    with open(out / "patch.log", "w", encoding="utf-8") as log:
        code = subprocess.run(command, stdout=log, stderr=subprocess.STDOUT).returncode
    shutil.rmtree(out / "tmp", ignore_errors=True)
    print(f"patch exit {code}: {out / 'patched.apk'}")
    return code


if __name__ == "__main__":
    sys.exit(main(sys.argv))
