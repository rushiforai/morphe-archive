import os
import pathlib
import subprocess
import sys
import tempfile
import unittest
import zipfile
from unittest import mock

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


JAVAC = unused.JAVA.with_name("javac.exe" if os.name == "nt" else "javac")


@unittest.skipUnless(unused.D8_JAR.is_file() and unused.ANDROID_JAR.is_file() and JAVAC.is_file(), "needs R8, android.jar and javac")
class WithR8(unittest.TestCase):
    """G5 as it runs: R8 traces the compiled extension from the entries and lists what it would remove."""

    SOURCES = {
        "Mode.java": "package io.github.sabopura.violatv.x; public enum Mode { QUIET, LOUD }",
        "Entry.java": "package io.github.sabopura.violatv.x; public final class Entry { private Entry() {} public static int run() { return Mode.QUIET.ordinal(); } }",
        "Badge.java": "package io.github.sabopura.violatv.x; public final class Badge extends android.view.View {"
                      " public Badge(android.content.Context c, android.util.AttributeSet a) { super(c, a); } }",
    }

    def g5(self, folder):
        folder = pathlib.Path(folder)
        source, classes = folder / "src", folder / "classes"
        source.mkdir()
        for name, text in self.SOURCES.items():
            (source / name).write_text(text, encoding="utf-8")
        subprocess.run([str(JAVAC), "--release", "11", "-cp", str(unused.ANDROID_JAR), "-d", str(classes),
                        *map(str, source.glob("*.java"))], check=True, capture_output=True)
        entries = folder / "entries.txt"
        entries.write_text("Lio/github/sabopura/violatv/x/Entry;->run()I\n", encoding="utf-8")
        apk = folder / "app.apk"
        with zipfile.ZipFile(apk, "w") as z:
            z.writestr("res/layout/player_control_overlay.xml",
                       b"\x00\x00" + "io.github.sabopura.violatv.x.Badge".encode("utf-16-le") + b"\x00\x00")
            z.writestr("classes.dex", b"dex\n035\x00")
        with mock.patch.object(unused, "manifest_classes", return_value=[]):
            return unused.main(["unused.py", str(entries), str(classes), str(folder / "out"), str(apk)])

    def test_an_enum_and_a_view_a_layout_names_are_not_findings(self):
        # javac writes values() and valueOf(String) into every enum, and Android's inflater makes a layout's views by
        # name: G5 reported both as unused (2026-11-27).
        with tempfile.TemporaryDirectory() as folder:
            self.assertEqual(0, self.g5(folder))


if __name__ == "__main__":
    unittest.main()
