"""Reconstruct the APK project from the original and the numbered patch series."""
import filecmp
import hashlib
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
APK = ROOT / "SofaBaton.apk"
SHA256 = "c4db3231ce855fd86a1d77f8249720574de1ae5837e9c66155c1203a0601ca9c"
OUT = ROOT / "out"
LOCAL = ROOT / "decoded"


def digest(path):
    with path.open("rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()


def series():
    patches = sorted((ROOT / "patches").glob("[0-9]*.patch"))
    for i, patch in enumerate(patches, 1):
        if not re.fullmatch(rf"{i:02}-.+\.patch", patch.name):
            raise SystemExit(f"Expected patch {i:02}, got {patch.name}")
    if len(patches) < 23:
        raise SystemExit("Incomplete patch series: need at least 01–23")
    return patches


def reconstruct(stage, patches):
    subprocess.run(["apktool", "d", "-p", "framework", str(APK), "-o", "decoded"],
                   cwd=stage, check=True)
    for patch in patches:
        print(patch.name, flush=True)
        subprocess.run(["patch", "--silent", "--batch", "--forward", "-F0", "-p1", "-i", str(patch)],
                       cwd=stage, check=True)


def compare(a, b):
    def files(root):
        return {p.relative_to(root) for p in root.rglob("*")
                if p.is_file() and p.relative_to(root).parts[0] not in {"build", "dist", "original"}}

    left, right = files(a), files(b)
    drift = (left ^ right) | {p for p in left & right if not filecmp.cmp(a / p, b / p, shallow=False)}
    if drift:
        raise SystemExit("Replay differs from decoded/:\n" + "\n".join(map(str, sorted(drift))))
    print(f"Verified {len(left)} decoded files")


def main(mode, *command):
    if not APK.is_file() or digest(APK) != SHA256:
        raise SystemExit(f"Provide the original SofaBaton 4.1.6 (167) at {APK}\nExpected SHA-256: {SHA256}")
    if mode == "check":
        return
    if mode not in {"decode", "replay", "run", "reproduce"}:
        raise SystemExit("Expected check, decode, replay, run or reproduce")
    patches = series()
    OUT.mkdir(exist_ok=True)
    hashes = []
    for _ in range(2 if mode == "reproduce" else 1):
        with tempfile.TemporaryDirectory(dir=OUT, prefix="replay-") as tmp:
            stage = Path(tmp)
            reconstruct(stage, patches)
            env = dict(os.environ, X2_STAGE=tmp)
            if mode in {"run", "reproduce"}:
                subprocess.run(command, cwd=ROOT, env=env, check=True)
                if mode == "reproduce":
                    hashes.append(digest(OUT / "SofaBaton-unsigned.apk"))
            else:
                subprocess.run([sys.executable, "android-addon/check_hooks.py"],
                               cwd=ROOT, env=env, check=True)
                if LOCAL.exists():
                    compare(stage / "decoded", LOCAL)
                elif mode == "decode":
                    (stage / "decoded").rename(LOCAL)
                    print("Created patched decoded/ for local inspection")
    if hashes:
        if hashes[0] != hashes[1]:
            raise SystemExit(f"Unsigned APKs differ: {hashes}")
        print(f"Identical unsigned APKs: SHA-256 {hashes[0]}")


if __name__ == "__main__":
    try:
        main(*(sys.argv[1:] or ["replay"]))
    except subprocess.CalledProcessError as error:
        raise SystemExit(error.returncode) from None
