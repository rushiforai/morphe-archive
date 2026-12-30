"""Check a patched Google clone against the selected microG vendor using Android SDK aapt."""

import argparse
import re
import subprocess
import zipfile


def verify(apk, vendor, aapt):
    def dump(*args):
        return subprocess.check_output([aapt, "dump", *args], text=True)

    other = "app.revanced" if vendor == "app.morphe" else "app.morphe"
    manifest = dump("xmltree", apk, "AndroidManifest.xml")
    permissions = set(re.findall(r"uses-permission[^:]*: name='([^']+)'", dump("permissions", apk)))
    extended = f"{vendor}.gms.EXTENDED_ACCESS"
    assert extended in permissions, f"Missing {extended}"
    assert "android.permission.GET_ACCOUNTS" in permissions
    assert other + "." not in manifest, "Mixed microG packages in the manifest"
    queries = manifest.split("E: queries", 1)[1].split("\n    E:", 1)[0]
    assert f'"{vendor}.android.gms"' in queries, "Missing microG package visibility"
    for suffix in ("AD_ID", "AD_ID_NOTIFICATION", "ACTIVITY_RECOGNITION"):
        for prefix in ("app.morphe", "app.revanced", "com.google"):
            assert f"{prefix}.android.gms.permission.{suffix}" not in permissions
    if "17.86.11.sa.arm64" in dump("badging", apk).splitlines()[0]:
        widget = manifest.split(".searchwidget.GoogleSearchWidgetProvider\"", 1)[1].split("E:", 1)[0]
        assert re.search(r"android:enabled\([^)]*\)=\(type 0x12\)0x0\b", widget)

    # Check DEX as well as XML. A stale injected permission silently breaks the sign-in dialog.
    expected = {vendor, f"{vendor}.android.gms", extended, f"content://{vendor}.android.gsf.gservices"}
    with zipfile.ZipFile(apk) as archive:
        assert archive.testzip() is None
        for name in archive.namelist():
            if not re.fullmatch(r"classes\d*\.dex", name):
                continue
            dex = archive.read(name)
            assert f"{other}.gms.EXTENDED_ACCESS".encode() not in dex
            assert f"{other}.android.gms\0".encode() not in dex
            expected = {value for value in expected if value.encode() + b"\0" not in dex}
    assert not expected, f"Missing microG references: {expected}"


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk")
    parser.add_argument("vendor", choices=["app.morphe", "app.revanced"])
    parser.add_argument("--aapt", default="aapt")
    args = parser.parse_args()
    verify(args.apk, args.vendor, args.aapt)
