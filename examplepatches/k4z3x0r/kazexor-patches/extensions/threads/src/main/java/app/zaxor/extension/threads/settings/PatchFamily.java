/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
package app.zaxor.extension.threads.settings;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.shared.settings.BooleanSetting;
import app.zaxor.extension.threads.shared.settings.HushThreadsPause;
import app.zaxor.extension.threads.shared.settings.preference.LogBufferManager;

/**
 * Every Threads X0R patch family, its SettingsStatus method, Pause behavior, and owned switches.
 */
public enum PatchFamily {
    // Core 33 families (+ Settings menu = 34 core patches)
    HIDE_ADS(FamilyNames.HIDE_ADS, "hideAds", null, Settings.HIDE_ADS),
    HIDE_SUGGESTED_USERS(FamilyNames.HIDE_SUGGESTED_USERS, "hideSuggestedUsers", null,
            Settings.HIDE_SUGGESTED_USERS, Settings.HIDE_SEARCH_SUGGESTIONS, Settings.HIDE_SUGGESTED_THREADS),
    HIDE_INTEREST_PROMPTS(FamilyNames.HIDE_INTEREST_PROMPTS, "hideInterestPrompts", null,
            Settings.HIDE_INTEREST_PROMPTS),
    RETURN_REFRESH(FamilyNames.RETURN_REFRESH, "returnRefresh", null,
            Settings.BLOCK_RETURN_REFRESH, Settings.RETURN_REFRESH_NO_LIMIT),
    VIDEO_AUTOPLAY(FamilyNames.VIDEO_AUTOPLAY, "disableVideoAutoplay", null, Settings.DISABLE_VIDEO_AUTOPLAY),
    MAX_IMAGE_QUALITY(FamilyNames.MAX_IMAGE_QUALITY, "maxImageQuality", null, Settings.MAX_IMAGE_QUALITY),
    SWIPE_TO_SEARCH(FamilyNames.SWIPE_TO_SEARCH, "disableSwipeToSearch", null, Settings.DISABLE_SWIPE_TO_SEARCH),
    SANITIZE_SHARING_LINKS(FamilyNames.SANITIZE_SHARING_LINKS, "sanitizeSharingLinks", null, Settings.SANITIZE_SHARING_LINKS),
    EXTERNAL_BROWSER(FamilyNames.EXTERNAL_BROWSER, "openLinksExternally", null, Settings.OPEN_LINKS_EXTERNALLY),
    DISABLE_ANALYTICS(FamilyNames.DISABLE_ANALYTICS, "disableAnalytics", null, Settings.DISABLE_ANALYTICS),
    SCREENSHOT_DETECTION(FamilyNames.SCREENSHOT_DETECTION, "disableScreenshotDetection", null, Settings.DISABLE_SCREENSHOT_DETECTION),
    SPOOF_SIM_REGION(FamilyNames.SPOOF_SIM_REGION, "spoofSimRegion", null, Settings.SPOOF_SIM_REGION),
    SAVE_MEDIA(FamilyNames.SAVE_MEDIA, "saveMedia", null, Settings.SAVE_MEDIA, Settings.DOWNLOAD_COMPATIBLE),
    PURE_BLACK(FamilyNames.PURE_BLACK, "pureBlack", null, Settings.PURE_BLACK),
    HEADER_LOGO(FamilyNames.HEADER_LOGO, "headerLogo", null, Settings.HEADER_LOGO),
    CUSTOM_FONT(FamilyNames.CUSTOM_FONT, "customFont", null, Settings.CUSTOM_FONT),
    HIDE_INSTAGRAM_BUTTON(FamilyNames.HIDE_INSTAGRAM_BUTTON, "hideInstagramButton", null, Settings.HIDE_INSTAGRAM_BUTTON),
    HIDE_CREATE_GROUP_BUTTON(FamilyNames.HIDE_CREATE_GROUP_BUTTON, "hideCreateGroupButton", null, Settings.HIDE_CREATE_GROUP_BUTTON),
    HIDE_ACTIVITY_BADGE(FamilyNames.HIDE_ACTIVITY_BADGE, "hideActivityBadge", null, Settings.HIDE_ACTIVITY_BADGE),
    FLOATING_TAB_BAR(FamilyNames.FLOATING_TAB_BAR, "floatingTabBar", null, Settings.FLOATING_TAB_BAR),
    HIDE_GHOST_POST_BUBBLES(FamilyNames.HIDE_GHOST_POST_BUBBLES, "hideGhostPostBubbles", null, Settings.HIDE_GHOST_POST_BUBBLES),
    HIDE_POST_BUTTONS(FamilyNames.HIDE_POST_BUTTONS, "hidePostButtons", null,
            Settings.HIDE_LIKE_BUTTON, Settings.HIDE_REPLY_BUTTON, Settings.HIDE_REPOST_BUTTON,
            Settings.HIDE_SHARE_BUTTON, Settings.HIDE_SAVE_BUTTON),
    FULL_SIZE_PROFILE_PICTURES(FamilyNames.FULL_SIZE_PROFILE_PICTURES, "fullSizeProfilePictures", null,
            Settings.FULL_SIZE_PROFILE_PICTURES),
    EXACT_POST_TIMES(FamilyNames.EXACT_POST_TIMES, "exactPostTimes", null, Settings.EXACT_POST_TIMES),
    FILTER_COMMENTS(FamilyNames.FILTER_COMMENTS, "filterComments", null,
            Settings.FILTER_COMMENTS, Settings.HIDE_COMMENT_LINKS),

    // Threads X0R 23 runtime-switchable families
    HIDE_FEED_TRENDS_PROMO(FamilyNames.HIDE_FEED_TRENDS_PROMO, "hideFeedTrendsPromo", null,
            Settings.HIDE_FEED_TRENDS, Settings.HIDE_FEED_COMMUNITIES,
            Settings.HIDE_FEED_UPSELLS, Settings.HIDE_FEED_CROSS_APP),
    FILTER_FEED_POSTS(FamilyNames.FILTER_FEED_POSTS, "filterFeedPosts", null,
            Settings.FILTER_FEED_POSTS, Settings.HIDE_FEED_REPOSTS, Settings.HIDE_FEED_QUOTES,
            Settings.HIDE_FEED_LINKS, Settings.HIDE_AI_LABELED_POSTS,
            Settings.HIDE_GHOST_FEED_POSTS, Settings.HIDE_VERIFIED_POSTS),
    HIDE_META_AI_PROMPTS(FamilyNames.HIDE_META_AI_PROMPTS, "hideMetaAiPrompts", null, Settings.HIDE_META_AI_PROMPTS),
    AUTO_REVEAL_SPOILERS(FamilyNames.AUTO_REVEAL_SPOILERS, "autoRevealSpoilers", null, Settings.AUTO_REVEAL_SPOILERS),
    DISABLE_VIDEO_LOOPING(FamilyNames.DISABLE_VIDEO_LOOPING, "disableVideoLooping", null, Settings.DISABLE_VIDEO_LOOPING),
    CUSTOM_SHARE_DOMAIN(FamilyNames.CUSTOM_SHARE_DOMAIN, "customShareDomain", null, Settings.CUSTOM_SHARE_DOMAIN),
    DM_HIDE_TYPING(FamilyNames.DM_HIDE_TYPING, "dmHideTyping", null, Settings.DM_HIDE_TYPING),
    DM_HIDE_READ_RECEIPTS(FamilyNames.DM_HIDE_READ_RECEIPTS, "dmHideReadReceipts", null, Settings.DM_HIDE_READ_RECEIPTS),
    HIDE_VERIFIED_BADGES(FamilyNames.HIDE_VERIFIED_BADGES, "hideVerifiedBadges", null, Settings.HIDE_VERIFIED_BADGES),
    DARK_THEME_PALETTES(FamilyNames.DARK_THEME_PALETTES, "darkThemePalettes", null),
    CUSTOM_ACCENT_COLOR(FamilyNames.CUSTOM_ACCENT_COLOR, "customAccentColor", null, Settings.CUSTOM_ACCENT_COLOR),
    APP_LOCK(FamilyNames.APP_LOCK, "appLock", null, Settings.APP_LOCK),
    RECENTS_PRIVACY_SHIELD(FamilyNames.RECENTS_PRIVACY_SHIELD, "recentsPrivacyShield", null, Settings.RECENTS_PRIVACY_SHIELD),
    ALLOW_SCREENSHOTS(FamilyNames.ALLOW_SCREENSHOTS, "allowScreenshots", null, Settings.ALLOW_SCREENSHOTS),
    PER_APP_PROXY(FamilyNames.PER_APP_PROXY, "perAppProxy", null, Settings.PER_APP_PROXY),
    HIGH_REFRESH_RATE(FamilyNames.HIGH_REFRESH_RATE, "highRefreshRate", null, Settings.HIGH_REFRESH_RATE),
    DISABLE_HDR_BOOST(FamilyNames.DISABLE_HDR_BOOST, "disableHdrBoost", null, Settings.DISABLE_HDR_BOOST),
    OLED_NIGHT_DIMMER(FamilyNames.OLED_NIGHT_DIMMER, "oledNightDimmer", null, Settings.OLED_NIGHT_DIMMER),
    CUSTOM_UI_FONT_SCALE(FamilyNames.CUSTOM_UI_FONT_SCALE, "customUiFontScale", null, Settings.CUSTOM_UI_FONT_SCALE),
    KEEP_SCREEN_AWAKE(FamilyNames.KEEP_SCREEN_AWAKE, "keepScreenAwake", null, Settings.KEEP_SCREEN_AWAKE),
    DISABLE_HAPTIC_FEEDBACK(FamilyNames.DISABLE_HAPTIC_FEEDBACK, "disableHapticFeedback", null, Settings.DISABLE_HAPTIC_FEEDBACK),
    ALLOW_LANDSCAPE_SPLIT_SCREEN(FamilyNames.ALLOW_LANDSCAPE_SPLIT_SCREEN, "allowLandscapeSplitScreen", null,
            Settings.ALLOW_LANDSCAPE_SPLIT_SCREEN),
    DOUBLE_BACK_TO_EXIT(FamilyNames.DOUBLE_BACK_TO_EXIT, "doubleBackToExit", null, Settings.DOUBLE_BACK_TO_EXIT),

    // Threads X0R Wave 4 (9 runtime-switchable families)
    VIDEO_PLAYBACK_SPEED(FamilyNames.VIDEO_PLAYBACK_SPEED, "videoPlaybackSpeed", null, Settings.VIDEO_PLAYBACK_SPEED),
    DEFAULT_VIDEO_AUDIO(FamilyNames.DEFAULT_VIDEO_AUDIO, "defaultVideoAudio", null, Settings.DEFAULT_VIDEO_AUDIO),
    DEFAULT_HOME_FEED(FamilyNames.DEFAULT_HOME_FEED, "defaultHomeFeed", null, Settings.DEFAULT_HOME_FEED),
    HIGH_QUALITY_UPLOADS(FamilyNames.HIGH_QUALITY_UPLOADS, "highQualityUploads", null, Settings.HIGH_QUALITY_UPLOADS),
    STRIP_UPLOAD_EXIF_GPS(FamilyNames.STRIP_UPLOAD_EXIF_GPS, "stripUploadExifGps", null, Settings.STRIP_UPLOAD_EXIF_GPS),
    HIDE_NAVIGATION_TABS(FamilyNames.HIDE_NAVIGATION_TABS, "hideNavigationTabs", null,
            Settings.HIDE_TAB_SEARCH, Settings.HIDE_TAB_CREATE, Settings.HIDE_TAB_ACTIVITY, Settings.HIDE_TAB_INBOX),
    HIDE_ENGAGEMENT_COUNTS(FamilyNames.HIDE_ENGAGEMENT_COUNTS, "hideEngagementCounts", null,
            Settings.HIDE_ENGAGEMENT_COUNTS),
    CONFIRM_POST_ACTIONS(FamilyNames.CONFIRM_POST_ACTIONS, "confirmPostActions", null,
            Settings.CONFIRM_LIKE, Settings.CONFIRM_REPOST),
    CONSCIOUS_USAGE_GATE(FamilyNames.CONSCIOUS_USAGE_GATE, "consciousUsageGate", null,
            Settings.CONSCIOUS_USAGE_GATE),

    // Threads X0R Wave J (2 runtime-switchable families)
    GRAYSCALE_READING_MODE(FamilyNames.GRAYSCALE_READING_MODE, "grayscaleReadingMode", null,
            Settings.GRAYSCALE_READING_MODE),
    LOCAL_NOTES_VAULT(FamilyNames.LOCAL_NOTES_VAULT, "localNotesVault", null,
            Settings.LOCAL_NOTES_VAULT),

    // Threads X0R Wave V (5 runtime-switchable families)
    THREADS_ANTI_DOOMSCROLL_TIMER(FamilyNames.THREADS_ANTI_DOOMSCROLL_TIMER, "threadsAntiDoomscrollTimer", null,
            Settings.THREADS_ANTI_DOOMSCROLL_TIMER),
    THREADS_OFFLINE_POST_VAULT(FamilyNames.THREADS_OFFLINE_POST_VAULT, "threadsOfflinePostVault", null,
            Settings.THREADS_OFFLINE_POST_VAULT),
    THREADS_HIGH_CONTRAST_TIMESTAMPS(FamilyNames.THREADS_HIGH_CONTRAST_TIMESTAMPS, "threadsHighContrastTimestamps", null,
            Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS),
    THREADS_METERED_MEDIA_GUARD(FamilyNames.THREADS_METERED_MEDIA_GUARD, "threadsMeteredMediaGuard", null,
            Settings.THREADS_METERED_MEDIA_GUARD),
    THREADS_PRE_UPLOAD_EXIF_STRIP(FamilyNames.THREADS_PRE_UPLOAD_EXIF_STRIP, "threadsPreUploadExifStrip", null,
            Settings.THREADS_PRE_UPLOAD_EXIF_STRIP),

    // Patch-time manifest / resource families
    REMOVE_AD_ID(FamilyNames.REMOVE_AD_ID, "removeAdId", "the removed advertising ID permission"),
    REMOVE_INVASIVE_PERMISSIONS(FamilyNames.REMOVE_INVASIVE_PERMISSIONS, "removeInvasivePermissions",
            "the removed invasive permissions"),
    RESTORE_TRUST(FamilyNames.RESTORE_TRUST, "restoreTrust", "the re-signed build fix"),
    VERSION_CODE(FamilyNames.VERSION_CODE, "versionCode", "the raised version code"),
    REMOVE_SHARE_TARGETS(FamilyNames.REMOVE_SHARE_TARGETS, "removeShareTargets", "the removed share sheet entry"),
    TRUST_USER_CERTIFICATES(FamilyNames.TRUST_USER_CERTIFICATES, "trustUserCertificates", "the user certificate trust"),
    CHANGE_PACKAGE_NAME(FamilyNames.CHANGE_PACKAGE_NAME, "changePackageName", "the new package name"),
    CHANGE_APP_NAME(FamilyNames.CHANGE_APP_NAME, "changeAppName", "the new app name"),
    CUSTOM_LAUNCHER_ICON(FamilyNames.CUSTOM_LAUNCHER_ICON, "customLauncherIcon", "the Threads X0R icon");

    public final String patchName;
    final String statusMethod;

    @Nullable
    public final String staysWhilePaused;

    public final List<BooleanSetting> switches;

    static final List<BooleanSetting> ENTRY_SWITCHES =
            Collections.unmodifiableList(Arrays.asList(Settings.CHECK_FOR_RELEASES, Settings.COPY_TEXT));

    private static final EnumSet<PatchFamily> OPT_IN =
            EnumSet.of(VERSION_CODE, REMOVE_SHARE_TARGETS, TRUST_USER_CERTIFICATES,
                    CHANGE_PACKAGE_NAME, CHANGE_APP_NAME, CUSTOM_LAUNCHER_ICON,
                    REMOVE_INVASIVE_PERMISSIONS);

    static final Set<PatchFamily> DEFAULT_SELECTION = Collections.unmodifiableSet(EnumSet.complementOf(OPT_IN));

    @Nullable
    static volatile Set<PatchFamily> inBuildForTests;

    PatchFamily(String patchName, String statusMethod, @Nullable String staysWhilePaused,
                BooleanSetting... switches) {
        this.patchName = patchName;
        this.statusMethod = statusMethod;
        this.staysWhilePaused = staysWhilePaused;
        this.switches = Collections.unmodifiableList(Arrays.asList(switches));
    }

    public boolean inBuild() {
        Set<PatchFamily> forced = inBuildForTests;
        if (forced != null) return forced.contains(this);
        try {
            return Boolean.TRUE.equals(SettingsStatus.class.getMethod(statusMethod).invoke(null));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Logger.printException(() -> "Could not ask whether " + patchName + " is in this build", failure);
            return false;
        }
    }

    public static Set<PatchFamily> inThisBuild() {
        Set<PatchFamily> found = EnumSet.noneOf(PatchFamily.class);
        for (PatchFamily family : values()) {
            if (family.inBuild()) found.add(family);
        }
        return found;
    }

    static List<String> missingDefaults(Set<PatchFamily> inBuild) {
        List<String> names = new ArrayList<>();
        for (PatchFamily family : values()) {
            if (DEFAULT_SELECTION.contains(family) && !inBuild.contains(family)) names.add(family.patchName);
        }
        return names;
    }

    @Nullable
    static String staysWhilePausedSummary(Set<PatchFamily> inBuild) {
        List<String> parts = new ArrayList<>();
        for (PatchFamily family : values()) {
            if (inBuild.contains(family) && family.staysWhilePaused != null) {
                parts.add(L10n.t(family.staysWhilePaused) + " (" + L10n.isolate(family.patchName) + ")");
            }
        }
        if (parts.isEmpty()) return null;
        return L10n.capitalize(L10n.quantity(parts.size(),
                "%1$s. It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                        + "and leave out that patch.",
                "%1$s. They were set when you patched, so Pause can't turn them off. To rule one out, patch "
                        + "again and leave out the patch in brackets after it.",
                L10n.join(parts)));
    }

    static List<String> reportLines(Set<PatchFamily> inBuild, boolean paused) {
        List<String> lines = new ArrayList<>();
        List<String> absent = new ArrayList<>();
        for (PatchFamily family : values()) {
            if (inBuild.contains(family)) lines.add(family.reportLine(paused));
            else absent.add(family.patchName);
        }
        if (inBuild.contains(DISABLE_ANALYTICS)) {
            int mask = SettingsStatus.analyticsAddressMask();
            if (mask <= 0 || (mask & ~7) != 0) {
                lines.add("analytics addresses: coverage not recorded");
            } else {
                List<String> matched = new ArrayList<>();
                List<String> missing = new ArrayList<>();
                String[] kinds = {"PIGEON", "DEFAULT", "MQTT"};
                for (int i = 0; i < kinds.length; i++) {
                    ((mask & (1 << i)) != 0 ? matched : missing).add(kinds[i]);
                }
                lines.add("analytics addresses: matched=" + String.join(", ", matched)
                        + "; missing=" + (missing.isEmpty() ? "none" : String.join(", ", missing)));
            }
        }
        if (!absent.isEmpty()) lines.add("not in this build: " + String.join(", ", absent));
        List<String> defaults = missingDefaults(inBuild);
        if (!defaults.isEmpty()) lines.add("left out of Manager's default selection: " + String.join(", ", defaults));
        return lines;
    }

    private String reportLine(boolean paused) {
        StringBuilder line = new StringBuilder(patchName).append(": ");
        if (switches.isEmpty()) {
            if (staysWhilePaused == null) {
                return line.append("enabled (configured via parent feature)").toString();
            }
            return line.append("no switch, stays in while paused: ").append(staysWhilePaused).toString();
        }
        boolean anyOn = false;
        for (BooleanSetting setting : switches) anyOn |= setting.savedValue();
        line.append(paused ? "disabled while paused (saved " : anyOn ? "on (" : "disabled by its switch (");
        for (int i = 0; i < switches.size(); i++) {
            if (i > 0) line.append(", ");
            BooleanSetting setting = switches.get(i);
            line.append(setting.key).append(setting.savedValue() ? "=on" : "=off");
        }
        line.append(')');
        if (staysWhilePaused != null) line.append("; stays in while paused: ").append(staysWhilePaused);
        return line.toString();
    }

    public static void registerDiagnostics() {
        LogBufferManager.registerReportSection(REPORT);
        LogBufferManager.registerReportSection(SupportedLinks.REPORT);
        for (PatchFamily family : values()) {
            if (family.switches.isEmpty() && family.staysWhilePaused != null) {
                HookStatus.runsWhilePaused(family.patchName);
            }
        }
    }

    static final LogBufferManager.ReportSection REPORT = new LogBufferManager.ReportSection() {
        @Override
        public String title() {
            return "PATCHES";
        }

        @Override
        public List<String> lines() {
            return reportLines(inThisBuild(), HushThreadsPause.isPaused());
        }
    };
}
