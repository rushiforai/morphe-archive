"""Verify the receiver survives patch application and remains non-exported."""
from pathlib import Path
import runpy
import struct
import sys
from zipfile import ZipFile

builder = runpy.run_path(str(Path(__file__).with_name("build_candidate.py")))
xml = builder["axml"]
receiver = builder["RECEIVER"]

with ZipFile(sys.argv[1]) as apk:
    parts = xml["chunks"](apk.read("AndroidManifest.xml"))
    names, _, _ = xml["strings"](next(part for kind, part in parts if kind == 1))
    found = []
    stack = []
    for kind, part in parts:
        if kind == 0x103:
            assert stack.pop() == names[struct.unpack_from("<I", part, 20)[0]]
        if kind != 0x102:
            continue
        tag, attrs, _ = xml["element"](part, names)
        values = {names[a[1]]: a for a in attrs}
        if tag == "receiver" and "name" in values and names[values["name"][6]] == receiver:
            assert stack == ["manifest", "application"], stack
            assert names[values["name"][0]] == xml["ANDROID"]
            found.append(values["exported"])
        stack.append(tag)
    assert not stack and len(found) == 1
    assert names[found[0][0]] == xml["ANDROID"] and found[0][5:] == (0x12, 0)
    assert any(b"Le/e/a/MediaCardClose;" in apk.read(name) for name in apk.namelist()
               if name.startswith("classes") and name.endswith(".dex"))
print("PASS: patched APK contains the non-exported media stop receiver and its DEX")
