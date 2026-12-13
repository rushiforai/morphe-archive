import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import offguard  # noqa: E402


class OffGuard(unittest.TestCase):
    def _write(self, root, rel, content):
        path = pathlib.Path(root) / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8")
        return path

    def test_unguarded_hook_entry_fails_and_guarded_helper_or_inner_class_passes(self):
        with tempfile.TemporaryDirectory() as folder:
            src = pathlib.Path(folder) / "src"
            self._write(src, "io/example/Good.java", """
                package io.example;
                public class Good {
                    public static void direct() { if (!Settings.enabled("a.b")) return; }
                    public static void viaHelper() { helper(); }
                    private static void helper() { if (Settings.paused("a.b")) return; }
                    public static void viaInner() { ScreenWatch.add(new Watch()); }
                    private static class Watch {
                        public void look() { if (!Settings.enabled("a.c")) return; }
                    }
                }
            """)
            self._write(src, "io/example/Bad.java", """
                package io.example;
                public class Bad {
                    public static void unguarded() { System.out.println("always runs"); }
                }
            """)
            entries = [
                "Lio/example/Good;->direct()V",
                "Lio/example/Good;->viaHelper()V",
                "Lio/example/Good;->viaInner()V",
                "Lio/example/Bad;->unguarded()V",
            ]
            problems = offguard.check(entries, src, allowed={})
            self.assertEqual(1, len(problems))
            self.assertIn("Bad;->unguarded()V", problems[0])

    def test_unguarded_app_start_starter_fails(self):
        with tempfile.TemporaryDirectory() as folder:
            src = pathlib.Path(folder) / "src"
            self._write(src, "io/example/AppStart.java", """
                package io.example;
                public class AppStart {
                    static final Runnable[] STARTERS = { GoodStarter::start, BadStarter::start };
                }
            """)
            self._write(src, "io/example/GoodStarter.java", """
                package io.example;
                public class GoodStarter {
                    public static void start(Object app) { if (!Settings.enabled("x.y")) return; }
                }
            """)
            self._write(src, "io/example/BadStarter.java", """
                package io.example;
                public class BadStarter {
                    public static void start(Object app) { doWork(); }
                    private static void doWork() {}
                }
            """)
            problems = offguard.check(["Lio/example/GoodStarter;->start(Ljava/lang/Object;)V"], src, allowed={})
            self.assertEqual(1, len(problems))
            self.assertIn("BadStarter;->start", problems[0])

    def test_stale_allowlist_entry_fails(self):
        with tempfile.TemporaryDirectory() as folder:
            src = pathlib.Path(folder) / "src"
            self._write(src, "io/example/Good.java", """
                package io.example;
                public class Good {
                    public static void ok() { if (!Settings.enabled("a.b")) return; }
                }
            """)
            problems = offguard.check(
                ["Lio/example/Good;->ok()V"],
                src,
                allowed={"Lio/example/Gone;->old()V": "removed"},
            )
            self.assertEqual(1, len(problems))
            self.assertIn("stale allowlist", problems[0])

    def test_empty_inputs_exit_2(self):
        with tempfile.TemporaryDirectory() as folder:
            empty_entries = pathlib.Path(folder) / "entries.txt"
            empty_entries.write_text("", encoding="utf-8")
            empty_src = pathlib.Path(folder) / "src"
            empty_src.mkdir()
            self.assertEqual(2, offguard.main(["offguard.py", str(empty_entries), str(empty_src)]))


if __name__ == "__main__":
    unittest.main()
