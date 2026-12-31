"""Validate compiled binary manifests and the injected instruction with Android Build Tools."""
from pathlib import Path
import os
import re
import subprocess
import zipfile
from collections import Counter

root = Path(__file__).resolve().parent.parent
tools = Path(os.environ["ANDROID_HOME"]) / "build-tools" / os.getenv("BUILD_TOOLS", "37.0.0")
stock = "com.google.vr.apps.ornament.app.lens.LensLauncherActivity"
review = "app.lensenhanced.SearchActivity"

original = "com.google.ar.lens"
renamed = "app.lensenhanced.delens"
custom = "org.example.alt_lens2"
stickers = "com.google.vr.apps.ornament.app.lens.StickersAvailabilityProvider"
google = "com.google.android.googlequicksearchbox"
base = "strict yandex scan"
all_online = base + " camera screenshots black compact glass google bing tineye"
fixtures = {
    "default": (renamed, all_online),
    "original": (original, all_online),
    "custom": (custom, all_online),
    "nonStrict": (renamed, all_online.replace("strict", "")),
    "renameOnly": (renamed, ""),
    "allOffline": (renamed, all_online + " offline"),
    "previous": (original, base),
    "yandex": (original, "strict yandex"),
    "screenshots": (original, "strict yandex screenshots"),
    "camera": (original, base + " camera google"),
    "glass": (original, base + " camera google glass"),
    "cameraPrivate": (original, base + " camera"),
    "native": (original, all_online.replace("strict", "").replace("glass", "")),
    "offline": (original, "strict offline scan"),
    "telemetry": (original, ""),
    "onlySearchproviderselector": (original, ""),
    "onlyStrictprivacymode": (original, "strict"),
    "onlyYandexImages": (original, "yandex"),
    "onlyGoogleLens": (original, "google"),
    "onlyBingVisualSearch": (original, "bing"),
    "onlyTinEyewebsite": (original, "tineye"),
    "onlyOfflineQRandbarcodescan": (original, "scan"),
    "onlyLocalcamera": (original, "camera"),
    "onlyAMOLEDreviewscreen": (original, "black"),
    "onlyCompactreviewscreen": (original, "compact"),
    "onlyLiquidglasstranslucentfallback": (original, "glass"),
    "onlyAllowscreenshots": (original, "screenshots"),
}

def inspect(variant):
    apk = root / f"patches/build/smoke/{variant}/output.apk"
    def run(tool, *args):
        return subprocess.check_output([tools/tool, *args], text=True, errors="replace")
    tree = run("aapt", "dump", "xmltree", apk, "AndroidManifest.xml")
    badging = run("aapt", "dump", "badging", apk)
    package, features = fixtures[variant]
    flags = set(features.split())
    label = "Lens"
    if package != original:
        flags.add("delens")
        label = "DeLens"
        assert original not in tree
    assert f"package: name='{package}' versionCode='250731009'" in badging
    assert f"application-label:'{label}'" in badging
    assert tree.count("E: permission (") == 1
    assert f'"{package}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"' in tree
    assert re.search(r'android:protectionLevel.*\)0x2\s', tree)
    actual = re.findall(r'android:name\([^)]*\)="app\.lensenhanced\.([a-z]+)"', tree)
    assert Counter(actual) == Counter(flags), (variant, actual, flags)
    assert "android.permission.ACCESS_FINE_LOCATION" not in tree
    assert ("android.permission.INTERNET" in tree) == ("offline" not in flags)
    assert ("android.permission.CAMERA" in tree) == ("camera" in flags)
    telemetry_removed = "strict" in flags or variant in {"telemetry", "native", "nonStrict"}
    assert ("permission.AD_ID" in tree) != telemetry_removed
    assert ("READ_GSERVICES" in tree) != telemetry_removed
    if telemetry_removed:
        assert "permission.AD_ID" not in tree and "READ_GSERVICES" not in tree
        assert "AppMeasurementReceiver" not in tree and "LifeboatReceiver" not in tree

    authorities = []
    if "strict" in flags:
        assert stock not in tree and "OemStickersApplication" not in tree
        assert tree.count("E: activity (") == 1
        assert all(f"E: {tag} (" not in tree for tag in ("service", "receiver"))
        assert (google in tree) == ("google" in flags)
    else:
        assert stickers in tree
        authorities.append(stickers if package == original else package + ".stickers")
    if "google" in flags:
        assert google in tree
        authorities.append(package + ".lensenhanced")
        bridge, = [block.split("\n      E: ")[0] for block in tree.split("E: provider (")[1:]
                   if "app.lensenhanced.StockBridge" in block]
        assert re.search(r"android:exported.*\)0x0\s", bridge)
        assert re.search(r"android:grantUriPermissions.*\)0xffffffff\b", bridge)
        assert f'"{package}.lensenhanced"' in bridge
    assert Counter(re.findall(r'android:authorities\([^)]*\)="([^"]+)"', tree)) == Counter(authorities)
    assert tree.count("E: provider (") == len(authorities)
    table = run("aapt2", "dump", "resources", apk)
    assert f"Package name={package} id=7f" in table
    result = run("dexdump", "-d", apk)
    self_link = result.split('com.google.lens.sdk.LensApi.launchLensActivity:(Landroid/app/Activity;I)V\n')[1]
    assert f'"{package}"' in self_link.split("Landroid/content/Intent;.setClassName:")[0]
    if variant in {"telemetry", "renameOnly"}:
        assert f"launchable-activity: name='{stock}'" in badging and review not in tree
        return
    assert f"launchable-activity: name='{review}'" in badging
    assert re.search(r"android:allowBackup.*\)0x0\b", tree)
    assert re.search(r"android:usesCleartextTraffic.*\)0x0\b", tree)
    assert "android.permission.READ_EXTERNAL_STORAGE" not in tree
    assert "android.permission.READ_MEDIA_IMAGES" not in tree
    assert "android.permission.WRITE_EXTERNAL_STORAGE" not in tree
    assert "android.permission.RECORD_AUDIO" not in tree
    assert tree.count('"android.intent.action.SEND" (Raw:') == 1
    assert "image/jpeg" in tree and "image/png" in tree
    assert review in tree.split('"android.intent.action.SEND"')[0]
    assert "android.intent.category.BROWSABLE" in tree
    if "strict" not in flags:
        block = next(b for b in tree.split("E: activity (") if stock in b)
        assert re.search(r"android:exported.*\)0x0\s", block)
        assert "android.intent.action.SEND" not in block
    # Browser transitions must reference resolvable animation IDs in the final APK.
    for transition in ("up", "down", "hold"):
        entry = re.search(r"resource 0x[0-9a-f]+ anim/le_results_" + transition +
                          r"\s+\(\) \(file\) (\S+) type=XML", table)
        assert entry, transition
        animation = run("aapt", "dump", "xmltree", apk, entry.group(1))
        assert ("E: alpha" if transition == "hold" else "E: translate") in animation
        assert "android:duration" in animation
        if transition != "hold":
            assert "android:fromYDelta" in animation and "android:toYDelta" in animation
    # Read the assembled DEX, not just the patch's smali string.
    classes = Counter(re.findall(r"Class descriptor\s+: '([^']+)'", result))
    assert classes["Lapp/lensenhanced/SearchActivity;"] == 1
    assert not [c for c, n in classes.items() if n > 1], "Duplicate DEX classes"
    start = result.split(stock + ".onCreate:(Landroid/os/Bundle;)V")
    assert len(start) == 2
    assert "Lapp/lensenhanced/StockBridge;.prepare:" in start[1].splitlines()[1]
    with zipfile.ZipFile(apk) as archive:
        assert archive.testzip() is None
        assert not any(name.endswith(".jpg") for name in archive.namelist() if "lensenhanced" in name)

if not __debug__:
    raise RuntimeError("Enable Python assertions")
for name in fixtures:
    inspect(name)
    print(name, "OK", flush=True)
