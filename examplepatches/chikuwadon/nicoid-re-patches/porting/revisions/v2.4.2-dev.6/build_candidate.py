#!/usr/bin/env python3
"""Overlay current sources on the reviewed development MPP."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from copy import copy
from hashlib import file_digest
from io import BytesIO
from pathlib import Path
import re
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

REVISION = Path(__file__).resolve().parent
ROOT = REVISION.parents[2]
VERSION = "2.4.2-dev.6"
PREVIOUS = "2.4.2-dev.5"
BASE = "289bde17c422613791b81948d584e1ac3cf9833c0f5be21d8f4635ece5be371a"
tools = runpy.run_path(str(REVISION.parent / "v2.4.2-dev.1/build_candidate.py"))
api = tools["api"]
replace = tools["replace"]
assemble = tools["assemble"]
PACKAGE = "Le/e/a/"
HELPERS = "nicoid/helpers.mpe"
SDK = "nicoid/cast-sdk.zip"
MANIFEST = "META-INF/MANIFEST.MF"


def sha(path):
    with path.open("rb") as stream:
        return file_digest(stream, "sha256").hexdigest()


def edit_method(raw, signature, edit):
    headers = list(re.finditer(r"^\.method [^\n]* " + re.escape(signature) + r"$", raw, re.M))
    api.require(len(headers) == 1, f"Expected one method definition: {signature}")
    start = headers[0].start()
    end = raw.index("\n.end method", start)
    return raw[:start] + edit(raw[start:end]) + raw[end:]


def replace_body(raw, signature, first, last, replacement):
    def edit(body):
        start = body.index(first)
        end = body.index(last, start)
        return body[:start] + replacement + body[end:]
    return edit_method(raw, signature, edit)


def patch_helpers(classes):
    changed = {}
    for owner in tools["base_tools"]["previous"].VERSIONS:
        src = classes[owner][1]
        api.require(PREVIOUS in src, "Unexpected runtime version")
        changed[owner] = src.replace(PREVIOUS, VERSION)

    owner = PACKAGE + "PlaybackTransfer221;"
    raw = classes[owner][1]
    raw = replace_body(raw, "isPlaying(Ljava/lang/Object;)Z",
        "    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
        "    return p0", """    invoke-static {p0}, Le/e/a/PlaybackState;->isPlaying(Ljava/lang/Object;)Z
    move-result p0
\n""")
    raw = replace_body(raw, "position(Ljava/lang/Object;)J", "    const/4 v0, 0x0",
        "    return-wide v0", """    invoke-static {p0}, Le/e/a/PlaybackState;->nonnegativePosition(Ljava/lang/Object;)J
    move-result-wide v0
\n""")
    changed[owner] = raw
    owner = PACKAGE + "MiniSession225$Session;"
    changed[owner] = replace_body(classes[owner][1],
        "<init>(Ljava/lang/Object;Landroid/app/Activity;Landroid/view/View;Landroid/view/TextureView;)V",
        "    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
        "    iput-boolean p1, p0, Le/e/a/MiniSession225$Session;->intendedPlaying:Z",
        """    const/4 p2, 0x0
    invoke-static {p3}, Le/e/a/PlaybackState;->isPlaying(Ljava/lang/Object;)Z
    move-result p1
\n""")
    owner = PACKAGE + "PlaybackSession;"
    changed[owner] = replace_body(classes[owner][1], "save(Ljava/lang/Object;Z)V",
        '    const-string p0, "getCurrentPosition"', "    move-result-wide p0",
        """    invoke-static {v1}, Le/e/a/PlaybackState;->position(Ljava/lang/Object;)J
\n""")

    owner = PACKAGE + "SettingsBackup;"
    raw = classes[owner][1]
    changed[owner] = replace_body(raw, "known(Landroid/content/SharedPreferences;)V",
        '    const-string v1, "popup_double_tap_seek"',
        "    sget-object v0, Le/e/a/CommentAppearance192;->KEYS:",
        """    invoke-static {v0}, Le/e/a/PlayerSettings;->registerBackupTypes(Ljava/util/Map;)V
\n""")
    return changed


def patch_inertia(classes):
    owner = PACKAGE + "FloatingInertia;"
    raw = replace_body(classes[owner][1], "enabled(Landroid/content/Context;)Z",
        "    invoke-static {p0}, Landroid/preference/PreferenceManager;",
        "    return p0", """    invoke-static {p0}, Le/e/a/PlayerSettings;->inertiaEnabled(Landroid/content/Context;)Z
    move-result p0
\n""")
    def install(body):
        body = replace(body, '    const-string v0, "floating_player_inertia"',
            '    invoke-static {}, Le/e/a/PlayerSettings;->inertiaKey()Ljava/lang/String;\n    move-result-object v0')
        start = body.index("->setKey(Ljava/lang/String;)V")
        line = body.rindex("\n", 0, start) + 1
        args = body[line:start].split("{", 1)[1].split("}", 1)[0].split(", ")
        end = body.index("->setDefaultValue(Ljava/lang/Object;)V", start)
        end = body.index("\n", end)
        return body[:line] + ("    invoke-static {" + args[0] +
            "}, Le/e/a/PlayerSettings;->configureInertia(Landroid/preference/CheckBoxPreference;)V") + body[end:]
    return edit_method(raw, "install(Landroid/preference/PreferenceActivity;)V", install)

def patch_sdk(data, work, cp, injected):
    output = BytesIO()
    with ZipFile(BytesIO(data)) as source, ZipFile(output, "w") as target:
        for entry in source.infolist():
            dex = source.read(entry)
            if entry.filename == "sdk-3.dex":
                directory = work / "sdk3"
                classes = api.disassemble(dex, directory, cp)
                owner = PACKAGE + "PlayerActions281$OpenPicker;"
                raw = classes[owner][1]
                show = "    invoke-static {p1}, Le/e/a/UiDialogs;->show(Landroid/app/AlertDialog;)V"
                raw = replace(raw, show, show + "\n\n    invoke-static {p1}, Le/e/a/CastPickerLifecycle;->watch(Landroid/app/AlertDialog;)V")
                raw = edit_method(raw, "onDismiss(Landroid/content/DialogInterface;)V", lambda body: replace(
                    body, "    .registers 4", "    .registers 4\n\n    invoke-static {p1}, Le/e/a/CastPickerLifecycle;->unwatch(Landroid/content/DialogInterface;)V"))
                def routes(body):
                    anchor = "    iget-object v0, p0, Le/e/a/PlayerActions281$OpenPicker;->devices:Ljava/util/List;"
                    start = body.index(anchor)
                    return body[:start] + """    iget-object v0, p0, Le/e/a/PlayerActions281$OpenPicker;->names:Landroid/widget/ArrayAdapter;
    if-nez v0, :active_routes
    return-void

    :active_routes
""" + body[start:]
                raw = edit_method(raw, "onRoutesChanged(Ljava/util/List;)V", routes)
                dex = assemble(classes, directory, cp, {owner: raw, PACKAGE + "FloatingInertia;": patch_inertia(classes)}, injected)
            target.writestr(copy(entry), dex, compresslevel=9)
    return output.getvalue()


def build(base, inputs, output):
    api.require(sha(base) == BASE, "Unexpected verified base MPP")
    cp = ":".join(str(p) for p in sorted((inputs / "smali").rglob("*.jar")))
    api.require(bool(cp), "Missing smali inputs")
    with TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp)
        classes = work / "classes"
        dex = work / "runtime"
        dex.mkdir()
        android = inputs / "android.jar"
        subprocess.run(["java", "-jar", str(inputs / "ecj.jar"), "-8", "-proc:none",
                        "-g:none", "-cp", str(android), "-d", str(classes),
                        *map(str, sorted(REVISION.glob("*.java")))], check=True)
        test_classes = work / "tests"
        subprocess.run(["java", "-jar", str(inputs / "ecj.jar"), "-8", "-proc:none",
                        "-cp", f"{android}:{classes}", "-d", str(test_classes),
                        str(REVISION / "tests/PlayerStateTest.java")], check=True)
        subprocess.run(["java", "-cp", f"{android}:{classes}:{test_classes}", "e.e.a.PlayerStateTest"],
                       check=True)
        subprocess.run(["java", "-cp", str(inputs / "r8.jar"), "com.android.tools.r8.D8",
                        "--release", "--min-api", "28", "--no-desugaring", "--lib", str(android),
                        "--output", str(dex), *map(str, sorted(classes.rglob("*.class")))], check=True)
        injected = api.disassemble((dex / "classes.dex").read_bytes(), work / "new-helpers", cp)
        api.require(set(injected) == {PACKAGE + p.stem + ";" for p in REVISION.glob("*.java")},
                    "Unexpected compiled classes")
        with ThreadPoolExecutor(max_workers=2) as pool:
            sdk = pool.submit(patch_sdk, original.read(SDK), work, cp, injected)
            directory = work / "helpers"
            helpers = api.disassemble(original.read(HELPERS), directory, cp)
            helper_result = assemble(helpers, directory, cp, patch_helpers(helpers))
            sdk_result = sdk.result()
        updates = {
            HELPERS: helper_result,
            SDK: sdk_result,
            MANIFEST: replace(original.read(MANIFEST), f"Version: {PREVIOUS}\r\n".encode(),
                             f"Version: {VERSION}\r\n".encode()),
        }
        with ZipFile(output, "x") as result:
            for entry in original.infolist():
                result.writestr(copy(entry), updates[entry.filename] if entry.filename in updates
                                else original.read(entry), compresslevel=9)
    subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_android_mpp.py"), str(output), VERSION],
                   check=True)
    print(f"{output.name} {sha(output)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for path in ("base", "inputs", "output"):
        parser.add_argument(path, type=lambda value: Path(value).resolve())
    args = parser.parse_args()
    build(args.base, args.inputs, args.output)
