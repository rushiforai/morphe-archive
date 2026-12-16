import json, sys, zipfile
from pathlib import Path

metadata = json.loads(Path("patches-list.json").read_text())
assert metadata["version"] == "0.0.5", metadata["version"]
patches = {p["name"]: p for p in metadata["patches"]}
expected = {
    "AppsFlyer advertising identifier opt-out", "Complete themed app icon support",
    "Custom app icon", "Default to system appearance", "Disable optional update reminders",
    "Hide app-rating dialog", "In-app patch settings", "Fixed Order Again tab",
    "Force highest refresh rate", "Reduce app haptic feedback", "Reduce nonessential analytics",
    "Show live cart value", "Hide District shortcut", "Show spending dashboard", "Fix maps",
}
assert len(metadata["patches"]) == 15 and set(patches) == expected, set(patches)
for p in patches.values():
    assert p["default"] is True, p["name"]
    pkgs = p["compatiblePackages"]
    assert len(pkgs) == 1 and pkgs[0]["packageName"] == "com.grofers.customerapp"
    assert pkgs[0]["apkFileType"] == "APKM"
    targets = pkgs[0]["targets"]
    assert len(targets) == 1
    assert targets[0]["version"] == "18.45.1"
    assert targets[0]["versionCodes"] == {"ARM64_V8A": 280180451}
    assert targets[0]["isExperimental"] is False
assert not patches["Custom app icon"].get("options"), "Icon choices must be in-app only"
branding = Path("patches/src/main/kotlin/dev/vtsal/blinkit/patches/BrandingPatches.kt").read_text()
assert 'dependsOn(inAppIconPicker)' in branding
assert 'ic_launcher_$part' not in branding
gallery = Path("extensions/extension/src/main/java/dev/vtsal/blinkit/extension/ProfileIconPicker.java").read_text()
assert 'Patch-selected icon' not in gallery and 'queryIntentActivities' in gallery
with zipfile.ZipFile(sys.argv[1]) as z:
    dex = z.read("classes.dex")
    ext = z.read("extensions/extension.mpe")
    assert b"Ldev/vtsal/blinkit/patches/LiveCartValuePatchKt;" in dex
    assert b"Ldev/vtsal/blinkit/patches/DistrictShortcutPatchKt;" in dex
    assert b"hideDistrict" in ext and b"hide_district" in ext
    assert b"Ldev/vtsal/blinkit/patches/SpendingDashboardPatchKt;" in dex
    assert b"Ldev/vtsal/blinkit/extension/SpendingDashboardActivity;" in ext
    assert b"Ldev/vtsal/blinkit/extension/InsightsNavigation;" in ext
    assert b"spending_dashboard" in ext and b"Ldev/vtsal/blinkit/extension/SpendingHistoryCapture;" in ext
    assert b"Ldev/vtsal/blinkit/extension/SpendingLedger;" in ext
    assert b"Ldev/vtsal/blinkit/extension/OrderCardPolicy;" in ext
    assert b"Ldev/vtsal/blinkit/extension/OrderCardReader;" in ext
    assert b"Ldev/vtsal/blinkit/extension/NativeHistorySync;" in ext
    assert b"Ldev/vtsal/blinkit/extension/HistoryCache;" in ext
    assert b"Ldev/vtsal/blinkit/extension/HistorySyncPolicy;" in ext
    assert b"Ldev/vtsal/blinkit/extension/LiveCartValue;" in ext
    assert b"Ldev/vtsal/blinkit/extension/CartValuePolicy;" in ext
    for name in expected:
        assert name.encode() in dex, name
print("15 candidate patches, exact compatibility, original icon default, cart, District and Insights UI preview verified.")

settings=Path("extensions/extension/src/main/java/dev/vtsal/blinkit/extension/PatchSettingsActivity.java").read_text()
runtime=Path("extensions/extension/src/main/java/dev/vtsal/blinkit/extension/RuntimePreferences.java").read_text()
assert settings.count('toggle("Insights · Spending dashboard","spending_dashboard",')==1
assert 'addRow("Insights",' not in settings
assert 'applied.getBoolean(PREFIX+key,false)&&p.getBoolean(key,true)' in runtime
assert 'p.edit().putBoolean(key,value).apply()' in runtime
print("All 15 patches default ON; merged Insights toggle and applied-patch runtime defaults verified")

profile=Path("extensions/extension/src/main/java/dev/vtsal/blinkit/extension/NativeProfileSettings.java").read_text()
legacy=Path("extensions/extension/src/main/java/dev/vtsal/blinkit/extension/ProfileSettingsEntry.java").read_text()
experience=Path("patches/src/main/kotlin/dev/vtsal/blinkit/patches/ExperiencePatches.kt").read_text()
assert "ProfileEntryAssets.install()" in experience
assert "localMedia(false),null,localMedia(true)" in profile
assert 'newInstance("image",null,data,null,null)' in profile
assert "ProfileEntryArtwork.addLegacyIcon(row)" in legacy
assert "NativeProfileSettings.install(app)" in legacy
with zipfile.ZipFile(sys.argv[1]) as z:
    assert b"community_profile_" in z.read("extensions/extension.mpe")
    assert b"ProfileEntryAssets" in z.read("classes.dex")
print("Local profile entry artwork and native/legacy wiring verified")

# Check exact descriptions and all bundled map assets, not just counts.
assert not patches["Fix maps"].get("options")
with zipfile.ZipFile(sys.argv[1]) as z:
    dex=z.read("classes.dex"); ext=z.read("extensions/extension.mpe")
    for p in patches.values():
        assert p["description"].encode() in dex, p["name"]
    for hook in (b"MapsRecoveryPatchKt",b"LegacyConfirm",b"ModernIdle",b"ModernZoom",b"AddressPageAction"):
        assert hook in dex, hook
    for entry in (b"OsmMapBridge",b"OsmGeometry",b"OsmRouteCamera",b"TapZoomGate",b"SelectionGate",b"modernSelectedCamera",b"samePageTarget",b"recoveryDelay",b"followCenter",b"crystal_rider"):
        assert entry in ext, entry
    assert b"OsmReviewDiagnostics" not in ext and b"OSM REVIEW TRACE" not in ext
    assert b"AddressCoordinateUpdate" not in dex
    for asset in ("index.html","map.js","maplibre-gl.js","maplibre-gl.css","LICENSE.txt"):
        data=z.read("blinkit/osm/"+asset)
        assert data and data==Path("patches/src/main/resources/blinkit/osm",asset).read_bytes(),asset
print("Map asset, runtime and diagnostic cleanup contracts passed.")
