#!/usr/bin/env python3
"""
Morphe Patch Bundle Builder for Snapchat (com.snapchat.android).
Compiles native Android extension to .mpe, compiles Kotlin patches,
runs D8 dexer, packages .mpp with Name manifest, signs with Ed25519 key,
and updates patches-list.json & patches-bundle.json.
"""

import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / "work" / "tools"
BUILD = ROOT / "patches" / "build"
EXT_BUILD = ROOT / "extensions" / "build"

PROPERTIES_FILE = ROOT / "gradle.properties"
if PROPERTIES_FILE.exists():
    PROPERTIES = dict(line.split("=", 1) for line in PROPERTIES_FILE.read_text().splitlines() if "=" in line)
    PROPERTIES = {k.strip(): v.strip() for k, v in PROPERTIES.items()}
else:
    PROPERTIES = {}

VERSION = PROPERTIES.get("version", "1.0.0")
RELEASE_TAG = PROPERTIES.get("releaseTag", f"v{VERSION}")
ASSET_NAME = PROPERTIES.get("releaseAsset", f"patches-{VERSION}.mpp")

KEY_FILE = ROOT / "morphe-signing.key"
PUB_FILE = ROOT / "morphe-signing.pub"


def run(*args, cwd=ROOT):
    cmd = [str(a) for a in args]
    subprocess.run(cmd, cwd=cwd, check=True)


def digest(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while chunk := f.read(65536):
            h.update(chunk)
    return h.hexdigest()


def ensure_signer():
    classes_dir = TOOLS / "classes"
    classes_dir.mkdir(parents=True, exist_ok=True)
    signer_class = classes_dir / "util" / "Signer.class"
    if not signer_class.exists():
        run("javac", "-cp", TOOLS / "morphe.jar", "-d", classes_dir, ROOT / "scripts" / "util" / "Signer.java")

    if not KEY_FILE.exists() or not PUB_FILE.exists():
        print("== Generating new Ed25519 signing key...", flush=True)
        run("java", "-cp", f"{TOOLS / 'morphe.jar'}:{classes_dir}", "util.Signer", "keygen", str(KEY_FILE), str(PUB_FILE))


def build_extension():
    print("== Compiling Snapchat native extension (Java -> DEX)", flush=True)
    ext_src = ROOT / "extensions" / "snapchat" / "src" / "main" / "java"
    java_files = sorted(ext_src.rglob("*.java"))

    classes_dir = EXT_BUILD / "classes"
    dex_dir = EXT_BUILD / "dex"
    if classes_dir.exists():
        shutil.rmtree(classes_dir)
    if dex_dir.exists():
        shutil.rmtree(dex_dir)
    classes_dir.mkdir(parents=True, exist_ok=True)
    dex_dir.mkdir(parents=True, exist_ok=True)

    android_jar = TOOLS / "android.jar"
    morphe_jar = TOOLS / "morphe.jar"

    run("javac", "-encoding", "UTF-8", "-source", "11", "-target", "11",
        "-cp", f"{android_jar}:{morphe_jar}",
        *java_files, "-d", classes_dir)

    class_files = sorted(classes_dir.rglob("*.class"))
    run("java", "-Xmx384m", "-cp", TOOLS / "r8.jar", "com.android.tools.r8.D8",
        "--release", "--min-api", "26", "--lib", android_jar,
        "--output", dex_dir, *class_files)

    mpe_file = EXT_BUILD / "snapchat.mpe"
    # An .mpe file is a zip containing classes.dex
    with zipfile.ZipFile(mpe_file, "w", zipfile.ZIP_DEFLATED) as z:
        z.write(dex_dir / "classes.dex", "classes.dex")

    print(f"Extension built: {mpe_file.relative_to(ROOT)} ({mpe_file.stat().st_size} bytes)", flush=True)
    return mpe_file


def build_patches(mpe_file):
    print("== Compiling Morphe Kotlin Patches", flush=True)
    patch_src = ROOT / "patches" / "src" / "main" / "kotlin"
    kt_files = sorted(patch_src.rglob("*.kt"))

    classes_dir = BUILD / "classes"
    dex_dir = BUILD / "dex"
    libs_dir = BUILD / "libs"
    if classes_dir.exists():
        shutil.rmtree(classes_dir)
    if dex_dir.exists():
        shutil.rmtree(dex_dir)
    classes_dir.mkdir(parents=True, exist_ok=True)
    dex_dir.mkdir(parents=True, exist_ok=True)
    libs_dir.mkdir(parents=True, exist_ok=True)

    android_jar = TOOLS / "android.jar"
    morphe_jar = TOOLS / "morphe.jar"
    gson_jar = TOOLS / "gson.jar"
    kotlinc = TOOLS / "kotlinc" / "bin" / "kotlinc"

    run(kotlinc, "-no-stdlib", "-no-reflect", "-language-version", "2.1", "-api-version", "2.1",
        "-Xsuppress-version-warnings", "-jvm-target", "11", "-Xlambdas=class",
        "-cp", f"{morphe_jar}:{android_jar}:{gson_jar}",
        *kt_files, "-d", classes_dir)

    class_files = sorted(classes_dir.rglob("*.class"))
    print(f"Compiled {len(class_files)} patch classes", flush=True)

    # Dex patch classes
    run("java", "-Xmx384m", "-cp", TOOLS / "r8.jar", "com.android.tools.r8.D8",
        "--release", "--min-api", "26", "--lib", android_jar,
        "--classpath", morphe_jar,
        "--output", dex_dir, *class_files)

    # Package .mpp bundle
    bundle_path = libs_dir / ASSET_NAME
    manifest_content = (
        "Manifest-Version: 1.0\n"
        "Name: snapchat\n"
        "Bundle-Name: snapchat\n"
        f"Version: {VERSION}\n"
        "Description: Snapchat Morphe patches with media downloader, stealth mode, adblock, tracking cleaner, and AMOLED theme.\n"
        "Author: caltcoder\n"
        "Source: https://github.com/caltcoder/snapchat\n"
        "Website: https://github.com/caltcoder/snapchat\n"
        "License: GNU General Public License v3.0\n"
        "Patcher-Version: 2.8.0\n"
        "Created-By: caltcoder Morphe Builder\n\n"
    )

    with zipfile.ZipFile(bundle_path, "w", zipfile.ZIP_DEFLATED) as mpp:
        mpp.writestr("META-INF/MANIFEST.MF", manifest_content)
        # Add all .class files
        for cf in class_files:
            arcname = cf.relative_to(classes_dir).as_posix()
            mpp.write(cf, arcname)
        # Add classes.dex
        mpp.write(dex_dir / "classes.dex", "classes.dex")
        # Add extension mpe
        mpp.write(mpe_file, "extensions/snapchat.mpe")

    print(f"Bundle created: {bundle_path.relative_to(ROOT)} ({bundle_path.stat().st_size} bytes)", flush=True)

    # Sign the .mpp bundle
    print("== Signing .mpp bundle with Ed25519 key...", flush=True)
    ensure_signer()
    classes_dir_tools = TOOLS / "classes"
    sign_cmd = [
        "java", "-cp", f"{TOOLS / 'morphe.jar'}:{classes_dir_tools}",
        "util.Signer", "sign", str(bundle_path), str(KEY_FILE)
    ]
    subprocess.run(sign_cmd, check=True)

    # Generate patches-list.json
    print("== Generating patches-list.json", flush=True)
    run("java", "-Xmx256m", "-cp", f"{bundle_path}:{morphe_jar}:{gson_jar}",
        "util.PatchListGeneratorKt", str(bundle_path), cwd=ROOT / "patches")

    # Checksum
    checksum_file = libs_dir / "SHA256SUMS"
    checksum_file.write_text(f"{digest(bundle_path)}  {bundle_path.name}\n")

    update_bundle_manifest(bundle_path)
    return bundle_path


def update_bundle_manifest(bundle_path):
    print("== Updating patches-bundle.json", flush=True)
    manifest_path = ROOT / "patches-bundle.json"
    from datetime import datetime, timezone
    now = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")

    pub_key = PUB_FILE.read_text().strip() if PUB_FILE.exists() else ""

    metadata = {
        "name": "snapchat",
        "author": "caltcoder",
        "created_at": now,
        "description": "Snapchat Morphe patches with media downloader, stealth mode, adblock, tracking cleaner, and AMOLED theme.",
        "download_url": f"https://github.com/caltcoder/snapchat/releases/download/v{VERSION}/{ASSET_NAME}",
        "page_url": f"https://github.com/caltcoder/snapchat/releases/tag/v{VERSION}",
        "bundle_icon_url": f"https://raw.githubusercontent.com/caltcoder/snapchat/main/patches-bundle.png",
        "public_key": pub_key,
        "signature_download_url": "",
        "version": VERSION
    }
    manifest_path.write_text(json.dumps(metadata, indent=2) + "\n")
    print(f"Manifest written to {manifest_path.relative_to(ROOT)}", flush=True)


def main():
    ensure_signer()
    mpe = build_extension()
    bundle = build_patches(mpe)
    print("\nSUCCESS: Build completed successfully!")
    print(f"Artifact: {bundle.relative_to(ROOT)}")
    print(f"SHA-256:  {digest(bundle)}")


if __name__ == "__main__":
    main()
