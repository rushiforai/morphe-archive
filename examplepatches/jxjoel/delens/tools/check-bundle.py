"""Verify the local candidate without any proprietary input."""
from pathlib import Path
import json
import hashlib
import zipfile

if not __debug__:
    raise RuntimeError("Enable Python assertions")
root = Path(__file__).resolve().parent.parent
catalog = json.loads((root / "patches-list.json").read_text())
patches = catalog["patches"]
by_name = {p["name"]: p for p in patches}
assert len(by_name) == len(patches) == 15
assert [p["name"] for p in patches if not p["default"]] == ["Offline only"]
assert [p["name"] for p in patches if p["category"] == "Advanced"] == ["Offline only"]
option, = by_name["Change package name"]["options"]
assert option["key"] == "packageName" and option["required"] and option["values"] is None
assert option["default"] == "app.lensenhanced.delens"
for patch in patches:
    app, = patch["compatiblePackages"]
    target, = app["targets"]
    assert app["packageName"] == "com.google.ar.lens" and len(app["signatures"]) == 1
    assert target["versionCodes"] == {"ARM64_V8A": 250731009}
    assert target["isExperimental"] and target["version"] == "1.18.250731009"
    assert patch["description"] and patch["category"]
bundle, = (root / "patches/build/libs").glob("*.mpp")
with zipfile.ZipFile(bundle) as z:
    assert z.testzip() is None
    for name in ["classes.dex", "extensions/lens.mpe"]:
        assert z.read(name).startswith(b"dex\n")
    dex = z.read("extensions/lens.mpe")
    assert b"Lapp/lensenhanced/SearchActivity;" in dex
    assert b"com.google.ar.lens.lensenhanced" not in dex
    assert b"DeLens" in dex and b".lensenhanced" in dex
    for token in (b"com.brave.browser", b"android.support.customtabs.extra.SESSION",
                  b"androidx.browser.customtabs.extra.INITIAL_ACTIVITY_HEIGHT_PX",
                  b"android.support.customtabs.extra.EXIT_ANIMATION_BUNDLE", b"le_results_up",
                  b"le_results_down", b"le_results_hold"):
        assert token in dex, token
    for token in (b"Landroid/webkit/WebView;", b"Results ready", b"Choose a trusted browser"):
        assert token not in dex, token
    assert b"app.lensenhanced.patches.LensKt" in z.read("META-INF/morphe/patch-classes")
    attrs = z.read("META-INF/MANIFEST.MF").decode().splitlines()
    assert "Patcher-Version: 2.9.2" in attrs and "Version: " + catalog["version"] in attrs
    for token in (b"Liquid glass", b"glass_enabled", b"glass\x00", b"Dynamic colour", b"AMOLED", b"Lapp/lensenhanced/LucidePaths;", b"Lapp/lensenhanced/Palettes;"):
        assert token in dex, token
    for f in ["LICENSE", "NOTICE", "THIRD_PARTY_NOTICES.md", "licenses/Apache-2.0.txt",
              "licenses/Material-Color-Utilities-Apache-2.0.txt", "licenses/Lucide-ISC-Feather-MIT.txt",
              "licenses/svgpath-MIT.txt"]:
        assert z.read(f) == (root / f).read_bytes()
    assert not any(n.endswith((".apk", ".key", ".jks", ".jpg", ".png")) for n in z.namelist())
assert hashlib.sha256((root/"third-party/core-3.5.4-sources.jar").read_bytes()).hexdigest() == \
    "a611e3b63b661aeb2a81b8b4f4bde2daace1e2976adbb37917a674a0019c8fac"
assert hashlib.sha256((root/"third-party/annotations-13.0-sources.jar").read_bytes()).hexdigest() == (
    "42a5e144b8e81d50d6913d1007b695e62e614705268d8cf9f13dbdc478c2c68e"
)
assert "JetBrains IntelliJ IDEA Annotations 13.0" in (root/"THIRD_PARTY_NOTICES.md").read_text()
print("Bundle and catalogue OK", hashlib.sha256(bundle.read_bytes()).hexdigest())
