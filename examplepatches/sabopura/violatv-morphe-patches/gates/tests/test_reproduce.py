import pathlib
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import reproduce  # noqa: E402


@unittest.skipUnless(pathlib.Path(reproduce.CLI).is_file() and any(reproduce.JAVA.with_name(name).is_file() for name in ("java", "java.exe")),
                     "needs Morphe's CLI and Java")
class Signer(unittest.TestCase):
    def test_an_unsigned_file_has_no_signer(self):
        with tempfile.TemporaryDirectory() as folder:
            mpp = pathlib.Path(folder) / "patches.mpp"
            with zipfile.ZipFile(mpp, "w") as out:
                out.writestr("a.txt", "a")
            self.assertEqual(reproduce.signer(mpp), "none")


if __name__ == "__main__":
    unittest.main()
