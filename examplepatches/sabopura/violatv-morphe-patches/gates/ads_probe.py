"""Goal P2 measurement: how often real ad breaks reach the test account, from the player's own cues.

Installs, over the test phone's signed-in clone (its package name and key, VIOLATV_KEYSTORE), a build with
the gates-only patch "ViolaTV gates: log the player's cues" (patches/src/tools/.../AdsProbe.kt, never
shipped), opens live channels one by one, and counts the cues each one sent in its first seconds. The
phone gets the regular ViolaTV build back at the end. Channel names come from Twitch's public directory.

usage: python -I gates/ads_probe.py <serial> <twitch.apkm> <out-dir> <clone package> [--channels 20] [--seconds 40]
       ... [--watch <channel> --minutes 40]   one channel watched for a while: its mid-roll breaks
       ... [--plain]   leave out every ViolaTV feature (the advertising ID included), so ViolaTV itself
                       cannot be what keeps the ads away
"""
import argparse
import collections
import json
import os
import pathlib
import subprocess
import sys
import time
import urllib.request
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import patch  # noqa: E402
import slot  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[1]
# While a measurement holds the phone (its slot, gates/slot.py), run.py's phone gates leave it alone.
PHONE_LOCK = slot.path(slot.PHONE)
TOOL_CLASSES = ROOT / "patches" / "build" / "classes" / "kotlin" / "tools"
SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
PROBE = "ViolaTV gates: log the player's cues"
TAG = "ViolaTVProbe"
# The Client-ID twitch.tv itself sends; enough for the public directory.
WEB_CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko"


def adb(serial, *args):
    env = dict(os.environ, MSYS_NO_PATHCONV="1")
    return subprocess.run([ADB, "-s", serial, *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace", timeout=600, env=env).stdout


def live_channels(count, language=None, skip=()):
    """The most watched live channels, optionally of one broadcaster language (EN, JA, ...), minus [skip]."""
    options = f", options: {{broadcasterLanguages: [{language.upper()}]}}" if language else ""
    query = "query { streams(first: %d%s) { edges { node { broadcaster { login } } } } }" % (count + len(skip), options)
    request = urllib.request.Request("https://gql.twitch.tv/gql", data=json.dumps({"query": query}).encode(),
                                     headers={"Client-ID": WEB_CLIENT_ID, "Content-Type": "application/json"})
    with urllib.request.urlopen(request, timeout=20) as response:
        edges = json.load(response)["data"]["streams"]["edges"]
    logins = [e["node"]["broadcaster"]["login"] for e in edges if e["node"] and e["node"]["broadcaster"]]
    return [login for login in logins if login not in skip][:count]


def probe_mpp(out):
    source, target = patch.newest_mpp(), out / "probe.mpp"
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as dst:
        for item in src.infolist():
            dst.writestr(item, src.read(item.filename))
        for f in [*TOOL_CLASSES.rglob("AdsProbe*.class"), *TOOL_CLASSES.rglob("AdRequestsProbe*.class")]:
            dst.write(f, f.relative_to(TOOL_CLASSES).as_posix())
    return target


def cue_classes(log):
    found = collections.Counter()
    for line in log.splitlines():
        if f" {TAG}: " in line or f" {TAG} :" in line:
            text = line.split(": ", 1)[-1]
            try:
                cue = json.loads(text[text.index("{"):])
            except ValueError:
                continue
            found["ID3" if "ID3" in cue else str(cue.get("CLASS", "?"))] += 1
    return found


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("apkm")
    parser.add_argument("out")
    parser.add_argument("package")
    parser.add_argument("--channels", type=int, default=20)
    parser.add_argument("--seconds", type=int, default=40)
    parser.add_argument("--watch")
    parser.add_argument("--minutes", type=int, default=40)
    parser.add_argument("--language", help="broadcaster language of the channels, such as en")
    parser.add_argument("--skip", default="", help="comma-separated channels not to open (already measured)")
    parser.add_argument("--plain", action="store_true", help="only the cue log and the separate package")
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    clone = ["-e", "Separate app", "-O", f"packageName={a.package}"]
    os.environ["VIOLATV_MPP"] = str(probe_mpp(out))
    plain = ["--exclusive"] if a.plain else []
    if patch.main(["patch.py", a.apkm, str(out / "probe"), *plain, "-e", PROBE, *clone]) != 0:
        sys.exit("patching the probe build failed")
    if "Success" not in adb(a.serial, "install", "-r", out / "probe" / "patched.apk"):
        sys.exit("could not install the probe build")
    results = []
    PHONE_LOCK.parent.mkdir(parents=True, exist_ok=True)
    PHONE_LOCK.write_text(f"ads_probe {a.serial}\n", encoding="utf-8")
    try:
        skip = tuple(s for s in a.skip.split(",") if s)
        for login in ([a.watch] if a.watch else live_channels(a.channels, a.language, skip)):
            adb(a.serial, "shell", "am", "force-stop", a.package)
            adb(a.serial, "logcat", "-c")
            adb(a.serial, "shell", "input", "keyevent", "KEYCODE_WAKEUP")
            adb(a.serial, "shell", "am", "start", "-a", "android.intent.action.VIEW", "-d", f"https://www.twitch.tv/{login}", "-p", a.package)
            # Read the log every 2 minutes and clear it: the device's log buffer is shared and small.
            log, until = "", time.time() + (a.minutes * 60 if a.watch else a.seconds)
            while time.time() < until:
                time.sleep(min(120, max(0, until - time.time())))
                log += adb(a.serial, "logcat", "-d", "-s", f"{TAG}:I")
                adb(a.serial, "logcat", "-c")
            (out / f"{login}.log").write_text(log, encoding="utf-8")
            classes = cue_classes(log)
            results.append({"channel": login, "cues": dict(classes), "stitchedAd": classes.get("twitch-stitched-ad", 0) > 0})
            print(f"{login}: {dict(classes)}")
    finally:
        adb(a.serial, "shell", "am", "force-stop", a.package)
        adb(a.serial, "shell", "input", "keyevent", "KEYCODE_SLEEP")
        PHONE_LOCK.unlink(missing_ok=True)
        os.environ.pop("VIOLATV_MPP")
        regular = out / "regular"
        if patch.main(["patch.py", a.apkm, str(regular), *clone]) != 0 or "Success" not in adb(a.serial, "install", "-r", regular / "patched.apk"):
            print("could not put the regular ViolaTV build back")
    (out / "ads_probe.json").write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
    with_cues = sum(1 for r in results if r["cues"])
    with_ads = sum(1 for r in results if r["stitchedAd"])
    print(f"channels opened: {len(results)}, with any cue: {with_cues}, with a stitched ad in the first {a.seconds} s: {with_ads}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
