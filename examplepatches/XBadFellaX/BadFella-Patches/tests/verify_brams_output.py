"""Verify Brams output against stock, with an optional GmsCore-only baseline."""
import argparse
import io
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile


def run(*args):
    result = subprocess.run(list(map(str, args)), text=True, encoding="utf-8",
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    if result.returncode:
        raise RuntimeError(result.stdout)
    return result.stdout


def verify(args):
    root = Path(__file__).resolve().parents[1]
    with tempfile.TemporaryDirectory(prefix="brams-check-") as directory:
        work = Path(directory)
        stock = work / "base.apk"
        with zipfile.ZipFile(args.stock) as bundle, zipfile.ZipFile(args.output) as output:
            assert len(output.namelist()) == len(set(output.namelist())), "Duplicate ZIP entries"
            stock.write_bytes(bundle.read("base.apk"))
            with zipfile.ZipFile(stock) as base:
                for name in base.namelist():
                    if name.startswith("assets/") and not name.endswith("/"):
                        assert base.read(name) == output.read(name), "Asset changed: " + name
            for name in bundle.namelist():
                if name.endswith(".apk"):
                    with zipfile.ZipFile(io.BytesIO(bundle.read(name))) as split:
                        for native in split.namelist():
                            if native.startswith("lib/") and not native.endswith("/"):
                                assert split.read(native) == output.read(native), "Native library changed: " + native
            if args.gms_baseline:
                # Preserve the original Brams manifest and extension checks.
                manifest = run(args.aapt2, "dump", "xmltree", args.output, "--file", "AndroidManifest.xml")
                for expected in ("app.morphe.android.gms.SPOOFED_PACKAGE_NAME",
                                 "com.adrienmaciel.bramskeyboard",
                                 "app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE",
                                 "acc5d3dddb04cb2bc790df16f4a5683c41d8108f",
                                 "app.morphe.MICROG_PACKAGE_NAME", "app.morphe.android.gms"):
                    assert expected in manifest, "Missing manifest value: " + expected
                assert b"app.morphe.android.gms" in output.read("classes2.dex"), "Missing GmsCore extension"
        stock_badging = run(args.aapt2, "dump", "badging", stock)
        badging = run(args.aapt2, "dump", "badging", args.output)
        for expected in ("package: name='com.adrienmaciel.bramskeyboard'", f"versionName='{args.version}'"):
            assert expected in stock_badging and expected in badging, "Package/version mismatch: " + expected
        javac = args.java.with_name("javac.exe" if args.java.suffix == ".exe" else "javac")
        run(javac, "-cp", args.dexlib_jar, "-d", work, root / "tools/DexInventory.java",
            root / "tests/RemoteAtvDexCheck.java", root / "tests/BramsDexCheck.java")
        print(run(args.java, "-Xmx2g", "-cp", str(work) + os.pathsep + str(args.dexlib_jar),
                  "BramsDexCheck", args.gms_baseline or stock, args.output, args.version).strip())
    print("PASS: Brams package/version, assets and native libraries retained")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("stock", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--version", required=True, choices=["1.5.29", "1.5.30", "1.5.44", "1.5.49"])
    parser.add_argument("--gms-baseline", type=Path)
    parser.add_argument("--java", type=Path, required=True)
    parser.add_argument("--dexlib-jar", type=Path, required=True)
    parser.add_argument("--aapt2", type=Path, required=True)
    verify(parser.parse_args())
