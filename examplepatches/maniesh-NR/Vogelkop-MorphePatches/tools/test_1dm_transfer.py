import unittest
from xml.etree import ElementTree as ET
from verify_1dm_transfer import CLIENT, check_dialog, check_files


class TransferTests(unittest.TestCase):
    name = "probe1.zip"
    url = "https://files.example.org/probe1.zip"
    path = "/sdcard/Download/1DM/Compressed/probe1.zip"

    def dialog(self, package=CLIENT, heading="Download file!", filename="probe1", action="START"):
        root = ET.Element("hierarchy")
        for text in [heading, self.url, filename, ".zip", action]:
            ET.SubElement(root, "node", package=package, text=text)
        return ET.tostring(root)

    def test_download(self):
        check_dialog(self.dialog(), self.name, self.url)
        check_files([self.path], {self.name: b"fixture"}, lambda p: b"fixture")

    def test_incorrect_dialog(self):
        for xml in [self.dialog(package="android"), self.dialog(heading="1DM Browser"),
                    self.dialog(filename="probe2"), self.dialog(action="NEXT")]:
            with self.subTest(xml=xml), self.assertRaises(ValueError):
                check_dialog(xml, self.name, self.url)

    def test_other_origin(self):
        with self.assertRaises(ValueError):
            check_dialog(self.dialog(), self.name, "https://other.example.org/probe1.zip")

    def test_missing_duplicate_or_wrong_folder(self):
        for paths in [[], [self.path, self.path.replace(".zip", " (1).zip")],
                      ["/sdcard/Download/probe1.zip"], [self.path.replace(".zip", "-copy.zip")]]:
            with self.subTest(paths=paths), self.assertRaises(ValueError):
                check_files(paths, {self.name: b"fixture"}, lambda p: b"fixture")

    def test_bad_digest(self):
        with self.assertRaises(ValueError):
            check_files([self.path], {self.name: b"fixture"}, lambda p: b"truncated")


if __name__ == "__main__":
    unittest.main()
