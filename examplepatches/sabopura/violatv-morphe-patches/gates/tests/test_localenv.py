import os
import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import localenv  # noqa: E402


class LocalEnv(unittest.TestCase):
    def test_this_computers_folders_fill_only_what_the_environment_leaves_unset(self):
        names = ("VIOLATV_TEST_FOLDER", "VIOLATV_TEST_SET")
        saved = {name: os.environ.pop(name, None) for name in names}
        try:
            os.environ["VIOLATV_TEST_SET"] = "from the environment"
            with tempfile.TemporaryDirectory() as folder:
                file = pathlib.Path(folder) / "local.env"
                file.write_text("# a comment\n\nVIOLATV_TEST_FOLDER = D:/tools\nVIOLATV_TEST_SET=from the file\nnot a setting\n",
                                encoding="utf-8")
                localenv.load(file)
                localenv.load(pathlib.Path(folder) / "missing.env")
            self.assertEqual(os.environ["VIOLATV_TEST_FOLDER"], "D:/tools")
            self.assertEqual(os.environ["VIOLATV_TEST_SET"], "from the environment")
        finally:
            for name, value in saved.items():
                os.environ.pop(name, None)
                if value is not None:
                    os.environ[name] = value

    def test_the_bundle_key_file_becomes_the_signing_key_for_morphes_build(self):
        names = ("VIOLATV_BUNDLE_KEY", "MORPHE_SIGNING_KEY")
        saved = {name: os.environ.pop(name, None) for name in names}
        try:
            with tempfile.TemporaryDirectory() as folder:
                key = pathlib.Path(folder) / "morphe-signing.key"
                key.write_text("c2VjcmV0\n", encoding="utf-8")
                file = pathlib.Path(folder) / "local.env"
                file.write_text(f"VIOLATV_BUNDLE_KEY={key}\n", encoding="utf-8")
                localenv.load(file)
            self.assertEqual(os.environ["MORPHE_SIGNING_KEY"], "c2VjcmV0")
        finally:
            for name, value in saved.items():
                os.environ.pop(name, None)
                if value is not None:
                    os.environ[name] = value


if __name__ == "__main__":
    unittest.main()
