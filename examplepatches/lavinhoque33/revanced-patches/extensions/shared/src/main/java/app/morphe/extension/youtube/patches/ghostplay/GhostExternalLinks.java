/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5545
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
    static final String URL_ACTIVITY = "com.google.android.youtube.UrlActivity";

    private static final int MAX_LINK_LENGTH = 2048;
    private static final int MAX_SHARED_TEXT_LENGTH = 4096;
    private static final int MAX_SHARED_LINKS = 8;

    /**
     * Time that a link waits for its prompt to start, before the same link can ask again.
     */
    private static final long PROMPT_START_WINDOW_MILLISECONDS = 10_000;

    private static final List<String> YOUTUBE_HOSTS = Arrays.asList(
            "youtube.com",
            "www.youtube.com",
            "m.youtube.com"
    );

    private static final String SHORT_HOST = "youtu.be";
    private static final String SHORTS_PATH_PREFIX = "/shorts/";

    /**
     * Paths that are followed by the video id.
     */
    private static final List<String> VIDEO_PATH_PREFIXES = Arrays.asList(
            SHORTS_PATH_PREFIX,
            "/live/",
            "/embed/",
            "/v/"
    );

    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+", Pattern.CASE_INSENSITIVE);
    private static final String TRAILING_PUNCTUATION = ".,;:!?)]}>'\"";

    private static final Object PROMPT_LOCK = new Object();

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

    /**
     * Injection point. The URL activity is about to resolve its link,
     * before it requests anything for the link and before it opens the app.
     *
     * @return If the link opens now. Otherwise the activity closes without opening the app.
     */
    public static boolean onResolveLink(Activity activity) {
        try {
            if (!GhostPlayPatch.isEnabled()) {
                return true;
            }
            Mode mode = Settings.GHOST_PLAY_EXTERNAL_LINKS.get();
            if (mode == Mode.NORMAL) {
                return true;
            }
            Intent intent = activity.getIntent();
            return resolve(activity, intent, activity.getReferrer(), mode, GhostPlayPatch.isSessionGhostActive());
        } catch (Exception ex) {
            Logger.printException(() -> "onResolveLink failure", ex);
            return true;
        }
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
                // The URL activity closes without opening the app, also if the same link asks already.
                return !askHowToOpen(activity, link);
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

    /**
     * @return If the prompt now asks, or already asks, for this link.
     */
    private static boolean askHowToOpen(Activity activity, Link link) {
        boolean asking = startPrompt(activity, link.url);
        if (asking) {
            // After the start, as this activity itself starts the prompt.
            BLOCKED_ACTIVITIES.add(activity);
        }
        return asking;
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
        Link link = parseLink(url);
        Mode mode = Settings.GHOST_PLAY_EXTERNAL_LINKS.get();
        boolean ghostEnabled = GhostPlayPatch.isEnabled();
        if (link == null || sharedByApp || !ghostEnabled) {
            openInApp(from, url);
            return;
        }

        boolean sessionGhost = GhostPlayPatch.isSessionGhostActive();
        switch (decide(mode, isAlreadyGhost(link, sessionGhost))) {
            case GHOST:
                GhostPlayPatch.prepareExternalGhostLaunch(link.videoId);
                if (!openInApp(from, url)) {
                    GhostPlayPatch.cancelGhostLaunch(link.videoId);
                }
                break;
            case ASK:
                startPrompt(from, url);
                break;
            default:
                openInApp(from, url);
        }
    }

    /**
     * @return The first link to YouTube in the text that another app shared, or null.
     */
    @Nullable
    static String findSharedLink(@Nullable CharSequence text) {
        if (text == null) {
            return null;
        }
        if (text.length() > MAX_SHARED_TEXT_LENGTH) {
            text = text.subSequence(0, MAX_SHARED_TEXT_LENGTH);
        }

        Matcher matcher = URL_PATTERN.matcher(text);
        for (int found = 0; found < MAX_SHARED_LINKS && matcher.find(); found++) {
            String url = matcher.group();
            int end = url.length();
            while (end > 0 && TRAILING_PUNCTUATION.indexOf(url.charAt(end - 1)) >= 0) {
                end--;
            }
            url = url.substring(0, end);
            if (isYouTubeLink(url)) {
                return url;
            }
        }
        return null;
    }

    private static boolean isYouTubeLink(String url) {
        if (url.length() > MAX_LINK_LENGTH) {
            return false;
        }
        try {
            URI uri = new URI(withoutQueryAndFragment(url));
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (host == null || scheme == null) {
                return false;
            }
            scheme = scheme.toLowerCase(Locale.ROOT);
            host = host.toLowerCase(Locale.ROOT);
            return (scheme.equals("http") || scheme.equals("https"))
                    && (host.equals(SHORT_HOST) || YOUTUBE_HOSTS.contains(host));
        } catch (URISyntaxException ex) {
            return false;
        }
    }

    /**
     * Makes the share target of this feature available only while the user wants it,
     * as the share menu of the system lists it only then.
     */
    public static void setShareTargetEnabled(@Nullable Context context, boolean enabled) {
        if (context == null) {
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
            setShareTargetEnabled(Utils.getContext(),
                    GhostPlayPatch.isEnabled() && Settings.GHOST_PLAY_EXTERNAL_LINKS_SHARE.get());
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
        if (url == null || url.isEmpty() || url.length() > MAX_LINK_LENGTH) {
            return null;
        }
        try {
            // The query and fragment are read apart, as the parser rejects some characters of them.
            URI uri = new URI(withoutQueryAndFragment(url));
            String scheme = uri.getScheme();
            if (scheme == null) {
                return null;
            }
            scheme = scheme.toLowerCase(Locale.ROOT);
            if (scheme.equals("vnd.youtube")) {
                // vnd.youtube:VIDEO_ID or vnd.youtube://VIDEO_ID
                return toLink(url, firstSegment(uri.getRawSchemeSpecificPart()), false);
            }

            String host = uri.getHost();
            if (!scheme.equals("http") && !scheme.equals("https") || host == null) {
                return null;
            }
            host = host.toLowerCase(Locale.ROOT);
            String path = uri.getRawPath() == null ? "" : uri.getRawPath();
            if (host.equals(SHORT_HOST)) {
                return toLink(url, firstSegment(path), false);
            }
            if (!YOUTUBE_HOSTS.contains(host)) {
                return null;
            }
            if (path.equals("/watch") || path.equals("/watch/")) {
                return toLink(url, queryParameter(url, "v"), false);
            }
            for (String prefix : VIDEO_PATH_PREFIXES) {
                if (path.startsWith(prefix)) {
                    String videoId = firstSegment(path.substring(prefix.length()));
                    return toLink(url, videoId, prefix.equals(SHORTS_PATH_PREFIX));
                }
            }
            return null;
        } catch (URISyntaxException ex) {
            Logger.printDebug(() -> "Could not parse link", ex);
            return null;
        }
    }

    @Nullable
    private static Link toLink(String url, @Nullable String videoId, boolean shorts) {
        return GhostPlayPatch.validVideoId(videoId) ? new Link(url, videoId, shorts) : null;
    }

    private static String withoutQueryAndFragment(String url) {
        int end = url.length();
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '?' || c == '#') {
                end = i;
                break;
            }
        }
        return url.substring(0, end);
    }

    /**
     * @return The text up to the first '/', '?' or '#', after any leading slashes.
     */
    private static String firstSegment(String value) {
        int start = 0;
        while (start < value.length() && value.charAt(start) == '/') {
            start++;
        }
        int end = start;
        while (end < value.length() && "/?#".indexOf(value.charAt(end)) < 0) {
            end++;
        }
        return value.substring(start, end);
    }

    /**
     * @return The first value of a query parameter with this exact name, or null.
     */
    @Nullable
    private static String queryParameter(String url, String name) {
        int fragment = url.indexOf('#');
        String beforeFragment = fragment < 0 ? url : url.substring(0, fragment);
        int query = beforeFragment.indexOf('?');
        if (query < 0) {
            return null;
        }
        for (String pair : beforeFragment.substring(query + 1).split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0 && pair.substring(0, equals).equals(name)) {
                return pair.substring(equals + 1);
            }
        }
        return null;
    }
}
