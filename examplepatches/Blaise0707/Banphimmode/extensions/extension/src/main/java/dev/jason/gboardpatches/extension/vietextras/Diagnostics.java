package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayDeque;
import java.util.Deque;

import dev.jason.gboardpatches.extension.BuildConfig;

/**
 * What the settings screen offers to copy when something looks wrong: sizes, colors and class
 * names of the keyboard's views. Never what was typed or what a view shows.
 */
final class Diagnostics {
    private static final String KEY = "diagnostics_";
    private static final int SLOTS = 3;
    private static final int MAX_LINES = 45;

    private static int next;
    private static final Deque<String> ERRORS = new ArrayDeque<>();
    private static String lastLetters = "never shown";
    private static String lastPanel = "never shown";
    private static int seenLetters;
    private static int seenPanels;

    private Diagnostics() {
    }

    static synchronized void error(String where, Throwable error) {
        Log.e(KeyboardHost.TAG, where + " failed", error);
        StackTraceElement[] trace = error.getStackTrace();
        String text = where + ": " + error + (trace.length > 0 ? " at " + trace[0] : "");
        if (ERRORS.contains(text)) return;
        if (ERRORS.size() >= 5) ERRORS.removeFirst();
        ERRORS.addLast(text);
    }

    /** Remembers the whole window for the last letter keyboard and the last other panel. */
    static void shown(View keys) {
        boolean letters = KeyboardHost.isLetters(keys);
        // They look the same every time, and this is work while someone types.
        if ((letters ? seenLetters++ : seenPanels++) >= 6) return;
        View root = keys.getRootView();
        // The panel may still get its final height.
        KeyboardHost.MAIN.postDelayed(() -> {
            String tree = tree(root, keys);
            if (letters) lastLetters = tree;
            else lastPanel = tree;
        }, 600);
    }

    static void window(View root, String event) {
        lastPanel = event + "\n" + tree(root, null);
    }

    private static String tree(View root, View keys) {
        try {
            StringBuilder out = new StringBuilder();
            if (keys != null) {
                out.append("target ").append(PanelHeight.target(keys)).append(" top ")
                        .append(KeyboardHost.keyboardTop(keys)).append('\n');
            }
            line(root, out);
            children(root, 1, new int[]{MAX_LINES}, out);
            return out.toString();
        } catch (RuntimeException e) {
            return e.toString();
        }
    }

    /** Remembers how a panel is built, in the last few slots. */
    static void panel(View view, String event) {
        try {
            StringBuilder out = new StringBuilder(event);
            KeyboardHost.Frame letters = KeyboardHost.letterFrame(view);
            out.append("\nletters ").append(describe(letters)).append(" top ")
                    .append(KeyboardHost.keyboardTop(view)).append('\n');
            for (View up = view; up != null;
                    up = up.getParent() instanceof View ? (View) up.getParent() : null) {
                out.append("^ ");
                line(up, out);
            }
            children(view, 1, new int[]{MAX_LINES}, out);
            ExtrasSettings.prefs(view.getContext()).edit()
                    .putString(KEY + next, out.toString()).apply();
            next = (next + 1) % SLOTS;
        } catch (RuntimeException ignored) {
            // Never worth a crash.
        }
    }

    private static void children(View view, int depth, int[] left, StringBuilder out) {
        if (!(view instanceof ViewGroup) || depth > 14) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getHeight() < KeyboardHost.dp(child, 60) || left[0]-- <= 0) continue;
            for (int d = 0; d < depth; d++) out.append(' ');
            line(child, out);
            children(child, depth + 1, left, out);
        }
    }

    private static void line(View view, StringBuilder out) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        out.append(view.getClass().getName()
                        .replace("com.google.android.libraries.inputmethod.", "~"))
                .append(' ').append(view.getTop()).append('+').append(view.getHeight())
                .append(" lp ").append(params == null ? "-" : params.height)
                .append(" min ").append(view.getMinimumHeight())
                .append(view.getVisibility() == View.VISIBLE ? "\n" : " hidden\n");
    }

    static String describe(KeyboardHost.Frame frame) {
        return frame == null ? "never seen" : frame.width + "x" + frame.height() + " toolbar "
                + (frame.keysTop - frame.top) + " window " + frame.window;
    }

    static synchronized String report(Context context) {
        SharedPreferences prefs = ExtrasSettings.prefs(context);
        StringBuilder out = new StringBuilder("Gboard Viet+ ").append(BuildConfig.PATCH_VERSION)
                .append(", ").append(Build.MODEL).append(", Android ").append(Build.VERSION.SDK_INT)
                .append("\nkeyboard ").append(describe(KeyboardHost.frame()))
                .append("\nmode ").append(KeyboardHost.describeMode())
                .append("\ncolors ").append(KeyboardTheme.current(context))
                .append("\nequal panels ").append(ExtrasSettings.equalPanels(context))
                .append(" limit ").append(KeyboardHost.describeTargets())
                .append("\nswipes ").append(TelexSwipe.status())
                .append("\ntyping ").append(TypingAssist.status())
                .append("\nlanguage key ").append(LanguageKey.status())
                .append("\nhints ").append(TypingHints.status(context))
                .append("\nmemory ").append(TypingMemory.status(context))
                .append("\nspace bar ").append(SpaceBar.status(context))
                .append("\nemoji bar ").append(EmojiBar.describe())
                .append("\nerrors ").append(ERRORS)
                .append("\n\nLETTERS ").append(lastLetters)
                .append("\nPANEL ").append(lastPanel);
        for (int i = 0; i < SLOTS; i++) {
            String saved = prefs.getString(KEY + i, null);
            if (saved != null) out.append("\n\n#").append(i).append(' ').append(saved);
        }
        return out.toString();
    }
}
