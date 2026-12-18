"""Check Compose settings and the archive viewer-2 display menu on an isolated build."""
import re
import subprocess
import sys
import time
from pathlib import Path
from xml.etree import ElementTree as ET

import frida

serial, version = sys.argv[1:]
assert version in {"191", "226", "242"}
package = f"jp.co.airfront.android.a2chMate.haiagaru.settingsdirectreview{version}"
dump_path = "/sdcard/haiagaru-viewer-check.xml"

def adb(*args):
    return subprocess.check_output(["adb", "-s", serial, *args], timeout=25)

def find(text, click=False):
    for _ in range(5):
        adb("shell", "uiautomator", "dump", dump_path)
        root = ET.fromstring(adb("exec-out", "cat", dump_path))
        for node in root.iter("node"):
            if text not in node.get("text", ""):
                continue
            if click:
                x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.attrib["bounds"]))
                adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
            return
        time.sleep(.2)
    raise AssertionError(f"{version}: missing {text}")

adb("shell", "am", "start", "-W", "-n", f"{package}/jp.syoboi.a2chMate.activity.HomeActivity")
pid = int(adb("shell", "pidof", package).split()[0])
session = frida.get_device(serial, timeout=15).attach(pid)
bundle = Path("build/frida-verification/frida-settings-ui-route.bundle.js").read_text(encoding="utf-8")
script = session.create_script(bundle.split("\n", 3)[3] + r"""
rpc.exports.searcharchive = () => onMain(app => {
    const intent = Java.use('android.content.Intent').$new();
    intent.setClassName(app.getPackageName(), HAIAGARU);
    intent.addFlags(0x10000000);
    intent.putExtra.overload('java.lang.String','java.lang.String').call(intent, 'haiagaru.settings.search', '専用ビューア1／2');
    app.startActivity(intent);
});
rpc.exports.viewer = () => onMain(app =>
    Java.use('app.morphe.extension.chmate.ArchiveSearchLayout').originalSite(app));
rpc.exports.archivetoolbar = () => onMain(app => {
    const activity = Java.use('android.app.ActivityThread').currentActivityThread();
    const field = activity.getClass().getDeclaredField('mActivities');
    field.setAccessible(true);
    const records = Java.cast(field.get(activity), Java.use('java.util.Map')).values().iterator();
    let host = null;
    while (records.hasNext()) {
        const record = records.next();
        const activityField = record.getClass().getDeclaredField('activity');
        activityField.setAccessible(true);
        const candidate = activityField.get(record);
        const paused = record.getClass().getDeclaredField('paused');
        paused.setAccessible(true);
        if (candidate && !paused.getBoolean(record)) {
            host = Java.cast(candidate, Java.use('android.app.Activity'));
        }
    }
    if (!host) throw new Error('Settings host not found');
    const Controller = Java.use('app.morphe.extension.chmate.HissiMenuController');
    const Web = Java.use('android.webkit.WebView');
    const Intent = Java.use('android.content.Intent');
    const intent = Intent.$new('android.intent.action.VIEW', Java.use('android.net.Uri').parse('https://eddiarchive3rd.boy.jp/'));
    intent.putExtra.overload('java.lang.String','boolean').call(intent, 'haiagaru.eddi.web', true);
    const controller = Controller.$new.overload('android.app.Activity','android.content.Intent','boolean','java.lang.Runnable','java.util.function.Consumer')
        .call(Controller, host, intent, true, null, null);
    const prefs = Java.use('app.morphe.extension.chmate.SettingsProfiles').prefs(host);
    prefs.edit().putBoolean('eddiArchiveOriginalSite', true).apply();
    const toolbar = controller.createViewerToolbar(Web.$new(host));
    for (let i = 0; i < toolbar.getChildCount(); i++) {
        const view = toolbar.getChildAt(i);
        if (String(view.getContentDescription()) === '過去ログ検索の表示調整') {
            if (view.getVisibility() !== 0 || !view.performClick()) throw new Error('Display button not actionable');
            return true;
        }
    }
    throw new Error('Display button missing from viewer 2');
});
""")
try:
    script.load()
    script.exports_sync.open("haiagaru")
    find("Haiagaru設定", click=True)
    find("スレ・HOMEの操作")
    adb("shell", "input", "keyevent", "4")
    script.exports_sync.searcharchive()
    find("エッヂ過去ログ：専用ビューア1／2を選ぶ")
    find("専用ビューア2（元サイト表示）" if script.exports_sync.viewer() else "専用ビューア1（従来の検索画面）")
    find("設定項目へ移動", click=True)
    find("このカテゴリ内を検索")
    find("エッヂ過去ログ：専用ビューア1／2を選ぶ")
    assert script.exports_sync.archivetoolbar()
    find("専用ビューア1／2を選ぶ", click=True)
    find("専用ビューア1（従来の検索画面・標準）")
    find("専用ビューア2（元サイト表示）")
    find("専用ビューア1（従来の検索画面・標準）", click=True)
    assert not script.exports_sync.viewer()
    print(f"PASS {version}: category, direct search navigation, viewer 2 adjustment menu")
finally:
    session.detach()
    adb("shell", "am", "force-stop", package)
