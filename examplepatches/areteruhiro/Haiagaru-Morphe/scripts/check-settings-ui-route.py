"""Check the native Haiagaru entry on an isolated APK, using Frida and ADB."""
import re
import subprocess
import sys
import time
from pathlib import Path
from xml.etree import ElementTree as ET

import frida

serial, version = sys.argv[1:]
if version not in {"191", "226", "242"}:
    raise SystemExit("Expected 191, 226, or 242")
package = f"jp.co.airfront.android.a2chMate.haiagaru.settingsdirectreview{version}"
stock = "jp.syoboi.a2chMate.activity.SettingActivity"
haiagaru = "app.morphe.extension.chmate.HaiagaruSettingsActivity"
dump_path = "/sdcard/haiagaru-settings-direct-review.xml"


def adb(*args):
    return subprocess.check_output(["adb", "-s", serial, *args], timeout=25)


def wait_for_activity(activity):
    for _ in range(20):
        state = adb("shell", "dumpsys", "activity", "activities").decode(errors="replace")
        if any("ResumedActivity" in line and f"{package}/{activity}" in line for line in state.splitlines()):
            return
        time.sleep(0.3)
    raise RuntimeError(f"{activity} did not resume")


def read_settings():
    adb("shell", "uiautomator", "dump", dump_path)
    return ET.fromstring(adb("exec-out", "cat", dump_path))


def tap_text(*labels):
    for _ in range(3):
        tree = read_settings()
        for node in tree.iter("node"):
            if node.get("text") not in labels:
                continue
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
            if x1 < x2 and y1 < y2:
                adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
                return
    visible = [n.get("text")[:32] for n in tree.iter("node") if n.get("text")][:10]
    raise RuntimeError(f"Settings row not found: {labels}, visible: {visible}")


adb("shell", "am", "start", "-W", "-n", f"{package}/jp.syoboi.a2chMate.activity.HomeActivity")
pid = int(adb("shell", "pidof", package).split()[0])
session = frida.get_device_manager().get_device(serial, timeout=15).attach(pid)
script = None
try:
    # Generate this bundle with prepare-frida-verification.ps1 -Checks frida-settings-ui-route.
    bundle = Path("build/frida-verification/frida-settings-ui-route.bundle.js")
    script = session.create_script(bundle.read_text(encoding="utf-8"))
    script.load()
    script.exports_sync.open("haiagaru")
    wait_for_activity(stock)
    tap_text("Haiagaru設定", "Haiagaru settings")
    wait_for_activity(haiagaru)
    print(version, "direct route:", script.exports_sync.assertdirect())
    adb("shell", "input", "keyevent", "4")
    wait_for_activity(stock)
    script.exports_sync.stock()
    script.exports_sync.clear()
    tap_text("Haiagaru設定", "Haiagaru settings")
    for _ in range(3):
        if any(node.get("text") in {"Haiagaru更新履歴", "Haiagaru update history"}
               for node in read_settings().iter("node")):
            break
    else:
        raise RuntimeError("ChMate UI preference page did not open")
    print(version, "stock route:", script.exports_sync.assertstock())
    def search_labels(word, expected):
        script.exports_sync.search(word)
        for _ in range(4):
            labels = [node.get("text") for node in read_settings().iter("node") if node.get("text") and node.get("class") != "android.widget.EditText"]
            if any(expected in label for label in labels):
                return labels
        raise RuntimeError(f"{word} missing {expected}: {labels[:12]}")
    search_labels("zzzNoMatchingOption991", "見つかりませんでした")
    for word in ("自動リロード", "リロード"):
        labels = search_labels(word, "自動リロード" if version == "242" else "自動リロード（ChMate本体）")
        assert not any("F9対策ルールの自動更新" in label for label in labels), labels[:12]
        if version == "242":
            assert any(label.startswith(("スレッド・HOME", "通知")) for label in labels), labels[:12]
    print(version, "PASS empty search, partial reload, category labels and F9 exclusion",flush=True)
    script.exports_sync.search("sample")
    tree = read_settings()
    field = next(n for n in tree.iter("node") if n.get("content-desc") in {"設定を検索", "Search settings"})
    x1,y1,x2,y2 = map(int,re.findall(r"\d+",field.get("bounds")))
    y = str((y1+y2)//2)
    adb("shell","input","swipe",str((x1+x2)//2),y,str(x2-30),y,"350")
    def search_value():
        return next(n.get("text") for n in read_settings().iter("node")
                    if n.get("content-desc") in {"設定を検索", "Search settings"})
    assert search_value() == "sample", "selection drag cleared search"
    adb("shell","input","tap",str(x2-45),y)
    assert search_value() != "sample", "clear button ignored"
    print(version, "PASS drag preserves text and clear tap works", flush=True)
    script.exports_sync.search("ここから再表示できます")
    for _ in range(3):
        if any(node.get("text") == "一覧で非表示にしたスレ" for node in read_settings().iter("node")):
            break
    else:
        raise RuntimeError("Search did not match a description-only query")
    print(version, "PASS native settings description search")
    script.exports_sync.search("エッヂの記者IDから検索")
    tap_text("エッヂ:記者ID/スレ名から過去スレを検索")
    for _ in range(3):
        if any(node.get("text") == "エッヂの過去スレ検索" for node in read_settings().iter("node")):
            break
    else:
        raise RuntimeError("Reporter search button did not open its form")
    adb("shell", "input", "keyevent", "4")
    script.exports_sync.search("FAQ")
    for _ in range(3):
        if any(node.get("text") in {"よくある質問", "Frequently asked questions"}
               for node in read_settings().iter("node")):
            break
    else:
        raise RuntimeError("FAQ action not included in settings search")
    print(version, "PASS reporter-search and FAQ actions")
    script.exports_sync.search("スレッド・HOMEの詳細設定")
    tap_text("スレッド・HOMEの詳細設定")
    wait_for_activity(stock)
    for _ in range(3):
        if any(node.get("content-desc") in {"この画面の設定を検索", "Search settings in this category"}
               for node in read_settings().iter("node")):
            break
    else:
        raise RuntimeError("Category details did not open in ChMate UI")
    print(version, "PASS category details route")
    adb("shell", "input", "keyevent", "4")
    wait_for_activity(stock)
    # Both the category and index use SettingActivity. Wait for the parent
    # search field before clearing the query, even during the exit animation.
    for _ in range(3):
        tree = read_settings()
        if any(n.get("content-desc") in {"設定を検索", "Search settings"} for n in tree.iter("node")):
            break
    else:
        raise RuntimeError("Index search field missing after category back")
    script.exports_sync.search("")
    for _ in range(3):
        tree = read_settings()
        if any(n.get("text") in {"設定画面の表示方式", "Settings interface"} for n in tree.iter("node")):
            break
        adb("shell","input","swipe",str(x1+60),str(y2+200),str(x1+60),str(y2+740),"180")
    else:
        raise RuntimeError("Index actions missing after category back: " +
                           str([n.get("text")[:24] for n in tree.iter("node") if n.get("text")][:10]))
    # A partially clipped title can sit behind the floating search field on 242.
    row = next(n for n in tree.iter("node") if n.get("text") in {"設定画面の表示方式", "Settings interface"})
    if int(re.findall(r"\d+", row.get("bounds"))[1]) < y2:
        adb("shell","input","swipe",str(x1+60),str(y2+200),str(x1+60),str(y2+840),"220")
    tap_text("設定画面の表示方式", "Settings interface")
    tap_text("Haiagaru UI")
    wait_for_activity(haiagaru)
    adb("shell", "input", "keyevent", "4")
    wait_for_activity(stock)
    tree = read_settings()
    if not any(node.get("text") in {"Haiagaru設定", "Haiagaru settings"} for node in tree.iter("node")):
        raise RuntimeError("Back did not return to the ChMate settings root")
    if any(node.get("text") == "Haiagaru更新履歴" for node in tree.iter("node")):
        raise RuntimeError("A native Haiagaru settings page remained behind Haiagaru UI")
    print(version, "PASS changing UI and returning once")
    print(version, script.exports_sync.unread())
finally:
    try:
        if script is not None:
            script.exports_sync.dispose()
    finally:
        session.detach()
