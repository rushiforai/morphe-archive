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
import emulator  # noqa: E402
import slot  # noqa: E402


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


def fresh_emulator():
    """Restarts this run's emulator if its engine has swollen (gates/emulator.py), while the run holds its slot: a
    release run is hours on one emulator, and one swelled to 128 GB, so the computer ran out of memory and the gates
    after it failed for that alone (2026-12-02). Without the slot, someone else may be using the emulator."""
    serial = os.environ.get("VIOLATV_SERIAL")
    if serial and (slot.holder(serial) or {}).get("pid") == os.getpid():
        emulator.refresh(serial)


def step(name, command, env=None, expect_failure=False):
    """Runs one gate. With [expect_failure] the gate must reject a known-bad input, which proves it still works:
    exit code 1 is its rejection; any other failure (2: nothing was verified, or a crash) is not."""
    fresh_emulator()
    start = time.time()
    result = subprocess.run(command, cwd=ROOT, env=env)
    seconds = round(time.time() - start, 1)
    passed = (result.returncode == 1) if expect_failure else (result.returncode == 0)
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
    # Worktrees share this computer's emulators and phone: a run waits for its emulator's slot (gates/slot.py).
    serial = os.environ.get("VIOLATV_SERIAL")
    if not serial:
        return finish(*gates())
    with slot.held(serial, f"gates in {ROOT}"):
        results, mpp = gates()
    # The release gates that use the emulator for an hour take its slot for one app at a time themselves.
    if not any(r["passed"] is False for r in results):
        results += release_gates(serial)
    return finish(results, mpp)


def gates():
    env = build_env()
    gradlew = str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    results = [
        step("gate tests", [sys.executable, "-I", "-m", "unittest", "discover", "-s", str(GATES / "tests"), "-q"]),
        step("G4 Twitch's code is called once", [sys.executable, "-I", str(GATES / "retry.py"),
                                                 str(ROOT / "extensions" / "extension" / "src" / "main" / "java")]),
        step("F1 no listener skips a frame", [sys.executable, "-I", str(GATES / "predraw.py"),
                                              str(ROOT / "extensions" / "extension" / "src" / "main" / "java")]),
        # D1: an address in the code is on a host the registry lists, never in the clear (QA 1.1.0, R1a).
        step("D1 every address the code names is a listed destination", [sys.executable, "-I", str(GATES / "hosts.py"),
                                                                          str(ROOT / "extensions" / "extension" / "src" / "main" / "java"),
                                                                          str(ROOT / "registry" / "src" / "main" / "kotlin" / "io" / "github" / "sabopura" / "violatv" / "registry" / "Registry.kt")]),
        # T1: a target looked for outside every feature takes the whole patch out when it misses (Q4-2).
        step("T1 targets are looked for only inside features", [sys.executable, "-I", str(GATES / "targets.py"), "sources",
                                                                str(ROOT / "patches" / "src" / "main" / "kotlin")]),
        step("V1 every view hidden by name is in Twitch", [sys.executable, "-I", str(GATES / "view_names.py"),
                                                          str(ROOT / "extensions" / "extension" / "src" / "main" / "java"),
                                                          str(pathlib.Path(TWITCH_APKM).parent),
                                                          str(ROOT / "patches" / "src" / "main" / "kotlin" / "io" / "github" / "sabopura" / "violatv" / "Core.kt")]),
        step("build", [gradlew, "--no-daemon", f"-Djava.io.tmpdir={env['BUILD_TEMP']}", ":registry:test", ":patches:test", ":extensions:extension:testDebugUnitTest", ":extensions:extension:lintDebug", ":patches:toolsClasses", ":patches:twitchVersions", "buildAndroid"], env),
    ]
    mpp = newest_mpp()
    out = ROOT / "build" / "gates"
    if results[-1]["passed"]:
        results += fit_gates(out)
    if results[-1]["passed"] and mpp:
        out = ROOT / "build" / "gates"
        results.append(step("G0 namespace", [sys.executable, "-I", str(GATES / "namespace.py"), str(mpp)]))
        results += art_gates(out)
        results += app_gates(out, env, gradlew)
    return results, mpp


def finish(results, mpp):
    failed = any(r["passed"] is False for r in results)
    incomplete = any(r["passed"] is None for r in results)
    out = ROOT / "build" / "gates"
    out.mkdir(parents=True, exist_ok=True)
    summary = {"passed": not failed and not incomplete, "mpp": mpp.name if mpp else None, "results": results}
    (out / "summary.json").write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    print("ALL GATES", "FAIL" if failed else "INCOMPLETE (not releasable)" if incomplete else "PASS")
    return 1 if failed else 0


def release_gates(serial):
    """S3 and S4, before a release only: every Twitch version on this computer, and the update from the last release."""
    if not os.environ.get("VIOLATV_RELEASE"):
        return [skipped("S3 every Twitch version and S4 the update", "run before a release: set VIOLATV_RELEASE=1")]
    out = ROOT / "build" / "gates"
    env = build_env()
    return [
        step("S3 every Twitch version takes ViolaTV cleanly",
             [sys.executable, "-I", str(GATES / "every_version.py"), str(ROOT / "patches" / "build" / "twitch-versions.json"),
              str(pathlib.Path(TWITCH_APKM).parent), str(out / "every-version"), "--serial", serial], env),
        step("S4 the last release updates to this one and keeps its settings",
             [sys.executable, "-I", str(GATES / "upgrade.py"), serial, TWITCH_APKM, str(out / "upgrade")], env),
    ]


def fit_gates(out):
    """F2: the views NocturneFit fits (InterFitTable) and the cuts it is tested on (inter-fit-cuts.json) are what the
    Twitch versions the patches declare make (gates/inter_fit.py reads their layouts and fonts). That NocturneFit's own
    code fits every one of those cuts is NocturneFitTableTest's, in the build's unit tests above."""
    declared = ROOT / "patches" / "build" / "twitch-versions.json"
    folder = pathlib.Path(TWITCH_APKM).parent
    if not folder.is_dir():
        return [skipped("F2 Twitch's texts fit in Inter", "needs the folder of Twitch APKMs (VIOLATV_TWITCH_APKM)")]
    return [step("F2 Twitch's texts fit in Inter", [sys.executable, "-I", str(GATES / "inter_fit.py"), str(declared), str(folder), str(out / "inter-fit")])]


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
TWITCH_APKM = os.environ.get("VIOLATV_TWITCH_APKM", str(ROOT.parent / "violatv-apks" / "twitch" / "twitch-32.3.0-3203006.apkm"))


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
        # T2: what each feature looks for, against the last release's record (gates/targets).
        step("T2 a released feature takes no new target",
             [sys.executable, "-I", str(GATES / "targets.py"), "check", TWITCH_APKM, str(out / "targets")], env),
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
        # S2: the newest Twitch and the one before, patched as Morphe Manager does, leave out just what Core.kt says.
        step("S2 every declared Twitch version takes its features",
             [sys.executable, "-I", str(GATES / "versions.py"), str(ROOT / "patches" / "build" / "twitch-versions.json"),
              str(pathlib.Path(TWITCH_APKM).parent), str(every / "patched.apk"), str(out / "versions"), "--serial", serial], env),
    ]
    original.unlink()
    # G13: Twitch's real screens, past the start screen, one after another (gates/tour.py). The whole tour in both
    # languages, with more taps, runs before a release.
    tour = [sys.executable, "-I", str(GATES / "tour.py"), serial, patched, str(out / "tour")]
    results.append(step("G13 the tour of Twitch's screens", tour + (["--long"] if os.environ.get("VIOLATV_RELEASE") else [])))
    results += phone_gates(out, env)
    if os.environ.get("VIOLATV_QUICK"):
        return results + [skipped("G3 and G6", "VIOLATV_QUICK is set")]
    results.append(step("G3 every extension line runs in a test",
                        [sys.executable, "-I", str(GATES / "coverage.py"), serial, TWITCH_APKM, str(out / "coverage")], env))
    # R5: a feature that makes Twitch close at start is found and stopped (gates-only crash patch).
    results.append(step("R5 a crash at start is traced to its feature",
                        [sys.executable, "-I", str(GATES / "crashloop.py"), serial, TWITCH_APKM, str(out / "crashloop")], env))
    release = bool(os.environ.get("VIOLATV_RELEASE"))
    # G8: the pairs and the groups of switches that share something start; before a release each setting also opens a
    # stream and is checked there.
    results.append(step("G8 every pair of switches, the groups that share something, and no method two features change",
                        [sys.executable, "-I", str(GATES / "pairwise.py"), serial, patched, str(out / "pairwise")]
                        + (["--tour"] if release else [])))
    # G6 compares with the store's APK itself: with B3 fixing what re-signing breaks (push registration),
    # the patched app with every switch off must look like the official one.
    results.append(step("G6 every switch off looks like the original",
                        [sys.executable, "-I", str(GATES / "offdiff.py"), serial, TWITCH_APKM, patched,
                         str(out / "offdiff")]))
    # The screens past the start screen that the original opens signed out; before a release also the stream's, the
    # video's and the clip's, with each settings page's switches turned on and then off there (gates/offtour.py).
    results.append(step("G6 every switch off looks like the original past the start screen",
                        [sys.executable, "-I", str(GATES / "offtour.py"), serial, TWITCH_APKM, patched,
                         str(out / "offtour"), "--part", "both" if release else "open"]))
    if not release:
        return results + [skipped("G6's own check, P1, G10, G12", "run before a release: set VIOLATV_RELEASE=1")]
    # G6 must reject a build that reaches one more host (it once compared 0 hosts with 0 and passed, GATES-1).
    results.append(step("G6 rejects a build that reaches one more host",
                        [sys.executable, "-I", str(GATES / "hostcanary.py"), serial, TWITCH_APKM, str(out / "hostcanary")],
                        env, expect_failure=True))
    # P1: the patches Morphe Manager lets a viewer leave out, every pair in and out.
    results.append(step("P1 every pair of patches in and out",
                        [sys.executable, "-I", str(GATES / "patchsets.py"), serial, TWITCH_APKM, str(out / "patchsets")], env))
    # G10 needs up to 120 cold starts per app to decide within 3%, so it runs only before a release.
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
    if not slot.take(slot.PHONE, f"G7 from {ROOT}", wait=False):  # a measurement or another worktree holds it
        return [skipped("G7 signed in on the phone", f"the phone is in use: {slot.holder(slot.PHONE)}")]
    try:
        return phone_steps(out, env, serial, keystore, package)
    finally:
        slot.give(slot.PHONE)


def phone_steps(out, env, serial, keystore, package):
    build = out / "apply-phone"
    results = [step("patch Twitch for the phone",
                    [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(build),
                     "-e", "Separate app", "-O", f"packageName={package}"], dict(env, VIOLATV_KEYSTORE=keystore))]
    if results[-1]["passed"]:
        results.append(step("G7 signed in on the phone",
                            [sys.executable, "-I", str(GATES / "smoke.py"), serial, str(build / "patched.apk"),
                             str(out / "smoke-phone"), "--keep-data", "--expect", "ViewerLandingActivity"]))
    if results[-1]["passed"]:
        # The signed-in screens (Following, the own profile, the chat's menus) are where most of the viewer's
        # problems were (2026-11-30). The phone keeps its own list of known failures.
        results.append(step("G13 the tour signed in on the phone",
                            [sys.executable, "-I", str(GATES / "tour.py"), serial, "--package", package, str(out / "tour-phone"),
                             "--signed-in", "--known", str(GATES / "tour_known_phone.txt")]))
    return results


if __name__ == "__main__":
    sys.exit(main())
