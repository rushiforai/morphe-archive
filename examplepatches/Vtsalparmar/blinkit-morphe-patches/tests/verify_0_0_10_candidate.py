import json,sys,zipfile
from pathlib import Path
m=json.loads(Path("patches-list.json").read_text())
assert m["version"]=="0.0.20"
expected=set(["Show live cart value","Show spending dashboard","Custom app icon","Fix maps","In-app patch settings","Complete themed app icon support","Force highest refresh rate","Default to system appearance","Hide District shortcut","Disable optional update reminders","Hide app-rating dialog","Disable app vibrations","Reduce nonessential analytics","AppsFlyer advertising identifier opt-out"])
expected.update(("Hide post-delivery review prompt","AMOLED dark mode"))
assert len(m["patches"])==32
seen={}
with zipfile.ZipFile(sys.argv[1]) as z:
    manifest=z.read("META-INF/MANIFEST.MF").decode().replace("\r\n","\n").replace("\n ","")
    assert "Blinkit Lit 18.49.1, compatible with Morphe" in manifest
    dex=z.read("classes.dex");ext=z.read("extensions/extension.mpe")
    assert b"OrderHistoryPatchKt" not in dex and b"Fixed Order Again tab" not in dex
    for p in m["patches"]:
        assert p["default"] is True and p.get("category") is None,p
        assert len(p["compatiblePackages"])==1
        c=p["compatiblePackages"][0]; pkg=c["packageName"]
        assert pkg in ("com.grofers.customerapp","com.grofers.customerapp.lit")
        lit=pkg.endswith(".lit")
        assert c["apkFileType"]==("APK" if lit else "APKM")
        assert len(c["targets"])==1
        t=c["targets"][0]
        assert t["version"]==("18.49.1" if lit else "18.49.1")
        assert t["versionCodes"]=={"ARM64_V8A":(280180491 if lit else 280180491)}
        assert t["isExperimental"] is False
        name=p["name"]
        assert name.endswith(" (Lit)")==lit,name
        key=name.removesuffix(" (Lit)")
        assert key not in seen.setdefault(pkg,set())
        seen[pkg].add(key)
        assert name.encode() in dex and p["description"].encode() in dex
    assert len(seen)==2 and all(v==expected for v in seen.values()),seen
    for ns in ("blinkit","blinkitlit"):
        for cls in ("LiveCartValue","InsightsNavigation","OsmMapBridge","PatchSettingsActivity","OrderCardReader","NativeHistorySync","DeliveryTrackingUi","DeliveryPromotionPolicy","AmoledTheme","AmoledPalette","VibrationGate"):
            assert ("Ldev/vtsal/"+ns+"/extension/"+cls+";").encode() in ext
        for cls in ("LiveCartValuePatchKt","MapsRecoveryPatchKt","SpendingDashboardPatchKt","AmoledDarkModePatchKt"):
            assert ("Ldev/vtsal/"+ns+"/patches/"+cls+";").encode() in dex
    for asset in ("index.html","map.js","maplibre-gl.js","maplibre-gl.css","LICENSE.txt"):
        assert z.read("blinkit/osm/"+asset)==Path("patches/src/main/resources/blinkit/osm",asset).read_bytes()
print("32 unique patches, 16 per package, exact versions, default selection and both runtime namespaces verified.")
