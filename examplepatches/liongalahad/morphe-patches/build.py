import argparse
import json
import os
import re
import shutil
import subprocess
from datetime import datetime, timezone
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parent
SOURCE_REPOSITORY = "liongalahad/morphe-patches"


def copy_tree(source, destination):
    if os.name == "nt":
        source = Path("\\\\?\\" + str(source.resolve()))
        destination = Path("\\\\?\\" + str(destination.resolve()))
    if not source.is_dir():
        raise FileNotFoundError(source)
    shutil.copytree(source, destination, dirs_exist_ok=True)


def stage(work, nuvio, version):
    work.mkdir(parents=True)
    for filename in ("gradlew", "gradlew.bat", "settings.gradle.kts", "gradle.properties"):
        shutil.copy2(nuvio / filename, work / filename)
    copy_tree(nuvio / "gradle", work / "gradle")
    copy_tree(nuvio / "patches/src/main", work / "patches/src/main")
    shutil.copy2(nuvio / "patches/build.gradle.kts", work / "patches/build.gradle.kts")
    copy_tree(nuvio / "extensions/extension", work / "extensions/extension")
    properties = work / "gradle.properties"
    content = re.sub(r"(?m)^version\s*=.*$", f"version={version}", properties.read_text(encoding="utf-8"))
    properties.write_text(content, encoding="utf-8")


def verify(work, version, sources):
    bundle = work / f"patches/build/libs/patches-{version}.mpp"
    with ZipFile(bundle) as archive:
        dex_files = [entry for entry in archive.infolist() if re.fullmatch(r"classes\d*\.dex", entry.filename)]
        if not dex_files or any(entry.file_size == 0 for entry in dex_files):
            raise ValueError("The bundle must contain non-empty Android DEX files")
        for app in sources:
            if archive.getinfo(f"extensions/{app}.mpe").file_size == 0:
                raise ValueError(f"Missing or empty extension: {app}")

    patch_list = work / "patches-list.json"
    patches = json.loads(patch_list.read_text(encoding="utf-8"))["patches"]
    if len({patch["name"] for patch in patches}) != len(patches):
        raise ValueError("Each patch name must be unique across the combined bundle")
    for source in sources.values():
        package = source["package"]
        actual = sorted(patch["name"] for patch in patches if
                        [target["packageName"] for target in patch["compatiblePackages"]] == [package])
        expected = sorted(patch["name"] for patch in source["patch_list"])
        if len(actual) != source["patches"] or actual != expected:
            raise ValueError(f"Unexpected patches for {package}: {actual}")
    if len(patches) != sum(source["patches"] for source in sources.values()):
        raise ValueError("The bundle contains unexpected patches")

    app_targets = {}
    for patch in patches:
        package = patch["compatiblePackages"][0]["packageName"]
        source = next(source for source in sources.values() if source["package"] == package)
        original = next(item for item in source["patch_list"] if item["name"] == patch["name"])
        if any(patch[key] != original[key] for key in ("default", "options")):
            raise ValueError(f"Defaults or options changed for {package} / {patch['name']}")
        compatibility = patch["compatiblePackages"][0]
        if patch["compatiblePackages"] != original["compatiblePackages"]:
            raise ValueError(f"NuvioTV compatibility changed unexpectedly for {patch['name']}")
        versions = " and ".join(target["version"] for target in reversed(compatibility["targets"]))
        app_targets[package] = f"{compatibility['name']} {versions}"

    metadata = {
        "created_at": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S"),
        "description": "Beta patches for " + " and ".join(app_targets[source["package"]] for source in sources.values()) + ".",
        "download_url": f"https://github.com/{SOURCE_REPOSITORY}/releases/download/v{version}/{bundle.name}",
        "signature_download_url": "",
        "version": version,
    }
    (work / "patches-bundle.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
    print(bundle.resolve())


def main():
    parser = argparse.ArgumentParser(description="Build a single Android Morphe source for NuvioTV")
    parser.add_argument("--version", required=True)
    parser.add_argument("--work", type=Path, required=True)
    parser.add_argument("--stage-only", action="store_true")
    parser.add_argument("--verify-only", action="store_true")
    args = parser.parse_args()
    if not re.fullmatch(r"\d+\.\d+\.\d+(?:-beta\.\d+)?", args.version):
        parser.error("Expected a version such as 1.2.0 or 1.2.0-beta.1")

    sources = json.loads((ROOT / "sources.json").read_text(encoding="utf-8"))
    trees = {app: ROOT / app for app in sources}
    for app, source in sources.items():
        catalogue = json.loads((trees[app] / "patches-list.json").read_text(encoding="utf-8"))["patches"]
        source["patch_list"] = [patch for patch in catalogue
                                if [target["packageName"] for target in patch["compatiblePackages"]] == [source["package"]]]
    if not args.verify_only:
        stage(args.work, trees["nuviotv"], args.version)
        if args.stage_only:
            return
        wrapper = ["cmd", "/c", "gradlew.bat"] if os.name == "nt" else ["sh", "./gradlew"]
        subprocess.run([*wrapper, ":patches:generatePatchesList"], cwd=args.work, check=True)
    verify(args.work, args.version, sources)


if __name__ == "__main__":
    main()
