"""Exercise extension classes installed inside the verified, patched fixture.

Only fixed outcomes are emitted. No APK, UI hierarchy, logcat, host bytecode,
credentials or arbitrary instrumentation output leaves the protected runner.
"""
import json
import os
from pathlib import Path
import re
import sys
import zipfile

import health
from features import command
from report import validate as validate_smoke

PROBE = Path(__file__).resolve().parent / "fixture-probe"
PACKAGE = "com.rov3r.fixtureprobe"
COMPONENT = PACKAGE + "/com.rov3r.patchhealth.video.consumption.FixtureProbe"
SYNTHETIC = "com.rov3r.patchhealth"
FULL = tuple(sorted(health.FEATURE_KEYS)) + ("host_layouts",)
SUBSET = ("selection_isolation",)
CHECKS = FULL + SUBSET
STATUSES = {"passed", "failed", "blocked"}
PASSWORD = "fixture-probe"  # disposable key generated locally on the runner


def build_probe(work, target, key, password=PASSWORD):
    if target not in {health.PACKAGE, SYNTHETIC}:
        raise health.Blocked("Invalid instrumentation target.")
    work.mkdir(parents=True, exist_ok=False)
    sdk = Path(os.environ["ANDROID_HOME"])
    tools = sdk / "build-tools/36.0.0"
    android = sdk / "platforms/android-36/android.jar"
    classes, dex = work / "classes", work / "dex"
    classes.mkdir()
    dex.mkdir()
    command("compile fixture instrumentation", ["javac", "--release", "8", "-classpath", android,
            "-d", classes, PROBE / "FixtureProbe.java"])
    jar = work / "classes.jar"
    with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as archive:
        for path in classes.rglob("*.class"):
            archive.write(path, path.relative_to(classes).as_posix())
    command("compile fixture instrumentation DEX", [tools / "d8", "--lib", android,
            "--min-api", "23", "--output", dex, jar])
    manifest = work / "AndroidManifest.xml"
    # Target is one of two fixed package names. No target source or resources are bundled.
    manifest.write_text(f'''<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="{PACKAGE}">
    <uses-sdk android:minSdkVersion="23" android:targetSdkVersion="35"/>
    <application android:label="Fixture feature probe"/>
    <instrumentation android:name="com.rov3r.patchhealth.video.consumption.FixtureProbe"
        android:targetPackage="{target}"/>
</manifest>
''', encoding="utf-8")
    unsigned = work / "unsigned.apk"
    aligned = work / "aligned.apk"
    signed = work / "probe.apk"
    command("link fixture instrumentation", [tools / "aapt2", "link", "-I", android,
            "--manifest", manifest, "-o", unsigned])
    with zipfile.ZipFile(unsigned, "a") as archive:
        for path in sorted(dex.glob("classes*.dex")):
            archive.write(path, path.name)
    command("align fixture instrumentation", [tools / "zipalign", "-f", "4", unsigned, aligned])
    sign(aligned, signed, key, password)
    return signed


def new_key(work):
    key = work / "fixture-test.jks"
    command("generate disposable fixture test key", ["keytool", "-genkeypair", "-keystore", key,
            "-storepass", PASSWORD, "-keypass", PASSWORD, "-alias", "probe",
            "-keyalg", "RSA", "-keysize", "2048", "-validity", "1",
            "-dname", "CN=Disposable Fixture Probe"])
    return key


def sign(source, output, key, password=PASSWORD):
    command("sign fixture test copy", ["apksigner", "sign", "--ks", key,
            "--ks-key-alias", "probe", "--ks-pass", "pass:" + password,
            "--key-pass", "pass:" + password, "--out", output, source])
    command("verify fixture test copy", ["apksigner", "verify", output])


def parse(output, expected):
    if re.findall(r"^INSTRUMENTATION_CODE: (-?\d+)\s*$", output, re.M) != ["-1"]:
        raise health.Blocked("Incomplete fixture instrumentation.")
    records = {}
    for key, value in re.findall(r"^INSTRUMENTATION_RESULT: ([a-z_]+)=([a-z]+)\s*$", output, re.M):
        if key not in expected or value not in STATUSES or key in records:
            raise health.Blocked("Invalid fixture instrumentation.")
        records[key] = value
    if set(records) != set(expected):
        raise health.Blocked("Incomplete fixture instrumentation.")
    return records


def blocked(expected):
    return dict.fromkeys(expected, "blocked")


def instrument(target, subset, synthetic):
    expected = SUBSET if subset else FULL
    code, output = health.run(["adb", "shell", "pm", "clear", target], 45)
    if code or output.strip() != "Success":
        raise health.Blocked("Could not reset fixture test app.")
    args = ["adb", "shell", "am", "instrument", "-w", "-r"]
    if subset:
        args += ["-e", "subset", "true"]
    if synthetic:
        args += ["-e", "synthetic", "true"]
    code, output = health.run([*args, COMPONENT], 180)
    if code:
        raise health.Blocked("Fixture instrumentation unavailable.")
    return parse(output, expected)


def run_attempts(apk, probe, target, subset=False, synthetic=False):
    expected = SUBSET if subset else FULL
    try:
        health.run(["adb", "uninstall", PACKAGE], 45)
        health.run(["adb", "uninstall", target], 45)
        for path in (apk, probe):
            code, output = health.run(["adb", "install", str(path)], 120)
            if code or "Success" not in output:
                raise health.Blocked("Fixture instrumentation install unavailable.")
        first = instrument(target, subset, synthetic)
        second = instrument(target, subset, synthetic)
        return {key: first[key] if first[key] == second[key] else "blocked" for key in expected}
    except (health.Blocked, OSError, ValueError):
        return blocked(expected)
    finally:
        health.run(["adb", "uninstall", PACKAGE], 45)
        health.run(["adb", "uninstall", target], 45)


def test_copy(source, directory, version, probe, key, subset=False):
    expected = SUBSET if subset else FULL
    destination = directory / ("copy-instrumented.apk" if subset else "full-instrumented.apk")
    try:
        sign(source, destination, key)
        health.apk_identity(destination, version)
        return run_attempts(destination, probe, health.PACKAGE, subset=subset)
    except (health.Blocked, OSError, ValueError):
        return blocked(expected)
    finally:
        destination.unlink(missing_ok=True)


def check_subset(work, directory, record, bundle, probe, key):
    # Independently repatch the original pinned fixture; do not disable features
    # through preferences on an all-selected APK and call that a selection test.
    selection = ("Copy media link",)
    expected = frozenset({"copy_link_button"})
    try:
        first, output = health.patch_once(work, record, bundle, "copy-1", selection, expected)
        if first == "patch":
            second, _ = health.patch_once(work, record, bundle, "copy-2", selection, expected)
            return {"selection_isolation": "failed" if second == first else "blocked"}
        if first != "pass":
            return blocked(SUBSET)
        return test_copy(output, directory, record["version"], probe, key, subset=True)
    except (health.Blocked, OSError, ValueError):
        return blocked(SUBSET)
    finally:
        for index in ("copy-1", "copy-2"):
            (work / f"patched-{record['version']}-{index}.apk").unlink(missing_ok=True)


def check(work):
    smoke = validate_smoke((work / "smoke-results.json").read_text())
    records = json.loads((work / "fixtures.json").read_text())
    bundle_paths = list((health.ROOT / "patches/build/libs").glob("*.mpp"))
    directory = work / "fixture-instrumentation"
    directory.mkdir(mode=0o700)
    key, probe = None, None
    if os.environ.get("EMULATOR_READY") == "true" and len(bundle_paths) == 1:
        try:
            key = new_key(directory)
            probe = build_probe(directory / "probe", health.PACKAGE, key)
        except (health.Blocked, OSError, ValueError, KeyError):
            print("Fixture instrumentation setup blocked.")
    results = []
    for entry in smoke:
        version = entry["version"]
        outcomes = blocked(CHECKS)
        record = next((item for item in records if item["version"] == version), None)
        if probe is not None and entry["status"] == "smoke-passed" and record is not None:
            try:
                source = health.fixture_path(work, record)
                if health.sha256(source) != record["digest"]:
                    raise health.Blocked("Fixture integrity changed.")
                outcomes.update(test_copy(work / f"patched-{version}-1.apk",
                                          directory, version, probe, key))
                outcomes.update(check_subset(work, directory, record, bundle_paths[0], probe, key))
            except (health.Blocked, OSError, ValueError, KeyError):
                pass
        for feature in CHECKS:
            status = outcomes[feature]
            results.append({"version": version, "supported": entry["supported"],
                            "feature": feature, "status": status})
            print(f"VSCO {version} fixture feature {feature}: {status}")
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        output.write("results=" + json.dumps(results, separators=(",", ":")) + "\n")
    return 0 if all(item["status"] == "passed" for item in results) else 1


def self_test(work):
    # Existing public synthetic test APKs are the targets; the instrumentation
    # APK is a separate, same-signer package (just as with a real fixture).
    result = {}
    for name, subset in (("full", False), ("selection", True)):
        target_dir = work / "feature-probe" / name
        probe_dir = work / f"fixture-selftest-{name}"
        apk, key = target_dir / "probe.apk", target_dir / "probe.jks"
        probe = build_probe(probe_dir, SYNTHETIC, key, "android")
        result.update(run_attempts(apk, probe, SYNTHETIC, subset=subset, synthetic=True))
    for feature in CHECKS:
        print(f"Synthetic target fixture harness {feature}: {result[feature]}")
    return 0 if all(value == "passed" for value in result.values()) else 1


def main():
    work = Path(os.environ["RUNNER_TEMP"]) / "patch-health"
    try:
        if sys.argv[1:] == ["self-test"]:
            return self_test(work)
        return check(work)
    except (health.Blocked, OSError, ValueError, KeyError):
        print("Fixture feature testing blocked.")
        return 1


if __name__ == "__main__":
    sys.exit(main())
