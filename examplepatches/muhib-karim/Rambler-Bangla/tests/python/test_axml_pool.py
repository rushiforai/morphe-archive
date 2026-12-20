#!/usr/bin/env python3
"""Unit tests for legacy/rename/axml_pool.py StringPool.rebuild length prefixes."""
import os, signal, struct, tempfile, unittest, zipfile
import _test_support as ts

ap = ts.load_module("axml_pool", "legacy/rename/axml_pool.py")
rename_apk = ts.load_module("rename_apk", "legacy/rename/rename_apk.py")
ASTRAIL = "\U0001F3ACx"


def build_pool(value, utf8):
    data = (bytes([len(value), len(value.encode("utf-8"))]) + value.encode("utf-8") + b"\x00") if utf8 else (struct.pack("<H", len(value)) + value.encode("utf-16-le") + b"\x00\x00")
    data += b"\x00" * ((-len(data)) % 4)
    return struct.pack("<HHI", 0x0001, 28, 32 + len(data)) + struct.pack("<IIIII", 1, 0, 0x100 if utf8 else 0, 32, 0) + struct.pack("<I", 0) + data


stored_length = lambda nb: nb[32 + struct.unpack_from("<I", nb, 28)[0]]


def build_styled_pool(strings, style_offsets, styles_data, utf8):
    data, str_offsets = bytearray(), []
    for value in strings:
        str_offsets.append(len(data)); u16 = len(value.encode("utf-16-le")) // 2
        if utf8: raw = value.encode("utf-8"); data += bytes([u16, len(raw)]) + raw + b"\x00"
        else: data += struct.pack("<H", u16) + value.encode("utf-16-le") + b"\x00\x00"
    data += b"\x00" * ((-len(data)) % 4)
    sc, yc = len(strings), len(style_offsets); sstart = 28 + 4 * sc + 4 * yc; ystart = sstart + len(data) if yc else 0
    out = struct.pack("<HHI", 0x0001, 28, sstart + len(data) + len(styles_data)) + struct.pack("<IIIII", sc, yc, 0x100 if utf8 else 0, sstart, ystart) + struct.pack(f"<{sc}I", *str_offsets)
    if yc: out += struct.pack(f"<{yc}I", *style_offsets)
    return out + data + styles_data


def build_minimal_arsc(trailing_chunks):
    pool = build_pool("x", True)
    return struct.pack("<HHII", 0x0002, 12, 12 + len(pool) + len(trailing_chunks), 1) + pool + trailing_chunks


class AstralLengthTests(unittest.TestCase):
    def check(self, utf8, original):
        pool = ap.StringPool(build_pool(original, utf8), 0); self.assertEqual(pool.strings, [original])
        self.assertEqual(stored_length(pool.rebuild({0: ASTRAIL})), len(ASTRAIL.encode("utf-16-le")) // 2)
    def test_utf8_astral(self): self.check(True, "a")
    def test_utf16_astral(self): self.check(False, "a")


class BmpControlTests(unittest.TestCase):
    def check(self, utf8):
        pool = ap.StringPool(build_pool("ab", utf8), 0); self.assertEqual(pool.strings, ["ab"])
        self.assertEqual(stored_length(pool.rebuild({0: "xyz"})), 3)
    def test_utf8_bmp(self): self.check(True)
    def test_utf16_bmp(self): self.check(False)


class StyledStringPoolTests(unittest.TestCase):
    def test_rebuild_preserves_style_offsets_and_strings_start(self):
        styles_data = struct.pack("<I", 0xFFFFFFFF) + struct.pack("<IIII", 0, 0, 4, 0xFFFFFFFF) + struct.pack("<II", 0xFFFFFFFF, 0xFFFFFFFF)
        style_offsets, orig, replacement = (0, 4), ["b", "hello world"], "hello rebuilt world"
        for utf8 in (True, False):
            chunk = build_styled_pool(orig, style_offsets, styles_data, utf8=utf8)
            for off in (0, 8):
                buf = (b"\x00" * off) + chunk
                rebuilt = ap.StringPool(buf, off).rebuild({1: replacement})
                self.assertEqual(rebuilt, ap.StringPool(buf, off).parse_offsets(buf).rebuild({1: replacement}))
                r_type, r_hsize, r_size = struct.unpack_from("<HHI", rebuilt, 0)
                r_sc, r_yc, r_flags, r_sstart, r_ystart = struct.unpack_from("<IIIII", rebuilt, 8)
                self.assertEqual((r_type, r_hsize, r_size, r_sc, r_yc, r_flags), (0x0001, 28, len(rebuilt), 2, 2, 0x100 if utf8 else 0))
                exp_sstart = r_hsize + 4 * r_sc + 4 * r_yc
                self.assertEqual(r_sstart, exp_sstart); self.assertGreater(r_ystart, r_sstart); self.assertEqual(r_ystart % 4, 0)
                self.assertEqual(struct.unpack_from("<2I", rebuilt, r_hsize + 4 * r_sc), style_offsets)
                self.assertEqual(rebuilt[r_ystart:], styles_data)
                reparsed = ap.StringPool(rebuilt, 0)
                self.assertEqual((reparsed.strings, reparsed.style_count, reparsed.strings_start, reparsed.styles_start), (["b", replacement], 2, exp_sstart, r_ystart))


class RewriteArscTests(unittest.TestCase):
    def test_rewrite_arsc_zero_size_chunk_does_not_hang(self):
        arsc = build_minimal_arsc(struct.pack("<HHI", 0x0123, 8, 0) + b"\x00" * 8)
        has_alarm = hasattr(signal, "SIGALRM")
        old_h = signal.signal(signal.SIGALRM, lambda *_: (_ for _ in ()).throw(TimeoutError("rewrite_arsc hung"))) if has_alarm else None
        if has_alarm: signal.alarm(2)
        try:
            try: new_bytes, changed = ap.rewrite_arsc(arsc, "com.old.pkg", "com.new.pkg")
            except ValueError: pass
            else: self.assertEqual((changed, new_bytes), (0, arsc))
        finally:
            if has_alarm: signal.alarm(0); signal.signal(signal.SIGALRM, old_h)

    def test_rewrite_arsc_rewrites_package_name(self):
        old_pkg, new_pkg = "com.old.pkg", "com.new.pkg"
        pkg_chunk = struct.pack("<HHII", 0x0200, 288, 288, 0x7F) + old_pkg.encode("utf-16-le").ljust(256, b"\x00") + (b"\x00" * 20)
        arsc = build_minimal_arsc(pkg_chunk); rebuilt, changed = ap.rewrite_arsc(arsc, old_pkg, new_pkg)
        self.assertEqual((changed, len(rebuilt)), (1, len(arsc)))
        pkg_off = len(arsc) - len(pkg_chunk)
        self.assertEqual(rebuilt[pkg_off + 12 : pkg_off + 268].decode("utf-16-le").rstrip("\x00"), new_pkg)


class RenameApkAlignmentTests(unittest.TestCase):
    def test_build_aligned_zip_aligns_so_entries_to_16kib(self):
        entries = [("resources.arsc", b"ARSC" + b"\x00" * 13, zipfile.ZIP_STORED), ("classes.dex", b"dex\n035\x00" * 12, zipfile.ZIP_DEFLATED),
                   ("lib/arm64-v8a/libfirst.so", b"\x7fELF" + b"\x01" * 77, zipfile.ZIP_STORED), ("lib/armeabi-v7a/libsecond.so", b"\x7fELF" + b"\x02" * 53, zipfile.ZIP_STORED),
                   ("META-INF/CERT.RSA", b"stale-signature", zipfile.ZIP_DEFLATED)]
        kept = {n: p for n, p, _ in entries if not n.startswith("META-INF/")}
        with tempfile.TemporaryDirectory() as tmp:
            out_apk = os.path.join(tmp, "aligned.apk"); rename_apk.build_aligned_zip(entries, out_apk)
            with open(out_apk, "rb") as fh: raw = fh.read()
            with zipfile.ZipFile(out_apk, "r") as zf:
                self.assertIsNone(zf.testzip()); self.assertNotIn("META-INF/CERT.RSA", zf.namelist()); self.assertEqual(set(zf.namelist()), set(kept))
                for info in zf.infolist():
                    self.assertEqual(zf.read(info.filename), kept[info.filename])
                    sig, _, _, _, _, _, _, _, _, fl, el = struct.unpack_from("<IHHHHHIIIHH", raw, info.header_offset)
                    self.assertEqual(sig, 0x04034B50); off = info.header_offset + 30 + fl + el
                    if info.filename.endswith(".so"): self.assertEqual(off % 16384, 0)
                    elif info.compress_type == zipfile.ZIP_STORED: self.assertEqual(off % 4, 0)


if __name__ == "__main__":
    unittest.main()
