"""Gate G15: native ASR shared libraries (libviolatv_asr.so) meet ELF64, 16KB page-size, symbol, path-hygiene, and APK alignment invariants.

Checks:
  1. Both arm64-v8a (EM_AARCH64) and x86_64 (EM_X86_64) libviolatv_asr.so resources exist and are valid 64-bit ET_DYN ELFs.
  2. Every PT_LOAD segment has p_align >= 0x4000 (16 KB page alignment for Android 15+ devices).
  3. Zero leaked Windows host build paths (drive-letter source or Users paths) appear anywhere in the binary.
  4. All required Java_io_github_sabopura_violatv_playback_LocalAsrEngine_native* JNI entry points are exported in .dynsym,
     and zero non-JNI global/weak symbols leak into .dynsym.
  5. Helper check_apk() verifies .so entries inside an APK use ZIP_STORED and sit at 16 KB-aligned file data offsets.

usage:
  python -I gates/native_lib.py --check [<jni-resource-dir>]
  python -I gates/native_lib.py --apk <patched.apk>
"""
import os
import pathlib
import re
import struct
import sys
import zipfile

ROOT = pathlib.Path(os.environ.get("VIOLATV_REPO", pathlib.Path(__file__).resolve().parents[1]))
DEFAULT_JNI_DIR = ROOT / "patches" / "src" / "main" / "resources" / "io" / "github" / "sabopura" / "violatv" / "playback" / "jni"
LIB_NAME = "libviolatv_asr.so"
PAGE_ALIGN_16K = 0x4000

ELF_MAGIC = b"\x7fELF"
ELFCLASS64 = 2
ELFDATA2LSB = 1
ET_DYN = 3
EM_X86_64 = 62
EM_AARCH64 = 183
PT_LOAD = 1
SHT_DYNSYM = 11
SHN_UNDEF = 0
STB_GLOBAL = 1
STB_WEAK = 2
STV_DEFAULT = 0

EXPECTED_ABIS = {
    "arm64-v8a": EM_AARCH64,
    "x86_64": EM_X86_64,
}

JNI_PREFIX = "Java_io_github_sabopura_violatv_playback_LocalAsrEngine_"
REQUIRED_JNI_SYMBOLS = frozenset(
    JNI_PREFIX + name
    for name in (
        "nativeOpen",
        "nativeRequestAbort",
        "nativeTranscribe",
        "nativeClose",
        "nativeVersion",
        "nativeVadOpen",
        "nativeVadFeed",
        "nativeVadReset",
        "nativeVadClose",
    )
)

HOST_PATH_PATTERN = re.compile(rb"(?:[Dd]:[/\\]|[Cc]:[/\\][Uu]sers[/\\])[ -~]{1,120}")


def exported_dynsym_names(data):
    """Returns the set of defined, default-visibility global/weak symbol names from ELF64 SHT_DYNSYM sections."""
    if len(data) < 64:
        return set()
    _, _, _, _, _, e_shoff, _, _, _, _, e_shentsize, e_shnum, _ = struct.unpack_from("<HHIQQQIHHHHHH", data, 16)
    if e_shoff == 0 or e_shnum == 0 or e_shentsize < 64 or e_shoff + e_shnum * e_shentsize > len(data):
        return set()

    sections = []
    for idx in range(e_shnum):
        off = e_shoff + idx * e_shentsize
        sh_name, sh_type, sh_flags, sh_addr, sh_offset, sh_size, sh_link, sh_info, sh_addralign, sh_entsize = (
            struct.unpack_from("<IIQQQQIIQQ", data, off)
        )
        sections.append((sh_type, sh_offset, sh_size, sh_link, sh_entsize))

    exported = set()
    for sh_type, sh_offset, sh_size, sh_link, sh_entsize in sections:
        if sh_type != SHT_DYNSYM:
            continue
        ent_size = sh_entsize or 24
        if ent_size < 24 or sh_offset + sh_size > len(data) or sh_link >= len(sections):
            continue
        _, str_off, str_size, _, _ = sections[sh_link]
        if str_off + str_size > len(data):
            continue
        strtab = data[str_off:str_off + str_size]
        count = sh_size // ent_size
        for s_idx in range(count):
            st_name, st_info, st_other, st_shndx, _, _ = struct.unpack_from(
                "<IBBHQQ", data, sh_offset + s_idx * ent_size
            )
            st_bind = st_info >> 4
            st_vis = st_other & 0x3
            if st_shndx == SHN_UNDEF or st_bind not in (STB_GLOBAL, STB_WEAK) or st_vis != STV_DEFAULT:
                continue
            if st_name >= len(strtab):
                continue
            end = strtab.find(b"\x00", st_name)
            raw = strtab[st_name:] if end < 0 else strtab[st_name:end]
            if raw:
                exported.add(raw.decode("utf-8", errors="replace"))
    return exported


def check_elf_bytes(label, data, expected_machine, required_symbols=REQUIRED_JNI_SYMBOLS):
    """Validates one ELF64 shared library payload and returns a list of human-readable problem strings."""
    problems = []
    if len(data) < 64 or data[:4] != ELF_MAGIC:
        return [f"{label}: not an ELF binary"]
    if data[4] != ELFCLASS64:
        return [f"{label}: expected 64-bit ELF (ELFCLASS64), got class {data[4]}"]
    if data[5] != ELFDATA2LSB:
        return [f"{label}: expected little-endian ELF (ELFDATA2LSB), got data {data[5]}"]

    e_type, e_machine, _, _, e_phoff, _, _, _, e_phentsize, e_phnum, _, _, _ = struct.unpack_from(
        "<HHIQQQIHHHHHH", data, 16
    )
    if e_type != ET_DYN:
        problems.append(f"{label}: expected ET_DYN ({ET_DYN}), got e_type={e_type}")
    if e_machine != expected_machine:
        problems.append(f"{label}: expected e_machine={expected_machine}, got {e_machine}")

    if e_phoff == 0 or e_phnum == 0 or e_phentsize < 56 or e_phoff + e_phnum * e_phentsize > len(data):
        problems.append(f"{label}: missing or truncated ELF program headers")
    else:
        load_segments = 0
        for idx in range(e_phnum):
            p_type, _, _, _, _, _, _, p_align = struct.unpack_from("<IIQQQQQQ", data, e_phoff + idx * e_phentsize)
            if p_type == PT_LOAD:
                load_segments += 1
                if p_align < PAGE_ALIGN_16K or (p_align & (p_align - 1)) != 0:
                    problems.append(
                        f"{label}: PT_LOAD[{idx}] p_align=0x{p_align:x} (< 0x{PAGE_ALIGN_16K:x} or not power-of-two)"
                    )
        if load_segments == 0:
            problems.append(f"{label}: ELF has zero PT_LOAD segments")

    leaks = sorted({m.group(0).decode("latin-1", errors="replace") for m in HOST_PATH_PATTERN.finditer(data)})
    if leaks:
        sample = ", ".join(repr(s[:60]) for s in leaks[:3])
        problems.append(f"{label}: contains {len(leaks)} host path string(s): {sample}")

    exported = exported_dynsym_names(data)
    missing = sorted(required_symbols - exported)
    if missing:
        problems.append(f"{label}: missing exported JNI symbol(s): {', '.join(missing)}")
    unexpected = sorted(sym for sym in exported if not sym.startswith(JNI_PREFIX))
    if unexpected:
        sample = ", ".join(unexpected[:5])
        problems.append(f"{label}: leaks {len(unexpected)} non-JNI exported symbol(s): {sample}")

    return problems


def check_jni_dir(jni_dir=DEFAULT_JNI_DIR):
    """Checks both arm64-v8a and x86_64 libviolatv_asr.so resources under [jni_dir]."""
    base = pathlib.Path(jni_dir)
    problems = []
    for abi, machine in sorted(EXPECTED_ABIS.items()):
        so_path = base / abi / LIB_NAME
        label = f"{abi}/{LIB_NAME}"
        if not so_path.is_file():
            problems.append(f"{label}: missing file at {so_path}")
            continue
        problems.extend(check_elf_bytes(label, so_path.read_bytes(), machine))
    return problems


def check_apk_so_alignment(apk_path, target_name=LIB_NAME):
    """Verifies matching .so entries inside [apk_path] are stored uncompressed (ZIP_STORED) at 16 KB file offsets."""
    apk = pathlib.Path(apk_path)
    if not apk.is_file():
        return [f"{apk}: APK file does not exist"]
    problems = []
    matched = 0
    raw = apk.read_bytes()
    with zipfile.ZipFile(apk, "r") as zf:
        for info in zf.infolist():
            if not info.filename.startswith("lib/") or not info.filename.endswith(".so"):
                continue
            if target_name and not info.filename.endswith("/" + target_name):
                continue
            matched += 1
            if info.compress_type != zipfile.ZIP_STORED:
                problems.append(f"{info.filename}: compress_type={info.compress_type} (must be ZIP_STORED=0)")
            hdr_off = info.header_offset
            if hdr_off < 0 or hdr_off + 30 > len(raw) or raw[hdr_off:hdr_off + 4] != b"PK\x03\x04":
                problems.append(f"{info.filename}: invalid local ZIP header at offset {hdr_off}")
                continue
            fname_len, extra_len = struct.unpack_from("<HH", raw, hdr_off + 26)
            data_offset = hdr_off + 30 + fname_len + extra_len
            if data_offset % PAGE_ALIGN_16K != 0:
                problems.append(
                    f"{info.filename}: data offset 0x{data_offset:x} is not 16 KB aligned (mod 0x4000 = 0x{data_offset % PAGE_ALIGN_16K:x})"
                )
    if matched == 0:
        problems.append(f"{apk.name}: contains no lib/*/{target_name or '*.so'} entry")
    return problems


def main(argv=None):
    argv = sys.argv if argv is None else argv
    if len(argv) in (2, 3) and argv[1] == "--check":
        jni_dir = pathlib.Path(argv[2]) if len(argv) == 3 else DEFAULT_JNI_DIR
        if not jni_dir.is_dir():
            print(f"G15: JNI directory does not exist: {jni_dir}")
            return 2
        found = check_jni_dir(jni_dir)
        for p in found:
            print(f"  G15 {p}")
        print(f"G15: {'FAIL' if found else 'PASS'} {len(found)}")
        return 1 if found else 0
    if len(argv) == 3 and argv[1] == "--apk":
        apk = pathlib.Path(argv[2])
        if not apk.is_file():
            print(f"G15: APK file does not exist: {apk}")
            return 2
        found = check_apk_so_alignment(apk)
        for p in found:
            print(f"  G15 {p}")
        print(f"G15 APK: {'FAIL' if found else 'PASS'} {len(found)}")
        return 1 if found else 0
    print(__doc__)
    return 2


if __name__ == "__main__":
    sys.exit(main())
