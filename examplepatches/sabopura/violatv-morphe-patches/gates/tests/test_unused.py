import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import unused  # noqa: E402


class Unused(unittest.TestCase):
    def test_the_views_a_layout_names_are_entries(self):
        import tempfile
        import zipfile
        with tempfile.TemporaryDirectory() as folder:
            apk = pathlib.Path(folder) / "app.apk"
            with zipfile.ZipFile(apk, "w") as z:
                # A compiled layout keeps names in its string pool as UTF-16 (or UTF-8); other folders don't count.
                z.writestr("res/layout/player_control_overlay.xml",
                           b"\x00\x00" + "io.github.sabopura.violatv.danmaku.DanmakuButton".encode("utf-16-le") + b"\x00\x00")
                z.writestr("res/layout-land/other.xml", b"\x03io.github.sabopura.violatv.ui.Wide\x00")
                z.writestr("res/drawable/icon.xml", "io.github.sabopura.violatv.ui.NotAView".encode("utf-16-le"))
            self.assertEqual(unused.layout_classes(apk), ["io.github.sabopura.violatv.danmaku.DanmakuButton",
                                                          "io.github.sabopura.violatv.ui.Wide"])

    def test_an_entry_becomes_a_keep_rule(self):
        self.assertEqual(
            unused.keep_rule("Lio/github/sabopura/violatv/core/Startup;->onCreate(Ljava/lang/Object;[I)Z"),
            "-keep class io.github.sabopura.violatv.core.Startup { boolean onCreate(java.lang.Object,int[]); }",
        )

    def test_what_the_compiler_makes_is_not_a_finding(self):
        usage = (
            "io.github.sabopura.violatv.core.Features:\n"
            "    public static final int COUNT\n"
            "    static final java.lang.String TAG\n"
            "    private void <init>()\n"
            "    static final java.lang.String[] KEYS\n"
            "    public static void forgotten()\n"
            "io.github.sabopura.violatv.core.Leftover\n"
        )
        self.assertEqual(unused.findings(usage), [
            "io.github.sabopura.violatv.core.Features: static final java.lang.String[] KEYS",
            "io.github.sabopura.violatv.core.Features: public static void forgotten()",
            "class io.github.sabopura.violatv.core.Leftover",
        ])


if __name__ == "__main__":
    unittest.main()
