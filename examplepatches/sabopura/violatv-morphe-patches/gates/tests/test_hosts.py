import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import hosts  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[2]
JAVA = ROOT / "extensions" / "extension" / "src" / "main" / "java"
REGISTRY = ROOT / "registry" / "src" / "main" / "kotlin" / "io" / "github" / "sabopura" / "violatv" / "registry" / "Registry.kt"
LISTED = {"api.example.net", "usher.example.net"}


def found(code):
    return hosts.problems("io/A.java", "final class A {\n" + code + "\n}\n", LISTED)


class Hosts(unittest.TestCase):
    def test_a_listed_host_passes(self):
        self.assertEqual([], found('    static final String API = "https://api.example.net/v1/";'))
        self.assertEqual([], found('    static final Pattern USHER = Pattern.compile("^https://usher\\\\.example\\\\.net(/x)$");'))
        self.assertEqual([], found('    boolean safe(String url) { return url.startsWith("https://"); }'))

    def test_a_host_no_feature_lists_is_found(self):
        # R1a: an address added in the code that the settings never tell the viewer of.
        self.assertEqual(["io/A.java:2: tracker.example is in no feature's destinations (Registry.kt)"],
                         found('    static final String NEW = "https://tracker.example/collect";'))

    def test_plain_http_is_found_even_on_a_listed_host(self):
        self.assertEqual(["io/A.java:2: http://api.example.net goes out in the clear"],
                         found('    static final String API = "http://api.example.net/v1/";'))
        self.assertEqual(["io/A.java:2: ws://api.example.net goes out in the clear"], found('    String irc = "ws://api.example.net";'))

    def test_comments_and_pages_only_opened_pass(self):
        self.assertEqual([], found('    // https://tracker.example/ is only a comment\n    /* http://tracker.example */'))
        self.assertEqual([], found('    static final String PAGE = "https://github.com/sabopura/violatv-morphe-patches/releases/latest";'))

    def test_the_registry_is_read_for_its_hosts(self):
        text = 'destinations = listOf(\n    Destination("gql.twitch.tv", Text("a", "b")),\n    Destination(\n        "cdn.7tv.app", Text("c", "d")),\n)'
        self.assertEqual({"gql.twitch.tv", "cdn.7tv.app"}, hosts.registry_hosts(text))

    def test_the_extension_names_only_listed_hosts(self):
        self.assertEqual([], hosts.findings(JAVA, REGISTRY))

    def test_an_address_in_capitals_or_behind_a_users_part_is_read_as_its_host(self):
        # The review of R1a: "HTTP://…" was not read at all, "https://listed@elsewhere/" was taken for the listed host,
        # and a listed host in capitals failed.
        src = ('final class A {\n    String a = "HTTP://plain.example/x";\n'
               '    String b = "https://api.example.net@elsewhere.example/";\n    String c = "https://API.EXAMPLE.NET:443/";\n}\n')
        self.assertEqual(["A.java:2: http://plain.example goes out in the clear",
                          "A.java:3: elsewhere.example is in no feature's destinations (Registry.kt)"],
                         hosts.problems("A.java", src, {"api.example.net"}))

    def test_userinfo_with_password_colon_is_still_parsed_as_real_host(self):
        src = 'final class A {\n    String a = "https://api.example.net:secret@evil.example/x";\n}\n'
        self.assertEqual(["A.java:2: evil.example is in no feature's destinations (Registry.kt)"],
                         hosts.problems("A.java", src, {"api.example.net"}))

    def test_empty_source_dir_or_empty_registry_exits_2_not_pass(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            reg = root / "Registry.kt"
            reg.write_text('Destination("api.example.net", Text("a", "b"))', encoding="utf-8")
            self.assertEqual(2, hosts.main(["hosts.py", str(root), str(reg)]))
            (root / "A.java").write_text('class A {}\n', encoding="utf-8")
            reg.write_text("", encoding="utf-8")
            self.assertEqual(2, hosts.main(["hosts.py", str(root), str(reg)]))

    def test_a_planted_address_fails_the_gate(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            (root / "io").mkdir()
            (root / "io" / "A.java").write_text('final class A {\n    String a = "https://elsewhere.example/";\n}\n', encoding="utf-8")
            registry = root / "Registry.kt"
            registry.write_text('Destination("api.example.net", Text("a", "b"))', encoding="utf-8")
            self.assertEqual(1, hosts.main(["hosts.py", str(root), str(registry)]))
            (root / "io" / "A.java").write_text('final class A {\n    String a = "https://api.example.net/";\n}\n', encoding="utf-8")
            self.assertEqual(0, hosts.main(["hosts.py", str(root), str(registry)]))


if __name__ == "__main__":
    unittest.main()
