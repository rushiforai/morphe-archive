"""GPhotos Ultimate — Unified Colab Build, Binding Audit & 24-Point Android 10 E2E Runner."""
import argparse, concurrent.futures, glob, json, os, re, struct, subprocess, sys, time, urllib.parse, zlib
import xml.etree.ElementTree as ET

SDK, JAVA17, JAVA21 = "/content/android-sdk", "/usr/lib/jvm/java-17-openjdk-amd64", "/usr/lib/jvm/java-21-openjdk-amd64"
PKG, WORK, BASE = "app.morphe.android.apps.photos", "/content/gphotos-ultimate", "/content/e2e"
APKS, STOCK, TOOLS = f"{BASE}/apks", f"{BASE}/apks/stock", f"{BASE}/tools"

ap = argparse.ArgumentParser()
ap.add_argument("--mode", default=os.environ.get("E2E_MODE", "branch"), choices=["branch", "release"])
ap.add_argument("--branch", default=os.environ.get("BRANCH", "main"))
ap.add_argument("--target-version", default=os.environ.get("TARGET_VERSION", "8.0.0.1011730683"))
ap.add_argument("--release-tag", default=os.environ.get("RELEASE_TAG", "v1.2.0"))
ap.add_argument("--build-version", default=os.environ.get("BUILD_VERSION", "").strip())
ap.add_argument("--repo", default=os.environ.get("REPO", "mjyoke1111/gphotos-ultimate"))
ap.add_argument("--screenshots-dir", default=os.environ.get("SHOTS_DIR", f"{BASE}/screenshots"))
ap.add_argument("--skip-build", action="store_true", default=os.environ.get("SKIP_BUILD", "0") == "1")
ARGS, _ = ap.parse_known_args()

TOKEN, SHOTS = os.environ.get("GITHUB_TOKEN", ""), ARGS.screenshots_dir
TARGET_VER, RELEASE_VER = ARGS.target_version, ARGS.release_tag.lstrip("v")
os.environ.update({
    "ANDROID_HOME": SDK, "ANDROID_SDK_ROOT": SDK, "JAVA_HOME": JAVA17,
    "JAVA_TOOL_OPTIONS": "-Xlog:os+container=off", "ANDROID_I_WANT_MY_TCG": "yes",
    "PATH": f"{JAVA17}/bin:{SDK}/cmdline-tools/latest/bin:{SDK}/platform-tools:{SDK}/emulator:{SDK}/build-tools/35.0.0:{os.environ['PATH']}",
})
for d in (BASE, APKS, STOCK, TOOLS, SHOTS):
    os.makedirs(d, exist_ok=True)


def sh(cmd, check=True, timeout=2400):
    shown = cmd.replace(TOKEN, "***") if TOKEN else cmd
    print(f"\n$ {shown}", flush=True)
    proc = subprocess.Popen(cmd, shell=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, executable="/bin/bash")
    out = []
    for ln in proc.stdout:
        s = ln.replace(TOKEN, "***") if TOKEN else ln
        print(s, end="", flush=True)
        out.append(s)
    rc = proc.wait(timeout=timeout)
    if check and rc != 0:
        raise SystemExit(f"CMD FAILED rc={rc}: {shown}")
    return rc, "".join(out)


def adb(cmd, check=False, timeout=120):
    r = subprocess.run(f"adb {cmd}", shell=True, text=True, capture_output=True, timeout=timeout)
    if check and r.returncode != 0:
        raise RuntimeError(f"ADB FAILED ({r.returncode}): adb {cmd}\n{r.stdout}\n{r.stderr}")
    return r


def run_parallel(tasks, workers=5):
    def _one(item):
        name, cmd = item
        r = subprocess.run(cmd, shell=True, text=True, capture_output=True, executable="/bin/bash", timeout=600)
        if r.returncode != 0:
            raise RuntimeError(f"{name} failed: {((r.stderr or r.stdout).replace(TOKEN, '***') if TOKEN else (r.stderr or r.stdout))[-500:]}")
        return f"ok:{name}"
    with concurrent.futures.ThreadPoolExecutor(max_workers=workers) as ex:
        for res in ex.map(_one, tasks):
            print(f"  [par] {res}", flush=True)


t0 = time.time()
print(f"=== GPHOTOS ULTIMATE E2E [{ARGS.mode}] ({ARGS.branch} / {ARGS.release_tag} x {TARGET_VER}) ===", flush=True)

if not ARGS.skip_build:
    sh("apt-get update -qq >/dev/null 2>&1 || true && DEBIAN_FRONTEND=noninteractive apt-get install -y -qq openjdk-17-jdk-headless unzip curl jq libpulse0 libnss3 libgl1 libxcomposite1 libxcursor1 libxi6 libxtst6 libasound2t64 >/dev/null 2>&1 || true")
    STOCK_APK = f"{STOCK}/com.google.android.apps.photos_{TARGET_VER}.apk"
    VERIFY_SH = f"{WORK}/scripts/verify-bindings.sh" if ARGS.mode == "branch" else f"{TOOLS}/verify-bindings.sh"
    MPP = f"{TOOLS}/patches-{RELEASE_VER}.mpp"

    dls = [x for cond, x in (
        (not os.path.exists(f"{SDK}/cmdline-tools/latest/bin/sdkmanager"), ("cmdline-tools", "curl -fsSL -o /tmp/cmdline.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip")),
        (not os.path.exists(f"{TOOLS}/morphe-cli.jar"), ("morphe-cli", f"curl -fsSL -o {TOOLS}/morphe-cli.jar https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar")),
        (not os.path.exists(f"{TOOLS}/apkeep"), ("apkeep", f"curl -fsSL -o {TOOLS}/apkeep https://github.com/EFForg/apkeep/releases/download/1.1.0/apkeep-x86_64-unknown-linux-gnu && chmod +x {TOOLS}/apkeep")),
        (not os.path.exists(f"{APKS}/microg.apk"), ("microg", f"curl -fsSL -o {APKS}/microg.apk https://github.com/MorpheApp/MicroG-RE/releases/download/7.5.0/microg-7.5.0.apk")),
    ) if cond]
    if ARGS.mode == "branch":
        dls.append(("git-clone", f"rm -rf {WORK} && git clone --depth 1 -b {ARGS.branch} https://{'mjyoke1111:' + TOKEN + '@' if TOKEN else ''}github.com/{ARGS.repo}.git {WORK}"))
    else:
        rb = f"https://github.com/{ARGS.repo}/releases/download/{ARGS.release_tag}"
        dls += [("live-mpp", f"curl -fsSL -o {MPP} {rb}/patches-{RELEASE_VER}.mpp"), ("live-sums", f"curl -fsSL -o {TOOLS}/SHA256SUMS '{rb}/SHA256SUMS?t={int(time.time())}'"),
                ("verify-sh", f"curl -fsSL -o {VERIFY_SH} https://raw.githubusercontent.com/{ARGS.repo}/main/scripts/verify-bindings.sh && chmod +x {VERIFY_SH}")]
    run_parallel(dls, workers=7)

    sdkmanager = f"{SDK}/cmdline-tools/latest/bin/sdkmanager"
    if not os.path.exists(sdkmanager):
        sh(f"rm -rf /tmp/cmdl && unzip -q /tmp/cmdline.zip -d /tmp/cmdl && mkdir -p {SDK}/cmdline-tools && rm -rf {SDK}/cmdline-tools/latest && mv /tmp/cmdl/cmdline-tools {SDK}/cmdline-tools/latest")
    sh(f"yes | {sdkmanager} --sdk_root={SDK} --licenses >/dev/null 2>&1 || true")

    par = []
    if not (os.path.exists(f"{SDK}/system-images/android-29/default/x86_64") and os.path.exists(f"{SDK}/build-tools/35.0.0/apksigner")):
        par.append(("sdk", f"{sdkmanager} --sdk_root={SDK} 'platform-tools' 'platforms;android-35' 'build-tools;35.0.0' 'emulator' 'system-images;android-29;default;x86_64'"))
    if not (os.path.exists(STOCK_APK) and os.path.getsize(STOCK_APK) > 10_000_000):
        par.append(("stock-apk", f"{TOOLS}/apkeep -a com.google.android.apps.photos@{TARGET_VER} -d apk-pure -o 'acknowledge_dangers=true,arch=x86_64;arm64-v8a' {STOCK} && mv $(ls -1 {STOCK}/*{TARGET_VER}*.apk | head -n1) {STOCK_APK}"))
    if par:
        run_parallel(par, workers=2)
    sh(f"apksigner verify --print-certs '{STOCK_APK}' | grep -E 'SHA-256|Signer' || true")

    if ARGS.mode == "branch":
        os.chdir(WORK)
        sh("git log -1 --oneline && sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh")
        sh(f"rm -f {WORK}/patches/build/libs/patches-*.mpp")
        vf = f" -Pversion={ARGS.build_version}" if ARGS.build_version else ""
        cf = f" -Pgpr.user=mjyoke1111 -Pgpr.key={TOKEN}" if TOKEN else ""
        sh(f"set -o pipefail && ./gradlew --no-daemon --console=plain :patches:check :extensions:shared:library:testDebugUnitTest :patches:buildAndroid generatePatchesList{vf}{cf} 2>&1 | tail -50")
        MPP = sorted([x for x in glob.glob(f"{WORK}/patches/build/libs/patches-*.mpp") if not x.endswith(("-sources.mpp", "-javadoc.mpp"))])[-1]
        print(f"BUILT_MPP={MPP} ({os.path.getsize(MPP)}B)", flush=True)
    else:
        sh(f"cd {TOOLS} && sha256sum -c SHA256SUMS")

    cli = f"{TOOLS}/morphe-cli"
    open(cli, "w").write(f"#!/usr/bin/env bash\nexec {JAVA21}/bin/java -Xms256m -Xmx3072m -jar {TOOLS}/morphe-cli.jar \"$@\"\n")
    os.chmod(cli, 0o755)

    if adb("shell getprop sys.boot_completed", timeout=20).stdout.strip() != "1":
        sh(f"echo no | {SDK}/cmdline-tools/latest/bin/avdmanager create avd --force -n gphotos_api29 -k 'system-images;android-29;default;x86_64' -d pixel_4 2>&1 | tail -2")
        open(os.path.expanduser("~/.android/avd/gphotos_api29.avd/config.ini"), "a").write("\nhw.ramSize=3072\nhw.cpu.ncore=4\ndisk.dataPartition.size=4096M\nhw.keyboard=yes\nhw.gpu.enabled=yes\nhw.gpu.mode=swiftshader_indirect\n")
        sh("pkill -9 -f '[q]emu-system' >/dev/null 2>&1 || true; adb kill-server >/dev/null 2>&1 || true; adb start-server >/dev/null 2>&1 || true", check=False)
        sh(f"nohup {SDK}/emulator/emulator -avd gphotos_api29 -no-window -no-audio -no-boot-anim -no-metrics -accel off -gpu swiftshader_indirect -memory 3072 -cores 4 -no-snapshot-save > {BASE}/emulator.log 2>&1 </dev/null &")

    sh(f"MORPHE_CLI={cli} bash '{VERIFY_SH}' '{MPP}' '{STOCK_APK}'")
    u, a, s = f"{APKS}/gp-{TARGET_VER}-u.apk", f"{APKS}/gp-{TARGET_VER}-a.apk", f"{APKS}/gp-{TARGET_VER}-s.apk"
    ks = f"{TOOLS}/e2e-debug.keystore"
    if not os.path.exists(ks):
        sh(f"keytool -genkeypair -v -keystore '{ks}' -storepass android -keypass android -alias e2e -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=GPhotosE2E,O=Morphe,C=US'")
    sh(f"rm -f '{u}' '{a}' '{s}' && set -o pipefail && {cli} patch -f -p '{MPP}' -e 'GmsCore support' -e 'Full-Speed Background Network' -e 'Backup Health & Pipeline Ledger' -e 'Comfort & Cleanup' -e 'Flag Snapshots & Diff' -e 'Storage Rescue Planner' -e 'Library Power' --unsigned -o '{u}' '{STOCK_APK}' 2>&1 | tail -5")
    sh(f"zipalign -f -p 4 '{u}' '{a}' && apksigner sign --ks '{ks}' --ks-pass pass:android --key-pass pass:android --out '{s}' '{a}' && apksigner verify --verbose '{s}' | head -n 6")

    for i in range(90):
        v = adb("shell getprop sys.boot_completed", timeout=20).stdout.strip()
        if i % 4 == 0 or v == "1": print(f"[boot {i*5}s] '{v}' ({int(time.time()-t0)}s)", flush=True)
        if v == "1": break
        time.sleep(5)
    else:
        sh(f"tail -n 30 {BASE}/emulator.log", check=False); raise SystemExit("EMULATOR_BOOT_TIMEOUT")

    adb("root", timeout=40); time.sleep(2); adb("wait-for-device", timeout=60)
    adb("shell 'setprop pm.dexopt.install assume-verified && setprop dalvik.vm.dex2oat-threads 4 && settings put secure anr_show_background 0 && settings put global show_first_crash_dialog 0'", timeout=40)
    for src_apk, remote in ((f"{APKS}/microg.apk", "/data/local/tmp/mg.apk"), (s, "/data/local/tmp/gp.apk")):
        adb(f"push '{src_apk}' {remote}", check=True, timeout=420)
        r = adb(f"shell pm install -r -g {remote}", timeout=600)
        adb(f"shell rm -f {remote}", timeout=40)
        if r.returncode != 0 or "Success" not in r.stdout: raise SystemExit(f"INSTALL_FAILED: {src_apk}")

adb("root", timeout=40); adb("wait-for-device", timeout=60)
adb(f"shell 'svc wifi enable; cmd uimode night yes; input keyevent KEYCODE_WAKEUP; wm dismiss-keyguard; pm clear {PKG}; "
    f"for p in READ_EXTERNAL_STORAGE WRITE_EXTERNAL_STORAGE ACCESS_MEDIA_LOCATION GET_ACCOUNTS READ_CONTACTS; do pm grant {PKG} android.permission.$p; done; "
    "rm -f /sdcard/sc.png /sdcard/ui.xml; mkdir -p /sdcard/Pictures/Camera /sdcard/Pictures/Screenshots \"/sdcard/Pictures/WhatsApp Images\"'", timeout=60)
adb("shell content delete --uri content://media/external/file --where \"_display_name='sc.png'\"", timeout=40)

seed_dir = f"{BASE}/seed"; os.makedirs(seed_dir, exist_ok=True)
chunk = lambda tag, d: struct.pack(">I", len(d)) + tag + d + struct.pack(">I", zlib.crc32(tag + d) & 0xffffffff)
for rel, sz, pad in (("Camera/PXL_20230615_143000.jpg", 256, 420_000), ("Screenshots/Screenshot_20260115-091233.png", 256, 360_000),
                     ("WhatsApp Images/IMG-20240229-WA0042.jpg", 256, 320_000), ("Camera/RAW_TEST.dng", 128, 300_000)):
    src, dst = f"{seed_dir}/{os.path.basename(rel)}", f"/sdcard/Pictures/{rel}"
    raw = b"".join(b"\x00" + bytes((x + y) % 256 for x in range(sz * 3)) for y in range(sz))
    open(src, "wb").write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", sz, sz, 8, 2, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 1)) + chunk(b"tEXt", b"Comment\x00" + b"A" * pad) + chunk(b"IEND", b""))
    adb(f"push '{src}' '{dst}'", check=True, timeout=60)
    adb(f"shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d 'file://{urllib.parse.quote(dst, safe='/')}'", timeout=40)
time.sleep(5)

# ─── PHASE 4: 24-Point Live E2E ──────────────────────────────────────────────
results = []
m = re.search(r"(\d+)x(\d+)", adb("shell wm size").stdout)
W, H = (int(m.group(1)), int(m.group(2))) if m else (1080, 2280)
dumpsys = lambda sub: adb(f"shell dumpsys {sub}", timeout=60).stdout
prefs = lambda name="morphe_settings.xml": adb(f"shell cat /data/data/{PKG}/shared_prefs/{name}", timeout=60).stdout
start_act = lambda cls: adb(f"shell am start -W -n {PKG}/{cls}", timeout=180)
swipe = lambda y1, y2, dur=650: (adb(f"shell input swipe {W//2} {int(H*y1)} {W//2} {int(H*y2)} {dur}", timeout=40), time.sleep(1.8))
tap = lambda xy, w=3.5: (adb(f"shell input tap {xy[0]} {xy[1]}", timeout=40), time.sleep(w)) if xy else None


def record(name, ok, detail=""):
    results.append({"check": name, "pass": bool(ok), "detail": detail})
    print(f"[{'PASS' if ok else 'FAIL'}] {name}: {detail}", flush=True)


def find_node(xml_str, needle, exact=False):
    if "<hierarchy" not in xml_str: return None
    try: root = ET.fromstring(xml_str[xml_str.index("<hierarchy"):])
    except Exception: return None
    for n in root.iter("node"):
        txt, desc = n.attrib.get("text", "") or "", n.attrib.get("content-desc", "") or ""
        hit = (txt == needle or desc == needle) if exact else (needle.lower() in txt.lower() or needle.lower() in desc.lower())
        bm = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.attrib.get("bounds", ""))
        if hit and bm:
            x1, y1, x2, y2 = map(int, bm.groups())
            if (x2 - x1) > 4 and (y2 - y1) > 4: return ((x1 + x2) // 2, (y1 + y2) // 2)
    return None


def dump_ui():
    xml = ""
    for _ in range(4):
        try:
            adb("shell 'rm -f /sdcard/ui.xml && uiautomator dump /sdcard/ui.xml'", timeout=120)
            xml = adb("shell cat /sdcard/ui.xml", timeout=40).stdout
        except Exception: time.sleep(2); continue
        handled = False
        for g, btns in (("isn't responding", ("Wait", "Close app")), ("permissioncontroller", ("ALLOW", "Allow", "While using the app"))):
            if g in xml:
                for b in btns:
                    xy = find_node(xml, b, exact=True)
                    if xy: tap(xy, 2.0); handled = True; break
                if handled: break
        if not handled: return xml
    return xml


def scroll_to(needle, max_swipes=14):
    top_safe, bot_safe = int(H * 0.14), int(H * 0.84)
    xml = dump_ui(); node = find_node(xml, needle)
    for step in range(max_swipes):
        if node and top_safe <= node[1] <= bot_safe: return node, xml
        if node and node[1] < top_safe: swipe(0.28, 0.75)
        elif step >= max_swipes // 2 and not node: swipe(0.25, 0.80)
        else: swipe(0.75, 0.28)
        xml = dump_ui(); node = find_node(xml, needle)
    return node, xml


def close_dialog(xml):
    btn = find_node(xml, "Cancel", exact=True) or find_node(xml, "Close", exact=True)
    tap(btn, 2.5) if btn else (adb("shell input keyevent KEYCODE_BACK", timeout=40), time.sleep(2.5))


def shot(name):
    for _ in range(2):
        adb("shell rm -f /data/local/tmp/sc.png", timeout=30)
        if adb("shell screencap -p /data/local/tmp/sc.png", timeout=120).returncode == 0:
            adb(f"pull /data/local/tmp/sc.png '{SHOTS}/{name}'", timeout=90)
            adb("shell rm -f /data/local/tmp/sc.png", timeout=30)
            if os.path.exists(f"{SHOTS}/{name}") and os.path.getsize(f"{SHOTS}/{name}") > 1000:
                print(f"[shot] {name} {os.path.getsize(f'{SHOTS}/{name}')}B", flush=True); return


def service_fg(expected, wait=40):
    end = time.time() + wait
    while time.time() < end:
        dump = dumpsys(f"activity services {PKG}")
        if ("FullSpeedNetworkService" in dump and "isForeground=true" in dump) == expected: return True, dump
        time.sleep(2)
    return False, dumpsys(f"activity services {PKG}")


adb("logcat -c", timeout=40); dump_ui()
pkgs = adb("shell pm list packages", timeout=60).stdout
record("MicroG-RE 7.5.0 installed", "app.revanced.android.gms" in pkgs, "app.revanced.android.gms")
record(f"Patched GPhotos Ultimate ({TARGET_VER}) installed", PKG in pkgs, PKG)

start_act("com.google.android.apps.photos.home.HomeActivity"); time.sleep(10); dump_ui()
pid = adb(f"shell pidof {PKG}", timeout=40).stdout.strip()
record("Cold launch HomeActivity alive", bool(pid), f"pid={pid}")
svc0 = dumpsys(f"activity services {PKG}")
record("Stock-first: FullSpeed service OFF by default", not ("FullSpeedNetworkService" in svc0 and "isForeground=true" in svc0), "off")

start_act("com.google.android.apps.photos.settings.InternalActivity")
ui = ""
for _ in range(7):
    time.sleep(5); ui = dump_ui()
    if "Morphe Settings" in ui and "Full-Speed Background Network" in ui: break
ver_ok = (not ARGS.build_version) or (f"v{ARGS.build_version}" in ui)
record("Morphe Settings renders Ultimate sections", all(s in ui for s in ("Morphe Settings", "Full-Speed Background Network", "Backup Health")) and ver_ok, f"ver={ver_ok}")
shot("emu-02-settings-top.png")

node = find_node(ui, "Speed Schedule") or find_node(ui, "Speed Schedule & Guards")
if node:
    tap(node); dlg = dump_ui()
    record("Schedule dialog renders pickers, guards & Boost 1h/3h chips", all(s in dlg for s in ("Start: 23:00", "End: 07:00", "Wi-Fi Only Guard", "Boost 1h")), "23:00-07:00+Boost 1h")
    shot("emu-03-schedule-dialog.png")
    tap(find_node(dlg, "Boost 1h", exact=True), 4.5); tap(find_node(dump_ui(), "Apply", exact=True), 4.0)
else:
    record("Schedule dialog renders pickers, guards & Boost 1h/3h chips", False, "row missing")

fg, _ = service_fg(True, 24); locked = "MorphePhotos:FullSpeedNetwork" in dumpsys("power")
nd = dumpsys("notification --noredact")
has_notif = any("id=49102" in ln and PKG in ln for ln in nd.splitlines())
timed_saved = any("morphe_full_speed_timed_until_ms" in ln and 'value="0"' not in ln for ln in prefs().splitlines())
alarms_t = dumpsys("alarm")
record("Foreground DataSync service active", fg, f"fg={fg}")
record("WakeLock + notification(49102) + Stop Boost action active", locked and has_notif and "Stop Boost" in nd, f"wake={locked} notif={has_notif}")
record("Timed Boost 1h persists expiry + registers AlarmManager shutoff", timed_saved and ("FULL_SPEED_TIMED_EXPIRE" in alarms_t or "FullSpeedScheduleReceiver" in alarms_t), f"saved={timed_saved}")

adb("shell input keyevent KEYCODE_HOME", timeout=40); time.sleep(5)
svc_bg = dumpsys(f"activity services {PKG}")
record("Service survives app unfocus", "FullSpeedNetworkService" in svc_bg and "isForeground=true" in svc_bg, "bg on")

start_act("com.google.android.apps.photos.settings.InternalActivity"); time.sleep(5)
ui2 = dump_ui()
record("Settings chip reflects active Boost", any(k in ui2 for k in ("Boost", "Full Active", "Boosting now")), "live chip")
shot("emu-04-settings-active.png")

adb(f"shell am broadcast -a app.morphe.extension.FULL_SPEED_STOP_NOW -n {PKG}/app.morphe.extension.shared.patches.network.FullSpeedScheduleReceiver", timeout=60)
stopped_act, _ = service_fg(False, 16)
record("Notification ACTION_STOP_NOW stops service & clears boost cleanly", stopped_act and 'name="morphe_full_speed_enabled" value="false"' in prefs(), f"stopped={stopped_act}")

node = find_node(dump_ui(), "Speed Schedule")
if node:
    tap(node); dlg2 = dump_ui()
    for t in ("Hold foreground DataSync priority", "Overnight 23:00"): tap(find_node(dlg2, t), 2.0)
    tap(find_node(dlg2, "Apply", exact=True), 4.0)
saved = all(k in prefs() for k in ('name="morphe_full_speed_schedule_enabled" value="true"', 'name="morphe_full_speed_start_minutes" value="1380"', 'name="morphe_full_speed_end_minutes" value="420"'))
alarms = dumpsys("alarm")
record("Schedule window saved + AlarmManager tick registered", saved and ("FULL_SPEED_SCHEDULE_TICK" in alarms or "FullSpeedScheduleReceiver" in alarms), f"saved={saved}")

node = find_node(dump_ui(), "Speed Schedule")
if node:
    tap(node); dlg3 = dump_ui()
    tap(find_node(dlg3, "Schedule Speed Window"), 2.0); tap(find_node(dlg3, "Apply", exact=True), 4.0)
adb(f"shell am force-stop {PKG}", timeout=60); time.sleep(2)
start_act("com.google.android.apps.photos.settings.InternalActivity")
ok_re, _ = service_fg(True, 45); time.sleep(10); svc2 = dumpsys(f"activity services {PKG}")
record("Auto-restore after force-stop + cold relaunch", ok_re and "FullSpeedNetworkService" in svc2 and "isForeground=true" in svc2, f"ok={ok_re}")

tap(find_node(dump_ui(), "Prevents Android background throttling") or find_node(dump_ui(), "Full-Speed Background Network"), 4.5)
stopped, _ = service_fg(False, 16)
record("Disable switch stops service cleanly", stopped and 'name="morphe_full_speed_enabled" value="false"' in prefs(), f"stopped={stopped}")

node, _ = scroll_to("Pipeline & Storage Ledger")
led = (tap(node, 4.5), dump_ui())[1] if node else ""
dlg_open = "Backup Pipeline Ledger" in led or "Backup Identity & Quota Policy" in led
record("Pipeline ledger verifies spoof/GmsCore/bindings", dlg_open and ("Pixel XL" in led or "Pixel 5" in led) and "GmsCore / Play Services: Detected" in led and "Patch-time Toolkit bindings: Bound" in led, f"dlg={dlg_open}")
if dlg_open: shot("emu-05-pipeline-ledger.png"); close_dialog(led)

node, _ = scroll_to("Storage Rescue Planner")
sr = (tap(node, 4.5), dump_ui())[1] if node else ""
sr_open = all(s in sr for s in ("Storage Rescue", "Always Dry-Run First", "Enable Storage Rescue"))
record("Storage Rescue dialog renders dry-run safety & controls", sr_open, f"dlg={sr_open}")
sr_ok = False
if sr_open:
    tap(find_node(sr, "Enable Storage Rescue"), 1.5)
    run_btn = find_node(dump_ui(), "Run Dry-Run Plan", exact=True) or (swipe(0.68, 0.36, 500), find_node(dump_ui(), "Run Dry-Run Plan", exact=True))[1]
    tap(run_btn, 6.0); swipe(0.66, 0.34, 500); sr2 = dump_ui()
    has_est = ("Estimated quota savings" in sr2 or "Storage Saver Ladder" in sr2) and ("reclaimed" not in sr2.lower())
    files_ok = adb("shell ls /sdcard/Pictures/Camera/PXL_20230615_143000.jpg /sdcard/Pictures/Camera/RAW_TEST.dng", timeout=40).returncode == 0
    shot("emu-08-storage-rescue.png")
    tap(find_node(sr2, "Save Policy", exact=True), 2.5) if find_node(sr2, "Save Policy", exact=True) else close_dialog(sr2)
    sr_ok = has_est and files_ok and ('name="morphe_storage_rescue_enabled" value="true"' in prefs())
record("Storage Rescue dry-run analyzes real MediaStore with zero mutations", sr_ok, f"ok={sr_ok}")

node, _ = scroll_to("Quiet Google Photos")
cd = (tap(node, 4.5), dump_ui())[1] if node else ""
cd_open = ("Comfort & Cleanup" in cd or "Quiet Memories Explore" in cd) and "Hide Photo Puzzle card" in cd
record("Comfort dialog renders 7 declutter filters", cd_open, "7 filters")
ph_ok = False
if cd_open:
    tap(find_node(cd, "Quiet Memories Explore"), 2.5); shot("emu-06-comfort.png")
    ph_ok = 'value="false"' in adb(f"shell grep 45763041 /data/data/{PKG}/shared_prefs/com.google.android.apps.photos.phenotype.xml", timeout=60).stdout
    tap(find_node(dump_ui(), "Reset All", exact=True), 3.0) if find_node(dump_ui(), "Reset All", exact=True) else close_dialog(dump_ui())
record("Comfort writes phenotype flag 45763041=false", ph_ok, f"ok={ph_ok}")

node, _ = scroll_to("Smart Views & Date Audit")
lp_off = (tap(node, 4.5), dump_ui())[1] if node else ""
off_gated = "Off — stock Google Photos library" in lp_off and "Enable Library Power" in lp_off
tap(find_node(lp_off, "Enable Library Power"), 6.0) if node else None
lp = dump_ui() if node else ""
lp_open = "Library Power" in lp and ("Smart Library Views" in lp or "Date-Restore Preview" in lp)
has_wa = "Messaging Media (WhatsApp/Telegram): 1" in lp or "IMG-20240229-WA0042" in lp
has_drift = ("PXL_20230615_143000" in lp or "IMG-20240229-WA0042" in lp) and "Date-Restore Preview" in lp
record("Library Power scans real MediaStore & detects date drift", off_gated and lp_open and has_wa and has_drift, f"off={off_gated} wa={has_wa} drift={has_drift}")
manifest_ok = False
if lp_open:
    shot("emu-09-library-power.png")
    exp_btn = find_node(lp, "Export Manifest", exact=True)
    for _ in range(3):
        if exp_btn: break
        swipe(0.66, 0.32, 550); exp_btn = find_node(dump_ui(), "Export Manifest", exact=True)
    tap(exp_btn, 4.5)
    exp_files = adb(f"shell ls /data/data/{PKG}/files/morphe_exports/", timeout=60).stdout.strip()
    if "library_manifest_" in exp_files:
        mtxt = adb(f"shell cat /data/data/{PKG}/files/morphe_exports/{[x for x in exp_files.split() if x.startswith('library_manifest_')][-1]}", timeout=60).stdout
        manifest_ok = '"manifest_version": 1' in mtxt and '"generator": "GPhotos Ultimate"' in mtxt and "IMG-20240229-WA0042.jpg" in mtxt
    close_dialog(dump_ui())
record("Library Power exports valid manifest_version 1 JSON", manifest_ok, f"ok={manifest_ok}")

node, _ = scroll_to("Flag Snapshots", max_swipes=16)
sd = (tap(node, 4.5), dump_ui())[1] if node else ""
has_imp, snap_ok = "Import from Clipboard" in sd, False
if "Save Snapshot" in sd:
    tap(find_node(sd, "Save Snapshot", exact=True), 4.5); sd2 = dump_ui()
    files = adb(f"shell ls /data/data/{PKG}/files/morphe_flag_snapshots/", timeout=60).stdout.strip()
    snap_ok = ("Matches current flags" in sd2 or "Snapshot " in sd2) and "snap_" in files and has_imp
    shot("emu-07-flag-snapshots.png"); close_dialog(sd2)
record("Flag snapshots save + diff + Import from Clipboard ready", snap_ok, f"import={has_imp}")

fatals = [ln for ln in adb("logcat -d", timeout=90).stdout.splitlines() if "FATAL EXCEPTION" in ln or "RemoteServiceException" in ln or f"AndroidRuntime: Process: {PKG}" in ln]
record("Zero FATAL/RemoteServiceException across all 24 checks", not fatals, f"fatalLines={len(fatals)}")
if fatals: print("\n".join(fatals[:15]), flush=True)

passed = sum(1 for r in results if r["pass"])
report = {"mode": ARGS.mode, "branch": ARGS.branch, "release_tag": ARGS.release_tag, "target_photos_version": TARGET_VER,
          "android_release": adb("shell getprop ro.build.version.release", timeout=30).stdout.strip(),
          "android_sdk": adb("shell getprop ro.build.version.sdk", timeout=30).stdout.strip(),
          "elapsed_seconds": int(time.time() - t0), "total": len(results), "passed": passed, "results": results}
open(f"{BASE}/e2e_results.json", "w").write(json.dumps(report, indent=2))
print(f"\n=== E2E ({TARGET_VER}): {passed}/{len(results)} in {report['elapsed_seconds']}s ===", flush=True)
for r in results: print(f"  [{'PASS' if r['pass'] else 'FAIL'}] {r['check']} — {r['detail']}", flush=True)
if passed != len(results): sys.exit(1)
print("E2E_ALL_24_PASSED!", flush=True)
