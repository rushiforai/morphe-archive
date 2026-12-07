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
import json
import os
import pathlib
import re
import subprocess
import sys
import time
import zipfile

GATES = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(GATES))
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


def launch(serial, apk, out, core_in):
    """Problems of a fresh install's start: it must get past Twitch's start screen and stay up."""
    package = smoke.package_of(apk)
    adb(serial, "root")  # the tour writes the app's settings, its private data
    pairwise.standard_screen(serial)
    adb(serial, "wait-for-device")
    adb(serial, "uninstall", package)
    if "Success" not in adb(serial, "install", "-r", apk):
        return package, ["the app did not install"]
    adb(serial, "logcat", "-c")
    launcher = adb(serial, "shell", "cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN",
                   "-c", "android.intent.category.LAUNCHER", package).strip().splitlines()[-1]
    adb(serial, "shell", "am", "start", "--activity-clear-task", "-a", "android.intent.action.MAIN",
        "-c", "android.intent.category.LAUNCHER", "-n", launcher)
    time.sleep(SETTLE)
    log = adb(serial, "logcat", "-d")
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
    focus = next((l for l in adb(serial, "shell", "dumpsys", "window").splitlines() if "mCurrentFocus" in l), "")
    if package not in focus:
        problems.append(f"the app is not in front: {focus.strip()[:160]}")
    return package, problems


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("apkm")
    parser.add_argument("out")
    parser.add_argument("--rows")
    parser.add_argument("--slot")
    parser.add_argument("--no-tour", action="store_true")
    parser.add_argument("--also", action="append", default=[], help="a patch put in every set (a check of the gate)")
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    if not pairwise.online(a.serial):
        print(f"P1: no device {a.serial}, so nothing was tried")
        return 2
    mpp = os.environ.get("VIOLATV_MPP") or str(patch.newest_mpp())
    names = [n for n in patch.patch_names(mpp) if not n.startswith("ViolaTV gates")]
    if len(names) < 2:
        print(f"P1 found {len(names)} patches in {mpp}: nothing to combine")
        return 2
    rows = sets(names)
    first, last = (int(v) for v in a.rows.split("-")) if a.rows else (1, len(rows))
    rows = [(n, chosen) for n, chosen in rows if first <= n <= last]
    print(f"patches: {len(names)} ({', '.join(names)}); sets: {len(pairwise.pairwise(len(names)))}", flush=True)
    original = out / "original-base.apk"
    with zipfile.ZipFile(a.apkm) as z:
        original.write_bytes(z.read("base.apk"))
    turns = slot.Turns(a.serial if a.slot else None, a.slot)
    import tour
    results, failures = [], 0
    for n, chosen in rows:
        folder = out / f"set-{n:02d}"
        apk, result = build(a.apkm, folder, chosen + a.also)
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
            record["problems"] += smoke.left_out(ledger) if ledger else []
            with turns.turn():
                verify = subprocess.run([sys.executable, "-I", str(GATES / "art_verify.py"), a.serial, str(original), str(apk),
                                         str(folder / "art")], capture_output=True, text=True, encoding="utf-8", errors="replace")
                (folder / "art.log").write_text(verify.stdout + verify.stderr, encoding="utf-8")
                if verify.returncode != 0:
                    record["problems"].append(f"G2 exit {verify.returncode}: {verify.stdout.strip().splitlines()[-1:] }")
                package, started = launch(a.serial, apk, folder, core_in)
                record["problems"] += started
                if not started and core_in and pairwise.SIGNED_OUT not in features:
                    record["tour"] = "not run: without the Interface patch there is no Watch without signing in, so no stream opens signed out"
                elif not started and core_in and not a.no_tour:
                    on = (tour.defaults()[0] & features) | {pairwise.SIGNED_OUT}
                    keys = pairwise.switches()
                    present = [k for k in keys if k in features]
                    adb(a.serial, "shell", "am", "force-stop", package)
                    if pairwise.write_settings(a.serial, present, [k in on for k in present], folder, package):
                        record["problems"] += tour.Short(a.serial, apk, folder / "tour", package).check("tour", on, more=True)
                    else:
                        record["problems"].append("could not write the settings for the tour")
                adb(a.serial, "uninstall", package)
        failures += bool(record["problems"])
        results.append(record)
        print(f"set {n} ({', '.join(chosen) or 'none'}): {'ok' if not record['problems'] else '; '.join(record['problems'])}"
              + (f"  [{record['note']}]" if record.get("note") else ""), flush=True)
        (out / "results.json").write_text(json.dumps({"patches": names, "results": results}, indent=2) + "\n", encoding="utf-8")
    turns.close()
    original.unlink()
    print("P1", "FAIL" if failures else "PASS", failures)
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
