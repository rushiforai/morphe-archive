"""Builds ViolaTV and runs every gate. A release is allowed only when this exits 0.

usage: python -I gates/run.py
Each gate prints its own verdict; the summary is written to build/gates/summary.json.
Environment overrides: JAVA_HOME, ANDROID_HOME, GRADLE_USER_HOME, BUILD_TEMP, GITHUB_ACTOR, GITHUB_TOKEN.
"""
import json
import os
import pathlib
import subprocess
import sys
import time
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
GATES = ROOT / "gates"
sys.path.insert(0, str(GATES))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)


def build_env():
    env = dict(os.environ)
    env.setdefault("JAVA_HOME", r"C:\Program Files\Android\Android Studio\jbr")
    env.setdefault("ANDROID_HOME", str(pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
    temp = env.setdefault("BUILD_TEMP", str(ROOT / "build" / "tmp"))
    pathlib.Path(temp).mkdir(parents=True, exist_ok=True)
    env["TMP"] = env["TEMP"] = temp
    env.setdefault("GITHUB_ACTOR", "sabopura")
    if "GITHUB_TOKEN" not in env:
        # GitHub Packages needs a token even for the public Morphe registry.
        env["GITHUB_TOKEN"] = subprocess.run(["gh", "auth", "token", "--user", env["GITHUB_ACTOR"]],
                                             capture_output=True, text=True, check=True).stdout.strip()
    return env


def step(name, command, env=None, expect_failure=False):
    """Runs one gate. With [expect_failure] the gate must reject a known-bad input, which proves it still works."""
    start = time.time()
    result = subprocess.run(command, cwd=ROOT, env=env)
    seconds = round(time.time() - start, 1)
    passed = (result.returncode != 0) if expect_failure else (result.returncode == 0)
    print(f"== {name}: {'PASS' if passed else 'FAIL'} ({seconds}s)", flush=True)
    return {"gate": name, "passed": passed, "seconds": seconds}


def skipped(name, reason):
    print(f"== {name}: SKIPPED ({reason})", flush=True)
    return {"gate": name, "passed": None, "reason": reason}


def newest_mpp():
    mpps = [p for p in (ROOT / "patches" / "build" / "libs").glob("patches-*.mpp")
            if not p.name.endswith(("-sources.mpp", "-javadoc.mpp"))]
    return max(mpps, key=lambda p: p.stat().st_mtime) if mpps else None


def main():
    env = build_env()
    gradlew = str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    results = [
        step("gate tests", [sys.executable, "-I", "-m", "unittest", "discover", "-s", str(GATES / "tests"), "-q"]),
        step("build", [gradlew, "--no-daemon", f"-Djava.io.tmpdir={env['BUILD_TEMP']}", ":registry:test", ":patches:test", ":extensions:extension:testDebugUnitTest", ":extensions:extension:lintDebug", ":patches:toolsClasses", "buildAndroid"], env),
    ]
    mpp = newest_mpp()
    out = ROOT / "build" / "gates"
    if results[-1]["passed"] and mpp:
        results.append(step("G0 namespace", [sys.executable, "-I", str(GATES / "namespace.py"), str(mpp)]))
        results += art_gates(out)
        results += app_gates(out, env, gradlew)
    failed = any(r["passed"] is False for r in results)
    incomplete = any(r["passed"] is None for r in results)
    out.mkdir(parents=True, exist_ok=True)
    summary = {"passed": not failed and not incomplete, "mpp": mpp.name if mpp else None, "results": results}
    (out / "summary.json").write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    print("ALL GATES", "FAIL" if failed else "INCOMPLETE (not releasable)" if incomplete else "PASS")
    return 1 if failed else 0


def art_gates(out):
    """G2 on the hook layer's output: hooked code verifies as well as the original, and the known-bad dex is rejected."""
    serial = os.environ.get("VIOLATV_SERIAL")
    if not serial:
        return [skipped("G2 ART verifier", "set VIOLATV_SERIAL to an x86_64 emulator; gates/emulator.py start")]
    check = ROOT / "patches" / "build" / "layer-check"
    verify = [sys.executable, "-I", str(GATES / "art_verify.py"), serial, str(check / "original.dex")]
    return [
        step("G2 ART verifier: hooked code", verify + [str(check / "hooked.dex"), str(out / "art-hooked")]),
        step("G2 ART verifier: bridged code", verify + [str(check / "bridged.dex"), str(out / "art-bridged")]),
        step("G2 ART verifier rejects broken code", verify + [str(check / "broken.dex"), str(out / "art-broken")],
             expect_failure=True),
    ]


EXTENSION_CLASSES = ROOT / "extensions" / "extension" / "build" / "intermediates" / "javac" / "debug" / "compileDebugJavaWithJavac" / "classes"
TWITCH_APKM = os.environ.get("VIOLATV_TWITCH_APKM", str(ROOT.parent / "violatv-apks" / "twitch" / "twitch-32.2.0-3202006.apkm"))


def app_gates(out, env, gradlew):
    """The gates on the real app: patch Twitch, verify it against the original, check hook entries, launch it."""
    serial = os.environ.get("VIOLATV_SERIAL")
    if not serial or not pathlib.Path(TWITCH_APKM).exists():
        return [skipped("gates on the patched app", "needs VIOLATV_SERIAL and the Twitch APKM (VIOLATV_TWITCH_APKM)")]
    applied = out / "apply"
    results = [step("patch Twitch", [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(applied)], env)]
    if not results[-1]["passed"]:
        return results
    original = out / "original-base.apk"
    with zipfile.ZipFile(TWITCH_APKM) as z, open(original, "wb") as f:
        f.write(z.read("base.apk"))
    patched = str(applied / "patched.apk")
    # The original passed through Morphe with no patch: what Morphe itself changes (merged splits, the
    # signature) is the same on both sides, so G6 and G9 see only ViolaTV's changes.
    resigned = out / "resigned"
    every = out / "apply-all"
    results += [
        step("re-sign the original", [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(resigned),
                                      "--exclusive"], env),
        step("patch Twitch with every patch", [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(every),
                                               "--all"], env),
    ]
    if not all(r["passed"] for r in results):
        return results
    results += [
        step("G9 every manifest change is recorded",
             [sys.executable, "-I", str(GATES / "manifest.py"), str(resigned / "patched.apk"), str(every / "patched.apk"),
              str(out / "manifest")]),
        step("G2 ART verifier: patched Twitch",
             [sys.executable, "-I", str(GATES / "art_verify.py"), serial, str(original), patched, str(out / "art-app")]),
        # G4 and G5 look at the app patched with every patch, so no patch's entries are missed.
        step("G4 hook entries catch everything",
             [gradlew, "--no-daemon", "-q", f"-Djava.io.tmpdir={env['BUILD_TEMP']}", ":patches:entryContract",
              f"-Papk={(every / 'patched.apk').resolve()}", f"-Pentries={(out / 'entries.txt').resolve()}"], env),
        step("G5 no unused extension code",
             [sys.executable, "-I", str(GATES / "unused.py"), str(out / "entries.txt"), str(EXTENSION_CLASSES), str(out / "unused"),
              str(every / "patched.apk")]),
        step("G7 launch (first case)", [sys.executable, "-I", str(GATES / "smoke.py"), serial, patched, str(out / "smoke")]),
        step("B6 every patch, next to the official app",
             [sys.executable, "-I", str(GATES / "smoke.py"), serial, str(every / "patched.apk"), str(out / "smoke-all"),
              "--beside", TWITCH_APKM]),
    ]
    original.unlink()
    results += phone_gates(out, env)
    if os.environ.get("VIOLATV_QUICK"):
        return results + [skipped("G3 and G6", "VIOLATV_QUICK is set")]
    results.append(step("G3 every extension line runs in a test",
                        [sys.executable, "-I", str(GATES / "coverage.py"), serial, TWITCH_APKM, str(out / "coverage")], env))
    # R5: a feature that makes Twitch close at start is found and stopped (gates-only crash patch).
    results.append(step("R5 a crash at start is traced to its feature",
                        [sys.executable, "-I", str(GATES / "crashloop.py"), serial, TWITCH_APKM, str(out / "crashloop")], env))
    results.append(step("G8 every pair of switches, and no method two features change",
                        [sys.executable, "-I", str(GATES / "pairwise.py"), serial, patched, str(out / "pairwise")]))
    # G6 compares with the store's APK itself: with B3 fixing what re-signing breaks (push registration),
    # the patched app with every switch off must look like the official one.
    results.append(step("G6 every switch off looks like the original",
                        [sys.executable, "-I", str(GATES / "offdiff.py"), serial, TWITCH_APKM, patched,
                         str(out / "offdiff")]))
    # G10 needs up to 120 cold starts per app to decide within 3%, so it runs only before a release.
    if not os.environ.get("VIOLATV_RELEASE"):
        return results + [skipped("G10 cold start", "runs before a release: set VIOLATV_RELEASE=1")]
    results.append(step("G10 cold start within 3% of the original",
                        [sys.executable, "-I", str(GATES / "startup_time.py"), serial, str(resigned / "patched.apk"),
                         patched, str(out / "startup")]))
    results.append(step("G12 two clean builds are identical",
                        [sys.executable, "-I", str(GATES / "reproduce.py"), str(out / "reproduce")], env))
    return results


def phone_gates(out, env):
    """G7 signed in: the test phone's clone (signed in with the test account) takes an update of ViolaTV in
    place and opens the signed-in home. Needs VIOLATV_PHONE (serial), VIOLATV_PHONE_KEYSTORE
    ("path|alias|entry password" of the key the clone was signed with) and VIOLATV_PHONE_PACKAGE."""
    serial = os.environ.get("VIOLATV_PHONE")
    keystore = os.environ.get("VIOLATV_PHONE_KEYSTORE")
    package = os.environ.get("VIOLATV_PHONE_PACKAGE", "tv.twitch.android.app.sabopura")
    if not serial or not keystore:
        return [skipped("G7 signed in on the phone", "needs VIOLATV_PHONE and VIOLATV_PHONE_KEYSTORE")]
    adb = str(pathlib.Path(env["ANDROID_HOME"]) / "platform-tools" / "adb")
    activities = subprocess.run([adb, "-s", serial, "shell", "dumpsys", "activity", "activities"],
                                capture_output=True, text=True).stdout
    if "mode=pinned" in activities:  # another app's picture-in-picture window: another thread is testing
        return [skipped("G7 signed in on the phone", "the phone is in use (a picture-in-picture window is open)")]
    lock = ROOT / "build" / "gates" / "phone.lock"
    if lock.exists():  # a measurement (gates/ads_probe.py) holds the phone
        return [skipped("G7 signed in on the phone", f"the phone is in use: {lock.read_text().strip()}")]
    build = out / "apply-phone"
    results = [step("patch Twitch for the phone",
                    [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(build),
                     "-e", "Separate app", "-O", f"packageName={package}"], dict(env, VIOLATV_KEYSTORE=keystore))]
    if results[-1]["passed"]:
        results.append(step("G7 signed in on the phone",
                            [sys.executable, "-I", str(GATES / "smoke.py"), serial, str(build / "patched.apk"),
                             str(out / "smoke-phone"), "--keep-data", "--expect", "ViewerLandingActivity"]))
    return results


if __name__ == "__main__":
    sys.exit(main())
