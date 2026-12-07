import pathlib
import sys
import tempfile
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import shapes  # noqa: E402


def names(resources=(), dex=(), bundle=()):
    found = {"resources": set(resources), "dex": set(dex), "bundle": set(bundle)}
    found["index"] = shapes.resource_index(found)
    return found


class Present(unittest.TestCase):
    def test_a_resource_name_is_found_whatever_its_type(self):
        self.assertEqual(["resource"], shapes.present("share_row_icon", names(resources=["id/share_row_icon"])))

    def test_a_dotted_class_name_is_found_as_a_type(self):
        self.assertEqual(["class"], shapes.present("tv.twitch.A$B", names(dex=["Ltv/twitch/A$B;"])))

    def test_a_plain_word_counts_only_as_a_resource(self):
        self.assertEqual([], shapes.present("pinned", names(dex=["pinned"], bundle=["pinned"])))
        self.assertEqual(["resource"], shapes.present("pinned", names(resources=["string/pinned"])))
        self.assertEqual(["bundle"], shapes.present("muteInfo", names(bundle=["muteInfo"])))


class Literals(unittest.TestCase):
    def test_takes_name_like_literals_and_skips_comments_and_own_names(self):
        with tempfile.TemporaryDirectory() as folder:
            source = pathlib.Path(folder) / "A.java"
            source.write_text('// "commented_out"\nString a = "share_row_icon", b = "two words", c = "io.github.sabopura.x";\n',
                              encoding="utf-8")
            with mock.patch.object(shapes, "ROOT", pathlib.Path(folder)):
                found = shapes.literals([pathlib.Path(folder)])
        self.assertEqual({"share_row_icon": ["A.java:2"]}, found)


if __name__ == "__main__":
    unittest.main()
