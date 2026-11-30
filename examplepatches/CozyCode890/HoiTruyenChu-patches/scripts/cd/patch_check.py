"""CD step "patch": patches the original app(s) with the freshly built bundle and checks the result.

    python scripts/cd/patch_check.py [--mpp patches.mpp] [--apk app-3.0.0.apk ...] [--keystore Morphe.keystore]

For each original APK:
  - Morphe applies as many patches as it announced ("Applying N patches" = N "Applied:" lines),
    no SEVERE line, and N is not below the number of patches in patches-list.json (a patch silently
    left out, e.g. when its compatible versions do not match the app any more);
  - the APK is written and keeps the app's package name and version;
  - signed with the Morphe Manager key (certificate SHA-256 below), so it installs over the phone's app.
    Without a keystore (a fork's pull request has no secrets) a throwaway key is used and that check
    is a warning.
The patched APKs go to build/cd/apk/itruyenchu-<app version>-test.apk for the emulator step.

Keystore: --keystore, else env MORPHE_KEYSTORE (path) or MORPHE_KEYSTORE_BASE64 (CI secret), else
~/Downloads/Morphe.keystore. Original APKs: --apk, else build/cd/app/app-*.apk (CI downloads them
from the release "app-source"), else ../apks/app-*.apk next to the repository.
"""
import argparse
import base64
import glob
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import BUILD, ROOT, Step, fetch, java_env, java_tool, run, sdk_tool  # noqa: E402

MORPHE = ("https://github.com/MorpheApp/morphe-desktop/releases/download/v2.1.1/morphe-desktop-2.1.1-all.jar",
          "3a2efefd567b44dde15971a58d5aa649a32aba30781d3400dc08d688c720168f",
          "morphe-desktop-2.1.1-all.jar")
# Morphe Manager's key (CN=Morphe), the one of the app on the phone.
EXPECTED_CERT = "3a2819db0f0e62f1c45521ed0d944d3c40c49c42e3e2d043b7d9f17ef05df772"
PACKAGE = "com.ngoctieucac.itruyenchu"
APK_OUT = os.path.join(BUILD, "apk")


def find_mpp():
    libs = glob.glob(os.path.join(ROOT, "patches", "build", "libs", "patches-*.mpp"))
    libs = [p for p in libs if "sources" not in p and "javadoc" not in p]
    return max(libs, key=os.path.getmtime) if libs else None


def find_apks():
    for pattern in (os.path.join(BUILD, "app", "app-*.apk"),
                    os.path.join(os.path.dirname(ROOT), "apks", "app-*.apk")):
        found = sorted(glob.glob(pattern))
        if found:
            return found
    return []


def keystore():
    for env in ("MORPHE_KEYSTORE",):
        if os.environ.get(env) and os.path.isfile(os.environ[env]):
            return os.environ[env]
    if os.environ.get("MORPHE_KEYSTORE_BASE64"):
        path = os.path.join(BUILD, "morphe.keystore")
        os.makedirs(BUILD, exist_ok=True)
        with open(path, "wb") as f:
            f.write(base64.b64decode(os.environ["MORPHE_KEYSTORE_BASE64"]))
        return path
    home = os.path.join(os.path.expanduser("~"), "Downloads", "Morphe.keystore")
    return home if os.path.isfile(home) else None


def badging(apk):
    aapt = sdk_tool("aapt2", "aapt")
    if not aapt:
        return {}
    _, out = run([aapt, "dump", "badging", apk])
    m = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", out)
    return {"package": m.group(1), "code": int(m.group(2)), "version": m.group(3)} if m else {}


def cert_sha256(apk):
    signer = sdk_tool("apksigner")
    if not signer:
        return None, "apksigner not found in the Android SDK build-tools"
    code, out = run([signer, "verify", "--print-certs", apk], env=java_env())
    m = re.search(r"certificate SHA-256 digest: ([0-9a-f]{64})", out)
    return (m.group(1) if m else None), out[-600:]


def listed_patches():
    try:
        data = json.load(open(os.path.join(ROOT, "patches-list.json"), encoding="utf-8"))
        return [p["name"] for p in data.get("patches", []) if p.get("use", True) is not False]
    except Exception:
        return []


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--mpp")
    ap.add_argument("--apk", action="append")
    ap.add_argument("--keystore")
    args = ap.parse_args()
    step = Step("patch", "Patch the app")

    mpp = args.mpp or find_mpp()
    if not step.check(bool(mpp and os.path.isfile(mpp)), "patch bundle", os.path.basename(mpp) if mpp else
                      "no patches/build/libs/patches-*.mpp: run ./gradlew :patches:buildAndroid first"):
        step.finish()
    apks = args.apk or find_apks()
    if not step.check(bool(apks), "original app", ", ".join(os.path.basename(a) for a in apks) or "none found"):
        step.finish()
    local_jar = os.path.join(os.path.dirname(ROOT), "tools", MORPHE[2])
    jar = local_jar if os.path.isfile(local_jar) else fetch(*MORPHE)
    ks = args.keystore or keystore()
    java = java_tool("java")
    expected = listed_patches()
    os.makedirs(APK_OUT, exist_ok=True)
    results = []

    for apk in apks:
        info = badging(apk)
        ver = info.get("version") or re.sub(r"^app-|\.apk$", "", os.path.basename(apk))
        out = os.path.join(APK_OUT, f"itruyenchu-{ver}-test.apk")
        if os.path.exists(out):
            os.remove(out)
        cmd = [java, "-jar", jar, "patch", "-p", mpp, "-o", out]
        if ks:
            cmd += ["--keystore", ks, "--keystore-entry-alias", os.environ.get("MORPHE_KEY_ALIAS", "Morphe"),
                    "--keystore-password=" + os.environ.get("MORPHE_KEYSTORE_PASSWORD", ""),
                    "--keystore-entry-password=" + os.environ.get("MORPHE_KEY_PASSWORD", "Morphe")]
        code, log = run(cmd + [apk], timeout=900)
        with open(os.path.join(APK_OUT, f"patch-{ver}.log"), "w", encoding="utf-8") as f:
            f.write(log)
        announced = re.search(r"Applying (\d+) patches", log)
        applied = [a.strip() for a in re.findall(r"INFO: Applied: ([^\r\n]+)", log)]
        severe = [l for l in log.splitlines() if l.startswith("SEVERE") or re.search(r"\bfailed\b", l, re.I)
                  and "Could not check for CLI update" not in l]
        n = int(announced.group(1)) if announced else -1
        step.check(code == 0 and os.path.isfile(out), f"{ver}: Morphe wrote the APK",
                   f"exit {code}" + ("" if code == 0 else "\n" + log[-1500:]))
        step.check(n > 0 and len(applied) == n and not severe, f"{ver}: every patch applied",
                   f"{len(applied)}/{n} applied" + ("" if not severe else "\n" + "\n".join(severe[:10])))
        missing = [p for p in expected if p not in applied]
        step.check(not missing, f"{ver}: patches of patches-list.json all included",
                   f"{len(expected)} listed" if not missing else "left out: " + ", ".join(missing))
        if not os.path.isfile(out):
            continue
        out_info = badging(out)
        step.check(not info or (out_info.get("package") == PACKAGE and out_info.get("version") == info.get("version")),
                   f"{ver}: package and version kept", f"{out_info.get('package')} {out_info.get('version')}")
        digest, detail = cert_sha256(out)
        if ks:
            step.check(digest == EXPECTED_CERT, f"{ver}: signed with the Morphe Manager key",
                       f"SHA-256 {digest[:8]}...{digest[-4:]}" if digest else detail)
        else:
            step.add("warn", f"{ver}: signed with a throwaway key", "no keystore (secret MORPHE_KEYSTORE_BASE64): "
                     "fine for the emulator, would not install over the phone's app")
        results.append({"app": ver, "apk": os.path.relpath(out, ROOT).replace(os.sep, "/"), "applied": applied})
    step.finish({"apks": results})


if __name__ == "__main__":
    main()
