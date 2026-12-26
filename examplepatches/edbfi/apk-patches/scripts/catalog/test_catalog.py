# SPDX-License-Identifier: AGPL-3.0-or-later
import unittest
import xml.etree.ElementTree as ElementTree
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import patch

import parity
from catalog import App, CatalogError, check
from render import android_string, kotlin_string, morphe_texts, outputs, render, reseam_texts


class CatalogTests(unittest.TestCase):
    def setUp(self):
        editions = ["morphe", "reseam"]
        self.option = {"id": "style", "default": "wide", "title": "Style",
                       "description": "The style.",
                       "keys": {"morphe": "Style", "reseam": "style"}}
        self.patch = {"id": "layout", "name": "Set layout", "description": "Sets the layout.", "area": "layout",
                      "default": True, "reseam_id": "app.edbfi.patches.test.layout.layout.setLayout",
                      "option": [self.option], "options_text": "Select a `Style`."}
        self.app = App("test", {"app": {"name": "Test", "package": "org.example.test",
                                       "compatibility": {e: {"label": "Compatible version", "versions": ["1.0"]}
                                                         for e in editions}}, "patch": [self.patch]})

    def test_option_defaults(self):
        for default in (7, None):
            with self.subTest(default=default), self.assertRaisesRegex(CatalogError, "default, all text"):
                self.option["default"] = default
                check(self.app)

    def test_note_shapes_and_overlapping_headings(self):
        note = {"title": "Settings", "text": "Details."}
        for entry in ("bad", dict(note, text=0), dict(note, title=" "),
                      dict(note, title="Setup\n## Patches")):
            with self.subTest(entry=entry), self.assertRaisesRegex(CatalogError, "note #1"):
                self.app.data["note"] = [entry]
                check(self.app)
        for title in ("Patches", "set layout", "Patches.", "App\tversions"):
            with self.subTest(title=title), self.assertRaisesRegex(CatalogError, "repeats a page heading"):
                self.app.data["note"] = [dict(note, title=title)]
                check(self.app)
        self.app.data["note"] = [note, note]
        with self.assertRaisesRegex(CatalogError, "repeats a page heading"):
            check(self.app)

    def test_single_line_names_and_heading_anchors(self):
        for name in ("", "Set\n## Patches", "Patches", "Options", self.app.name):
            with self.subTest(name=name), self.assertRaises(CatalogError):
                self.patch["name"] = name
                check(self.app)
        self.patch["name"] = "Set layout"
        note = {"title": "[Patches](#patches)", "text": "Steps."}
        self.app.data["note"] = [note]
        check(self.app)
        self.assertIn("## &#91;Patches&#93;(&#35;patches)", render(self.app))
        del self.app.data["note"]
        self.app.data["known_issue"] = [{"symptom": "Oops\n## Patches", "cause": "Why."}]
        with self.assertRaisesRegex(CatalogError, "symptom must be single-line"):
            check(self.app)

    def test_literal_hash_heading_anchors(self):
        note = {"title": "Setup #", "text": "Steps."}
        self.app.data["note"] = [note, dict(note, title="Setup"), dict(note, title="Patches ##")]
        check(self.app)
        lines = render(self.app).splitlines()
        self.assertIn("## Setup &#35;", lines)
        self.assertIn("## Patches &#35;&#35;", lines)

        for title in ("Setup-", "Setup !"):
            with self.subTest(title=title), self.assertRaisesRegex(CatalogError, "repeats a page heading"):
                self.app.data["note"] = [note, dict(note, title=title)]
                check(self.app)

        self.app.data["note"] = [dict(note, title="###")]
        with self.assertRaisesRegex(CatalogError, "empty anchor"):
            check(self.app)

    def test_literal_table_fields_and_formatted_version(self):
        self.patch["name"] = "*Set* | [layout](url)"
        self.app.compatibility("reseam")["versions"] = ["https://example.test/a|b`"]
        page = render(self.app)
        self.assertIn("### &#42;Set&#42; &#124; &#91;layout&#93;(url)", page)
        self.assertIn("Compatible version: <code>https&#58;//example.test/a&#124;b&#96;</code>", page)

    def test_android_escaping(self):
        for text, expected in (("rif's \"more\"", r"rif\'s \"more\""), ("a & b < c > d", "a &amp; b &lt; c &gt; d"),
                               ("C:\\new", r"C:\\new"), ("@name", r"\@name"), ("?attr", r"\?attr"), ("u/a@b?", "u/a@b?")):
            with self.subTest(text=text):
                self.assertEqual(android_string(text), expected)

    def test_kotlin_escaping(self):
        self.assertEqual(kotlin_string('"$HOME" isn\'t C:\\new'), r'''"\"\$HOME\" isn't C:\\new"''')

    def test_generated_texts(self):
        self.patch["name"] = "Set the app's layout"
        check(self.app)
        kotlin = morphe_texts(self.app)
        self.assertIn("""    val LAYOUT =
        CatalogPatch(
            name = "Set the app's layout",
            description = "Sets the layout.",
            default = true,
        )

    val LAYOUT_STYLE =
        CatalogOption(
            key = "Style",
            description = "The style.",
        )
""", kotlin)
        strings = ElementTree.fromstring(reseam_texts(self.app))
        self.assertEqual({string.get("name"): string.text for string in strings}, {
            "layout": r"Set the app\'s layout", "layout_description": "Sets the layout.",
            "layout_style": "Style", "layout_style_description": "The style."})

    def test_generated_files_follow_the_app_editions(self):
        names = ["test.md", "Catalog.kt", "strings.xml"]
        self.assertEqual([path.name for path in outputs(self.app)], names)
        del self.app.data["app"]["compatibility"]["morphe"]
        self.assertEqual([path.name for path in outputs(self.app)], ["test.md", "strings.xml"])

    def test_texts_generated_files_cannot_hold(self):
        for text in ("Sets\nthe layout.", "Sets  the layout.", " Sets the layout.", "Sets \x01 the layout."):
            with self.subTest(text=text), self.assertRaisesRegex(CatalogError, "single spaces"):
                self.patch["description"] = text
                check(self.app)
        self.patch["description"] = "Sets the layout."
        self.option["keys"]["morphe"] = "Two\nlines"
        with self.assertRaisesRegex(CatalogError, "option keys"):
            check(self.app)
        self.option["keys"]["morphe"] = "Style"
        self.option["id"] = "description"
        with self.assertRaisesRegex(CatalogError, "bad option"):
            check(self.app)

    def test_readme_headers_and_unlinked_rows(self):
        header = "| App | Package | Morphe |"
        row = "| Other | `org.example.other` | — |"
        with TemporaryDirectory() as directory, patch.object(parity, "ROOT", Path(directory)):
            readme = Path(directory) / "README.md"

            def write_table(heading, *rows):
                readme.write_text("\n".join(("## Supported apps", heading, "| --- | --- | --- |", *rows)))

            write_table(header, row)
            parity.readme("morphe", {})
            write_table(header.rstrip(" |"), row.rstrip(" |"))
            parity.readme("morphe", {})
            write_table(header.rstrip(" |") + "x", row)
            with self.assertRaisesRegex(CatalogError, "exactly one Morphe"):
                parity.readme("morphe", {})
            write_table(header, row.rstrip(" |") + "x")
            with self.assertRaisesRegex(CatalogError, "Morphe cell"):
                parity.readme("morphe", {})
            write_table(header, row, row)
            with self.assertRaisesRegex(CatalogError, "listed twice"):
                parity.readme("morphe", {})
            write_table("| App | Package |  |", row)
            with self.assertRaisesRegex(CatalogError, "header cells"):
                parity.readme("morphe", {})


if __name__ == "__main__":
    unittest.main()
