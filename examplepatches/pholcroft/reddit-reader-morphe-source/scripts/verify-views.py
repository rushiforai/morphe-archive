"""Check a local RIF views bundle, patch result and rebuilt APK before smoke testing."""
import argparse
import json
from pathlib import Path
from zipfile import ZipFile


def require(condition, message):
    if not condition:
        raise ValueError(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", type=Path)
    parser.add_argument("result", type=Path)
    args = parser.parse_args()
    result = json.loads(args.result.read_text(encoding="utf-8-sig"))
    require(result["success"] and not result["failedPatches"], "Patching failed")
    require(result["packageName"] == "com.reddit.frontpage" and
            result["packageVersion"] == "2026.40.0", "Wrong Reddit build")
    require("RIF views" in result["appliedPatches"], "RIF views was not selected")
    patch = "net.holcroft.morphe.reddit.reader.RifViewsPatchKt"
    markers = [b"Lnet/holcroft/reader/" + name + b";"
               for name in (b"Reader", b"ReaderView", b"Reddit", b"Row", b"CommentGuides", b"HomeSort")]
    markers += [b"sortBar", b"homeSort", b"feedInset", b"useBestPreload", b"setOnLongClickListener"]
    markers += [b"homeInset", b"homeBar", b"moveHomeTabs", b"OnClickLink", b"OnClickOpenComments",
                b"openPost", b"checkPostLayout", b"REDDIT FRONT PAGE", b"THIS HOUR", b"ALL TIME"]
    markers += [b"popularSort", b"popularRange", b"OnExternalSortChange", b"SavedPagerScreen"]
    markers += [b"RIF feed", b"RIF comments", b"rememberHeader", b"titleIncluded",
                b"feedEnabled", b"reader_views", b"guidePosition", b"guideInset",
                b"guideDepth", b"guideBase", b"guideColor", b"guideAlpha", b"commentMargin"]
    with ZipFile(args.bundle) as bundle:
        index = bundle.read("META-INF/morphe/patch-classes").decode().splitlines()
        require(index.count(patch) == 1, "Missing or duplicate entry point")
        path = patch.replace(".", "/")
        require(path + ".class" in bundle.namelist(), "Desktop patch missing")
        require(("L" + path + ";").encode() in bundle.read("classes.dex"), "Manager patch missing")
        extension = bundle.read("extensions/reader.mpe")
        require(all(marker in extension for marker in markers), "Incomplete renderer")
    require("Colorize comment indent lines" in result["appliedPatches"], "Palette dependency missing")
    with ZipFile(result["outputPath"]) as apk:
        missing = set(markers)
        for name in apk.namelist():
            if name.startswith("classes") and name.endswith(".dex"):
                data = apk.read(name)
                missing = {marker for marker in missing if marker not in data}
        require(not missing, f"Missing from APK: {missing}")
    print(f"Checked both patch loaders, extension and APK markers. {len(result['appliedPatches'])} patches applied.")


if __name__ == "__main__":
    main()
