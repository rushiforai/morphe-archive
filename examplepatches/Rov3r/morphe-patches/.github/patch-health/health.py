"""APK compatibility checks. Never emit APK contents or raw subprocess output."""
import hashlib
import json
import os
from pathlib import Path
import shutil
import stat
import xml.etree.ElementTree as ET
import re
import subprocess
import sys
import time
import zipfile

REPO = "Rov3r/apk-test-fixtures"
TAG = "vsco"
PACKAGE = "com.vsco.cam"
PATCHES = (
    "Download posts",
    "Copy media link",
    "Share media link",
    "Profile photo viewer",
    "Hide Favorite action",
    "Hide Repost action",
    "Hide Message action",
    "Hide profile Follow button",
    "Hide profile Message button",
    "Hide membership badge",
    "Hide suggested users",
    "Hide membership promotions",
    "Hide promotional cards",
    "Force full-resolution photos",
    "Disable video autoplay",
    "Always unmute videos",
    "Block usage analytics",
    "Block marketing attribution",
)
FEATURE_KEYS = frozenset((
    "download_tools",
    "copy_link_button",
    "share_link_button",
    "profile_photo_viewer",
    "hide_action_favorite",
    "hide_action_repost",
    "hide_action_message",
    "hide_profile_follow",
    "hide_profile_message",
    "hide_member_badge",
    "hide_suggested_users",
    "hide_membership_promotions",
    "hide_promotional_cards",
    "force_full_resolution",
    "disable_video_autoplay",
    "always_unmute_video",
    "block_usage_analytics",
    "block_marketing_attribution",
))
CLI_REPO = "MorpheApp/morphe-desktop"
CLI_TAG = "v2.9.0"
CLI_ASSET = "morphe-desktop-2.9.0-all.jar"
CLI_COMMIT = "5a8a8488045758381a1278afdb2cdc5e8c1a1eeb"
FILENAME = re.compile(r"vsco-([0-9]{1,9}(?:\.[0-9]{1,9}){0,3})\.(apk|apks)")
HEX = re.compile(r"[0-9a-f]{64}")
ROOT = Path(__file__).resolve().parents[2]
CONSTANTS = ROOT / "patches/src/main/kotlin/com/rov3r/patches/vsco/Constants.kt"


class Blocked(Exception):
    """Known setup or infrastructure problem; not a patch bug."""


def run(args, timeout=120, cwd=None):
    try:
        result = subprocess.run(args, cwd=cwd, stdout=subprocess.PIPE,
                                stderr=subprocess.STDOUT, text=True,
                                errors="replace", timeout=timeout, check=False)
        return result.returncode, result.stdout
    except (OSError, subprocess.TimeoutExpired):
        return 125, ""


def require(args, timeout=120, cwd=None):
    code, output = run(args, timeout, cwd)
    if code:
        raise Blocked("Command failed; inspect the setup locally.")
    return output


def sha256(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def pin(value, label):
    value = value.replace(":", "").lower().strip()
    if not HEX.fullmatch(value):
        raise Blocked(f"Configure {label} with a verified SHA-256 value.")
    return value


def versions():
    found = re.findall(r'AppTarget\(\s*version\s*=\s*"([0-9.]+)"', CONSTANTS.read_text())
    if not found or any(not FILENAME.fullmatch(f"vsco-{v}.apk") for v in found):
        raise Blocked("Could not read the declared target versions.")
    return set(found)


def select_assets(assets, supported):
    matched = {}
    for asset in assets:
        name = asset.get("name", "")
        match = FILENAME.fullmatch(name)
        if match and asset.get("state") == "uploaded":
            version = match[1]
            previous = matched.get(version)
            if previous and previous["name"] == name:
                raise Blocked("Duplicate version in fixture release.")
            # Prefer the untouched archive over a previously uploaded merged APK.
            if not previous or match[2] == "apks":
                matched[version] = asset
    if not matched:
        raise Blocked("No numbered VSCO APK fixtures are available.")
    latest = max(matched, key=lambda v: tuple(map(int, v.split("."))))
    # Test every declared version plus the newest uploaded candidate.
    return [(v, matched[v]) for v in sorted(supported | {latest},
            key=lambda v: tuple(map(int, v.split(".")))) if v in matched]


def download_asset(repo, asset, file, expected=None):
    asset_id = asset.get("id")
    digest = asset.get("digest", "")
    size = asset.get("size")
    if (type(asset_id) is not int or type(size) is not int or
            not 0 < size <= 1024**3 or not isinstance(digest, str) or
            not digest.startswith("sha256:") or not HEX.fullmatch(digest[7:])):
        raise Blocked("Asset metadata lacks a valid size or SHA-256 digest.")
    if expected is not None and digest[7:] != expected:
        raise Blocked("Morphe CLI digest differs from the reviewed pin.")
    # gh follows GitHub's release asset redirects; credentials are not logged.
    with file.open("xb") as stream:
        try:
            result = subprocess.run(["gh", "api", "-H",
                                     "Accept: application/octet-stream",
                                     f"repos/{repo}/releases/assets/{asset_id}"],
                                    stdout=stream, stderr=subprocess.DEVNULL,
                                    timeout=300, check=False)
        except (OSError, subprocess.TimeoutExpired):
            raise Blocked("Asset download did not complete.") from None
    if result.returncode or file.stat().st_size != size or sha256(file) != digest[7:]:
        file.unlink(missing_ok=True)
        raise Blocked("Asset download failed integrity verification.")
    return digest[7:]


def get_cli(work):
    expected = pin(os.environ.get("MORPHE_CLI_SHA256", ""), "MORPHE_CLI_SHA256")
    tag_sha = require(["gh", "api", f"repos/{CLI_REPO}/commits/{CLI_TAG}", "--jq", ".sha"]).strip()
    if tag_sha != CLI_COMMIT:
        raise Blocked("Morphe CLI release tag changed.")
    release = json.loads(require(["gh", "api", f"repos/{CLI_REPO}/releases/tags/{CLI_TAG}"]))
    matches = [a for a in release["assets"] if a["name"] == CLI_ASSET]
    if len(matches) != 1:
        raise Blocked("Pinned CLI asset not found.")
    download_asset(CLI_REPO, matches[0], work / "morphe.jar", expected)


def fetch(work):
    if not os.environ.get("GH_TOKEN"):
        raise Blocked("Configure the read-only APK_FIXTURES_TOKEN environment secret.")
    supported = versions()
    release = json.loads(require(["gh", "api", f"repos/{REPO}/releases/tags/{TAG}"]))
    if release.get("draft") or release.get("tag_name") != TAG:
        raise Blocked("Fixture release must be published at the vsco tag.")
    release_id = release["id"]
    # github API pagination includes all assets, not just the first page.
    assets = json.loads(require(["gh", "api", "--paginate", "--slurp",
                                 f"repos/{REPO}/releases/{release_id}/assets?per_page=100"]))
    selected = select_assets([a for page in assets for a in page], supported)
    records = []
    for version, asset in selected:
        file = work / asset["name"]
        digest = download_asset(REPO, asset, file)
        records.append({"version": version, "digest": digest, "supported": version in supported,
                        "filename": file.name})
    missing = supported - {r["version"] for r in records}
    if missing:
        raise Blocked("A declared supported version has no private fixture.")
    (work / "fixtures.json").write_text(json.dumps(records))


ANDROID = "{http://schemas.android.com/apk/res/android}"
MAX_ARCHIVE_ENTRIES = 512
MAX_EXPANDED_BYTES = 2 * 1024**3


def fixture_path(work, record):
    match = FILENAME.fullmatch(record["filename"])
    if not match or match[1] != record["version"]:
        raise Blocked("Invalid fixture filename.")
    return work / record["filename"]


def verify_signer(path, expected_signer=None, split=False):
    command = ["apksigner", "verify", "--print-certs"]
    if split:
        # Config splits may omit minSdkVersion: verify on the smoke-test API,
        # rather than incorrectly assuming the split supports Android 1.
        command += ["--min-sdk-version", "35", "--max-sdk-version", "35"]
    signing = require(command + [str(path)])
    signers = re.findall(r"^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)$",
                         signing, re.MULTILINE)
    if (not signers or any(not HEX.fullmatch(s.lower()) for s in signers)
            or (expected_signer and {s.lower() for s in signers} != {expected_signer})):
        raise Blocked("APK signer does not match the independently verified certificate.")


def apk_identity(path, version, expected_signer=None):
    badging = require(["aapt", "dump", "badging", str(path)])
    match = re.search(r"^package: name='([^']+)' versionCode='([0-9]+)' versionName='([^']+)'",
                      badging, re.MULTILINE)
    if not match or match[1] != PACKAGE or match[3] != version:
        raise Blocked("APK package/version does not match the fixture.")
    if re.search(r"\bsplit='[^']+'", match.group(0) + badging[match.end():].split("\n")[0]):
        raise Blocked("A split APK requires a complete supported fixture.")
    verify_signer(path, expected_signer)
    return match[2]


def split_identity(path, signer):
    # APK Analyzer reads the manifest of each split, including resource-only
    # splits which need not have a separate versionName.
    analyzer = shutil.which("apkanalyzer")
    if not analyzer:
        analyzer = str(Path(os.environ.get("ANDROID_HOME", "")) /
                       "cmdline-tools/latest/bin/apkanalyzer")
    manifest = require([analyzer, "manifest", "print", str(path)])
    try:
        root = ET.fromstring(manifest)
        code = root.get(ANDROID + "versionCode", "")
        major = root.get(ANDROID + "versionCodeMajor", "0")
        if not re.fullmatch(r"[0-9]+", code) or not re.fullmatch(r"[0-9]+", major):
            raise ValueError("Invalid version code")
        codes = (int(major), int(code))
    except (ET.ParseError, ValueError):
        raise Blocked("Could not verify split APK manifest.") from None
    if root.tag != "manifest" or root.get("package") != PACKAGE:
        raise Blocked("Unexpected package in split APK set.")
    name = root.get("split", "")
    if name and not re.fullmatch(r"[A-Za-z0-9_.]+", name):
        raise Blocked("Invalid split name.")
    verify_signer(path, signer, split=True)
    dependencies = {node.get(ANDROID + "name") for node in root.findall("uses-split")}
    config_for = root.get("configForSplit") or root.get(ANDROID + "configForSplit")
    if config_for:
        dependencies.add(config_for)
    if None in dependencies:
        raise Blocked("Invalid split dependency.")
    return name, codes, root.get(ANDROID + "versionName", ""), dependencies


def extract_splits(source, destination, version, signer):
    """Safely extract only verified APK members; never trust archive paths."""
    destination.mkdir(mode=0o700)
    verified = {}
    try:
        with zipfile.ZipFile(source) as archive:
            entries = archive.infolist()
            if (not entries or len(entries) > MAX_ARCHIVE_ENTRIES or
                    sum(info.file_size for info in entries) > MAX_EXPANDED_BYTES):
                raise Blocked("Split archive exceeds safety limits.")
            names = set()
            apk_count = 0
            for info in entries:
                name = info.filename
                parts = name.rstrip("/").split("/")
                mode = stat.S_IFMT(info.external_attr >> 16)
                if (not name or info.orig_filename != name or "\\" in name or ":" in name or
                        any(part in ("", ".", "..") for part in parts) or
                        name.casefold() in names or info.flag_bits & 1 or
                        mode not in (0, stat.S_IFREG, stat.S_IFDIR)):
                    raise Blocked("Unsafe or duplicate entry in split archive.")
                names.add(name.casefold())
                if mode == stat.S_IFDIR and not info.is_dir():
                    raise Blocked("Invalid split archive directory entry.")
                if info.is_dir() or not name.lower().endswith(".apk"):
                    continue
                if not name.endswith(".apk") or not 0 < info.file_size <= 1024**3:
                    raise Blocked("Invalid APK entry in split archive.")
                # Use generated filenames so even nested names cannot escape.
                path = destination / f"part-{apk_count}.apk"
                apk_count += 1
                with archive.open(info) as stream, path.open("xb") as output:
                    shutil.copyfileobj(stream, output, length=1024 * 1024)
                if path.stat().st_size != info.file_size:
                    raise Blocked("Split member size mismatch.")
                identity = split_identity(path, signer)
                split_name = identity[0]
                if split_name in verified:
                    raise Blocked("Duplicate base APK or split name.")
                verified[split_name] = (path, identity)
        if "" not in verified:
            raise Blocked("Split archive must contain exactly one base APK.")
        base, base_id = verified[""]
        if base_id[2] != version:
            raise Blocked("Base APK version does not match fixture.")
        for _, identity in verified.values():
            _, codes, version_name, dependencies = identity
            if (codes != base_id[1] or (version_name and version_name != version)
                    or not dependencies.issubset(verified)):
                raise Blocked("Split APK version or dependency mismatch.")
        return [base] + [verified[name][0] for name in sorted(verified) if name]
    except (OSError, ValueError, RuntimeError, NotImplementedError, zipfile.BadZipFile):
        raise Blocked("Invalid or unreadable split archive.") from None


def launch(apks):
    """Install and launch an original set or patched APK on the offline emulator."""
    run(["adb", "uninstall", PACKAGE])
    if len(apks) == 1:
        command = ["adb", "install", str(apks[0])]
    else:
        command = ["adb", "install-multiple", *map(str, apks)]
    try:
        code, output = run(command, 120)
        if code or "Success" not in output:
            return "install"
        # Resolve launcher using Android rather than guessing an activity name.
        code, output = run(["adb", "shell", "cmd", "package", "resolve-activity", "--brief",
                            "-a", "android.intent.action.MAIN", "-c",
                            "android.intent.category.LAUNCHER", PACKAGE])
        activity = output.strip().splitlines()[-1] if output.strip() else ""
        if code or not re.fullmatch(r"com\.vsco\.cam/[A-Za-z0-9_.$]+", activity):
            return "launch"
        code, output = run(["adb", "shell", "am", "start", "-W", "-n", activity], 60)
        if code or "Status: ok" not in output:
            return "launch"
        time.sleep(12)
        code, output = run(["adb", "shell", "pidof", PACKAGE])
        if code or not re.fullmatch(r"[0-9]+(?: [0-9]+)*", output.strip()):
            return "launch"
        return "pass"
    finally:
        run(["adb", "uninstall", PACKAGE])


def installed_feature_keys(apk):
    # Read only our fixed resource names from the table; never log host output.
    output = require(["aapt", "dump", "resources", str(apk)], 120)
    return set(re.findall(r"\bbool/rov3r_vsco_feature_([a-z_]+)\b", output))


def patch_once(work, record, bundle, index, patches=PATCHES, expected_keys=FEATURE_KEYS):
    source = fixture_path(work, record)
    output = work / f"patched-{record['version']}-{index}.apk"
    output.unlink(missing_ok=True)
    args = ["java", "-jar", str(work / "morphe.jar"), "patch", "-p", str(bundle),
            "-o", str(output), "--exclusive"]
    for name in patches:
        args.extend(["-e", name])
    if not record["supported"]:
        args.append("--force")
    args.append(str(source))
    code, log = run(args, 600, work)
    if code or not output.is_file():
        # Report only explicit named patch failure, not CLI/setup/timeouts.
        named_failure = any(any(name.lower() in line.lower() for name in patches) and
                            re.search(r"\b(?:failed|failure|error|exception)\b", line, re.I)
                            for line in log.splitlines())
        return ("patch" if code not in (0, 125) and named_failure else "blocked"), None
    try:
        apk_identity(output, record["version"])
        # The extension must actually be present, not merely a signed unchanged APK.
        with zipfile.ZipFile(output) as archive:
            injected = any(b"Lcom/rov3r/extension/vsco/DownloadPostsPatch;" in archive.read(entry)
                           for entry in archive.namelist()
                           if re.fullmatch(r"classes(?:[0-9]+)?\.dex", entry))
        if not injected:
            return "blocked", None
        # Successful CLI output is not enough: every chosen feature must
        # actually be represented in the installed APK's resource table.
        if installed_feature_keys(output) != expected_keys:
            return "patch", None
    except (Blocked, OSError, ValueError, zipfile.BadZipFile):
        return "blocked", None
    return "pass", output


def check(work):
    signer = pin(os.environ.get("VSCO_SIGNER_SHA256", ""), "VSCO_SIGNER_SHA256")
    bundle_paths = list((ROOT / "patches/build/libs").glob("*.mpp"))
    if len(bundle_paths) != 1:
        raise Blocked("Expected exactly one built patch bundle.")
    bundle = bundle_paths[0]
    records = json.loads((work / "fixtures.json").read_text())
    emulator = os.environ.get("EMULATOR_READY") == "true"
    results = []
    for record in records:
        version = record["version"]
        result = {"version": version, "supported": record["supported"], "status": "blocked"}
        results.append(result)
        try:
            source = fixture_path(work, record)
            if sha256(source) != record["digest"]:
                raise Blocked("Fixture changed after download.")
            split_archive = source.suffix == ".apks"
            if split_archive:
                stock = extract_splits(source, work / f"splits-{version}", version, signer)
            else:
                apk_identity(source, version, signer)
                stock = [source]
            baseline = launch(stock) if emulator else "unavailable"
            first, output = patch_once(work, record, bundle, 1)
            if first == "patch":
                second, _ = patch_once(work, record, bundle, 2)
                # An incomplete/device-specific archive can look like a broken
                # fingerprint. Require stock execution before attributing a
                # split-archive patch failure to the patch.
                if second == first and (not split_archive or baseline == "pass"):
                    result["status"] = "patch-failed"
            elif first == "pass":
                result["status"] = "patch-only"
                if baseline == "pass":
                    first_launch = launch([output])
                    if first_launch == "pass":
                        result["status"] = "smoke-passed"
                    elif launch([output]) == first_launch and launch(stock) == "pass":
                        result["status"] = first_launch + "-failed"
        except (Blocked, OSError):
            pass
        print(f"VSCO {version}: {result['status']}")
    (work / "smoke-results.json").write_text(json.dumps(results), encoding="utf-8")
    with open(os.environ["GITHUB_OUTPUT"], "a") as stream:
        print("results=" + json.dumps(results, separators=(",", ":")), file=stream)
    # A blocked test or partial smoke never becomes a green runtime verification.
    return 0 if all(r["status"] == "smoke-passed" for r in results) else 1


def main():
    work = Path(os.environ["RUNNER_TEMP"]) / "patch-health"
    work.mkdir(mode=0o700, exist_ok=True)
    try:
        if sys.argv[1] == "cli":
            get_cli(work)
        elif sys.argv[1] == "fetch":
            fetch(work)
        elif sys.argv[1] == "check":
            return check(work)
        else:
            raise Blocked("Unknown command.")
        return 0
    except Blocked as error:
        print(f"Patch health blocked: {error}")
        return 1
    except (OSError, ValueError, KeyError, TypeError):
        print("Patch health blocked: invalid or unavailable setup data.")
        return 1


if __name__ == "__main__":
    sys.exit(main())
