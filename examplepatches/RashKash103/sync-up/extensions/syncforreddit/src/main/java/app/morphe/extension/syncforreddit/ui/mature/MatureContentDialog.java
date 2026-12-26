package app.morphe.extension.syncforreddit.ui.mature;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * Offers to turn on mature content, from the row under *Filters* or when a subreddit came back
 * as Reddit's stand-in post. One button, then the steps as they happen, then the result, all in
 * the one dialog. See {@link MatureContent} for the steps.
 *
 * @noinspection unused
 */
public final class MatureContentDialog {
    private MatureContentDialog() {}

    /** The row under *Filters* that opens this. */
    private static final String ROW = "sync_up_mature_content";

    /** What the row says once Reddit has said there is nothing left to do. */
    private static final String ALREADY_ON_ROW =
            "On. Your account moderates a community, so Reddit shows NSFW posts in Sync.";

    private static final String ALREADY_ON =
            "Your account moderates a community and has mature content turned on, so "
                    + "there's nothing else to do.";

    @Nullable
    private static volatile WeakReference<Activity> inFront;

    /** Subreddits already offered for in this run, so a feed loading a page at a time asks once. */
    private static final Set<String> offered = new HashSet<>();

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /** Called as the app starts, so the screen in front is known when Reddit's answer arrives. */
    public static void watch(Application application) {
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    inFront = new WeakReference<>(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    WeakReference<Activity> held = inFront;
                    if (held != null && held.get() == activity) {
                        inFront = null;
                    }
                }

                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mature content: could not watch the screens: " + ex);
        }
    }

    /** Wires the row under *Filters* as any settings screen loads. */
    public static void settle(pa.d screen) {
        if (screen == null || !isPatchIncluded()) {
            return;
        }
        try {
            Preference row = screen.y(ROW);
            if (row != null) {
                row.A0(tapped -> {
                    show(tapped.k(), null);
                    return true;
                });
                if (Boolean.TRUE.equals(MatureContent.known())) {
                    row.D0(ALREADY_ON_ROW);
                }
                WeakReference<Preference> held = new WeakReference<>(row);
                MatureContent.check(on -> {
                    Preference still = held.get();
                    if (on && still != null) {
                        still.D0(ALREADY_ON_ROW);
                    }
                });
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mature content: could not wire the row: " + ex);
        }
    }

    /**
     * Offers it after a subreddit came back as Reddit's stand-in post, once per subreddit per
     * run, and only to somebody signed in: nobody else can be given it.
     */
    static void offerFor(String subreddit) {
        String key = subreddit.toLowerCase(Locale.ROOT);
        synchronized (offered) {
            if (!offered.add(key)) {
                return;
            }
        }
        if (MatureContent.account() == null) {
            return;
        }
        WeakReference<Activity> held = inFront;
        Activity activity = held == null ? null : held.get();
        if (activity == null || activity.isFinishing()) {
            return;
        }
        activity.runOnUiThread(() -> show(activity, subreddit));
    }

    /**
     * @param subreddit The subreddit that came back hidden, said in the question; or null from
     *                  the settings row.
     */
    public static void show(Context context, @Nullable String subreddit) {
        try {
            float density = context.getResources().getDisplayMetrics().density;
            int pad = Math.round(24 * density);

            LinearLayout column = new LinearLayout(context);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setPadding(pad, Math.round(8 * density), pad, 0);

            TextView words = new TextView(context);
            words.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            String about = subreddit == null ? "" : "Reddit is hiding r/⁠" + subreddit
                    + "'s posts from Sync. ";
            words.setText(about + "Reddit only shows mature (18+) posts in apps like Sync to "
                    + "accounts that moderate a community. Sync Up can make you a private one, "
                    + "named after your account and seen only by you, and turn mature content on.");
            column.addView(words);

            LinearLayout line = new LinearLayout(context);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setVisibility(View.GONE);
            ProgressBar spinner = new ProgressBar(context);
            int spin = Math.round(22 * density);
            line.addView(spinner, new LinearLayout.LayoutParams(spin, spin));
            TextView status = new TextView(context);
            status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            LinearLayout.LayoutParams beside = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            beside.leftMargin = Math.round(14 * density);
            line.addView(status, beside);
            LinearLayout.LayoutParams below = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            below.topMargin = Math.round(20 * density);
            column.addView(line, below);

            AlertDialog dialog = OnScreen.show(new AlertDialog.Builder(context)
                    .setTitle("Show mature content?")
                    .setView(column)
                    .setNegativeButton("Not now", null)
                    .setPositiveButton("Turn on", null));
            if (dialog == null) {
                return;
            }
            Button go = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button cancel = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            spinner.setIndeterminateTintList(ColorStateList.valueOf(go.getCurrentTextColor()));
            boolean[] finished = {false};
            boolean[] started = {false};
            if (subreddit == null) {
                // From Settings, where the account may have nothing left to do. A subreddit
                // that came back hidden is offered the button whatever was last heard.
                Runnable alreadyOn = () -> {
                    if (started[0] || !dialog.isShowing()) {
                        return;
                    }
                    finished[0] = true;
                    dialog.setTitle("Mature content is on");
                    words.setText(ALREADY_ON);
                    go.setText("Done");
                    cancel.setVisibility(View.GONE);
                };
                if (Boolean.TRUE.equals(MatureContent.known())) {
                    alreadyOn.run();
                }
                MatureContent.check(on -> {
                    if (on) {
                        alreadyOn.run();
                    }
                });
            }
            go.setOnClickListener(tapped -> {
                if (finished[0]) {
                    dialog.dismiss();
                    return;
                }
                started[0] = true;
                go.setEnabled(false);
                cancel.setEnabled(false);
                dialog.setCancelable(false);
                line.setVisibility(View.VISIBLE);
                spinner.setVisibility(View.VISIBLE);
                status.setText("Starting…");
                MatureContent.turnOn(new MatureContent.Listener() {
                    @Override
                    public void step(String doing) {
                        status.setText(doing);
                    }

                    @Override
                    public void done(String said) {
                        finished[0] = true;
                        spinner.setVisibility(View.GONE);
                        status.setText(said + (subreddit == null ? ""
                                : " Pull down on the feed to load its posts."));
                        go.setText("Done");
                        go.setEnabled(true);
                        cancel.setVisibility(View.GONE);
                        dialog.setCancelable(true);
                    }

                    @Override
                    public void failed(String why) {
                        spinner.setVisibility(View.GONE);
                        status.setText(why);
                        go.setText("Try again");
                        go.setEnabled(true);
                        cancel.setEnabled(true);
                        dialog.setCancelable(true);
                    }
                });
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mature content: could not offer it: " + ex);
        }
    }
}
