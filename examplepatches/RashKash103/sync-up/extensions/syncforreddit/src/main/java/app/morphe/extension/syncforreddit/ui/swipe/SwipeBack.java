package app.morphe.extension.syncforreddit.ui.swipe;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Keeping the screen behind a post drawn while the post is being dragged off it.
 *
 * <p>Dragging a post sideways is meant to carry the feed in behind it. For that to happen the
 * activity has to tell the system it is translucent, so that the one underneath goes on being
 * drawn instead of being stopped. Sync asks for that by reaching for
 * {@code Activity.convertToTranslucent} through reflection, which is not part of the SDK; as the
 * platform tightened up on non-SDK interfaces the call stopped landing, and with nothing drawn
 * underneath the uncovered half of the screen is simply black. The app did not change — the
 * ground under it did.
 *
 * <p>There is a supported way to ask the same thing now: {@code Activity.setTranslucent}, public
 * since API 30, which the framework answers by doing exactly what the hidden call did. That is
 * used where it exists. Below it, nothing is claimed and Sync's own reflection runs as it always
 * did, which is where it still worked.
 *
 * @noinspection unused
 */
public final class SwipeBack {
    private SwipeBack() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /**
     * Called where Sync would reach for the hidden call to become translucent, which is the
     * moment a drag begins.
     *
     * @return Whether this has been dealt with and Sync's own attempt should not run.
     */
    public static boolean showWhatIsBehind(Activity activity) {
        return ask(activity, true);
    }

    /**
     * The same, where Sync turns the activity back into an ordinary opaque one: when the drag is
     * let go of without finishing, and when the activity goes.
     *
     * @return Whether this has been dealt with and Sync's own attempt should not run.
     */
    public static boolean stopShowingIt(Activity activity) {
        return ask(activity, false);
    }

    // region Keeping each change of translucency out of the way of a transition

    /*
     * **Every change of translucency is a window transition of its own**, and two of Sync's were
     * landing on top of the transitions that open and close screens. Measured with the window
     * manager's own transition log, opening posts from a subreddit held in the search panel:
     *
     * - Sync makes the window opaque just before it starts another screen (`I0` from its start
     *   helper). That is a `TO_BACK` of the feed beneath, and where it was still animating when
     *   the post was started, the post was collected into it and never had an `OPEN` of its own
     *   -- three opens in five. That is the post arriving see-through over a feed sliding away.
     * - A screen makes itself see-through 280ms after it resumes, while its own entry is still
     *   animating. That is a `TO_FRONT` of what is beneath, and the shell merged it into the
     *   `OPEN`, which ended 100ms in where it takes 450.
     *
     * Stock Sync never had either, because its hidden call stopped landing. So the first is
     * declined -- the window is made opaque when it is stopped, behind the screen that covered
     * it, where nobody sees the transition -- and the second is held until the entry is over.
     */

    /**
     * How long a window coming back is given before translucency goes ahead. It is never told
     * its entry is over -- only a window that has just been created is -- so this is what it
     * waits: the closes measured here ran about 320ms.
     */
    private static final long RETURN_LONGEST_MS = 650;

    /**
     * How long a window that has just been created is given to say its entry is over. It is told,
     * so this only guards against a platform that never says: on a loaded emulator the open did
     * not even begin until 560ms after it was asked for, and a shorter wait ran out 10ms before
     * the end of the entry it was waiting for.
     */
    private static final long ENTRY_LONGEST_MS = 2_000;

    /** Windows created and not yet resumed, which will be told when their entry is over. */
    private static final Set<Activity> NEW = Collections.newSetFromMap(new WeakHashMap<>());

    private static final Handler main = new Handler(Looper.getMainLooper());

    /** Windows between resuming and the end of their entry animation. */
    private static final Set<Activity> ENTERING =
            Collections.newSetFromMap(new WeakHashMap<>());

    /** Windows that asked to be see-through while entering, and are owed it once they have. */
    private static final Set<Activity> OWED = Collections.newSetFromMap(new WeakHashMap<>());

    /** Windows about to start another screen or to close, which Sync makes opaque first. */
    private static final Set<Activity> STARTING = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * Called from Sync's start helper just before it makes the window opaque and starts another
     * screen, and from its {@code finish} just before the same, so that the one request is
     * declined. Forgotten on the next pass of the main
     * thread whatever happens, so that a request which never came cannot swallow the next one.
     */
    public static void startingAnother(Activity activity) {
        try {
            if (!isPatchIncluded() || activity == null) return;
            STARTING.add(activity);
            main.post(() -> STARTING.remove(activity));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "swipe: could not note a screen starting: " + ex);
        }
    }

    /** Called from {@code onEnterAnimationComplete}, which the patch adds to Sync's screens. */
    public static void entered(Activity activity) {
        try {
            if (!isPatchIncluded() || activity == null) return;
            if (ENTERING.remove(activity)) {
                payOwed(activity, "its entry is over");
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "swipe: could not finish an entry: " + ex);
        }
    }

    private static void payOwed(Activity activity, String why) {
        if (OWED.remove(activity) && !activity.isFinishing()) {
            Logger.printInfo(() -> "swipe: " + activity.getClass().getSimpleName()
                    + " made see-through now that " + why);
            ask(activity, true);
        }
    }

    // endregion

    private static boolean ask(Activity activity, boolean translucent) {
        try {
            if (!isPatchIncluded() || activity == null
                    || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                // Nothing claimed: Sync asks the way it always did.
                return false;
            }

            if (!translucent && STARTING.remove(activity)) {
                // Claimed and not done, so neither the supported call nor Sync's own runs. See
                // the region above: this is the transition the new screen was swallowed by.
                Logger.printInfo(() -> "swipe: " + activity.getClass().getSimpleName()
                        + " left as it is while it starts another screen or closes");
                return true;
            }
            if (translucent && ENTERING.contains(activity)) {
                OWED.add(activity);
                Logger.printInfo(() -> "swipe: " + activity.getClass().getSimpleName()
                        + " held opaque until its entry is over");
                return true;
            }
            if (!translucent) {
                OWED.remove(activity);
            }

            if (translucent && activity.isTaskRoot() && !openedOverOurs(activity)) {
                // **Nothing of the app is behind this one, so being see-through shows the
                // wallpaper.** Sync asks for translucency in `onPostResume` and gives it back in
                // `onStop`, so a window carries it for its whole visible life rather than only
                // while a drag is in flight. That is right for a post drawn over the feed, which
                // sits in the same task: the feed is what shows through. A subreddit opened by
                // holding it in the search panel is started in a task of its own, though, and a
                // see-through window at the root of a task has nothing behind it but whatever
                // the system is compositing -- the home screen, or another task. It surfaced as
                // the wallpaper appearing for a frame or two while a post was opening, and as
                // "a completely different window" the rest of the time.
                //
                //
                // **Except where what is behind it is known to be ours.** A subreddit held in the
                // search panel is started over the feed, in a task of its own, and until the app
                // leaves the screen the feed's task is the one directly beneath it -- so being
                // see-through there is exactly what a swipe back wants. See `Watcher`.
                //
                // Declined rather than answered, so Sync's own hidden call runs exactly as it
                // does without this patch and the window stays opaque.
                Logger.printInfo(() -> "swipe: " + activity.getClass().getSimpleName()
                        + " is the root of its task and was not opened over ours, so there is"
                        + " nothing of ours to show behind it");
                return false;
            }

            boolean answered = activity.setTranslucent(translucent);
            Logger.printInfo(() -> "swipe: setTranslucent(" + translucent + ") answered "
                    + answered);
            // Claimed whatever it answered. Turning translucency off answers false by design,
            // and asking twice over through the hidden call would only fail again.
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "swipe: could not set translucency: " + ex);
            return false;
        }
    }

    /**
     * Tasks whose root was opened over another task of ours and which have stayed on the screen
     * since. Touched from lifecycle callbacks and from Sync's own calls, all on the main thread.
     */
    private static final Set<Integer> OPENED_OVER_OURS = new HashSet<>();

    private static boolean watching;

    /** Called as the application starts, before any activity exists. */
    public static void watch(Application application) {
        try {
            if (watching || application == null) return;
            application.registerActivityLifecycleCallbacks(new Watcher());
            watching = true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "swipe: could not watch the activities: " + ex);
        }
    }

    private static boolean openedOverOurs(Activity activity) {
        return OPENED_OVER_OURS.contains(activity.getTaskId());
    }

    /**
     * Says, of a window at the root of a task, whether what is composited beneath it is known to
     * be the app's own.
     *
     * <p><b>It is known at one moment and for as long afterwards as the app stays on the
     * screen.</b> A task started from a window of ours that is still there -- in front a moment
     * ago, and not on its way out -- sits directly above that window's task, so the feed is what
     * shows through. Nothing foreign can come between the two while some window of the app is
     * still visible: an opaque screen of ours covering the subreddit puts nothing beneath it,
     * and closing it shows the subreddit over the feed again. What *can* put the launcher or
     * another app beneath it is the app leaving the screen altogether -- going home, switching
     * apps, opening recents -- so that is the one thing that clears the note, and nothing
     * afterwards can earn it back.
     *
     * <p><b>A rotation or a fold stops every activity and starts it again</b>, and an app with
     * one window on the screen passes through having none. That is not the app leaving, so it
     * does not count; the note is kept against the task id rather than the activity, because the
     * task survives the rebuild and the activity does not.
     *
     * <p>Anything this cannot see is opaque, which is what the fix was before this: a window
     * opened from a link in another app, one rebuilt after the process was killed, and one whose
     * opener was finishing as it opened -- `HomeActivity` handing over to the feed is that.
     */
    private static final class Watcher implements Application.ActivityLifecycleCallbacks {
        private int started;

        @Nullable
        private WeakReference<Activity> inFront;

        @Override
        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle saved) {
            NEW.add(activity);
            try {
                Activity opener = inFront == null ? null : inFront.get();
                if (saved != null || started == 0 || opener == null || opener.isFinishing()) {
                    return;
                }

                int task = activity.getTaskId();
                if (task != opener.getTaskId()) {
                    OPENED_OVER_OURS.add(task);
                    Logger.printInfo(() -> "swipe: " + activity.getClass().getSimpleName()
                            + " opened in task " + task + " over "
                            + opener.getClass().getSimpleName() + " in task "
                            + opener.getTaskId());
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "swipe: could not read where a window opened: " + ex);
            }
        }

        @Override
        public void onActivityStarted(@NonNull Activity activity) {
            started++;
        }

        @Override
        public void onActivityResumed(@NonNull Activity activity) {
            inFront = new WeakReference<>(activity);
            // Every resume is an entry: opening, and coming back as what covered it closes.
            ENTERING.add(activity);
            WeakReference<Activity> held = new WeakReference<>(activity);
            main.postDelayed(() -> {
                Activity still = held.get();
                if (still != null && ENTERING.remove(still)) {
                    payOwed(still, "no end of its entry was reported");
                }
            }, NEW.remove(activity) ? ENTRY_LONGEST_MS : RETURN_LONGEST_MS);
        }

        @Override
        public void onActivityPaused(@NonNull Activity activity) {
            // Sync asks again as it resumes, so nothing owed survives the window going.
            ENTERING.remove(activity);
            OWED.remove(activity);
        }

        @Override
        public void onActivityStopped(@NonNull Activity activity) {
            started = Math.max(0, started - 1);
            if (started == 0 && !activity.isChangingConfigurations()
                    && !OPENED_OVER_OURS.isEmpty()) {
                Logger.printInfo(() -> "swipe: the app left the screen, so nothing is known to"
                        + " be behind tasks " + OPENED_OVER_OURS);
                OPENED_OVER_OURS.clear();
            }
        }

        @Override
        public void onActivitySaveInstanceState(@NonNull Activity activity,
                                                @NonNull Bundle outState) {}

        @Override
        public void onActivityDestroyed(@NonNull Activity activity) {}
    }
}
