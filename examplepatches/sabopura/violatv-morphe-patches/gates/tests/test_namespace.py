import struct
import sys
import pathlib
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import namespace  # noqa: E402


def minimal_dex(descriptors):
    """A dex holding only what the gate reads: the header, string ids, type ids and class defs."""
    header_size = 0x70
    count = len(descriptors)
    string_ids_off = header_size
    type_ids_off = string_ids_off + 4 * count
    class_defs_off = type_ids_off + 4 * count
    data_off = class_defs_off + 32 * count
    data = bytearray()
    string_offsets = []
    for d in descriptors:
        encoded = d.encode()
        assert len(encoded) < 0x80
        string_offsets.append(data_off + len(data))
        data += bytes([len(d)]) + encoded + b"\0"
    dex = bytearray(data_off) + data
    dex[0:8] = b"dex\n035\0"
    struct.pack_into("<II", dex, 0x38, count, string_ids_off)
    struct.pack_into("<II", dex, 0x40, count, type_ids_off)
    struct.pack_into("<II", dex, 0x60, count, class_defs_off)
    for i in range(count):
        struct.pack_into("<I", dex, string_ids_off + 4 * i, string_offsets[i])
        struct.pack_into("<I", dex, type_ids_off + 4 * i, i)
        struct.pack_into("<I", dex, class_defs_off + 32 * i, i)
    return bytes(dex)


class NamespaceGate(unittest.TestCase):
    def test_reads_every_class(self):
        dex = minimal_dex(["Lio/github/sabopura/violatv/core/Applied;", "Lkotlin/Pair;"])
        self.assertEqual(namespace.class_descriptors(dex),
                         ["Lio/github/sabopura/violatv/core/Applied;", "Lkotlin/Pair;"])

    def test_own_classes_pass(self):
        dex = minimal_dex(["Lio/github/sabopura/violatv/core/Applied;"])
        self.assertEqual(namespace.foreign_classes(dex), [])

    def test_library_classes_fail(self):
        dex = minimal_dex(["Lio/github/sabopura/violatv/core/Applied;", "Lkotlin/Pair;", "Landroidx/core/A;"])
        self.assertEqual(namespace.foreign_classes(dex), ["Landroidx/core/A;", "Lkotlin/Pair;"])

    def test_a_lookalike_package_fails(self):
        dex = minimal_dex(["Lio/github/sabopura/violatvx/A;"])
        self.assertEqual(namespace.foreign_classes(dex), ["Lio/github/sabopura/violatvx/A;"])


if __name__ == "__main__":
    unittest.main()
