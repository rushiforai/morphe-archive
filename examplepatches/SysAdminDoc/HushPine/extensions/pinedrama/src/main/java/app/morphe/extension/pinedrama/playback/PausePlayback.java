/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.playback;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.blockauthor.FeedVisibility;
import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.preference.SettingsUi;
import app.morphe.extension.pinedrama.wellbeing.FeedEpisodes;
import app.morphe.extension.pinedrama.wellbeing.SessionBudget;
import app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay;
import app.morphe.extension.pinedrama.wellbeing.SessionPlaybackHold;

import java.lang.ref.WeakReference;

/**
 * The switches that keep the feed from starting by itself.
 *
 * <p>Coming back to the app starts the feed again, and so does opening it from its icon. Both are
 * moments a reader hasn't asked for a video yet, so with the switch for one on, the feed waits for
 * a tap ({@link Settings#NO_RESUME_ON_FOREGROUND}, {@link Settings#PAUSE_FIRST_VIDEO}). This also
 * follows the app going away and coming back for the rest of Screen time.
 *
 * <p>The wait asks for the audio focus, which is how one app tells another to stop. PineDrama's
 * player can play on through that, so it also pauses the video on screen with PineDrama's own
 * pause, the one the session hold uses ({@link SessionPlaybackHold#pauseForSwitch}), and hands
 * back only the video it paused. The hold owns the focus while it is up, and it covers the feed
 * and swallows the touches, so nothing here acts during one.
 */
public final class PausePlayback {
    /** Written from the audio focus callback, which is not guaranteed to be the main thread. */
    private static volatile boolean quietened;
    private static WeakReference<Activity> quietOwnerReference = new WeakReference<>(null);
    private static WeakReference<Object> quietPageReference = new WeakReference<>(null);

    /**
     * Held while the feed is waiting for a tap. Nothing is done with the callbacks beyond the one
     * case that has to be handled: losing the focus for good drops this off the focus stack, so
     * the flag has to follow or nothing would ever ask again.
     */
    private static final AudioManager.OnAudioFocusChangeListener QUIET = change -> {
        if (change == AudioManager.AUDIOFOCUS_LOSS) quietened = false;
    };

    private static WeakReference<View> catcherReference = new WeakReference<>(null);
    /** Watches the feed go away under the catcher, so the catcher goes with it. */
    private static android.view.ViewTreeObserver.OnGlobalLayoutListener feedWatcher;
    private static WeakReference<ViewGroup> watchedRootReference = new WeakReference<>(null);
    /** Layout passes in a row that found the catcher taken off and put it back. */
    private static int putsBack;
    /** A root that takes the catcher off on every pass is left alone after this many tries. */
    static final int MAX_PUTS_BACK = 5;
    private static boolean installed;
    /** The application whose screens are followed already, so nothing is followed twice. */
    private static WeakReference<Application> followed = new WeakReference<>(null);
    /** PineDrama's screens that are started, weakly: the app is away once the last one stops. */
    private static final java.util.Set<Activity> STARTED =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /**
     * True once the app has been away. A resume that follows no pause is a dialog closing over
     * an activity that never left, and the reader did not go anywhere.
     */
    private static boolean wasAway;

    /** The feed's activity, from install: only its resumes are the feed coming up. None before it. */
    private static Class<?> feedClass;

    /**
     * Set at install when this process started from the launcher, and spent at the feed's first
     * resume either way. A link, a notification or a shortcut starts PineDrama for something else,
     * and a hold in front of it would only be in the way.
     */
    private static boolean firstStartPending;
    /** The tap came, so the sound the held video asked for is given to it. */
    private static boolean firstTapReceived;

    /** The extras that mark a start as a notification's: the tab it names, and what PineDrama's push check reads. */
    private static final String[] NOTIFICATION_EXTRAS = {
            "com.ss.android.ugc.aweme.intent.extra.EXTRA_AWEME_PUSH_TAB",
            "from_notification", "push_id", "is_from_push"};

    private PausePlayback() {
    }

    // ------------------------------------------------------------------ coming back to the app

    /**
     * Called from the main activity's onCreate, and does its work once for the whole process: an
     * activity is created again on a configuration change the host does not swallow.
     */
    public static void install(Activity activity) {
        install(activity, null);
    }

    /**
     * {@link #install(Activity)} with onCreate's saved state. Android hands one back when it
     * builds PineDrama's screen again after closing it in the background, as a reopen from Recents
     * does, and the intent it comes with is still the launcher's from the first start.
     */
    public static void install(Activity activity, Bundle state) {
        try {
            if (activity == null || activity.getApplication() == null) return;
            follow(activity.getApplication());
            if (installed) return;
            installed = true;
            // The feed's first start isn't a return, even when another screen was up before it.
            wasAway = false;
            feedClass = activity.getClass();
            firstStartPending = state == null && startedFromTheLauncher(activity.getIntent());
            // The page asks for the sound before onActivityResumed puts the catcher up.
            if (firstStartPending && firstVideoWanted()) FeedMute.holdForFirstTap();
            // Called from onCreate, ahead of this activity's own start, which adds it again.
            STARTED.add(activity);
        } catch (Throwable error) {
            Logger.printException(() -> "Could not get the feed's first start ready", error);
        }
    }

    /**
     * Follows PineDrama's screens, once per application: a second registration would quieten the
     * feed twice for one return. Screen time calls this as the application starts, since Android
     * can bring PineDrama back on an episode after closing it, with no main activity to call
     * {@link #install} (S25, 48.3.3, 2026-12-22: the hold was gone and the episode played on).
     * Reads no setting itself, since PineDrama has barely started then.
     */
    public static void follow(Application application) {
        try {
            if (application == null || followed.get() == application) return;
            followed = new WeakReference<>(application);
            // These callbacks come for every activity in the process, and a screen of PineDrama's
            // own that covered the feed (messages, a web page, HushPine's settings) pauses on the
            // way back with the feed's player already stopped, so the feed's own are told apart.
            application.registerActivityLifecycleCallbacks(
                    new Application.ActivityLifecycleCallbacks() {
                        // Before the activity's own lifecycle observers, where PineDrama's player
                        // stops, so the reader's play state is still there to read. Android 9 and
                        // older have no such callback: there the observers run before any the
                        // application gets, so Keep paused has nothing true to read and stays out.
                        @Override public void onActivityPrePaused(Activity paused) {
                            if (paused.getClass() == feedClass) KeepPaused.onLeaving(paused);
                        }

                        @Override public void onActivityPreResumed(Activity resumed) {
                            if (resumed.getClass() == feedClass) KeepPaused.onReturning();
                        }

                        @Override public void onActivityResumed(Activity resumed) {
                            onForeground(resumed);
                            FeedEpisodes.onResumed(resumed);
                        }

                        @Override public void onActivityPaused(Activity paused) {
                        }

                        // Gone only when the last of PineDrama's screens stops. Coming back from
                        // messages or HushPine's settings resumes the feed first and stops the
                        // other screen after, and taking that stop for leaving froze the hold's
                        // countdown and gated the feed behind a tap nobody had left for.
                        @Override public void onActivityStopped(Activity stopped) {
                            if (STARTED.remove(stopped) && STARTED.isEmpty()) onBackground();
                            // The feed going behind another of PineDrama's screens still lets go of
                            // what it held: kept, it paused whatever played on the screen in
                            // front, an episode opened from the feed.
                            else if (stopped.getClass() == feedClass) letGo();
                        }

                        @Override public void onActivityCreated(Activity created, Bundle state) {
                            FeedEpisodes.onCreated(created, state);
                        }

                        @Override public void onActivityStarted(Activity started) {
                            STARTED.add(started);
                        }

                        @Override public void onActivitySaveInstanceState(
                                Activity saved, Bundle state) {
                            FeedEpisodes.onSaveState(saved, state);
                        }

                        @Override public void onActivityDestroyed(Activity destroyed) {
                            FeedEpisodes.onDestroyed(destroyed);
                        }
                    });
        } catch (Throwable error) {
            Logger.printException(() -> "Could not follow the app coming back", error);
        }
    }

    /**
     * The app is no longer on screen.
     *
     * <p>Stopped rather than paused: a dialog or an in-app screen over the feed pauses the
     * activity without the reader having gone anywhere, and gating the feed behind a tap for
     * that is not what the row says. And nothing this holds survives the app going away.
     */
    static void onBackground() {
        wasAway = true;
        letGo();
        SessionLockOverlay.onBackground();
    }

    private static boolean firstVideoWanted() {
        return Settings.PAUSE_FIRST_VIDEO.get() && !SessionBudget.isLocked();
    }

    static void onForeground(Activity activity) {
        SessionLockOverlay.onForeground();
        try {
            Activity quietOwner = quietOwnerReference.get();
            if (quietOwner != null && quietOwner != activity) letGo();
            if (firstStartPending && activity != null && activity.getClass() == feedClass) {
                firstStartPending = false;
                // At the first resume the tab bar isn't drawn yet and the feed reads as showing.
                // If the app opens on another tab, the catcher's watch takes it down at once.
                if (firstVideoWanted() && FeedVisibility.isOnFeed(activity)) {
                    quieten(activity);
                    waitForATap(activity);
                    return;
                }
                FeedMute.cancelFirstTap();
            }
            if (!wasAway) return;
            wasAway = false;
            if (!Settings.NO_RESUME_ON_FOREGROUND.get()) return;
            // A hold is already covering the feed and already has the sound.
            if (SessionBudget.isLocked()) return;
            if (activity == null || !FeedVisibility.isOnFeed(activity)) return;
            quieten(activity);
            waitForATap(activity);
        } catch (Throwable error) {
            Logger.printException(() -> "Could not hold the feed on returning", error);
        }
    }

    /**
     * A tap on PineDrama's icon, as the launcher sends it: no page, link or notification tab in
     * the intent, and none of the extras PineDrama's own push check reads, which some of its
     * notifications put on the launcher's own intent. A reopen from Recents after Android closed
     * PineDrama carries that intent too, and plays: the reader was already watching. It's marked
     * as launched from history only once PineDrama's screen itself is gone, so the saved state
     * {@link #install(Activity, Bundle)} gets covers the rest.
     */
    static boolean startedFromTheLauncher(Intent intent) {
        if (intent == null
                || !Intent.ACTION_MAIN.equals(intent.getAction())
                || !intent.hasCategory(Intent.CATEGORY_LAUNCHER)
                || intent.getData() != null
                || (intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) {
            return false;
        }
        for (String extra : NOTIFICATION_EXTRAS) {
            if (intent.hasExtra(extra)) return false;
        }
        return true;
    }

    /**
     * Waits for the reader to say they want the feed, by taking the first tap and nothing else.
     *
     * <p>It stops above the tab bar, for the reason the hold's own panel does: messages, a
     * profile and search have to stay one tap away, and a reader who comes back to open their
     * messages should not have to tap twice.
     */
    private static void waitForATap(Activity activity) {
        removeCatcher();
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) {
            unquieten();
            return;
        }
        String label = L10n.t(activity, "Tap to start the feed");
        FrameLayout catcher = new FrameLayout(activity);
        catcher.setBackgroundColor(Color.TRANSPARENT);
        catcher.setContentDescription(label);
        catcher.setClickable(true);
        SessionLockOverlay.keepTheWheel(catcher);
        catcher.setFocusable(true);
        // Its whole job is to be pressed, so it is offered as something to press. Without the
        // role a reader lands on an unnamed View and is told the label with no way to act on it.
        SettingsUi.markAsButton(catcher);
        // Said once as the catcher arrives, the way a dialog announces itself, rather than only
        // when a screen reader happens to swipe onto it.
        if (android.os.Build.VERSION.SDK_INT >= 28) catcher.setAccessibilityPaneTitle(label);

        // The catcher was transparent, so a frozen, silent feed was all anyone saw. The label
        // says what the stop is and what ends it. The catcher speaks for it, so it is not a
        // second stop for a screen reader.
        TextView hint = SettingsUi.text(activity, label, 14, SettingsUi.OVERLAY_TEXT, Typeface.BOLD);
        hint.setBackground(SettingsUi.overlayChip(activity, SettingsUi.RADIUS_OVERLAY));
        int side = SettingsUi.dp(activity, 16);
        int ends = SettingsUi.dp(activity, 10);
        hint.setPadding(side, ends, side, ends);
        hint.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        catcher.addView(hint, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER));

        catcher.setOnClickListener(view -> {
            if (catcherReference.get() != view) return;
            removeCatcher();
            firstTapReceived = true;
            unquieten();
        });
        cover(activity, root, catcher);
    }

    /** Puts a catcher over the feed, above the tab bar and under any hold, and keeps it there. */
    private static void cover(Activity activity, ViewGroup root, View catcher) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.bottomMargin = SessionLockOverlay.navigationHeight(activity, root);
        // Under a feed lock's hold, which keeps the touches and the first Tab stop: a catcher
        // over it was pressed first and could start the feed behind the lock.
        root.addView(catcher, SessionLockOverlay.indexUnderTheHold(root), params);
        catcherReference = new WeakReference<>(catcher);
        // Covers the feed for anyone looking at it, so it covers the feed for anyone swiping
        // through it with a screen reader as well; otherwise TalkBack walks straight through
        // to the like and comment buttons underneath. The tab bar it stops above stays in reach.
        SessionLockOverlay.hideBehind(root, catcher, true,
                SessionLockOverlay.navigationBar(activity, root));
        SessionLockOverlay.curtainWhatWentUnder(root);
        watchTheFeed(activity, root, catcher);
    }

    /**
     * Takes the catcher down when the feed goes away under it.
     *
     * <p>The tab bar is left clear so Profile and Inbox stay one tap away, but the page that
     * arrives is drawn under the same content root, so the catcher stayed up over it: the first
     * tap there was eaten, and the sound was held for a feed nobody was looking at. The same
     * question the chips ask of the tree answers this one.
     */
    private static void watchTheFeed(Activity activity, ViewGroup root, View catcher) {
        stopWatchingTheFeed();
        putsBack = 0;
        // Held here, not only weakly: once PineDrama takes the catcher off, nothing else holds it,
        // and one collected before it was put back would leave its curtain over the feed.
        feedWatcher = () -> {
            try {
                if (catcherReference.get() != catcher) {
                    stopWatchingTheFeed();
                    return;
                }
                if (!FeedVisibility.isOnFeed(activity)) {
                    removeCatcher();
                    unquieten();
                    return;
                }
                // Taken off the page, as by a content root PineDrama rebuilt, while the feed still
                // waits for its tap. Dropped, it would leave the feed curtained with nothing on
                // top to tap, or start it without the tap Pause first video asks for.
                if (catcher.getParent() != root) {
                    // A root that strips what it doesn't know on every pass takes it off as fast
                    // as it goes back, and each addView asks for the next pass, so the two would
                    // lay out every frame for as long as the feed waits. After a few tries the
                    // curtain lifts and the video stays stopped for PineDrama's own tap to start.
                    if (++putsBack > MAX_PUTS_BACK) {
                        Logger.printDebug(() -> "PineDrama kept taking the catcher off, so it's let go");
                        removeCatcher();
                        handBack(false);
                        return;
                    }
                    if (catcher.getParent() instanceof ViewGroup) {
                        ((ViewGroup) catcher.getParent()).removeView(catcher);
                    }
                    root.addView(catcher, SessionLockOverlay.indexUnderTheHold(root));
                } else {
                    putsBack = 0;
                }
                // On a cold start the tab bar is drawn after the catcher goes up, so the room
                // left for it is measured again until it's there.
                if (catcher.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) catcher.getLayoutParams();
                    int clear = SessionLockOverlay.navigationHeight(activity, root);
                    if (params.bottomMargin != clear) {
                        params.bottomMargin = clear;
                        catcher.setLayoutParams(params);
                    }
                }
                // Every pass: views PineDrama adds beside the tab bar's parents after the catcher
                // went up are behind it too.
                SessionLockOverlay.hideBehind(root, catcher, true,
                        SessionLockOverlay.navigationBar(activity, root));
                if (putsBack > 0) SessionLockOverlay.curtainWhatWentUnder(root);
            } catch (Throwable error) {
                // Runs inside PineDrama's layout pass, where a throw would take the app down.
                Logger.printException(() -> "Could not keep the catcher over the feed", error);
            }
        };
        watchedRootReference = new WeakReference<>(root);
        root.getViewTreeObserver().addOnGlobalLayoutListener(feedWatcher);
    }

    private static void stopWatchingTheFeed() {
        ViewGroup root = watchedRootReference.get();
        watchedRootReference = new WeakReference<>(null);
        if (root != null && feedWatcher != null) {
            root.getViewTreeObserver().removeOnGlobalLayoutListener(feedWatcher);
        }
        feedWatcher = null;
    }

    /** Hands the sound and the catcher back as the app goes away. */
    private static void letGo() {
        removeCatcher();
        handBack(false);
    }

    private static void removeCatcher() {
        stopWatchingTheFeed();
        View catcher = catcherReference.get();
        catcherReference = new WeakReference<>(null);
        if (catcher == null) return;
        // Lifted even when PineDrama already took the catcher off: what it curtained still is.
        ViewGroup parent = catcher.getParent() instanceof ViewGroup ? (ViewGroup) catcher.getParent() : null;
        SessionLockOverlay.hideBehind(parent, catcher, false);
        if (parent != null) parent.removeView(catcher);
    }

    // ------------------------------------------------------------------ the sound itself

    @SuppressWarnings("deprecation")
    private static void quieten(Activity activity) {
        Object page = FeedVisibility.playbackPage(activity);
        if (quietOwnerReference.get() != activity || quietPageReference.get() != page) {
            firstTapReceived = false;
            SessionPlaybackHold.releaseForSwitch(false);
        }
        quietOwnerReference = new WeakReference<>(activity);
        quietPageReference = new WeakReference<>(page);
        SessionPlaybackHold.pauseForSwitch();
        if (quietened) return;
        // With PineDrama's own requests turned down, by Mute feed videos or while the first video
        // waits, this one would only pause another app's music. The pause above still stops the
        // video at its first frame.
        if (FeedMute.isHoldingFocus()) return;
        AudioManager audio = audioManager();
        if (audio == null) return;
        try {
            // The request-object form arrived in API 26 and this runs from 23. The older call is
            // deprecated rather than gone, and it is the one both understand.
            audio.requestAudioFocus(QUIET, AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            quietened = true;
        } catch (Exception refused) {
            Logger.printDebug(() -> "Could not take the audio focus to pause the feed");
        }
    }

    /** Hands the feed back once the catcher has gone, playing again only where the reader still is. */
    private static void unquieten() {
        if (catcherReference.get() != null) return;
        Activity owner = quietOwnerReference.get();
        Object page = quietPageReference.get();
        boolean resume = ownsForeground(owner) && page != null
                && samePage(page, FeedVisibility.playbackPage(owner), owner);
        if (firstTapReceived && resume && !SessionBudget.isLocked()) FeedMute.onFirstTap();
        handBack(resume);
    }

    /** A page opened over the feed must not carry the feed's wait to its own player. */
    public static void onPlaybackPageChanged() {
        Activity owner = quietOwnerReference.get();
        if (owner == null) return;
        Object page = FeedVisibility.playbackPage(owner);
        if (!samePage(quietPageReference.get(), page, owner)) letGo();
        else quietPageReference = new WeakReference<>(page);
    }

    /** A cold Home page may obtain its first pager without a navigation. */
    private static boolean samePage(Object expected, Object current, Activity activity) {
        if (expected == current) return true;
        if (activity == null || expected != activity || !(current instanceof View)) return false;
        View home = FeedVisibility.homeTabView(activity);
        return (home == null || home.isSelected())
                && SessionPlaybackHold.switchPlayerNotReplaced();
    }

    /** The cover still belongs to the page in front. */
    private static boolean ownsForeground(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        Activity visible = Utils.getVisibleActivity();
        return visible == null || visible == activity;
    }

    /** With {@code resume} false the video is left as PineDrama has it, which going away wants. */
    @SuppressWarnings("deprecation")
    private static void handBack(boolean resume) {
        firstTapReceived = false;
        FeedMute.cancelFirstTap();
        SessionPlaybackHold.releaseForSwitch(resume);
        quietOwnerReference.clear();
        quietPageReference.clear();
        if (!quietened) return;
        quietened = false;
        AudioManager audio = audioManager();
        if (audio == null) return;
        try {
            audio.abandonAudioFocus(QUIET);
        } catch (Exception ignored) {
            Logger.printDebug(() -> "Could not hand the audio focus back");
        }
    }

    private static AudioManager audioManager() {
        Context context = Utils.getContext();
        return context == null ? null
                : (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    // ------------------------------------------------------------------ test seams

    static boolean quietenedForTests() {
        return quietened;
    }

    static void quietenForTests() {
        quieten(Utils.getVisibleActivity());
    }

    static View catcherForTests() {
        return catcherReference.get();
    }

    static void resetForTests() {
        removeCatcher();
        firstTapReceived = false;
        FeedMute.cancelFirstTap();
        // The hold's state is static and shared with every other suite in this sandbox.
        SessionPlaybackHold.releaseForSwitch(false);
        quietened = false;
        quietOwnerReference.clear();
        quietPageReference.clear();
        installed = false;
        STARTED.clear();
        wasAway = false;
        feedClass = null;
        firstStartPending = false;
    }

    static void setWasAwayForTests(boolean away) {
        wasAway = away;
    }

    static boolean wasAwayForTests() {
        return wasAway;
    }
}
