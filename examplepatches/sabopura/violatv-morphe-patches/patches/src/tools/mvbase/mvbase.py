"""Multiview stage 1 (M3): a device check of the base (the product's Multiview), never shipped.

Builds the newest patches file plus the tools-only patch "ViolaTV gates: multiview base probe"
(patches/src/tools/.../MultiviewBaseProbe.kt and the Java beside this file), and patches Twitch with it. The probe
calls the product's public Multiview when the PC broadcasts (action io.github.sabopura.violatv.MVBASE, extra cmd:
open ch=<login> [x y w h], sound v=1|0, close, pip), and logs under the tag ViolaTVMV3.

usage: python -I patches/src/tools/mvbase/mvbase.py <twitch.apkm> <out-dir> [extra patch.py arguments]
       (build the patches first: gradlew :patches:buildAndroid :patches:toolsClasses)
"""
import os
import pathlib
import subprocess
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[4]
sys.path.insert(0, str(ROOT / "gates"))
import patch  # noqa: E402

TOOL_CLASSES = ROOT / "patches" / "build" / "classes" / "kotlin" / "tools"
EXTENSION_CLASSES = ROOT / "extensions" / "extension" / "build" / "intermediates" / "javac" / "debug" / "compileDebugJavaWithJavac" / "classes"
SOURCES = pathlib.Path(__file__).resolve().parent / "java"
SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ANDROID_JAR = SDK / "platforms" / "android-36" / "android.jar"
D8 = SDK / "build-tools" / "36.1.0" / ("d8.bat" if os.name == "nt" else "d8")
JAVA_BIN = pathlib.Path(os.environ.get("JAVA_HOME", r"C:\Program Files\Android\Android Studio\jbr")) / "bin"
PROBE = "ViolaTV gates: multiview base probe"


def run(*command):
    done = subprocess.run([str(c) for c in command], capture_output=True, text=True)
    if done.returncode != 0:
        sys.exit(f"{command[0]} failed:\n{done.stdout}\n{done.stderr}")


def probe_dex(out):
    """The probe's Java as a dex, compiled against the extension's classes, which stay out of the dex."""
    classes, dex = out / "classes", out / "dex"
    for folder in (classes, dex):
        folder.mkdir(parents=True, exist_ok=True)
    common = ["-source", "8", "-target", "8", "-bootclasspath", ANDROID_JAR, "-nowarn", "-Xlint:-options"]
    run(JAVA_BIN / "javac", *common, "-cp", EXTENSION_CLASSES, "-d", classes, *SOURCES.rglob("*.java"))
    run(JAVA_BIN / "jar", "cf", out / "extension.jar", "-C", EXTENSION_CLASSES, ".")
    run(D8, "--min-api", "27", "--lib", ANDROID_JAR, "--classpath", out / "extension.jar", "--output", dex, *classes.rglob("*.class"))
    return dex / "classes.dex"


def probe_mpp(out):
    source, target = patch.newest_mpp(), out / "mvbase.mpp"
    dex = probe_dex(out / "mvbase-build")
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as dst:
        for item in src.infolist():
            dst.writestr(item, src.read(item.filename))
        found = list(TOOL_CLASSES.rglob("MultiviewBaseProbe*.class"))
        if not found:
            sys.exit("build the tools first: gradlew :patches:toolsClasses")
        for f in found:
            dst.write(f, f.relative_to(TOOL_CLASSES).as_posix())
        dst.write(dex, "extensions/mvbase.mpe")
    return target


def main(argv):
    if len(argv) < 3:
        sys.exit(__doc__)
    apkm, out = argv[1], pathlib.Path(argv[2])
    out.mkdir(parents=True, exist_ok=True)
    os.environ["VIOLATV_MPP"] = str(probe_mpp(out))
    return patch.main(["patch.py", apkm, str(out / "probe"), "-e", PROBE, *argv[3:]])


if __name__ == "__main__":
    sys.exit(main(sys.argv))
