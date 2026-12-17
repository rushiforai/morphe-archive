"""Gate G6 (R4): with every switch off, the patched app is indistinguishable from the original.

Each app is started fresh three times. Each run records three things:
  * the screen's structure (each view's class and resource id, from uiautomator),
  * the hosts connected to (TLS server names from an emulator capture; DNS queries are reported but do
    not decide, since they follow the resolver cache; Wi-Fi is turned
    off for the run because the emulator captures only its cellular link),
  * the app's exceptions in logcat, with numbers and addresses masked.
An item is a difference only when it shows up in every run of one app and in no run of the other,
so things that change from run to run (ads, recommendations, timing) do not count.

The gate compares the store's APKM itself with the patched app: re-signing alone loses the push
registration, which feature B3 restores, so nothing else may differ. Comparing the APKM with the
original re-signed by the gates' key (patched with no patch) shows what re-signing alone changes.

A comparison that saw nothing is no pass: every run must leave a capture (the emulator writes it in its own AVD's
folder, which it is asked for), and each must hold the connections Twitch's start screen always makes (CERTAIN).
Until 2026-12-01 the gate looked for the capture under ANDROID_AVD_HOME, where the second emulator's AVD is not, read
no capture at all and compared 0 hosts with 0 hosts.

--on KEY,... turns those switches on in the patched app (the rest stay off): a check of the gate itself, which must
then fail (core.update_notice reaches raw.githubusercontent.com at the start).

usage: python -I gates/offdiff.py <serial> <original.apkm|re-signed.apk> <patched.apk> <out-dir> [--runs 3] [--on KEY,...]
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import inspect
import json
import os
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ElementTree
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import netlog  # noqa: E402
import pairwise  # noqa: E402

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
AVD_HOME = pathlib.Path(os.environ.get("ANDROID_AVD_HOME", pathlib.Path.home() / ".android" / "avd"))
PACKAGE = "tv.twitch.android.app"
LAUNCH = f"{PACKAGE}/{PACKAGE}.core.LandingActivity"
WAIT = 4
POLL = 1.5
LIMIT = 45
# Connections Twitch's start screen makes in every run, signed out, both apps (captures of 2026-12-01): a run without
# them did not see the app's traffic.
CERTAIN = ("gql.twitch.tv",)
FEWEST = 3  # TLS hosts a run of the start screen shows at the least (it shows 10 to 14)
EXCEPTION = re.compile(r"\b([\w.$]+(?:Exception|Error))\b(?::\s*(.*))?")


def adb(serial, *args, timeout=600):
    return subprocess.run([ADB, "-s", serial, *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace", timeout=timeout).stdout


def install_original(serial, apkm, out):
    """The original as Play installs it: base plus the splits for this device's ABI and density."""
    abi = adb(serial, "shell", "getprop", "ro.product.cpu.abi").strip().replace("-", "_")
    parts = []
    with zipfile.ZipFile(apkm) as z:
        for name in ("base.apk", f"split_config.{abi}.apk", "split_config.xxhdpi.apk"):
            if name in z.namelist():
                (out / name).write_bytes(z.read(name))
                parts.append(out / name)
    adb(serial, "uninstall", PACKAGE)
    return "Success" in adb(serial, "install-multiple", *parts)


def install_patched(serial, apk):
    adb(serial, "uninstall", PACKAGE)
    return "Success" in adb(serial, "install", "-r", apk)


def screen(serial):
    """Multiset of "class#resource-id" for every view on screen."""
    adb(serial, "shell", "rm", "-f", "/sdcard/violatv-ui.xml")
    adb(serial, "shell", "uiautomator", "dump", "/sdcard/violatv-ui.xml")
    xml = adb(serial, "shell", "cat", "/sdcard/violatv-ui.xml")
    try:
        root = ElementTree.fromstring(xml[xml.index("<?xml"):])
    except (ValueError, ElementTree.ParseError):
        return set()
    counts = {}
    for node in root.iter("node"):
        key = f"{node.get('class')}#{node.get('resource-id')}"
        counts[key] = counts.get(key, 0) + 1
    return {f"{key} x{count}" for key, count in counts.items()}


def settled_screen(serial):
    """The screen once it has loaded: the same structure twice in a row with real content, or the last one at the limit."""
    deadline = time.time() + LIMIT
    time.sleep(WAIT)
    previous = screen(serial)
    while time.time() < deadline:
        time.sleep(POLL)
        current = screen(serial)
        if current == previous and len(current) > 10:
            return current
        previous = current
    return previous


def exceptions(log, pid):
    """Exception names and masked messages logged by the app's process."""
    found = set()
    for line in log.splitlines():
        parts = line.split()
        if len(parts) < 6 or parts[2] != pid:
            continue
        match = EXCEPTION.search(line)
        if match:
            message = re.sub(r"0x[0-9a-f]+|\d+", "#", (match.group(2) or "")[:120])
            found.add(f"{match.group(1)}: {message}".strip())
    return found


def warmup_once(serial, label, prepare=None):
    """First start after install compiles and warms one-time state without spending ~17 s on discarded pcap/UI dumps."""
    adb(serial, "shell", "am", "force-stop", PACKAGE)
    adb(serial, "shell", "pm", "clear", PACKAGE)
    if prepare and not prepare():
        sys.exit(f"could not prepare the {label} warmup")
    adb(serial, "shell", "am", "start", "-W", "-n", LAUNCH)
    time.sleep(3)
    adb(serial, "shell", "am", "force-stop", PACKAGE)


def run_once(serial, out, label, index, prepare=None):
    safe_serial = re.sub(r"[^A-Za-z0-9_.-]", "_", serial)
    capture = f"violatv-{safe_serial}-{label}-{index}.pcap"
    adb(serial, "shell", "am", "force-stop", PACKAGE)
    adb(serial, "shell", "pm", "clear", PACKAGE)
    if prepare and not prepare():
        sys.exit(f"could not prepare the {label} run")
    adb(serial, "logcat", "-c")
    adb(serial, "emu", "network", "capture", "start", capture)
    adb(serial, "shell", "am", "start", "-W", "-n", LAUNCH)
    seen = settled_screen(serial)
    pid = adb(serial, "shell", "pidof", PACKAGE).strip()
    adb(serial, "emu", "network", "capture", "stop")
    log = adb(serial, "logcat", "-d")
    (out / f"{label}-{index}.log").write_text(log, encoding="utf-8")
    pcap = capture_folder(serial) / capture
    captured = pcap.exists()
    hosts = netlog.hosts(pcap.read_bytes()) if captured else {"dns": set(), "tls": set()}
    pcap.unlink(missing_ok=True)
    # A host counts as contacted when it was looked up or connected to: the device caches DNS answers,
    # so a lookup alone comes and goes with the cache while the connection does not.
    return {"screen": seen, "hosts": hosts["dns"] | hosts["tls"], "dns": hosts["dns"], "tls": hosts["tls"],
            "exceptions": exceptions(log, pid), "alive": bool(pid), "captured": captured}


def capture_folder(serial):
    """Where the emulator writes a capture: console_out in its own AVD's folder, which the emulator tells
    ("emu avd path"); ANDROID_AVD_HOME only when it doesn't (the second emulator's AVD is on C:, not there)."""
    lines = adb(serial, "emu", "avd", "path").splitlines()
    if lines and lines[0].strip() and lines[0].strip() != "OK" and not lines[0].startswith("KO"):
        return pathlib.Path(lines[0].strip()) / "console_out"
    name = adb(serial, "emu", "avd", "name").splitlines()[0].strip()
    return AVD_HOME / f"{name}.avd" / "console_out"


def blind(runs):
    """Why the capture can't be trusted (empty when it can): a run left no capture, or its capture lacks what
    Twitch's start screen always connects to. Two empty captures look alike, so this fails the gate, not passes it."""
    problems = []
    for label, rs in runs.items():
        for i, r in enumerate(rs):
            if not r.get("captured", True):
                problems.append(f"{label} run {i}: the emulator left no capture")
            elif len(r["tls"]) < FEWEST or not set(CERTAIN) <= r["tls"]:
                problems.append(f"{label} run {i}: the capture saw {len(r['tls'])} TLS hosts, without "
                                f"{', '.join(sorted(set(CERTAIN) - r['tls'])) or 'enough of them'}")
    return problems


# A DNS lookup comes and goes with the device's resolver cache (a host looked up in all three runs of one
# app and none of the other happened by chance: irc-ws.chat.twitch.tv, 2026-11-25), while a TLS connection
# is the app reaching the host. The verdict uses connections; lookups stay in the report.
VERDICT = ("screen", "tls", "exceptions")
DETAIL = ("dns", "hosts")


def compare(original_runs, patched_runs, kinds=VERDICT):
    """Items stable in one app's runs and absent from every run of the other. A host one app connected to
    in every run counts only if the other app never even looked it up: a lookup without a connection in
    the window is the same host reached a little later (cloudflare.com from the sign-in page, 2026-11-25)."""
    result = {}
    for kind in kinds:
        stable = lambda runs: set.intersection(*(r[kind] for r in runs))
        other = "hosts" if kind == "tls" else kind
        seen = lambda runs: set.union(*(r[other] for r in runs))
        result[kind] = {
            "onlyOriginal": sorted(stable(original_runs) - seen(patched_runs)),
            "onlyPatched": sorted(stable(patched_runs) - seen(original_runs)),
        }
    return result


def _bind_prepare(prepare, serial, worker_out):
    if prepare is None:
        return None
    try:
        params = inspect.signature(prepare).parameters
    except (TypeError, ValueError):
        return prepare
    return (lambda: prepare(serial, worker_out)) if len(params) >= 2 else prepare


def _stage_installers(serial, original_path, patched_path, worker_out):
    """Pushes original splits (or single APK) and patched APK to /data/local/tmp once per emulator so alternating
    installs run on-device via `pm install` (~1 s) instead of re-transferring ~300 MB over ADB each round."""
    stage = f"/data/local/tmp/violatv-offdiff-{os.getpid()}"
    adb(serial, "shell", f"rm -rf {stage} && mkdir -p {stage}/orig")
    orig_remotes = []
    if str(original_path).endswith(".apkm"):
        abi = adb(serial, "shell", "getprop", "ro.product.cpu.abi").strip().replace("-", "_")
        with zipfile.ZipFile(original_path) as z:
            for name in ("base.apk", f"split_config.{abi}.apk", "split_config.xxhdpi.apk"):
                if name in z.namelist():
                    local_part = worker_out / name
                    local_part.write_bytes(z.read(name))
                    remote_part = f"{stage}/orig/{name}"
                    adb(serial, "push", local_part, remote_part)
                    orig_remotes.append(remote_part)
    else:
        remote_orig = f"{stage}/orig/original.apk"
        adb(serial, "push", original_path, remote_orig)
        orig_remotes.append(remote_orig)
    remote_patched = f"{stage}/patched.apk"
    adb(serial, "push", patched_path, remote_patched)

    def install_orig():
        adb(serial, "uninstall", PACKAGE)
        if orig_remotes and "Success" in adb(serial, "shell", "pm", "install", "-r", *orig_remotes):
            return True
        return install_original(serial, original_path, worker_out) if str(original_path).endswith(".apkm") else install_patched(serial, original_path)

    def install_pat():
        adb(serial, "uninstall", PACKAGE)
        if "Success" in adb(serial, "shell", "pm", "install", "-r", remote_patched):
            return True
        return install_patched(serial, patched_path)

    def cleanup():
        adb(serial, "shell", "rm", "-rf", stage)

    return {"original": install_orig, "patched": install_pat}, cleanup


def _measure_on_serial(serial, indices, a, out, worker_out, prepares, round_label):
    worker_out.mkdir(parents=True, exist_ok=True)
    local_prepares = {label: _bind_prepare(fn, serial, worker_out) for label, fn in prepares.items()}
    adb(serial, "shell", "svc", "wifi", "disable")
    installs, cleanup_stage = _stage_installers(serial, a.original, a.patched, worker_out)
    by_index = {}
    try:
        for i in indices:
            pair = {}
            for label, install in installs.items():
                if not install():
                    sys.exit(f"could not install the {label} app on {serial}")
                warmup_once(serial, f"{label}{round_label}", local_prepares[label])  # the first start after install compiles and lags
                pair[label] = run_once(serial, out, label + round_label, i, local_prepares[label])
            by_index[i] = pair
        return by_index
    finally:
        cleanup_stage()
        adb(serial, "shell", "svc", "wifi", "enable")
        adb(serial, "uninstall", PACKAGE)


def measure(a, out, prepares, round_label=""):
    """Each app's runs, the two apps taking turns on the same emulator per round: the capture sees the whole device,
    whose own traffic changes over time, so whatever the system does at a given time falls on both. Multiple rounds
    shard across comma-separated serials when more than one emulator is given."""
    serials = [s.strip() for s in a.serial.split(",") if s.strip()]
    buckets = [[] for _ in serials]
    for i in range(a.runs):
        buckets[i % len(serials)].append(i)
    active = [(idx, s, b) for idx, (s, b) in enumerate(zip(serials, buckets)) if b]
    by_index = {}
    if len(active) <= 1:
        for idx, s, b in active:
            by_index.update(_measure_on_serial(s, b, a, out, out, prepares, round_label))
    else:
        with ThreadPoolExecutor(max_workers=len(active)) as pool:
            futs = [pool.submit(_measure_on_serial, s, b, a, out, out / f"worker-{idx}", prepares, round_label)
                    for idx, s, b in active]
            for fut in futs:
                by_index.update(fut.result())
    runs = {
        "original": [by_index[i]["original"] for i in range(a.runs)],
        "patched": [by_index[i]["patched"] for i in range(a.runs)],
    }
    for label, rs in runs.items():
        print(f"{label}{round_label}: " + ", ".join(f"{len(r['screen'])} views, {len(r['dns'])} names, {len(r['tls'])} TLS hosts, "
                                                     f"{len(r['exceptions'])} exceptions" for r in rs))
    return runs


def agreed(first, second):
    """The differences both rounds found. Twitch's own hosts come and go between rounds (cloudflare.com from the
    sign-in page, trowel.twitch.tv's analytics, 2026-11-25 and 11-29), each once in all three runs of one app; a
    difference ViolaTV makes is there every round."""
    return {kind: {side: sorted(set(items) & set(second[kind][side])) for side, items in d.items()} for kind, d in first.items()}


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("original")
    parser.add_argument("patched")
    parser.add_argument("out")
    parser.add_argument("--runs", type=int, default=3)
    parser.add_argument("--on", default="", help="switches turned on in the patched app (a check of the gate)")
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    # Every switch off: written into ViolaTV's settings file after each clear of the app's data, which
    # is private (the gates' emulator runs adb as root). Without it the app would run its defaults.
    serials = [s.strip() for s in a.serial.split(",") if s.strip()]
    for s in serials:
        adb(s, "root")
        adb(s, "wait-for-device")
    keys = pairwise.switches()
    on = [key for key in a.on.split(",") if key]
    unknown = [key for key in on if key not in keys]
    if unknown:
        sys.exit(f"not a switch: {', '.join(unknown)}")
    first_serial = serials[0]
    all_off = lambda serial=first_serial, target_out=out: pairwise.write_settings(serial, keys, [key in on for key in keys], target_out)
    prepares = {"original": None, "patched": all_off}
    runs = measure(a, out, prepares)
    unseen = blind(runs)
    if unseen:
        for line in unseen:
            print(f"  BLIND {line}")
        (out / "offdiff.json").write_text(json.dumps({"blind": unseen, "hostsPerRun": {
            label: [sorted(r["hosts"]) for r in rs] for label, rs in runs.items()}}, indent=2) + "\n", encoding="utf-8")
        print("G6 FAIL: the capture did not see the apps' traffic, so nothing was compared")
        return 2  # nothing was verified (not a rejection: gates/hostcanary.py counts only 1)
    differences = compare(runs["original"], runs["patched"])
    if any(items for d in differences.values() for items in d.values()):
        # Measured again: only what both rounds show counts.
        print("  differences found; measuring a second round")
        again = measure(a, out, prepares, "-2")
        unseen_again = blind(again)
        if unseen_again:
            for line in unseen_again:
                print(f"  BLIND {line}")
            (out / "offdiff.json").write_text(json.dumps({"blind": unseen_again, "hostsPerRun": {
                label: [sorted(r["hosts"]) for r in rs] for label, rs in again.items()}}, indent=2) + "\n", encoding="utf-8")
            print("G6 FAIL: the second round's capture did not see the apps' traffic, so nothing was compared")
            return 2
        differences = agreed(differences, compare(again["original"], again["patched"]))
        dead = sorted(set(
            [label for label, rs in runs.items() if not all(r["alive"] for r in rs)]
            + [label for label, rs in again.items() if not all(r["alive"] for r in rs)]
        ))
    else:
        dead = [label for label, rs in runs.items() if not all(r["alive"] for r in rs)]
    report = {"differences": differences, "notAlive": dead,
              "detail": compare(runs["original"], runs["patched"], DETAIL),
              "hostsPerRun": {label: [sorted(r["hosts"]) for r in rs] for label, rs in runs.items()}}
    (out / "offdiff.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    count = sum(len(v) for d in differences.values() for v in d.values()) + len(dead)
    for kind, d in differences.items():
        for side, items in d.items():
            for item in items:
                print(f"  {kind} {side}: {item}")
    for label in dead:
        print(f"  the {label} app was not running once its screen settled")
    print("G6", "FAIL" if count else "PASS", count)
    return 1 if count else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
