"""Synthetic-only tests. No Google binary or decompiled content."""
import hashlib, struct, tempfile, unittest, zipfile
from pathlib import Path
import _test_support as ts

PATH = ts.ROOT / "scripts/find_personalization_flags.py"
scanner = ts.load_module("personalization_analysis", "scripts/find_personalization_flags.py")


def dex(strings):
    blob = bytearray(0x70 + 4 * len(strings)); blob[:8] = b"dex\n039\0"; struct.pack_into("<II", blob, 0x38, len(strings), 0x70)
    for i, value in enumerate(strings):
        raw = value.encode("utf-8"); assert len(raw) < 128
        struct.pack_into("<I", blob, 0x70 + 4 * i, len(blob)); blob.extend(bytes([len(value)]) + raw + b"\0")
    struct.pack_into("<III", blob, 0x20, len(blob), 0x70, 0x12345678)
    return bytes(blob)


class PersonalizationAnalysisTests(unittest.TestCase):
    def apk(self, members):
        temp = tempfile.TemporaryDirectory(); self.addCleanup(temp.cleanup)
        path = Path(temp.name) / "synthetic.apk"
        with zipfile.ZipFile(path, "w") as archive:
            for name, value in members.items(): archive.writestr(name, value)
        return str(path)

    def test_string_table(self): self.assertEqual(scanner.parse_dex_strings(dex(["hello", "world"])), ["hello", "world"])

    def test_ui_and_candidate_are_separate(self):
        res = scanner.scan_dex("classes.dex", dex(["Contact names", "test_contact_names_enabled"]))
        self.assertEqual((len(res["ui_hits"]), len(res["key_candidates"])), (1, 1))

    def test_no_match_is_valid_report_not_feature_absence(self):
        r = scanner.scan_apk(self.apk({"classes.dex": dex(["unrelated"])}))
        self.assertEqual(r["results"][0]["ui_hits"], []); self.assertIn("No hits do not prove absence", r["note"])

    def test_multidex_and_input_hash(self):
        p = self.apk({"classes.dex": dex([]), "classes2.dex": dex(["Voice correction list"])}); r = scanner.scan_apk(p)
        self.assertEqual((len(r["dex_scanned"]), r["apk_sha256"]), (2, hashlib.sha256(Path(p).read_bytes()).hexdigest()))

    def test_resource_utf8_and_utf16_leads(self):
        p = self.apk({"classes.dex": dex([]), "resources.arsc": b"Contact names" + "Clear all collected words".encode("utf-16le")})
        self.assertEqual(len(scanner.scan_apk(p)["resource_ui_hits"]), 2)

    def test_invalid_zip(self): self.assertRaises(ValueError, scanner.scan_apk, str(PATH))
    def test_no_dex(self): self.assertRaises(LookupError, scanner.scan_apk, self.apk({"manifest.txt": b"fixture"}))
    def test_invalid_dex(self): self.assertRaises(ValueError, scanner.parse_dex_strings, b"not dex")

    def test_unsupported_version(self):
        b = bytearray(dex([])); b[4:7] = b"041"; self.assertRaises(ValueError, scanner.parse_dex_strings, b)

    def test_inconsistent_size(self):
        b = bytearray(dex([])); struct.pack_into("<I", b, 0x20, 9999); self.assertRaises(ValueError, scanner.parse_dex_strings, b)

    def test_string_table_overrun(self):
        b = bytearray(dex([])); struct.pack_into("<I", b, 0x38, 100); self.assertRaises(ValueError, scanner.parse_dex_strings, b)

    def test_string_offset_into_header(self):
        b = bytearray(dex(["x"])); struct.pack_into("<I", b, 0x70, 8); self.assertRaises(ValueError, scanner.parse_dex_strings, b)

    def test_unterminated_string(self):
        b = bytearray(dex(["x"])); b[-1] = 1; self.assertRaises(ValueError, scanner.parse_dex_strings, b)

    def test_uleb_overflow(self): self.assertRaises(ValueError, scanner._uleb128, b"\xff\xff\xff\xff\x10", 0)

    def test_cli_malformed_second_dex_writes_no_report(self):
        self.assertEqual(ts.run_inproc(scanner.main, ["scanner", self.apk({"classes.dex": dex(["Contact names"]), "classes2.dex": b"bad"})])[:2], (2, ""))
