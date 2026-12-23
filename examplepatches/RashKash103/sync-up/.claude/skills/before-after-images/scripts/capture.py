# capture.py — sets the test copy's settings, opens a screen, and saves a capture, for the issue's
# before-and-after pictures. Usage: uv run -q python -I capture.py <shot> <out.png> [key=kind:value ...]
#   kind is s (string), b (boolean), or - (remove). Shots: feed, sheet, tablet, casual, video.
import os, re, subprocess, sys, time
import xml.etree.ElementTree as ET

ADB = os.path.expanduser("~/Android/Sdk/platform-tools/adb")
P = "com.laurencedawson.reddit_sync.testing"
S = os.environ.get("WORK", "/tmp")  # where prefs and openvid.sh live


def adb(*a):
    return subprocess.run([ADB, *a], capture_output=True, text=True).stdout


def account_file():
    """The signed-in account's own settings file, which every setting of a style or a patch is
    read from. Sync keeps the account's name as `username` in its app-wide settings and names the
    account's file after it in lower case, so nothing about the account is written down here."""
    app = subprocess.run([ADB, "exec-out", "run-as", P, "cat", f"shared_prefs/{P}_preferences.xml"],
                         capture_output=True, text=True).stdout
    m = re.search(r'<string name="username">([^<]+)</string>', app)
    if not m or m.group(1) == "Logged out":
        raise SystemExit("nobody is signed in to the test copy")
    return f"shared_prefs/{m.group(1).lower()}.xml"


F = account_file()


def settings(pairs):
    adb("shell", "am", "force-stop", P)
    root = ET.fromstring(subprocess.run([ADB, "exec-out", "run-as", P, "cat", F],
                                        capture_output=True, text=True).stdout)
    for pair in pairs:
        key, rest = pair.split("=", 1)
        kind, value = rest.split(":", 1)
        for el in list(root):
            if el.get("name") == key:
                root.remove(el)
        if kind == "-":
            continue
        el = ET.SubElement(root, "string" if kind == "s" else "boolean")
        el.set("name", key)
        if kind == "s":
            el.text = value
        else:
            el.set("value", value)
    path = f"{S}/cmp_prefs.xml"
    open(path, "w").write("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n"
                          + ET.tostring(root, encoding="unicode"))
    adb("push", path, "/data/local/tmp/cmp_prefs.xml")
    adb("shell", "chmod", "644", "/data/local/tmp/cmp_prefs.xml")
    adb("shell", "run-as", P, "cp", "/data/local/tmp/cmp_prefs.xml", F)
    adb("shell", "rm", "/data/local/tmp/cmp_prefs.xml")


def top():
    m = re.search(r"topResumedActivity=.*?/(\S+)", adb("shell", "dumpsys", "activity", "activities"))
    return m.group(1).split(".")[-1] if m else "?"


def feed():
    for _ in range(4):
        adb("shell", "monkey", "-p", P, "-c", "android.intent.category.LAUNCHER", "1")
        time.sleep(8)
        if top() == "MainActivity":
            return
    raise SystemExit("feed did not open")


def shot(out):
    data = subprocess.run([ADB, "exec-out", "screencap", "-p"], capture_output=True).stdout
    open(out, "wb").write(data)


def main():
    what, out, pairs = sys.argv[1], sys.argv[2], sys.argv[3:]
    settings(pairs)
    if what == "tablet":
        feed()
        time.sleep(3)
    elif what == "feed":
        feed()
        # A little way down and back, so the header has settled and the bar is up.
        adb("shell", "input", "swipe", "600", "1400", "600", "900", "300")
        time.sleep(1)
        adb("shell", "input", "swipe", "600", "900", "600", "1300", "300")
        time.sleep(2.5)
    elif what == "sheet":
        feed()
        time.sleep(1)
    elif what == "casual":
        adb("shell", "am", "start", "-a", "android.intent.action.VIEW", "-d",
            "https://www.reddit.com/r/aww", "-n",
            f"{P}/com.laurencedawson.reddit_sync.ui.activities.IntentActivity")
        time.sleep(10)
    elif what == "video":
        subprocess.run(["bash", f"{S}/openvid.sh"], capture_output=True)
        # Wait for the controls to settle, then tap the picture once to show them.
        time.sleep(2)
    shot(out)
    print(out, top())


main()
