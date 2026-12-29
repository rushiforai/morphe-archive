"""Offline comparison of a Morphe-patched APK with the 5.30.5.0 port and original splits."""
import argparse
from hashlib import sha256
import json
from pathlib import Path
import re
from struct import unpack_from
from zipfile import ZipFile, ZIP_STORED


def require(condition, message):
    if not condition:
        raise ValueError(message)


def check(path, root, music):
    prefix = "assets/res/skins/default/"
    table = json.loads((root / "docs/palette-530.json").read_text("utf8"))
    seen = set()
    with ZipFile(path) as apk:
        names = set(apk.namelist())
        require(len(names) == len(apk.namelist()) and apk.testzip() is None, "Invalid ZIP")
        for name, row in table.items():
            require(sha256(apk.read(prefix + name)).hexdigest() == row["preview_sha256"], name)
            if name.endswith(".night.lua"):
                require(sha256(apk.read("assets/gw_stock_night/" + name)).hexdigest() == row["stock_sha256"],
                        "OLED off " + name)
        for name in ("motorbike_model.obj", "motorbike_texture_red.png"):
            src = root / "gw_src/assets/map_cars" / name
            require(apk.read(prefix + "cars/" + name) == src.read_bytes(), name)
        for speed in (100, 110, 120):
            for density in ("", "@2x", "@3x"):
                name = f"bigpin_speed_limit_world_{speed}{density}.png"
                require(apk.read(prefix + name) == (root / "gw_src" / prefix / name).read_bytes(), name)
        for name in ("lib/arm64-v8a/libwazegw.so", "assets/res/godot/waze_map_scenes.pck"):
            require(apk.read(name) == (root / "ae_clean/root" / name).read_bytes(), name)
        for so in ("libgwtraffic.so", "libwaze.so"):
            require(b"GWTF530A" in apk.read("lib/arm64-v8a/" + so), so)
        clips = [i for i in apk.infolist() if i.filename.startswith("assets/voice_") and i.filename.endswith(".mp3")]
        require(len(clips) == 52 and all(i.compress_type == ZIP_STORED for i in clips), "Voice clips")
        music_hook = None
        music_receiver = False
        for entry in sorted(names):
            if not re.fullmatch(r"classes\d*\.dex", entry):
                continue
            data = apk.read(entry)
            # Check the extension DEX, since stock Waze also contains ACTION_INIT.
            if music and b"mediabrowser.waze.MusicWazeBroadcastReceiver" in data:
                music_receiver = True
                require(b"com.waze.sdk.audio.ACTION_INIT" in data, "Wrong Waze audio SDK action")
            require(data.startswith(b"dex\n") and unpack_from("<I", data, 88)[0] <= 65536, entry)
            strings = unpack_from("<I", data, 60)[0]
            types = unpack_from("<I", data, 68)[0]
            count, start = unpack_from("<II", data, 96)
            for index in range(start, start + count * 32, 32):
                tid = unpack_from("<I", data, index)[0]
                sid = unpack_from("<I", data, types + tid * 4)[0]
                pos = unpack_from("<I", data, strings + sid * 4)[0]
                while data[pos] & 128:
                    pos += 1
                name = data[pos + 1:data.index(0, pos + 1)]
                require(name not in seen, f"Duplicate {name!r}")
                seen.add(name)
            if b"gwModMenu" in data:
                require(b"Lcom/waze/gw/DrivePin;" in data and b"handleNativeReportMenuAction" in data, "Map hooks")
                music_hook = b"Lcom/waze/gw/PatchedMusicApps;" in data
        for cls in ("Gateway", "DrivePin", "DrivePinMotion", "DrivePinView", "HeadlessAlertAudio", "MorpheCompat"):
            require(f"Lcom/waze/gw/{cls};".encode() in seen, cls)
        require(music_hook is not None, "Missing patched menu")
        require(music_hook == music, "Music patch selection")
        require(not music or music_receiver, "Missing patched YouTube Music discovery")
    print(path.name, len(seen), "unique classes, assets and palettes OK")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("root", type=Path, help="Path to staged wazemod530")
    parser.add_argument("apk", type=Path)
    parser.add_argument("--music", action="store_true")
    args = parser.parse_args()
    check(args.apk, args.root, args.music)
