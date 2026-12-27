#!/usr/bin/env python3
"""Build the Cast cleanup fallback candidate from the verified v2.4.2-dev.3 MPP."""
import argparse
from concurrent.futures import ThreadPoolExecutor
import copy
import hashlib
import runpy
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

REVISION = Path(__file__).resolve().parent
ROOT = REVISION.parents[2]
PREVIOUS = "2.4.2-dev.3"
VERSION = "2.4.2-dev.4"
BASE_SHA = "17a00f7b20cbf946067a555b0c5e4e7746bef2a5e624ac0a2a16bc3df5e7d629"
ECJ_SHA = "01f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948"
MORPHE_SHA = "21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628"
ANDROID_SHA = "cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32"
D8_SHA = "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3"
GRADLE_SHA = "4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b"
PACKAGE = Path("app/nicoid/patches")
SOURCE = ROOT / "patches/src/main"
PRUNER = PACKAGE / "LegacyOkHttpPrune262.java"
HOST_CLASSES = {
    "java": PACKAGE / "LegacyOkHttpPrune262.class",
    "kotlin": PACKAGE / "LateCastIntegrationKt.class",
}
ANDROID_PATCH = "classes.dex"
HELPERS = "nicoid/helpers.mpe"
MANIFEST = "META-INF/MANIFEST.MF"
tools = runpy.run_path(str(REVISION.parent / "v2.4.2-dev.1/build_candidate.py"))
api = tools["api"]


def sha(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def compile_host(work, ecj, morphe, gradle, java_source, cast_source=None):
    libs = work / "libs"
    libs.mkdir()
    with ZipFile(gradle) as archive:
        for entry in archive.infolist():
            path = Path(entry.filename)
            if (path.parent.as_posix() == "gradle-9.9.3/lib" and path.suffix == ".jar"
                    and path.name.startswith(("kotlin-", "annotations-", "kotlinx-coroutines-"))):
                (libs / path.name).write_bytes(archive.read(entry))
    annotations = libs / "annotations-24.0.1.jar"
    subprocess.run(["java", "-jar", str(ecj), "-nowarn", "-proc:none", "-8", "-cp", str(morphe),
                    "-d", str(work / "java"), str(java_source)], check=True)
    subprocess.run(["java", "-cp", str(libs / "*"), "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
                    "-no-stdlib", "-no-reflect", "-Xstring-concat=inline", "-jvm-target", "1.8", "-classpath", f"{morphe}:{annotations}:{work / 'java'}",
                    "-d", str(work / "kotlin"), str(cast_source or SOURCE / "kotlin" / PACKAGE / "LateCastIntegration.kt")],
                   check=True)
    return {path.as_posix(): work / language / path for language, path in HOST_CLASSES.items()}


def build(base, inputs, gradle, output, exercise_rollback=False, *, candidate_version=VERSION,
          exercise_partial=False):
    version = candidate_version
    if exercise_rollback:
        version += "-fallback-test"
    if exercise_partial:
        version += "-partial-test"
    ecj = inputs / "ecj.jar"
    morphe = inputs / "morphe-desktop-2.6.3-all.jar"
    android = inputs / "android.jar"
    d8 = inputs / "r8.jar"
    for path, expected in ((base, BASE_SHA), (ecj, ECJ_SHA), (morphe, MORPHE_SHA), (gradle, GRADLE_SHA),
                           (android, ANDROID_SHA), (d8, D8_SHA)):
        api.require(sha(path) == expected, f"Unexpected build input: {path.name}")
    jars = sorted((inputs / "smali").rglob("*.jar"))
    api.require(bool(jars), "Missing smali tools")
    cp = ":".join(map(str, jars))
    with tempfile.TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp)
        java_source = SOURCE / "java" / PRUNER
        if exercise_rollback:
            api.require(output.name.endswith("-fallback-test.mpp"), "Use a test-only output filename")
            needle = ('    if(!isCastInventory(map.keySet(),castOnly))' if candidate_version == VERSION
                      else '    if(!isCastInventory(map.keySet()))')
            synthetic_source = tools["replace"](java_source.read_text(), needle,
                '    if(!castOnly)throw new IllegalStateException("injected optimized cleanup failure");\n' + needle)
            java_source = work / PRUNER.name
            java_source.write_text(synthetic_source)
        if exercise_partial:
            api.require(output.name.endswith("-partial-test.mpp"), "Use a test-only output filename")
            source = tools["replace"](java_source.read_text(), "     pruneResidual111(map,getter);",
                                      '     log("Injected optional residual cleanup skip");')
            java_source = work / PRUNER.name
            java_source.write_text(source)
        def build_helpers(data):
            dex_dir = work / "helpers"
            classes = api.disassemble(data, dex_dir, cp)
            changes = {}
            for owner in tools["base_tools"]["previous"].VERSIONS:
                source = classes[owner][1]
                api.require(PREVIOUS in source, f"Missing runtime version in {owner}")
                changes[owner] = source.replace(PREVIOUS, version)
            return tools["assemble"](classes, dex_dir, cp, changes)
        with ThreadPoolExecutor(max_workers=2) as pool:
            helper_job = pool.submit(build_helpers, original.read(HELPERS))
            compiled = compile_host(work, ecj, morphe, gradle, java_source)
            updates = {name: path.read_bytes() for name, path in compiled.items()}
            dex = work / "android-donor"
            dex.mkdir()
            subprocess.run(["java", "-cp", str(d8), "com.android.tools.r8.D8", "--release",
                            "--min-api", "28", "--no-desugaring", "--lib", str(android), "--output", str(dex),
                            *map(str, compiled.values())], check=True)
            root_dir = work / "android-root"
            root_classes = api.disassemble(original.read(ANDROID_PATCH), root_dir, cp)
            android_classes = api.disassemble((dex / ANDROID_PATCH).read_bytes(), work / "android-classes", cp)
            descriptors = {"L" + name.removesuffix(".class") + ";" for name in compiled}
            api.require(set(android_classes) == descriptors <= set(root_classes), "Unexpected Android patch class inventory")
            updates[ANDROID_PATCH] = tools["assemble"](root_classes, root_dir, cp,
                                                        {name: android_classes[name][1] for name in descriptors})
            updates[HELPERS] = helper_job.result()
        updates[MANIFEST] = tools["replace"](original.read(MANIFEST), f"Version: {PREVIOUS}\r\n".encode(),
                                             f"Version: {version}\r\n".encode())
        api.require(updates.keys() <= set(original.namelist()), "Missing required base entries")
        with ZipFile(output, "x") as candidate:
            for info in original.infolist():
                data = updates[info.filename] if info.filename in updates else original.read(info)
                candidate.writestr(copy.copy(info), data, compresslevel=9)
    subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_android_mpp.py"), str(output), version],
                   check=True)
    if not (exercise_rollback or exercise_partial):
        subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_runtime_inventory.py"), str(output), version],
                       check=True)
    print(f"{output.name} {sha(output)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for arg in ("base", "inputs", "gradle_zip", "output"):
        parser.add_argument(arg, type=lambda value: Path(value).resolve())
    parser.add_argument("--exercise-rollback", action="store_true")
    args = parser.parse_args()
    build(args.base, args.inputs, args.gradle_zip, args.output, args.exercise_rollback)
