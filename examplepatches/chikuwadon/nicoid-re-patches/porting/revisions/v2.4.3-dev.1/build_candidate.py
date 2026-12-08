#!/usr/bin/env python3
"""Build the swipe-seek and Cast discovery candidate from v2.4.2 and nicoid 6.49."""
import argparse
from copy import copy
from io import BytesIO
from pathlib import Path
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

REVISION = Path(__file__).resolve().parent
ROOT = REVISION.parents[2]
sys.path.insert(0, str(ROOT / ".github/scripts"))
from verify_runtime_inventory import verify_bundle

base = runpy.run_path(str(REVISION.parent / "v2.4.2-dev.1/build_candidate.py"))
api = base["api"]
replace = base["replace"]
assemble = base["assemble"]
VERSION = "2.4.3-dev.1"
PREVIOUS = "2.4.2"
BASE_SHA = "317fd34e647acd94544129b9f6cb162114dbe7c439fbe64f1bad71cd29cb999e"
STOCK_SHA = "17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce"
MANIFEST = "META-INF/MANIFEST.MF"
HELPERS = "nicoid/helpers.mpe"
DELTA = "nicoid/method-delta.dex"
SDK = "nicoid/cast-sdk.zip"
TOUCH_LISTENER = "Le/e/a/d1;"
GESTURES = "Le/e/a/PlayerGestures219;"
CAST_OPTIONS = "Lapp/nicoid/castmigration/NicoidCastOptionsProvider;"


def swipe_source(stock, work, cp):
    stock_class = work / "new-helpers"
    subprocess.run(
        ["java", "-cp", cp, "org.jf.baksmali.Main", "disassemble", "--sequential-labels",
         "-a", "28", "--classes", TOUCH_LISTENER, "-o", str(stock_class), str(stock)],
        check=True, timeout=60,
    )
    path = stock_class / "e/e/a/d1.smali"
    raw = path.read_text(encoding="utf-8")
    # The delta replaces fields and selected methods. The stock constructor stays in the APK.
    fields, methods = raw.split("\n# direct methods\n")
    touch = methods[methods.index(".method public onTouch("):]
    start_seek = "    :cond_6\n    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F"
    # v1 and v7 are dead here. p1 is the existing true/default value.
    gate = """    :cond_6
    iget-object v1, p0, Le/e/a/d1;->i:Lcom/sauzask/nicoid/NicoidVideoFragment;
    iget-object v1, v1, Lcom/sauzask/nicoid/NicoidVideoFragment;->a0:Lcom/devbrackets/android/exomedia/ui/widget/VideoView;
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v1
    invoke-static {v1}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
    move-result-object v1
    const-string v7, "gesture_horizontal_seek"
    invoke-interface {v1, v7, p1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v1
    if-eqz v1, :cond_18

    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F"""
    return fields + "\n" + replace(touch, start_seek, gate)


def patch_swipe(stock, data, work, cp):
    snapshot = (REVISION / "SwipeSeekListener.smali").read_text(encoding="utf-8")
    if stock is not None:
        api.require(swipe_source(stock, work, cp) == snapshot, "Swipe listener source differs from snapshot")
    path = work / "new-helpers/e/e/a/d1.smali"
    directory = work / "delta"
    delta = api.disassemble(data, directory, cp)
    return assemble(delta, directory, cp, {}, {TOUCH_LISTENER: (path, snapshot)})


def patch_helpers(data, work, cp):
    directory = work / "helpers"
    helpers = api.disassemble(data, directory, cp)
    changed = {}
    for owner in base["base_tools"]["previous"].VERSIONS:
        raw = helpers[owner][1]
        api.require(PREVIOUS in raw, "Missing helper version: " + owner)
        changed[owner] = raw.replace(PREVIOUS, VERSION)

    # The native swipe listener now checks the preference before entering seek mode.
    # Leave vertical gestures and independent tap actions on their existing paths.
    intercept = """    invoke-static/range {p0 .. p1}, Le/e/a/HorizontalSeek233;->touch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z

    move-result v0

    const/4 v2, 0x1

    if-eqz v0, :cond_0

    return v2

    :cond_0"""
    changed[GESTURES] = replace(helpers[GESTURES][1], intercept, "    const/4 v2, 0x1")
    return assemble(helpers, directory, cp, changed)


def patch_cast(data, work, cp):
    result = BytesIO()
    with ZipFile(BytesIO(data)) as source, ZipFile(result, "w") as target:
        for info in source.infolist():
            content = source.read(info)
            if info.filename == "sdk-1.dex":
                directory = work / "sdk1"
                classes = api.disassemble(content, directory, cp)
                raw = classes[CAST_OPTIONS][1]
                # Match the original receiver-app-ID discovery selector. The session still
                # registers the custom message namespace after connection.
                start = raw.index('    const-string p1, "urn:x-cast:com.sauzask.nicoid"')
                end = raw.index("    const/4 p1, 0x1", start)
                api.require("->setSupportedNamespaces(" in raw[start:end], "Unexpected Cast options")
                content = assemble(classes, directory, cp, {CAST_OPTIONS: raw[:start] + raw[end:]})
            target.writestr(copy(info), content, compresslevel=9)
    return result.getvalue()


def build(baseline, stock, smali, output):
    api.require(api.sha(baseline.read_bytes()) == BASE_SHA, "Expected published v2.4.2 MPP")
    if stock is not None:
        api.require(api.sha(stock.read_bytes()) == STOCK_SHA, "Expected original nicoid 6.49 APK")
    cp = ":".join(str(jar.resolve()) for jar in sorted(smali.rglob("*.jar")))
    api.require(bool(cp), "Missing pinned smali tools")
    with TemporaryDirectory() as temporary, ZipFile(baseline) as original:
        verify_bundle(original, PREVIOUS)
        work = Path(temporary)
        updates = {
            MANIFEST: replace(original.read(MANIFEST), b"Version: 2.4.2\r\n", b"Version: 2.4.3-dev.1\r\n"),
            DELTA: patch_swipe(stock, original.read(DELTA), work, cp),
            HELPERS: patch_helpers(original.read(HELPERS), work, cp),
            SDK: patch_cast(original.read(SDK), work, cp),
        }
        with ZipFile(output, "x") as candidate:
            for info in original.infolist():
                candidate.writestr(copy(info), updates.get(info.filename, original.read(info)), compresslevel=9)
        with ZipFile(output) as candidate:
            api.require(candidate.testzip() is None, "Invalid candidate archive")
            api.require(candidate.namelist() == original.namelist(), "MPP members changed")
            for name in candidate.namelist():
                api.require(candidate.read(name) == updates.get(name, original.read(name)), "Unexpected member: " + name)
            verify_bundle(candidate, VERSION)
    print(VERSION, api.sha(output.read_bytes()))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for argument in ("baseline", "stock", "smali", "output"):
        parser.add_argument(argument, type=Path)
    build(**vars(parser.parse_args()))
