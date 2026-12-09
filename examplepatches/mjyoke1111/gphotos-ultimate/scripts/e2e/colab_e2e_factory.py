"""GPhotos Ultimate — full Colab end-to-end factory (runs inside a Colab session).

Usage (from a workstation with the colab CLI signed in):
    colab new -s gphotos-e2e --high-mem
    colab exec -s gphotos-e2e -f scripts/e2e/colab_e2e_factory.py \
        --env "GITHUB_TOKEN=$TOKEN" --env "BRANCH=main" --timeout 0

Phases:

0. toolchain (JDK17, Android SDK, API29 AOSP image, AVD, morphe-cli, apkeep)
1. clone branch, offline regression suites, build .mpp, verify bindings (8.0 + 8.3), patch+sign
2. boot API29 emulator under TCG
3. install MicroG-RE + patched APK
4. 18-point end-to-end verification with viewport-safe scrolling, screenshots, JSON report
"""
import glob
import json
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

SDK = "/content/android-sdk"
JAVA17 = "/usr/lib/jvm/java-17-openjdk-amd64"
JAVA21 = "/usr/lib/jvm/java-21-openjdk-amd64"
PKG = "app.morphe.android.apps.photos"
WORK = "/content/gphotos-ultimate"
APKS = "/content/e2e/apks"
STOCK = f"{APKS}/stock"
TOOLS = "/content/e2e/tools"
SHOTS = "/content/e2e/screenshots"
TOKEN = os.environ.get("GITHUB_TOKEN", "")
BRANCH = os.environ.get("BRANCH", "main")
SKIP_BUILD = os.environ.get("SKIP_BUILD", "0") == "1"

os.environ["ANDROID_HOME"] = SDK
os.environ["ANDROID_SDK_ROOT"] = SDK
os.environ["JAVA_HOME"] = JAVA17
os.environ["JAVA_TOOL_OPTIONS"] = "-Xlog:os+container=off"
os.environ["ANDROID_I_WANT_MY_TCG"] = "yes"
os.environ["PATH"] = (
    f"{JAVA17}/bin:{SDK}/cmdline-tools/latest/bin:{SDK}/platform-tools:"
    f"{SDK}/emulator:{SDK}/build-tools/35.0.0:{os.environ['PATH']}"
)
for d in (APKS, STOCK, TOOLS, SHOTS):
    os.makedirs(d, exist_ok=True)


def sh(cmd, check=True, mask=None, timeout=2400):
    shown = cmd.replace(mask, "***") if mask else cmd
    print(f"\n$ {shown}", flush=True)
    p = subprocess.Popen(cmd, shell=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                         text=True, executable="/bin/bash")
    for line in p.stdout:
        print(line.replace(mask, "***") if mask else line, end="", flush=True)
    rc = p.wait(timeout=timeout)
    if check and rc != 0:
        raise SystemExit(f"CMD FAILED rc={rc}: {shown}")
    return rc


def adb(cmd, check=False, timeout=120):
    full = f"adb {cmd}"
    r = subprocess.run(full, shell=True, text=True, capture_output=True, timeout=timeout)
    if check and r.returncode != 0:
        raise RuntimeError(f"ADB FAILED ({r.returncode}): {full}\n{r.stdout}\n{r.stderr}")
    return r


signed = f"{APKS}/gphotos-ultimate-8.0.0-signed.apk"

if SKIP_BUILD and os.path.exists(signed) and os.path.exists(f"{APKS}/microg.apk"):
    print("=== SKIP_BUILD=1: reusing verified signed APK & toolchain ===", flush=True)
else:
    if not TOKEN:
        raise SystemExit("GITHUB_TOKEN is required when SKIP_BUILD != 1")
    # ───────────────────────────── PHASE 0: toolchain ─────────────────────────────
    print("=== PHASE 0: Toolchain ===", flush=True)
    sh("apt-get update -qq >/dev/null 2>&1 || true")
    sh("DEBIAN_FRONTEND=noninteractive apt-get install -y -qq openjdk-17-jdk-headless unzip curl jq "
       "libpulse0 libnss3 libgl1 libxcomposite1 libxcursor1 libxi6 libxtst6 libasound2t64 "
       ">/dev/null 2>&1 || true")

    sdkmanager = f"{SDK}/cmdline-tools/latest/bin/sdkmanager"
    if not os.path.exists(sdkmanager):
        sh("curl -sSL -o /tmp/cmdline.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip")
        sh(f"rm -rf /tmp/cmdl && mkdir -p {SDK}/cmdline 2>/dev/null; unzip -q /tmp/cmdline.zip -d /tmp/cmdl && "
           f"mkdir -p {SDK}/cmdline-tools && rm -rf {SDK}/cmdline-tools/latest && "
           f"mv /tmp/cmdl/cmdline-tools {SDK}/cmdline-tools/latest")

    sh(f"yes | {sdkmanager} --sdk_root={SDK} --licenses >/dev/null 2>&1 || true")
    sh(f"{sdkmanager} --sdk_root={SDK} 'platform-tools' 'platforms;android-35' "
       f"'build-tools;35.0.0' 'emulator' 'system-images;android-29;default;x86_64' 2>&1 | tail -3")

    avdmanager = f"{SDK}/cmdline-tools/latest/bin/avdmanager"
    sh(f"echo no | {avdmanager} create avd --force -n gphotos_api29 "
       f"-k 'system-images;android-29;default;x86_64' -d pixel_4 2>&1 | tail -2")
    cfg = os.path.expanduser("~/.android/avd/gphotos_api29.avd/config.ini")
    with open(cfg, "a") as f:
        f.write("\nhw.ramSize=2048\nhw.cpu.ncore=2\ndisk.dataPartition.size=4096M\n"
                "hw.keyboard=yes\nhw.gpu.enabled=yes\nhw.gpu.mode=swiftshader_indirect\n")

    if not os.path.exists(f"{TOOLS}/morphe-cli.jar"):
        sh(f"curl -sSL -o {TOOLS}/morphe-cli.jar "
           f"https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar")
    if not os.path.exists(f"{TOOLS}/apkeep"):
        sh(f"curl -sSL -o {TOOLS}/apkeep https://github.com/EFForg/apkeep/releases/download/1.1.0/apkeep-x86_64-unknown-linux-gnu")
        os.chmod(f"{TOOLS}/apkeep", 0o755)
    if not os.path.exists(f"{APKS}/microg.apk"):
        sh(f"curl -sSL -o {APKS}/microg.apk https://github.com/MorpheApp/MicroG-RE/releases/download/7.5.0/microg-7.5.0.apk")

    STOCK_80 = f"{STOCK}/com.google.android.apps.photos_8.0.0.1011730683.apk"
    STOCK_83 = f"{STOCK}/com.google.android.apps.photos_8.3.0.1032258758.apk"
    for ver, dest in (("8.0.0.1011730683", STOCK_80), ("8.3.0.1032258758", STOCK_83)):
        if not os.path.exists(dest):
            sh(f"{TOOLS}/apkeep -a com.google.android.apps.photos@{ver} -d apk-pure "
               f"-o 'acknowledge_dangers=true,arch=x86_64;arm64-v8a' {STOCK} 2>&1 | tail -2")
            hits = [p for p in glob.glob(f"{STOCK}/*{ver}*") if p.endswith(".apk")]
            if not hits:
                raise SystemExit(f"stock APK missing for {ver}")
            os.rename(hits[0], dest)

    # ───────────────────────── PHASE 1: build + patch + sign ─────────────────────
    print("\n=== PHASE 1: build, verify bindings, patch ===", flush=True)
    if os.path.isdir(f"{WORK}/.git"):
        os.chdir(WORK)
        sh(f"git fetch --depth 1 https://mjyoke1111:{TOKEN}@github.com/mjyoke1111/gphotos-ultimate.git {BRANCH}", mask=TOKEN)
        sh("git reset --hard FETCH_HEAD")
    else:
        sh(f"git clone --depth 1 -b {BRANCH} https://mjyoke1111:{TOKEN}@github.com/mjyoke1111/gphotos-ultimate.git {WORK}", mask=TOKEN)
        os.chdir(WORK)
    sh("git log -1 --oneline")
    sh("bash tests/security/run.sh && bash tests/fixes/run.sh && bash tests/ultimate/run.sh")
    sh(f"./gradlew --no-daemon --console=plain :patches:buildAndroid generatePatchesList "
       f"-Pgpr.user=mjyoke1111 -Pgpr.key={TOKEN} 2>&1 | tail -8", mask=TOKEN)

    mpps = [p for p in glob.glob(f"{WORK}/patches/build/libs/patches-*.mpp")
            if "sources" not in p and "javadoc" not in p]
    if not mpps:
        raise SystemExit("NO_MPP_PRODUCED")
    mpp = sorted(mpps)[-1]
    print(f"BUILT_MPP={mpp} ({os.path.getsize(mpp)} bytes)", flush=True)

    cli = f"{TOOLS}/morphe-cli"
    with open(cli, "w") as f:
        f.write(f"#!/usr/bin/env bash\nexec {JAVA21}/bin/java -Xms256m -Xmx3072m "
                f"-jar {TOOLS}/morphe-cli.jar \"$@\"\n")
    os.chmod(cli, 0o755)

    sh(f"MORPHE_CLI={cli} bash {WORK}/scripts/verify-bindings.sh '{mpp}' '{STOCK_80}' '{STOCK_83}'")

    unsigned = f"{APKS}/gphotos-ultimate-8.0.0-unsigned.apk"
    aligned = f"{APKS}/gphotos-ultimate-8.0.0-aligned.apk"
    ks = f"{TOOLS}/e2e-debug.keystore"
    if not os.path.exists(ks):
        sh(f"keytool -genkeypair -v -keystore '{ks}' -storepass android -keypass android -alias e2e "
           f"-keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=GPhotosUltimateE2E,O=Morphe,C=US'")
    sh(f"rm -f '{unsigned}' '{aligned}' '{signed}'")
    sh(f"{cli} patch -f -p '{mpp}' -e 'GmsCore support' --unsigned -o '{unsigned}' '{STOCK_80}' 2>&1 | tail -4")
    sh(f"zipalign -f -p 4 '{unsigned}' '{aligned}'")
    sh(f"apksigner sign --ks '{ks}' --ks-pass pass:android --key-pass pass:android "
       f"--out '{signed}' '{aligned}'")
    sh(f"apksigner verify --verbose '{signed}' | head -n 6")

# ────────────────────────────── PHASE 2: emulator ─────────────────────────────
print("\n=== PHASE 2: boot emulator ===", flush=True)
sh("pkill -9 -f '[q]emu-system' >/dev/null 2>&1 || true", check=False)
sh("adb kill-server >/dev/null 2>&1 || true")
sh("adb start-server >/dev/null 2>&1 || true")
sh(f"nohup {SDK}/emulator/emulator -avd gphotos_api29 -no-window -no-audio -no-boot-anim "
   f"-no-metrics -accel off -gpu swiftshader_indirect -memory 2048 -cores 2 -no-snapshot-save "
   f"> /content/e2e/emulator.log 2>&1 </dev/null &")

booted = False
for i in range(90):
    time.sleep(5)
    v = adb("shell getprop sys.boot_completed", timeout=20).stdout.strip()
    if i % 6 == 0 or v == "1":
        print(f"[boot {i*5}s] '{v}'", flush=True)
    if v == "1":
        booted = True
        break
if not booted:
    sh("tail -n 30 /content/e2e/emulator.log", check=False)
    raise SystemExit("EMULATOR_BOOT_TIMEOUT")
print("EMULATOR_BOOTED", flush=True)

# ───────────────────────── PHASE 3: install packages ─────────────────────────
print("\n=== PHASE 3: install MicroG + patched APK ===", flush=True)
adb("root", timeout=40)
time.sleep(3)
adb("wait-for-device", timeout=60)
for s in ("shell setprop pm.dexopt.install assume-verified",
          "shell settings put secure anr_show_background 0",
          "shell settings put global show_first_crash_dialog 0",
          "shell svc wifi enable",
          "shell cmd uimode night yes",
          "shell input keyevent KEYCODE_WAKEUP",
          "shell wm dismiss-keyguard"):
    adb(s, timeout=40)

if "app.revanced.android.gms" not in adb("shell pm list packages").stdout:
    adb(f"push {APKS}/microg.apk /data/local/tmp/microg.apk", check=True, timeout=300)
    adb("shell pm install -r -g /data/local/tmp/microg.apk", check=True, timeout=420)
adb("shell rm -f /data/local/tmp/microg.apk", timeout=40)

adb(f"shell am force-stop {PKG}", timeout=40)
adb(f"push '{signed}' /data/local/tmp/gphotos.apk", check=True, timeout=420)
inst = adb("shell pm install -r -g /data/local/tmp/gphotos.apk", timeout=600)
print("pm install:", inst.stdout.strip(), inst.stderr.strip(), flush=True)
if inst.returncode != 0 or "Success" not in inst.stdout:
    raise SystemExit("APK_INSTALL_FAILED")
adb("shell rm -f /data/local/tmp/gphotos.apk", timeout=40)
adb(f"shell pm clear {PKG}", timeout=60)
for perm in ("android.permission.READ_EXTERNAL_STORAGE",
             "android.permission.WRITE_EXTERNAL_STORAGE",
             "android.permission.ACCESS_MEDIA_LOCATION",
             "android.permission.GET_ACCOUNTS",
             "android.permission.READ_CONTACTS"):
    adb(f"shell pm grant {PKG} {perm}", timeout=40)

# ─────────────────────────── PHASE 4: E2E suite ──────────────────────────────
print("\n=== PHASE 4: 18-point E2E ===", flush=True)
results = []


def record(name, ok, detail=""):
    results.append({"check": name, "pass": bool(ok), "detail": detail})
    print(f"[{'PASS' if ok else 'FAIL'}] {name}: {detail}", flush=True)


def parse_nodes(xml_str):
    if not xml_str or "<hierarchy" not in xml_str:
        return []
    try:
        root = ET.fromstring(xml_str[xml_str.index("<hierarchy"):])
    except Exception:
        return []
    out = []
    for n in root.iter("node"):
        txt = n.attrib.get("text", "") or ""
        desc = n.attrib.get("content-desc", "") or ""
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.attrib.get("bounds", ""))
        if m:
            x1, y1, x2, y2 = map(int, m.groups())
            out.append((txt, desc, x1, y1, x2, y2))
    return out


def find_node(xml_str, needle, exact=False):
    for txt, desc, x1, y1, x2, y2 in parse_nodes(xml_str):
        hit = (txt == needle or desc == needle) if exact else (
            needle.lower() in txt.lower() or needle.lower() in desc.lower())
        if hit and (x2 - x1) > 4 and (y2 - y1) > 4:
            return ((x1 + x2) // 2, (y1 + y2) // 2)
    return None


def dump_ui():
    xml = ""
    for _ in range(4):
        try:
            adb("shell rm -f /sdcard/ui.xml", timeout=30)
            adb("shell uiautomator dump /sdcard/ui.xml", timeout=120)
            xml = adb("shell cat /sdcard/ui.xml", timeout=40).stdout
        except Exception as exc:
            print(f"[uidump retry] {exc}", flush=True)
            time.sleep(3)
            continue
        if "isn't responding" in xml:
            for lbl in ("Wait", "Close app"):
                b = find_node(xml, lbl, exact=True)
                if b:
                    adb(f"shell input tap {b[0]} {b[1]}", timeout=40)
                    time.sleep(3)
                    break
            else:
                return xml
            continue
        if "permissioncontroller" in xml or "Allow Photos to access" in xml:
            for lbl in ("ALLOW", "Allow", "While using the app"):
                b = find_node(xml, lbl, exact=True)
                if b:
                    adb(f"shell input tap {b[0]} {b[1]}", timeout=40)
                    time.sleep(3)
                    break
            continue
        return xml
    return xml


m = re.search(r"(\d+)x(\d+)", adb("shell wm size").stdout)
W, H = (int(m.group(1)), int(m.group(2))) if m else (1080, 2280)
print(f"screen={W}x{H}", flush=True)


def swipe_up():
    adb(f"shell input swipe {W//2} {int(H*0.75)} {W//2} {int(H*0.28)} 650", timeout=40)
    time.sleep(2.5)


def swipe_down():
    adb(f"shell input swipe {W//2} {int(H*0.28)} {W//2} {int(H*0.75)} 650", timeout=40)
    time.sleep(2.5)


def scroll_to(needle, max_swipes=14):
    top_safe = int(H * 0.14)
    bot_safe = int(H * 0.84)
    xml = dump_ui()
    node = find_node(xml, needle)
    for _ in range(max_swipes):
        if node and top_safe <= node[1] <= bot_safe:
            break
        if node and node[1] < top_safe:
            swipe_down()
        else:
            swipe_up()
        xml = dump_ui()
        node = find_node(xml, needle)
    return node, xml


def tap(xy, wait=4.0):
    adb(f"shell input tap {xy[0]} {xy[1]}", timeout=40)
    time.sleep(wait)


def shot(name):
    for _ in range(2):
        try:
            adb("shell rm -f /sdcard/sc.png", timeout=30)
            if adb("shell screencap -p /sdcard/sc.png", timeout=120).returncode == 0:
                adb(f"pull /sdcard/sc.png {SHOTS}/{name}", timeout=90)
                if os.path.getsize(f"{SHOTS}/{name}") > 1000:
                    print(f"[shot] {name} {os.path.getsize(f'{SHOTS}/{name}')}B", flush=True)
                    return
        except Exception as exc:
            print(f"[shot retry] {exc}", flush=True)
            time.sleep(3)


def service_fg(expected, wait=40):
    end = time.time() + wait
    dump = ""
    while time.time() < end:
        dump = adb(f"shell dumpsys activity services {PKG}", timeout=60).stdout
        running = "FullSpeedNetworkService" in dump and "isForeground=true" in dump
        if running == expected:
            return True, dump
        time.sleep(2)
    return False, dump


def notif_live():
    nd = adb("shell dumpsys notification --noredact", timeout=60).stdout
    return any("id=49102" in ln and PKG in ln for ln in nd.splitlines())


adb("logcat -c", timeout=40)
dump_ui()

pkgs = adb("shell pm list packages", timeout=60).stdout
record("MicroG-RE 7.5.0 installed", "app.revanced.android.gms" in pkgs, "app.revanced.android.gms")
record("Patched GPhotos Ultimate 8.0.0 installed", PKG in pkgs, PKG)

print("\n--- 3/4: cold launch + stock-first ---", flush=True)
adb(f"shell am start -W -n {PKG}/com.google.android.apps.photos.home.HomeActivity", timeout=180)
time.sleep(12)
dump_ui()
pid = adb(f"shell pidof {PKG}", timeout=40).stdout.strip()
svc = adb(f"shell dumpsys activity services {PKG}", timeout=60).stdout
record("Cold launch HomeActivity alive", bool(pid), f"pid={pid}")
record("Stock-first: FullSpeed service OFF by default",
       not ("FullSpeedNetworkService" in svc and "isForeground=true" in svc), "off")
shot("emu-01-home.png")

print("\n--- 5: Morphe Settings ---", flush=True)
adb(f"shell am start -W -n {PKG}/com.google.android.apps.photos.settings.InternalActivity", timeout=180)
time.sleep(10)
ui = dump_ui()
ok = all(s in ui for s in ("Morphe Settings", "Full-Speed Background Network", "Backup Health"))
record("Morphe Settings renders Ultimate sections", ok, "title+speed+health")
shot("emu-02-settings-top.png")

print("\n--- 6: schedule dialog + enable ---", flush=True)
node = find_node(ui, "Speed Schedule") or find_node(ui, "Speed Schedule & Guards")
if node:
    tap(node)
    dlg = dump_ui()
    good = all(s in dlg for s in ("Start: 23:00", "End: 07:00", "Wi-Fi Only Guard"))
    record("Schedule dialog renders pickers, presets, guards", good, "23:00-07:00 + guards")
    shot("emu-03-schedule-dialog.png")
    mnode = find_node(dlg, "Hold foreground DataSync priority") or find_node(dlg, "Full-Speed Background Network")
    if mnode:
        tap(mnode, 2.5)
    apply_btn = find_node(dlg, "Apply", exact=True)
    if apply_btn:
        tap(apply_btn, 5.0)
else:
    record("Schedule dialog renders pickers, presets, guards", False, "row not found")

fg, _ = service_fg(True, 20)
pwr = adb("shell dumpsys power", timeout=60).stdout
locked = "MorphePhotos:FullSpeedNetwork" in pwr
record("Foreground DataSync service active", fg, f"isForeground={fg}")
record("WakeLock + notification(49102) active", locked and notif_live(), f"wake={locked} notif={notif_live()}")

print("\n--- 9: unfocused survival ---", flush=True)
adb("shell input keyevent KEYCODE_HOME", timeout=40)
time.sleep(6)
svc = adb(f"shell dumpsys activity services {PKG}", timeout=60).stdout
record("Service survives app unfocus",
       "FullSpeedNetworkService" in svc and "isForeground=true" in svc, "bg on")

print("\n--- 10: live chip ---", flush=True)
adb(f"shell am start -W -n {PKG}/com.google.android.apps.photos.settings.InternalActivity", timeout=180)
time.sleep(6)
ui2 = dump_ui()
record("Settings chip shows Full Active", "Full Active" in ui2 or "Boosting now" in ui2, "live chip")
shot("emu-04-settings-active.png")

print("\n--- 11: schedule window + alarm ---", flush=True)
node = find_node(ui2, "Speed Schedule")
if node:
    tap(node)
    dlg2 = dump_ui()
    preset = find_node(dlg2, "Overnight 23:00")
    if preset:
        tap(preset, 2.5)
    apply2 = find_node(dlg2, "Apply", exact=True)
    if apply2:
        tap(apply2, 4.0)
prefs = adb(f"shell cat /data/data/{PKG}/shared_prefs/morphe_settings.xml", timeout=60).stdout
alarms = adb("shell dumpsys alarm", timeout=60).stdout
saved = ('name="morphe_full_speed_schedule_enabled" value="true"' in prefs
         and 'name="morphe_full_speed_start_minutes" value="1380"' in prefs
         and 'name="morphe_full_speed_end_minutes" value="420"' in prefs)
alarm_ok = "FULL_SPEED_SCHEDULE_TICK" in alarms or "FullSpeedScheduleReceiver" in alarms
record("Schedule window saved + AlarmManager tick registered", saved and alarm_ok,
       f"prefs={saved} alarm={alarm_ok}")

print("\n--- 12: cold restart auto-restore ---", flush=True)
ui3 = dump_ui()
node = find_node(ui3, "Speed Schedule")
if node:
    tap(node)
    dlg3 = dump_ui()
    sw = find_node(dlg3, "Schedule Speed Window")
    if sw:
        tap(sw, 2.0)
    apply3 = find_node(dlg3, "Apply", exact=True)
    if apply3:
        tap(apply3, 4.0)
adb(f"shell am force-stop {PKG}", timeout=60)
time.sleep(3)
adb(f"shell am start -W -n {PKG}/com.google.android.apps.photos.settings.InternalActivity", timeout=180)
ok_restart, _ = service_fg(True, 45)
time.sleep(10)
svc = adb(f"shell dumpsys activity services {PKG}", timeout=60).stdout
stable = ok_restart and "FullSpeedNetworkService" in svc and "isForeground=true" in svc
record("Auto-restore after force-stop + cold relaunch", stable, f"stable10s={stable}")

print("\n--- 13: disable ---", flush=True)
ui4 = dump_ui()
sw = find_node(ui4, "Prevents Android background throttling") or find_node(ui4, "Full-Speed Background Network")
if sw:
    tap(sw, 5.0)
stopped, _ = service_fg(False, 16)
prefs = adb(f"shell cat /data/data/{PKG}/shared_prefs/morphe_settings.xml", timeout=60).stdout
record("Disable stops service cleanly",
       stopped and 'name="morphe_full_speed_enabled" value="false"' in prefs,
       f"stopped={stopped} prefOff={'value=\"false\"' in prefs}")

print("\n--- 14: pipeline ledger ---", flush=True)
node, uiL = scroll_to("Pipeline & Storage Ledger")
if node:
    tap(node, 5.0)
    led = dump_ui()
    dlg_open = "Backup Pipeline Ledger" in led or "Backup Identity & Quota Policy" in led
    ok = (dlg_open
          and ("Pixel XL" in led or "Pixel 5" in led)
          and "GmsCore / Play Services: Detected" in led
          and "Patch-time Toolkit bindings: Bound" in led)
    record("Pipeline ledger verifies spoof/GmsCore/bindings", ok,
           f"spoof={('Pixel XL' in led or 'Pixel 5' in led)} gms={'GmsCore / Play Services: Detected' in led} bindings={'Patch-time Toolkit bindings: Bound' in led}")
    shot("emu-05-pipeline-ledger.png")
    if dlg_open:
        cancel = find_node(led, "Cancel", exact=True)
        if cancel:
            tap(cancel, 3.0)
        else:
            adb("shell input keyevent KEYCODE_BACK", timeout=40)
            time.sleep(3)
else:
    record("Pipeline ledger verifies spoof/GmsCore/bindings", False, "row not found")

print("\n--- 15/16: comfort & cleanup ---", flush=True)
node, _ = scroll_to("Quiet Google Photos")
if node:
    tap(node, 5.0)
    cd = dump_ui()
    dlg_open = "Comfort & Cleanup" in cd or "Quiet Memories Explore" in cd
    ok = dlg_open and "Quiet Memories Explore" in cd and "Hide Photo Puzzle card" in cd
    record("Comfort dialog renders declutter filters", ok, "7 filters")
    if dlg_open:
        q = find_node(cd, "Quiet Memories Explore")
        if q:
            tap(q, 3.0)
        shot("emu-06-comfort.png")
        ph = adb(f"shell grep 45763041 /data/data/{PKG}/shared_prefs/com.google.android.apps.photos.phenotype.xml", timeout=60).stdout
        record("Comfort writes phenotype flag 45763041=false", 'value="false"' in ph, ph.strip()[:80])
        rst = find_node(dump_ui(), "Reset All", exact=True)
        if rst:
            tap(rst, 3.5)
        else:
            cancel = find_node(dump_ui(), "Cancel", exact=True)
            if cancel:
                tap(cancel, 3.0)
            else:
                adb("shell input keyevent KEYCODE_BACK", timeout=40)
                time.sleep(2)
    else:
        record("Comfort writes phenotype flag 45763041=false", False, "dialog did not open")
else:
    record("Comfort dialog renders declutter filters", False, "row not found")
    record("Comfort writes phenotype flag 45763041=false", False, "skipped")

print("\n--- 17: flag snapshots ---", flush=True)
node, _ = scroll_to("Flag Snapshots", max_swipes=14)
if node:
    tap(node, 5.0)
    sd = dump_ui()
    save = find_node(sd, "Save Snapshot", exact=True)
    if save:
        tap(save, 5.0)
        sd2 = dump_ui()
        files = adb(f"shell ls /data/data/{PKG}/files/morphe_flag_snapshots/", timeout=60).stdout.strip()
        ok = ("Matches current flags" in sd2 or "Snapshot " in sd2) and ("snap_" in files)
        record("Flag snapshot saved + diff rendered", ok, files[:80])
        shot("emu-07-flag-snapshots.png")
        cancel = find_node(sd2, "Cancel", exact=True)
        if cancel:
            tap(cancel, 2.5)
        else:
            adb("shell input keyevent KEYCODE_BACK", timeout=40)
    else:
        record("Flag snapshot saved + diff rendered", False, "save button missing")
else:
    record("Flag snapshot saved + diff rendered", False, "row not found")

print("\n--- 18: crash scan ---", flush=True)
log = adb("logcat -d", timeout=90).stdout
fatals = [ln for ln in log.splitlines()
          if "FATAL EXCEPTION" in ln or "RemoteServiceException" in ln
          or f"AndroidRuntime: Process: {PKG}" in ln]
record("Zero FATAL/RemoteServiceException", not fatals, f"fatalLines={len(fatals)}")
if fatals:
    print("\n".join(fatals[:15]), flush=True)

passed = sum(1 for r in results if r["pass"])
git_sha = ""
if os.path.isdir(f"{WORK}/.git"):
    git_sha = subprocess.run(["git", "-C", WORK, "rev-parse", "--short", "HEAD"],
                             text=True, capture_output=True).stdout.strip()
report = {
    "commit": git_sha,
    "android_release": adb("shell getprop ro.build.version.release", timeout=30).stdout.strip(),
    "android_sdk": adb("shell getprop ro.build.version.sdk", timeout=30).stdout.strip(),
    "total": len(results),
    "passed": passed,
    "results": results,
}
with open("/content/e2e/e2e_results.json", "w") as f:
    json.dump(report, f, indent=2)
print(f"\n=== E2E SUMMARY {passed}/{len(results)} ===", flush=True)
for r in results:
    print(f"  [{'PASS' if r['pass'] else 'FAIL'}] {r['check']} — {r['detail']}", flush=True)
shot("emu-08-final.png")
if passed != len(results):
    sys.exit(1)
print("E2E_ALL_PASSED", flush=True)
