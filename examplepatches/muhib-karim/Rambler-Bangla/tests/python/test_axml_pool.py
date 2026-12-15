#!/usr/bin/env python3
"""Unit tests for legacy/rename/axml_pool.py StringPool.rebuild length prefixes.

Needs only Python 3 (stdlib). Run with pytest or:
    python3 -m unittest discover -s tests/python -v
"""
import importlib.util
import os
import signal
import struct
import tempfile
import unittest
import zipfile

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
POOL = os.path.join(ROOT, "legacy", "rename", "axml_pool.py")
RENAME_APK = os.path.join(ROOT, "legacy", "rename", "rename_apk.py")

_spec = importlib.util.spec_from_file_location("axml_pool", POOL)
ap = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(ap)

_rename_spec = importlib.util.spec_from_file_location("rename_apk", RENAME_APK)
rename_apk = importlib.util.module_from_spec(_rename_spec)
_rename_spec.loader.exec_module(rename_apk)

ASTRAIL = "\U0001F3ACx"  # "🎬x": 2 code points, 3 UTF-16 code units


def build_pool(value, utf8):
    """Minimal one-string ResStringPool chunk; header_size 28, styles 0."""
    if utf8:
        raw = value.encode("utf-8")
        data = bytes([len(value), len(raw)]) + raw + b"\x00"
        flags = 0x100
    else:
        raw = value.encode("utf-16-le")
        data = struct.pack("<H", len(value)) + raw + b"\x00\x00"
        flags = 0
    while len(data) % 4:
        data += b"\x00"
    header_size = 28
    strings_start = header_size + 4
    size = strings_start + len(data)
    return (struct.pack("<HHI", 0x0001, header_size, size)
            + struct.pack("<IIIII", 1, 0, flags, strings_start, 0)
            + struct.pack("<I", 0) + data)


def stored_length(new_bytes):
    """Return the raw stored length prefix of the single entry after [0]=offset."""
    p = 28 + 4 + struct.unpack_from("<I", new_bytes, 28)[0]
    return new_bytes[p]


def build_styled_pool(strings, style_offsets, styles_data, utf8):
    """Build a ResStringPool chunk with style offsets and style span data."""
    data = bytearray()
    str_offsets = []
    for value in strings:
        str_offsets.append(len(data))
        u16_units = len(value.encode("utf-16-le")) // 2
        if utf8:
            raw = value.encode("utf-8")
            data += bytes([u16_units, len(raw)]) + raw + b"\x00"
        else:
            raw = value.encode("utf-16-le")
            data += struct.pack("<H", u16_units) + raw + b"\x00\x00"
    while len(data) % 4:
        data += b"\x00"
    header_size = 28
    string_count = len(strings)
    style_count = len(style_offsets)
    flags = 0x100 if utf8 else 0
    strings_start = header_size + 4 * string_count + 4 * style_count
    styles_start = strings_start + len(data) if style_count else 0
    size = strings_start + len(data) + len(styles_data)
    out = struct.pack("<HHI", 0x0001, header_size, size)
    out += struct.pack(
        "<IIIII", string_count, style_count, flags, strings_start, styles_start
    )
    out += struct.pack("<%dI" % string_count, *str_offsets)
    if style_count:
        out += struct.pack("<%dI" % style_count, *style_offsets)
    out += data
    out += styles_data
    return out


def build_minimal_arsc(trailing_chunks):
    """Build a minimal resources.arsc buffer with a ResTable header, pool, and trailing chunks."""
    pool = build_pool("x", utf8=True)
    header_size = 12
    total_size = header_size + len(pool) + len(trailing_chunks)
    table_header = struct.pack("<HHII", 0x0002, header_size, total_size, 1)
    return table_header + pool + trailing_chunks


class AstralLengthTests(unittest.TestCase):
    def check(self, utf8, original):
        pool = ap.StringPool(build_pool(original, utf8), 0)
        self.assertEqual(pool.strings, [original])
        rebuilt = pool.rebuild({0: ASTRAIL})
        got = stored_length(rebuilt)
        self.assertEqual(
            got, len(ASTRAIL.encode("utf-16-le")) // 2,
            "stored length prefix %d != utf-16 code-unit count %d (utf8=%s)"
            % (got, len(ASTRAIL.encode("utf-16-le")) // 2, utf8))

    def test_utf8_astral(self):
        self.check(utf8=True, original="a")

    def test_utf16_astral(self):
        self.check(utf8=False, original="a")


class BmpControlTests(unittest.TestCase):
    def check(self, utf8):
        pool = ap.StringPool(build_pool("ab", utf8), 0)
        self.assertEqual(pool.strings, ["ab"])
        rebuilt = pool.rebuild({0: "xyz"})
        self.assertEqual(stored_length(rebuilt), 3)

    def test_utf8_bmp(self):
        self.check(utf8=True)

    def test_utf16_bmp(self):
        self.check(utf8=False)


class StyledStringPoolTests(unittest.TestCase):
    def test_rebuild_preserves_style_offsets_and_strings_start(self):
        styles_data = (
            struct.pack("<I", 0xFFFFFFFF)
            + struct.pack("<IIII", 0, 0, 4, 0xFFFFFFFF)
            + struct.pack("<II", 0xFFFFFFFF, 0xFFFFFFFF)
        )
        style_offsets = (0, 4)
        original_strings = ["b", "hello world"]
        replacement = "hello rebuilt world"

        for utf8 in (True, False):
            chunk = build_styled_pool(original_strings, style_offsets, styles_data, utf8=utf8)
            for off in (0, 8):
                buf = (b"\x00" * off) + chunk
                rebuilt_direct = ap.StringPool(buf, off).rebuild({1: replacement})
                rebuilt_parsed = ap.StringPool(buf, off).parse_offsets(buf).rebuild({1: replacement})
                self.assertEqual(
                    rebuilt_direct,
                    rebuilt_parsed,
                    f"direct vs parse_offsets mismatch (utf8={utf8}, off={off})",
                )

                r_type, r_hsize, r_size = struct.unpack_from("<HHI", rebuilt_direct, 0)
                r_str_cnt, r_sty_cnt, r_flags, r_str_start, r_sty_start = struct.unpack_from(
                    "<IIIII", rebuilt_direct, 8
                )
                self.assertEqual(r_type, 0x0001)
                self.assertEqual(r_hsize, 28)
                self.assertEqual(r_size, len(rebuilt_direct))
                self.assertEqual(r_str_cnt, 2)
                self.assertEqual(r_sty_cnt, 2)
                self.assertEqual(r_flags, 0x100 if utf8 else 0)
                expected_strings_start = r_hsize + 4 * r_str_cnt + 4 * r_sty_cnt
                self.assertEqual(r_str_start, expected_strings_start)
                self.assertGreater(r_sty_start, r_str_start)
                self.assertEqual(r_sty_start % 4, 0)

                got_style_offsets = struct.unpack_from(
                    "<2I", rebuilt_direct, r_hsize + 4 * r_str_cnt
                )
                self.assertEqual(got_style_offsets, style_offsets)
                self.assertEqual(rebuilt_direct[r_sty_start:], styles_data)

                reparsed = ap.StringPool(rebuilt_direct, 0)
                self.assertEqual(reparsed.strings, ["b", replacement])
                self.assertEqual(reparsed.style_count, 2)
                self.assertEqual(reparsed.strings_start, expected_strings_start)
                self.assertEqual(reparsed.styles_start, r_sty_start)


class RewriteArscTests(unittest.TestCase):
    def test_rewrite_arsc_zero_size_chunk_does_not_hang(self):
        zero_chunk = struct.pack("<HHI", 0x0123, 8, 0) + b"\x00" * 8
        arsc = build_minimal_arsc(zero_chunk)

        def _timeout_handler(_signum, _frame):
            raise TimeoutError("rewrite_arsc infinite-looped on sz == 0 chunk")

        has_alarm = hasattr(signal, "SIGALRM")
        old_handler = None
        if has_alarm:
            old_handler = signal.signal(signal.SIGALRM, _timeout_handler)
            signal.alarm(2)
        try:
            try:
                new_bytes, changed = ap.rewrite_arsc(arsc, "com.old.pkg", "com.new.pkg")
            except ValueError:
                pass  # Cleanly rejected corrupt zero-size chunk.
            else:
                self.assertEqual(changed, 0)
                self.assertEqual(new_bytes, arsc)
        finally:
            if has_alarm:
                signal.alarm(0)
                signal.signal(signal.SIGALRM, old_handler)

    def test_rewrite_arsc_rewrites_package_name(self):
        old_pkg = "com.old.pkg"
        new_pkg = "com.new.pkg"
        name_field = old_pkg.encode("utf-16-le").ljust(256, b"\x00")
        pkg_chunk = struct.pack("<HHII", 0x0200, 288, 288, 0x7F) + name_field + (b"\x00" * 20)
        arsc = build_minimal_arsc(pkg_chunk)

        rebuilt, changed = ap.rewrite_arsc(arsc, old_pkg, new_pkg)
        self.assertEqual(changed, 1)
        self.assertEqual(len(rebuilt), len(arsc))
        pkg_off = len(arsc) - len(pkg_chunk)
        got_name = rebuilt[pkg_off + 12:pkg_off + 12 + 256].decode("utf-16-le").rstrip("\x00")
        self.assertEqual(got_name, new_pkg)


class RenameApkAlignmentTests(unittest.TestCase):
    def test_build_aligned_zip_aligns_so_entries_to_16kib(self):
        entries = [
            ("resources.arsc", b"ARSC" + b"\x00" * 13, zipfile.ZIP_STORED),
            ("classes.dex", b"dex\n035\x00" * 12, zipfile.ZIP_DEFLATED),
            ("lib/arm64-v8a/libfirst.so", b"\x7fELF" + b"\x01" * 77, zipfile.ZIP_STORED),
            ("lib/armeabi-v7a/libsecond.so", b"\x7fELF" + b"\x02" * 53, zipfile.ZIP_STORED),
            ("META-INF/CERT.RSA", b"stale-signature", zipfile.ZIP_DEFLATED),
        ]
        expected_kept = {name: payload for name, payload, _ in entries if not name.startswith("META-INF/")}

        with tempfile.TemporaryDirectory() as tmp:
            out_apk = os.path.join(tmp, "aligned.apk")
            rename_apk.build_aligned_zip(entries, out_apk)
            with open(out_apk, "rb") as fh:
                raw = fh.read()
            with zipfile.ZipFile(out_apk, "r") as zf:
                self.assertIsNone(zf.testzip())
                names = zf.namelist()
                self.assertNotIn("META-INF/CERT.RSA", names)
                self.assertEqual(set(names), set(expected_kept))
                for info in zf.infolist():
                    self.assertEqual(zf.read(info.filename), expected_kept[info.filename])
                    sig, _, _, _, _, _, _, _, _, fname_len, extra_len = struct.unpack_from(
                        "<IHHHHHIIIHH", raw, info.header_offset
                    )
                    self.assertEqual(sig, 0x04034B50)
                    data_offset = info.header_offset + 30 + fname_len + extra_len
                    if info.filename.endswith(".so"):
                        self.assertEqual(
                            data_offset % 16384,
                            0,
                            f"{info.filename} data offset {data_offset} is not 16 KiB aligned",
                        )
                    elif info.compress_type == zipfile.ZIP_STORED:
                        self.assertEqual(
                            data_offset % 4,
                            0,
                            f"{info.filename} data offset {data_offset} is not 4-byte aligned",
                        )


if __name__ == "__main__":
    unittest.main()
