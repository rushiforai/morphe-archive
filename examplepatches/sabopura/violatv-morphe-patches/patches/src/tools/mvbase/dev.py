"""PC side of the multiview base's device check (M3): drives the probe of MvBase.java on one emulator and reads it.

usage: python -I dev.py <step> [args]       (MV_SERIAL picks the device, default emulator-5580)
  install <apk>            install the probe build (over the app, or fresh when the key differs)
  watch <channel>          open a live channel in Twitch (the stream on screen)
  top [n]                  the n most watched live channels now (anonymous GQL), for picking streams
  cmd <name> [k=v ...]     a probe command: open ch=<login> [x= y= w= h=], sound v=1|0, close, pip
  log [seconds]            the probe's and ViolaTV's log lines of the last seconds (default 5), then clears the log
  pss                      the app's total PSS and native heap (kB)
  cycle <channel> [n]      opens and closes the second stream n times (default 10), PSS after each close
  shot <file>              a screenshot
"""
import json
import os
import re
import subprocess
import sys
import time
import urllib.request

ADB = os.path.join(os.environ["LOCALAPPDATA"], "Android", "Sdk", "platform-tools", "adb.exe")
SERIAL = os.environ.get("MV_SERIAL", "emulator-5580")
PKG = os.environ.get("MV_PKG", "tv.twitch.android.app")
ACTION = "io.github.sabopura.violatv.MVBASE"
ANDROID_CID = "kd1unb4b3q4t58fwlpcbzcbnm76a8fp"


def adb(*args, timeout=180):
    env = dict(os.environ, MSYS_NO_PATHCONV="1")
    return subprocess.run([ADB, "-s", SERIAL, *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace", timeout=timeout, env=env).stdout


def top(n=5):
    request = urllib.request.Request("https://gql.twitch.tv/gql", data=json.dumps(
        {"query": "query { streams(first: %d) { edges { node { broadcaster { login } } } } }" % n}).encode(),
        headers={"Client-ID": ANDROID_CID, "Content-Type": "application/json"})
    with urllib.request.urlopen(request, timeout=20) as response:
        return [e["node"]["broadcaster"]["login"] for e in json.load(response)["data"]["streams"]["edges"]]


def cmd(name, **extras):
    parts = ["am", "broadcast", "-a", ACTION, "-p", PKG, "--es", "cmd", name]
    for key, value in extras.items():
        parts += ["--es", key, str(value)]
    return adb("shell", " ".join(parts)).strip()


def log(seconds=5):
    lines = adb("logcat", "-d", "-v", "time", "-s", "ViolaTVMV3:*", "ViolaTV:*").splitlines()
    adb("logcat", "-c")
    return "\n".join(lines)


def pss():
    text = adb("shell", "dumpsys", "meminfo", PKG)
    total = re.search(r"TOTAL PSS:\s+(\d+)", text) or re.search(r"^\s*TOTAL\s+(\d+)", text, re.M)
    native = re.search(r"Native Heap\s+(\d+)", text)
    return int(total.group(1)) if total else -1, int(native.group(1)) if native else -1


def wait_for(pattern, seconds=20):
    end = time.time() + seconds
    seen = []
    while time.time() < end:
        chunk = adb("logcat", "-d", "-s", "ViolaTVMV3:*")
        adb("logcat", "-c")
        seen.append(chunk)
        if re.search(pattern, chunk):
            return True, "".join(seen)
        time.sleep(1)
    return False, "".join(seen)


def main(argv):
    step = argv[1] if len(argv) > 1 else ""
    if step == "install":
        out = adb("install", "-r", argv[2], timeout=600)
        if "Success" not in out:
            adb("uninstall", PKG)
            out = adb("install", argv[2], timeout=600)
        print(out.strip().splitlines()[-1:])
    elif step == "watch":
        print(adb("shell", "am", "start", "-a", "android.intent.action.VIEW", "-d", f"twitch://stream/{argv[2]}", PKG).strip())
    elif step == "top":
        print(" ".join(top(int(argv[2]) if len(argv) > 2 else 5)))
    elif step == "cmd":
        print(cmd(argv[2], **dict(a.split("=", 1) for a in argv[3:])))
    elif step == "log":
        print(log())
    elif step == "pss":
        print("pss=%d native=%d" % pss())
    elif step == "cycle":
        channel, n = argv[2], int(argv[3]) if len(argv) > 3 else 10
        adb("logcat", "-c")
        print("before pss=%d native=%d" % pss(), flush=True)
        for i in range(n):
            cmd("open", ch=channel, x=440, y=700, w=640, h=360)
            playing, _ = wait_for(r"sub \w+ st=PLAYING", 25)
            p_open = pss()
            cmd("close")
            time.sleep(5)
            print("cycle %d playing=%s open pss=%d native=%d | closed pss=%d native=%d" % ((i + 1, playing) + p_open + pss()), flush=True)
        time.sleep(30)
        print("30 s after pss=%d native=%d" % pss())
    elif step == "shot":
        with open(argv[2], "wb") as out:
            out.write(subprocess.run([ADB, "-s", SERIAL, "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout)
    else:
        sys.exit(__doc__)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
