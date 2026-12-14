/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5545
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.runtime.GhostProtocol;
import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Opens the video links of other apps in Ghost mode, or asks how to open them.
 * <p>
 * The app resolves a link in its URL activity. This class decides there, before the link is requested
 * and before the app opens. Links that the app opens itself, links that are not a video, and links
 * that already play in Ghost mode are left alone, and so is every link in the Normal mode.
 */
@SuppressWarnings("unused")
public final class GhostExternalLinks {

    /**
     * How to open the video links of other apps.
     */
    public enum Mode {
        NORMAL,
        ASK,
        GHOST
    }

    /**
     * What happens to a video link of another app.
     */
    enum Action {
        /** The app opens it as it does without this feature. */
        NATIVE,
        /** The video plays in Ghost mode, and only this video. */
        GHOST,
        /** The user chooses first. */
        ASK
    }

    /**
     * A link that opens a video.
     */
    static final class Link {
        final String url;
        final String videoId;
        final boolean shorts;

        Link(String url, String videoId, boolean shorts) {
            this.url = url;
            this.videoId = videoId;
            this.shorts = shorts;
        }
    }

    /**
     * Activity alias of the app that only the app itself can start, as it is not exported.
     * The app opens its own links with it.
     */
    static final String INTERNAL_URL_ACTIVITY = "com.google.android.youtube.InternalUrlActivity";

    /**
     * Exported activity alias of the app that opens the links of other apps.
     */
    static final String URL_ACTIVITY = GhostProtocol.URL_ACTIVITY;

    /**
     * Time that a link waits for its prompt to start, before the same link can ask again.
     */
    private static final long PROMPT_START_WINDOW_MILLISECONDS = 10_000;

    private static final Object PROMPT_LOCK = new Object();
    private static final ComponentName RUNTIME_SHARE =
            new ComponentName(RuntimeProtocol.PACKAGE, GhostProtocol.SHARE_ACTIVITY);

    @Nullable
    private static String promptLink;
    private static long promptStartTime;
    @Nullable
    private static WeakReference<Activity> promptActivity;

    /**
     * URL activities that wait for the choice. They must not open the app.
     * A link that is opened twice in a row has two of them.
     */
    private static final Set<Activity> BLOCKED_ACTIVITIES =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private GhostExternalLinks() {
    }

    public static boolean isPatchIncluded() {
        return false; // Set only when both URL activity hooks are installed.
    }

    /** Called on the main thread after the companion has negotiated Ghost support. */
    public static void runtimeReady(Context context) {
        GhostShareTarget.runtimeReady(context);
    }

    /**
     * Injection point. The URL activity is about to resolve its link,
     * before it requests anything for the link and before it opens the app.
     *
     * @return If the link opens now. Otherwise the activity closes without opening the app.
     */
    public static boolean onResolveLink(Activity activity) {
        if (shouldBlockStart(activity)) return false;
        try {
            Intent intent = activity.getIntent();
            if (isRuntimeHandoff(intent)) {
                handleRuntimeShare(activity, intent);
                return blockStart(activity);
            }
            if (!GhostPlayPatch.isEnabled()) return true;

            Mode mode = Settings.GHOST_PLAY_EXTERNAL_LINKS.get();
            if (mode == Mode.NORMAL) return true;

            return resolve(activity, intent, activity.getReferrer(), mode, GhostPlayPatch.isSessionGhostActive());
        } catch (Exception ex) {
            Logger.printException(() -> "onResolveLink failure", ex);
            return blockStart(activity);
        }
    }

    private static boolean isRuntimeHandoff(@Nullable Intent intent) {
        return intent != null && Intent.ACTION_VIEW.equals(intent.getAction())
                && intent.getDataString() != null && intent.getDataString().startsWith(GhostProtocol.HANDOFF_DATA);
    }

    private static void handleRuntimeShare(Activity activity, Intent intent) {
        // Unlike a referrer extra, getCallingActivity is the caller of startActivityForResult recorded by Android.
        if (!RuntimeClient.isMounted(activity) || !RUNTIME_SHARE.equals(activity.getCallingActivity())
                || !RuntimeProtocol.trusted(activity, RuntimeProtocol.PACKAGE)
                || !GhostShareTarget.optedIn() || !GhostPlayPatch.isEnabled()) return;

        String id = intent.getDataString().substring(GhostProtocol.HANDOFF_DATA.length());
        if (id.length() != 36) return;
        Uri uri = new Uri.Builder().scheme("content").authority(GhostProtocol.AUTHORITY).build();
        Bundle share = activity.getContentResolver().call(uri, GhostProtocol.TAKE, id, null);
        if (share == null) return;
        String link = share.getString(GhostProtocol.EXTRA_LINK);
        String safe = GhostProtocol.sanitizeSharedLink(link);
        if (safe != null && safe.equals(link)) {
            Mode mode = Setting.preferences.getEnum(Settings.GHOST_PLAY_EXTERNAL_LINKS.key, Mode.NORMAL);
            if (openSharedLink(activity, safe, share.getBoolean(GhostProtocol.EXTRA_SELF_SHARE), mode)) {
                activity.setResult(Activity.RESULT_OK);
            }
        }
    }

    static boolean isShareOptedIn() {
        return GhostPlayPatch.isEnabled() && Settings.GHOST_PLAY_EXTERNAL_LINKS_SHARE.get();
    }

    /**
     * Injection point. The URL activity opens the app.
     * Some app versions open the app even if the link is not resolved.
     *
     * @return If the app must not open, as the link waits for the choice.
     */
    public static boolean shouldBlockStart(Activity activity) {
        return BLOCKED_ACTIVITIES.contains(activity);
    }

    private static boolean blockStart(Activity activity) {
        BLOCKED_ACTIVITIES.add(activity);
        return false;
    }

    /**
     * @param referrer The referrer of the activity, as it reports it.
     * @param sessionGhost If a Ghost session or timer is active.
     * @return If the link opens now.
     */
    static boolean resolve(Activity activity, @Nullable Intent intent, @Nullable Uri referrer,
                           Mode mode, boolean sessionGhost) {
        if (mode == Mode.NORMAL || intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) {
            return true;
        }
        Uri data = intent.getData();
        Link link = data == null ? null : parseLink(data.toString());
        if (link == null || !isExternalOrigin(intent, referrer, activity.getPackageName())) {
            return true;
        }

        switch (decide(mode, isAlreadyGhost(link, sessionGhost))) {
            case GHOST:
                Logger.printDebug(() -> "Opening link of another app in Ghost mode: " + link.videoId);
                GhostPlayPatch.prepareExternalGhostLaunch(link.videoId);
                return true;
            case ASK:
                // The URL activity never opens the link itself, including when the prompt cannot be shown.
                if (!askHowToOpen(activity, link)) {
                    Utils.showToastShort(str("morphe_ghost_play_external_links_unavailable"));
                }
                return blockStart(activity);
            default:
                return true;
        }
    }

    static Action decide(Mode mode, boolean alreadyGhost) {
        if (mode == Mode.NORMAL || alreadyGhost) {
            return Action.NATIVE;
        }
        return mode == Mode.GHOST ? Action.GHOST : Action.ASK;
    }

    /**
     * A video that plays in Ghost mode anyway needs neither a prompt nor another marker.
     * A pending launch of another video does not count.
     */
    private static boolean isAlreadyGhost(Link link, boolean sessionGhost) {
        return sessionGhost
                || (link.shorts && Settings.GHOST_PLAY_AUTO_SHORTS.get())
                || GhostPlayPatch.isGhostLaunchPending(link.videoId);
    }

    /**
     * The links that the app opens itself come from the app, the links of other apps do not.
     * The caller of the intent cannot choose this, as an extra of the intent replaces the referrer:
     * <ul>
     * <li>The internal alias is not exported, so only the app can start it.</li>
     * <li>An intent with a referrer extra has a referrer that nobody verified, so it counts as external.</li>
     * <li>Otherwise the referrer comes from the system, and an unknown one counts as external.</li>
     * </ul>
     */
    static boolean isExternalOrigin(Intent intent, @Nullable Uri referrer, String ownPackage) {
        ComponentName component = intent.getComponent();
        if (component != null && INTERNAL_URL_ACTIVITY.equals(component.getClassName())) {
            return false;
        }
        if (intent.hasExtra(Intent.EXTRA_REFERRER) || intent.hasExtra(Intent.EXTRA_REFERRER_NAME)) {
            return true;
        }
        return !isAppReferrer(referrer, ownPackage);
    }

    private static boolean isAppReferrer(@Nullable Uri referrer, String ownPackage) {
        return referrer != null && "android-app".equals(referrer.getScheme())
                && ownPackage.equals(referrer.getHost());
    }

    private static boolean askHowToOpen(Activity from, Link link) {
        if (RuntimeClient.isMounted(from)) {
            String safe = GhostProtocol.sanitizeVideoLink(link.url);
            return safe != null && MountedGhostLinkPrompt.start(from, new Link(safe, link.videoId, link.shorts));
        }
        return startPrompt(from, link.url);
    }

    /**
     * @return If the prompt now asks, or already asks, for this link. Only one prompt asks for a link,
     *         so a link that is opened twice in a row does not ask twice.
     */
    private static boolean startPrompt(Activity from, String url) {
        synchronized (PROMPT_LOCK) {
            if (isPromptPending(url, SystemClock.elapsedRealtime())) {
                Logger.printDebug(() -> "Already asking how to open the link");
                return true;
            }
            promptLink = url;
            promptStartTime = SystemClock.elapsedRealtime();
            promptActivity = null;
        }

        try {
            Logger.printDebug(() -> "Asking how to open a link of another app");
            from.startActivity(GhostLinkActivity.createIntent(from, url));
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "Could not ask how to open the link", ex);
            clearPrompt(null);
            return false;
        }
    }

    /**
     * @return If a prompt that waits for the choice, or starts, is for this link.
     */
    static boolean isPromptPending(String url, long now) {
        synchronized (PROMPT_LOCK) {
            if (!url.equals(promptLink)) {
                return false;
            }
            if (promptActivity == null) {
                return now - promptStartTime < PROMPT_START_WINDOW_MILLISECONDS;
            }
            Activity prompt = promptActivity.get();
            return prompt != null && !prompt.isFinishing();
        }
    }

    /**
     * The prompt activity is created. A prompt for another link that is still open closes.
     */
    static void onPromptCreated(Activity prompt, String url) {
        Activity replaced = null;
        synchronized (PROMPT_LOCK) {
            Activity previous = promptActivity == null ? null : promptActivity.get();
            if (previous != null && previous != prompt) {
                replaced = previous;
            }
            promptLink = url;
            promptActivity = new WeakReference<>(prompt);
        }
        if (replaced != null) {
            replaced.finish();
        }
    }

    /**
     * The prompt activity is destroyed, with or without a choice.
     */
    static void onPromptDestroyed(Activity prompt) {
        clearPrompt(prompt);
    }

    private static void clearPrompt(@Nullable Activity prompt) {
        synchronized (PROMPT_LOCK) {
            Activity current = promptActivity == null ? null : promptActivity.get();
            if (prompt != null && current != prompt) {
                return;
            }
            promptLink = null;
            promptActivity = null;
        }
    }

    /**
     * Starts the app for a link that was already decided on, without asking again.
     * The new intent has the validated link only: no extras, flags or referrer of another app are copied,
     * and it comes from the internal alias, so the link is not decided on again.
     *
     * @return If the app was started.
     */
    static boolean openInApp(Context context, String url) {
        try {
            context.startActivity(createReplayIntent(context, url));
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "Could not open the link", ex);
            return false;
        }
    }

    static Intent createReplayIntent(Context context, String url) {
        String ownPackage = context.getPackageName();
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .setComponent(new ComponentName(ownPackage, INTERNAL_URL_ACTIVITY));
        // Intent.resolveActivity returns the explicit component without checking whether it exists.
        if (context.getPackageManager().resolveActivity(intent, 0) == null) {
            // The referrer of this intent is the app itself, which also counts as internal.
            intent.setComponent(new ComponentName(ownPackage, URL_ACTIVITY));
        }
        return intent;
    }

    /**
     * Opens a link that another app shared, the same way as a link that another app opens.
     * Only called by the share target, which is why the link is of another app.
     *
     * @param from The activity of the share target.
     * @param sharedByApp If the link comes from this app, which opens it as it does without this feature.
     */
    static void openSharedLink(Activity from, String url, boolean sharedByApp) {
        openSharedLink(from, url, sharedByApp, Settings.GHOST_PLAY_EXTERNAL_LINKS.get());
    }

    private static boolean openSharedLink(Activity from, String url, boolean sharedByApp, Mode mode) {
        if (!GhostPlayPatch.isEnabled()) return false;
        Link link = parseLink(url);
        if (link == null || sharedByApp) return openInApp(from, url);

        boolean sessionGhost = GhostPlayPatch.isSessionGhostActive();
        switch (decide(mode, isAlreadyGhost(link, sessionGhost))) {
            case GHOST:
                GhostPlayPatch.prepareExternalGhostLaunch(link.videoId);
                if (openInApp(from, url)) return true;
                GhostPlayPatch.cancelGhostLaunch(link.videoId);
                return false;
            case ASK:
                return askHowToOpen(from, link);
            default:
                return openInApp(from, url);
        }
    }

    /**
     * @return The first link to YouTube in the text that another app shared, or null.
     */
    @Nullable
    static String findSharedLink(@Nullable CharSequence text) {
        return GhostProtocol.findSharedLink(text, false);
    }

    /**
     * Makes the share target of this feature available only while the user wants it,
     * as the share menu of the system lists it only then.
     */
    public static void setShareTargetEnabled(@Nullable Context context, boolean enabled) {
        if (context == null) {
            return;
        }
        if (RuntimeClient.isMounted(context)) {
            GhostShareTarget.requestSync();
            return;
        }
        try {
            ComponentName component = new ComponentName(context, GhostShareActivity.class);
            PackageManager packageManager = context.getPackageManager();
            // The manifest has this component disabled, which is its default state.
            boolean current = packageManager.getComponentEnabledSetting(component)
                    == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
            if (current != enabled) {
                packageManager.setComponentEnabledSetting(component, enabled
                                ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                                : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "Share target is not available", ex);
        }
    }

    /**
     * Brings the share target in line with the settings, as they change without its preference too
     * (reset, import) and the enabled state of the component stays after the settings are gone.
     */
    static void syncShareTarget() {
        if (Utils.isContextSet()) {
            setShareTargetEnabled(Utils.getContext(), isShareOptedIn());
        }
    }

    /**
     * @return The id of the video the link opens, or null if the link does not open a video.
     */
    @Nullable
    static String parseVideoId(@Nullable String url) {
        Link link = parseLink(url);
        return link == null ? null : link.videoId;
    }

    /**
     * Only the exact hosts of YouTube are links to a video. The id must be a valid video id.
     */
    @Nullable
    static Link parseLink(@Nullable String url) {
        GhostProtocol.Video video = GhostProtocol.parseVideo(url);
        return video == null ? null : new Link(url, video.id(), video.shorts());
    }
}
