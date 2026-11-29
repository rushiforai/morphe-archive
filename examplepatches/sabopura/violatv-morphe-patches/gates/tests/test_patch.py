import os
import pathlib
import sys
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import patch  # noqa: E402


class Signing(unittest.TestCase):
    def test_a_chosen_key_without_a_store_password_passes_only_the_entry_password(self):
        with mock.patch.dict(os.environ, {"VIOLATV_KEYSTORE": "k.keystore|Alias|entry"}):
            self.assertEqual(patch.signing(), ["--keystore=k.keystore", "--keystore-entry-alias=Alias",
                                               "--keystore-entry-password=entry"])

    def test_a_chosen_key_with_a_store_password_passes_it_too(self):
        with mock.patch.dict(os.environ, {"VIOLATV_KEYSTORE": "k.p12|Alias|entry|store"}):
            self.assertEqual(patch.signing(), ["--keystore=k.p12", "--keystore-entry-alias=Alias",
                                               "--keystore-entry-password=entry", "--keystore-password=store"])


if __name__ == "__main__":
    unittest.main()
