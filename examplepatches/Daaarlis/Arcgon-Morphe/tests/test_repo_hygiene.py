import pathlib, re, unittest
R = pathlib.Path(__file__).resolve().parent.parent
BAD_SUFFIX = {".apk", ".apks", ".aab", ".mpp", ".mpe", ".dex", ".so",
              ".jks", ".keystore", ".pass", ".pem", ".key", ".idsig"}
SECRET = re.compile(r"(?i)(api[_-]?key|password|secret|token)\s*[:=]\s*\S+")
class T(unittest.TestCase):
    def files(self):
        return [p for p in R.rglob("*") if p.is_file() and ".git" not in p.parts]
    def test_no_binaries_or_keys(self):
        bad = [str(p) for p in self.files() if p.suffix.lower() in BAD_SUFFIX]
        self.assertEqual(bad, [])
    def test_no_secrets(self):
        hits = []
        for p in self.files():
            if p.name == "test_repo_hygiene.py":
                continue
            t = p.read_text(errors="ignore")
            if SECRET.search(t):
                hits.append(str(p))
        self.assertEqual(hits, [])
if __name__ == "__main__":
    unittest.main()
