#!/usr/bin/env python3
"""Build the 260 ms floating player glide from the verified dev.7 MPP."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from copy import copy
from io import BytesIO
from pathlib import Path
import runpy
import struct
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

REV = Path(__file__).resolve().parent
ROOT = REV.parents[2]
tools = runpy.run_path(str(REV.parent / "v2.4.2-dev.6/build_candidate.py"))
api, assemble, replace, edit_method, sha = (
    tools[k] for k in ("api", "assemble", "replace", "edit_method", "sha"))
BASE = "38f7653f85dfa2d10d9e0b8f6490b3a7c8bc3484373953384073daff89987e26"
PREVIOUS = "2.4.2-dev.7"
VERSION = "2.4.2-dev.8"
INERTIA = "Le/e/a/FloatingInertia;"
FLIGHT = "Le/e/a/FloatingInertia$Flight;"
DURATION_MS = 260


def literal(value):
    return hex(struct.unpack(">I", struct.pack(">f", value))[0])


def edit_glide(classes):
    inertia = replace(classes[INERTIA][1],
                      ".field private static final DURATION_MS:F = 300.0f",
                      f".field private static final DURATION_MS:F = {DURATION_MS}.0f")
    base_factor = literal(300 / 3000)
    new_factor = literal(DURATION_MS / 3000)
    inertia = edit_method(inertia, "distanceFactor(FFF)F",
        lambda body: replace(body, f"    const p0, {base_factor}    # 0.1f",
                                   f"    const p0, {new_factor}"))
    flight = edit_method(classes[FLIGHT][1], "run()V",
        lambda body: replace(body, f"    const/high16 v1, {literal(300)}    # 300.0f",
                                   f"    const/high16 v1, {literal(DURATION_MS)}    # {DURATION_MS}.0f"))
    return {INERTIA: inertia, FLIGHT: flight}


def patch_sdk(data, work, cp):
    out = BytesIO()
    with ZipFile(BytesIO(data)) as source, ZipFile(out, "w") as target:
        for entry in source.infolist():
            dex = source.read(entry)
            if entry.filename == "sdk-3.dex":
                files = work / "sdk3"
                classes = api.disassemble(dex, files, cp)
                dex = assemble(classes, files, cp, edit_glide(classes))
            target.writestr(copy(entry), dex, compresslevel=9)
    return out.getvalue()


def build(base, inputs, output):
    api.require(sha(base) == BASE, "Unexpected verified dev.7 MPP")
    cp = ":".join(str(p) for p in sorted((inputs / "smali").rglob("*.jar")))
    api.require(bool(cp), "Missing smali inputs")
    with TemporaryDirectory() as tmp, ZipFile(base) as source:
        work = Path(tmp)
        with ThreadPoolExecutor(max_workers=2) as pool:
            sdk = pool.submit(patch_sdk, source.read("nicoid/cast-sdk.zip"), work, cp)
            files = work / "helpers"
            classes = api.disassemble(source.read("nicoid/helpers.mpe"), files, cp)
            versions = {}
            for owner in tools["tools"]["base_tools"]["previous"].VERSIONS:
                raw = classes[owner][1]
                api.require(PREVIOUS in raw, f"Missing runtime version in {owner}")
                versions[owner] = raw.replace(PREVIOUS, VERSION)
            helper_result = assemble(classes, files, cp, versions)
            sdk_result = sdk.result()
        updates = {
            "nicoid/helpers.mpe": helper_result,
            "nicoid/cast-sdk.zip": sdk_result,
            "META-INF/MANIFEST.MF": replace(source.read("META-INF/MANIFEST.MF"),
                f"Version: {PREVIOUS}\r\n".encode(), f"Version: {VERSION}\r\n".encode()),
        }
        with ZipFile(output, "x") as target:
            for entry in source.infolist():
                target.writestr(copy(entry), updates[entry.filename] if entry.filename in updates
                                else source.read(entry), compresslevel=9)
    subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_android_mpp.py"), str(output), VERSION],
                   check=True)
    print(f"{output.name} {sha(output)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for arg in ("base", "inputs", "output"):
        parser.add_argument(arg, type=lambda p: Path(p).resolve())
    args = parser.parse_args()
    build(args.base, args.inputs, args.output)
