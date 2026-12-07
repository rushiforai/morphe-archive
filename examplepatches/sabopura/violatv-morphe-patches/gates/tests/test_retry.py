import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import retry  # noqa: E402


def hook(body, bridges="    static void bind(Object row) {\n    }\n    static String urlOf(Object request) {\n        return null;\n    }\n"):
    return "final class Hook {\n" + body + "\n" + bridges + "}\n"


class Retry(unittest.TestCase):
    def calls(self, body):
        return [call for _, call in retry.retried(hook(body))]

    def test_a_bridge_called_again_after_the_catch_is_found(self):
        self.assertEqual(["bind(row)"], self.calls("""
    public static void hook(Object row) {
        boolean bound = false;
        try {
            bind(row);
            bound = true;
            paint(row);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!bound) bind(row);
    }"""))

    def test_a_call_again_in_a_finally_is_found(self):
        self.assertEqual(["bind(row)"], self.calls("""
    public static void hook(Object row) {
        try {
            bind(row);
        } finally {
            bind(row);
        }
    }"""))

    def test_a_read_again_in_a_ternary_or_in_the_catch_is_found(self):
        self.assertEqual(["urlOf(request)"], self.calls("""
    public static String url(Object request) {
        String url = null;
        boolean read = false;
        try {
            url = urlOf(request);
            read = true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return read ? url : urlOf(request);
    }"""))
        self.assertEqual(["urlOf(request)"], self.calls("""
    public static String url(Object request) {
        try {
            return proxied(urlOf(request));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return urlOf(request);
        }
    }"""))

    def test_a_method_of_twitchs_object_called_again_is_found_after_a_second_catch_too(self):
        self.assertEqual(["versions.get(key)"], self.calls("""
    public static Object badge(Map<?, ?> versions, Object key) {
        Object url = null;
        boolean read = false;
        try {
            url = versions.get(key);
            read = true;
            note(url, key);
        } catch (ClassCastException notABadgeKey) {
            // Another map.
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return read ? url : versions.get(key);
    }"""))

    def test_the_right_shapes_are_not_reported(self):
        # Twitch's code once, its error thrown on; a decision made first; ViolaTV's own undoing; Twitch's own input.
        self.assertEqual([], self.calls("""
    public static void hook(Object row) {
        boolean bound = false;
        try {
            bind(row);
            bound = true;
            paint(row);
        } catch (Throwable error) {
            if (!bound) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    public static boolean add(List<Object> list, Object item) {
        boolean hide = false;
        try {
            hide = hidden(item);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return !hide && list.add(item);
    }

    static void hide(View decor) {
        try {
            for (int button = 0; button < 3; button++) putBack(button, decor);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            for (int button = 0; button < 3; button++) putBack(button, decor);
        }
    }

    static void putBack(int button, View decor) {
        decor.setVisibility(button);
    }

    public static void sections(Object shown, List<Object> sets) {
        boolean done = false;
        try {
            bind(withOurs(sets));
            done = true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!done) bind(sets);
    }"""))

    def test_comments_and_text_do_not_count(self):
        self.assertEqual([], self.calls("""
    public static void hook(Object row) {
        try {
            bind(row);
        } catch (Throwable error) {
            // without ViolaTV it would be bind(row) again
            Trace.note(FEATURE, "bind(row) failed");
        }
    }"""))

    def test_pending_retries_pass_until_they_are_gone_then_fail(self):
        found = ["a/B.java:5: bind(row)", "a/C.java:9: urlOf(request)"]
        self.assertEqual(["CALLED AGAIN a/C.java:9: urlOf(request)"], retry.problems(found, {"a/B.java: bind(row)"}))
        self.assertEqual(["NO LONGER FOUND (remove it from PENDING) a/B.java: bind(row)"], retry.problems([], {"a/B.java: bind(row)"}))


if __name__ == "__main__":
    unittest.main()
