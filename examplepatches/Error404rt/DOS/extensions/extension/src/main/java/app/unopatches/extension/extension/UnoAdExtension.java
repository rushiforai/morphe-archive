package app.unopatches.extension.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime part of the UNO patches.
 *
 * <p>Three features are implemented here:</p>
 * <ul>
 *     <li><b>Dark Curtains</b> &mdash; the ad creative is hidden and the ad window is painted
 *     black, while the countdown and the close button stay visible and usable.</li>
 *     <li><b>Mute at sound</b> &mdash; the application audio is muted while an ad is on screen
 *     and restored afterwards.</li>
 *     <li><b>Fast Skip</b> &mdash; an ad is only shown for a few seconds. The close button of
 *     the ad is used afterwards, so the ad is closed the way the game expects it and the ad
 *     still counts as watched.</li>
 * </ul>
 *
 * <p>The curtain is not bound to a single ad network. Every ad network of the game shows its
 * fullscreen ad either in an own activity or in a dialog of the game. Both are handled here:
 * the dialogs of the game are hooked directly, and every activity that belongs to an ad network
 * is detected by the class of the activity. A new ad network is therefore covered without
 * touching the patch.</p>
 *
 * <p>Everything is guarded with try/catch, because a failure here must never crash the game.</p>
 */
public final class UnoAdExtension {

    private static final String TAG = "UNOPatches";

    /**
     * How long an ad is shown before it is skipped.
     *
     * <p>The value is the length of the countdown of the ad. The countdown of the ad of the game
     * is shortened to the same amount of seconds, so the ad of the game and an ad of an ad
     * network are skipped at the same moment.</p>
     */
    public static final int AD_HOLD_SECONDS = 5;

    /**
     * An interstitial ad can be skipped automatically.
     *
     * <p>The value is the ad type of the ad SDK of the game, so the ad type of the game can be
     * handed over without a conversion.</p>
     */
    public static final int MODE_INTERSTITIAL = 1;

    /**
     * A rewarded ad is never closed automatically.
     *
     * <p>The reward of a rewarded ad is only granted when the ad is watched, so an automatic
     * close would cost the reward.</p>
     */
    public static final int MODE_REWARDED = 2;

    /**
     * Interval of the curtain watcher.
     *
     * <p>The creative of an ad of a network is loaded after the activity is resumed, so the
     * curtain has to be applied again and again while the ad is on the screen.</p>
     */
    private static final long CURTAIN_INTERVAL_MS = 250L;

    /** The curtain watcher gives up after this time. */
    private static final long CURTAIN_MAX_MS = 5 * 60 * 1000L;

    /** Interval of the watcher that waits for the close button of an ad. */
    private static final long SKIP_POLL_MS = 200L;

    /** The watcher that waits for the close button gives up after this time. */
    private static final long SKIP_MAX_MS = 60 * 1000L;

    /**
     * The watcher of a dialog gives up after this time.
     *
     * <p>A dialog that is never shown would keep the audio muted forever, so the watcher stops
     * after this time.</p>
     */
    private static final long DIALOG_WATCH_TIMEOUT_MS = 60 * 1000L;

    /**
     * How long an ad request stays armed.
     *
     * <p>The ad of a network is loaded asynchronously and can take a while, so the request stays
     * armed until the ad activity appears. The timeout makes sure that a request without a fill
     * cannot arm the patch forever.</p>
     */
    private static final long ARM_TIMEOUT_MS = 2 * 60 * 1000L;

    /** Maximum depth of the view tree walk. */
    private static final int MAX_DEPTH = 40;

    /**
     * A view that covers more of the screen than this is a creative and not a control of the ad.
     *
     * <p>The close button of an ad is a small view in a corner, the creative covers the whole
     * screen. The size is used to tell them apart, because not every ad network gives its close
     * button a name that can be recognised.</p>
     */
    private static final float CREATIVE_AREA_RATIO = 0.15f;

    /**
     * The streams that are muted while an ad is on screen.
     *
     * <p>The game is a Unity game, the sound of the game is played on the media stream. The
     * system stream is muted as well, because the sound effects of the game are played on it
     * when the game does not mix them itself.</p>
     */
    private static final int[] MUTED_STREAMS = {
            AudioManager.STREAM_MUSIC,
            AudioManager.STREAM_SYSTEM,
    };

    /**
     * Activities of the ad networks of the game.
     *
     * <p>The game uses the ad SDK of Mattel, which mediates between AdMob and LevelPlay, and it
     * bundles the ad networks of the other SDKs of the game as well. Every one of them shows its
     * fullscreen ad in an own activity.</p>
     *
     * <p>The list is the primary way to tell an ad activity apart from an activity of the game.
     * The armed state of an ad request is only the fallback for an ad network that is not in the
     * list yet.</p>
     */
    private static final String[] AD_ACTIVITY_CLASSES = {
            // Google Mobile Ads, used by the ad SDK of Mattel.
            "com.google.android.gms.ads.AdActivity",
            "com.google.android.gms.ads.NotificationHandlerActivity",
            "com.google.android.gms.ads.OutOfContextTestingActivity",
            // AppLovin.
            "com.applovin.adview.AppLovinFullscreenActivity",
            "com.applovin.adview.AppLovinFullscreenImmersiveActivity",
            "com.applovin.sdk.AppLovinWebViewActivity",
            // InMobi.
            "com.inmobi.ads.rendering.InMobiAdActivity",
            "com.inmobi.ads.rendering.InMobiInAppBrowserActivity",
            // IronSource and BidMachine.
            "com.ironsource.sdk.controller.InterstitialActivity",
            "com.ironsource.sdk.controller.ControllerActivity",
            "com.ironsource.sdk.controller.OpenUrlActivity",
            "com.mbridge.msdk.interstitial.view.MBInterstitialActivity",
            "com.mbridge.msdk.reward.player.MBRewardVideoActivity",
            "com.mbridge.msdk.config.activity.MBRewardVideoActivity",
            // Moloco.
            "com.moloco.sdk.xenoss.sdkdevkit.android.adrenderer.internal.mraid.MraidActivity",
            "com.moloco.sdk.xenoss.sdkdevkit.android.adrenderer.internal.staticrenderer.StaticAdActivity",
            "com.moloco.sdk.xenoss.sdkdevkit.android.adrenderer.internal.templates.renderer.fullscreen.FullscreenWebviewActivity",
            "com.moloco.sdk.xenoss.sdkdevkit.android.adrenderer.internal.vast.VastActivity",
            // Liftoff and Vungle.
            "com.vungle.ads.internal.ui.AdActivity",
            "com.vungle.ads.internal.ui.VungleActivity",
            // Unity Ads and the Unity services of the game.
            "com.unity3d.ads.adplayer.FullScreenWebViewDisplay",
            "com.unity3d.services.ads.adunit.AdUnitActivity",
            "com.unity3d.services.ads.adunit.AdUnitTransparentActivity",
            "com.unity3d.services.ads.adunit.AdUnitSoftwareActivity",
            "com.unity3d.services.ads.adunit.AdUnitTransparentSoftwareActivity",
            // Facebook Audience Network.
            "com.facebook.ads.AudienceNetworkActivity",
    };

    /**
     * Packages of the ad networks.
     *
     * <p>They are used for the ad networks that obfuscate the names of their classes, so only the
     * package of the activity is known.</p>
     */
    private static final String[] AD_ACTIVITY_PREFIXES = {
            "com.google.android.gms.ads.",
            "com.applovin.adview.",
            "com.applovin.sdk.",
            "com.inmobi.ads.",
            "com.ironsource.sdk.",
            "io.bidmachine.",
            "com.mbridge.msdk.",
            "com.moloco.sdk.",
            "com.vungle.ads.",
            "com.unity3d.ads.",
            "com.unity3d.services.ads.",
            "com.facebook.ads.",
            "com.netease.ads.",
    };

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
            "com.mattel.ad",
            "com.unity3d.player",
            "com.unity3d.services.ironsourceads",
            "com.netease.uno",
            "net.aihelp",
            "com.facebook.",
            "com.snap.corekit",
            "com.samsung.android.sdk.iap",
            "com.android.billingclient",
            "com.onevcat.uniwebview",
            "com.google.android.gms.common",
            "com.google.android.gms.auth",
            "com.google.android.gms.games",
            "com.google.android.gms.internal",
            "com.google.android.play.core",
            "com.google.firebase",
            "androidx.",
    };

    /**
     * Names of the resources of the close button of an ad.
     *
     * <p>The ids are looked up by name, because the ad SDKs of the game use different names for
     * the close button and the ids of the libraries are not known to the patch.</p>
     */
    private static final String[] CLOSE_BUTTON_IDS = {
            "close_container",
            "iv_close",
            "btn_close",
            "close_button",
            "ad_close",
            "iv_skip",
            "btn_skip",
            "skip_button",
            "m_close_button",
    };

    /**
     * Names of the resources of the creative of an ad of the game.
     *
     * <p>The creative of the ad of the game is an image view with a known name, so it can be
     * hidden without guessing its size. The size is only known when the ad is laid out, so the
     * image would be seen for a moment otherwise.</p>
     */
    private static final String[] CREATIVE_VIEW_IDS = {
            // The image of the ad of the game.
            "iv_ad_content",
            // The image of the ad of the cross promotion SDK.
            "iv_ad_img",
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

    /**
     * Markers of the name of a control of the ad.
     *
     * <p>The close button and the countdown of an ad are never hidden, they are the only way to
     * close the ad.</p>
     */
    private static final String[] CONTROL_MARKERS = {
            "close",
            "skip",
            "dismiss",
            "countdown",
            "count_down",
            "timer",
    };

    /**
     * Markers of the name of the close button of an ad.
     *
     * <p>The countdown of an ad is not a button, so it is not in this list. The button is used to
     * close the ad, so it has to be found by its name.</p>
     */
    private static final String[] CLOSE_MARKERS = {
            "close",
            "skip",
            "dismiss",
    };

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static AudioManager audioManager;

    /**
     * How often the audio is muted at the moment.
     *
     * <p>The mute is counted, because the audio is muted by more than one hook: the dialog of
     * the game, the dialog of the cross promotion SDK and the activity of an ad network can
     * overlap. The audio is only restored when every one of them is gone.</p>
     */
    private static int muteDepth;

    /** Last known activity, used when an ad event does not carry a context. */
    private static Context lastContext;

    /** The activity of the game, every other activity of the app is a potential ad. */
    private static Activity hostActivity;

    /** True while an ad request is pending. */
    private static volatile boolean adArmed;

    /** Time of the last ad request. */
    private static volatile long adArmedAt;

    /** The kind of the ad of the last request. */
    private static volatile int adMode = MODE_INTERSTITIAL;

    /** True once the activity lifecycle callbacks are registered. */
    private static boolean lifecycleRegistered;

    /**
     * The features of the patches.
     *
     * <p>Every patch enables its own feature, so a patch only does what its name says, even
     * though all patches use the same extension.</p>
     */
    private static volatile boolean curtainEnabled;

    private static volatile boolean muteEnabled;

    private static volatile boolean fastSkipEnabled;

    /** The state of the curtain of every ad window. */
    private static final WeakHashMap<Object, Curtain> CURTAINS = new WeakHashMap<Object, Curtain>();

    /** The activities the fast skip was already started for. */
    private static final WeakHashMap<Activity, Boolean> SKIPPED_ACTIVITIES = new WeakHashMap<Activity, Boolean>();

    private UnoAdExtension() {
    }

    /**
     * The state of the curtain of one ad window.
     *
     * <p>The hidden views and the painted backgrounds are remembered, so they can be restored
     * when the ad is gone.</p>
     */
    private static final class Curtain {
        /** The views that were hidden, so they can be made visible again. */
        final List<View> hidden = new ArrayList<View>();

        /** The views that were painted black, so their background can be restored. */
        final List<View> painted = new ArrayList<View>();

        /** The backgrounds of the painted views. */
        final Map<View, Drawable> backgrounds = new HashMap<View, Drawable>();

        /** The black overlay that hides the ad until the curtain is applied. */
        View overlay;
    }

    /* ------------------------------------------------------------------ */
    /* Generic ad handling                                                 */
    /* ------------------------------------------------------------------ */

    /**
     * Enables the dark curtain.
     *
     * <p>Called by the patch that shows the black screen, so the curtain is only used when the
     * patch is applied.</p>
     */
    public static void enableCurtain() {
        curtainEnabled = true;
    }

    /**
     * Enables the mute of the sound of the game.
     *
     * <p>Called by the patch that mutes the sound, so the sound is only muted when the patch is
     * applied.</p>
     */
    public static void enableMute() {
        muteEnabled = true;
    }

    /**
     * Enables the fast skip of the ads.
     *
     * <p>Called by the patch that skips the ads, so the ads are only skipped when the patch is
     * applied.</p>
     */
    public static void enableFastSkip() {
        fastSkipEnabled = true;
    }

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
        armAd(activity, MODE_INTERSTITIAL);
    }

    /**
     * Marks that an ad is about to be shown and remembers the kind of the ad.
     *
     * @param activity The activity of the game that shows the ad.
     * @param mode {@link #MODE_INTERSTITIAL} or {@link #MODE_REWARDED}.
     */
    public static void armAd(Activity activity, int mode) {
        if (activity == null) return;

        try {
            if (hostActivity == null) hostActivity = activity;
            lastContext = activity;

            adArmed = true;
            adArmedAt = System.currentTimeMillis();
            adMode = mode;

            registerLifecycle(activity);
            watchHostActivity(activity);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not arm the ad request", throwable);
        }
    }

    /** Marks that an interstitial ad is about to be shown. */
    public static void armInterstitialAd(Activity activity) {
        armAd(activity, MODE_INTERSTITIAL);
    }

    /** Marks that a rewarded ad is about to be shown. */
    public static void armRewardedAd(Activity activity) {
        armAd(activity, MODE_REWARDED);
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
     * <p>An activity of an ad network is always an ad, no matter whether a request is armed.
     * The game can show an ad that was loaded before, or an ad of a network that is not in the
     * list of the ad networks of the game, so the armed state is only the fallback.</p>
     *
     * <p>An activity of the game is never an ad, even when a request is armed.</p>
     */
    private static boolean isAdActivity(Activity activity) {
        if (activity == null) return false;

        String name = activity.getClass().getName();

        for (String known : AD_ACTIVITY_CLASSES) {
            if (name.equals(known)) return true;
        }

        for (String prefix : AD_ACTIVITY_PREFIXES) {
            if (name.startsWith(prefix)) return true;
        }

        for (String prefix : APP_OWNED_PACKAGES) {
            if (name.startsWith(prefix)) return false;
        }

        if (activity == hostActivity) return false;
        if (!adArmed) return false;
        if (System.currentTimeMillis() - adArmedAt > ARM_TIMEOUT_MS) return false;

        return true;
    }

    private static final Application.ActivityLifecycleCallbacks LIFECYCLE_CALLBACKS =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                    if (!curtainEnabled) return;
                    if (!isAdActivity(activity)) return;

                    // The window of the ad is painted black right away and a black overlay is
                    // put over it, so not a single pixel of the ad is seen. The overlay is
                    // removed again as soon as the curtain hid the creative of the ad.
                    paintBlack(activity);
                    addOverlay(activity);
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    if (!isAdActivity(activity)) return;

                    if (curtainEnabled) {
                        applyCurtain(activity);
                        watchAdActivity(activity);
                    }
                    if (muteEnabled) muteAudio(activity);
                    if (fastSkipEnabled) scheduleFastSkip(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (!muteEnabled) return;
                    if (!isAdActivity(activity)) return;

                    unmuteAudio();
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
                    synchronized (SKIPPED_ACTIVITIES) {
                        SKIPPED_ACTIVITIES.remove(activity);
                    }
                }
            };

    /**
     * Watches the activity of the game for ad views that are added to it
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
                        Curtain curtain = curtainOf(activity);
                        child.setBackgroundColor(Color.BLACK);
                        hideCreative(child, null, null, 0, curtain);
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
    public static void applyDarkCurtain(final Dialog dialog) {
        applyDarkCurtain(dialog, null, null);
    }

    /**
     * Paints the ad window black and hides the ad creative.
     *
     * <p>Used for ad dialogs where the creative is an image view. The close button container and
     * the countdown view are kept, so the ad can still be closed the usual way.</p>
     */
    public static void applyDarkCurtain(
            final Dialog dialog,
            final View keepContainer,
            final View keepCountDown
    ) {
        if (dialog == null) return;

        curtainDialog(dialog, keepContainer, keepCountDown);

        // The creative of the ad is added after the dialog is shown, so the curtain is applied
        // again and again while the dialog is on the screen.
        watchDialog(dialog, keepContainer, keepCountDown);
    }

    /**
     * Paints the activity of a mediation network black and hides the ad creative.
     *
     * <p>Used for ads that are shown in an own activity.</p>
     */
    public static void applyDarkCurtain(final Activity activity) {
        if (activity == null) return;

        paintBlack(activity);
        applyCurtain(activity);
        watchAdActivity(activity);
    }

    /** Paints the window of the activity black, without touching the views. */
    private static void paintBlack(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;

            View decor = window.getDecorView();
            decor.setBackgroundColor(Color.BLACK);

            View content = activity.findViewById(android.R.id.content);
            View root = content != null ? content : decor;
            root.setBackgroundColor(Color.BLACK);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not paint the ad window black", throwable);
        }
    }

    /**
     * Puts a black overlay over the ad activity.
     *
     * <p>The overlay is not clickable, so the close button of the ad stays usable while the
     * overlay hides the creative of the ad. It is removed as soon as the curtain hid the
     * creative.</p>
     */
    private static void addOverlay(Activity activity) {
        try {
            Curtain curtain = curtainOf(activity);
            if (curtain.overlay != null) return;

            Window window = activity.getWindow();
            if (window == null) return;

            View decor = window.getDecorView();
            if (!(decor instanceof ViewGroup)) return;

            View overlay = new View(activity);
            overlay.setBackgroundColor(Color.BLACK);
            overlay.setClickable(false);
            overlay.setFocusable(false);

            ((ViewGroup) decor).addView(
                    overlay,
                    new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    )
            );

            curtain.overlay = overlay;
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not put the overlay over the ad", throwable);
        }
    }

    /** Removes the black overlay of the ad activity. */
    private static void removeOverlay(Object target) {
        try {
            Curtain curtain = CURTAINS.get(target);
            if (curtain == null) return;

            View overlay = curtain.overlay;
            if (overlay == null) return;

            ViewGroup parent = overlay.getParent() instanceof ViewGroup
                    ? (ViewGroup) overlay.getParent()
                    : null;
            if (parent != null) parent.removeView(overlay);

            curtain.overlay = null;
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not remove the overlay of the ad", throwable);
        }
    }

    /**
     * Applies the curtain to the activity of an ad network and watches the activity.
     *
     * <p>The creative of the ad is loaded after the activity is resumed, so the curtain is
     * applied again and again while the activity is on the screen. The overlay is removed as
     * soon as the creative is hidden, so the close button of the ad becomes visible.</p>
     */
    private static void watchAdActivity(final Activity activity) {
        final long startedAt = System.currentTimeMillis();

        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (activity.isFinishing()) {
                        restore(activity);
                        return;
                    }

                    Curtain curtain = curtainOf(activity);
                    applyCurtain(activity);

                    // The overlay is only removed when the curtain really covered the ad, so no
                    // pixel of the ad is seen while the curtain is not ready yet. The overlay is
                    // removed anyway after a moment, so the close button of the ad is always
                    // visible and usable.
                    long age = System.currentTimeMillis() - startedAt;
                    if (!curtain.hidden.isEmpty() || !curtain.painted.isEmpty() || age > 1500L) {
                        removeOverlay(activity);
                        return;
                    }

                    if (age > CURTAIN_MAX_MS) {
                        restore(activity);
                        return;
                    }

                    HANDLER.postDelayed(this, CURTAIN_INTERVAL_MS);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not watch the ad activity", throwable);
                }
            }
        }, CURTAIN_INTERVAL_MS);
    }

    /**
     * Paints the window of the activity black and hides the ad creative.
     *
     * <p>The close button and the countdown are detected by their behaviour and by their
     * resource name, so they stay visible and usable. The creative is hidden by hiding the
     * media views and the image views that cover the screen. A container of the creative is
     * painted black instead of being hidden, so the controls inside of it stay usable.</p>
     */
    private static void applyCurtain(Activity activity) {
        try {
            paintBlack(activity);

            View content = activity.findViewById(android.R.id.content);
            Window window = activity.getWindow();
            View root = content != null ? content : (window != null ? window.getDecorView() : null);
            if (root == null) return;

            Curtain curtain = curtainOf(activity);
            hideCreative(root, null, null, 0, curtain);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply the dark curtain", throwable);
        }
    }

    /** Makes the views that were hidden by the curtain visible again. */
    private static void restore(Activity activity) {
        restore((Object) activity);
    }

    private static void restore(Object target) {
        try {
            Curtain curtain;
            synchronized (CURTAINS) {
                curtain = CURTAINS.remove(target);
            }
            if (curtain == null) return;

            for (View view : curtain.hidden) {
                try {
                    view.setVisibility(View.VISIBLE);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not restore a view", throwable);
                }
            }

            for (View view : curtain.painted) {
                try {
                    Drawable background = curtain.backgrounds.get(view);
                    view.setBackground(background);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not restore the background of a view", throwable);
                }
            }

            removeOverlay(target);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not restore the ad views", throwable);
        }
    }

    private static Curtain curtainOf(Object target) {
        synchronized (CURTAINS) {
            Curtain curtain = CURTAINS.get(target);
            if (curtain == null) {
                curtain = new Curtain();
                CURTAINS.put(target, curtain);
            }
            return curtain;
        }
    }

    /**
     * Paints the dialog of the ad black and hides the creative.
     *
     * <p>The window background is painted black, so the game is not visible behind the ad. The
     * creative is hidden, the close button and the countdown stay visible.</p>
     */
    private static void curtainDialog(
            Dialog dialog,
            View keepContainer,
            View keepCountDown
    ) {
        if (dialog == null) return;

        try {
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            }

            View root = contentRoot(dialog);
            if (root == null) return;

            root.setBackgroundColor(Color.BLACK);

            Curtain curtain = curtainOf(dialog);
            hideCreative(root, keepContainer, keepCountDown, 0, curtain);
            hideCreativeById(dialog, keepContainer, keepCountDown, curtain);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply the dark curtain", throwable);
        }
    }

    /**
     * Hides the creative of an ad of the game by the name of its resource.
     *
     * <p>The creative of the ad of the game is an image view with a known name. It is hidden by
     * its name, so it is hidden even when it is not laid out yet and the size of it is not
     * known. The close button and the countdown are never hidden.</p>
     */
    private static void hideCreativeById(
            Dialog dialog,
            View keepContainer,
            View keepCountDown,
            Curtain curtain
    ) {
        try {
            Context context = dialog.getContext();
            if (context == null) return;

            String packageName = context.getPackageName();
            if (packageName == null) return;

            for (String name : CREATIVE_VIEW_IDS) {
                int id = context.getResources().getIdentifier(name, "id", packageName);
                if (id == 0) continue;

                View view = dialog.findViewById(id);
                if (view == null) continue;
                if (view == keepContainer || view == keepCountDown) continue;
                if (isButtonName(view)) continue;

                hide(view, curtain);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not hide the creative of the ad", throwable);
        }
    }

    /**
     * Watches the dialog of the game.
     *
     * <p>The creative of the ad is added after the dialog is shown, so the curtain is applied
     * again and again while the dialog is on the screen.</p>
     */
    private static void watchDialog(
            final Dialog dialog,
            final View keepContainer,
            final View keepCountDown
    ) {
        final long startedAt = System.currentTimeMillis();

        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!isDialogAlive(dialog)) {
                        restore(dialog);
                        return;
                    }

                    curtainDialog(dialog, keepContainer, keepCountDown);

                    if (System.currentTimeMillis() - startedAt > CURTAIN_MAX_MS) {
                        restore(dialog);
                        return;
                    }

                    HANDLER.postDelayed(this, CURTAIN_INTERVAL_MS);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not watch the ad dialog", throwable);
                }
            }
        }, CURTAIN_INTERVAL_MS);
    }

    /**
     * Tells whether the dialog is still on the screen.
     *
     * <p>The dialog reports that it is shown only after it was shown, so the window of the
     * dialog is used: it is attached to the window manager as long as the dialog is on the
     * screen.</p>
     */
    private static boolean isDialogAlive(Dialog dialog) {
        try {
            if (dialog == null) return false;

            Window window = dialog.getWindow();
            if (window == null) return false;

            View decor = window.getDecorView();
            return decor != null && decor.isAttachedToWindow();
        } catch (Throwable throwable) {
            return false;
        }
    }

    private static View contentRoot(Dialog dialog) {
        View content = dialog.findViewById(android.R.id.content);
        if (content != null) return content;

        Window window = dialog.getWindow();
        return window != null ? window.getDecorView() : null;
    }

    /**
     * Hides the creative of an ad in a view tree.
     *
     * <p>The close button and the countdown are never hidden, they are the only way to close
     * the ad. A view that covers the screen is a creative, a small view is a control of the ad
     * and stays visible. The size is used because not every ad network names its close button.</p>
     *
     * <p>A container of the creative is painted black instead of being hidden, because the close
     * button of the ad can be inside of it.</p>
     */
    private static void hideCreative(
            View view,
            View keepContainer,
            View keepCountDown,
            int depth,
            Curtain curtain
    ) {
        if (view == null || depth > MAX_DEPTH) return;

        // The close button and the countdown are never hidden.
        if (view == keepContainer || view == keepCountDown) return;

        // The media views are always the creative of the ad.
        if (isMediaView(view)) {
            hide(view, curtain);
            return;
        }

        if (view instanceof ImageView) {
            // The close button of the ad is a small image in a corner, the creative is a big
            // image that covers the screen. The name of the button is used first, because the
            // size of the close button is not known before the ad is laid out.
            if (isButtonName(view)) return;

            if (isCreativeSize(view)) {
                hide(view, curtain);
            }

            return;
        }

        if (isControl(view)) {
            // A container of the close button is kept as a whole, a clickable container of the
            // ad is not, because the creative is inside of it.
            return;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            // The container of the creative is painted black, so the ad is not seen anymore,
            // but the controls inside of it stay visible and usable.
            if (isCreativeSize(group)) {
                paint(view, curtain);
            }

            for (int index = 0; index < group.getChildCount(); index++) {
                hideCreative(
                        group.getChildAt(index),
                        keepContainer,
                        keepCountDown,
                        depth + 1,
                        curtain
                );
            }
        }
    }

    private static void hide(View view, Curtain curtain) {
        try {
            if (view == null) return;
            if (view.getVisibility() == View.GONE) return;

            view.setVisibility(View.INVISIBLE);
            if (curtain != null && !curtain.hidden.contains(view)) {
                curtain.hidden.add(view);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not hide a view", throwable);
        }
    }

    /** Paints the background of a view black, the background is restored with the curtain. */
    private static void paint(View view, Curtain curtain) {
        try {
            if (view == null || curtain == null) return;
            if (curtain.painted.contains(view)) return;

            curtain.backgrounds.put(view, view.getBackground());
            curtain.painted.add(view);
            view.setBackgroundColor(Color.BLACK);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not paint a view black", throwable);
        }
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
        for (String marker : CONTROL_MARKERS) {
            if (name.contains(marker)) return true;
        }

        String entry = resourceEntryName(view);
        if (entry == null) return false;

        entry = entry.toLowerCase();
        for (String marker : CONTROL_MARKERS) {
            if (entry.contains(marker)) return true;
        }

        return false;
    }

    /**
     * Tells whether the view is big enough to be the creative of the ad.
     *
     * <p>The close button of an ad is small, the creative covers the screen. A view that is not
     * laid out yet is not hidden, the curtain is applied again a moment later, when the ad is on
     * the screen.</p>
     */
    private static boolean isCreativeSize(View view) {
        int width = view.getWidth();
        int height = view.getHeight();

        // The view is not laid out yet, so its size is not known. It is not hidden, the curtain
        // is applied again a moment later, when the ad is on the screen.
        if (width <= 0 || height <= 0) return false;

        Context context = view.getContext();
        if (context == null) return false;

        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        long screen = (long) metrics.widthPixels * metrics.heightPixels;
        if (screen <= 0) return false;

        return (long) width * height > (long) (screen * CREATIVE_AREA_RATIO);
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
    /* Fast skip                                                           */
    /* ------------------------------------------------------------------ */

    /**
     * Skips the ad of a dialog of the game after it was shown for a few seconds.
     *
     * <p>The close button of the ad is used, so the ad is closed the way the game expects it and
     * the game still counts the ad as watched. The button is only used when the countdown of the
     * ad is over, so the user can still close the ad himself.</p>
     */
    public static void scheduleFastSkip(final Dialog dialog) {
        if (!fastSkipEnabled) return;
        if (dialog == null) return;

        waitForCloseButton(dialog, System.currentTimeMillis());
    }

    /**
     * Skips the ad of an ad network after it was shown for a few seconds.
     *
     * <p>A rewarded ad is never skipped, the reward of a rewarded ad is only granted when the ad
     * is watched. The ad is only closed with the close button of the ad, so the ad is closed the
     * way the ad network expects it. The back button is never used, because it closes the ad
     * without the events of the ad and the game would not get the impression of the ad.</p>
     */
    public static void scheduleFastSkip(final Activity activity) {
        if (!fastSkipEnabled) return;
        if (activity == null) return;
        if (adMode == MODE_REWARDED) return;

        synchronized (SKIPPED_ACTIVITIES) {
            if (SKIPPED_ACTIVITIES.containsKey(activity)) return;
            SKIPPED_ACTIVITIES.put(activity, Boolean.TRUE);
        }

        // The close button of an ad network is not there from the start, it shows up when
        // the ad may be skipped. The button is looked up again and again, so the ad is skipped
        // as soon as the button is there.
        waitForCloseButton(activity, System.currentTimeMillis());
    }

    /**
     * Waits for the close button of an ad of an ad network and uses it.
     *
     * <p>Only the close button of the ad is used. The back button is never used, because it
     * closes the ad without the events of the ad and the game would not get the impression of
     * the ad.</p>
     */
    private static void waitForCloseButton(final Activity activity, final long startedAt) {
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (activity.isFinishing()) return;

                    View close = findCloseButton(activity);
                    if (close != null && close.isEnabled() && close.getVisibility() == View.VISIBLE) {
                        Log.i(TAG, "Skipping the ad of the ad network");
                        close.performClick();
                        return;
                    }

                    if (System.currentTimeMillis() - startedAt > SKIP_MAX_MS) {
                        Log.i(TAG, "No close button of the ad found, the ad stays open");
                        return;
                    }

                    waitForCloseButton(activity, startedAt);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not skip the ad", throwable);
                }
            }
        }, SKIP_POLL_MS);
    }

    /**
     * Waits for the close button of the ad of the game and uses it.
     *
     * <p>The button of the ad is only enabled when the countdown of the ad is over, so the
     * button is looked up again and again until it can be used.</p>
     */
    private static void waitForCloseButton(final Dialog dialog, final long startedAt) {
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!isDialogAlive(dialog)) return;

                    View close = findCloseButton(dialog);
                    if (close != null && close.isEnabled() && close.getVisibility() == View.VISIBLE) {
                        Log.i(TAG, "Skipping the ad of the game");
                        close.performClick();
                        return;
                    }

                    if (System.currentTimeMillis() - startedAt > SKIP_MAX_MS) {
                        Log.i(TAG, "No close button of the ad found, the ad stays open");
                        return;
                    }

                    waitForCloseButton(dialog, startedAt);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not skip the ad", throwable);
                }
            }
        }, SKIP_POLL_MS);
    }

    /**
     * Looks for the close button of an ad.
     *
     * <p>The button is looked up by the name of its resource, first in the view tree of the ad
     * and then by the id of the resource of the game. The button with the click listener is
     * preferred, because the click of the container of the button is the one that closes the ad.</p>
     */
    private static View findCloseButton(Dialog dialog) {
        View root = contentRoot(dialog);
        if (root == null) return null;

        View button = findCloseButton(root);
        if (button != null) return button;

        return findCloseButtonById(dialog);
    }

    private static View findCloseButton(Activity activity) {
        View content = activity.findViewById(android.R.id.content);
        Window window = activity.getWindow();
        View root = content != null ? content : (window != null ? window.getDecorView() : null);
        if (root == null) return null;

        View button = findCloseButton(root);
        if (button != null) return button;

        return findCloseButtonById(activity);
    }

    private static View findCloseButton(View root) {
        List<View> candidates = new ArrayList<View>();
        collectCloseButtons(root, 0, candidates);

        View best = null;
        for (View candidate : candidates) {
            if (best == null) {
                best = candidate;
                continue;
            }

            // The button with the click listener is the one that closes the ad.
            if (candidate.isClickable() && !best.isClickable()) {
                best = candidate;
                continue;
            }

            if (candidate.isClickable() == best.isClickable()
                    && area(candidate) > area(best)) {
                best = candidate;
            }
        }

        return best;
    }

    private static void collectCloseButtons(View view, int depth, List<View> candidates) {
        if (view == null || depth > MAX_DEPTH) return;

        String entry = resourceEntryName(view);
        if (entry != null) {
            String name = entry.toLowerCase();
            for (String marker : CLOSE_MARKERS) {
                if (name.contains(marker)) {
                    candidates.add(view);
                    break;
                }
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                collectCloseButtons(group.getChildAt(index), depth + 1, candidates);
            }
        }
    }

    /**
     * Looks for the close button of an ad by the id of its resource.
     *
     * <p>The ids of the ad SDKs of the game are merged into the resources of the game, so they
     * can be looked up by name. This is the fallback for the ad networks that do not put the
     * close button into the view tree of the activity.</p>
     */
    private static View findCloseButtonById(Dialog dialog) {
        try {
            Context context = dialog.getContext();
            if (context == null) return null;

            for (int id : closeButtonIds(context)) {
                View view = dialog.findViewById(id);
                if (view == null) continue;
                if (view.getVisibility() != View.VISIBLE) continue;

                return view;
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not look up the close button of the ad", throwable);
        }

        return null;
    }

    private static View findCloseButtonById(Activity activity) {
        try {
            for (int id : closeButtonIds(activity)) {
                View view = activity.findViewById(id);
                if (view == null) continue;
                if (view.getVisibility() != View.VISIBLE) continue;

                return view;
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not look up the close button of the ad", throwable);
        }

        return null;
    }

    /** The ids of the resources of the close button of the ad. */
    private static int[] closeButtonIds(Context context) {
        String packageName = context.getPackageName();
        if (packageName == null) return new int[0];

        List<Integer> ids = new ArrayList<Integer>();
        for (String name : CLOSE_BUTTON_IDS) {
            int id = context.getResources().getIdentifier(name, "id", packageName);
            if (id != 0) ids.add(Integer.valueOf(id));
        }

        int[] result = new int[ids.size()];
        for (int index = 0; index < result.length; index++) {
            result[index] = ids.get(index).intValue();
        }

        return result;
    }

    private static long area(View view) {
        return (long) view.getWidth() * view.getHeight();
    }

    /* ------------------------------------------------------------------ */
    /* Mute at sound                                                       */
    /* ------------------------------------------------------------------ */

    /** Remembers the activity, so ad events without a context can still mute the audio. */
    public static void setContext(Context context) {
        if (context != null) lastContext = context;
    }

    /**
     * Mutes the application audio, for example when an ad dialog is created.
     *
     * <p>The mute is counted, because the audio can be muted by more than one hook at the same
     * time. The audio is only restored when every one of them is gone, so the sound of the game
     * is not restored while an ad is still on the screen.</p>
     */
    public static void muteAudio(Context context) {
        if (context != null) lastContext = context;

        Context target = context != null ? context : lastContext;
        if (target == null) return;

        try {
            if (audioManager == null) {
                audioManager = (AudioManager) target.getSystemService(Context.AUDIO_SERVICE);
                if (audioManager == null) return;
            }

            muteDepth++;
            if (muteDepth > 1) return;

            for (int stream : MUTED_STREAMS) {
                try {
                    // The stream is muted and not turned down, so the volume of the device stays
                    // the way the user set it.
                    audioManager.setStreamMute(stream, true);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not mute the stream " + stream, throwable);
                }
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not mute the audio", throwable);
        }
    }

    /** Restores the application audio. */
    public static void unmuteAudio() {
        try {
            if (muteDepth <= 0) {
                muteDepth = 0;
                return;
            }

            muteDepth--;
            if (muteDepth > 0) return;

            if (audioManager == null) return;

            for (int stream : MUTED_STREAMS) {
                try {
                    audioManager.setStreamMute(stream, false);
                } catch (Throwable throwable) {
                    Log.w(TAG, "Could not unmute the stream " + stream, throwable);
                }
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not restore the audio", throwable);
        }
    }

    /**
     * Mutes the audio and restores it as soon as the ad dialog is gone.
     *
     * <p>Used for ad dialogs that do not report a close event to the application. The audio is
     * restored when the dialog leaves the window, not when the dialog reports that it is
     * shown: the dialog is not shown yet while it is created, so the sound of the game would
     * come back right away.</p>
     */
    public static void muteAudioAndWatchDialog(final Dialog dialog) {
        if (dialog == null) return;

        try {
            muteAudio(dialog.getContext());
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not mute the audio", throwable);
        }

        try {
            Window window = dialog.getWindow();
            View decor = window != null ? window.getDecorView() : null;
            if (decor == null) return;

            decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View view) {
                }

                @Override
                public void onViewDetachedFromWindow(View view) {
                    unmuteAudio();
                    disarmAd();
                }
            });
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not watch the ad dialog", throwable);
        }

        watchMutedDialog(dialog, System.currentTimeMillis());
    }

    /**
     * Watches a dialog that is muted, so the audio is restored when the dialog is gone.
     *
     * <p>The dialog is watched until it was shown, so a dialog that is never shown cannot keep
     * the audio muted forever.</p>
     */
    private static void watchMutedDialog(final Dialog dialog, final long startedAt) {
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    // The dialog is on the screen, the listener of the window restores the audio
                    // as soon as the dialog is dismissed.
                    if (isDialogAlive(dialog)) return;

                    // The dialog is not on the screen. It is not shown yet, so the watcher waits
                    // for it. A dialog that is never shown must not keep the audio muted.
                    if (System.currentTimeMillis() - startedAt > DIALOG_WATCH_TIMEOUT_MS) {
                        unmuteAudio();
                        return;
                    }

                    HANDLER.postDelayed(this, CURTAIN_INTERVAL_MS);
                } catch (Throwable throwable) {
                    unmuteAudio();
                }
            }
        }, CURTAIN_INTERVAL_MS);
    }
}
