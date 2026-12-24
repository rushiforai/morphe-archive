"""A stand-in for YouTube: an APK by its name and version that holds nothing but Morphe's extension code.

python3 standin.py MORPHE.mpp VERSION OUT.apk

Patching it with Jimaku runs the whole Jimaku patch against that Morphe release, its check of every Morphe
method included, without a YouTube APK. It says nothing about YouTube itself.
"""

import shutil
import sys
import tempfile
import zipfile
from pathlib import Path

from apk import YOUTUBE, android_jar, build_tool, tool_output

MANIFEST = """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="{package}"
    android:versionCode="1" android:versionName="{version}">
    <uses-sdk android:minSdkVersion="29"/>
    <application/>
</manifest>
"""


def extensions(names):
    """The extension files Morphe merges into YouTube: YouTube's own and the shared ones."""
    chosen = [name for name in names if name.endswith(".mpe") and ("youtube" in name or "shared" in name)]
    if not chosen:
        raise ValueError(f"No YouTube extension among {names}")
    return sorted(chosen)


def add_code(morphe, apk):
    with zipfile.ZipFile(morphe) as bundle, zipfile.ZipFile(apk, "a", zipfile.ZIP_DEFLATED) as out:
        for number, name in enumerate(extensions(bundle.namelist()), start=1):
            out.writestr("classes.dex" if number == 1 else f"classes{number}.dex", bundle.read(name))


def build(morphe, version, out):
    with tempfile.TemporaryDirectory() as work:
        manifest = Path(work) / "AndroidManifest.xml"
        manifest.write_text(MANIFEST.format(package=YOUTUBE, version=version), encoding="utf-8")
        base = Path(work) / "base.apk"
        tool_output(build_tool("aapt2"), "link", "--manifest", str(manifest), "-I", android_jar(), "-o", str(base))
        add_code(morphe, base)
        shutil.copy(base, out)


if __name__ == "__main__":
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    build(*sys.argv[1:])
