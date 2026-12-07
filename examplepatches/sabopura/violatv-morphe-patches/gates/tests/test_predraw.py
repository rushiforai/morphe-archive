import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import predraw  # noqa: E402


def found(body):
    return [value for _, value in predraw.skipping("final class Layer {\n" + body + "\n}\n")]


class PreDraw(unittest.TestCase):
    def test_a_lambda_that_returns_true_passes(self):
        self.assertEqual([], found("""
    private final ViewTreeObserver.OnPreDrawListener follow = () -> {
        follow();
        return true;
    };"""))
        self.assertEqual([], found("    private final OnPreDrawListener follow = () -> true;"))

    def test_a_lambda_that_may_skip_the_frame_is_found(self):
        # Q12-band: the frame a button came or went in was not drawn.
        self.assertEqual(["!follow()"], found("    private final ViewTreeObserver.OnPreDrawListener follow = () -> !follow();"))
        self.assertEqual(["changed", "false"], found("""
    void watch(View view) {
        view.getViewTreeObserver().addOnPreDrawListener(() -> {
            boolean changed = sit();
            if (changed) return false;
            return changed;
        });
    }"""))

    def test_a_method_reference_is_read_in_the_same_file(self):
        self.assertEqual(["!changed"], found("""
    private final ViewTreeObserver.OnPreDrawListener follow = this::follow;
    boolean follow() {
        boolean changed = sit();
        return !changed;
    }"""))
        self.assertEqual([], found("""
    private final ViewTreeObserver.OnPreDrawListener follow = this::follow;
    boolean follow() {
        sit();
        return true;
    }"""))
        self.assertEqual(["(no boolean gone in this file)"], found("    private final OnPreDrawListener follow = Other::gone;"))

    def test_a_class_or_an_anonymous_listener_is_read(self):
        self.assertEqual(["false"], found("""
    static final class Look implements ViewTreeObserver.OnPreDrawListener {
        @Override
        public boolean onPreDraw() {
            if (!on()) return true;
            return false;
        }
    }"""))
        self.assertEqual([], found("""
    void watch(View view) {
        view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                return true;
            }
        });
    }"""))

    def test_comments_strings_and_other_listeners_pass(self):
        self.assertEqual([], found("""
    // private final OnPreDrawListener follow = () -> false;
    String said = "addOnPreDrawListener(() -> false)";
    private final ViewTreeObserver.OnGlobalLayoutListener laid = () -> follow();
    boolean other() {
        return false;
    }"""))
        # A listener added by name is the field's, which is read where it is typed.
        self.assertEqual([], found("    void on(ViewTreeObserver o) {\n        o.addOnPreDrawListener(follow);\n    }"))

    def test_the_findings_name_the_file_and_line(self):
        with tempfile.TemporaryDirectory() as root:
            source = pathlib.Path(root) / "io" / "Layer.java"
            source.parent.mkdir()
            source.write_text("final class Layer {\n    private final OnPreDrawListener follow = () -> false;\n}\n", encoding="utf-8")
            self.assertEqual(["io/Layer.java:2: returns false"], predraw.findings(root))


if __name__ == "__main__":
    unittest.main()
