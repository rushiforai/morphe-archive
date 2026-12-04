"""StringPool wire-format fixtures; no APKs or optional parser dependencies."""
import unittest

from compare_apk_resources import decode_android_pool_string


def utf8_record(payload, units):
    def length(value):
        if value < 0x80:
            return bytes((value,))
        return bytes(((value >> 8) | 0x80, value & 0xFF))

    return length(units) + length(len(payload)) + payload + b"\0"


def utf16_record(payload, units):
    if units < 0x8000:
        prefix = units.to_bytes(2, "little")
    else:
        prefix = ((units >> 16) | 0x8000).to_bytes(2, "little") + (units & 0xFFFF).to_bytes(2, "little")
    return prefix + payload + b"\0\0"


class AndroidResourceStringTests(unittest.TestCase):
    def test_real_whoosh_wire_records_have_identical_utf16_units(self):
        # Independent literal bytes from the two APK StringPools. Neither record
        # is generated through the decoder or through a CESU-8 encoder fixture.
        original = bytes.fromhex("0913d09fd180d0b8d0b2d0b5d18220eda0bdedb18b00")
        merged = bytes.fromhex("0911d09fd180d0b8d0b2d0b5d18220f09f918b00")
        expected_units = bytes.fromhex("1f044004380432043504420420003dd84bdc")
        before = decode_android_pool_string(original, 0, utf8=True)
        after = decode_android_pool_string(merged, 0, utf8=True)
        self.assertEqual(before, after)
        self.assertEqual(before.encode("utf-16-le"), expected_units)
        self.assertEqual(after.encode("utf-16-le"), expected_units)

    def test_supplementary_range_endpoints_and_mixed_representations(self):
        # A, U+10000 (CESU pair), B, U+10FFFF (standard UTF-8).
        mixed = bytes.fromhex("41eda080edb08042f48fbfbf")
        expected = "A\U00010000B\U0010ffff"
        self.assertEqual(decode_android_pool_string(utf8_record(mixed, 6), 0, utf8=True), expected)
        self.assertEqual(decode_android_pool_string(utf16_record(expected.encode("utf-16-le"), 6), 0, utf8=False), expected)

    def test_no_unicode_normalization_is_applied(self):
        composed = decode_android_pool_string(utf8_record(b"\xc3\xa9", 1), 0, utf8=True)
        decomposed = decode_android_pool_string(utf8_record(b"e\xcc\x81", 2), 0, utf8=True)
        self.assertNotEqual(composed, decomposed)

    def test_length_bounded_embedded_nul_is_preserved(self):
        self.assertEqual(decode_android_pool_string(bytes.fromhex("030341004200"), 0, utf8=True), "A\0B")
        self.assertEqual(decode_android_pool_string(bytes.fromhex("03004100000042000000"), 0, utf8=False), "A\0B")

    def test_dex_modified_utf8_nul_is_not_accepted_as_resource_utf8(self):
        with self.assertRaises(UnicodeDecodeError):
            decode_android_pool_string(bytes.fromhex("0102c08000"), 0, utf8=True)

    def test_invalid_utf8_is_rejected_without_replacement(self):
        for payload in (b"\x80", b"\xc1\xbf", b"\xc2", b"\xe2\x28\xa1", b"\xe0\x80\x80",
                        b"\xf0\x80\x80\x80", b"\xf4\x90\x80\x80", b"\xf5\x80\x80\x80"):
            with self.subTest(payload=payload.hex()), self.assertRaises(UnicodeDecodeError):
                decode_android_pool_string(utf8_record(payload, 1), 0, utf8=True)

    def test_unpaired_or_out_of_order_surrogates_are_rejected(self):
        for payload, units in ((bytes.fromhex("eda080"), 1), (bytes.fromhex("edb080"), 1),
                               (bytes.fromhex("edb080eda080"), 2), (bytes.fromhex("eda08041edb080"), 3)):
            with self.subTest(payload=payload.hex()), self.assertRaises(UnicodeDecodeError):
                decode_android_pool_string(utf8_record(payload, units), 0, utf8=True)
        with self.assertRaises(UnicodeDecodeError):
            decode_android_pool_string(bytes.fromhex("010000d80000"), 0, utf8=False)

    def test_utf16_unit_length_is_checked_instead_of_python_character_count(self):
        payload = bytes.fromhex("f09f918b")
        self.assertEqual(decode_android_pool_string(utf8_record(payload, 2), 0, utf8=True), "\U0001f44b")
        for wrong_length in (0, 1, 3):
            with self.subTest(units=wrong_length), self.assertRaisesRegex(ValueError, "code-unit count"):
                decode_android_pool_string(utf8_record(payload, wrong_length), 0, utf8=True)

    def test_required_terminators_and_data_bounds_are_checked(self):
        for record, utf8 in ((b"\x01\x01A", True), (b"\x01\x01A\x01", True),
                             (b"\x01\x05A\0", True), (b"\x01\0A\0", False),
                             (b"\x01\0A\0\x01\0", False), (b"\x02\0A\0\0\0", False)):
            with self.subTest(record=record.hex()), self.assertRaises(ValueError):
                decode_android_pool_string(record, 0, utf8=utf8)

    def test_truncated_length_prefixes_and_negative_offsets_are_rejected(self):
        for record, utf8 in ((b"", True), (b"\x80", True), (b"\0\x80", True),
                             (b"\0", False), (b"\0\x80\0", False)):
            with self.subTest(record=record.hex()), self.assertRaises(ValueError):
                decode_android_pool_string(record, 0, utf8=utf8)
        with self.assertRaises(ValueError):
            decode_android_pool_string(b"\0\0\0", -1, utf8=True)

    def test_both_extended_length_prefix_formats(self):
        text8 = "A" * 128
        self.assertEqual(decode_android_pool_string(utf8_record(text8.encode(), 128), 0, utf8=True), text8)
        text16 = "B" * 32768
        self.assertEqual(decode_android_pool_string(utf16_record(text16.encode("utf-16-le"), 32768), 0, utf8=False), text16)

    def test_literal_replacement_character_remains_a_real_value(self):
        self.assertEqual(decode_android_pool_string(bytes.fromhex("0103efbfbd00"), 0, utf8=True), "\ufffd")

    def test_empty_strings_and_nonzero_pool_offsets(self):
        self.assertEqual(decode_android_pool_string(b"\0\0\0", 0, utf8=True), "")
        self.assertEqual(decode_android_pool_string(b"\0\0\0\0", 0, utf8=False), "")
        self.assertEqual(decode_android_pool_string(b"prefix" + bytes.fromhex("01014100") + b"suffix", 6, utf8=True), "A")


if __name__ == "__main__":
    unittest.main()
