#!/usr/bin/env python3
"""Build the Reader patch source on top of its pinned Morphe release."""

import argparse
import hashlib
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile


ROOT = Path(__file__).resolve().parents[1]
BASE_VERSION = "2.6.0-dev.11"
BASE_HASH = "266da7ffda715122d6a57c21e473914dc403b026bf1cc6850b02082a12212302"
READER_VERSION = "0.3.0-dev.5"
PATCH_SOURCE = ROOT / "patches/src/main/kotlin/net/holcroft/morphe/reddit/reader"
PATCH_INDEX = "META-INF/morphe/patch-classes"
MANIFEST = "META-INF/MANIFEST.MF"


def run(*arguments):
    subprocess.run([str(argument) for argument in arguments], check=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base", type=Path, required=True, help=f"Official Morphe {BASE_VERSION} MPP")
    parser.add_argument("--cli", type=Path, required=True, help="Morphe Desktop 2.7.0 JAR")
    parser.add_argument("--java-home", type=Path, required=True, help="JDK 21 directory")
    parser.add_argument("--compiler-lib", type=Path, required=True, help="Gradle 9.8.2 lib directory")
    parser.add_argument("--android-sdk", type=Path, required=True, help="Android SDK with platform and build-tools 36")
    parser.add_argument("--out", type=Path, required=True, help="Output .mpp")
    args = parser.parse_args()

    args.base = args.base.resolve()
    args.cli = args.cli.resolve()
    if args.out.resolve() in (args.base, args.cli):
        parser.error("Choose an output path separate from the original bundle and CLI.")
    base_bytes = args.base.read_bytes()
    if hashlib.sha256(base_bytes).hexdigest() != BASE_HASH:
        parser.error(f"The base must match the official Morphe {BASE_VERSION} bundle.")

    executable = ".exe" if os.name == "nt" else ""
    java = args.java_home / "bin" / f"java{executable}"
    d8 = args.android_sdk / "build-tools/36.0.0/lib/d8.jar"
    android = args.android_sdk / "platforms/android-36/android.jar"
    args.out.parent.mkdir(parents=True, exist_ok=True)

    with tempfile.TemporaryDirectory(prefix="reddit-reader-") as temp, zipfile.ZipFile(args.base) as upstream:
        work = Path(temp)
        # Only the renderer belongs in the target app. Keep the patcher's
        # classes and the host's Kotlin runtime out of the extension DEX.
        javac = args.java_home / "bin" / f"javac{executable}"
        views = work / "views"
        stdlib, = args.compiler_lib.glob("kotlin-stdlib-[0-9]*.jar")
        run(javac, "--release", "8", "-encoding", "UTF-8", "-classpath",
            os.pathsep.join(map(str, (android, stdlib))), "-d", views,
            *sorted((ROOT / "extensions/src/main/java").rglob("*.java")))
        view_jar = work / "views.jar"
        with zipfile.ZipFile(view_jar, "w") as jar:
            for path in sorted(views.rglob("*.class")):
                jar.write(path, path.relative_to(views).as_posix())
        view_dex = work / "views.zip"
        run(java, "-cp", d8, "com.android.tools.r8.D8", "--min-api", "26",
            "--lib", android, "--classpath", stdlib, "--output", view_dex, view_jar)
        # Give both JVM and DEX loaders the custom entry points and their upstream dependencies.
        compile_base = work / "upstream.jar"
        compile_base.write_bytes(base_bytes)
        classes = work / "classes"
        run(
            java, "-cp", args.compiler_lib / "*", "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
            "-no-stdlib", "-no-reflect", "-jvm-target", "17", "-module-name", "reddit_reader",
            "-classpath", os.pathsep.join((str(compile_base), str(args.cli))),
            f"-Xfriend-paths={compile_base}", "-d", classes,
            *sorted(PATCH_SOURCE.glob("*.kt")),
        )

        patch_jar = work / "reader.jar"
        patch_files = {p.relative_to(classes).as_posix(): p for p in sorted(classes.rglob("*")) if p.is_file()}
        with zipfile.ZipFile(patch_jar, "w", zipfile.ZIP_DEFLATED) as jar:
            for entry, path in patch_files.items():
                jar.write(path, entry)

        upstream_dex = work / "upstream.dex"
        upstream_dex.write_bytes(upstream.read("classes.dex"))
        compiled_dex = work / "compiled.zip"
        run(java, "-cp", d8, "com.android.tools.r8.D8", "--min-api", "26",
            "--lib", android, "--output", compiled_dex, upstream_dex, patch_jar)

        with zipfile.ZipFile(compiled_dex) as compiled:
            if compiled.namelist() != ["classes.dex"]:
                raise ValueError("The Morphe Android bundle requires one patch DEX.")
            dex = compiled.read("classes.dex")

        manifest = upstream.read(MANIFEST).decode().replace(
            "Name: Morphe Patches", "Name: Reddit Reader for Morphe",
        ).replace(
            "Description: Patches for Morphe", "Description: Reddit Reader and official Morphe Reddit patches",
        ).replace(
            f"Version: {BASE_VERSION}", f"Version: {READER_VERSION}",
        ).replace(
            "Source: git@github.com:MorpheApp/morphe-patches.git",
            "Source: https://github.com/pholcroft/reddit-reader-morphe-source",
        )
        # Register both sets of entry points from one bundle. They share the same
        # patch objects, so the patcher executes their common dependencies once.
        version, class_version, *definitions = upstream.read(PATCH_INDEX).decode().splitlines()
        reddit_definitions = [item for item in definitions if item.startswith("app.morphe.patches.reddit.")]
        if not reddit_definitions:
            raise ValueError("The pinned bundle contains no Reddit patch classes.")
        index = "\n".join((
            version,
            class_version,
            *reddit_definitions,
            "net.holcroft.morphe.reddit.reader.RedditReaderPatchKt",
            "net.holcroft.morphe.reddit.reader.RifViewsPatchKt",
            "net.holcroft.morphe.reddit.reader.CommentAdsPatchKt",
            "",
        )).encode()
        replacements = {MANIFEST: manifest.encode(), PATCH_INDEX: index, "classes.dex": dex}
        if patch_files.keys() & set(upstream.namelist()):
            raise ValueError("A Reader class shadows a class in the original bundle.")

        bundle_path = work / "reader.mpp"
        with zipfile.ZipFile(bundle_path, "w", zipfile.ZIP_DEFLATED) as bundle:
            with zipfile.ZipFile(view_dex) as extension:
                bundle.writestr("extensions/reader.mpe", extension.read("classes.dex"))
            for entry in upstream.infolist():
                bundle.writestr(entry, replacements.get(entry.filename, upstream.read(entry)))
            for entry, path in patch_files.items():
                bundle.write(path, entry)
            for entry in ("LICENSE", "NOTICE"):
                if f"META-INF/{entry}" not in upstream.namelist():
                    bundle.write(ROOT / entry, f"META-INF/{entry}")
        args.out.write_bytes(bundle_path.read_bytes())

    print(f"Built {args.out}")


if __name__ == "__main__":
    main()
