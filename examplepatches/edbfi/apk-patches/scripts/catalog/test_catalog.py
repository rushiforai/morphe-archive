# SPDX-License-Identifier: AGPL-3.0-or-later
import unittest
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import patch

import parity
from catalog import App, CatalogError, check
from render import render


class CatalogTests(unittest.TestCase):
    def setUp(self):
        editions = ["morphe", "reseam"]
        self.option = {"id": "style", "type": "string", "default": "wide", "required": True, "title": "Style",
                       "keys": {"morphe": "Style", "reseam": "style"}}
        self.patch = {"id": "layout", "name": "Set layout", "description": "Sets the layout.", "area": "layout",
                      "default": True, "ecosystems": editions, "reseam_id": "app.edbfi.patches.test.layout.layout.setLayout",
                      "option": [self.option], "options_text": {"all": "Select a `Style`."}}
        self.app = App("test", {"app": {"name": "Test", "package": "org.example.test",
                                       "compatibility": {e: {"label": "Compatible version", "versions": ["1.0"]}
                                                         for e in editions}}, "patch": [self.patch]})

    def test_option_differences(self):
        change = {"ecosystem": "reseam", "option": "style"}
        differences = self.patch["difference"] = [dict(change, field="type", value="other")]
        with self.assertRaisesRegex(CatalogError, "unknown option type"):
            check(self.app)
        differences[0]["value"] = "int"
        with self.assertRaisesRegex(CatalogError, "default must have type int"):
            check(self.app)
        differences.insert(0, dict(change, field="default", value=7))
        check(self.app)
        differences[0]["absent"] = False
        with self.assertRaisesRegex(CatalogError, "absent must be true"):
            check(self.app)
        differences[0] = dict(change, field="default", absent=True)
        check(self.app)
        differences[0] = dict(change, field="default", value=None)
        with self.assertRaisesRegex(CatalogError, "value or absent"):
            check(self.app)
        differences[0]["option"] = ["style"]
        with self.assertRaisesRegex(CatalogError, "option must be text"):
            check(self.app)

    def test_note_shapes_and_overlapping_headings(self):
        note = {"ecosystems": ["morphe"], "title": "Settings", "text": "Details."}
        for entry in ("bad", dict(note, ecosystems=[{}]), dict(note, text=0), dict(note, title=" "),
                      dict(note, title="Setup\n## Patches")):
            with self.subTest(entry=entry), self.assertRaisesRegex(CatalogError, "note #1"):
                self.app.data["note"] = [entry]
                check(self.app)
        for title in ("Patches", "set layout", "Patches.", "App\tversions"):
            with self.subTest(title=title), self.assertRaisesRegex(CatalogError, "repeats a page heading"):
                self.app.data["note"] = [dict(note, title=title)]
                check(self.app)
        self.patch["difference"] = [{"ecosystem": "reseam", "field": "default", "value": False}]
        self.app.data["note"] = [dict(note, title="Differences")]
        check(self.app)
        self.app.data["note"][0]["ecosystems"] = ["reseam"]
        with self.assertRaisesRegex(CatalogError, "repeats a page heading"):
            check(self.app)
        self.app.data["note"] = [note, dict(note, ecosystems=["reseam"])]
        check(self.app)
        self.app.data["note"].append(dict(note, ecosystems=["morphe", "reseam"]))
        with self.assertRaisesRegex(CatalogError, "repeats a page heading"):
            check(self.app)

    def test_single_line_names_and_heading_anchors(self):
        for name in ("", "Set\n## Patches", "Patches", "Options", self.app.name):
            with self.subTest(name=name), self.assertRaises(CatalogError):
                self.patch["name"] = name
                check(self.app)
        self.patch["name"] = "Set layout"
        self.patch["difference"] = [{"ecosystem": "reseam", "field": "name", "value": "Fix\n## Patches"}]
        with self.assertRaisesRegex(CatalogError, "single-line"):
            check(self.app)
        del self.patch["difference"]
        note = {"ecosystems": ["morphe"], "title": "[Patches](#patches)", "text": "Steps."}
        self.app.data["note"] = [note]
        check(self.app)
        self.assertIn("### &#91;Patches&#93;(&#35;patches)", render(self.app))
        del self.app.data["note"]
        self.app.data["known_issue"] = [{"ecosystems": ["reseam"], "symptom": "Oops\n## Patches", "cause": "Why."}]
        with self.assertRaisesRegex(CatalogError, "symptom must be single-line"):
            check(self.app)

    def test_literal_hash_heading_anchors(self):
        note = {"ecosystems": ["morphe"], "title": "Setup #", "text": "Steps."}
        self.app.data["note"] = [note, dict(note, title="Setup"), dict(note, title="Patches ##")]
        check(self.app)
        lines = render(self.app).splitlines()
        self.assertIn("### Setup &#35;", lines)
        self.assertIn("### Patches &#35;&#35;", lines)

        for title in ("Setup-", "Setup !"):
            with self.subTest(title=title), self.assertRaisesRegex(CatalogError, "repeats a page heading"):
                self.app.data["note"] = [note, dict(note, title=title)]
                check(self.app)

        self.app.data["note"] = [dict(note, title="###")]
        with self.assertRaisesRegex(CatalogError, "empty anchor"):
            check(self.app)

    def test_shared_and_edition_options_text(self):
        self.patch["options_text"]["morphe"] = "The same option text."
        for name in ("Set layout", "Set-layout", "Different layout"):
            with self.subTest(name=name):
                self.patch["difference"] = [] if name == self.patch["name"] else [
                    {"ecosystem": "morphe", "field": "name", "value": name}]
                check(self.app)
                self.assertIn(f"#### {name}", render(self.app))
        self.patch["difference"][0]["value"] = "Patches"
        with self.assertRaisesRegex(CatalogError, "repeats a page heading"):
            check(self.app)

    def test_literal_table_fields_and_formatted_option(self):
        self.patch["name"] = "*Set* | [layout](url)"
        self.option["keys"]["reseam"] = "style|`"
        self.patch["difference"] = [{"ecosystem": "reseam", "option": "style", "field": "default", "value": "https://example.test/a|b"}]
        page = render(self.app)
        self.assertIn("### &#42;Set&#42; &#124; &#91;layout&#93;(url)", page)
        self.assertIn("Option `Style` (<code>style&#124;&#96;</code>): default | <code>https&#58;//example.test/a&#124;b</code>", page)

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
