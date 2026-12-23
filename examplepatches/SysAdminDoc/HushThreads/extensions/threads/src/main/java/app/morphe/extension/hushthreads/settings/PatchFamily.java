/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.morphe.extension.hushthreads.settings;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.L10n;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.preference.LogBufferManager;

/**
 * Every patch in this source, and what Pause does to it.
 *
 * <p>Pause and safe mode work through the switches: while either is on, every feature switch
 * answers off and the hook behind it takes Threads' own path. The hook's code is still there,
 * only its answer changes, and Debug logging keeps its saved value. An edit made when you patched
 * has no switch to ask: a removed manifest permission or a rewritten signer check stays in until
 * you patch again, so each such patch says what of it stays.
 *
 * <p>The settings screen and the diagnostic report read this list, so they can't disagree about
 * it. A family is found in this build by the name of its {@link SettingsStatus} method, the same
 * name the patch uses to switch that method on.
 */
public enum PatchFamily {
    HIDE_ADS(FamilyNames.HIDE_ADS, "hideAds", null,
            Settings.HIDE_ADS),
    HIDE_SUGGESTED_USERS(FamilyNames.HIDE_SUGGESTED_USERS, "hideSuggestedUsers", null,
            Settings.HIDE_SUGGESTED_USERS, Settings.HIDE_SEARCH_SUGGESTIONS, Settings.HIDE_SUGGESTED_THREADS),
    HIDE_INTEREST_PROMPTS(FamilyNames.HIDE_INTEREST_PROMPTS, "hideInterestPrompts", null,
            Settings.HIDE_INTEREST_PROMPTS),
    HIDE_LIVE_CHATS(FamilyNames.HIDE_LIVE_CHATS, "hideLiveChats", null,
            Settings.HIDE_LIVE_CHATS),
    HIDE_REPOSTS(FamilyNames.HIDE_REPOSTS, "hideReposts", null,
            Settings.HIDE_REPOSTS),
    HIDE_AI_LABELED_POSTS(FamilyNames.HIDE_AI_LABELED_POSTS, "hideAiLabeledPosts", null,
            Settings.HIDE_AI_LABELED_POSTS),
    HIDE_META_AI(FamilyNames.HIDE_META_AI, "hideMetaAi", null,
            Settings.HIDE_META_AI),
    HIDE_TRENDS(FamilyNames.HIDE_TRENDS, "hideTrends", null,
            Settings.HIDE_TRENDS),
    HIDE_ACTIVITY_SUGGESTIONS(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS, "hideActivitySuggestions", null,
            Settings.HIDE_ACTIVITY_SUGGESTIONS),
    RETURN_REFRESH(FamilyNames.RETURN_REFRESH, "returnRefresh", null,
            Settings.BLOCK_RETURN_REFRESH, Settings.RETURN_REFRESH_NO_LIMIT),
    VIDEO_AUTOPLAY(FamilyNames.VIDEO_AUTOPLAY, "disableVideoAutoplay", null,
            Settings.DISABLE_VIDEO_AUTOPLAY),
    VIDEO_LOOPING(FamilyNames.VIDEO_LOOPING, "disableVideoLooping", null,
            Settings.DISABLE_VIDEO_LOOPING),
    MAX_IMAGE_QUALITY(FamilyNames.MAX_IMAGE_QUALITY, "maxImageQuality", null,
            Settings.MAX_IMAGE_QUALITY),
    SWIPE_TO_SEARCH(FamilyNames.SWIPE_TO_SEARCH, "disableSwipeToSearch", null,
            Settings.DISABLE_SWIPE_TO_SEARCH),
    SANITIZE_SHARING_LINKS(FamilyNames.SANITIZE_SHARING_LINKS, "sanitizeSharingLinks", null,
            Settings.SANITIZE_SHARING_LINKS),
    EXTERNAL_BROWSER(FamilyNames.EXTERNAL_BROWSER, "openLinksExternally", null,
            Settings.OPEN_LINKS_EXTERNALLY),
    SKIP_BATCH_ALARM(FamilyNames.SKIP_BATCH_ALARM, "skipBatchAlarm", null),
    DISABLE_ANALYTICS(FamilyNames.DISABLE_ANALYTICS, "disableAnalytics", null,
            Settings.DISABLE_ANALYTICS),
    SCREENSHOT_DETECTION(FamilyNames.SCREENSHOT_DETECTION, "disableScreenshotDetection", null,
            Settings.DISABLE_SCREENSHOT_DETECTION),
    STRIP_PHOTO_METADATA(FamilyNames.STRIP_PHOTO_METADATA, "stripPhotoMetadata", null,
            Settings.STRIP_PHOTO_METADATA),
    SPOOF_SIM_REGION(FamilyNames.SPOOF_SIM_REGION, "spoofSimRegion", null,
            Settings.SPOOF_SIM_REGION),
    DONT_SAVE_RECENT_SEARCHES(FamilyNames.DONT_SAVE_RECENT_SEARCHES, "dontSaveRecentSearches", null,
            Settings.DONT_SAVE_RECENT_SEARCHES),
    HIDE_TYPING(FamilyNames.HIDE_TYPING, "hideTyping", null,
            Settings.HIDE_TYPING),
    HIDE_SEEN(FamilyNames.HIDE_SEEN, "hideSeen", null,
            Settings.HIDE_SEEN),
    SAVE_MEDIA(FamilyNames.SAVE_MEDIA, "saveMedia", null,
            Settings.SAVE_MEDIA, Settings.DOWNLOAD_COMPATIBLE, Settings.SAVE_POST_AUTHOR, Settings.SAVE_POST_TEXT,
            Settings.SAVE_POST_LIKES, Settings.SAVE_POST_REPLIES),
    PURE_BLACK(FamilyNames.PURE_BLACK, "pureBlack", null,
            Settings.PURE_BLACK),
    HEADER_LOGO(FamilyNames.HEADER_LOGO, "headerLogo", null,
            Settings.HEADER_LOGO),
    CUSTOM_FONT(FamilyNames.CUSTOM_FONT, "customFont", null,
            Settings.CUSTOM_FONT),
    HIDE_INSTAGRAM_BUTTON(FamilyNames.HIDE_INSTAGRAM_BUTTON, "hideInstagramButton", null,
            Settings.HIDE_INSTAGRAM_BUTTON),
    HIDE_CREATE_GROUP_BUTTON(FamilyNames.HIDE_CREATE_GROUP_BUTTON, "hideCreateGroupButton", null,
            Settings.HIDE_CREATE_GROUP_BUTTON),
    HIDE_SHARE_SUGGESTIONS(FamilyNames.HIDE_SHARE_SUGGESTIONS, "hideShareSuggestions", null,
            Settings.HIDE_SHARE_SUGGESTIONS),
    HIDE_ACTIVITY_BADGE(FamilyNames.HIDE_ACTIVITY_BADGE, "hideActivityBadge", null,
            Settings.HIDE_ACTIVITY_BADGE),
    HIDE_NOTIFICATION_PROMPTS(FamilyNames.HIDE_NOTIFICATION_PROMPTS, "hideNotificationPrompts", null,
            Settings.HIDE_NOTIFICATION_PROMPTS),
    FLOATING_TAB_BAR(FamilyNames.FLOATING_TAB_BAR, "floatingTabBar", null,
            Settings.FLOATING_TAB_BAR),
    HIDE_GHOST_POST_BUBBLES(FamilyNames.HIDE_GHOST_POST_BUBBLES, "hideGhostPostBubbles", null,
            Settings.HIDE_GHOST_POST_BUBBLES),
    HIDE_POST_BUTTONS(FamilyNames.HIDE_POST_BUTTONS, "hidePostButtons", null,
            Settings.HIDE_LIKE_BUTTON, Settings.HIDE_REPLY_BUTTON, Settings.HIDE_REPOST_BUTTON,
            Settings.HIDE_SHARE_BUTTON, Settings.HIDE_SAVE_BUTTON),
    HOLD_TO_REPOST(FamilyNames.HOLD_TO_REPOST, "holdToRepost", null,
            Settings.HOLD_TO_REPOST),
    FULL_SIZE_PROFILE_PICTURES(FamilyNames.FULL_SIZE_PROFILE_PICTURES, "fullSizeProfilePictures", null,
            Settings.FULL_SIZE_PROFILE_PICTURES),
    EXACT_POST_TIMES(FamilyNames.EXACT_POST_TIMES, "exactPostTimes", null,
            Settings.EXACT_POST_TIMES, Settings.EXACT_POST_TIMES_KEEP_SHORT),
    FILTER_COMMENTS(FamilyNames.FILTER_COMMENTS, "filterComments", null,
            Settings.FILTER_COMMENTS, Settings.HIDE_COMMENT_LINKS),
    FILTER_FEED_POSTS(FamilyNames.FILTER_FEED_POSTS, "filterFeedPosts", null,
            Settings.FILTER_FEED_POSTS),
    // A manifest can't be switched at run time: the permission is gone from the APK whether or not
    // HushThreads is paused.
    REMOVE_AD_ID(FamilyNames.REMOVE_AD_ID, "removeAdId", "the removed advertising ID permission"),
    RESTORE_TRUST(FamilyNames.RESTORE_TRUST, "restoreTrust", "the re-signed build fix"),
    // The push sign-up's call is rewritten in the APK, so a pause can't bring the crash back.
    PUSH_REGISTRATION(FamilyNames.PUSH_REGISTRATION, "fixPushRegistration", "the notification setup fix"),
    VERSION_CODE(FamilyNames.VERSION_CODE, "versionCode", "the raised version code"),
    REMOVE_SHARE_TARGETS(FamilyNames.REMOVE_SHARE_TARGETS, "removeShareTargets", "the removed share sheet entry"),
    TRUST_USER_CERTIFICATES(FamilyNames.TRUST_USER_CERTIFICATES, "trustUserCertificates", "the user certificate trust"),
    // Both are in the manifest, which Pause can't change either.
    CHANGE_PACKAGE_NAME(FamilyNames.CHANGE_PACKAGE_NAME, "changePackageName", "the new package name"),
    CHANGE_APP_NAME(FamilyNames.CHANGE_APP_NAME, "changeAppName", "the new app name"),
    // The icon is in the APK's resources, which Pause can't change either.
    CUSTOM_LAUNCHER_ICON(FamilyNames.CUSTOM_LAUNCHER_ICON, "customLauncherIcon", "the HushThreads icon");

    /** The patch's name in Morphe Manager. */
    public final String patchName;

    /** The {@link SettingsStatus} method the patch switches on. */
    final String statusMethod;

    /**
     * What of this patch stays in while HushThreads is paused, or null when nothing does. One
     * thing, never a plural: alone on the screen it's followed by its patch's name in brackets and
     * "It was set when you patched".
     * It says what stays in, not what the patch is called. The name follows it in brackets, so an
     * item that was the name would read it twice.
     * The English is also a key of {@link L10n}: the screen shows it translated, and the report
     * keeps it in English.
     */
    @Nullable
    public final String staysWhilePaused;

    /** Switches owned by this family for navigation and settings upgrades. */
    public final List<BooleanSetting> switches;

    /** The alarm guard follows the existing analytics switch without owning a second copy. */
    List<BooleanSetting> controllingSwitches() {
        return this == SKIP_BATCH_ALARM ? DISABLE_ANALYTICS.switches : switches;
    }

    /**
     * The switches of the settings entry itself, which no family owns: every build with this screen
     * carries them: the release check, and Copy text on long press, whose hooks the settings patch
     * brings in. Pause turns them off like a family's switches, so the screen draws them above the
     * Pause row with the rest.
     */
    static final List<BooleanSetting> ENTRY_SWITCHES =
            Collections.unmodifiableList(Arrays.asList(Settings.CHECK_FOR_RELEASES, Settings.COPY_TEXT));


    /**
     * The patches Morphe Manager leaves out of its default selection. The batch alarm option follows
     * Disable analytics at runtime. The others go in when you
     * patch with no switch to leave Threads as it ships: Change version code raises the version
     * every later build has to keep, Remove share targets takes entries out of the manifest, Trust
     * user-added certificates lets your own certificates past Android's checks, and Change package
     * name and Change app name make a second app beside Threads instead of an update to it.
     * Everything else is in the default selection, with any switch a patch brought in from this list
     * starting off.
     */
    private static final EnumSet<PatchFamily> OPT_IN =
            EnumSet.of(VERSION_CODE, REMOVE_SHARE_TARGETS, TRUST_USER_CERTIFICATES, CHANGE_PACKAGE_NAME, CHANGE_APP_NAME,
                    CUSTOM_LAUNCHER_ICON, SKIP_BATCH_ALARM);

    /**
     * Manager's defaults, held to patches-list.json by PatchFamilyTest (Hushfacebook 814acd23), so a
     * new patch fails it until patches-list.json and {@link #OPT_IN} agree on it.
     */
    static final Set<PatchFamily> DEFAULT_SELECTION = Collections.unmodifiableSet(EnumSet.complementOf(OPT_IN));

    /** The families a test says this build carries, instead of asking {@link SettingsStatus}. */
    @Nullable
    static volatile Set<PatchFamily> inBuildForTests;

    PatchFamily(String patchName, String statusMethod, @Nullable String staysWhilePaused,
                BooleanSetting... switches) {
        this.patchName = patchName;
        this.statusMethod = statusMethod;
        this.staysWhilePaused = staysWhilePaused;
        this.switches = Collections.unmodifiableList(Arrays.asList(switches));
    }

    /** Whether this patch was selected for this build. */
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

    /** The families this build carries, in declaration order. */
    public static Set<PatchFamily> inThisBuild() {
        Set<PatchFamily> found = EnumSet.noneOf(PatchFamily.class);
        for (PatchFamily family : values()) {
            if (family.inBuild()) found.add(family);
        }
        return found;
    }

    /** Missing default patches in family declaration order (Hushfacebook 814acd23). */
    static List<String> missingDefaults(Set<PatchFamily> inBuild) {
        List<String> names = new ArrayList<>();
        for (PatchFamily family : values()) {
            if (DEFAULT_SELECTION.contains(family) && !inBuild.contains(family)) names.add(family.patchName);
        }
        return names;
    }

    /**
     * What of these families stays in while HushThreads is paused, as a sentence in the phone's
     * language, or null when a pause turns every one of them off. The list leads the sentence, so
     * its first letter is raised the way that language does it.
     *
     * <p>Each item is followed by its patch's name in brackets, the name Morphe Manager lists it
     * under, which stays English there. "The removed advertising ID permission" is found in Manager
     * as Remove the advertising ID, and nothing in the item's own words said so.
     */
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

    /**
     * One line per family in this build, saying whether a switch runs it, what the switch is set
     * to and what stays in while paused, then the families this build doesn't carry.
     */
    static List<String> reportLines(Set<PatchFamily> inBuild, boolean paused) {
        List<String> lines = new ArrayList<>();
        List<String> absent = new ArrayList<>();
        for (PatchFamily family : values()) {
            if (inBuild.contains(family)) lines.add(family.reportLine(paused));
            else absent.add(family.patchName);
        }
        if (inBuild.contains(DISABLE_ANALYTICS)) {
            int mask = SettingsStatus.analyticsAddressMask();
            if (mask <= 0 || (mask & ~15) != 0) {
                lines.add("analytics addresses: coverage not recorded");
            } else {
                List<String> matched = new ArrayList<>();
                List<String> missing = new ArrayList<>();
                String[] kinds = {"PIGEON", "DEFAULT", "MQTT", "NATIVE"};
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


    /**
     * "on", "disabled by its switch" or "disabled while paused", then the saved switches. A
     * family with more than one switch is on while any is: each hides its own kind of post.
     */
    private String reportLine(boolean paused) {
        StringBuilder line = new StringBuilder(patchName).append(": ");
        List<BooleanSetting> controls = controllingSwitches();
        if (controls.isEmpty()) {
            return line.append("no switch, stays in while paused: ").append(staysWhilePaused).toString();
        }
        boolean anyOn = false;
        for (BooleanSetting setting : controls) anyOn |= setting.savedValue();
        if (this == SKIP_BATCH_ALARM && anyOn && !paused) {
            return line.append("follows Disable analytics when all three address hooks are available").toString();
        }
        line.append(paused ? "disabled while paused (saved " : anyOn ? "on (" : "disabled by its switch (");
        for (int i = 0; i < controls.size(); i++) {
            if (i > 0) line.append(", ");
            BooleanSetting setting = controls.get(i);
            line.append(setting.key).append(setting.savedValue() ? "=on" : "=off");
        }
        line.append(')');
        if (staysWhilePaused != null) line.append("; stays in while paused: ").append(staysWhilePaused);
        return line.toString();
    }

    /**
     * Registers the [PATCHES] report section, and tells Hook status which families no pause
     * reaches, so a paused export marks only the ones a switch runs. Registering twice keeps one.
     */
    public static void registerDiagnostics() {
        LogBufferManager.registerReportSection(REPORT);
        LogBufferManager.registerReportSection(SupportedLinks.REPORT);
        for (PatchFamily family : values()) {
            if (family.controllingSwitches().isEmpty()) HookStatus.runsWhilePaused(family.patchName);
        }
    }

    /** The [PATCHES] section of the diagnostic report. */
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
