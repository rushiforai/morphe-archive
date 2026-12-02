package app.unopatches.extension.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.VideoView;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Runtime part of the UNO patches.
 *
 * <p>Two features are implemented here:</p>
 * <ul>
 *     <li><b>Dark Curtains</b> &mdash; the ad creative is hidden and the ad window is painted
 *     black, while the countdown and the close button stay visible and usable.</li>
 *     <li><b>Mute at sound</b> &mdash; the application audio is muted while an ad is on screen
 *     and restored afterwards.</li>
 * </ul>
 *
 * <p>The curtain is not bound to a single ad network. Every ad network of the game shows its
 * fullscreen ad in an own activity, so the patch watches the activity lifecycle of the app and
 * curtains every activity that belongs to a third party while an ad is on screen. A new ad
 * network is therefore covered without touching the patch.</p>
 *
 * <p>Everything is guarded with try/catch, because a failure here must never crash the game.</p>
 */
public final class UnoAdExtension {

    private static final String TAG = "UNOPatches";

    /** Maximum depth of the view tree walk. */
    private static final int MAX_DEPTH = 32;

    /** Interval of the dialog watcher that restores the audio after the ad is closed. */
    private static final long WATCH_INTERVAL_MS = 500L;

    /** The watcher gives up after this time, so the audio can never stay muted forever. */
    private static final long WATCH_TIMEOUT_MS = 10 * 60 * 1000L;

    /**
     * How long an ad request stays armed.
     *
     * <p>The ad of a network is loaded asynchronously and can take a while, so the request stays
     * armed until the ad activity appears. The timeout makes sure that a request without a fill
     * cannot arm the patch forever.</p>
     */
    private static final long ARM_TIMEOUT_MS = 2 * 60 * 1000L;

    /**
     * Packages of the game itself.
     *
     * <p>Activities of these packages are never curtained. They belong to the game or to the
     * account and support screens of the publisher, not to an ad.</p>
     */
    private static final String[] APP_OWNED_PACKAGES = {
            "com.matteljv.",
            "com.mattel.platform",
            "com.mattel.nosdk",
            "com.mattel.common",
            "com.unity3d.player",
            "net.aihelp",
    };

    /**
     * Markers of an ad view that is added to the game activity.
     *
     * <p>Some ad SDKs render their ad inside the activity of the game instead of an own
     * activity. When an ad is requested, a view that is added to the game activity and that
     * carries one of these markers is treated as the ad.</p>
     */
    private static final String[] AD_VIEW_MARKERS = {
            "unityads",
            "levelplay",
            "ironsource",
            "interstitial",
            "rewarded",
            "bannerad",
            "mraid",
            "vast",
            "adview",
            "fullscreen",
            "mediation",
    };

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static AudioManager audioManager;
    private static int savedVolume = -1;
    private static boolean muted;

    /** Last known activity, used when an ad event does not carry a context. */
    private static Context lastContext;

    /** The activity of the game, every other activity of the app is a potential ad. */
    private static Activity hostActivity;

    /** True while an ad request is pending. */
    private static volatile boolean adArmed;

    /** Time of the last ad request. */
    private static long adArmedAt;

    /** True once the activity lifecycle callbacks are registered. */
    private static boolean lifecycleRegistered;

    /** The views that were hidden by the curtain, per activity, so they can be restored. */
    private static final WeakHashMap<Activity, List<View>> HIDDEN_VIEWS = new WeakHashMap<>();

    private UnoAdExtension() {
    }

    /* ------------------------------------------------------------------ */
    /* Generic ad handling                                                 */
    /* ------------------------------------------------------------------ */

    /**
     * Starts the generic ad handling.
     *
     * <p>Called from the launcher activity of the game and from the init of the ad SDK of the
     * game. It remembers the activity of the game and registers the activity lifecycle
     * callbacks, which is what makes the curtain work for every ad network.</p>
     */
    public static void start(Activity activity) {
        if (activity == null) return;

        try {
            if (hostActivity == null) hostActivity = activity;
            registerLifecycle(activity);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not start the ad handling", throwable);
        }
    }

    /**
     * Marks that an ad is about to be shown.
     *
     * <p>Called from every entry point of the ad layer of the game. The ad of a network is
     * loaded asynchronously, so the request stays armed until the ad activity appears or the
     * timeout is reached.</p>
     */
    public static void armAd(Activity activity) {
        if (activity == null) return;

        try {
            if (hostActivity == null) hostActivity = activity;
            lastContext = activity;

            adArmed = true;
            adArmedAt = System.currentTimeMillis();

            registerLifecycle(activity);
            watchHostActivity(activity);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not arm the ad request", throwable);
        }
    }

    /** Ends the armed state, used when the ad layer reports that no ad is shown. */
    public static void disarmAd() {
        adArmed = false;
    }

    private static void registerLifecycle(Activity activity) {
        if (lifecycleRegistered) return;

        Application application = activity.getApplication();
        if (application == null) return;

        application.registerActivityLifecycleCallbacks(LIFECYCLE_CALLBACKS);
        lifecycleRegistered = true;
    }

    /**
     * Tells whether the activity belongs to an ad.
     *
     * <p>An ad activity is an activity that is not the activity of the game and that does not
     * belong to the publisher. It is only curtained while an ad request is armed, so a support
     * or a login screen of the game is never blacked out.</p>
     */
    private static boolean isAdActivity(Activity activity) {
        if (activity == null) return false;
        if (activity == hostActivity) return false;
        if (!adArmed) return false;
        if (System.currentTimeMillis() - adArmedAt > ARM_TIMEOUT_MS) return false;

        String name = activity.getClass().getName();
        for (String prefix : APP_OWNED_PACKAGES) {
            if (name.startsWith(prefix)) return false;
        }

        return true;
    }

    private static final Application.ActivityLifecycleCallbacks LIFECYCLE_CALLBACKS =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    if (!isAdActivity(activity)) return;

                    applyCurtain(activity);
                    muteAudio(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (!isAdActivity(activity)) return;

                    restore(activity);
                    unmuteAudio();
                    adArmed = false;
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    restore(activity);
                }
            };

    /**
     * Watches the activity of the game for ad views that are added to it.
     *
     * <p>Some ad SDKs render the ad inside the activity of the game. A view that is added while
     * an ad request is armed is the ad, and it is curtained like an ad activity.</p>
     */
    private static void watchHostActivity(final Activity activity) {
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;

            ViewGroup group = (ViewGroup) content;
            group.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    if (!adArmed) return;
                    if (child == null) return;
                    if (!isAdView(child)) return;

                    try {
                        List<View> hidden = new ArrayList<>();
                        child.setBackgroundColor(Color.BLACK);
                        hideCreative(child, null, null, true, 0, hidden);
                    } catch (Throwable throwable) {
                        Log.w(TAG, "Could not curtain the ad view", throwable);
                    }
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                }
            });
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not watch the activity of the game", throwable);
        }
    }

    private static boolean isAdView(View view) {
        String name = view.getClass().getName().toLowerCase();
        for (String marker : AD_VIEW_MARKERS) {
            if (name.contains(marker)) return true;
        }

        String entry = resourceEntryName(view);
        if (entry != null) {
            entry = entry.toLowerCase();
            for (String marker : AD_VIEW_MARKERS) {
                if (entry.contains(marker)) return true;
            }
        }

        return false;
    }

    /* ------------------------------------------------------------------ */
    /* Dark curtains                                                       */
    /* ------------------------------------------------------------------ */

    /**
     * Paints the ad window black and hides the ad creative.
     *
     * <p>Used for ad dialogs where the creative is a video or a web view. Image views are kept,
     * because they are used for the close button.</p>
     */
    public static void applyDarkCurtain(Dialog dialog) {
        applyDarkCurtain(dialog, null, null, false);
    }

    /**
     * Paints the ad window black and hides the ad creative.
     *
     * <p>Used for ad dialogs where the creative is an image view. The close button container and
     * the countdown view are kept, so the ad can still be closed the usual way.</p>
     */
    public static void applyDarkCurtain(Dialog dialog, View keepContainer, View keepCountDown) {
        applyDarkCurtain(dialog, keepContainer, keepCountDown, true);
    }

    /**
     * Paints the activity of a mediation network black and hides the ad creative.
     *
     * <p>Used for ads that are shown in an own activity. The ad view is added after the activity
     * is created, so the curtain is applied a little later and applied again, to also cover
     * creatives that are loaded afterwards.</p>
     */
    public static void applyDarkCurtain(final Activity activity) {
        if (activity == null) return;

        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                applyCurtain(activity);
            }
        }, 300L);

        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                applyCurtain(activity);
            }
        }, 1500L);
    }

    /**
     * Paints the window of the activity black and hides the ad creative.
     *
     * <p>The close button and the countdown are detected by their behaviour and by their
     * resource name, so they stay visible and usable. The creative is hidden by hiding the
     * media views and the image views of the ad.</p>
     */
    private static void applyCurtain(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;

            View decor = window.getDecorView();
            decor.setBackgroundColor(Color.BLACK);

            View content = activity.findViewById(android.R.id.content);
            View root = content != null ? content : decor;
            root.setBackgroundColor(Color.BLACK);

            List<View> hidden = new ArrayList<>();
            hideCreative(root, null, null, true, 0, hidden);

            synchronized (HIDDEN_VIEWS) {
                HIDDEN_VIEWS.put(activity, hidden);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply the dark curtain", throwable);
        }
    }

    /** Makes the views that were hidden by the curtain visible again. */
    private static void restore(Activity activity) {
        try {
            List<View> hidden;
            synchronized (HIDDEN_VIEWS) {
                hidden = HIDDEN_VIEWS.remove(activity);
            }
            if (hidden == null) return;

            for (View view : hidden) {
                try {
                    view.setVisibility(View.VISIBLE);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not restore a view", throwable);
                }
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not restore the ad views", throwable);
        }
    }

    private static void applyDarkCurtain(
            Dialog dialog,
            View keepContainer,
            View keepCountDown,
            boolean hideImageViews
    ) {
        if (dialog == null) return;

        try {
            View root = contentRoot(dialog);
            if (root == null) return;

            // The window background is painted black, so the game is not visible behind the ad.
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            }
            root.setBackgroundColor(Color.BLACK);

            hideCreative(root, keepContainer, keepCountDown, hideImageViews, 0, new ArrayList<View>());
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply the dark curtain", throwable);
        }
    }

    private static View contentRoot(Dialog dialog) {
        View content = dialog.findViewById(android.R.id.content);
        if (content != null) return content;

        Window window = dialog.getWindow();
        return window != null ? window.getDecorView() : null;
    }

    private static void hideCreative(
            View view,
            View keepContainer,
            View keepCountDown,
            boolean hideImageViews,
            int depth,
            List<View> hidden
    ) {
        if (view == null || depth > MAX_DEPTH) return;

        // The close button and the countdown are never hidden.
        if (view == keepContainer || view == keepCountDown) return;

        if (isMediaView(view)) {
            hide(view, hidden);
            return;
        }

        if (hideImageViews && view instanceof ImageView && !isControl(view)) {
            hide(view, hidden);
            return;
        }

        if (view instanceof ViewGroup) {
            // A container of the close button is kept as a whole, a clickable container of the
            // ad is not, because the creative is inside of it.
            if (isControl(view) && isButtonName(view)) return;

            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                hideCreative(
                        group.getChildAt(index),
                        keepContainer,
                        keepCountDown,
                        hideImageViews,
                        depth + 1,
                        hidden
                );
            }
        }
    }

    private static void hide(View view, List<View> hidden) {
        view.setVisibility(View.INVISIBLE);
        if (hidden != null) hidden.add(view);
    }

    private static boolean isMediaView(View view) {
        if (view instanceof VideoView
                || view instanceof WebView
                || view instanceof SurfaceView
                || view instanceof TextureView) {
            return true;
        }

        // Video players of other SDKs, for example the YouTube player.
        String name = view.getClass().getName();
        return name.contains("YouTubePlayerView") || name.contains("PlayerView");
    }

    /**
     * Tells whether the view is a control of the ad.
     *
     * <p>The close button of an ad is a small clickable view, the countdown is a view with a
     * name that contains the word count or timer. Both must stay usable, so they are never
     * hidden.</p>
     */
    private static boolean isControl(View view) {
        if (isMediaView(view)) return false;

        if (view instanceof ViewGroup) {
            return isButtonName(view);
        }

        return view.isClickable() || isButtonName(view);
    }

    /** Tells whether the name of the view marks it as a button of the ad. */
    private static boolean isButtonName(View view) {
        String name = view.getClass().getName().toLowerCase();
        if (name.contains("close") || name.contains("skip") || name.contains("dismiss")) {
            return true;
        }

        String entry = resourceEntryName(view);
        if (entry == null) return false;

        entry = entry.toLowerCase();
        return entry.contains("close")
                || entry.contains("skip")
                || entry.contains("dismiss")
                || entry.contains("count_down")
                || entry.contains("countdown")
                || entry.contains("timer");
    }

    /** The name of the resource of the view, for example {@code iv_close}. */
    private static String resourceEntryName(View view) {
        try {
            int id = view.getId();
            if (id == View.NO_ID) return null;

            return view.getResources().getResourceEntryName(id);
        } catch (Throwable throwable) {
            return null;
        }
    }

    /* ------------------------------------------------------------------ */
    /* Mute at sound                                                       */
    /* ------------------------------------------------------------------ */

    /** Remembers the activity, so ad events without a context can still mute the audio. */
    public static void setContext(Context context) {
        if (context != null) lastContext = context;
    }

    /** Mutes the application audio, for example when an ad dialog is created. */
    public static void muteAudio(Context context) {
        if (context != null) lastContext = context;

        Context target = context != null ? context : lastContext;
        if (target == null) return;

        try {
            if (audioManager == null) {
                audioManager = (AudioManager) target.getSystemService(Context.AUDIO_SERVICE);
                if (audioManager == null) return;
            }

            // Muting is idempotent, so the volume is only remembered once.
            if (!muted) {
                savedVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                muted = true;
            }

            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not mute the audio", throwable);
        }
    }

    /** Restores the application audio. */
    public static void unmuteAudio() {
        try {
            if (!muted) return;

            muted = false;
            if (audioManager == null || savedVolume < 0) return;

            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, savedVolume, 0);
            savedVolume = -1;
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not restore the audio", throwable);
        }
    }

    /**
     * Mutes the audio and restores it as soon as the ad dialog is gone.
     *
     * <p>Used for ad dialogs that do not report a close event to the application.</p>
     */
    public static void muteAudioAndWatchDialog(Dialog dialog) {
        if (dialog == null) return;

        try {
            muteAudio(dialog.getContext());
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not mute the audio", throwable);
        }

        watchDialog(dialog, System.currentTimeMillis());
    }

    private static void watchDialog(final Dialog dialog, final long startedAt) {
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!dialog.isShowing()) {
                        unmuteAudio();
                        disarmAd();
                        return;
                    }
                } catch (Throwable throwable) {
                    unmuteAudio();
                    disarmAd();
                    return;
                }

                if (System.currentTimeMillis() - startedAt > WATCH_TIMEOUT_MS) {
                    unmuteAudio();
                    disarmAd();
                    return;
                }

                HANDLER.postDelayed(this, WATCH_INTERVAL_MS);
            }
        }, WATCH_INTERVAL_MS);
    }
}