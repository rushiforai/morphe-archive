import pathlib
import struct
import sys
import tempfile
import unittest
import zlib

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import native_lib  # noqa: E402


def make_synthetic_elf64(
    machine=native_lib.EM_AARCH64,
    elf_class=native_lib.ELFCLASS64,
    e_type=native_lib.ET_DYN,
    p_align=0x4000,
    symbols=tuple(sorted(native_lib.REQUIRED_JNI_SYMBOLS)),
    extra_bytes=b"",
    undef_symbol=False,
):
    """Builds a minimal valid 64-bit little-endian ELF shared object with PT_LOAD and .dynsym/.dynstr."""
    ehdr_size = 64
    phdr_size = 56
    phnum = 1 if p_align is not None else 0
    phoff = ehdr_size if phnum else 0

    strtab = bytearray(b"\x00")
    sym_offsets = []
    for sym in symbols:
        sym_offsets.append(len(strtab))
        strtab.extend(sym.encode("utf-8") + b"\x00")
    if extra_bytes:
        strtab.extend(extra_bytes + b"\x00")
    while len(strtab) % 8 != 0:
        strtab.append(0)

    dynsym = bytearray(24)  # null symbol 0
    for name_off in sym_offsets:
        st_info = (native_lib.STB_GLOBAL << 4) | 2  # STT_FUNC
        shndx = native_lib.SHN_UNDEF if undef_symbol else 1
        dynsym.extend(struct.pack("<IBBHQQ", name_off, st_info, native_lib.STV_DEFAULT, shndx, 0x1000, 16))

    body_off = ehdr_size + phnum * phdr_size
    dynsym_off = body_off
    strtab_off = dynsym_off + len(dynsym)
    shoff = strtab_off + len(strtab)

    shdrs = bytearray()
    # [0] SHT_NULL
    shdrs.extend(b"\x00" * 64)
    # [1] .text placeholder (SHT_PROGBITS = 1)
    shdrs.extend(struct.pack("<IIQQQQIIQQ", 0, 1, 6, 0x1000, body_off, 16, 0, 0, 16, 0))
    # [2] .dynstr (SHT_STRTAB = 3)
    shdrs.extend(struct.pack("<IIQQQQIIQQ", 0, 3, 2, 0, strtab_off, len(strtab), 0, 0, 1, 0))
    # [3] .dynsym (SHT_DYNSYM = 11, sh_link = 2)
    shdrs.extend(struct.pack("<IIQQQQIIQQ", 0, native_lib.SHT_DYNSYM, 2, 0, dynsym_off, len(dynsym), 2, 1, 8, 24))

    ident = bytearray(16)
    ident[0:4] = native_lib.ELF_MAGIC
    ident[4] = elf_class
    ident[5] = native_lib.ELFDATA2LSB
    ident[6] = 1

    ehdr = bytes(ident) + struct.pack(
        "<HHIQQQIHHHHHH",
        e_type,
        machine,
        1,
        0,
        phoff,
        shoff,
        0,
        ehdr_size,
        phdr_size,
        phnum,
        64,
        4,
        0,
    )
    phdrs = b""
    if phnum:
        total_len = shoff + len(shdrs)
        phdrs = struct.pack("<IIQQQQQQ", native_lib.PT_LOAD, 5, 0, 0, 0, total_len, total_len, p_align)

    return ehdr + phdrs + bytes(dynsym) + bytes(strtab) + bytes(shdrs)


def make_zip_with_so(entry_name, payload, stored=True, align_16k=True):
    """Creates a valid single-entry ZIP file with exact control over compression and data offset alignment."""
    fname = entry_name.encode("utf-8")
    crc = zlib.crc32(payload) & 0xFFFFFFFF
    if stored:
        method = 0
        comp = payload
    else:
        method = 8
        c = zlib.compressobj(6, zlib.DEFLATED, -zlib.MAX_WBITS)
        comp = c.compress(payload) + c.flush()

    base_end = 30 + len(fname)
    if align_16k:
        rem = base_end % native_lib.PAGE_ALIGN_16K
        extra_len = 0 if rem == 0 else (native_lib.PAGE_ALIGN_16K - rem)
    else:
        extra_len = 5
    extra = b"\x00" * extra_len

    lfh = struct.pack(
        "<4sHHHHHIIIHH",
        b"PK\x03\x04",
        20,
        0,
        method,
        0,
        0,
        crc,
        len(comp),
        len(payload),
        len(fname),
        len(extra),
    ) + fname + extra

    cd_off = len(lfh) + len(comp)
    cdfh = struct.pack(
        "<4sHHHHHHIIIHHHHHII",
        b"PK\x01\x02",
        20,
        20,
        0,
        method,
        0,
        0,
        crc,
        len(comp),
        len(payload),
        len(fname),
        0,
        0,
        0,
        0,
        0,
        0,
    ) + fname

    eocd = struct.pack(
        "<4sHHHHIIH",
        b"PK\x05\x06",
        0,
        0,
        1,
        1,
        len(cdfh),
        cd_off,
        0,
    )
    return lfh + comp + cdfh + eocd


class NativeLibGateTest(unittest.TestCase):
    def test_shipped_jni_libraries_pass_all_g15_checks(self):
        self.assertEqual([], native_lib.check_jni_dir())
        self.assertEqual(0, native_lib.main(["native_lib.py", "--check"]))

    def test_synthetic_valid_elf_passes_and_faults_are_caught(self):
        good = make_synthetic_elf64()
        self.assertEqual([], native_lib.check_elf_bytes("arm64-v8a/libviolatv_asr.so", good, native_lib.EM_AARCH64))

        # Not ELF
        self.assertTrue(native_lib.check_elf_bytes("bad", b"not-an-elf", native_lib.EM_AARCH64))

        # 32-bit ELF rejected
        elf32 = make_synthetic_elf64(elf_class=1)
        self.assertTrue(any("64-bit" in p for p in native_lib.check_elf_bytes("bad", elf32, native_lib.EM_AARCH64)))

        # Wrong architecture rejected
        wrong_arch = make_synthetic_elf64(machine=native_lib.EM_X86_64)
        self.assertTrue(any("e_machine" in p for p in native_lib.check_elf_bytes("arm", wrong_arch, native_lib.EM_AARCH64)))

        # 4 KB PT_LOAD alignment rejected (must be >= 16 KB)
        align_4k = make_synthetic_elf64(p_align=0x1000)
        self.assertTrue(any("p_align" in p for p in native_lib.check_elf_bytes("arm", align_4k, native_lib.EM_AARCH64)))

        # Leaked Windows drive/user host paths rejected
        leaked_d = make_synthetic_elf64(extra_bytes=b"D:" + b"/src_tree/transcribe.cpp/src/x.cpp")
        self.assertTrue(any("host path" in p for p in native_lib.check_elf_bytes("arm", leaked_d, native_lib.EM_AARCH64)))
        leaked_c = make_synthetic_elf64(extra_bytes=b"C:" + b"\\Users" + b"\\builder\\ndk\\foo.cpp")
        self.assertTrue(any("host path" in p for p in native_lib.check_elf_bytes("arm", leaked_c, native_lib.EM_AARCH64)))

        # Missing Silero VAD JNI symbol rejected
        without_vad = sorted(native_lib.REQUIRED_JNI_SYMBOLS - {native_lib.JNI_PREFIX + "nativeVadFeed"})
        missing_sym = make_synthetic_elf64(symbols=without_vad)
        self.assertTrue(any("nativeVadFeed" in p for p in native_lib.check_elf_bytes("arm", missing_sym, native_lib.EM_AARCH64)))

        # Undefined (imported, not exported) JNI symbol rejected
        undef_sym = make_synthetic_elf64(undef_symbol=True)
        self.assertTrue(any("missing exported JNI" in p for p in native_lib.check_elf_bytes("arm", undef_sym, native_lib.EM_AARCH64)))

        # Leaked internal non-JNI global symbol rejected
        leaked_sym = make_synthetic_elf64(symbols=tuple(sorted(native_lib.REQUIRED_JNI_SYMBOLS)) + ("transcribe_open",))
        self.assertTrue(any("non-JNI exported symbol" in p for p in native_lib.check_elf_bytes("arm", leaked_sym, native_lib.EM_AARCH64)))

        # Corrupted ELF section table boundaries (out-of-range sh_link, truncated strtab, out-of-range st_name) handled without IndexError
        bad_shlink = bytearray(good)
        shoff = struct.unpack_from("<Q", bad_shlink, 40)[0]
        struct.pack_into("<I", bad_shlink, shoff + 3 * 64 + 40, 4)  # sh_link == len(sections) == 4
        self.assertEqual(set(), native_lib.exported_dynsym_names(bytes(bad_shlink)))

        bad_strsize = bytearray(good)
        struct.pack_into("<Q", bad_strsize, shoff + 2 * 64 + 32, len(bad_strsize))  # str_off + str_size > len(data)
        self.assertEqual(set(), native_lib.exported_dynsym_names(bytes(bad_strsize)))

        bad_stname = bytearray(good)
        dynsym_off = struct.unpack_from("<Q", bad_stname, shoff + 3 * 64 + 24)[0]
        strtab_len = struct.unpack_from("<Q", bad_stname, shoff + 2 * 64 + 32)[0]
        struct.pack_into("<I", bad_stname, dynsym_off + 24, strtab_len)  # st_name == len(strtab)
        self.assertLess(len(native_lib.exported_dynsym_names(bytes(bad_stname))), len(native_lib.REQUIRED_JNI_SYMBOLS))

    def test_missing_directory_or_missing_abi_fails(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            self.assertEqual(2, native_lib.main(["native_lib.py", "--check", str(root / "nonexistent")]))
            self.assertEqual(1, native_lib.main(["native_lib.py", "--check", str(root)]))

            (root / "arm64-v8a").mkdir()
            (root / "x86_64").mkdir()
            (root / "arm64-v8a" / native_lib.LIB_NAME).write_bytes(make_synthetic_elf64(machine=native_lib.EM_AARCH64))
            (root / "x86_64" / native_lib.LIB_NAME).write_bytes(make_synthetic_elf64(machine=native_lib.EM_X86_64))
            self.assertEqual(0, native_lib.main(["native_lib.py", "--check", str(root)]))

    def test_apk_stored_and_16k_offset_alignment_helper(self):
        payload = make_synthetic_elf64()
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            good_apk = root / "good.apk"
            good_apk.write_bytes(make_zip_with_so("lib/arm64-v8a/libviolatv_asr.so", payload, stored=True, align_16k=True))
            self.assertEqual([], native_lib.check_apk_so_alignment(good_apk))
            self.assertEqual(0, native_lib.main(["native_lib.py", "--apk", str(good_apk)]))

            deflated_apk = root / "deflated.apk"
            deflated_apk.write_bytes(make_zip_with_so("lib/arm64-v8a/libviolatv_asr.so", payload, stored=False, align_16k=True))
            self.assertTrue(any("ZIP_STORED" in p for p in native_lib.check_apk_so_alignment(deflated_apk)))
            self.assertEqual(1, native_lib.main(["native_lib.py", "--apk", str(deflated_apk)]))

            unaligned_apk = root / "unaligned.apk"
            unaligned_apk.write_bytes(make_zip_with_so("lib/arm64-v8a/libviolatv_asr.so", payload, stored=True, align_16k=False))
            self.assertTrue(any("not 16 KB aligned" in p for p in native_lib.check_apk_so_alignment(unaligned_apk)))

            empty_apk = root / "empty.apk"
            empty_apk.write_bytes(make_zip_with_so("classes.dex", b"dex", stored=True, align_16k=False))
            self.assertTrue(any("contains no" in p for p in native_lib.check_apk_so_alignment(empty_apk)))

            self.assertEqual(2, native_lib.main(["native_lib.py", "--apk", str(root / "missing.apk")]))
            self.assertEqual(2, native_lib.main(["native_lib.py"]))


if __name__ == "__main__":
    unittest.main()
