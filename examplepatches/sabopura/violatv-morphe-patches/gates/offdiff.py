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

usage: python -I gates/offdiff.py <serial> <original.apkm|re-signed.apk> <patched.apk> <out-dir> [--runs 3]
"""
import argparse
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
WAIT = 10
LIMIT = 45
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
        time.sleep(3)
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


def run_once(serial, out, label, index, prepare=None):
    capture = f"violatv-{label}-{index}.pcap"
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
    pcap = AVD_HOME / f"{avd_name(serial)}.avd" / "console_out" / capture
    hosts = netlog.hosts(pcap.read_bytes()) if pcap.exists() else {"dns": set(), "tls": set()}
    pcap.unlink(missing_ok=True)
    # A host counts as contacted when it was looked up or connected to: the device caches DNS answers,
    # so a lookup alone comes and goes with the cache while the connection does not.
    return {"screen": seen, "hosts": hosts["dns"] | hosts["tls"], "dns": hosts["dns"], "tls": hosts["tls"],
            "exceptions": exceptions(log, pid), "alive": bool(pid)}


def avd_name(serial):
    return adb(serial, "emu", "avd", "name").splitlines()[0].strip()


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


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("original")
    parser.add_argument("patched")
    parser.add_argument("out")
    parser.add_argument("--runs", type=int, default=3)
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    # Every switch off: written into ViolaTV's settings file after each clear of the app's data, which
    # is private (the gates' emulator runs adb as root). Without it the app would run its defaults.
    adb(a.serial, "root")
    adb(a.serial, "wait-for-device")
    keys = pairwise.switches()
    all_off = lambda: pairwise.write_settings(a.serial, keys, [False] * len(keys), out)
    prepares = {"original": None, "patched": all_off}
    adb(a.serial, "shell", "svc", "wifi", "disable")
    try:
        runs = {"original": [], "patched": []}
        if a.original.endswith(".apkm"):
            original = lambda: install_original(a.serial, a.original, out)
        else:
            original = lambda: install_patched(a.serial, a.original)
        installs = {"original": original, "patched": lambda: install_patched(a.serial, a.patched)}
        # The capture sees the whole device, whose own traffic changes over time, so the two apps take
        # turns: whatever the system does at a given time falls on both.
        for i in range(a.runs):
            for label, install in installs.items():
                if not install():
                    sys.exit(f"could not install the {label} app")
                run_once(a.serial, out, f"{label}-warmup", i, prepares[label])  # the first start after install compiles and lags
                runs[label].append(run_once(a.serial, out, label, i, prepares[label]))
        for label, rs in runs.items():
            print(f"{label}: " + ", ".join(f"{len(r['screen'])} views, {len(r['dns'])} names, {len(r['tls'])} TLS hosts, "
                                           f"{len(r['exceptions'])} exceptions" for r in rs))
    finally:
        adb(a.serial, "shell", "svc", "wifi", "enable")
        adb(a.serial, "uninstall", PACKAGE)
    differences = compare(runs["original"], runs["patched"])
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
