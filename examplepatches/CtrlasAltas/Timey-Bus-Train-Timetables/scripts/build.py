"""Build the Aevryn MPP and generate Morphe's catalog from the actual artifact.
Uses SHA-256-pinned public toolchain downloads. No APK/XAPK is needed for this build.
"""
import argparse, hashlib, os, re, shutil, subprocess, urllib.request, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CACHE = ROOT / ".build-deps"
VERS = re.search(r"^version\s*=\s*(\d+\.\d+\.\d+)\s*$", (ROOT/"gradle.properties").read_text(), re.M).group(1)
DEPS = {
    "gradle-9.9.4-bin.zip": ("https://services.gradle.org/distributions/gradle-9.9.4-bin.zip", "b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b"),
    "desktop.jar": ("https://github.com/MorpheApp/morphe-desktop/releases/download/v2.9.0/morphe-desktop-2.9.0-all.jar", "3da858a137836cf0c98499183320d8689a4df90c7fc62e560156ff6c9d4b54bd"),
    "r8.jar": ("https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.6.3/r8-9.6.3.jar", "1b6a1ae2e088c7821256c71e1e5df7b0d0b1e4ed397bede779bfe116754895ac"),
    "android-all-29.jar": ("https://repo.maven.apache.org/maven2/org/robolectric/android-all/10-robolectric-5803371/android-all-10-robolectric-5803371.jar", "a0ad701eedd47bdaefbac1c2cc80dd400c0adea3cccd8a3ad286f79da1ca294c"),
}

def sha(path):
    with open(path,"rb") as f: return hashlib.file_digest(f,"sha256").hexdigest()

def dependency(name):
    CACHE.mkdir(exist_ok=True)
    path=CACHE/name
    url, expected=DEPS[name]
    if path.exists() and sha(path)==expected: return path
    tmp=path.with_suffix(path.suffix+".tmp")
    print(f"Downloading pinned toolchain: {name}",flush=True)
    try:
        req=urllib.request.Request(url,headers={"User-Agent":"AevrynTimeyPatches-build"})
        with urllib.request.urlopen(req,timeout=120) as r, tmp.open("wb") as out: shutil.copyfileobj(r,out)
        if sha(tmp)!=expected: raise RuntimeError(f"SHA-256 mismatch for {name}")
        tmp.replace(path)
        return path
    finally:
        if tmp.exists():tmp.unlink()

def default_gradle():
    archive=dependency("gradle-9.9.4-bin.zip")
    dest=CACHE/"gradle-9.9.4"
    if not (dest/"lib/gson-2.14.0.jar").is_file():
        with zipfile.ZipFile(archive) as z: z.extractall(CACHE)
    return dest

def catalog(bundle, output, gradle, desktop):
    # Reuse the official Morphe template generator (copyright preserved), adapted only
    # to accept an explicit output file.
    catalog_build=ROOT/"build-output/catalog-classes"
    shutil.rmtree(catalog_build,ignore_errors=True)
    catalog_build.mkdir(parents=True)
    gson=gradle/"lib/gson-2.14.0.jar"
    cp=os.pathsep.join(map(str,[desktop,gson]))
    subprocess.run(["java","-cp",str(gradle/"lib/*"),"org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
        "-no-stdlib","-no-reflect","-jvm-target","17","-classpath",cp,"-d",str(catalog_build),
        str(ROOT/"patches/src/main/kotlin/util/PatchListGenerator.kt")],check=True)
    output.parent.mkdir(parents=True,exist_ok=True)
    subprocess.run(["java","-cp",os.pathsep.join(map(str,[catalog_build,desktop,gson])),
        "util.PatchListGeneratorKt",str(bundle),str(output)],check=True)
    print(f"Generated {output}")

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--out",type=Path,default=ROOT/f"build-output/patches-{VERS}.mpp")
    parser.add_argument("--catalog-only",type=Path)
    parser.add_argument("--catalog-out",type=Path,default=ROOT/"build-output/patches-list.json")
    parser.add_argument("--gradle-dir",type=Path)
    parser.add_argument("--desktop-jar",type=Path)
    parser.add_argument("--r8-jar",type=Path)
    parser.add_argument("--android-jar",type=Path)
    args=parser.parse_args()
    gradle=(args.gradle_dir or default_gradle()).resolve()
    desktop=(args.desktop_jar or dependency("desktop.jar")).resolve()
    bundle=args.catalog_only.resolve() if args.catalog_only else args.out.resolve()
    if not args.catalog_only:
        r8=(args.r8_jar or dependency("r8.jar")).resolve()
        android=(args.android_jar or dependency("android-all-29.jar")).resolve()
        bundle.parent.mkdir(parents=True,exist_ok=True)
        subprocess.run(["python3" if os.name!="nt" else "python",str(ROOT/"build_direct.py"),
            "--gradle-dir",str(gradle),"--desktop-jar",str(desktop),"--r8-jar",str(r8),
            "--android-jar",str(android),"--out",str(bundle)],check=True)
    catalog(bundle,args.catalog_out.resolve(),gradle,desktop)

if __name__=="__main__":main()
