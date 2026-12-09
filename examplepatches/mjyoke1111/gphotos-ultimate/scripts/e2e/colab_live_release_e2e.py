"""GPhotos Ultimate — Turbo Live-Release E2E Verifier (Colab CPU High-RAM).

Tests the EXACT live published `patches-<VERSION>.mpp` from GitHub Releases against any
supported stock Google Photos APK (e.g. 8.0.0.1011730683 stable anchor or 8.3.0.1032258758 latest):
  1. Parallel toolchain + stock APK + live published .mpp + SHA256SUMS download
  2. Verified SHA-256 match (`sha256sum -c`) + 100% patch-time bindings (`verify-bindings.sh`)
  3. Real `morphe-cli patch` + `zipalign` + `apksigner verify` (v2+v3)
  4. 4-vCPU / 3 GB RAM Android 10 (API 29) AOSP emulator boot
  5. MicroG-RE 7.5.0 + patched Google Photos install
  6. 19-point live runtime E2E (including v1.0.0 badge check, foreground DataSync service,
     WakeLock + notification 49102, unfocused survival, AlarmManager schedule, cold-restart
     auto-restore, clean disable, Pipeline Ledger, Comfort & Cleanup Phenotype write,
     Flag Snapshots save + diff, zero FATAL/RemoteServiceException crashes) + 6 screenshots.
"""
import concurrent.futures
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
BASE = "/content/e2e"
APKS = f"{BASE}/apks"
STOCK = f"{APKS}/stock"
TOOLS = f"{BASE}/tools"
SHOTS = f"{BASE}/screenshots"

RELEASE_TAG = os.environ.get("RELEASE_TAG", "v1.0.0")
RELEASE_VER = RELEASE_TAG.lstrip("v")
TARGET_VER = os.environ.get("TARGET_VERSION", "8.0.0.1011730683")
REPO = os.environ.get("REPO", "mjyoke1111/gphotos-ultimate")

os.environ["ANDROID_HOME"] = SDK
os.environ["ANDROID_SDK_ROOT"] = SDK
os.environ["JAVA_HOME"] = JAVA17
os.environ["JAVA_TOOL_OPTIONS"] = "-Xlog:os+container=off"
os.environ["ANDROID_I_WANT_MY_TCG"] = "yes"
os.environ["PATH"] = (
    f"{JAVA17}/bin:{SDK}/cmdline-tools/latest/bin:{SDK}/platform-tools:"
    f"{SDK}/emulator:{SDK}/build-tools/35.0.0:{os.environ['PATH']}"
)
for d in (BASE, APKS, STOCK, TOOLS, SHOTS):
    os.makedirs(d, exist_ok=True)


def sh(cmd, check=True, timeout=1800):
    print(f"\n$ {cmd}", flush=True)
    p = subprocess.Popen(cmd, shell=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                         text=True, executable="/bin/bash")
    lines = []
    for line in p.stdout:
        print(line, end="", flush=True)
        lines.append(line)
    rc = p.wait(timeout=timeout)
    if check and rc != 0:
        raise SystemExit(f"CMD FAILED rc={rc}: {cmd}")
    return rc, "".join(lines)


def adb(cmd, check=False, timeout=120):
    full = f"adb {cmd}"
    r = subprocess.run(full, shell=True, text=True, capture_output=True, timeout=timeout)
    if check and r.returncode != 0:
        raise RuntimeError(f"ADB FAILED ({r.returncode}): {full}\n{r.stdout}\n{r.stderr}")
    return r


t0 = time.time()
print(f"=== TURBO LIVE-RELEASE E2E: {RELEASE_TAG} x Google Photos {TARGET_VER} ===", flush=True)

# ─── PHASE 0: Parallel downloads + SDK setup ──────────────────────────────────
print("\n=== PHASE 0: Parallel Downloads & Android SDK ===", flush=True)
sh("apt-get update -qq >/dev/null 2>&1 || true")
sh("DEBIAN_FRONTEND=noninteractive apt-get install -y -qq openjdk-17-jdk-headless unzip curl jq "
   "libpulse0 libnss3 libgl1 libxcomposite1 libxcursor1 libxi6 libxtst6 libasound2t64 "
   ">/dev/null 2>&1 || true")

MPP = f"{TOOLS}/patches-{RELEASE_VER}.mpp"
SUMS = f"{TOOLS}/SHA256SUMS"
VERIFY_SH = f"{TOOLS}/verify-bindings.sh"
STOCK_APK = f"{STOCK}/com.google.android.apps.photos_{TARGET_VER}.apk"

downloads = [
    ("cmdline-tools", f"curl -fsSL -o /tmp/cmdline.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"),
    ("morphe-cli", f"curl -fsSL -o {TOOLS}/morphe-cli.jar https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar"),
    ("apkeep", f"curl -fsSL -o {TOOLS}/apkeep https://github.com/EFForg/apkeep/releases/download/1.1.0/apkeep-x86_64-unknown-linux-gnu && chmod +x {TOOLS}/apkeep"),
    ("microg", f"curl -fsSL -o {APKS}/microg.apk https://github.com/MorpheApp/MicroG-RE/releases/download/7.5.0/microg-7.5.0.apk"),
    ("live-mpp", f"curl -fsSL -o {MPP} https://github.com/{REPO}/releases/download/{RELEASE_TAG}/patches-{RELEASE_VER}.mpp"),
    ("live-sums", f"curl -fsSL -o {SUMS} 'https://github.com/{REPO}/releases/download/{RELEASE_TAG}/SHA256SUMS?t={int(time.time())}'"),
    ("verify-sh", f"curl -fsSL -o {VERIFY_SH} https://raw.githubusercontent.com/{REPO}/main/scripts/verify-bindings.sh && chmod +x {VERIFY_SH}"),
]

def run_dl(item):
    name, cmd = item
    r = subprocess.run(cmd, shell=True, text=True, capture_output=True, executable="/bin/bash", timeout=300)
    if r.returncode != 0:
        raise RuntimeError(f"Download {name} failed: {r.stderr[:400]}")
    return f"ok:{name}"

with concurrent.futures.ThreadPoolExecutor(max_workers=7) as ex:
    for res in ex.map(run_dl, downloads):
        print(f"  [dl] {res}", flush=True)

# Verify SHA-256 of published .mpp immediately
sh(f"cd {TOOLS} && sha256sum -c SHA256SUMS")

# Setup cmdline-tools, then download SDK packages + stock APK in parallel!
sdkmanager = f"{SDK}/cmdline-tools/latest/bin/sdkmanager"
if not os.path.exists(sdkmanager):
    sh(f"rm -rf /tmp/cmdl && unzip -q /tmp/cmdline.zip -d /tmp/cmdl && "
       f"mkdir -p {SDK}/cmdline-tools && rm -rf {SDK}/cmdline-tools/latest && "
       f"mv /tmp/cmdl/cmdline-tools {SDK}/cmdline-tools/latest")
sh(f"yes | {sdkmanager} --sdk_root={SDK} --licenses >/dev/null 2>&1 || true")

def setup_sdk():
    r = subprocess.run(
        f"{sdkmanager} --sdk_root={SDK} 'platform-tools' 'build-tools;35.0.0' 'emulator' 'system-images;android-29;default;x86_64'",
        shell=True, text=True, capture_output=True, executable="/bin/bash", timeout=600
    )
    if r.returncode != 0:
        raise RuntimeError(f"sdkmanager failed: {r.stdout[-500:]} {r.stderr[-500:]}")
    return "sdk-ready"

def fetch_stock():
    if os.path.exists(STOCK_APK):
        return "stock-cached"
    r = subprocess.run(
        f"{TOOLS}/apkeep -a com.google.android.apps.photos@{TARGET_VER} -d apk-pure "
        f"-o 'acknowledge_dangers=true,arch=x86_64;arm64-v8a' {STOCK}",
        shell=True, text=True, capture_output=True, executable="/bin/bash", timeout=600
    )
    if r.returncode != 0:
        raise RuntimeError(f"apkeep failed: {r.stdout[-400:]} {r.stderr[-400:]}")
    import glob
    hits = [p for p in glob.glob(f"{STOCK}/*{TARGET_VER}*") if p.endswith(".apk")]
    if not hits:
        raise RuntimeError(f"Stock APK missing for {TARGET_VER}")
    os.rename(hits[0], STOCK_APK)
    return f"stock-ready:{os.path.getsize(STOCK_APK)}B"

with concurrent.futures.ThreadPoolExecutor(max_workers=2) as ex:
    f_sdk = ex.submit(setup_sdk)
    f_apk = ex.submit(fetch_stock)
    print(f"  [par] {f_apk.result()}", flush=True)
    print(f"  [par] {f_sdk.result()}", flush=True)

# Verify Google official signing cert on stock APK!
sh(f"apksigner verify --print-certs '{STOCK_APK}' | grep -E 'SHA-256|SHA-1|Signer'")

# Create 4-core / 3GB AVD
avdmanager = f"{SDK}/cmdline-tools/latest/bin/avdmanager"
sh(f"echo no | {avdmanager} create avd --force -n gphotos_api29 "
   f"-k 'system-images;android-29;default;x86_64' -d pixel_4 2>&1 | tail -2")
cfg = os.path.expanduser("~/.android/avd/gphotos_api29.avd/config.ini")
with open(cfg, "a") as f:
    f.write("\nhw.ramSize=3072\nhw.cpu.ncore=4\ndisk.dataPartition.size=4096M\n"
            "hw.keyboard=yes\nhw.gpu.enabled=yes\nhw.gpu.mode=swiftshader_indirect\n")

# ─── PHASE 1: Verify bindings + Patch + Boot Emulator in PARALLEL! ───────────
print("\n=== PHASE 1+2: Binding Verification, Patch/Sign & Emulator Boot (PARALLEL) ===", flush=True)
cli = f"{TOOLS}/morphe-cli"
with open(cli, "w") as f:
    f.write(f"#!/usr/bin/env bash\nexec {JAVA21}/bin/java -Xms256m -Xmx3072m -jar {TOOLS}/morphe-cli.jar \"$@\"\n")
os.chmod(cli, 0o755)

# Start emulator boot immediately while morphe-cli verifies bindings and patches!
sh("pkill -9 -f '[q]emu-system' >/dev/null 2>&1 || true", check=False)
sh("adb kill-server >/dev/null 2>&1 || true", check=False)
sh("adb start-server >/dev/null 2>&1 || true", check=False)
sh(f"nohup {SDK}/emulator/emulator -avd gphotos_api29 -no-window -no-audio -no-boot-anim "
   f"-no-metrics -accel off -gpu swiftshader_indirect -memory 3072 -cores 4 -no-snapshot-save "
   f"> {BASE}/emulator.log 2>&1 </dev/null &")

# Meanwhile verify bindings & produce signed patched APK!
sh(f"MORPHE_CLI={cli} bash '{VERIFY_SH}' '{MPP}' '{STOCK_APK}'")

unsigned = f"{APKS}/gphotos-ultimate-{TARGET_VER}-unsigned.apk"
aligned = f"{APKS}/gphotos-ultimate-{TARGET_VER}-aligned.apk"
signed = f"{APKS}/gphotos-ultimate-{TARGET_VER}-signed.apk"
ks = f"{TOOLS}/e2e-debug.keystore"
if not os.path.exists(ks):
    sh(f"keytool -genkeypair -v -keystore '{ks}' -storepass android -keypass android -alias e2e "
       f"-keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=GPhotosUltimateE2E,O=Morphe,C=US'")
sh(f"rm -f '{unsigned}' '{aligned}' '{signed}'")
sh(f"{cli} patch -f -p '{MPP}' -e 'GmsCore support' --unsigned -o '{unsigned}' '{STOCK_APK}' 2>&1 | tail -5")
sh(f"zipalign -f -p 4 '{unsigned}' '{aligned}'")
sh(f"apksigner sign --ks '{ks}' --ks-pass pass:android --key-pass pass:android --out '{signed}' '{aligned}'")
sh(f"apksigner verify --verbose '{signed}' | head -n 6")

# Wait for emulator boot to finish
booted = False
for i in range(90):
    v = adb("shell getprop sys.boot_completed", timeout=20).stdout.strip()
    if i % 4 == 0 or v == "1":
        print(f"[boot check {i*5}s] '{v}' (elapsed {int(time.time()-t0)}s)", flush=True)
    if v == "1":
        booted = True
        break
    time.sleep(5)
if not booted:
    sh(f"tail -n 30 {BASE}/emulator.log", check=False)
    raise SystemExit("EMULATOR_BOOT_TIMEOUT")
print(f"EMULATOR_BOOTED at {int(time.time()-t0)}s", flush=True)

# ─── PHASE 3: Fast Install MicroG + Patched APK ──────────────────────────────
print("\n=== PHASE 3: Install MicroG-RE + Patched GPhotos Ultimate ===", flush=True)
adb("root", timeout=40)
time.sleep(2)
adb("wait-for-device", timeout=60)
for s in (
    "shell setprop pm.dexopt.install assume-verified",
    "shell setprop dalvik.vm.dex2oat-threads 4",
    "shell settings put secure anr_show_background 0",
    "shell settings put global show_first_crash_dialog 0",
    "shell svc wifi enable",
    "shell cmd uimode night yes",
    "shell input keyevent KEYCODE_WAKEUP",
    "shell wm dismiss-keyguard",
):
    adb(s, timeout=40)

adb(f"push {APKS}/microg.apk /data/local/tmp/microg.apk", check=True, timeout=300)
r_mg = adb("shell pm install -r -g /data/local/tmp/microg.apk", timeout=420)
print("MicroG install:", r_mg.stdout.strip(), r_mg.stderr.strip(), flush=True)
if r_mg.returncode != 0 or "Success" not in r_mg.stdout:
    raise SystemExit("MICROG_INSTALL_FAILED")
adb("shell rm -f /data/local/tmp/microg.apk", timeout=40)

adb(f"push '{signed}' /data/local/tmp/gphotos.apk", check=True, timeout=420)
r_gp = adb("shell pm install -r -g /data/local/tmp/gphotos.apk", timeout=600)
print("GPhotos install:", r_gp.stdout.strip(), r_gp.stderr.strip(), flush=True)
if r_gp.returncode != 0 or "Success" not in r_gp.stdout:
    raise SystemExit("GPHOTOS_INSTALL_FAILED")
adb("shell rm -f /data/local/tmp/gphotos.apk", timeout=40)
adb(f"shell pm clear {PKG}", timeout=60)
for perm in (
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.ACCESS_MEDIA_LOCATION",
    "android.permission.GET_ACCOUNTS",
    "android.permission.READ_CONTACTS",
):
    adb(f"shell pm grant {PKG} {perm}", timeout=40)
print(f"INSTALLS_DONE at {int(time.time()-t0)}s", flush=True)

# ─── PHASE 4: 19-point Live E2E Suite ────────────────────────────────────────
print(f"\n=== PHASE 4: 19-Point Live E2E ({RELEASE_TAG} x {TARGET_VER}) ===", flush=True)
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
            time.sleep(2)
            continue
        if "isn't responding" in xml:
            for lbl in ("Wait", "Close app"):
                b = find_node(xml, lbl, exact=True)
                if b:
                    adb(f"shell input tap {b[0]} {b[1]}", timeout=40)
                    time.sleep(2)
                    break
            else:
                return xml
            continue
        if "permissioncontroller" in xml or "Allow Photos to access" in xml:
            for lbl in ("ALLOW", "Allow", "While using the app"):
                b = find_node(xml, lbl, exact=True)
                if b:
                    adb(f"shell input tap {b[0]} {b[1]}", timeout=40)
                    time.sleep(2)
                    break
            continue
        return xml
    return xml

m = re.search(r"(\d+)x(\d+)", adb("shell wm size").stdout)
W, H = (int(m.group(1)), int(m.group(2))) if m else (1080, 2280)

def swipe_up():
    adb(f"shell input swipe {W//2} {int(H*0.75)} {W//2} {int(H*0.28)} 650", timeout=40)
    time.sleep(2.0)

def swipe_down():
    adb(f"shell input swipe {W//2} {int(H*0.28)} {W//2} {int(H*0.75)} 650", timeout=40)
    time.sleep(2.0)

def scroll_to(needle, max_swipes=14):
    top_safe, bot_safe = int(H * 0.14), int(H * 0.84)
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

def tap(xy, wait=3.5):
    adb(f"shell input tap {xy[0]} {xy[1]}", timeout=40)
    time.sleep(wait)

def shot(name):
    for _ in range(2):
        try:
            adb("shell rm -f /sdcard/sc.png", timeout=30)
            if adb("shell screencap -p /sdcard/sc.png", timeout=120).returncode == 0:
                adb(f"pull /sdcard/sc.png {SHOTS}/{name}", timeout=90)
                if os.path.exists(f"{SHOTS}/{name}") and os.path.getsize(f"{SHOTS}/{name}") > 1000:
                    print(f"[shot] {name} {os.path.getsize(f'{SHOTS}/{name}')}B", flush=True)
                    return
        except Exception as exc:
            print(f"[shot retry] {exc}", flush=True)
            time.sleep(2)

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
record(f"Patched GPhotos Ultimate ({TARGET_VER}) installed", PKG in pkgs, PKG)

print("\n--- 3/4: cold launch + stock-first ---", flush=True)
adb(f"shell am start -W -n {PKG}/com.google.android.apps.photos.home.HomeActivity", timeout=180)
time.sleep(10)
dump_ui()
pid = adb(f"shell pidof {PKG}", timeout=40).stdout.strip()
svc = adb(f"shell dumpsys activity services {PKG}", timeout=60).stdout
record("Cold launch HomeActivity alive", bool(pid), f"pid={pid}")
record("Stock-first: FullSpeed service OFF by default",
       not ("FullSpeedNetworkService" in svc and "isForeground=true" in svc), "off")

print("\n--- 5: Morphe Settings + v1.0.0 badge ---", flush=True)
adb(f"shell am start -W -n {PKG}/com.google.android.apps.photos.settings.InternalActivity", timeout=180)
time.sleep(8)
ui = dump_ui()
ok_ui = all(s in ui for s in ("Morphe Settings", "Full-Speed Background Network", "Backup Health"))
ok_ver = (f"v{RELEASE_VER}" in ui)
record("Morphe Settings renders Ultimate sections", ok_ui, "title+speed+health")
record(f"Settings header displays live bundle version v{RELEASE_VER}", ok_ver, f"v{RELEASE_VER}={ok_ver}")
shot("emu-02-settings-top.png")

print("\n--- 6/7/8: schedule dialog + enable + locks + notif ---", flush=True)
node = find_node(ui, "Speed Schedule") or find_node(ui, "Speed Schedule & Guards")
if node:
    tap(node)
    dlg = dump_ui()
    good = all(s in dlg for s in ("Start: 23:00", "End: 07:00", "Wi-Fi Only Guard"))
    record("Schedule dialog renders pickers, presets, guards", good, "23:00-07:00 + guards")
    shot("emu-03-schedule-dialog.png")
    mnode = find_node(dlg, "Hold foreground DataSync priority") or find_node(dlg, "Full-Speed Background Network")
    if mnode:
        tap(mnode, 2.0)
    apply_btn = find_node(dlg, "Apply", exact=True)
    if apply_btn:
        tap(apply_btn, 4.5)
else:
    record("Schedule dialog renders pickers, presets, guards", False, "row not found")

fg, _ = service_fg(True, 24)
pwr = adb("shell dumpsys power", timeout=60).stdout
locked = "MorphePhotos:FullSpeedNetwork" in pwr
record("Foreground DataSync service active", fg, f"isForeground={fg}")
record("WakeLock + notification(49102) active", locked and notif_live(), f"wake={locked} notif={notif_live()}")

print("\n--- 9: unfocused survival ---", flush=True)
adb("shell input keyevent KEYCODE_HOME", timeout=40)
time.sleep(5)
svc = adb(f"shell dumpsys activity services {PKG}", timeout=60).stdout
record("Service survives app unfocus",
       "FullSpeedNetworkService" in svc and "isForeground=true" in svc, "bg on")

print("\n--- 10: live chip + monochrome icon ---", flush=True)
adb(f"shell am start -W -n {PKG}/com.google.android.apps.photos.settings.InternalActivity", timeout=180)
time.sleep(5)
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
        tap(preset, 2.0)
    apply2 = find_node(dlg2, "Apply", exact=True)
    if apply2:
        tap(apply2, 3.5)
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
        tap(apply3, 3.5)
adb(f"shell am force-stop {PKG}", timeout=60)
time.sleep(2)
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
    tap(sw, 4.5)
stopped, _ = service_fg(False, 16)
prefs = adb(f"shell cat /data/data/{PKG}/shared_prefs/morphe_settings.xml", timeout=60).stdout
record("Disable stops service cleanly",
       stopped and 'name="morphe_full_speed_enabled" value="false"' in prefs,
       f"stopped={stopped} prefOff={'value=\"false\"' in prefs}")

print("\n--- 14: pipeline ledger ---", flush=True)
node, _ = scroll_to("Pipeline & Storage Ledger")
if node:
    tap(node, 4.5)
    led = dump_ui()
    dlg_open = "Backup Pipeline Ledger" in led or "Backup Identity & Quota Policy" in led
    spoof_ok = ("Pixel XL" in led or "Pixel 5" in led)
    gms_ok = "GmsCore / Play Services: Detected" in led
    bind_ok = "Patch-time Toolkit bindings: Bound" in led
    ok = dlg_open and spoof_ok and gms_ok and bind_ok
    record("Pipeline ledger verifies spoof/GmsCore/bindings", ok,
           f"spoof={spoof_ok} gms={gms_ok} bindings={bind_ok}")
    shot("emu-05-pipeline-ledger.png")
    if dlg_open:
        cancel = find_node(led, "Cancel", exact=True)
        if cancel: tap(cancel, 2.5)
        else: adb("shell input keyevent KEYCODE_BACK", timeout=40); time.sleep(2.5)
else:
    record("Pipeline ledger verifies spoof/GmsCore/bindings", False, "row not found")

print("\n--- 15/16: comfort & cleanup ---", flush=True)
node, _ = scroll_to("Quiet Google Photos")
if node:
    tap(node, 4.5)
    cd = dump_ui()
    dlg_open = "Comfort & Cleanup" in cd or "Quiet Memories Explore" in cd
    ok15 = dlg_open and "Quiet Memories Explore" in cd and "Hide Photo Puzzle card" in cd
    record("Comfort dialog renders declutter filters", ok15, "7 filters")
    if dlg_open:
        q = find_node(cd, "Quiet Memories Explore")
        if q: tap(q, 2.5)
        shot("emu-06-comfort.png")
        ph = adb(f"shell grep 45763041 /data/data/{PKG}/shared_prefs/com.google.android.apps.photos.phenotype.xml", timeout=60).stdout
        record("Comfort writes phenotype flag 45763041=false", 'value="false"' in ph, ph.strip()[:80])
        rst = find_node(dump_ui(), "Reset All", exact=True)
        if rst: tap(rst, 3.0)
        else:
            cancel = find_node(dump_ui(), "Cancel", exact=True)
            if cancel: tap(cancel, 2.5)
            else: adb("shell input keyevent KEYCODE_BACK", timeout=40); time.sleep(2.5)
    else:
        record("Comfort writes phenotype flag 45763041=false", False, "dialog did not open")
else:
    record("Comfort dialog renders declutter filters", False, "row not found")
    record("Comfort writes phenotype flag 45763041=false", False, "skipped")

print("\n--- 17: flag snapshots ---", flush=True)
node, _ = scroll_to("Flag Snapshots", max_swipes=14)
if node:
    tap(node, 4.5)
    sd = dump_ui()
    save = find_node(sd, "Save Snapshot", exact=True)
    if save:
        tap(save, 4.5)
        sd2 = dump_ui()
        files = adb(f"shell ls /data/data/{PKG}/files/morphe_flag_snapshots/", timeout=60).stdout.strip()
        ok17 = ("Matches current flags" in sd2 or "Snapshot " in sd2) and ("snap_" in files)
        record("Flag snapshot saved + diff rendered", ok17, files[:80])
        shot("emu-07-flag-snapshots.png")
        cancel = find_node(sd2, "Cancel", exact=True)
        if cancel: tap(cancel, 2.0)
        else: adb("shell input keyevent KEYCODE_BACK", timeout=40)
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
report = {
    "release_tag": RELEASE_TAG,
    "target_photos_version": TARGET_VER,
    "android_release": adb("shell getprop ro.build.version.release", timeout=30).stdout.strip(),
    "android_sdk": adb("shell getprop ro.build.version.sdk", timeout=30).stdout.strip(),
    "elapsed_seconds": int(time.time() - t0),
    "total": len(results),
    "passed": passed,
    "results": results,
}
with open(f"{BASE}/e2e_results.json", "w") as f:
    json.dump(report, f, indent=2)
print(f"\n=== LIVE RELEASE E2E ({RELEASE_TAG} x {TARGET_VER}): {passed}/{len(results)} in {report['elapsed_seconds']}s ===", flush=True)
for r in results:
    print(f"  [{'PASS' if r['pass'] else 'FAIL'}] {r['check']} — {r['detail']}", flush=True)
if passed != len(results):
    sys.exit(1)
print("LIVE_RELEASE_E2E_ALL_PASSED!", flush=True)
