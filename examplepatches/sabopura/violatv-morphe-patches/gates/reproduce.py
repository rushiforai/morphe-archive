"""Gate G12 (T2): two clean builds of the same commit give byte-identical patches files.

Each build runs in a fresh clone with the build cache off, so nothing is shared but the commit
(and Gradle's downloaded dependencies, which are pinned by version). A release also needs this on a
second machine; this gate covers one machine.

usage: python -I gates/reproduce.py <out-dir>
Environment: as for gates/run.py (JAVA_HOME, ANDROID_HOME, GRADLE_USER_HOME, GITHUB_ACTOR, GITHUB_TOKEN).
"""
from concurrent.futures import ThreadPoolExecutor
import hashlib
import os
import pathlib
import shutil
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "gates"))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
from patch import CLI, JAVA  # noqa: E402


def remove(path):
    """Deletes a clone; git marks its object files read-only, which stops a plain rmtree on Windows."""
    def writable_and_retry(function, target, _):
        os.chmod(target, 0o700)
        function(target)
    if path.exists():
        shutil.rmtree(path, onerror=writable_and_retry)


def build(clone):
    remove(clone)
    subprocess.run(["git", "clone", "-q", str(ROOT), str(clone)], check=True)
    gradlew = str(clone / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    temp = os.environ.get("BUILD_TEMP", str(ROOT / "build" / "tmp"))
    subprocess.run([gradlew, "--no-daemon", "-q", "--no-build-cache", f"-Djava.io.tmpdir={temp}", "buildAndroid"],
                   cwd=clone, check=True, capture_output=True)
    mpp = next(p for p in (clone / "patches" / "build" / "libs").glob("patches-*.mpp")
               if not p.name.endswith(("-sources.mpp", "-javadoc.mpp")))
    return hashlib.sha256(mpp.read_bytes()).hexdigest(), signer(mpp)


def signer(mpp):
    """The key [mpp] is signed with, checked as Morphe Manager checks it (gates/BundleSigner.java): "none" for an
    unsigned file, or the error for a signature that doesn't match the file."""
    checked = subprocess.run([str(JAVA), "-cp", CLI, str(ROOT / "gates" / "BundleSigner.java"), str(mpp)],
                             capture_output=True, text=True)
    return checked.stdout.strip()


def main(argv):
    if len(argv) != 2:
        sys.exit(__doc__)
    out = pathlib.Path(argv[1]).resolve()
    out.mkdir(parents=True, exist_ok=True)
    if subprocess.run(["git", "status", "--porcelain"], cwd=ROOT, capture_output=True, text=True).stdout.strip():
        print("G12 SKIPPED: the working tree has uncommitted changes, and a clone builds only what is committed")
        return 2
    clones = pathlib.Path(os.environ.get("BUILD_TEMP", ROOT / "build" / "tmp")) / f"violatv-reproduce-{os.getpid()}"
    try:
        with ThreadPoolExecutor(max_workers=2) as pool:
            f1 = pool.submit(build, clones / "first")
            f2 = pool.submit(build, clones / "second")
            (first, first_signer), (second, _) = f1.result(), f2.result()
    finally:
        remove(clones)
    print(f"first  {first}\nsecond {second}")
    (out / "reproduce.txt").write_text(f"{first}\n{second}\n", encoding="utf-8")
    # A release is signed: with the key set on this computer (VIOLATV_BUNDLE_KEY), the file must carry a signature
    # Morphe Manager accepts, by the key users' Morphe Manager learned (morphe-signing.pub).
    published = (ROOT / "morphe-signing.pub").read_text(encoding="utf-8").strip()
    print(f"signer {first_signer}")
    if os.environ.get("MORPHE_SIGNING_KEY") and first_signer != published:
        print(f"G12 FAIL: the patches file isn't signed by morphe-signing.pub ({published})")
        return 1
    print("G12", "PASS" if first == second else "FAIL")
    return 0 if first == second else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
