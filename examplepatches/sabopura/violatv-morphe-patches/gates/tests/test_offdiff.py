import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import offdiff  # noqa: E402


def run(tls=(), dns=()):
    tls, dns = set(tls), set(dns)
    return {"screen": set(), "exceptions": set(), "tls": tls, "dns": dns, "hosts": tls | dns}


class Compare(unittest.TestCase):
    def test_a_host_only_one_app_reaches_is_a_difference(self):
        # B3's case: without the fix, the re-signed app never registers for push.
        original = [run(tls={"fcmregistrations.googleapis.com"})] * 3
        patched = [run()] * 3
        self.assertEqual(["fcmregistrations.googleapis.com"], offdiff.compare(original, patched)["tls"]["onlyOriginal"])

    def test_a_host_the_other_app_looked_up_is_not(self):
        # The sign-in page's cloudflare.com: looked up by both, connected within the window by one (2026-11-25).
        original = [run(dns={"cloudflare.com"}), run(dns={"cloudflare.com"}), run()]
        patched = [run(tls={"cloudflare.com"})] * 3
        self.assertEqual([], offdiff.compare(original, patched)["tls"]["onlyPatched"])

    def test_a_host_missing_from_one_run_is_not(self):
        original = [run(tls={"a.example"}), run(tls={"a.example"}), run()]
        patched = [run()] * 3
        self.assertEqual([], offdiff.compare(original, patched)["tls"]["onlyOriginal"])


if __name__ == "__main__":
    unittest.main()
