package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Keeps what a screen recording must not show off the screen while one runs.
 *
 * <p>The log is cleaned after the fact, but a video holds whatever was drawn: a reader who opens
 * the mirror settings in the middle of a recording would otherwise hand over the address of
 * their own server in the frames. So while the screen is being recorded, every settings row
 * is drawn through the same {@link Scrub} the log goes through — an address of the reader's own
 * reads {@code [your server]}, a key reads {@code [removed]} — and the dialogs that would show a
 * secret in a field to edit it decline to open until the recording stops.
 *
 * <p>Only what is drawn changes; nothing stored is touched.
 */
public final class OnScreen {
    @Nullable
    private static volatile Scrub scrub;

    private OnScreen() {}

    /** @return Whether the screen is being recorded right now. */
    public static boolean hiding() {
        return scrub != null;
    }

    /** Called as the screen recording starts, with what is to be kept off it. */
    static void startHiding(Context context) {
        try {
            scrub = Secrets.of(context);
            coverWhatIsBehind();
            // Whatever is on the screen now is drawn again, so that it is hidden from the first
            // frame of the recording rather than from the next thing that changes.
            android.app.Activity front = Recording.inFront();
            if (front != null) {
                View decor = front.getWindow().getDecorView();
                watch(decor);
                decor.post(decor::invalidate);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not work out what to hide: " + ex);
            // Hide by shape at least, rather than not at all.
            scrub = new Scrub(java.util.Collections.<String>emptyList(),
                    java.util.Collections.<String>emptyList(),
                    java.util.Collections.<String>emptyList());
        }
    }

    static void stopHiding() {
        scrub = null;
        // Everything changed for the recording goes back as it was, where the app has not
        // written something else there since. Without this a profile went on reading [you]
        // after the recording had stopped, until the app happened to draw it again.
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        main.post(() -> {
            uncoverEverything();
            java.util.List<java.util.Map.Entry<TextView, CharSequence[]>> changed;
            synchronized (replaced) {
                changed = new java.util.ArrayList<>(replaced.entrySet());
                replaced.clear();
            }
            for (java.util.Map.Entry<TextView, CharSequence[]> each : changed) {
                TextView words = each.getKey();
                CharSequence[] was = each.getValue();
                if (words != null && words.getText() != null
                        && words.getText().toString().equals(was[1].toString())) {
                    words.setText(was[0]);
                }
            }
        });
    }

    /** Each view changed while recording: what it said, and what it was made to say. */
    private static final java.util.Map<TextView, CharSequence[]> replaced =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Puts words on a view as they may be shown, remembering what they were so they can be put
     * back when the recording stops. Anything of ours that draws text that may be private
     * outside a settings row goes through this.
     */
    public static void setText(TextView words, @Nullable CharSequence said) {
        CharSequence shown = text(said);
        words.setText(shown);
        if (shown != said && said != null) {
            synchronized (replaced) {
                replaced.put(words, new CharSequence[]{said, words.getText()});
            }
        }
    }

    /** @return The text as it may be shown while the screen is being recorded. */
    public static CharSequence text(@Nullable CharSequence said) {
        Scrub hiding = scrub;
        if (hiding == null || said == null) {
            return said;
        }
        String clean = hiding.clean(said.toString());
        return clean.equals(said.toString()) ? said : clean;
    }

    /**
     * Called as any settings row is drawn. The row writes its own words after this is called,
     * so they are read back and cleaned once it has.
     */
    public static void row(View itemView) {
        if (scrub == null || itemView == null) {
            return;
        }
        itemView.post(() -> {
            clean(itemView.findViewById(android.R.id.title));
            clean(itemView.findViewById(android.R.id.summary));
        });
    }

    private static void clean(@Nullable View view) {
        if (!(view instanceof TextView)) {
            return;
        }
        TextView words = (TextView) view;
        CharSequence said = words.getText();
        if (text(said) != said) {
            setText(words, said);
        }
    }

    // region The pictures Recents keeps of screens that are not in front.

    /** Every one of the app's screens alive now, so that the ones behind can be covered. */
    private static final java.util.Map<android.app.Activity, Boolean> alive =
            java.util.Collections.synchronizedMap(
                    new app.morphe.extension.syncforreddit.ui.ScreenMap<android.app.Activity, Boolean>());

    /** The screens this covered, so only those are uncovered again. */
    private static final java.util.Map<android.app.Activity, Boolean> covered =
            java.util.Collections.synchronizedMap(
                    new app.morphe.extension.syncforreddit.ui.ScreenMap<android.app.Activity, Boolean>());

    static void created(android.app.Activity activity) {
        alive.put(activity, Boolean.TRUE);
    }

    static void destroyed(android.app.Activity activity) {
        alive.remove(activity);
        covered.remove(activity);
    }

    /**
     * Keeps Recents from showing a screen as it looked before the recording started.
     *
     * <p><b>Android keeps a picture of every task for Recents, taken as the task leaves the
     * screen</b>, and a task that left before the recording began still holds one with the
     * reader's name in it. Opening Recents in the middle of a recording then put that picture in
     * the video — measured: a profile left in the background showed its name in the Recents card
     * while everything drawn live read [you]. So every screen of the app that has left the screen
     * is marked secure, which Android draws in Recents as a blank card, and on Android 13 and
     * later every screen is told to take no picture at all. A screen coming back into sight is
     * uncovered before it draws, so the recording shows it as it is. One still in sight beneath
     * a see-through screen is never covered, or Android refuses a screenshot of the whole
     * screen.
     */
    private static void coverWhatIsBehind() {
        android.app.Activity front = Recording.inFront();
        java.util.List<android.app.Activity> every;
        synchronized (alive) {
            every = new java.util.ArrayList<>(alive.keySet());
        }
        for (android.app.Activity each : every) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    each.setRecentsScreenshotEnabled(false);
                }
                // Only a screen that has left the screen, never one still in sight: a subreddit
                // held open from the search panel is see-through over the feed, and the feed
                // covered beneath it had Android refuse the reader a screenshot of the whole
                // screen ("This app doesn't allow screenshots") and recorded that part black.
                if (each != front && each.getWindow().getDecorView().getWindowVisibility()
                        != View.VISIBLE) {
                    cover(each);
                }
            } catch (Throwable ex) {
                Logger.printDebug(() -> "record: could not cover a screen behind: " + ex);
            }
        }
    }

    private static void cover(android.app.Activity activity) {
        activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        covered.put(activity, Boolean.TRUE);
    }

    /** Called as a screen leaves the screen during a recording: it is covered then. */
    static void stopped(android.app.Activity activity) {
        if (scrub == null) {
            return;
        }
        try {
            cover(activity);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "record: could not cover a screen: " + ex);
        }
    }

    /**
     * Called as a screen comes back into sight, which is before it is in front where a
     * see-through screen is opened over it: it is uncovered then, so it is never hidden while it
     * can be seen.
     */
    static void started(android.app.Activity activity) {
        if (covered.remove(activity) != null) {
            try {
                activity.getWindow().clearFlags(
                        android.view.WindowManager.LayoutParams.FLAG_SECURE);
            } catch (Throwable ex) {
                Logger.printDebug(() -> "record: could not uncover a screen: " + ex);
            }
        }
    }

    /** Called as a screen comes to the front: it is uncovered, so that it is recorded. */
    static void inFront(android.app.Activity activity) {
        if (covered.remove(activity) != null) {
            try {
                activity.getWindow().clearFlags(
                        android.view.WindowManager.LayoutParams.FLAG_SECURE);
            } catch (Throwable ex) {
                Logger.printDebug(() -> "record: could not uncover a screen: " + ex);
            }
        }
        if (scrub != null && android.os.Build.VERSION.SDK_INT >= 33) {
            // A screen opened during the recording is not to leave a picture of itself either.
            activity.setRecentsScreenshotEnabled(false);
        }
    }

    private static void uncoverEverything() {
        java.util.List<android.app.Activity> every;
        synchronized (alive) {
            every = new java.util.ArrayList<>(alive.keySet());
        }
        for (android.app.Activity each : every) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    each.setRecentsScreenshotEnabled(true);
                }
                if (covered.remove(each) != null) {
                    each.getWindow().clearFlags(
                            android.view.WindowManager.LayoutParams.FLAG_SECURE);
                }
            } catch (Throwable ex) {
                Logger.printDebug(() -> "record: could not uncover a screen: " + ex);
            }
        }
        covered.clear();
    }

    // endregion

    // region Everything else in a window: the account names Sync draws.

    /** The windows already being watched, by any view in them. */
    private static final java.util.Map<View, Boolean> watched =
            java.util.Collections.synchronizedMap(new app.morphe.extension.syncforreddit.ui.ScreenMap<View, Boolean>());

    /**
     * Watches the window a view is in, so that while the screen is being recorded, nothing in
     * it is drawn with an account name, a key, or a server of the reader's.
     *
     * <p>Sync draws the signed-in account's name in a good many places — the drawer, a profile,
     * the reader's own comments, the account switcher — each in ordinary text views of its own,
     * which no one hook reaches. So the window's text is looked at before every frame while a
     * recording runs, which is as late as anything can be changed and still be what is drawn.
     * Nothing is looked at otherwise.
     *
     * <p>Called for every activity as it comes to the front, and for every one of Sync's sheets,
     * which are windows of their own.
     */
    public static void watch(@Nullable View inTheWindow) {
        // Nothing at all is attached unless the screen is being recorded, so a reader who never
        // records has not one listener more than before. A window already open when a
        // recording starts is caught then, from the screen in front; any other comes to the
        // front later and is caught as it does.
        if (inTheWindow == null || scrub == null || watched.containsKey(inTheWindow)) {
            return;
        }
        watched.put(inTheWindow, Boolean.TRUE);
        try {
            inTheWindow.getViewTreeObserver().addOnPreDrawListener(new Hiding(inTheWindow));
        } catch (Throwable ex) {
            watched.remove(inTheWindow);
            Logger.printDebug(() -> "record: could not watch a window: " + ex);
        }
    }

    /** Hides what is in one window while a recording runs, and takes itself off after. */
    private static final class Hiding implements android.view.ViewTreeObserver.OnPreDrawListener {
        private final java.lang.ref.WeakReference<View> window;

        Hiding(View inTheWindow) {
            window = new java.lang.ref.WeakReference<>(inTheWindow);
        }

        @Override
        public boolean onPreDraw() {
            View inTheWindow = window.get();
            if (inTheWindow == null) {
                return true;
            }
            if (scrub == null) {
                // The recording has stopped: gone for good, until the next one.
                try {
                    inTheWindow.getViewTreeObserver().removeOnPreDrawListener(this);
                } catch (Throwable ignored) {
                    // Its window has gone, which takes the listener with it.
                }
                watched.remove(inTheWindow);
                return true;
            }
            // A frame in which anything was changed is not drawn: the next one is, with the
            // change in it, so not one frame of the recording holds what was replaced.
            return !walk(inTheWindow.getRootView());
        }
    }

    /**
     * Shows a dialog of ours, watched like any other window. Every dialog this bundle builds is
     * shown through this, because a dialog is a window of its own that no activity's watching
     * reaches — and the S3 restore list, the dismissed alerts, and the S3 results all put an
     * account name or a server in one.
     */
    public static android.app.AlertDialog show(android.app.AlertDialog.Builder dialog) {
        android.app.AlertDialog shown = dialog.show();
        shown(shown);
        return shown;
    }

    /** Watches a dialog already shown. */
    public static void shown(@Nullable android.app.Dialog dialog) {
        try {
            if (dialog != null && dialog.getWindow() != null) {
                app.morphe.extension.syncforreddit.ui.style.Styles.dialog(dialog);
                app.morphe.extension.syncforreddit.ui.fonts.Everywhere.dialog(dialog);
                View decor = dialog.getWindow().getDecorView();
                watch(decor);
                if (scrub != null) {
                    decor.invalidate();
                }
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "record: could not watch a dialog: " + ex);
        }
    }

    /**
     * @return Words for a message the system draws — a toast, or Sync's own notice in passing —
     *         which no window of ours holds and so cannot be hidden once shown.
     */
    public static String said(@Nullable String message) {
        CharSequence shown = text(message);
        return shown == null ? null : shown.toString();
    }

    /** @return Whether anything was changed. */
    private static boolean walk(View view) {
        Scrub hiding = scrub;
        if (hiding == null || view == null || view.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            boolean changed = false;
            for (int at = 0; at < group.getChildCount(); at++) {
                changed |= walk(group.getChildAt(at));
            }
            return changed;
        }
        // Never a field being typed into: changing its text under the reader's fingers would
        // lose what they typed, and what they type is theirs to see.
        if (!(view instanceof TextView) || view instanceof android.widget.EditText) {
            return false;
        }
        TextView words = (TextView) view;
        CharSequence said = words.getText();
        java.util.List<Scrub.Edit> edits = hiding.edits(said);
        if (edits.isEmpty()) {
            return false;
        }
        // Edited in a copy that keeps the text's own styling and links, last first so that no
        // edit moves another.
        android.text.SpannableStringBuilder kept = new android.text.SpannableStringBuilder(said);
        for (int at = edits.size() - 1; at >= 0; at--) {
            Scrub.Edit edit = edits.get(at);
            kept.replace(edit.start, edit.end, edit.with);
        }
        words.setText(kept);
        synchronized (replaced) {
            replaced.put(words, new CharSequence[]{said, words.getText()});
        }
        return true;
    }

    // endregion

    /**
     * Asked before a dialog that shows a secret in a field opens.
     *
     * @return Whether it must not open now, in which case the reader has been told why.
     */
    public static boolean refuseEditing(@Nullable Context context) {
        if (scrub == null) {
            return false;
        }
        try {
            gb.p.d("Hidden while the screen is recorded. Stop recording to change this.");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: declined to show a secret while recording");
        }
        return true;
    }
}
