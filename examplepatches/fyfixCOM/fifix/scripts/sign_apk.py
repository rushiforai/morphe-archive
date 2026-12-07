#!/usr/bin/env python3
"""Align and sign an already-patched APK the way the Play Store expects.

    python3 scripts/sign_apk.py in.apk out.apk                  # 4 KB alignment + signature
    python3 scripts/sign_apk.py in.apk out.apk --alignment 16384 # Android 15+ 16 KB pages
    python3 scripts/sign_apk.py in.apk --check                   # report alignment, change nothing

Morphe's CLI writes an unsigned APK and signs it in-process, so page alignment depends on its signer and cannot be
checked from the outside. This does the two steps explicitly, like `zipalign -p -f 4` followed by `apksigner`:

1. rewrite the zip entry by entry, growing each entry's extra field so its data starts on an `--alignment`
   boundary (a `0xd935` padding block, the same trick zipalign uses);
2. sign with `com.android.apksig` from work/tools/morphe.jar (v2 + v3) and verify the signature it produced.

`scripts/verify_apk.sh` signs with this and then runs tests/native/VerifyApk.kt on the result.
"""
import argparse
import os
import struct
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MORPHE_JAR = ROOT / "work/tools/morphe.jar"
JAVA_HOME = os.environ.get("JAVA_HOME")
JAVA = str(Path(JAVA_HOME) / "bin/java") if JAVA_HOME else "java"
KEYTOOL = str(Path(JAVA_HOME) / "bin/keytool") if JAVA_HOME else "keytool"
KEYSTORE = ROOT / "work/tools/fifix-sign.jks"
ALIAS = "fifix"
PASSWORD = "fifix-local"
PAD_ID = 0xD935  # zipalign's padding extra-field id

SIGNER = r'''
import com.android.apksig.ApkSigner
import com.android.apksig.ApkVerifier
import java.io.File
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.X509Certificate

fun main(args: Array<String>) {
    val input = args[0]
    val output = args[1]
    val keystore = args[2]
    val alias = args[3]
    val password = args[4]
    val pageSize = args[5].toInt()
    val store = KeyStore.getInstance("PKCS12")
    File(keystore).inputStream().use { store.load(it, password.toCharArray()) }
    val key = store.getKey(alias, password.toCharArray()) as PrivateKey
    val cert = store.getCertificate(alias) as X509Certificate
    ApkSigner.Builder(listOf(ApkSigner.SignerConfig.Builder("fifix", key, listOf(cert)).build()))
        .setInputApk(File(input))
        .setOutputApk(File(output))
        .setV1SigningEnabled(false)
        .setV2SigningEnabled(true)
        .setV3SigningEnabled(true)
        .setMinSdkVersion(26)
        // Keep the padding this script injected and align native libraries to the page size the target needs.
        // Keep this script's padding out of the way and let apksig page-align the native libraries itself.
        // (Verified afterwards: check() reads the LOCAL header, which is where the real data offset lives.)
        .setAlignmentPreserved(false)
        .setLibraryPageAlignmentBytes(pageSize)
        .build()
        .sign()
    val result = ApkVerifier.Builder(File(output)).setMinCheckedPlatformVersion(26).build().verify()
    if (!result.isVerified) {
        System.err.println("signature rejected: " + result.errors.joinToString("; "))
        kotlin.system.exitProcess(1)
    }
    println("signed with v2=${result.isVerifiedUsingV2Scheme} v3=${result.isVerifiedUsingV3Scheme} " +
        "cert=" + result.signerCertificates.first().subjectDN.name)
}
'''


def padding_extra(existing: bytes, pad: int) -> bytes:
    """`existing` extra field plus one padding block of `pad` bytes (block header included)."""
    return existing + bytes([PAD_ID & 0xFF, PAD_ID >> 8, (pad - 4) & 0xFF, (pad - 4) >> 8]) + b"\x00" * (pad - 4)


def align(source: Path, target: Path, boundary: int) -> int:
    """Rewrite the zip so each stored entry starts on `boundary`; returns how many entries moved."""
    moved = 0
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target, "w", allowZip64=True) as dst:
        for info in src.infolist():
            if info.filename.endswith("/"):
                dst.writestr(info, b"")
                continue
            data = src.read(info.filename)
            start = dst.fp.tell() + 30 + len(info.filename.encode()) + len(info.extra)
            pad = (-start) % boundary
            if pad and pad < 6:
                pad += boundary
            moved += 1 if pad else 0
            # Native libraries and the resource table must stay stored, unbuffered, for mmap on device.
            stored = info.filename.endswith((".so", ".arsc")) or info.compress_type == zipfile.ZIP_STORED
            dst.writestr(_entry(info, padding_extra(info.extra, pad) if pad else info.extra),
                         data, compress_type=zipfile.ZIP_STORED if stored else info.compress_type)
    return moved


def _entry(info: zipfile.ZipInfo, extra: bytes) -> zipfile.ZipInfo:
    new = zipfile.ZipInfo(info.filename, date_time=info.date_time)
    new.external_attr = info.external_attr
    new.create_system = info.create_system
    new.extra = extra
    return new


def check(path: Path, boundary: int) -> list:
    """Native libraries that don't start on a page boundary.

    Only *.so: Android mmaps them from the APK and needs the page alignment there. resources.arsc is never
    page-aligned by any tool (Play's own APKs ship it wherever it lands), so checking it reported a failure for
    every correctly signed APK.
    """
    bad = []
    with zipfile.ZipFile(path) as zip_file, path.open("rb") as raw:
        for info in zip_file.infolist():
            if not info.filename.endswith(".so"):
                continue
            # The data offset comes from the LOCAL header: zipalign writes its padding into the local extra field,
            # and after signing the central directory's copy can differ, so reading info.extra reported every
            # correctly aligned library as misaligned.
            raw.seek(info.header_offset + 26)
            name_len, extra_len = struct.unpack("<HH", raw.read(4))
            start = info.header_offset + 30 + name_len + extra_len
            if start % boundary:
                bad.append(f"{info.filename} starts at {start} (mod {boundary} = {start % boundary})")
    return bad


def keystore() -> Path:
    """A throwaway local key, generated once so consecutive builds install over each other."""
    if KEYSTORE.is_file():
        return KEYSTORE
    KEYSTORE.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run([KEYTOOL, "-genkeypair", "-keystore", str(KEYSTORE), "-storetype", "PKCS12",
                    "-alias", ALIAS, "-keyalg", "RSA", "-keysize", "4096", "-validity", "10000",
                    "-storepass", PASSWORD, "-keypass", PASSWORD,
                    "-dname", "CN=Fifix Local, O=Fifix, C=ID"], check=True)
    print(f"created {KEYSTORE.relative_to(ROOT)} (local key only; releases are signed by CI)")
    return KEYSTORE


def sign(source: Path, target: Path, align_to: int) -> None:
    work = Path(tempfile.mkdtemp(prefix="fifix-sign-"))
    try:
        src = work / "Sign.kt"
        src.write_text(SIGNER, encoding="utf-8")
        classes = work / "classes"
        subprocess.run([JAVA, "-Xmx512m", "-jar", str(ROOT / "work/tools/kotlinc/lib/kotlin-compiler.jar"),
                        "-no-stdlib", "-no-reflect", "-cp", str(MORPHE_JAR), str(src), "-d", str(classes)],
                       check=True, env={**os.environ, "JAVA_OPTS": "-Xmx512m"})
        # Signing streams the whole archive through apksig; SerialGC keeps the heap flat on a 1 GB sandbox.
        subprocess.run([JAVA, "-Xmx600m", "-XX:+UseSerialGC", "-XX:MaxMetaspaceSize=128m", "-cp", f"{classes}{os.pathsep}{MORPHE_JAR}", "SignKt",
                        str(source), str(target), str(keystore()), ALIAS, PASSWORD, str(align_to)], check=True)
    finally:
        import shutil
        shutil.rmtree(work, ignore_errors=True)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("input")
    parser.add_argument("output", nargs="?")
    parser.add_argument("--alignment", type=int, default=4096)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    source = Path(args.input)
    if args.check:
        bad = check(source, args.alignment)
        for line in bad:
            print(f"unaligned: {line}")
        print(f"{len(bad)} unaligned entr(y/ies) at {args.alignment}" if bad else f"all entries aligned to {args.alignment}")
        return 1 if bad else 0
    if not args.output:
        raise SystemExit("an output path is required unless --check is used")
    target = Path(args.output)
    # Sign first, and let apksig page-align the native libraries (setLibraryPageAlignmentBytes). Aligning the archive
    # ourselves first looked right on the intermediate file but the signer then rewrote each local header and shifted
    # every library by a fixed 912 bytes: 0.1.2's local builds shipped unaligned and nothing checked it.
    sign(source, target, args.alignment)
    bad = check(target, args.alignment)
    if bad:
        raise SystemExit("the signed APK is not aligned: " + "; ".join(bad[:3]))
    print(f"verified: every native library starts on a {args.alignment}-byte boundary")
    print(f"wrote {target} ({target.stat().st_size:,} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
