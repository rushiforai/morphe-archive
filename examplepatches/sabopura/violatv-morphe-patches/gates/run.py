"""Builds ViolaTV and runs quality gates. A release is allowed only when `--mode release` (or VIOLATV_RELEASE=1) exits 0.

usage: python -I gates/run.py [--mode bump|feature|default|release] [--pages page1,page2]
  --mode bump    : fast (~5 min) Twitch version upgrade check (all static/ART/OFFGUARD/S2/smoke + short UI tour)
  --mode feature : incremental (~10-15 min) feature check (bump + G8 startup/overlap + G6 offdiff/offtour)
  --mode default : standard daily run (default when neither --mode nor VIOLATV_RELEASE is set)
  --mode release : full release gates (same as VIOLATV_RELEASE=1)
Each gate prints its own verdict; the summary is written to build/gates/summary.json.
Environment overrides: JAVA_HOME, ANDROID_HOME, GRADLE_USER_HOME, BUILD_TEMP, GITHUB_ACTOR, GITHUB_TOKEN,
VIOLATV_MODE, VIOLATV_PAGES, VIOLATV_RELEASE, VIOLATV_SERIAL, VIOLATV_SERIALS.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import contextlib
import json
import os
import pathlib
import subprocess
import sys
import threading
import time
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
GATES = ROOT / "gates"
sys.path.insert(0, str(GATES))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import emulator  # noqa: E402
import slot  # noqa: E402

_PRINT_LOCK = threading.Lock()
_IN_PARALLEL = threading.local()
MODES = ("bump", "feature", "default", "release")
GATE_EMULATORS = ("emulator-5578", "emulator-5580")


def run_mode(explicit=None):
    """Resolves the gate mode: CLI --mode > VIOLATV_MODE > VIOLATV_RELEASE (release) > default."""
    raw = (explicit or os.environ.get("VIOLATV_MODE") or "").strip().lower()
    if raw:
        if raw not in MODES:
            raise ValueError(f"unknown mode {raw!r}; expected one of {', '.join(MODES)}")
        return raw
    return "release" if os.environ.get("VIOLATV_RELEASE") else "default"


def all_serials():
    """Emulator serials for this run: VIOLATV_SERIALS (comma-separated) or VIOLATV_SERIAL (single or comma-separated)."""
    raw = os.environ.get("VIOLATV_SERIALS") or os.environ.get("VIOLATV_SERIAL") or ""
    return [s.strip() for s in raw.split(",") if s.strip()]


def discover_serials():
    """Resolves emulator serials for main(): honors VIOLATV_SERIALS verbatim when set; otherwise starts with
    VIOLATV_SERIAL (if set) and auto-adds any booted, currently-free dedicated gate emulator (5578 / 5580),
    never touching emulators belonging to other projects."""
    explicit_multi = (os.environ.get("VIOLATV_SERIALS") or "").strip()
    if explicit_multi:
        return [s.strip() for s in explicit_multi.split(",") if s.strip()]
    chosen = all_serials()
    if chosen and not all(s in GATE_EMULATORS for s in chosen):
        return chosen
    for candidate in GATE_EMULATORS:
        if candidate in chosen:
            continue
        held = slot.holder(candidate)
        free = (held is None or held.get("pid") == os.getpid() or slot.left_behind(held)) and slot.first_in_line(candidate, None)
        if free and emulator.booted(candidate):
            chosen.append(candidate)
    return chosen


def art_cache_dir(env=None):
    base = (env or os.environ).get("BUILD_TEMP", str(ROOT / "build" / "tmp"))
    return str(pathlib.Path(base) / "violatv-art-cache")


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
    """Restarts this run's emulator(s) if swollen (gates/emulator.py), while the run holds their slot: a
    release run is long on one emulator, and one swelled to 128 GB, so the computer ran out of memory and the gates
    after it failed for that alone (2026-12-02). Without the slot, someone else may be using the emulator."""
    for serial in all_serials():
        if (slot.holder(serial) or {}).get("pid") == os.getpid():
            emulator.refresh(serial)


def step(name, command, env=None, expect_failure=False):
    """Runs one gate. With [expect_failure] the gate must reject a known-bad input, which proves it still works:
    exit code 1 is its rejection; any other failure (2: nothing was verified, or a crash) is not."""
    if not getattr(_IN_PARALLEL, "active", False):
        fresh_emulator()
    start = time.time()
    result = subprocess.run(command, cwd=ROOT, env=env)
    seconds = round(time.time() - start, 1)
    passed = (result.returncode == 1) if expect_failure else (result.returncode == 0)
    with _PRINT_LOCK:
        print(f"== {name}: {'PASS' if passed else 'FAIL'} ({seconds}s)", flush=True)
    return {"gate": name, "passed": passed, "seconds": seconds}


def parallel_steps(specs):
    """Runs independent gate specs [(name, command, env, expect_failure), ...] concurrently, preserving order."""
    if len(specs) <= 1:
        return [step(n, c, e, ef) for n, c, e, ef in specs]
    fresh_emulator()

    def run_one(n, c, e, ef):
        _IN_PARALLEL.active = True
        try:
            return step(n, c, e, ef)
        finally:
            _IN_PARALLEL.active = False

    with ThreadPoolExecutor(max_workers=len(specs)) as pool:
        futs = [pool.submit(run_one, n, c, e, ef) for n, c, e, ef in specs]
        return [f.result() for f in futs]


def skipped(name, reason):
    with _PRINT_LOCK:
        print(f"== {name}: SKIPPED ({reason})", flush=True)
    return {"gate": name, "passed": None, "reason": reason}


def newest_mpp():
    mpps = [p for p in (ROOT / "patches" / "build" / "libs").glob("patches-*.mpp")
            if not p.name.endswith(("-sources.mpp", "-javadoc.mpp"))]
    return max(mpps, key=lambda p: p.stat().st_mtime) if mpps else None


def main(argv=None):
    parser = argparse.ArgumentParser(description="Builds ViolaTV and runs quality gates.")
    parser.add_argument("--mode", choices=MODES, default=None,
                        help="bump (fast Twitch version check), feature (incremental check), default, or release")
    parser.add_argument("--pages", default=None,
                        help="comma-separated settings pages for feature mode G6 offtour --part watch (e.g. danmaku,chat)")
    args = parser.parse_args(argv)
    mode = run_mode(args.mode)
    pages = args.pages if args.pages is not None else os.environ.get("VIOLATV_PAGES")
    # Worktrees share this computer's emulators and phone: a run waits for its emulator slot(s) (gates/slot.py).
    serials = discover_serials()
    if not serials:
        return finish(*gates(mode=mode, pages=pages), mode=mode)
    saved_serials = os.environ.get("VIOLATV_SERIALS")
    os.environ["VIOLATV_SERIALS"] = ",".join(serials)
    try:
        with contextlib.ExitStack() as stack:
            for serial in serials:
                stack.enter_context(slot.held(serial, f"gates in {ROOT}"))
            results, mpp = gates(mode=mode, pages=pages)
        # The release gates take each emulator's slot per version themselves.
        if not any(r["passed"] is False for r in results):
            results += release_gates(",".join(serials), mode=mode)
    finally:
        if saved_serials is None:
            os.environ.pop("VIOLATV_SERIALS", None)
        else:
            os.environ["VIOLATV_SERIALS"] = saved_serials
    return finish(results, mpp, mode=mode)


def gates(mode=None, pages=None):
    mode = run_mode(mode)
    env = build_env()
    gradlew = str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    out = ROOT / "build" / "gates"
    core_kt = str(ROOT / "patches" / "src" / "main" / "kotlin" / "io" / "github" / "sabopura" / "violatv" / "Core.kt")
    java_src = str(ROOT / "extensions" / "extension" / "src" / "main" / "java")
    static_and_build = [
        ("gate tests", [sys.executable, "-I", "-m", "unittest", "discover", "-s", str(GATES / "tests"), "-q"], None, False),
        ("G4 Twitch's code is called once", [sys.executable, "-I", str(GATES / "retry.py"), java_src], None, False),
        ("F1 no listener skips a frame", [sys.executable, "-I", str(GATES / "predraw.py"), java_src], None, False),
        ("D1 every address the code names is a listed destination", [sys.executable, "-I", str(GATES / "hosts.py"),
                                                                     java_src,
                                                                     str(ROOT / "registry" / "src" / "main" / "kotlin" / "io" / "github" / "sabopura" / "violatv" / "registry" / "Registry.kt")], None, False),
        ("T1 targets are looked for only inside features", [sys.executable, "-I", str(GATES / "targets.py"), "sources",
                                                            str(ROOT / "patches" / "src" / "main" / "kotlin")], None, False),
        ("V1 every view hidden by name is in Twitch", [sys.executable, "-I", str(GATES / "view_names.py"),
                                                       java_src, str(pathlib.Path(TWITCH_APKM).parent), core_kt], None, False),
        ("SITES no static view leaks and every connection has timeouts", [sys.executable, "-I", str(GATES / "sites.py"), "--check"], None, False),
        ("SHAPES every Twitch name ViolaTV uses is in every declared version", [sys.executable, "-I", str(GATES / "shapes.py"),
                                                                                str(pathlib.Path(TWITCH_APKM).parent), str(out / "shapes"), "--check", core_kt], env, False),
        ("G15 native library ELF 16KB alignment and symbol hygiene", [sys.executable, "-I", str(GATES / "native_lib.py"), "--check"], None, False),
        ("build", [gradlew, "--no-daemon", f"-Djava.io.tmpdir={env['BUILD_TEMP']}", ":registry:test", ":patches:test",
                   ":extensions:extension:testDebugUnitTest", ":extensions:extension:lintDebug", ":patches:toolsClasses",
                   ":patches:twitchVersions", "buildAndroid"], env, False),
    ]
    results = parallel_steps(static_and_build)
    build_passed = results[-1]["passed"]
    mpp = newest_mpp()
    if build_passed and mpp:
        # Overlap F2 (CPU) + G0 (CPU) + ART layer checks (device) concurrently before proceeding into app_gates.
        fresh_emulator()

        def run_cpu_checks():
            _IN_PARALLEL.active = True
            try:
                return fit_gates(out) + [step("G0 namespace", [sys.executable, "-I", str(GATES / "namespace.py"), str(mpp)])]
            finally:
                _IN_PARALLEL.active = False

        def run_art_checks():
            _IN_PARALLEL.active = True
            try:
                return art_gates(out)
            finally:
                _IN_PARALLEL.active = False

        with ThreadPoolExecutor(max_workers=2) as pool:
            cpu_fut = pool.submit(run_cpu_checks)
            art_fut = pool.submit(run_art_checks)
            results += cpu_fut.result() + art_fut.result()
        results += app_gates(out, env, gradlew, mode=mode, pages=pages)
    elif build_passed:
        results += fit_gates(out)
    return results, mpp


def finish(results, mpp, mode="default"):
    failed = any(r["passed"] is False for r in results)
    incomplete = any(r["passed"] is None for r in results)
    out = ROOT / "build" / "gates"
    out.mkdir(parents=True, exist_ok=True)
    summary = {"mode": mode, "passed": not failed and not incomplete, "mpp": mpp.name if mpp else None, "results": results}
    (out / "summary.json").write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    print("ALL GATES", "FAIL" if failed else "INCOMPLETE (not releasable)" if incomplete else "PASS")
    return 1 if failed else 0


def release_gates(serial, mode=None):
    """S3 and S4, before a release only: every Twitch version on this computer, and the update from the last release."""
    mode = run_mode(mode)
    if mode != "release":
        reason = "run before a release: set VIOLATV_RELEASE=1 or --mode release" if mode == "default" else f"{mode} mode (run --mode release before a release)"
        return [skipped("S3 every Twitch version and S4 the update", reason)]
    out = ROOT / "build" / "gates"
    env = build_env()
    primary = serial.split(",")[0].strip()
    return [
        step("S3 every Twitch version takes ViolaTV cleanly",
             [sys.executable, "-I", str(GATES / "every_version.py"), str(ROOT / "patches" / "build" / "twitch-versions.json"),
              str(pathlib.Path(TWITCH_APKM).parent), str(out / "every-version"), "--serial", serial], env),
        step("S4 the last release updates to this one and keeps its settings",
             [sys.executable, "-I", str(GATES / "upgrade.py"), primary, TWITCH_APKM, str(out / "upgrade")], env),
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
    serials = all_serials()
    if not serials:
        return [skipped("G2 ART verifier", "set VIOLATV_SERIAL to an x86_64 emulator; gates/emulator.py start")]
    serial = serials[0]
    serial2 = serials[1] if len(serials) > 1 else None
    check = ROOT / "patches" / "build" / "layer-check"
    cache = ["--original-cache", art_cache_dir()]
    verify = [sys.executable, "-I", str(GATES / "art_verify.py"), serial, str(check / "original.dex")]
    first = step("G2 ART verifier: hooked code", verify + [str(check / "hooked.dex"), str(out / "art-hooked")] + cache)
    if serial2:
        verify2 = [sys.executable, "-I", str(GATES / "art_verify.py"), serial2, str(check / "original.dex")]
        return [first] + parallel_steps([
            ("G2 ART verifier: bridged code", verify + [str(check / "bridged.dex"), str(out / "art-bridged")] + cache, None, False),
            ("G2 ART verifier rejects broken code", verify2 + [str(check / "broken.dex"), str(out / "art-broken")] + cache, None, True),
        ])
    return [
        first,
        step("G2 ART verifier: bridged code", verify + [str(check / "bridged.dex"), str(out / "art-bridged")] + cache),
        step("G2 ART verifier rejects broken code", verify + [str(check / "broken.dex"), str(out / "art-broken")] + cache,
             expect_failure=True),
    ]


EXTENSION_CLASSES = ROOT / "extensions" / "extension" / "build" / "intermediates" / "javac" / "debug" / "compileDebugJavaWithJavac" / "classes"
TWITCH_APKM = os.environ.get("VIOLATV_TWITCH_APKM", str(ROOT.parent / "violatv-apks" / "twitch" / "twitch-32.3.0-3203006.apkm"))


def app_gates(out, env, gradlew, mode=None, pages=None):
    """The gates on the real app: patch Twitch, verify it against the original, check hook entries, launch it."""
    mode = run_mode(mode)
    serials = all_serials()
    if not serials or not pathlib.Path(TWITCH_APKM).exists():
        return [skipped("gates on the patched app", "needs VIOLATV_SERIAL and the Twitch APKM (VIOLATV_TWITCH_APKM)")]
    serial = serials[0]
    serial2 = serials[1] if len(serials) > 1 else None
    serial_arg = ",".join(serials)
    java_src = str(ROOT / "extensions" / "extension" / "src" / "main" / "java")
    applied = out / "apply"
    resigned = out / "resigned"
    every = out / "apply-all"
    # Patch all 4 CPU-bound Morphe variants (default, resigned, --all, T2 targets) in parallel!
    results = parallel_steps([
        ("patch Twitch", [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(applied)], env, False),
        ("re-sign the original", [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(resigned), "--exclusive"], env, False),
        ("patch Twitch with every patch", [sys.executable, "-I", str(GATES / "patch.py"), TWITCH_APKM, str(every), "--all"], env, False),
        ("T2 a released feature takes no new target", [sys.executable, "-I", str(GATES / "targets.py"), "check", TWITCH_APKM, str(out / "targets")], env, False),
    ])
    if not all(r["passed"] for r in results[:3]):
        return results
    original = out / "original-base.apk"
    with zipfile.ZipFile(TWITCH_APKM) as z, open(original, "wb") as f:
        f.write(z.read("base.apk"))
    patched = str(applied / "patched.apk")
    # Static APK checks + ART verify + launch checks overlapped across CPU and emulator(s).
    g9_spec = ("G9 every manifest change is recorded",
               [sys.executable, "-I", str(GATES / "manifest.py"), str(resigned / "patched.apk"), str(every / "patched.apk"), str(out / "manifest")],
               None, False)
    g15_apk_spec = ("G15 patched APK native library STORED and 16KB aligned",
                    [sys.executable, "-I", str(GATES / "native_lib.py"), "--apk", str(every / "patched.apk")],
                    None, False)
    g2_spec = ("G2 ART verifier: patched Twitch",
               [sys.executable, "-I", str(GATES / "art_verify.py"), serial, str(original), patched, str(out / "art-app"),
                "--original-cache", art_cache_dir(env)],
               None, False)
    g4_spec = ("G4 hook entries catch everything",
               [gradlew, "--no-daemon", "-q", f"-Djava.io.tmpdir={env['BUILD_TEMP']}", ":patches:entryContract",
                f"-Papk={(every / 'patched.apk').resolve()}", f"-Pentries={(out / 'entries.txt').resolve()}"],
               env, False)
    offguard_spec = ("OFFGUARD every hook entry checks its switch",
                     [sys.executable, "-I", str(GATES / "offguard.py"), str(out / "entries.txt"), java_src],
                     None, False)
    g5_spec = ("G5 no unused extension code",
               [sys.executable, "-I", str(GATES / "unused.py"), str(out / "entries.txt"), str(EXTENSION_CLASSES), str(out / "unused"),
                str(every / "patched.apk")], None, False)
    if serial2:
        b6_spec = ("B6 every patch, next to the official app",
                   [sys.executable, "-I", str(GATES / "smoke.py"), serial2, str(every / "patched.apk"), str(out / "smoke-all"),
                    "--beside", TWITCH_APKM], None, False)
        results += parallel_steps([g9_spec, g15_apk_spec, g2_spec, g4_spec, b6_spec])
        g7_spec = ("G7 launch (first case)", [sys.executable, "-I", str(GATES / "smoke.py"), serial, patched, str(out / "smoke")], None, False)
        s2_spec = ("S2 every declared Twitch version takes its features",
                   [sys.executable, "-I", str(GATES / "versions.py"), str(ROOT / "patches" / "build" / "twitch-versions.json"),
                    str(pathlib.Path(TWITCH_APKM).parent), str(every / "patched.apk"), str(out / "versions"), "--serial", serial2], env, False)
        results += parallel_steps([offguard_spec, g5_spec, g7_spec, s2_spec])
    else:
        results += parallel_steps([g9_spec, g15_apk_spec, g2_spec, g4_spec])
        results += parallel_steps([offguard_spec, g5_spec])
        results += [
            step("G7 launch (first case)", [sys.executable, "-I", str(GATES / "smoke.py"), serial, patched, str(out / "smoke")]),
            step("B6 every patch, next to the official app",
                 [sys.executable, "-I", str(GATES / "smoke.py"), serial, str(every / "patched.apk"), str(out / "smoke-all"),
                  "--beside", TWITCH_APKM]),
            step("S2 every declared Twitch version takes its features",
                 [sys.executable, "-I", str(GATES / "versions.py"), str(ROOT / "patches" / "build" / "twitch-versions.json"),
                  str(pathlib.Path(TWITCH_APKM).parent), str(every / "patched.apk"), str(out / "versions"), "--serial", serial], env),
        ]
    original.unlink()
    release = mode == "release"
    short_tour = mode in ("bump", "feature")
    # G13: runs en + ja in parallel across 2 emulators when both are given; --short runs a ~2 min sanity tour in en.
    tour_flags = ["--long"] if release else (["--short"] if short_tour else [])
    offdiff_single = [sys.executable, "-I", str(GATES / "offdiff.py"), serial, TWITCH_APKM, patched, str(out / "offdiff")]
    offdiff_sharded = [sys.executable, "-I", str(GATES / "offdiff.py"), serial_arg, TWITCH_APKM, patched, str(out / "offdiff")]
    if mode == "feature" and serial2:
        # Run G8 pairwise first while Wi-Fi is uninterrupted, then overlap 1-emulator G13 --short (en) on serial 0
        # with G6 offdiff on serial 1, then run G6 offtour across both emulators.
        g8_cmd = [sys.executable, "-I", str(GATES / "pairwise.py"), serial_arg, patched, str(out / "pairwise")]
        results.append(step("G8 every pair of switches, the groups that share something, and no method two features change", g8_cmd))
        results += parallel_steps([
            ("G13 the tour of Twitch's screens",
             [sys.executable, "-I", str(GATES / "tour.py"), serial, patched, str(out / "tour")] + tour_flags, None, False),
            ("G6 every switch off looks like the original",
             [sys.executable, "-I", str(GATES / "offdiff.py"), serial2, TWITCH_APKM, patched, str(out / "offdiff")], None, False),
        ])
        results += phone_gates(out, env)
        page_list = [p.strip() for p in (pages or "").split(",") if p.strip()]
        offtour_tail = ["--part", "watch", "--pages", ",".join(page_list)] if page_list else ["--part", "open"]
        results.append(step("G6 every switch off looks like the original past the start screen",
                            [sys.executable, "-I", str(GATES / "offtour.py"), serial_arg, TWITCH_APKM, patched, str(out / "offtour")] + offtour_tail))
        return results + [skipped("G3, R5, G6's own check, P1, G10, G12", "feature mode (run --mode release before a release)")]
    tour_cmd = [sys.executable, "-I", str(GATES / "tour.py"), serial_arg, patched, str(out / "tour")] + tour_flags
    results.append(step("G13 the tour of Twitch's screens", tour_cmd))
    results += phone_gates(out, env)
    if mode == "bump":
        return results + [skipped("G3, R5, G8, G6, P1, G10, G12", "bump mode (fast Twitch version check)")]
    if mode == "feature":
        g8_cmd = [sys.executable, "-I", str(GATES / "pairwise.py"), serial_arg, patched, str(out / "pairwise")]
        results.append(step("G8 every pair of switches, the groups that share something, and no method two features change", g8_cmd))
        page_list = [p.strip() for p in (pages or "").split(",") if p.strip()]
        offtour_tail = ["--part", "watch", "--pages", ",".join(page_list)] if page_list else ["--part", "open"]
        results.append(step("G6 every switch off looks like the original", offdiff_sharded))
        results.append(step("G6 every switch off looks like the original past the start screen",
                            [sys.executable, "-I", str(GATES / "offtour.py"), serial_arg, TWITCH_APKM, patched, str(out / "offtour")] + offtour_tail))
        return results + [skipped("G3, R5, G6's own check, P1, G10, G12", "feature mode (run --mode release before a release)")]
    if os.environ.get("VIOLATV_QUICK"):
        return results + [skipped("G3 and G6", "VIOLATV_QUICK is set")]
    cov_cmd = [sys.executable, "-I", str(GATES / "coverage.py"), serial, TWITCH_APKM, str(out / "coverage")]
    crash_cmd = [sys.executable, "-I", str(GATES / "crashloop.py"), serial2 or serial, TWITCH_APKM, str(out / "crashloop")]
    g8_cmd = [sys.executable, "-I", str(GATES / "pairwise.py"), serial_arg, patched, str(out / "pairwise")] + (["--tour"] if release else [])
    offtour_cmd = [sys.executable, "-I", str(GATES / "offtour.py"), serial_arg, TWITCH_APKM, patched,
                   str(out / "offtour"), "--part", "both" if release else "open"]
    if serial2:
        # G3 coverage on serial 0 || R5 crashloop on serial 1
        results += parallel_steps([
            ("G3 every extension line runs in a test", cov_cmd, env, False),
            ("R5 a crash at start is traced to its feature", crash_cmd, env, False),
        ])
    else:
        results.append(step("G3 every extension line runs in a test", cov_cmd, env))
        results.append(step("R5 a crash at start is traced to its feature", crash_cmd, env))
    results.append(step("G8 every pair of switches, the groups that share something, and no method two features change", g8_cmd))
    if not release:
        if serial2:
            results += parallel_steps([
                ("G6 every switch off looks like the original", offdiff_single, None, False),
                ("G6 every switch off looks like the original past the start screen",
                 [sys.executable, "-I", str(GATES / "offtour.py"), serial2, TWITCH_APKM, patched, str(out / "offtour"), "--part", "open"],
                 None, False),
            ])
        else:
            results.append(step("G6 every switch off looks like the original", offdiff_sharded))
            results.append(step("G6 every switch off looks like the original past the start screen", offtour_cmd))
        return results + [skipped("G6's own check, P1, G10, G12", "run before a release: set VIOLATV_RELEASE=1")]
    # Release mode: G6 offtour --part both uses both emulators internally, then offdiff || G10, hostcanary || G12, then P1 on both emulators.
    results.append(step("G6 every switch off looks like the original past the start screen", offtour_cmd))
    hostcanary_cmd = [sys.executable, "-I", str(GATES / "hostcanary.py"), serial_arg, TWITCH_APKM, str(out / "hostcanary")]
    p1_cmd = [sys.executable, "-I", str(GATES / "patchsets.py"), serial_arg, TWITCH_APKM, str(out / "patchsets")]
    startup_cmd = [sys.executable, "-I", str(GATES / "startup_time.py"), serial2 or serial, str(resigned / "patched.apk"),
                   patched, str(out / "startup")]
    repro_cmd = [sys.executable, "-I", str(GATES / "reproduce.py"), str(out / "reproduce")]
    if serial2:
        results += parallel_steps([
            ("G6 every switch off looks like the original", offdiff_single, None, False),
            ("G10 cold start within 3% of the original", startup_cmd, None, False),
        ])
        results += parallel_steps([
            ("G6 rejects a build that reaches one more host", hostcanary_cmd, env, True),
            ("G12 two clean builds are identical", repro_cmd, env, False),
        ])
        results.append(step("P1 every pair of patches in and out", p1_cmd, env))
    else:
        results.append(step("G6 every switch off looks like the original", offdiff_sharded))
        results.append(step("G6 rejects a build that reaches one more host", hostcanary_cmd, env, expect_failure=True))
        results.append(step("P1 every pair of patches in and out", p1_cmd, env))
        results.append(step("G10 cold start within 3% of the original", startup_cmd))
        results.append(step("G12 two clean builds are identical", repro_cmd, env))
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
