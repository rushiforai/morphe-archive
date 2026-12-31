import io
import pathlib
import struct
import sys
import tempfile
import unittest
import zipfile
from contextlib import redirect_stdout

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import view_names  # noqa: E402


def pool(strings, utf8=True):
    """A string pool chunk of [strings]."""
    data = bytearray()
    offsets = []
    for text in strings:
        offsets.append(len(data))
        if utf8:
            encoded = text.encode("utf-8")
            data += bytes([len(text), len(encoded)]) + encoded + b"\0"
        else:
            data += struct.pack("<H", len(text)) + text.encode("utf-16-le") + b"\0\0"
    while len(data) % 4:
        data += b"\0"
    header = 28
    start = header + 4 * len(strings)
    chunk = struct.pack("<HHIIIIII", 0x0001, header, start + len(data), len(strings), 0, 0x100 if utf8 else 0, start, 0)
    return chunk + b"".join(struct.pack("<I", o) for o in offsets) + bytes(data)


def type_chunk(type_id, keys, flags=0, compact=False):
    """A type chunk whose entries have [keys] (None: no entry), offsets laid out as [flags] says."""
    entries = bytearray()
    offsets = []
    for key in keys:
        if key is None:
            offsets.append(None)
            continue
        offsets.append(len(entries))
        entries += struct.pack("<HHI", key, 0x0008, 0) if compact else struct.pack("<HHIHBBI", 8, 0, key, 8, 0, 0x10, 0)
    if flags & 0x01:
        table = b"".join(struct.pack("<HH", i, o // 4) for i, o in enumerate(offsets) if o is not None)
        count = sum(o is not None for o in offsets)
    elif flags & 0x02:
        table = b"".join(struct.pack("<H", 0xFFFF if o is None else o // 4) for o in offsets)
        count = len(offsets)
    else:
        table = b"".join(struct.pack("<I", 0xFFFFFFFF if o is None else o) for o in offsets)
        count = len(offsets)
    while len(table) % 4:
        table += b"\0"
    header = 20 + 64  # the type's header and a config
    start = header + len(table)
    head = struct.pack("<HHIBBHII", 0x0201, header, start + len(entries), type_id, flags, 0, count, start) + bytes(64)
    return head + table + bytes(entries)


def arsc(types, keys, chunks, utf8=True):
    type_pool = pool(types, utf8)
    key_pool = pool(keys, utf8)
    header = 288
    body = type_pool + key_pool + b"".join(chunks)
    package = struct.pack("<HHII", 0x0200, header, header + len(body), 0x7F) + bytes(256)
    package += struct.pack("<IIIII", header, len(types), header + len(type_pool), len(keys), 0)
    package += body
    return struct.pack("<HHII", 0x0002, 12, 12 + len(package), 1) + package


class ViewNamesGate(unittest.TestCase):
    def test_reads_the_ids_whatever_the_layout(self):
        types = ["attr", "id"]
        keys = ["colour", "alpha", "beta", "gamma"]
        for flags, compact, utf8 in [(0, False, True), (0x02, False, False), (0x01, True, True)]:
            table = arsc(types, keys, [type_chunk(1, [0]), type_chunk(2, [1, None, 3], flags, compact)], utf8)
            self.assertEqual(view_names.ids(table), {"alpha", "gamma"}, (flags, compact, utf8))

    def test_reads_the_names_each_named_views_hides(self):
        with tempfile.TemporaryDirectory() as folder:
            source = pathlib.Path(folder)
            (source / "A.java").write_text('static final String[] VIEWS = {"a_view", "b_view"};\n'
                                           'static final NamedViews HIDDEN = new NamedViews(VIEWS);\n', encoding="utf-8")
            (source / "B.java").write_text('NamedViews OFFERS = new NamedViews("c_view");\nString other = "not_a_view";\n'
                                           'static final String BOX = "box_view";\n'
                                           'NamedViews MORE = new NamedViews(\n        A.VIEWS);\n'
                                           'NamedViews IN = new NamedViews(new String[] {"d_view", /* a note */ "e_view"}, BOX, "f_view");\n'
                                           '// Review of Q2b, finding 3: comments and the text of strings are not read.\n'
                                           '// see new NamedViews(names) and NamedViews.inside(x)\n'
                                           '/** {@code new NamedViews(VIEWS)}, or NamedViews.of(MISSING) */\n'
                                           'String text = "new NamedViews(MISSING) // \\" NamedViews.of(";\n', encoding="utf-8")
            # NamedViews' own constructors hand on their parameters, and are not read.
            (source / "NamedViews.java").write_text('this(names, null);\nreturn new NamedViews(container, names);', encoding="utf-8")
            self.assertEqual(view_names.names(folder), {"a_view": ["A.java", "B.java"], "b_view": ["A.java", "B.java"],
                                                        "c_view": ["B.java"], "box_view": ["B.java"], "d_view": ["B.java"],
                                                        "e_view": ["B.java"], "f_view": ["B.java"]})

    def test_react_tags_need_the_tag_key_and_literal_names(self):
        with tempfile.TemporaryDirectory() as folder:
            source = pathlib.Path(folder) / 'Ad.java'
            source.write_text('new NamedViews().testIds("ad-link", "ad-info")', encoding="utf-8")
            self.assertEqual(view_names.names(folder), {"react_test_id": ["Ad.java"]})
            for arguments in ["", '""', "unknown", '"ok", unknown']:
                source.write_text(f"new NamedViews().testIds({arguments})", encoding="utf-8")
                with self.assertRaises(view_names.Unreadable):
                    view_names.names(folder)

    def test_what_it_cant_read_fails(self):
        # Review of Q2, finding 4: these were read as no names at all, and passed.
        # Review of Q2b, finding 3: these were read as no names (or an empty name), and passed: what an array holds, an
        # empty array or call, and a NamedViews made by a factory the gate doesn't know.
        for made in ['new NamedViews(MISSING)', 'new NamedViews(Other.VIEWS)', 'new NamedViews(names())', 'new NamedViews("a"',
                     'new NamedViews(new String[] {MISSING})', 'String[] VIEWS = {OTHER};\nnew NamedViews(VIEWS);',
                     'new NamedViews(new String[] {})', 'String[] VIEWS = {};\nnew NamedViews(VIEWS);', 'new NamedViews()',
                     'NamedViews.of("a")', 'NamedViews . inside("a", "b")', 'new NamedViews(new String[] {"a"} + 1)',
                     'new NamedViews(new String[] {"a", "b" "c"})']:
            with self.subTest(made), tempfile.TemporaryDirectory() as folder:
                (pathlib.Path(folder) / "A.java").write_text(made, encoding="utf-8")
                with self.assertRaises(view_names.Unreadable):
                    view_names.names(folder)
                with redirect_stdout(io.StringIO()) as printed:
                    self.assertEqual(view_names.main([folder, folder, folder + "/Core.kt"]), 1)
                self.assertIn("V1 FAIL", printed.getvalue())

    def test_reads_the_supported_versions_from_core(self):
        with tempfile.TemporaryDirectory() as folder:
            core = pathlib.Path(folder) / "Core.kt"
            core.write_text('val supportedTwitch = listOf(\n    TwitchVersion("2.0.0"),\n    // a note (with parentheses)\n'
                            '    TwitchVersion("1.9.0", listOf(Registry.a)),\n)\n\nval other = listOf(TwitchVersion("9.9.9"))\n', encoding="utf-8")
            self.assertEqual(view_names.supported(core), [(2, 0, 0), (1, 9, 0)])

    def test_fails_only_when_a_supported_version_misses_a_name(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            source = root / "src"
            source.mkdir()
            (source / "A.java").write_text('new NamedViews("alpha", "gamma")', encoding="utf-8")
            core = root / "Core.kt"
            core.write_text('val supportedTwitch = listOf(\n    TwitchVersion("2.0.0"),\n    TwitchVersion("1.9.0"),\n)\n', encoding="utf-8")
            apks = root / "apks"
            apks.mkdir()

            def apkm(name, keys):
                base = io.BytesIO()
                with zipfile.ZipFile(base, "w") as apk:
                    apk.writestr("resources.arsc", arsc(["id"], keys, [type_chunk(1, list(range(len(keys))))]))
                with zipfile.ZipFile(apks / f"twitch-{name}.apkm", "w") as outer:
                    outer.writestr("base.apk", base.getvalue())

            def run():
                with redirect_stdout(io.StringIO()) as printed:
                    code = view_names.main([str(source), str(apks), str(core)])
                return code, printed.getvalue()

            apkm("2.0.0", ["alpha", "gamma"])
            apkm("1.0.0", ["alpha"])
            # A supported version without an APKM fails.
            code, printed = run()
            self.assertEqual(code, 1)
            self.assertIn("V1 1.9.0: supported, but there is no APKM of it", printed)
            apkm("1.9.0", ["alpha", "gamma"])
            code, printed = run()
            self.assertEqual(code, 0)
            self.assertIn("V1 1.0.0 (reported only): gamma (A.java)", printed)
            # A second build of the newest version does not push 1.9.0 out of what is judged.
            apkm("2.0.0-2", ["alpha", "gamma"])
            apkm("1.9.0", ["alpha"])
            code, printed = run()
            self.assertEqual(code, 1)
            self.assertIn("V1 1.9.0: gamma (A.java)", printed)
            # A bare APK is read too.
            with zipfile.ZipFile(apks / "twitch-3.0.0.apkm", "w") as apk:
                apk.writestr("resources.arsc", arsc(["id"], ["alpha", "gamma"], [type_chunk(1, [0, 1])]))
            self.assertEqual(view_names.apk_ids(apks / "twitch-3.0.0.apkm"), {"alpha", "gamma"})

    def test_nothing_to_check_is_not_a_pass(self):
        with tempfile.TemporaryDirectory() as folder, redirect_stdout(io.StringIO()):
            self.assertEqual(view_names.main([folder, folder, folder]), 2)
            self.assertEqual(view_names.main([]), 2)


if __name__ == "__main__":
    unittest.main()
