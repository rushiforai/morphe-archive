"""Gate G3 (E2): every line of the extension runs in a test, on the JVM or on a device.

Steps:
  1. instrument the extension's classes with JaCoCo (offline) and dex them with JaCoCo's runtime,
  2. run the Android appearance checks in an isolated app, then swap the same dex into a copy of the patches file and patch Twitch with it,
  3. add jacoco-agent.properties to the APK, so the runtime serves its data over TCP, and re-sign,
  4. install, launch, and dump the data through `adb forward`,
  5. merge with the JVM tests' data and fail on any line no test ran.
The coverage build never ships: only the gates make it, signed with the gates' throwaway key.

usage: python -I gates/coverage.py <serial> <twitch.apkm> <out-dir>
"""
import base64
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
    return sign_test_apk(unsigned, out / "coverage.apk")


def sign_test_apk(unsigned, aligned):
    run(BUILD_TOOLS / ("zipalign.exe" if os.name == "nt" else "zipalign"), "-p", "-f", "4", unsigned, aligned)
    unsigned.unlink()
    signer = BUILD_TOOLS / ("apksigner.bat" if os.name == "nt" else "apksigner")
    run(signer, "sign", "--ks", patch.test_keystore(), "--ks-pass", f"pass:{patch.KEY}", "--ks-key-alias", patch.KEY,
        "--key-pass", f"pass:{patch.KEY}", aligned, shell=os.name == "nt")
    return aligned


APPEARANCE = "io.github.sabopura.violatv.appearancetest"
INSTRUMENTATION = "io.github.sabopura.violatv.appearance.AppearanceCheck"


def appearance_apk(dex, out):
    """A self-instrumented, offline test host. Only the measured extension dex is shared with the Twitch run."""
    manifest = out / "AndroidManifest.xml"
    manifest.write_text(f"""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="{APPEARANCE}">
    <application />
    <instrumentation android:name="{INSTRUMENTATION}" android:targetPackage="{APPEARANCE}" />
</manifest>""", encoding="utf-8")
    unsigned = out / "appearance-unsigned.apk"
    run(BUILD_TOOLS / "aapt2", "link", "-I", ANDROID_JAR, "--manifest", manifest,
        "--min-sdk-version", "31", "--target-sdk-version", "37", "-o", unsigned)
    classes = out / "appearance-classes"
    classes.mkdir()
    classpath = os.pathsep.join(map(str, [ANDROID_JAR, CLASSES, JACOCO_RUNTIME]))
    run(patch.JAVA.with_name("javac"), "--release", "17", "-encoding", "UTF-8", "-proc:none", "-cp", classpath,
        "-d", classes, ROOT / "gates" / "AppearanceCheck.java")
    run(patch.JAVA, "-cp", BUILD_TOOLS / "lib" / "d8.jar", "com.android.tools.r8.D8", "--min-api", "31",
        "--lib", ANDROID_JAR, "--classpath", CLASSES, "--classpath", JACOCO_RUNTIME, "--output", classes,
        *classes.rglob("*.class"))
    with zipfile.ZipFile(unsigned, "a") as z:
        z.write(dex, "classes.dex")
        z.write(classes / "classes.dex", "classes2.dex")
        z.writestr("jacoco-agent.properties", "output=none\n")
    return sign_test_apk(unsigned, out / "appearance.apk")


def appearance_data(report):
    data = re.search(r"^INSTRUMENTATION_RESULT: coverage=(\S+)$", report, re.MULTILINE)
    if not data or not re.search(r"^INSTRUMENTATION_CODE: -1$", report, re.MULTILINE):
        error = re.search(r"^INSTRUMENTATION_RESULT: error=(.*)$", report, re.MULTILINE)
        sys.exit("G3 Android appearance check failed: " + (error[1] if error else report[-500:]))
    return base64.b64decode(data[1], validate=True)


def appearance_exec(serial, dex, out):
    apk = appearance_apk(dex, out)
    adb = lambda *args: run(ADB, "-s", serial, *args, timeout=120)
    if f"package:{APPEARANCE}" in adb("shell", "pm", "list", "packages", APPEARANCE).splitlines():
        sys.exit(f"G3 test package already installed: {APPEARANCE}")
    if "Success" not in adb("install", "-R", apk):
        sys.exit("G3 appearance test installation failed")
    try:
        report = adb("shell", "am", "instrument", "-w", f"{APPEARANCE}/{INSTRUMENTATION}")
        destination = out / "appearance.exec"
        destination.write_bytes(appearance_data(report))
        return destination
    finally:
        adb("uninstall", APPEARANCE)


def device_exec(serial, apk, out):
    adb = lambda *a, timeout=600: subprocess.run([ADB, "-s", serial, *map(str, a)], capture_output=True, text=True,
                                                  encoding="utf-8", errors="replace", timeout=timeout).stdout
    # The app's private files take root to write, and a freshly started emulator's adb isn't root (G3 then
    # failed only on the runs that restarted the emulator: the newer version was never kept, so its notice never showed).
    adb("root")
    adb("wait-for-device")
    adb("uninstall", PACKAGE)
    if "Success" not in adb("install", "-r", apk):
        sys.exit("install failed")
    adb("shell", "settings", "put", "global", "heads_up_notifications_enabled", "0")
    adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/{PACKAGE}.core.LandingActivity")
    time.sleep(4)
    close_floating_players(adb)
    plant_newer_version(adb, out)
    try:
        drive_settings(serial, adb)
        adb("forward", f"tcp:{PORT}", f"tcp:{PORT}")
        try:
            destination = out / "device.exec"
            jacoco("dump", "--address", "127.0.0.1", "--port", PORT, "--destfile", destination)
            return destination
        finally:
            adb("forward", "--remove", f"tcp:{PORT}")
    finally:
        adb("uninstall", PACKAGE)


UPDATE_FILE = f"/data/data/{PACKAGE}/shared_prefs/violatv_update.xml"
NEWER = "99.0.0"


def plant_newer_version(adb, out):
    """Keeps a newer ViolaTV as if an earlier check had found one, and no check time, so the settings' first top
    draws the new version notice and then checks for real (see [notice_heard])."""
    text = f"<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n    <string name=\"latest\">{NEWER}</string>\n</map>\n"
    local = out / "violatv_update.xml"
    local.write_bytes(text.encode("utf-8"))
    data = f"/data/data/{PACKAGE}"
    uid = adb("shell", "stat", "-c", "%u", data).strip()
    adb("push", local, "/data/local/tmp/violatv_update.xml")
    adb("shell", f"mkdir -p {data}/shared_prefs && cp /data/local/tmp/violatv_update.xml {UPDATE_FILE} && "
                 f"chown {uid}:{uid} {data}/shared_prefs {UPDATE_FILE} && chmod 660 {UPDATE_FILE} && restorecon -R {data}/shared_prefs")
    if kept_latest(adb("shell", "cat", UPDATE_FILE)) != NEWER:
        sys.exit(f"settings screen: could not keep a newer version in {UPDATE_FILE} (is adb root?)")


def kept_latest(xml):
    """The newest version the app's update file keeps, or None (no file, or none kept)."""
    match = re.search(r'<string name="latest">([^<]*)</string>', xml)
    return match.group(1) if match else None


def notice_heard(adb, wait=40):
    """On the settings' first top: it drew the planted newer version's notice before it checked (both in showTop),
    and the real check's answer, this bundle's version, takes the notice away again (heard() draws the top anew).
    This waits on the top until the answer is kept and the notice is gone, so the check and heard() run whatever
    the network's speed; the check gives up within 10 seconds, so an answer is in long before [wait] ends."""
    end = time.time() + wait
    seen = False
    while time.time() < end:
        shown = f"ViolaTV {NEWER} is out" in " ".join(texts(adb))
        seen |= shown
        latest = kept_latest(adb("shell", "cat", UPDATE_FILE))
        if latest != NEWER and not shown:
            print(f"settings screen: the new version notice {'showed' if seen else 'was gone by the first look'}"
                  f", and the check kept {latest}")
            return True
        time.sleep(1)
    print(f"settings screen: no answer to the new version check in {wait} s (offline?); the notice "
          f"{'shows' if seen else 'never showed'}")
    return False


def close_floating_players(adb):
    """Stops the apps whose player floats over the screen (picture-in-picture, left by an earlier test): it
    covers the bottom of the settings screen, where Undo shows."""
    tasks = adb("shell", "dumpsys", "activity", "activities")
    for package in sorted(set(re.findall(r"Task\{\w+ #\d+ type=\w+ A=\d+:([\w.]+) .*mode=pinned", tasks))):
        print(f"settings screen: stopping {package}, whose player floats over it")
        adb("shell", "am", "force-stop", package)


def screen(adb):
    """The views on the screen now (uiautomator's dump), clearing stale dumps first."""
    for _ in range(3):
        adb("shell", "rm", "-f", "/sdcard/violatv-ui.xml")
        adb("shell", "uiautomator", "dump", "/sdcard/violatv-ui.xml")
        xml = adb("shell", "cat", "/sdcard/violatv-ui.xml")
        if "<" in xml:
            # Parsed as XML: a text or description may hold ">", which cuts a regular expression's node short.
            return list(ElementTree.fromstring(xml[xml.index("<"):]).iter("node")) if "<" in xml else []
        time.sleep(1)
    return []


def texts(adb):
    return [node.get("text", "") + node.get("content-desc", "") for node in screen(adb)]


def tap(serial, adb, wanted, required=True, *, settle=1.5):
    """Taps the first view whose text or description contains [wanted] (is it, after a leading "="); fails when there is none."""
    exact = wanted.startswith("=")
    wanted = wanted.lstrip("=")
    nodes = screen(adb)
    for node in nodes:
        shown = node.get("text", "") + node.get("content-desc", "")
        if (shown == wanted) if exact else (wanted in shown):
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
            adb("shell", "input", "tap", (x1 + x2) // 2, (y1 + y2) // 2)
            time.sleep(settle)
            return True
    if not required:
        return False
    shown = [node.get("text") or node.get("content-desc") for node in nodes if node.get("text") or node.get("content-desc")]
    # Why the screen is not what the steps expect: a crash or the activity that came up shows in the device's log.
    log = adb("logcat", "-d", "-v", "brief", "-t", "400")
    clues = [line for line in log.splitlines()
             if "FATAL" in line or "AndroidRuntime" in line or "ActivityTaskManager" in line or " ViolaTV " in line]
    for line in clues[-40:]:
        print("  log:", line[:240])
    sys.exit(f"settings screen: nothing shows {wanted!r}; it shows {shown}")


def undo_self_repair(serial, adb):
    """Undo lasts four seconds. Start looking immediately and check that both taps took effect."""
    settings = f"/data/data/{PACKAGE}/shared_prefs/violatv_settings.xml"
    for label, expected in (("Self-repair", "false"), ("=Undo", "true")):
        tap(serial, adb, label, settle=0)
        for _ in range(6):
            time.sleep(0.1)
            try:
                prefs = ElementTree.fromstring(adb("shell", "cat", settings))
            except ElementTree.ParseError:
                continue  # SharedPreferences may still be writing the file.
            if prefs.find(f"boolean[@name='core.self_repair'][@value='{expected}']") is not None:
                break
        else:
            sys.exit(f"settings screen: expected core.self_repair={expected} after tapping {label}")


def drag_slider(adb):
    """Drags the first slider from a fifth of its width to two thirds, scrolling the page down until one shows (it
    sits under its feature's description); fails when none does."""
    for _ in range(5):
        for node in screen(adb):
            if node.get("class") == "android.widget.SeekBar":
                x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
                y = (y1 + y2) // 2
                adb("shell", "input", "swipe", x1 + (x2 - x1) // 5, y, x1 + (x2 - x1) * 2 // 3, y, 800)
                # Undo shows for a few seconds only.
                time.sleep(0.5)
                return
        adb("shell", "input", "swipe", 540, 1600, 540, 1000, 400)
        time.sleep(1)
    sys.exit("settings screen: no slider shows")


def search_for(adb, typed, wanted):
    """Types [typed] into the focused search field and waits for a result showing [wanted]. Keys sent while the field
    is still taking focus can be lost (the field then shows only its hint), so it clears the field and types again."""
    for _ in range(2):
        adb("shell", "input", "text", typed)
        for _ in range(4):
            time.sleep(1.5)
            if any(wanted in node.get("text", "") + node.get("content-desc", "") for node in screen(adb)):
                return
        adb("shell", "input", "keyevent", *(["KEYCODE_DEL"] * (len(typed) + 4)))
        time.sleep(1)


def scroll_to(serial, adb, wanted):
    """Scrolls the page down until a view shows [wanted], then taps it."""
    for _ in range(8):
        if tap(serial, adb, wanted, required=False):
            return
        adb("shell", "input", "swipe", 540, 1800, 540, 900, 400)
        time.sleep(1)
    tap(serial, adb, wanted)


def drive_settings(serial, adb):
    """Every path of the settings screen once: the new version notice and its check, the masthead's "See why", a
    switch and its undo, a group, a choice, its options and its undo, a list, Back, the search, checks, a list shown
    by a choice, the previews, and the page about the patch with its own settings. The coverage build leaves push
    notifications out, so "not available" shows."""
    adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
    time.sleep(3)
    notice_heard(adb)
    # The ways to start: on the first visit a tile opens their page at its own, where nothing changes until a button;
    # back on the top, Later folds the card into a row, which opens the same page. There a way's button turns its
    # features on and its row keeps Undo, which puts back what the button changed.
    tap(serial, adb, "=Enjoy chat")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    tap(serial, adb, "=Later")
    scroll_to(serial, adb, "=Ways to start")
    tap(serial, adb, "=Turn them all on")
    tap(serial, adb, "=Undo")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    # "See why" opens the health list: the feature left out offers a report (its dialog closes on Copy), and a
    # working feature's row opens its page, where its switch and undo run.
    scroll_to(serial, adb, "See why")
    tap(serial, adb, "=Report")
    tap(serial, adb, "=Copy")
    tap(serial, adb, "=Self-repair: turn off a feature that fails")
    undo_self_repair(serial, adb)
    for _ in range(2):
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.5)
    # A skipped patch replaces the masthead's information button with the health alert.
    scroll_to(serial, adb, "=All settings")
    scroll_to(serial, adb, "=About this patch")
    tap(serial, adb, "=Back")
    # The notification check: its row on the first page opens each step a notification takes to the phone. Its
    # first line opens nothing (a fresh install lacks the permission, whose line would open Android's settings).
    scroll_to(serial, adb, "=Notifications")
    tap(serial, adb, "=Google Play services")
    tap(serial, adb, "=Back")
    # A choice: its box drops its options down; picking one saves it, and Undo puts the old one back.
    adb("shell", "input", "swipe", 540, 500, 540, 2020, 300)
    time.sleep(1)
    scroll_to(serial, adb, "=Player")
    # Build and detach the live-caption model status row without enabling transcription.
    tap(serial, adb, "=Playback")
    tap(serial, adb, "=Playback")
    tap(serial, adb, "=Quality and delay")
    scroll_to(serial, adb, "Source (best)")
    # Exactly the option: Save data and battery's row above the switches names 480p too.
    tap(serial, adb, "=480p")
    tap(serial, adb, "Undo")
    # The header scrolls out of view and "Back" can match the Background audio hint.
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    # A list: its field keeps what is typed, one entry per line.
    scroll_to(serial, adb, "=Chat")
    tap(serial, adb, "Show preview")
    scroll_to(serial, adb, "=Filters")
    scroll_to(serial, adb, "A word or phrase per line")
    adb("shell", "input", "text", "spoiler")
    time.sleep(1)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1)
    tap(serial, adb, "=Back")
    adb("shell", "input", "swipe", 540, 600, 540, 1900, 300)
    time.sleep(1)
    tap(serial, adb, "Search settings")
    search_for(adb, "self", "Self-repair")
    tap(serial, adb, "Self-repair")
    for _ in range(3):
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1)
    # A check: on under its switch, a tap ticks it, and Undo puts it back. Then a list that shows only for one
    # value of a choice: picking that value shows it, and Undo hides it again. Each switch goes back off.
    for search, switch, steps in (("Hide%splayer", "Hide controls", ("=Share", "Undo")),
                                  ("proxy", "Get live streams through an ad-free proxy (advanced)", ("Luminous Asia", "Custom URL", "Undo"))):
        adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
        time.sleep(3)
        tap(serial, adb, "Search settings")
        search_for(adb, search, switch)
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1)
        tap(serial, adb, switch)
        for step in steps:
            if step == "Undo":
                tap(serial, adb, step)
            else:
                scroll_to(serial, adb, step)
        if not tap(serial, adb, switch, required=False):
            adb("shell", "input", "swipe", 540, 600, 540, 1900, 300)
            time.sleep(1)
            tap(serial, adb, switch)
        for _ in range(3):
            adb("shell", "input", "keyevent", "KEYCODE_BACK")
            time.sleep(1)
    # The search finds Quiet watching too: its button there turns its switches on and shows them, and Undo puts back
    # only what the button changed.
    adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
    time.sleep(3)
    tap(serial, adb, "Search settings")
    search_for(adb, "quiet", "Quiet watching")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1)
    tap(serial, adb, "=Turn them all on")
    tap(serial, adb, "Undo")
    for _ in range(2):
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1)
    # A slider: shown under its switch once it is on; dragging its thumb moves it step by step, letting go offers
    # Undo, which puts it back. The switch goes back off.
    adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
    time.sleep(3)
    tap(serial, adb, "Search settings")
    # Typed in lower case, so the field does not read as the feature's name.
    search_for(adb, "stream%stint", "Tint the screen with the stream's color")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1)
    tap(serial, adb, "=Tint the screen with the stream's color")
    drag_slider(adb)
    tap(serial, adb, "Undo")
    # Back up to the switch, which the page may have scrolled past to show the slider.
    for _ in range(3):
        if tap(serial, adb, "=Tint the screen with the stream's color", required=False):
            break
        adb("shell", "input", "swipe", 540, 1000, 540, 1600, 400)
        time.sleep(1)
    else:
        tap(serial, adb, "=Tint the screen with the stream's color")
    for _ in range(3):
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1)
    # The previews: the danmaku's flies while its switch is on, Home's draws its bar.
    adb("shell", "am", "start", "-a", "android.intent.action.APPLICATION_PREFERENCES", "-p", PACKAGE)
    time.sleep(3)
    scroll_to(serial, adb, "=All settings")
    scroll_to(serial, adb, "=Danmaku")
    tap(serial, adb, "=Fly chat across the video (danmaku)")
    time.sleep(2)
    # Danmaku needs no restart, so its note (and Undo) is gone by now: a second tap turns it back off.
    tap(serial, adb, "=Fly chat across the video (danmaku)")
    tap(serial, adb, "=Back")
    scroll_to(serial, adb, "=Home and layout")
    tap(serial, adb, "Show preview")
    # Quiet watching's button turns its switches on at once, and Undo puts back what it changed. Scrolled down, the
    # preview pinned over the page folds, and opens again at the top.
    scroll_to(serial, adb, "=Turn them all on")
    tap(serial, adb, "Undo")
    adb("shell", "input", "swipe", 540, 1800, 540, 900, 400)
    time.sleep(1)
    adb("shell", "input", "swipe", 540, 900, 540, 2000, 300)
    adb("shell", "input", "swipe", 540, 900, 540, 2000, 300)
    time.sleep(1)
    tap(serial, adb, "=Back")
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


def total_lines(xml_report):
    """Total executable lines in JaCoCo XML report (0 means nothing was measured)."""
    root = ElementTree.parse(xml_report).getroot()
    return sum(1 for package in root.iter("package") for source in package.iter("sourcefile")
               for line in source.iter("line") if int(line.get("ci")) > 0 or int(line.get("mi")) > 0)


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
    dex = coverage_dex(out)
    appearance = appearance_exec(serial, dex, out)
    mpp = coverage_mpp(dex, out)
    os.environ["VIOLATV_MPP"] = str(mpp)
    if patch.main(["patch.py", apkm, str(out / "apply"), "-e", "ViolaTV gates: leave a feature out"]) != 0:
        sys.exit("patching with the coverage build failed")
    device = device_exec(serial, serve_coverage(out / "apply" / "patched.apk", out), out)
    merged = out / "all.exec"
    jacoco("merge", JVM_EXEC, appearance, device, "--destfile", merged)
    sources = ROOT / "extensions" / "extension" / "src" / "main" / "java"
    generated = ROOT / "registry" / "build" / "generated" / "extension"
    jacoco("report", merged, "--classfiles", CLASSES, "--sourcefiles", sources, "--sourcefiles", generated,
           "--xml", out / "coverage.xml", "--csv", out / "coverage.csv", "--html", out / "html")
    rows = list(csv.DictReader(open(out / "coverage.csv", encoding="utf-8")))
    for row in rows:
        print(f"  {row['CLASS']}: lines {row['LINE_COVERED']} covered, {row['LINE_MISSED']} missed")
    if total_lines(out / "coverage.xml") == 0:
        print("G3 FAIL: coverage report holds 0 executable lines, so nothing was verified")
        return 2
    missed = missed_lines(out / "coverage.xml")
    for line in missed:
        print(f"  NOT RUN {line}")
    print("G3", "FAIL" if missed else "PASS", len(missed))
    return 1 if missed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
