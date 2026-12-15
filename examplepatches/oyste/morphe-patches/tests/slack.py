"""Check both patches on a verified Slack split release, without installing it."""
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

TOOLS = Path(os.environ["ANDROID_HOME"]) / "build-tools/36.0.0"
MORPHE = Path(__file__).resolve().with_name("morphe.sh")
DOWNLOAD = "https://d.apkpure.net/b/XAPK/com.Slack?version=latest"
# Production signer observed on Play builds, pinned from
# https://slack.com/.well-known/assetlinks.json (com.Slack).
SIGNER = "33533619756e8701a82e7887565b152dc348188711ebb5c48d073b2c942f7e41"


def output(*args):
    return subprocess.check_output(args, stderr=subprocess.PIPE, text=True, errors="replace")


def verified_name(apk):
    certs = output(TOOLS / "apksigner", "verify", "--print-certs", apk)
    if re.findall(r"^Signer #\d+ certificate SHA-256 digest: (.+)$", certs, re.M) != [SIGNER]:
        raise ValueError("Unexpected Slack signing certificate")
    return output(TOOLS / "aapt", "dump", "badging", apk).splitlines()[0]


def prepare(archive, target):
    # Ignore mirror metadata. Only pass verified APKs, using names derived from
    # their signed manifests, to Morphe. Never extract paths supplied by the ZIP.
    names = set()
    codes = set()
    version = None
    with ZipFile(archive) as source, ZipFile("slack.apkm", "w") as dest:
        entries = [entry for entry in source.infolist() if entry.filename.endswith(".apk")]
        if len(entries) > 64 or sum(entry.file_size for entry in entries) > 500_000_000:
            raise ValueError("Oversized Slack archive")
        for entry in entries:
            with source.open(entry) as src, open("part.apk", "wb") as part:
                shutil.copyfileobj(src, part)
            manifest = verified_name("part.apk")
            package = re.match(r"package: name='com\.Slack' versionCode='(\d+)' versionName='([^']*)'", manifest)
            if not package:
                raise ValueError("Unexpected package in Slack archive")
            codes.add(package[1])
            split = re.search(r" split='([^']*)'", manifest)
            if split:
                if not re.fullmatch(r"config\.[a-zA-Z0-9_]+", split[1]):
                    raise ValueError("Unexpected split type")
                name = split[1] + ".apk"
            else:
                name = "base.apk"
                version = package[2]
            if name in names:
                raise ValueError("Duplicate APK in Slack archive")
            names.add(name)
            dest.write("part.apk", name)
    if len(codes) != 1 or not {"base.apk", "config.arm64_v8a.apk"} <= names:
        raise ValueError("Missing or inconsistent Slack splits")
    if not re.fullmatch(re.escape(target) + r"\.\d+", version):
        raise ValueError(f"Mirror has Slack {version}, expected release {target}")
    print(f"Verified Slack {version} ({codes.pop()}), {len(names)} signed APKs", flush=True)
    return version


def check_picker():
    # The provider can move. Inspect the emitted instructions independently of
    # its class name. Morphe normally writes the changed class to a small DEX.
    with ZipFile("result.apk") as apk:
        for entry in sorted(apk.infolist(), key=lambda e: e.file_size):
            if not re.fullmatch(r"classes\d*\.dex", entry.filename):
                continue
            data = apk.read(entry)
            if b"ANDROID_UPLOAD_CUSTOM_EMOJI" not in data:
                continue
            Path("check.dex").write_bytes(data)
            code = output(TOOLS / "dexdump", "-d", "check.dex")
            if re.search(
                r"sget-object .*EmojiPickerFeature;\.ANDROID_UPLOAD_CUSTOM_EMOJI:.*\n"
                r".*invoke-.*\.isEnabled:.*\n"
                r".*const/16 (v\d+), #int 1 .*\n"
                r".*return \1\b", code
            ):
                return
    raise ValueError("Native emoji provider did not return true in the patched APK")


def patch(bundle, version):
    log = output("java", "-Xmx4g", "-jar", "morphe.jar", "patch", "--validate",
                 "-p", bundle, "slack.apkm", "-o", "result.apk")
    for name in ("Create custom emoji", "Install alongside Slack"):
        if f"Applied: {name}" not in log:
            raise ValueError(f"Morphe did not apply {name}")
    output(TOOLS / "apksigner", "verify", "result.apk")
    info = output(TOOLS / "aapt", "dump", "badging", "result.apk")
    if not (info.startswith("package: name='com.Slack.patched' ")
            and f"versionName='{version}'" in info.splitlines()[0]
            and "application: label='Slack Emoji'" in info
            and "native-code: 'arm64-v8a'" in info):
        raise ValueError("Unexpected patched package, version, label or native libraries")
    check_picker()
    print(f"Slack {version} passed native emoji and side-by-side checks")


def main(bundle, target, archive=None):
    with TemporaryDirectory() as tmp:
        os.chdir(tmp)
        subprocess.run(["bash", MORPHE], check=True)
        if archive is None:
            archive = "slack.xapk"
            subprocess.run(["curl", "-fLsS", "--retry", "3", "--max-time", "180",
                            "--max-filesize", "350000000", "--proto", "=https",
                            "-o", archive, DOWNLOAD], check=True)
        version = prepare(archive, target)
        if "GITHUB_OUTPUT" in os.environ:
            with open(os.environ["GITHUB_OUTPUT"], "a") as outputs:
                print(f"verified={version}", file=outputs)
        patch(bundle, version)


if __name__ == "__main__":
    main(Path(sys.argv[1]).resolve(strict=True), Path("slack-release.txt").read_text().strip(),
         Path(sys.argv[2]).resolve(strict=True) if len(sys.argv) > 2 else None)
