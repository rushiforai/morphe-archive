"""Gate P1 (before a release): the patches Morphe Manager lets a viewer leave out work in any combination.

Morphe Manager lists each patch of the patches file with a switch (ViolaTV, Block ads, Appearance, Chat, Danmaku chat,
Third-party emotes, App name and icon, Separate app, Interface, Playback, Privacy, Channel points and Drops). Every pair
of them is put in and left out in all four combinations (gates/pairwise.py's pairwise()), and for each set:

  * Morphe patches Twitch with exactly that set (--exclusive). A patch another one needs comes in with it (Morphe's
    dependsOn): what came in, and what was left out though asked for, is read from the result and the ledger;
  * the patched code verifies as well as the original (gate G2, gates/art_verify.py);
  * the app installs, starts past Twitch's start screen and stays up, with no crash, ANR or verify error, and with
    ViolaTV's start hook run once when the ViolaTV patch is in (none when it is out);
  * with ViolaTV in, the short tour (gates/tour.py Short: Home, a stream, its controls, the chat scrolled back, the
    picture moving, landscape and back, picture in picture and back, a video) shows no problem gates/tour_known.txt
    doesn't list. With ViolaTV or Interface out there is no "Watch without signing in" to turn on, so no stream opens
    signed out: the start is all that is checked.

The patching runs before the emulator is needed; with --slot the emulator's slot is held a set at a time (a set takes up to about 12 minutes).

usage: python -I gates/patchsets.py <serial> <twitch.apkm> <out-dir> [--rows FIRST-LAST] [--slot OWNER] [--no-tour]
       [--also PATCH]  (a patch put in every set, such as the gates-only crash patch with VIOLATV_MPP: a check of P1)
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import json
import os
import pathlib
import queue
import re
import subprocess
import sys
import threading
import time
import zipfile

GATES = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(GATES))
import art_verify  # noqa: E402
import emulator  # noqa: E402
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import pairwise  # noqa: E402
import patch  # noqa: E402
import slot  # noqa: E402
import smoke  # noqa: E402

CORE = "ViolaTV"
SETTLE = 15


def adb(serial, *args, timeout=600):
    return smoke.adb(serial, *args, timeout=timeout)


def sets(names):
    """[(row number, [names put in])]: every pair of patches in all four in/out combinations."""
    return [(n, [name for name, on in zip(names, row) if on]) for n, row in enumerate(pairwise.pairwise(len(names)), 1)]


def build(apkm, out, chosen):
    """Patches Twitch with exactly [chosen]; (patched apk or None, what Morphe says it applied and failed)."""
    args = ["patch.py", str(apkm), str(out), "--exclusive"] + [a for name in chosen for a in ("-e", name)]
    code = patch.main(args)
    result = {}
    if (out / "result.json").exists():
        result = json.loads((out / "result.json").read_text(encoding="utf-8"))
    apk = out / "patched.apk"
    return (apk if code == 0 and apk.exists() else None), result


def missing_core_ledger(chosen, ledger):
    """True when the ViolaTV core patch was requested but the resulting APK carries no ledger."""
    return CORE in chosen and not ledger


def launch(serial, apk, out, core_in):
    """Problems of a fresh install's start: it must get past Twitch's start screen and stay up."""
    package = smoke.package_of(apk)
    adb(serial, "root")  # the tour writes the app's settings, its private data
    adb(serial, "wait-for-device")
    pairwise.standard_screen(serial)
    adb(serial, "uninstall", package)
    if "Success" not in adb(serial, "install", "-r", apk):
        return package, ["the app did not install"]
    adb(serial, "logcat", "-c")
    launcher = adb(serial, "shell", "cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN",
                   "-c", "android.intent.category.LAUNCHER", package).strip().splitlines()[-1]
    adb(serial, "shell", "am", "start", "--activity-clear-task", "-a", "android.intent.action.MAIN",
        "-c", "android.intent.category.LAUNCHER", "-n", launcher)
    # Poll once the app is in front and ViolaTV logged its start (when core_in), min 5 s up to SETTLE=15 s.
    deadline = time.time() + SETTLE
    time.sleep(5)
    log, focus = "", ""
    while True:
        log = adb(serial, "logcat", "-d")
        focus = next((l for l in adb(serial, "shell", "dumpsys", "window").splitlines() if "mCurrentFocus" in l), "")
        started_ok = (not core_in) or (f"I ViolaTV : started in {package};" in log)
        crashed = "FATAL EXCEPTION" in log or "VerifyError" in log
        if crashed or (started_ok and package in focus) or time.time() >= deadline:
            break
        time.sleep(1.5)
    if package in focus and "FATAL EXCEPTION" not in log:
        time.sleep(1.5)
        log = adb(serial, "logcat", "-d")
        focus = next((l for l in adb(serial, "shell", "dumpsys", "window").splitlines() if "mCurrentFocus" in l), "")
    (out / "start.log").write_text(log, encoding="utf-8")
    problems = []
    if not adb(serial, "shell", "pidof", package).strip():
        problems.append(f"{package} is not running")
    started = sum(f"I ViolaTV : started in {package};" in line for line in log.splitlines())
    if started != (1 if core_in else 0):
        problems.append(f"ViolaTV's start hook ran {started} times (the ViolaTV patch is {'in' if core_in else 'out'})")
    problems += [line.strip()[:240] for line in log.splitlines()
                 if "FATAL EXCEPTION" in line or "VerifyError" in line or f"ANR in {package}" in line][:5]
    problems += [line.strip()[:240] for line in log.splitlines() if re.search(r" E ViolaTV\s*: [a-z]+\.[a-z0-9_]+ failed", line)][:5]
    if package not in focus:
        problems.append(f"the app is not in front: {focus.strip()[:160]}")
    return package, problems


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial", help="one emulator serial, or comma-separated serials for parallel workers")
    parser.add_argument("apkm")
    parser.add_argument("out")
    parser.add_argument("--rows")
    parser.add_argument("--slot")
    parser.add_argument("--no-tour", action="store_true")
    parser.add_argument("--also", action="append", default=[], help="a patch put in every set (a check of the gate)")
    a = parser.parse_args(argv[1:])
    serials = [s.strip() for s in a.serial.split(",") if s.strip()]
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    for s in serials:
        if not pairwise.online(s):
            print(f"P1: no device {s}, so nothing was tried")
            return 2
    mpp = os.environ.get("VIOLATV_MPP") or str(patch.newest_mpp())
    names = [n for n in patch.patch_names(mpp) if not n.startswith("ViolaTV gates")]
    if len(names) < 2:
        print(f"P1 found {len(names)} patches in {mpp}: nothing to combine")
        return 2
    rows = sets(names)
    first, last = (int(v) for v in a.rows.split("-")) if a.rows else (1, len(rows))
    rows = [(n, chosen) for n, chosen in rows if first <= n <= last]
    print(f"patches: {len(names)} ({', '.join(names)}); sets: {len(pairwise.pairwise(len(names)))}"
          + (f"; workers: {len(serials)}" if len(serials) > 1 else ""), flush=True)
    original = out / "original-base.apk"
    with zipfile.ZipFile(a.apkm) as z:
        original.write_bytes(z.read("base.apk"))
    art_cache = out / "art-original-cache"
    import tour
    direct_channel, direct_vod = (None, None) if a.no_tour else tour.public_live_target()

    # Producer-consumer pipeline: patch all sets concurrently on CPU (up to 6 parallel Morphe processes)
    # while emulator workers immediately pick up ready APKs for G2 + launch + tour.Short!
    ready_q = queue.Queue()
    results = []
    lock = threading.Lock()
    patch_workers = min(6, max(1, len(rows)))

    def produce(n, chosen):
        folder = out / f"set-{n:02d}"
        apk, result = build(a.apkm, folder, chosen + a.also)
        ready_q.put((n, chosen, folder, apk, result))

    def producer_thread():
        try:
            with ThreadPoolExecutor(max_workers=patch_workers) as pool:
                futs = [pool.submit(produce, n, chosen) for n, chosen in rows]
                for fut in futs:
                    fut.result()
        finally:
            for _ in serials:
                ready_q.put(None)

    def consume(serial):
        turns = slot.Turns(serial if a.slot else None, a.slot)
        try:
            while True:
                item = ready_q.get()
                if item is None:
                    break
                n, chosen, folder, apk, result = item
                record = {"set": n, "asked": chosen, "problems": []}
                if apk is None:
                    record["problems"].append(f"Morphe did not patch: {json.dumps(result)[:300]}")
                else:
                    ledger = smoke.ledger(apk)
                    features = set(ledger.get("applied", {}))
                    core_in = "core.settings" in features
                    record.update(applied=result.get("appliedPatches", []), failed=result.get("failedPatches", []),
                                  features=len(features), coreIn=core_in, leftOut=sorted(ledger.get("skipped", {})))
                    if record["failed"]:
                        record["problems"].append(f"Morphe failed to apply: {record['failed']}")
                    if core_in and CORE not in chosen:
                        record["note"] = "the ViolaTV patch came in as another patch's dependency"
                    if missing_core_ledger(chosen, ledger):
                        record["problems"].append("ViolaTV patch was requested but the patched app holds no ledger (Applied.json)")
                    record["problems"] += smoke.left_out(ledger) if ledger else []
                    with turns.turn():
                        emulator.refresh(serial)
                        verify = subprocess.run([sys.executable, "-I", str(GATES / "art_verify.py"), serial,
                                                 str(original), str(apk), str(folder / "art"),
                                                 "--original-cache", str(art_cache)],
                                                capture_output=True, text=True, encoding="utf-8", errors="replace")
                        (folder / "art.log").write_text(verify.stdout + verify.stderr, encoding="utf-8")
                        if verify.returncode != 0:
                            record["problems"].append(f"G2 exit {verify.returncode}: {verify.stdout.strip().splitlines()[-1:] }")
                        package, started = launch(serial, apk, folder, core_in)
                        record["problems"] += started
                        if not started and core_in and pairwise.SIGNED_OUT not in features:
                            record["tour"] = "not run: without the Interface patch there is no Watch without signing in, so no stream opens signed out"
                        elif not started and core_in and not a.no_tour:
                            on = (tour.defaults()[0] & features) | {pairwise.SIGNED_OUT}
                            keys = pairwise.switches()
                            present = [k for k in keys if k in features]
                            adb(serial, "shell", "am", "force-stop", package)
                            if pairwise.write_settings(serial, present, [k in on for k in present], folder, package):
                                checker = tour.Short(serial, apk, folder / "tour", package,
                                                     direct_channel=direct_channel, direct_vod=direct_vod)
                                record["problems"] += checker.check("tour", on, more=True)
                            else:
                                record["problems"].append("could not write the settings for the tour")
                        adb(serial, "uninstall", package)
                with lock:
                    results.append(record)
                    results.sort(key=lambda r: r["set"])
                    print(f"set {n} ({', '.join(chosen) or 'none'}): {'ok' if not record['problems'] else '; '.join(record['problems'])}"
                          + (f"  [{record['note']}]" if record.get("note") else ""), flush=True)
                    (out / "results.json").write_text(json.dumps({"patches": names, "results": results}, indent=2) + "\n", encoding="utf-8")
        finally:
            turns.close()

    # Start CPU patching immediately while pre-warming the cached original dex2oat once on serials[0].
    prod = threading.Thread(target=producer_thread, daemon=True)
    prod.start()
    if rows:
        warm = out / "art-warm"
        warm.mkdir(parents=True, exist_ok=True)
        try:
            art_verify.verify_original_cached(serials[0], str(original), warm, str(art_cache))
        except SystemExit:
            pass
    if len(serials) == 1:
        consume(serials[0])
    else:
        with ThreadPoolExecutor(max_workers=len(serials)) as pool:
            futs = [pool.submit(consume, s) for s in serials]
            for fut in futs:
                fut.result()
    prod.join()
    failures = sum(bool(r["problems"]) for r in results)
    original.unlink()
    print("P1", "FAIL" if failures else "PASS", failures)
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
