"""Build the task-removal media card fix on the exact published 2.4.3."""
from copy import copy
from pathlib import Path
import runpy
import struct
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
PREVIOUS = runpy.run_path(str(HERE.parent / "v2.4.3-dev.2/build_candidate.py"))
api, assemble, replace = (PREVIOUS[key] for key in ("api", "assemble", "replace"))
axml = PREVIOUS["AXML"]
OLD = "2.4.3"
NEW = "2.4.4-dev.1"
BASE_SHA = "416ab86c0b4e56e1a49acb4fa254747e78c822b954aec0f9bbb4c849eaac0c51"
RECEIVER = "e.e.a.MediaCardClose"


def add_receiver(data):
    parts = axml["chunks"](data)
    pool = next(part for kind, part in parts if kind == 1)
    names, _, _ = axml["strings"](pool)
    receiver_name = len(names)
    pool = axml["append_string"](pool, RECEIVER)
    tag, android = names.index("receiver"), names.index(axml["ANDROID"])
    attrs = (
        (android, names.index("name"), receiver_name, 8, 0, 3, receiver_name),
        (android, names.index("exported"), 0xffffffff, 8, 0, 0x12, 0),
    )
    start = struct.pack("<HHIIII IHHHHHH", 0x102, 16, 76, 0, 0xffffffff,
                        0xffffffff, tag, 20, 20, 2, 0, 0, 0)
    start += b"".join(struct.pack("<IIIHBBI", *attr) for attr in attrs)
    end = struct.pack("<HHIIIII", 0x103, 16, 24, 0, 0xffffffff, 0xffffffff, tag)
    out = []
    inserted = 0
    for kind, part in parts:
        if kind == 1:
            part = pool
        if kind == 0x103 and names[struct.unpack_from("<I", part, 20)[0]] == "application":
            out.extend((start, end))
            inserted += 1
        out.append(part)
    api.require(inserted == 1, "Expected one application")
    body = b"".join(out)
    return struct.pack("<HHI", 3, 8, 8 + len(body)) + body


def build(base, smali, output):
    api.require(api.sha(base.read_bytes()) == BASE_SHA, "Expected exact published 2.4.3 MPP")
    cp = ":".join(str(jar.resolve()) for jar in sorted(smali.rglob("*.jar")))
    api.require(bool(cp), "Missing pinned smali")
    helpers, manifest, resources = "nicoid/helpers.mpe", "META-INF/MANIFEST.MF", "nicoid/resources.zip"
    with TemporaryDirectory() as tmp, ZipFile(base) as original:
        PREVIOUS["verify_bundle"](original, OLD)
        work = Path(tmp)
        directory = work / "helpers"
        classes = api.disassemble(original.read(helpers), directory, cp)
        versions = PREVIOUS["DEV1"]["base"]["base_tools"]["previous"].VERSIONS
        changes = {}
        for owner in versions:
            raw = classes[owner][1]
            api.require(OLD in raw, "Missing version in " + owner)
            changes[owner] = raw.replace(OLD, NEW)

        controls = "Le/e/a/MediaControls;"
        raw = classes[controls][1]
        old = '''    const-string v11, "stop"

    invoke-static {v0, v11, v8}, Le/e/a/MediaControls;->action(Le/e/a/MediaControls$State;Ljava/lang/String;I)Landroid/app/PendingIntent;'''
        new = '''    invoke-static {v0, v8}, Le/e/a/MediaCardClose;->pending(Le/e/a/MediaControls$State;I)Landroid/app/PendingIntent;'''
        changes[controls] = replace(raw, old, new)
        def add_to_late_dex(data):
            late = work / "sdk3"
            late_classes = api.disassemble(data, late, cp)
            path = work / "new-helpers/e/e/a/MediaCardClose.smali"
            return assemble(late_classes, late, cp, {},
                            {"Le/e/a/MediaCardClose;": (path, (HERE / path.name).read_text())})

        sdk = "nicoid/cast-sdk.zip"
        updates = {
            helpers: assemble(classes, directory, cp, changes),
            sdk: PREVIOUS["patch_zip"](original.read(sdk), "sdk-3.dex", add_to_late_dex),
            manifest: replace(original.read(manifest), f"Version: {OLD}\r\n".encode(),
                              f"Version: {NEW}\r\n".encode()),
            resources: PREVIOUS["patch_zip"](original.read(resources), "AndroidManifest.xml", add_receiver),
        }
        with ZipFile(output, "x") as candidate:
            for info in original.infolist():
                candidate.writestr(copy(info), updates.get(info.filename, original.read(info)), compresslevel=9)
        with ZipFile(output) as candidate:
            api.require(candidate.testzip() is None and candidate.namelist() == original.namelist(),
                        "Invalid candidate layout")
            for name in candidate.namelist():
                api.require(candidate.read(name) == updates.get(name, original.read(name)),
                            "Unexpected MPP member: " + name)
    print(NEW, api.sha(output.read_bytes()))


if __name__ == "__main__":
    build(*map(Path, sys.argv[1:]))
