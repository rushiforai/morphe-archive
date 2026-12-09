"""Verify the built APK contains the divider and its normal playback entry points."""
from pathlib import Path
import re
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

apk, tools = map(Path, sys.argv[1:])
cp = ":".join(str(p.resolve()) for p in sorted(tools.rglob("*.jar")))
classes = {
    "Le/e/a/LandscapeDivider;": "e/e/a/LandscapeDivider.smali",
    "Le/e/a/AmbientLight$Layer;": "e/e/a/AmbientLight$Layer.smali",
    "Le/e/a/AmbientLight$Glow;": "e/e/a/AmbientLight$Glow.smali",
    "Le/e/a/r;": "e/e/a/r.smali",
    "Lcom/sauzask/nicoid/NicoidVideoActivity;": "com/sauzask/nicoid/NicoidVideoActivity.smali",
    "Lcom/sauzask/nicoid/NicoidVideoFragment;": "com/sauzask/nicoid/NicoidVideoFragment.smali",
}

with TemporaryDirectory() as tmp, ZipFile(apk) as archive:
    work = Path(tmp)
    for name in archive.namelist():
        if not re.fullmatch(r"classes\d*\.dex", name):
            continue
        data = archive.read(name)
        present = [cls for cls in classes if cls.encode() in data]
        if not present:
            continue
        dex = work / name
        dex.write_bytes(data)
        subprocess.run(["java", "-cp", cp, "org.jf.baksmali.Main", "disassemble", "-j", "1",
                        "-a", "28", "--classes", ",".join(present), "-o", str(work), str(dex)],
                       check=True, timeout=60)
    divider, ambient, glow, adapter, activity, fragment = [(work / path).read_text() for path in classes.values()]
    dispatch = activity.split(" dispatchTouchEvent(", 1)[1].split(".end method", 1)[0]
    assert 0 <= dispatch.find("LandscapeDivider;->route(") < dispatch.index("PlayerGestures;->touch(")
    layout = fragment.split(" i(I)V", 1)[1].split(".end method", 1)[0]
    assert layout.count("LandscapeDivider;->install(Landroid/view/View;II)V") == 1
    assert "->e0:I" in layout and "->d0:I" in layout
    assert "->postOnAnimation(" in divider
    assert ambient.count("LandscapeDivider;->split(Landroid/view/View;Z)Z") == 2
    assert "LandscapeDivider;->ambientBase(" in glow
    assert "LandscapeDivider;->commentLine(Landroid/widget/TextView;Z)V" in adapter
    assert "View;->setLayoutParams(" in divider and "->setContentView(" not in divider
    assert b"Le/e/a/MediaCardClose;" in b"".join(archive.read(n) for n in archive.namelist()
                                                if re.fullmatch(r"classes\d*\.dex", n))
print("PASS: final APK wiring for video dimensions, frame-paced divider, ambient, comment wrapping and dev.1 receiver")
