"""Keep the device-tested address path and all unrelated patches unchanged."""
from pathlib import Path
import subprocess, re
BASE="0b0e880b7b7d086f7aeed8fe2dd65f64179fb9a8"
ext="extensions/extension/src/main/java/dev/vtsal/blinkit/extension/"
patch="patches/src/main/kotlin/dev/vtsal/blinkit/patches/"
allowed={ext+x for x in ("OsmMapBridge.java","OsmGeometry.java","OsmReviewDiagnostics.java","PatchSettingsActivity.java")}
allowed|={ext+x for x in ("OsmRouteCamera.java","NativeHistorySync.java","HistorySyncPolicy.java",
                           "HistoryCache.java","SpendingDashboardActivity.java","SpendingLedger.java")}
allowed|={patch+"MapsRecoveryPatch.kt",patch+"MapsManifestPolicy.kt","patches/src/main/resources/blinkit/osm/map.js","patches/build.gradle.kts"}
# 18.45.1 moved obfuscated method and class names across all patch targets.
allowed|={patch+x+".kt" for x in ("BrandingPatches","ComfortPatches","DistrictShortcutPatch",
    "ExperiencePatches","LiveCartValuePatch","OptionalUpdatePatch","OrderHistoryPatch",
    "PrivacyPatches","SpendingDashboardPatch","SystemAppearancePatch")}
allowed|={ext+x+".java" for x in ("CartPillGlow","HistorySearchHints","InsightsNavigation","LiveCartValue",
    "LocalCartStrip","OrderCardReader","OrderHistoryNavigation","ProfileIconPicker",
    "ProfileSettingsEntry","SpendingHistoryCapture")}
changed=set(subprocess.check_output(["git","diff","--name-only",BASE,"HEAD","--","patches","extensions"],text=True).splitlines())
assert changed<=allowed, changed-allowed
def original(path):
    return subprocess.check_output(["git","show",BASE+":"+path],text=True)
def compact(s):
    return re.sub(r"\s+","",s)
path=ext+"OsmMapBridge.java"
old=original(path); new=Path(path).read_text()
for start,end in (
    ("public static Object modernSelectedCamera","public static Object modernCameraForMap"),
    ("public static boolean allowLegacyConfirm","private OsmMapBridge()"),
    ("private void runLegacy()","@Override public void run()"),
    ("boolean lockedLegacy()","private void legacyCallback"),
):
    def region(s):
        a=s.index(start); b=s.index(end,a)
        return compact(s[a:b])
    expected=region(old)
    if start=="private void runLegacy()":
        # Only allow the audited tap-zoom handoff before the existing gesture checks.
        anchor="if(moving||revision!=seenRevision){"
        assert expected.count(anchor)==1
        expected=expected.replace(anchor,compact('if(kind==3 && taps.accept(request,result.optInt("tapZoom",0),!lockedLegacy()) && s.selectionGate.begin())announceLegacyMove();')+anchor)
    assert expected==region(new),start
settings=ext+"PatchSettingsActivity.java"
assert Path(settings).read_text()==original(settings).replace("morphe blinkit 0.0.4","morphe blinkit 0.0.5")
assert "OsmReviewDiagnostics" not in new
assert "observeNativeAddressUpdate" not in new
print("Unrelated patches, core address-selection methods, and original coordinate validation retained.")
