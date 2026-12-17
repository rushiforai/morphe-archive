import os
import pathlib
import sys
import tempfile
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


class PatchCache(unittest.TestCase):
    def test_identical_inputs_hit_cache_and_changed_mpp_or_flags_invalidate_it(self):
        with tempfile.TemporaryDirectory() as d:
            root = pathlib.Path(d)
            apkm = root / "twitch.apkm"
            mpp = root / "patches.mpp"
            cli = root / "morphe.jar"
            ks = root / "test.keystore"
            apkm.write_bytes(b"apkm-v1")
            mpp.write_bytes(b"mpp-v1")
            cli.write_bytes(b"cli-v1")
            ks.write_bytes(b"ks-v1")
            runs = []

            def fake_run(cmd, stdout=None, **kwargs):
                runs.append(cmd)
                out_apk = pathlib.Path(cmd[cmd.index("-o") + 1])
                res_json = pathlib.Path(cmd[cmd.index("-r") + 1])
                out_apk.write_bytes(b"patched-" + mpp.read_bytes())
                res_json.write_text('{"appliedPatches":["ViolaTV"]}', encoding="utf-8")
                if stdout:
                    stdout.write("patched ok\n")
                return mock.Mock(returncode=0)

            env = {"BUILD_TEMP": str(root / "tmp"), "VIOLATV_MPP": str(mpp), "VIOLATV_KEYSTORE": f"{ks}|a|p"}
            with mock.patch.dict(os.environ, env, clear=False), \
                    mock.patch.object(patch, "CLI", str(cli)), \
                    mock.patch.object(patch.subprocess, "run", side_effect=fake_run):
                os.environ.pop("VIOLATV_NO_PATCH_CACHE", None)
                self.assertEqual(0, patch.main(["patch.py", str(apkm), str(root / "out1")]))
                self.assertEqual(0, patch.main(["patch.py", str(apkm), str(root / "out2")]))
                self.assertEqual(1, len(runs), "second identical patch reuses cached output")
                self.assertEqual(b"patched-mpp-v1", (root / "out2" / "patched.apk").read_bytes())
                # Extra CLI flag must miss cache.
                self.assertEqual(0, patch.main(["patch.py", str(apkm), str(root / "out3"), "--exclusive"]))
                self.assertEqual(2, len(runs))
                # Changing .mpp bytes must miss cache.
                mpp.write_bytes(b"mpp-v2")
                self.assertEqual(0, patch.main(["patch.py", str(apkm), str(root / "out4")]))
                self.assertEqual(3, len(runs))
                self.assertEqual(b"patched-mpp-v2", (root / "out4" / "patched.apk").read_bytes())
                # VIOLATV_NO_PATCH_CACHE and VIOLATV_TARGETS_OUT bypass cache.
                os.environ["VIOLATV_NO_PATCH_CACHE"] = "1"
                self.assertEqual(0, patch.main(["patch.py", str(apkm), str(root / "out5")]))
                self.assertEqual(4, len(runs))
                os.environ.pop("VIOLATV_NO_PATCH_CACHE", None)
                os.environ["VIOLATV_TARGETS_OUT"] = str(root / "targets.json")
                self.assertEqual(0, patch.main(["patch.py", str(apkm), str(root / "out6")]))
                self.assertEqual(5, len(runs))


if __name__ == "__main__":
    unittest.main()
