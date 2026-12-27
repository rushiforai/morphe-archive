"""Run Morphe on a clean merged JumpJump 3.6.5 APK for each patch and the defaults."""
import argparse
import json
import re
import subprocess
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CATALOG = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
VERSION = CATALOG["version"]
BUNDLE = ROOT / f"patches/build/libs/patches-{VERSION}.mpp"
FEATURES = {}
for file in (ROOT / "patches/src/main/kotlin/app").rglob("*Patch.kt"):
    for block in file.read_text(encoding="utf-8").split(" = patch(")[1:]:
        name = re.search(r'\n    name = "(.*?)"', block)[1]
        FEATURES[name] = re.search(r'recordFeature\("(\w+)"\)', block)[1]


def verify(apk, original, expected):
    with zipfile.ZipFile(apk) as result:
        names = set(result.namelist())
        markers = {p.split("/")[-1] for p in names if p.startswith("assets/jj_features/") and not p.endswith("/")}
        assert markers == expected, (markers, expected)
        for key in markers:
            assert result.read("assets/jj_features/" + key).decode() == key
        assert ("assets/jj_releases.json" in names) == ("info" in expected)
        # Check references from modified host classes, excluding the shared
        # extension DEX (which always defines every helper).
        host = b""
        for path in names:
            if re.fullmatch(r"classes\d*\.dex", path) and path not in original:
                dex = result.read(path)
                if b"jj_releases.json" not in dex:
                    host += dex
        hooks = {
            "apps": b"initIrSplitTunneling", "setup": b"initOnboardingSkip",
            "session": b"Lapp/jumpjump/extension/ResponseRewriter;",
            "servers": b"hideVipServers", "tile": b"captureFromQs",
            "info": b"showIfNeeded", "privacy": b"scrubResiduals",
            "label": b"formatModVersion", "routes": b"rewriteConnectorOptions",
            "dns": b"configureTunnelBuilder", "notif": b"VpnNotificationHelper",
        }
        for key, hook in hooks.items():
            assert (hook in host) == (key in expected), (key, hook)
        if "info" in expected:
            notes = json.loads(result.read("assets/jj_releases.json"))[VERSION]
            assert set(notes) == {"en", "fa", "ar", "ru", "tr", "zh"}
        for item, path in [
            ("routes", "assets/files/geosite.dat"),
            ("routes", "assets/files/geoip.dat"),
            ("package", "AndroidManifest.xml"),
            ("tile", "AndroidManifest.xml"),
            ("notif", "AndroidManifest.xml"),
            ("privacy", "AndroidManifest.xml"),
            ("core", "lib/arm64-v8a/libgojni.so"),
            ("clean", "lib/arm64-v8a/libapp.so"),
            ("account", "lib/arm64-v8a/libapp.so"),
        ]:
            if item in expected:
                assert path in names and (path not in original or original[path] != result.getinfo(path).CRC), path
        if "icon" in expected:
            icons = list((ROOT / "patches/src/main/resources/icons").glob("*.*"))
            assert len(icons) == 21
            for icon in icons:
                stem, density = icon.stem.rsplit("_", 1)
                paths = [f"res/mipmap-{density}{suffix}/{stem}{icon.suffix}" for suffix in ("", "-v4")]
                assert any(p in names and result.read(p) == icon.read_bytes() for p in paths), icon
        if "tile" in expected:
            assert "res/drawable/ic_xvpn_tile.xml" in names
        if expected - {"package", "icon", "clean", "account", "core"}:
            assert any(re.fullmatch(r"classes\d*\.dex", p) and p in original
                       and result.getinfo(p).CRC != original[p] for p in names), "Original DEX unchanged"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("cli", type=Path)
    parser.add_argument("apk", type=Path)
    parser.add_argument("out", type=Path)
    parser.add_argument("only", nargs="*")
    parser.add_argument("--recheck", action="store_true", help="Inspect previously generated APKs")
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(args.apk) as source:
        original = {entry.filename: entry.CRC for entry in source.infolist()}
    patches = CATALOG["patches"]
    assert {p["name"] for p in patches} == FEATURES.keys()
    cases = {FEATURES[p["name"]]: p["name"] for p in patches}
    assert len(cases) == len(patches)
    cases["defaults"] = None
    failures = []
    for key in args.only or cases:
        name = cases[key]
        expected = {key} if name else {FEATURES[p["name"]] for p in patches if p["default"]}
        if key == "servers":
            expected.add("session")
        apk = args.out / (key + ".apk")
        log = args.out / (key + ".log")
        command = ["java", "-Xmx2100m", "-jar", args.cli, "patch", "--unsigned", "-p", BUNDLE]
        if name:
            command += ["--exclusive", "-e", name]
        command += ["-o", apk, args.apk]
        try:
            if not args.recheck:
                with log.open("w", encoding="utf-8") as output:
                    subprocess.run(command, stdout=output, stderr=subprocess.STDOUT, check=True)
            verify(apk, original, expected)
            print("PASS", key, flush=True)
        except Exception as error:
            print("FAIL", key, str(error), flush=True)
            failures.append(key)
    if failures:
        raise SystemExit("Failed: " + ", ".join(failures))


if __name__ == "__main__":
    main()

