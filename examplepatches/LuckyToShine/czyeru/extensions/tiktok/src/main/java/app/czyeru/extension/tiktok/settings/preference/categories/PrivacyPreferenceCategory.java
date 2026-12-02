package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.czyeru.extension.tiktok.privacy.BenchmarkRuns;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;
import app.czyeru.extension.tiktok.settings.preference.AccountCleanupPreference;
import app.czyeru.extension.tiktok.settings.preference.CommentPickerPreference;
import app.czyeru.extension.tiktok.settings.preference.ChoicePreference;
import app.czyeru.extension.tiktok.settings.preference.InputTextPreference;
import app.czyeru.extension.tiktok.privacy.AccountCleanupSources.Kind;
import app.czyeru.extension.tiktok.privacy.StoreIdentity;
import app.czyeru.extension.tiktok.network.NetworkProxy;
import app.czyeru.extension.tiktok.settings.preference.GhostModePreference;

/**
 * Privacy settings of the patches ported from Hushfeed
 * (https://github.com/SysAdminDoc/hushfeed) at b05529fe9. Row texts are Hushfeed's.
 */
@SuppressWarnings("deprecation")
public final class PrivacyPreferenceCategory extends ConditionalPreferenceCategory {
    public PrivacyPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Privacy");
    }

    /** Whether any of these patches is in this build. */
    public static boolean anyIncluded() {
        return SettingsStatus.watchHistoryEnabled
                || SettingsStatus.searchHistoryEnabled
                || SettingsStatus.contactListBlockerEnabled
                || SettingsStatus.installedAppsBlockerEnabled
                || SettingsStatus.locationGovernorEnabled
                || SettingsStatus.cameraMicIndicatorEnabled
                || SettingsStatus.devicePrivacyGuardEnabled
                || SettingsStatus.browserPrivacyGuardEnabled
                || SettingsStatus.aiProfilingEnabled
                || SettingsStatus.resourceGovernorEnabled
                || SettingsStatus.disableTelemetryEnabled
                || SettingsStatus.appLockEnabled
                || SettingsStatus.accountCleanupEnabled
                || SettingsStatus.storeIdentityEnabled
                || SettingsStatus.networkProxyEnabled
                || SettingsStatus.ghostModeEnabled;
    }

    /** How many of these switches are on, for the menu row. */
    public static int countOn() {
        int on = 0;
        if (SettingsStatus.watchHistoryEnabled && Settings.STOP_WATCH_HISTORY.get()) on++;
        if (SettingsStatus.searchHistoryEnabled && Settings.STOP_SEARCH_HISTORY.get()) on++;
        if (SettingsStatus.contactListBlockerEnabled && Settings.BLOCK_CONTACT_LIST.get()) on++;
        if (SettingsStatus.installedAppsBlockerEnabled && Settings.BLOCK_INSTALLED_APPS.get()) on++;
        if (SettingsStatus.locationGovernorEnabled && Settings.BLOCK_LOCATION.get()) on++;
        if (SettingsStatus.cameraMicIndicatorEnabled && Settings.CAMERA_MIC_INDICATOR.get()) on++;
        if (SettingsStatus.devicePrivacyGuardEnabled && Settings.BLOCK_CLIPBOARD_READS.get()) on++;
        if (SettingsStatus.devicePrivacyGuardEnabled && Settings.HIDE_VPN.get()) on++;
        if (SettingsStatus.devicePrivacyGuardEnabled && Settings.BLOCK_ADVERTISING_ID.get()) on++;
        if (SettingsStatus.devicePrivacyGuardEnabled && Settings.HIDE_ROOT.get()) on++;
        if (SettingsStatus.browserPrivacyGuardEnabled && Settings.BLOCK_WEBVIEW_JS_INTERFACES.get()) on++;
        if (SettingsStatus.aiProfilingEnabled && Settings.STOP_AI_PROFILING.get()) on++;
        if (SettingsStatus.resourceGovernorEnabled && Settings.BLOCK_MOTION_SENSORS.get()) on++;
        if (SettingsStatus.resourceGovernorEnabled && Settings.STOP_BENCHMARK_RUNS.get()) on++;
        if (SettingsStatus.disableTelemetryEnabled && Settings.DISABLE_ANALYTICS.get()) on++;
        if ((SettingsStatus.appLockEnabled) && Settings.APP_LOCK.get()) on++;
        if ((SettingsStatus.accountCleanupEnabled) && Settings.TAP_TO_REMOVE.get()) on++;
        if ((SettingsStatus.storeIdentityEnabled) && Settings.STORE_IDENTITY.get()) on++;
        if ((SettingsStatus.networkProxyEnabled) && Settings.NETWORK_PROXY.get()) on++;
        if ((SettingsStatus.ghostModeEnabled) && Settings.GHOST_HIDE_STORY_VIEWS.get()) on++;
        if ((SettingsStatus.ghostModeEnabled) && Settings.GHOST_HIDE_PROFILE_VISITS.get()) on++;
        if ((SettingsStatus.ghostModeEnabled) && Settings.GHOST_HIDE_TYPING.get()) on++;
        if ((SettingsStatus.ghostModeEnabled) && Settings.GHOST_HIDE_ONLINE_STATUS.get()) on++;
        if ((SettingsStatus.ghostModeEnabled) && Settings.GHOST_HIDE_LIVE_VIEWS.get()) on++;
        if ((SettingsStatus.ghostModeEnabled) && Settings.GHOST_LIVE_DOUBLE_TAP.get()) on++;
        if ((SettingsStatus.ghostModeEnabled) && Settings.GHOST_LOCAL_LIKES.get()) on++;
        return on;
    }

    @Override
    public boolean getSettingsStatus() {
        return anyIncluded();
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.watchHistoryEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep videos out of Watch history",
                    "Stops TikTok from reporting the videos you watch, so they don't get added "
                            + "to Watch history in Activity center. Your views won't count and "
                            + "For You learns less. Likes, follows and searches are still seen.",
                    Settings.STOP_WATCH_HISTORY
            ));
        }
        if (SettingsStatus.searchHistoryEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Don't save new searches",
                    "Keep what you search for out of the search history TikTok saves on this phone. "
                            + "Searches already there stay until you delete them, and TikTok's servers "
                            + "may still keep their own record.",
                    Settings.STOP_SEARCH_HISTORY
            ));
        }
        if (SettingsStatus.contactListBlockerEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Block contact list access",
                    "TikTok sees an empty contact list instead of yours. Find Friends and "
                            + "People you may know can no longer use your contacts.",
                    Settings.BLOCK_CONTACT_LIST
            ));
        }
        if (SettingsStatus.installedAppsBlockerEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Block installed app scanning",
                    "TikTok sees an empty list of apps instead of the apps on your phone. "
                            + "Checks for one specific app, such as when TikTok opens an app "
                            + "you tap, still work.",
                    Settings.BLOCK_INSTALLED_APPS
            ));
        }
        if (SettingsStatus.locationGovernorEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Block location",
                    "TikTok gets no location from your phone. The Region settings change your "
                            + "country and time zone. This switch stops the exact position.",
                    Settings.BLOCK_LOCATION
            ));
        }
        if (SettingsStatus.cameraMicIndicatorEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show when the camera or microphone is in use",
                    "A green square in the top corner while TikTok has the camera open, and an "
                            + "orange diamond while it records sound. They go when the access ends.",
                    Settings.CAMERA_MIC_INDICATOR
            ));
        }
        if (SettingsStatus.devicePrivacyGuardEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Block clipboard reads",
                    "Stop TikTok reading what you copied. Copying a link from TikTok still works.",
                    Settings.BLOCK_CLIPBOARD_READS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide a VPN connection",
                    "Android stops telling TikTok a VPN is on, and the VPN's tunnel is left out "
                            + "of the network list. TikTok can still see the VPN's IP address. "
                            + "Leave this off if you need a feature that checks for a VPN.",
                    Settings.HIDE_VPN
            ));
            addPreference(new TogglePreference(
                    context,
                    "Block the advertising ID",
                    "TikTok gets a blank advertising ID, like the one Android gives after you "
                            + "delete yours. Apps can't use it to recognize your phone.",
                    Settings.BLOCK_ADVERTISING_ID
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide root",
                    "Hide root status and details about root tools from TikTok.",
                    Settings.HIDE_ROOT
            ));
        }
        if (SettingsStatus.browserPrivacyGuardEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Protect external pages in TikTok's browser",
                    "Stops websites you open from inside TikTok from reaching back into the "
                            + "app. TikTok's own pages, such as Activity center, Watch history, "
                            + "shop checkout and CAPTCHA, keep working.",
                    Settings.BLOCK_WEBVIEW_JS_INTERFACES
            ));
        }
        if (SettingsStatus.aiProfilingEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Stop on-device AI profiling",
                    "Stop TikTok's built-in AI engine from starting, so it doesn't get a copy of "
                            + "everything TikTok logs about your use. TikTok works as if the engine "
                            + "weren't there.",
                    Settings.STOP_AI_PROFILING
            ));
        }
        if (SettingsStatus.resourceGovernorEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Block motion sensors",
                    "Stops TikTok from reading your phone's motion and compass sensors. Apps "
                            + "can use them to recognize your phone.",
                    Settings.BLOCK_MOTION_SENSORS
            ));
            TogglePreference benchmark = new TogglePreference(
                    context,
                    "Stop TikTok's speed tests",
                    "TikTok sometimes tests your phone's speed in a background process that can "
                            + "use a lot of memory. This stops that test from starting. One "
                            + "already running ends when TikTok restarts.",
                    Settings.STOP_BENCHMARK_RUNS
            );
            benchmark.setOnPreferenceChangeListener((preference, value) -> {
                BenchmarkRuns.settingsChanged(context, Boolean.TRUE.equals(value));
                return true;
            });
            addPreference(benchmark);
        }
        if (SettingsStatus.disableTelemetryEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Stop analytics and tracking",
                    "Stops TikTok from sending usage reports, ad tracking and crash reports. "
                            + "TikTok's own diagnostic tools go quiet too. The settings TikTok "
                            + "downloads to check its own requests still come through.",
                    Settings.DISABLE_ANALYTICS
            ));
        }
        if (SettingsStatus.appLockEnabled || SettingsStatus.accountCleanupEnabled || SettingsStatus.storeIdentityEnabled || SettingsStatus.networkProxyEnabled) {
            addPreference(group(context, "Lock, cleanup and network"));
        }

        if (SettingsStatus.appLockEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Lock TikTok",
                    "Ask for the unlock your phone uses, like a fingerprint or a PIN, when TikTok "
                            + "starts and when you come back to it. A link you open from another app "
                            + "still goes to its video once you unlock. While this is on, TikTok's "
                            + "preview in recent apps stays blank. Needs a screen lock on the phone.",
                    Settings.APP_LOCK
            ));
            addPreference(new ChoicePreference(context, "Lock again after", Settings.APP_LOCK_TIMEOUT,
                    new String[]{"Right away", "After 1 minute", "After 5 minutes", "After 15 minutes"},
                    new String[]{"0", "1", "5", "15"}));
        }
        if (SettingsStatus.accountCleanupEnabled) {
            // Actions, not switches: each tap counts down with Cancel, then runs.
            addPreference(new AccountCleanupPreference(context, Kind.REPOSTS));
            addPreference(new AccountCleanupPreference(context, Kind.LIKES));
            addPreference(new AccountCleanupPreference(context, Kind.FAVORITES));
            if (SettingsStatus.quickRemoveEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Tap a video to remove it",
                        "In your own Liked videos, Favorites and Reposts, a tap takes the video off "
                                + "that list instead of opening it.",
                        Settings.TAP_TO_REMOVE
                ));
            }
            addPreference(new AccountCleanupPreference(context, Kind.COMMENTS));
            addPreference(new CommentPickerPreference(context));
            addPreference(new AccountCleanupPreference(context, Kind.NOT_FOLLOWING_BACK));
        }
        if (SettingsStatus.storeIdentityEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Pass TikTok's install checks",
                    "TikTok checks how it was signed and installed. This answers those checks "
                            + "the way the Play Store version would. Try it if follows or likes "
                            + "undo themselves after a refresh. It may not help, since TikTok "
                            + "has other checks.",
                    Settings.STORE_IDENTITY
            ));
            addPreference(new ChoicePreference(context, "Store TikTok thinks it came from",
                    Settings.STORE_IDENTITY_INSTALLER,
                    new String[]{"Play Store", "Galaxy Store", "AppGallery", "Amazon Appstore"},
                    StoreIdentity.installers()));
        }
        if (SettingsStatus.networkProxyEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Send TikTok through a proxy",
                    "Sends TikTok's feed, search, comments and other app traffic through the proxy "
                            + "below. Videos and LIVE streams still connect directly. Saves and "
                            + "short-link lookups also connect directly, after their own "
                            + "address checks. Other apps aren't affected.",
                    Settings.NETWORK_PROXY
            ));
            addPreference(new ChoicePreference(context, "Proxy type", Settings.NETWORK_PROXY_TYPE,
                    new String[]{"HTTP", "SOCKS5"},
                    new String[]{NetworkProxy.TYPE_HTTP, NetworkProxy.TYPE_SOCKS5}));
            addPreference(new InputTextPreference(context,
                    "Proxy host", "The proxy's address, like 192.168.1.20 or proxy.example.com. An invalid one is ignored.",
                    Settings.NETWORK_PROXY_HOST));
            addPreference(new InputTextPreference(context,
                    "Proxy port", "The port the proxy listens on, like 8080 or 1080.",
                    Settings.NETWORK_PROXY_PORT));
            addPreference(new InputTextPreference(context,
                    "Proxy user name",
                    "Optional. Leave empty for a proxy without a password. TikTok signs in through a "
                            + "small relay on this phone, which other apps here could reach while "
                            + "TikTok is open.",
                    Settings.NETWORK_PROXY_USER));
            addPreference(new InputTextPreference(context,
                    "Proxy password", "Optional, used with the user name. It isn't shown, logged or put in a backup.",
                    Settings.NETWORK_PROXY_PASSWORD).withSecret());
        }
        if (SettingsStatus.ghostModeEnabled) {
            addPreference(group(context, "Ghost mode"));
        }

        if (SettingsStatus.ghostModeEnabled) {
            addPreference(new GhostModePreference(context));
            addPreference(new TogglePreference(
                    context,
                    "Hide story views",
                    "You stay off the viewer list of stories you watch. Needs Ghost mode on.",
                    Settings.GHOST_HIDE_STORY_VIEWS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide profile visits",
                    "You stay off the Profile views list of people whose profile you open. Needs "
                            + "Ghost mode on.",
                    Settings.GHOST_HIDE_PROFILE_VISITS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide typing",
                    "People you chat with won't see that you're typing. Needs Ghost mode on.",
                    Settings.GHOST_HIDE_TYPING
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide online status",
                    "Friends won't see a green dot or Active now while you're in TikTok. Needs "
                            + "Ghost mode on. Their status may stop updating for you, and your "
                            + "last status can linger.",
                    Settings.GHOST_HIDE_ONLINE_STATUS
            ));
            if (SettingsStatus.ghostModeLiveViewsEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Watch LIVEs unseen",
                        "You stay off the viewer list of LIVEs you open. Tap the eye in a LIVE to let "
                                + "that host see you. Needs Ghost mode on.",
                        Settings.GHOST_HIDE_LIVE_VIEWS
                ));
                addPreference(new TogglePreference(
                        context,
                        "Double tap to let the host see you",
                        "No eye on the video. Double tap a LIVE to let that host see you, and the "
                                + "next LIVE you open hides you again. Needs Watch LIVEs unseen on.",
                        Settings.GHOST_LIVE_DOUBLE_TAP
                ));
            }
            if (SettingsStatus.ghostModeLocalLikesEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Keep likes on this phone",
                        "A like you give a video stays on this phone. The heart turns red, but TikTok "
                                + "isn't told, so the creator never sees it and it isn't on your "
                                + "profile. Needs Ghost mode on.",
                        Settings.GHOST_LOCAL_LIKES
                ));
            }
        }
    }
}
