"""Fast, real-DEX compatibility gate for pushes and pull requests, without APK rebuilding."""
import json
import os
from pathlib import Path
import subprocess

from build import ROOT, DESKTOP_HASH, fetch_fixture, run
from release_config import BUNDLE_SERIES


def main():
    work = ROOT / "build/runtime-regression"
    work.mkdir(parents=True, exist_ok=True)
    desktop = ROOT / "tools/morphe-desktop.jar"
    fetch_fixture({
        "version": "Morphe Desktop 1.18.0",
        "url": "https://github.com/MorpheApp/morphe-desktop/releases/download/v1.18.0/morphe-desktop-1.18.0-all.jar",
        "sha256": DESKTOP_HASH,
    }, desktop)
    fixtures = json.loads((ROOT / "ci/compatibility_fixtures.json").read_text())
    version = f"{BUNDLE_SERIES}.0"
    gradle = [str(ROOT / "gradlew.bat")] if os.name == "nt" else ["bash", str(ROOT / "gradlew")]
    run(*gradle, "themesJar", "--no-daemon", "--console=plain",
        f"-PwazeVersion={fixtures[-1]['version']}", f"-PbundleVersion={version}")
    jar = ROOT / f"build/libs/waze-theme-selector-{version}.jar"
    java_bin = Path(os.environ["JAVA_HOME"]) / "bin"
    suffix = ".exe" if os.name == "nt" else ""
    dependencies = os.pathsep.join(map(str, [desktop, jar]))
    run(java_bin / f"javac{suffix}", "-cp", dependencies, "-d", work,
        ROOT / "ci/java/ValidateRuntimeBindings.java")
    classpath = os.pathsep.join([str(work), dependencies])
    results = []
    for fixture in fixtures:
        source = ROOT / f"downloads/waze-{fixture['version']}-original-arm64{fixture.get('extension', '.apkm')}"
        fetch_fixture(fixture, source)
        result = subprocess.run([str(java_bin / f"java{suffix}"), "-Xmx3g", "-cp", classpath,
                                 "ValidateRuntimeBindings", str(source)],
                                text=True, encoding="utf-8", stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        log = work / f"{fixture['version']}.log"
        log.write_text(result.stdout, encoding="utf-8")
        results.append({"version": fixture["version"], "sha256": fixture["sha256"],
                        "passed": result.returncode == 0, "log": log.name})
        print(f"{'PASS' if result.returncode == 0 else 'FAIL'} runtime regression: {fixture['version']}", flush=True)
        if result.returncode:
            print(result.stdout, flush=True)
    (work / "matrix.json").write_text(json.dumps(results, indent=2) + "\n")
    failures = [result["version"] for result in results if not result["passed"]]
    if failures:
        raise RuntimeError("Runtime binding regressions: " + ", ".join(failures))


if __name__ == "__main__":
    main()
