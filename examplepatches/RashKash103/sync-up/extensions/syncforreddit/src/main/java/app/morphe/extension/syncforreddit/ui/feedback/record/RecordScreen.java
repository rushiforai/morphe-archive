package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Recording a problem, as a screen of Sync's own settings.
 *
 * <p>Built from Sync's own rows, like every other screen of this bundle's, so what is offered
 * here looks like the rest of the settings: two switches for what goes with a recording, a row
 * that starts and stops it, a row that saves what just happened, and two that open Developer
 * options for glitches too quick to see.
 *
 * @noinspection unused
 */
public class RecordScreen extends pa.d {
    /** What the row on the front page points at, matching the integer the patch adds. */
    public static final int ID = 8300;

    private static final String SETTINGS =
            "com.laurencedawson.reddit_sync.ui.activities.PreferencesActivity";

    static final String START = "sync_up_record_start";

    static final String NOW = "sync_up_record_now";

    static final String LAST = "sync_up_record_last";

    public static final String SCREEN = "sync_up_record_screen";

    public static final String WITH_SETTINGS = "sync_up_record_settings";

    static final String ANIMATIONS = "sync_up_record_animations";

    static final String TAPS = "sync_up_record_taps";

    static final String HELP = "sync_up_record_help";

    /** The screen now open, so that coming back from somewhere can bring it up to date. */
    @Nullable
    private static volatile WeakReference<RecordScreen> showing;

    @Override
    public void C3(Bundle state, String rootKey) {
        t3(ResourceUtils.getIdentifier(ResourceType.XML, "cat_sync_up_record"));
        super.C3(state, rootKey);
        showing = new WeakReference<>(this);
        settle();
    }

    /** Opens the screen from anywhere. */
    public static void open(Context context) {
        try {
            Intent intent = new Intent(context, Class.forName(SETTINGS));
            intent.putExtra("mode", ID);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not open the screen: " + ex);
        }
    }

    /** Brings whatever is said on the screen up to date, where it is open. */
    static void refresh() {
        WeakReference<RecordScreen> held = showing;
        RecordScreen screen = held == null ? null : held.get();
        if (screen != null) {
            try {
                screen.settle();
            } catch (Throwable ex) {
                Logger.printDebug(() -> "record: could not bring the screen up to date: " + ex);
            }
        }
    }

    private void settle() {
        Preference start = y(START);
        if (start != null) {
            boolean going = Recording.isRecording();
            start.G0(going ? "Stop recording" : "Start recording");
            start.D0(going
                    ? "Recording since you started it. Tap to stop now, or tap Done on the "
                            + "floating button or in the notification."
                    : "Records what Sync does until the problem happens. Tap Done on the "
                            + "floating button right after it does: only the last minute or so "
                            + "of video is kept.");
            start.A0(tapped -> {
                Activity activity = activityOf(tapped.k());
                if (activity == null) {
                    return true;
                }
                if (Recording.isRecording()) {
                    Recording.stop(activity);
                } else {
                    Recording.start(activity, SyncUpSettings.flag(SCREEN, false),
                            SyncUpSettings.flag(WITH_SETTINGS, true));
                    say("Recording. Leave Settings, make the problem happen, then stop it.");
                }
                settle();
                return true;
            });
        }

        Preference now = y(NOW);
        if (now != null) {
            now.q0(!Recording.isRecording());
            now.A0(tapped -> {
                Recording.whatJustHappened(tapped.k());
                return true;
            });
        }

        Preference last = y(LAST);
        if (last != null) {
            last.H0(Finished.isWaiting() && !Recording.isRecording());
            last.A0(tapped -> {
                Activity activity = activityOf(tapped.k());
                if (activity != null) {
                    Finished.offerAgain(activity);
                }
                return true;
            });
        }

        Preference animations = y(ANIMATIONS);
        if (animations != null) {
            Context context = animations.k();
            boolean slowed = Animations.slowed(context);
            animations.G0(slowed ? "Put animations back to normal" : "Slow down animations");
            animations.D0(slowed
                    ? "Animations are at " + Animations.said(context) + ". Opens Developer "
                            + "options, where Animator duration scale goes back to 1x."
                    : "Opens Developer options. Set Animator duration scale to 5x or 10x so a "
                            + "quick glitch can be seen and recorded.");
            animations.A0(tapped -> {
                Animations.open(activityOf(tapped.k()), Animations.SCALE_ROW);
                return true;
            });
        }

        Preference help = y(HELP);
        if (help != null) {
            help.A0(tapped -> {
                app.morphe.extension.syncforreddit.help.Help.show(tapped.k(), "record-a-problem");
                return true;
            });
        }

        Preference taps = y(TAPS);
        if (taps != null) {
            taps.A0(tapped -> {
                Animations.open(activityOf(tapped.k()), Animations.TAPS_ROW);
                return true;
            });
        }
    }

    private static void say(String said) {
        try {
            gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(said));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: " + said);
        }
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** The name at the top of the screen, where the id is ours. */
    public static String titleFor(int id) {
        return id == ID ? "Record a problem" : null;
    }

    /** The screen, where the id is ours, and null for every other. */
    public static pa.d screenFor(int id) {
        try {
            if (id != ID) {
                return null;
            }
            RecordScreen screen = new RecordScreen();
            screen.a3(new Bundle());
            return screen;
        } catch (Exception ex) {
            Logger.printInfo(() -> "record: could not open the screen: " + ex);
            return null;
        }
    }
}
