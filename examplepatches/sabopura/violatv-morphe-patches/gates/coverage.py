"""Gate G3 (E2): every line of the extension runs in a test, on the JVM or inside Twitch on a device.

Steps:
  1. instrument the extension's classes with JaCoCo (offline) and dex them with JaCoCo's runtime,
  2. swap that dex into a copy of the patches file and patch Twitch with it,
  3. add jacoco-agent.properties to the APK, so the runtime serves its data over TCP, and re-sign,
  4. install, launch, and dump the data through `adb forward`,
  5. merge with the JVM tests' data and fail on any line no test ran.
The coverage build never ships: only the gates make it, signed with the gates' throwaway key.

usage: python -I gates/coverage.py <serial> <twitch.apkm> <out-dir>
"""
import csv
import os
import pathlib
import re
import shutil
import subprocess
import sys
import time
import xml.etree.ElementTree as ElementTree
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "gates"))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import patch  # noqa: E402

TOOLS = pathlib.Path(os.environ.get("VIOLATV_TOOLS", ROOT.parent / "violatv-tools"))
JACOCO_CLI = TOOLS / "org.jacoco.cli-0.8.13-nodeps.jar"
JACOCO_RUNTIME = TOOLS / "org.jacoco.agent-0.8.13-runtime.jar"
SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
BUILD_TOOLS = SDK / "build-tools" / "37.0.0"
ANDROID_JAR = SDK / "platforms" / "android-37.0" / "android.jar"
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
EXTENSION = ROOT / "extensions" / "extension" / "build"
CLASSES = EXTENSION / "intermediates" / "javac" / "debug" / "compileDebugJavaWithJavac" / "classes"
TOOL_CLASSES = ROOT / "patches" / "build" / "classes" / "kotlin" / "tools"
JVM_EXEC = EXTENSION / "outputs" / "unit_test_code_coverage" / "debugUnitTest" / "testDebugUnitTest.exec"
PACKAGE = "tv.twitch.android.app"
PORT = 6300


def run(*command, **kwargs):
    result = subprocess.run([str(c) for c in command], capture_output=True, text=True, **kwargs)
    if result.returncode != 0:
        sys.exit(f"failed: {' '.join(map(str, command))}\n{result.stdout[-1500:]}{result.stderr[-1500:]}")
    return result.stdout


def jacoco(*args):
    return run(patch.JAVA, "-jar", JACOCO_CLI, *args)


def coverage_dex(out):
    instrumented = out / "instrumented"
    shutil.rmtree(instrumented, ignore_errors=True)
    jacoco("instrument", CLASSES, "--dest", instrumented)
    jar = out / "instrumented.jar"
    with zipfile.ZipFile(jar, "w") as z:
        for f in instrumented.rglob("*.class"):
            z.write(f, f.relative_to(instrumented).as_posix())
    dex_dir = out / "dex"
    shutil.rmtree(dex_dir, ignore_errors=True)
    dex_dir.mkdir()
    run(patch.JAVA, "-cp", BUILD_TOOLS / "lib" / "d8.jar", "com.android.tools.r8.D8", "--release", "--min-api", "26",
        "--lib", ANDROID_JAR, "--output", dex_dir, jar, JACOCO_RUNTIME)
    return dex_dir / "classes.dex"


def coverage_mpp(dex, out):
    """A copy of the patches file whose extension is the instrumented one, plus the gates-only patch that
    leaves one feature out (patches/src/tools/.../CoverageLeaveOut.kt), so the settings screen's
    "not available" state runs too. Morphe on the PC loads patches from the classes, not the dex."""
    source, target = patch.newest_mpp(), out / "coverage.mpp"
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as dst:
        for item in src.infolist():
            data = dex.read_bytes() if item.filename == "extensions/extension.mpe" else src.read(item.filename)
            dst.writestr(item, data)
        for f in TOOL_CLASSES.rglob("CoverageLeaveOut*.class"):
            dst.write(f, f.relative_to(TOOL_CLASSES).as_posix())
    return target


def serve_coverage(apk, out):
    """Adds jacoco-agent.properties at the APK's root (a Java resource for the app's class loader) and re-signs."""
    unsigned = out / "unsigned.apk"
    shutil.copy(apk, unsigned)
    with zipfile.ZipFile(unsigned, "a") as z:
        z.writestr("jacoco-agent.properties", f"output=tcpserver\naddress=127.0.0.1\nport={PORT}\n")
    aligned = out / "coverage.apk"
    run(BUILD_TOOLS / ("zipalign.exe" if os.name == "nt" else "zipalign"), "-p", "-f", "4", unsigned, aligned)
    unsigned.unlink()
    signer = BUILD_TOOLS / ("apksigner.bat" if os.name == "nt" else "apksigner")
    run(signer, "sign", "--ks", patch.test_keystore(), "--ks-pass", f"pass:{patch.KEY}", "--ks-key-alias", patch.KEY,
        "--key-pass", f"pass:{patch.KEY}", aligned, shell=os.name == "nt")
    return aligned


def device_exec(serial, apk, out):
    adb = lambda *a, timeout=600: subprocess.run([ADB, "-s", serial, *map(str, a)], capture_output=True, text=True,
                                                  encoding="utf-8", errors="replace", timeout=timeout).stdout
    adb("uninstall", PACKAGE)
    if "Success" not in adb("install", "-r", apk):
        sys.exit("install failed")
    adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/{PACKAGE}.core.LandingActivity")
    time.sleep(15)
    close_floating_players(adb)
    drive_settings(serial, adb)
    adb("forward", f"tcp:{PORT}", f"tcp:{PORT}")
    try:
        destination = out / "device.exec"
        jacoco("dump", "--address", "127.0.0.1", "--port", PORT, "--destfile", destination)
        return destination
    finally:
        adb("forward", "--remove", f"tcp:{PORT}")
        adb("uninstall", PACKAGE)


def close_floating_players(adb):
    """Stops the apps whose player floats over the screen (picture-in-picture, left by an earlier test): it
    covers the bottom of the settings screen, where Undo shows."""
    tasks = adb("shell", "dumpsys", "activity", "activities")
    for package in sorted(set(re.findall(r"Task\{\w+ #\d+ type=\w+ A=\d+:([\w.]+) .*mode=pinned", tasks))):
        print(f"settings screen: stopping {package}, whose player floats over it")
        adb("shell", "am", "force-stop", package)


def tap(serial, adb, wanted, required=True):
    """Taps the first view whose text or description contains [wanted] (is it, after a leading "="); fails when there is none."""
    exact = wanted.startswith("=")
    wanted = wanted.lstrip("=")
    adb("shell", "uiautomator", "dump", "/sdcard/violatv-ui.xml")
    xml = adb("shell", "cat", "/sdcard/violatv-ui.xml")
    # Parsed as XML: a text or description may hold ">", which cuts a regular expression's node short.
    nodes = list(ElementTree.fromstring(xml[xml.index("<"):]).iter("node"))
    for node in nodes:
        shown = node.get("text", "") + node.get("content-desc", "")
        if (shown == wanted) if exact else (wanted in shown):
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
            adb("shell", "input", "tap", (x1 + x2) // 2, (y1 + y2) // 2)
            time.sleep(1.5)
            return True
    if not required:
        return False
    shown = [node.get("text") or node.get("content-desc") for node in nodes if node.get("text") or node.get("content-desc")]
    sys.exit(f"settings screen: nothing shows {wanted!r}; it shows {shown}")


def scroll_to(serial, adb, wanted):
    """Scrolls the page down until a view shows [wanted], then taps it."""
    for _ in range(8):
        if tap(serial, adb, wanted, required=False):
            return
        adb("shell", "input", "swipe", 540, 1800, 540, 900, 400)
        time.sleep(1)
    tap(serial, adb, wanted)


def drive_settings(serial, adb):
    """Every path of the settings screen once: the masthead's "See why", a switch and its undo, a group,
    a choice, its options and its undo, a list, Back, the search, checks, a list shown by a choice, the
    previews, and the page about the patch with its own settings. The coverage build leaves push notifications out, so "not available" shows."""
    adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
    time.sleep(3)
    tap(serial, adb, "See why")
    tap(serial, adb, "Self-repair")
    tap(serial, adb, "Undo")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    tap(serial, adb, "About this patch")
    tap(serial, adb, "Back")
    # A choice: its box drops its options down; picking one saves it, and Undo puts the old one back.
    tap(serial, adb, "Player")
    tap(serial, adb, "Source (best)")
    tap(serial, adb, "480p")
    tap(serial, adb, "Undo")
    tap(serial, adb, "Back")
    # A list: its field keeps what is typed, one entry per line.
    tap(serial, adb, "Chat")
    tap(serial, adb, "A word or phrase per line")
    adb("shell", "input", "text", "spoiler")
    time.sleep(1)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1)
    tap(serial, adb, "Back")
    tap(serial, adb, "Search settings")
    adb("shell", "input", "text", "self")
    time.sleep(1.5)
    tap(serial, adb, "Self-repair")
    for _ in range(3):
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1)
    # A check: on under its switch, a tap ticks it, and Undo puts it back. Then a list that shows only for one
    # value of a choice: picking that value shows it, and Undo hides it again. Each switch goes back off.
    for search, switch, steps in (("Hide%splayer", "Hide player buttons", ("=Share", "Undo")),
                                  ("proxy", "Fetch playlists through a proxy", ("PerfProd Asia", "Custom URL", "Undo"))):
        adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
        time.sleep(3)
        tap(serial, adb, "Search settings")
        adb("shell", "input", "text", search)
        time.sleep(1.5)
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1)
        tap(serial, adb, switch)
        for step in steps:
            tap(serial, adb, step)
        tap(serial, adb, switch)
        for _ in range(3):
            adb("shell", "input", "keyevent", "KEYCODE_BACK")
            time.sleep(1)
    # The previews: the danmaku's flies while its switch is on, Home's draws its bar.
    adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
    time.sleep(3)
    tap(serial, adb, "Danmaku")
    tap(serial, adb, "Sends live chat messages")
    time.sleep(2)
    # Danmaku needs no restart, so its note (and Undo) is gone by now: a second tap turns it back off.
    tap(serial, adb, "Sends live chat messages")
    tap(serial, adb, "Back")
    tap(serial, adb, "Home and layout")
    tap(serial, adb, "Back")
    # The page about the patch keeps the settings themselves: pause, export and import through Android's file
    # picker, reset and its undo, the hosts, the log, the detailed log (on, saved through the file picker, off),
    # and a report that says where the detailed log is (its share sheet is closed again).
    adb("shell", "rm", "-f", "/sdcard/Download/violatv-settings*.json", "/sdcard/Download/violatv-log-*.txt")
    scroll_to(serial, adb, "About this patch")
    scroll_to(serial, adb, "Pause ViolaTV")
    tap(serial, adb, "Undo")
    scroll_to(serial, adb, "Export settings")
    time.sleep(2)
    tap(serial, adb, "=SAVE")
    time.sleep(2)
    scroll_to(serial, adb, "Import settings")
    time.sleep(2)
    tap(serial, adb, "=violatv-settings.json")
    time.sleep(2)
    tap(serial, adb, "Undo")
    scroll_to(serial, adb, "Reset everything")
    tap(serial, adb, "=Reset")
    tap(serial, adb, "Undo")
    scroll_to(serial, adb, "Where ViolaTV connects")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    scroll_to(serial, adb, "ViolaTV's log")
    tap(serial, adb, "=Copy")
    tap(serial, adb, "Clear the log")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    scroll_to(serial, adb, "Record a detailed log")
    scroll_to(serial, adb, "Save the detailed log")
    time.sleep(2)
    tap(serial, adb, "=SAVE")
    time.sleep(2)
    scroll_to(serial, adb, "Record a detailed log")
    scroll_to(serial, adb, "Report a problem")
    tap(serial, adb, "=Send another way")
    time.sleep(1)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    for _ in range(3):
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1)
    adb("shell", "rm", "-f", "/sdcard/Download/violatv-settings*.json", "/sdcard/Download/violatv-log-*.txt")


def missed_lines(xml_report):
    """`Class.java:12` for every line no test ran (JaCoCo's line coverage: one instruction run is enough)."""
    root = ElementTree.parse(xml_report).getroot()
    missed = []
    for package in root.iter("package"):
        for source in package.iter("sourcefile"):
            for line in source.iter("line"):
                if int(line.get("ci")) == 0 and int(line.get("mi")) > 0:
                    missed.append(f"{package.get('name')}/{source.get('name')}:{line.get('nr')}")
    return missed


def main(argv):
    if len(argv) != 4:
        sys.exit(__doc__)
    serial, apkm, out = argv[1], argv[2], pathlib.Path(argv[3])
    shutil.rmtree(out, ignore_errors=True)
    out.mkdir(parents=True)
    if not JVM_EXEC.exists():
        sys.exit(f"run the extension's JVM tests first: {JVM_EXEC} is missing")
    mpp = coverage_mpp(coverage_dex(out), out)
    os.environ["VIOLATV_MPP"] = str(mpp)
    if patch.main(["patch.py", apkm, str(out / "apply"), "-e", "ViolaTV gates: leave a feature out"]) != 0:
        sys.exit("patching with the coverage build failed")
    device = device_exec(serial, serve_coverage(out / "apply" / "patched.apk", out), out)
    merged = out / "all.exec"
    jacoco("merge", JVM_EXEC, device, "--destfile", merged)
    sources = ROOT / "extensions" / "extension" / "src" / "main" / "java"
    generated = ROOT / "registry" / "build" / "generated" / "extension"
    jacoco("report", merged, "--classfiles", CLASSES, "--sourcefiles", sources, "--sourcefiles", generated,
           "--xml", out / "coverage.xml", "--csv", out / "coverage.csv", "--html", out / "html")
    rows = list(csv.DictReader(open(out / "coverage.csv", encoding="utf-8")))
    for row in rows:
        print(f"  {row['CLASS']}: lines {row['LINE_COVERED']} covered, {row['LINE_MISSED']} missed")
    missed = missed_lines(out / "coverage.xml")
    for line in missed:
        print(f"  NOT RUN {line}")
    print("G3", "FAIL" if missed else "PASS", len(missed))
    return 1 if missed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
