#!/usr/bin/env python3
"""Build a local candidate MPP from a committed Git revision without credentials.

This explicit fallback does not run Gradle or replace the repository's CI/release
checks. It compiles all source, runs the existing Python and JVM suites, produces
Android DEX with the pinned official D8, and runs the normal catalogue generator.
Dependency URLs, hashes and extension reuse constraints live in local_build.lock.json.
"""
from __future__ import annotations

import argparse
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
import os
import platform
from pathlib import Path
import re
import shutil
import struct
import subprocess
import sys
import tarfile
import tempfile
import urllib.request
import xml.etree.ElementTree as ET
import zipfile
import zlib

COMPILER = [
    "kotlin-compiler-embeddable-2.4.10.jar", "kotlin-build-tools-api-2.4.10.jar",
    "kotlin-stdlib-2.4.10.jar", "kotlin-script-runtime-2.4.10.jar",
    "kotlin-reflect-1.6.10.jar", "kotlin-daemon-embeddable-2.4.10.jar",
    "kotlinx-coroutines-core-jvm-1.8.0.jar", "annotations-13.0.jar",
]
RUNTIME = [
    "kotlin-stdlib-2.4.10.jar", "kotlin-reflect-2.4.10.jar",
    "kotlinx-coroutines-core-jvm-1.10.2.jar",
    "kotlinx-serialization-core-jvm-1.7.1.jar", "kotlinx-serialization-json-jvm-1.7.1.jar",
    "guava-33.5.0-jre.jar", "failureaccess-1.0.3.jar",
    "smali-d92701d947.jar", "smali-dexlib2-d92701d947.jar", "smali-util-d92701d947.jar",
    "morphe-desktop-1.18.1-all.jar", "gson-2.14.0.jar", "annotations-13.0.jar",
]
TEST = ["kotlin-test-2.4.10.jar", "kotlin-test-junit5-2.4.10.jar",
        "junit-platform-console-standalone-1.13.4.jar"]
BASE_MPP = "patches-1.5.0-beta.2.mpp"


def digest(path: Path) -> str:
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def save_json(path: Path, value) -> None:
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def capture(command: list[str], cwd: Path | None = None) -> str:
    return subprocess.check_output(command, cwd=cwd, text=True, stderr=subprocess.STDOUT).strip()


def checked_download(spec: dict, cache: Path) -> dict:
    target = cache / spec["file"]
    if target.exists() and digest(target) == spec["sha256"]:
        return {**spec, "size_bytes": target.stat().st_size}
    # Only public HTTPS URLs in the reviewed lock file are used. Standard system
    # proxy/certificate handling is retained; no GitHub credentials are consulted.
    if not spec["url"].startswith("https://"):
        raise ValueError("Pinned dependencies must use HTTPS")
    temporary = target.with_suffix(target.suffix + ".part")
    try:
        with urllib.request.urlopen(spec["url"], timeout=60) as response, temporary.open("wb") as output:
            shutil.copyfileobj(response, output, length=1024 * 1024)
        if digest(temporary) != spec["sha256"]:
            raise ValueError(f"SHA-256 mismatch: {spec['file']}")
        temporary.replace(target)
    finally:
        temporary.unlink(missing_ok=True)
    return {**spec, "size_bytes": target.stat().st_size}


def run(command: list[str], cwd: Path, log: Path, commands: list) -> None:
    commands.append({"command": command, "cwd": str(cwd), "log": log.name})
    with log.open("w", encoding="utf-8") as output:
        completed = subprocess.run(command, cwd=cwd, stdout=output, stderr=subprocess.STDOUT)
    if completed.returncode:
        tail = "\n".join(log.read_text(encoding="utf-8", errors="replace").splitlines()[-35:])
        raise RuntimeError(f"Command failed ({completed.returncode}); see {log}\n{tail}")


def compiler_args(path: Path, values: list[str]) -> None:
    # Kotlin's argfile supports double-quoted arguments. No shell is involved.
    path.write_text("\n".join('"' + x.replace("\\", "\\\\").replace('"', '\\"') + '"'
                             for x in values) + "\n", encoding="utf-8")


def git_snapshot(repo: Path, revision: str, run_dir: Path) -> tuple[Path, str, int]:
    actual = capture(["git", "rev-parse", "--verify", revision + "^{commit}"], repo)
    if actual != revision:
        raise ValueError("Use a complete immutable Git commit SHA")
    archive_path = run_dir / "source.tar"
    subprocess.run(["git", "archive", "--format=tar", "--output=" + str(archive_path), revision],
                   cwd=repo, check=True)
    source = run_dir / "source"
    source.mkdir()
    with tarfile.open(archive_path) as archive:
        if any(member.issym() or member.islnk() for member in archive.getmembers()):
            raise ValueError("Source archive contains links; this fallback requires ordinary files")
        archive.extractall(source, filter="data")
    archive_path.unlink()
    tree = capture(["git", "rev-parse", revision + "^{tree}"], repo)
    timestamp = int(capture(["git", "show", "-s", "--format=%ct", revision], repo))
    return source, tree, timestamp


def validate_sources(source: Path, lock: dict) -> str:
    settings = (source / "settings.gradle.kts").read_text()
    versions = (source / "gradle/libs.versions.toml").read_text()
    if 'id("app.morphe.patches") version "1.3.4"' not in settings:
        raise ValueError("Gradle plugin version changed; review the local build lock")
    if 'morphe-patcher = "1.15.1"' not in versions or 'smali = "d92701d947"' not in versions:
        raise ValueError("Patcher/Smali version changed; review the local build lock")
    if 'gson = "2.14.0"' not in versions:
        raise ValueError("Gson version changed; review the local build lock")
    properties = (source / "gradle.properties").read_text()
    match = re.search(r"(?m)^version\s*=\s*([^\s]+)\s*$", properties)
    if not match or not re.fullmatch(r"[A-Za-z0-9._-]+", match[1]):
        raise ValueError("Missing or unsupported project version")
    actual_files = {p.relative_to(source).as_posix() for p in (source / "extensions").rglob("*") if p.is_file()}
    if actual_files != set(lock["extension_source_blobs"]):
        raise ValueError("Extension source file set changed; refusing to reuse old MPE files")
    for name, expected in lock["extension_source_blobs"].items():
        content = (source / name).read_bytes()
        blob = hashlib.sha1(b"blob " + str(len(content)).encode() + b"\0" + content).hexdigest()
        if blob != expected:
            raise ValueError(f"Extension source changed: {name}; rebuild it through the normal toolchain")
    return match[1]


def jar_manifest(attributes: dict[str, str]) -> bytes:
    lines = []
    for key, value in attributes.items():
        current = key + ": "
        for char in value:
            if len((current + char).encode("utf-8")) > 70:
                lines.append(current)
                current = " "
            current += char
        lines.append(current)
    return ("\r\n".join(lines) + "\r\n\r\n").encode("utf-8")


def create_zip(path: Path, entries: dict[str, bytes]) -> None:
    with zipfile.ZipFile(path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for name in sorted(entries):
            info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o100644 << 16
            archive.writestr(info, entries[name])


def build(args, lock: dict, run_dir: Path) -> None:
    commands = []
    cache = args.cache_dir or args.work_dir / "deps"
    cache.mkdir(parents=True, exist_ok=True)
    source, tree, timestamp = git_snapshot(args.repo, args.revision, run_dir)
    version = validate_sources(source, lock)
    save_json(run_dir / "source-files.json", {
        p.relative_to(source).as_posix(): digest(p) for p in sorted(source.rglob("*")) if p.is_file()
    })
    print(f"Source: {args.revision}; version: {version}", flush=True)
    with ThreadPoolExecutor(max_workers=4) as executor:
        downloads = list(executor.map(lambda spec: checked_download(spec, cache), lock["dependencies"]))
    save_json(run_dir / "dependency-provenance.json", downloads)

    android_jar = cache / "android-36.jar"
    if not android_jar.exists() or digest(android_jar) != lock["android_library_sha256"]:
        with zipfile.ZipFile(cache / "platform-36_r02.zip") as android_archive:
            names = [name for name in android_archive.namelist() if name.endswith("/android.jar")]
            if len(names) != 1:
                raise ValueError("Ambiguous Android platform library")
            android_jar.write_bytes(android_archive.read(names[0]))
    if digest(android_jar) != lock["android_library_sha256"]:
        raise ValueError("Android library SHA-256 mismatch")

    classes = run_dir / "classes"
    main_out, java_out, tests_out = (classes / name for name in ("main", "test-java", "test-kotlin"))
    for path in (main_out, java_out, tests_out):
        path.mkdir(parents=True)
    compiler_cp = os.pathsep.join(str(cache / name) for name in COMPILER)
    runtime_files = [cache / name for name in RUNTIME]
    runtime_cp = os.pathsep.join(map(str, runtime_files))
    compiler = ["java", "-Xmx3g", "-cp", compiler_cp, "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler"]
    main_sources = sorted(str(p.relative_to(source)) for p in (source / "patches/src/main/kotlin").rglob("*.kt"))
    argfile = run_dir / "main.args"
    compiler_args(argfile, ["-jvm-target", "11", "-no-stdlib", "-no-reflect", "-module-name",
                           "app.template:patches", "-classpath", runtime_cp, "-d", str(main_out), *main_sources])
    run(compiler + ["@" + str(argfile)], source, run_dir / "main-compile.log", commands)
    print(f"Compiled {len(main_sources)} Kotlin source files", flush=True)

    test_cp = os.pathsep.join([str(main_out), str(java_out), runtime_cp, *(str(cache / name) for name in TEST)])
    java_sources = sorted(str(p.relative_to(source)) for p in (source / "patches/src/test/java").rglob("*.java"))
    java_sources += sorted(str(p.relative_to(source)) for p in (source / "extensions/privacy/src/main/java").rglob("*.java"))
    run(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main", "-source", "11", "-target", "11",
         "-classpath", test_cp, "-d", str(java_out), *java_sources], source, run_dir / "test-java-compile.log", commands)
    test_sources = sorted(str(p.relative_to(source)) for p in (source / "patches/src/test/kotlin").rglob("*.kt"))
    argfile = run_dir / "test.args"
    compiler_args(argfile, ["-jvm-target", "11", "-no-stdlib", "-no-reflect", "-module-name",
                           "app.template_patches_test", "-Xfriend-paths=" + str(main_out),
                           "-classpath", test_cp, "-d", str(tests_out), *test_sources])
    run(compiler + ["@" + str(argfile)], source, run_dir / "test-kotlin-compile.log", commands)
    junit_dir = run_dir / "junit-results"
    junit_cp = os.pathsep.join([str(tests_out), test_cp, str(source / "patches/src/main/resources")])
    run(["java", "-Xmx2g", "-cp", junit_cp, "org.junit.platform.console.ConsoleLauncher", "execute",
         "--scan-classpath=" + os.pathsep.join([str(tests_out), str(java_out)]), "--include-engine=junit-jupiter",
         "--reports-dir=" + str(junit_dir), "--fail-if-no-tests", "--disable-ansi-colors", "--details=tree"],
        source, run_dir / "junit.log", commands)
    suite = ET.parse(junit_dir / "TEST-junit-jupiter.xml").getroot()
    test_summary = {name: int(suite.get(name, "0")) for name in ("tests", "failures", "errors", "skipped")}
    if test_summary["tests"] == 0 or test_summary["failures"] or test_summary["errors"]:
        raise ValueError("JUnit report did not confirm a passing suite")
    run([sys.executable, "-m", "unittest", "discover", "-s", "scripts", "-p", "test_*.py", "-v"],
        source, run_dir / "python-tests.log", commands)
    print(f"JVM tests passed: {test_summary['tests']}; Python regression suite passed", flush=True)

    entries = {}
    for path in sorted(main_out.rglob("*")):
        if not path.is_file():
            continue
        content = path.read_bytes()
        if path.suffix == ".class" and (content[:4] != b"\xca\xfe\xba\xbe" or struct.unpack(">H", content[6:8])[0] != 55):
            raise ValueError(f"Unexpected JVM target: {path.name}")
        entries[path.relative_to(main_out).as_posix()] = content
    for path in sorted((source / "patches/src/main/resources").rglob("*")):
        if path.is_file():
            name = path.relative_to(source / "patches/src/main/resources").as_posix()
            if name in entries:
                raise ValueError(f"Resource collides with compiled output: {name}")
            entries[name] = path.read_bytes()
    with zipfile.ZipFile(cache / BASE_MPP) as previous:
        for name, expected in lock["extension_binary_sha256"].items():
            content = previous.read(name)
            if hashlib.sha256(content).hexdigest() != expected:
                raise ValueError(f"Extension binary mismatch: {name}")
            entries[name] = content
    entries["META-INF/MANIFEST.MF"] = jar_manifest({
        "Manifest-Version": "1.0", "Name": "RU Apps Patches",
        "Description": "Экспериментальные beta-патчи; стабильность приложений не подтверждена",
        "Version": version, "Timestamp": str(timestamp * 1000),
        "Source": "https://github.com/Basil-AS/ru-apps-patches", "Author": "Basil-AS", "Contact": "na",
        "Website": "https://github.com/Basil-AS/ru-apps-patches", "License": "GPLv3", "Patcher-Version": "1.15.1",
        "Build-Method": "standalone-public-toolchain", "Source-Revision": args.revision,
    })
    program_jar = run_dir / "patch-classes.jar"
    create_zip(program_jar, entries)
    dex_zip = run_dir / "classes.zip"
    d8_command = ["java", "-Xmx3g", "-cp", str(cache / "builder-9.1.0.jar"), "com.android.tools.r8.D8",
                  "--release", "--min-api", "26", "--thread-count", "2", "--lib", str(android_jar), "--output", str(dex_zip)]
    for path in runtime_files:
        d8_command += ["--classpath", str(path)]
    d8_command.append(str(program_jar))
    run(d8_command, source, run_dir / "d8.log", commands)
    with zipfile.ZipFile(dex_zip) as dex_archive:
        dex_names = dex_archive.namelist()
        if not dex_names or any(not re.fullmatch(r"classes(?:[2-9]|[1-9][0-9]+)?\.dex", name) for name in dex_names):
            raise ValueError("D8 produced unexpected output entries")
        for name in dex_names:
            content = dex_archive.read(name)
            if not content.startswith(b"dex\n"):
                raise ValueError("D8 output lacks a DEX header")
            entries[name] = content
    bundle = source / f"patches/build/libs/patches-{version}.mpp"
    bundle.parent.mkdir(parents=True)
    create_zip(bundle, entries)
    generator_cp = os.pathsep.join([str(main_out), runtime_cp])
    run(["java", "-Xmx2g", "-Dpatches.version=" + version, "-cp", generator_cp, "util.PatchListGeneratorKt"],
        source / "patches", run_dir / "catalogue.log", commands)
    catalogue_file = source / "patches-list.json"
    catalogue = json.loads(catalogue_file.read_text())
    if catalogue.get("version") != version or not catalogue.get("patches"):
        raise ValueError("Catalogue did not load the current bundle")

    output = run_dir / "output"
    output.mkdir()
    delivered_bundle = output / bundle.name
    shutil.copy2(bundle, delivered_bundle)
    shutil.copy2(catalogue_file, output / "patches-list.json")
    for name in ("junit.log", "python-tests.log"):
        shutil.copy2(run_dir / name, output / name)
    shutil.copytree(junit_dir, output / "junit-results")
    save_json(run_dir / "commands.json", commands)
    provenance = {
        "schema_version": 1, "build_method": "standalone-public-toolchain", "ci_build": False,
        "source_commit": args.revision, "source_tree": tree, "version": version,
        "source_manifest_sha256": digest(run_dir / "source-files.json"),
        "builder_script_sha256": digest(Path(__file__)), "lock_sha256": digest(args.lock),
        "toolchain": {key: lock[key] for key in ("kotlin_version", "jvm_target", "patcher_version", "patcher_binary_source",
                                                 "patcher_version_source", "smali_version", "junit_version", "d8_version",
                                                 "d8_source", "android_library_sha256")},
        "java_runtime": capture(["java", "-version"]),
        "python_runtime": platform.python_version(), "python_implementation": platform.python_implementation(),
        "zlib_runtime": zlib.ZLIB_RUNTIME_VERSION, "zlib_compile_version": zlib.ZLIB_VERSION,
        "dependencies": downloads,
        "extension_source_tree": lock["extension_source_tree"],
        "extension_source_blobs": lock["extension_source_blobs"],
        "extension_binary_sha256": lock["extension_binary_sha256"],
        "tests": test_summary, "python_regressions_passed": True,
        "jvm_class_count": sum(name.endswith(".class") for name in entries),
        "dex_files": dex_names, "exported_patch_count": len(catalogue["patches"]),
        "bundle_sha256": digest(delivered_bundle), "catalogue_sha256": digest(output / "patches-list.json"),
        "runtime_app_validation": False,
    }
    save_json(output / "build-provenance.json", provenance)
    (args.work_dir / "latest-output.txt").write_text(str(output) + "\n")
    print(json.dumps({"output": str(output), "bundle_sha256": provenance["bundle_sha256"],
                      "tests": test_summary, "patches": provenance["exported_patch_count"]}, indent=2), flush=True)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path.cwd())
    parser.add_argument("--revision", required=True, help="Full 40-character committed source SHA")
    parser.add_argument("--work-dir", required=True, type=Path)
    parser.add_argument("--cache-dir", type=Path)
    parser.add_argument("--lock", type=Path, default=Path(__file__).with_name("local_build.lock.json"))
    args = parser.parse_args()
    if not re.fullmatch(r"[0-9a-f]{40}", args.revision):
        parser.error("--revision must be a full lowercase commit SHA")
    args.repo, args.work_dir, args.lock = args.repo.resolve(), args.work_dir.resolve(), args.lock.resolve()
    if args.cache_dir:
        args.cache_dir = args.cache_dir.resolve()
    args.work_dir.mkdir(parents=True, exist_ok=True)
    run_dir = Path(tempfile.mkdtemp(prefix=args.revision[:12] + "-", dir=args.work_dir))
    lock = json.loads(args.lock.read_text())
    try:
        build(args, lock, run_dir)
    except Exception as error:
        save_json(run_dir / "failure.json", {"error": str(error), "source_commit": args.revision, "ci_build": False})
        print(f"Local candidate build stopped: {error}", file=sys.stderr)
        print(f"Diagnostics: {run_dir}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
