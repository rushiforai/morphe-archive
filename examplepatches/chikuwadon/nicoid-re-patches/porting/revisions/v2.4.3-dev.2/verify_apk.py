#!/usr/bin/env python3
"""Verify the emitted dev.2 APK against the patched dev.1 APK."""
from pathlib import Path
import re
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

baseline, candidate, tools = map(Path, sys.argv[1:])
here = Path(__file__).resolve().parent
builder = runpy.run_path(str(here / "build_candidate.py"))
inventory = runpy.run_path(str(here.parent / "v2.4.2-dev.4/verify_rebuild.py"))["inventory"]
require = builder["api"].require
old_classes, old_manifest, old_resources = inventory(baseline)
new_classes, new_manifest, new_resources = inventory(candidate)
require(new_classes == old_classes | {"Le/e/a/VideoBack;"}, "Unexpected APK class changes")
require(new_manifest == builder["patch_manifest"](old_manifest), "Unexpected manifest changes")
require(new_resources == old_resources, "Resource table changed")

owners = ["com/sauzask/nicoid/NicoidVideoActivity", "com/sauzask/nicoid/NicoidVideoFragment",
          "e/e/a/VideoBack", "e/e/a/PlaybackState", "e/e/a/PlaybackPreferences",
          "e/e/a/PlayerGestures219", "e/e/a/VerticalSwipe226", "e/e/a/d1"]
cp = ":".join(str(jar.resolve()) for jar in sorted(tools.rglob("*.jar")))
with TemporaryDirectory() as temp, ZipFile(candidate) as apk:
    root = Path(temp)
    output = root / "disassembled"
    for name in apk.namelist():
        if not re.fullmatch(r"classes\d*\.dex", name):
            continue
        dex = root / name
        dex.write_bytes(apk.read(name))
        subprocess.run(["java", "-cp", cp, "org.jf.baksmali.Main", "disassemble",
                        "--classes", ",".join("L" + owner + ";" for owner in owners),
                        "-a", "28", "-o", str(output), str(dex)], check=True)
    activity, fragment, callback, state, prefs, gestures, vertical, swipe = (
        (output / (owner + ".smali")).read_text() for owner in owners)
    require(" onPostResume()V" in activity and "->register(" in activity
            and "->unregister(" in activity, "Incomplete Back lifecycle")
    require("->onBackPressed()V" in callback and " onKeyLongPress(" in activity,
            "Existing Back path missing")
    require(fragment.count("PlaybackState;->position(") == 5
            and fragment.count("PlaybackState;->isPlaying(") == 2
            and "VideoView;->getCurrentPosition()J" in state, "Incomplete playback state routing")
    require("ClassCastException" in prefs and all("PlaybackPreferences;->booleanValue" in raw
            for raw in (gestures, vertical, swipe)), "Incomplete setting compatibility")
print("PASS Back manifest and lifecycle, playback state routing, gesture preferences")
