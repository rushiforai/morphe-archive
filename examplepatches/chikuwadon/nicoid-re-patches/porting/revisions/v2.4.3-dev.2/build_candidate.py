#!/usr/bin/env python3
"""Build the dev.2 overlay on the reproducible dev.1 bundle."""
from copy import copy
from io import BytesIO
from pathlib import Path
import re
import runpy
import struct
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
DEV1 = runpy.run_path(str(HERE.parent / "v2.4.3-dev.1/build_candidate.py"))
AXML = runpy.run_path(str(HERE.parent / "v2.3.3-dev.25/back252.py"))
api, assemble, replace = [DEV1[key] for key in ("api", "assemble", "replace")]
verify_bundle = DEV1["verify_bundle"]
OLD = "2.4.3-dev.1"
NEW = "2.4.3-dev.2"
BASE_SHA = "8daca00958251f04be8318840868f47a0de632aefbf37f42d51fdf5bec8438f0"
VIDEO = "Lcom/devbrackets/android/exomedia/ui/widget/VideoView;"
PREF_SIG = "(Landroid/content/SharedPreferences;Ljava/lang/String;Z)Z"
PREF_READ = "Le/e/a/PlaybackPreferences;->booleanValue" + PREF_SIG
REGISTRATION = "Le/e/a/PlatformBackRegistration;"
ACTIVITY = "Lcom/sauzask/nicoid/NicoidVideoActivity;"
BACK_CLASSES = {
    "com.sauzask.nicoid.NicoidVideoActivity",
    "com.sauzask.nicoid.intent.NicoidVideoActivityIntent",
}


def pref_reads(raw):
    pattern = r"invoke-interface (\{[^\n]+\}), Landroid/content/SharedPreferences;->getBoolean\(Ljava/lang/String;Z\)Z"
    result, count = re.subn(pattern, lambda match: f"invoke-static {match[1]}, {PREF_READ}", raw)
    api.require(count > 0, "Missing gesture preference reads")
    return result


def patch_activity(raw):
    field = "    const/4 v0, 0x0\n\n    invoke-static {p0, v0}, Le/e/a/PlaybackSession;->activitySave"
    cleanup = f"""    iget-object v0, p0, {ACTIVITY}->nicoidBack:[Ljava/lang/Object;
    invoke-static {{v0}}, {REGISTRATION}->unregister([Ljava/lang/Object;)V
    const/4 v0, 0x0
    iput-object v0, p0, {ACTIVITY}->nicoidBack:[Ljava/lang/Object;
"""
    raw = replace(raw, ".field public t:Z", ".field private nicoidBack:[Ljava/lang/Object;\n\n.field public t:Z")
    raw = replace(raw, field, cleanup + "\n" + field)
    api.require(" onPostResume()V" not in raw, "Existing player post-resume hook")
    return raw + f"""
.method protected onPostResume()V
    .registers 3
    invoke-super {{p0}}, Landroidx/appcompat/app/AppCompatActivity;->onPostResume()V
    iget-object v0, p0, {ACTIVITY}->nicoidBack:[Ljava/lang/Object;
    if-nez v0, :done
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v0, 0x21
    if-lt v1, v0, :done
    new-instance v1, Le/e/a/VideoBack;
    invoke-direct {{v1, p0}}, Le/e/a/VideoBack;-><init>(Landroid/app/Activity;)V
    const/4 v0, 0x0
    invoke-static {{p0, v1, v0}}, {REGISTRATION}->register(Landroid/app/Activity;Ljava/lang/reflect/InvocationHandler;[Ljava/lang/Object;)[Ljava/lang/Object;
    move-result-object v0
    iput-object v0, p0, {ACTIVITY}->nicoidBack:[Ljava/lang/Object;
    :done
    return-void
.end method
"""


def patch_fragment(raw):
    # Keep call-site units, registers, exception blocks and eligibility checks.
    calls = {"getCurrentPosition()J": f"position({VIDEO})J",
             "isPlaying()Z": f"isPlaying({VIDEO})Z"}
    for source, target in calls.items():
        pattern = r"invoke-virtual (\{v\d+\}), " + re.escape(VIDEO + "->" + source)
        raw, count = re.subn(pattern, lambda m: f"invoke-static {m[1]}, Le/e/a/PlaybackState;->{target}", raw)
        api.require(count > 0, f"Missing player state call: {source}")
    return raw


def patch_manifest(data):
    parts = AXML["chunks"](data)
    names, _, _ = AXML["strings"](next(part for kind, part in parts if kind == 1))
    flag = names.index(AXML["ATTR"])
    namespace = names.index(AXML["ANDROID"])
    found = set()
    changed = []
    for kind, part in parts:
        if kind == 0x102:
            tag, attrs, _ = AXML["element"](part, names)
            name = next((names[a[6]] for a in attrs if names[a[1]] == "name" and a[5] == 3), "")
            name = "com.sauzask.nicoid" + name if name.startswith(".") else name
            if tag == "activity" and name in BACK_CLASSES:
                api.require(name not in found and all(a[1] != flag for a in attrs), "Back flag collision")
                part = bytearray(part)
                struct.pack_into("<I", part, 4, len(part) + 20)
                struct.pack_into("<H", part, 28, len(attrs) + 1)
                part += struct.pack("<IIIHBBI", namespace, flag, 0xffffffff, 8, 0, 0x12, 0xffffffff)
                found.add(name)
        changed.append(part)
    api.require(found == BACK_CLASSES, f"Missing player activities: {BACK_CLASSES - found}")
    body = b"".join(changed)
    return struct.pack("<HHI", 3, 8, 8 + len(body)) + body


def patch_zip(data, member, update):
    result = BytesIO()
    with ZipFile(BytesIO(data)) as source, ZipFile(result, "w") as target:
        api.require(source.namelist().count(member) == 1, f"Missing or duplicate {member}")
        for info in source.infolist():
            raw = source.read(info)
            target.writestr(copy(info), update(raw) if info.filename == member else raw, compresslevel=9)
    return result.getvalue()


def build(baseline, smali, output):
    api.require(api.sha(baseline.read_bytes()) == BASE_SHA, "Expected exact dev.1 MPP")
    cp = ":".join(str(jar.resolve()) for jar in sorted(smali.rglob("*.jar")))
    api.require(bool(cp), "Missing pinned smali")
    with TemporaryDirectory() as tmp, ZipFile(baseline) as original:
        verify_bundle(original, OLD)
        work = Path(tmp)
        manifest = DEV1["MANIFEST"]
        helpers = DEV1["HELPERS"]
        delta = DEV1["DELTA"]
        sdk = DEV1["SDK"]
        directories = {key: work / name for key, name in ((helpers, "helpers"), (delta, "delta"), (sdk, "sdk3"))}
        helper_classes = api.disassemble(original.read(helpers), directories[helpers], cp)
        delta_classes = api.disassemble(original.read(delta), directories[delta], cp)
        versions = DEV1["base"]["base_tools"]["previous"].VERSIONS
        helper_changes = {
            owner: helper_classes[owner][1].replace(OLD, NEW) for owner in versions
        }
        api.require(all(NEW in raw for raw in helper_changes.values()), "Missing previous helper version")
        for owner in ("Le/e/a/PlayerGestures219;", "Le/e/a/VerticalSwipe226;"):
            helper_changes[owner] = pref_reads(helper_classes[owner][1])
        fragment = "Lcom/sauzask/nicoid/NicoidVideoFragment;"
        delta_changes = {ACTIVITY: patch_activity(delta_classes[ACTIVITY][1]),
                         fragment: patch_fragment(delta_classes[fragment][1]),
                         DEV1["TOUCH_LISTENER"]: pref_reads(delta_classes[DEV1["TOUCH_LISTENER"]][1])}

        def patch_sdk3(data):
            directory = directories[sdk]
            classes = api.disassemble(data, directory, cp)
            preference = "Le/e/a/PlaybackPreferences;"
            state = "Le/e/a/PlaybackState;"
            changes = {
                preference: replace(classes[preference][1], ".method static booleanValue" + PREF_SIG,
                                    ".method public static booleanValue" + PREF_SIG),
                state: classes[state][1] + f"""
.method public static position({VIDEO})J
    .registers 3
    invoke-virtual {{p0}}, {VIDEO}->getCurrentPosition()J
    move-result-wide v0
    return-wide v0
.end method

.method public static isPlaying({VIDEO})Z
    .registers 1
    invoke-virtual {{p0}}, {VIDEO}->isPlaying()Z
    move-result p0
    return p0
.end method
""",
            }
            path = work / "new-helpers/e/e/a/VideoBack.smali"
            return assemble(classes, directory, cp, changes,
                            {"Le/e/a/VideoBack;": (path, (HERE / path.name).read_text())})

        resources = "nicoid/resources.zip"
        updates = {
            manifest: replace(original.read(manifest), f"Version: {OLD}\r\n".encode(),
                              f"Version: {NEW}\r\n".encode()),
            resources: patch_zip(original.read(resources), "AndroidManifest.xml", patch_manifest),
            helpers: assemble(helper_classes, directories[helpers], cp, helper_changes),
            delta: assemble(delta_classes, directories[delta], cp, delta_changes),
            sdk: patch_zip(original.read(sdk), "sdk-3.dex", patch_sdk3),
        }
        with ZipFile(output, "x") as candidate:
            for info in original.infolist():
                candidate.writestr(copy(info), updates.get(info.filename, original.read(info.filename)), compresslevel=9)
        with ZipFile(output) as candidate:
            api.require(candidate.testzip() is None and candidate.namelist() == original.namelist(), "Invalid candidate layout")
            verify_bundle(candidate, NEW)
    print(NEW, api.sha(output.read_bytes()))


if __name__ == "__main__":
    build(*map(Path, sys.argv[1:]))
