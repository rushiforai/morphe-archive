/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import app.zaxor.aurora.AuroraI18n;
import android.app.Dialog;
import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraControlHub;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.appearance.AccentColor;
import app.zaxor.extension.zalo.appearance.AccentColorPage;
import app.zaxor.extension.zalo.appearance.AppIconPage;
import app.zaxor.extension.zalo.appearance.ChatTextColorPage;
import app.zaxor.extension.zalo.appearance.ChatWallpaper;
import app.zaxor.extension.zalo.appearance.ChatWallpaperPage;
import app.zaxor.extension.zalo.appearance.CustomFont;
import app.zaxor.extension.zalo.buglog.BugLogExport;
import app.zaxor.extension.zalo.buglog.FeedbackDialog;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.call.CallRecorder;
import app.zaxor.extension.zalo.call.RecordingFolder;
import app.zaxor.extension.zalo.call.RecordingLibrary;
import app.zaxor.extension.zalo.call.RecordingRetention;
import app.zaxor.extension.zalo.call.SmartCallShield;
import app.zaxor.extension.zalo.chat.GhostMode;
import app.zaxor.extension.zalo.chat.InstantDeleteEffect;
import app.zaxor.extension.zalo.chat.MessageInputLines;
import app.zaxor.extension.zalo.chat.MuteMentionAll;
import app.zaxor.extension.zalo.chat.OnlineStatus;
import app.zaxor.extension.zalo.chat.ReactionControls;
import app.zaxor.extension.zalo.chat.StickerSendGuard;
import app.zaxor.extension.zalo.chat.ZaloRecalledMessageKeeper;
import app.zaxor.extension.zalo.chat.ZaloRecalledVaultStore;
import app.zaxor.extension.zalo.chat.ZaloRecalledVaultStudio;
import app.zaxor.extension.zalo.extras.ZaloRemoteConfig;
import app.zaxor.extension.zalo.extras.ZaxorExtras;
import app.zaxor.extension.zalo.messages.ChatTags;
import app.zaxor.extension.zalo.messages.CleanChatList;
import app.zaxor.extension.zalo.chat.ChatOptions;
import app.zaxor.extension.zalo.messages.FastNotifications;
import app.zaxor.extension.zalo.messages.InboxFilter;
import app.zaxor.extension.zalo.messages.MessagesTab;
import app.zaxor.extension.zalo.messages.NotificationCooldown;
import app.zaxor.extension.zalo.messages.NotificationHistory;
import app.zaxor.extension.zalo.messages.NotificationHistoryPage;
import app.zaxor.extension.zalo.messages.NotificationPrivacyShield;
import app.zaxor.extension.zalo.messages.NotificationRules;
import app.zaxor.extension.zalo.messages.NotificationRulesPage;
import app.zaxor.extension.zalo.messages.OfficialAccounts;
import app.zaxor.extension.zalo.navigation.ChatBubbleGlass;
import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.navigation.NavigationTabs;
import app.zaxor.extension.zalo.navigation.NavigationTabsPage;
import app.zaxor.extension.zalo.navigation.LiquidGlassDialog;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav;
import app.zaxor.extension.zalo.navigation.UnreadGlow;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.Browser;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.sound.CustomSounds;
import app.zaxor.extension.zalo.ui.ChatAvatarComet;
import app.zaxor.extension.zalo.ui.HighRefreshRate;
import app.zaxor.extension.zalo.ui.MessageShield;
import app.zaxor.extension.zalo.ui.RecentsPrivacy;
import app.zaxor.extension.zalo.ui.VietnameseLunarCalendar;
import app.zaxor.extension.zalo.ui.ZaloForm;
import app.zaxor.extension.zalo.ui.ZaloUi;
import app.zaxor.extension.zalo.update.UpdateChecker;
import app.zaxor.extension.zalo.vault.ZVaultSettings;

/** The Zaxor Settings entry row and the full-screen settings page it opens. */
public final class ZaxorSettingsPage {
    private ZaxorSettingsPage() { }


    static final long FEATURE_TYPING = 1L << 1;

    static final long FEATURE_READ_RECEIPTS = 1L << 2;

    static final long FEATURE_DELIVERY_RECEIPTS = 1L << 3;

    static final long FEATURE_MEDIA_BOX = 1L << 4;

    static final long FEATURE_BUSINESS_BOX = 1L << 10;

    static final long FEATURE_OA_MESSAGES = 1L << 12;

    static final long FEATURE_MESSAGE_ADS = 1L << 13;

    static final long FEATURE_FEED_ADS = 1L << 11;


    static final long FEATURE_ONLINE_STATUS = 1L << 5;

    static final long FEATURE_CUSTOM_FONT = 1L << 6;

    static final long FEATURE_NAVIGATION_TABS = 1L << 7;

    static final long FEATURE_CUSTOM_SOUNDS = 1L << 9;

    static final long FEATURE_CALL_RECORDING = 1L << 14;


    static final long FEATURE_BUG_LOG = 1L << 16;

    static final long FEATURE_CALL_BACKGROUND = 1L << 17;

    static final long FEATURE_RICH_TEXT = 1L << 18;

    static final long FEATURE_MUTE_MENTION_ALL = 1L << 19;

    static final long FEATURE_APP_ICON = 1L << 20;

    static final long FEATURE_LIQUID_GLASS_NAV = 1L << 21;

    static final long FEATURE_VIDEO_ADS = 1L << 22;

    static final long FEATURE_ZVAULT = 1L << 23;

    static final long FEATURE_ACCENT_COLOR = 1L << 24;

    static final long FEATURE_MESSAGE_INPUT_LINES = 1L << 25;

    static final long FEATURE_STORY_VIEWS = 1L << 26;

    static final long FEATURE_HIGH_VIDEO_QUALITY = 1L << 27;

    static final long FEATURE_HIDE_CALL_ENDED_TOAST = 1L << 28;

    static final long FEATURE_FILTER_PROMO_NOTIFICATIONS = 1L << 29;

    static final long FEATURE_STRANGER_NOTIFICATIONS = 1L << 30;

    static final long FEATURE_ZSTYLE_BUSINESS = 1L << 31;

    static final long FEATURE_BACKUP_INTERVAL = 1L << 32;

    static final long FEATURE_AVATAR_COMET = 1L << 33;

    static final long FEATURE_SEARCH_CONTACTS_GRID = 1L << 34;

    static final long FEATURE_READ_ONLY_CHATS = 1L << 35;

    static final long FEATURE_INBOX_FILTER_CHIPS = 1L << 36;

    static final long FEATURE_HIDE_UPDATE_PROMPTS = 1L << 37;

    static final long FEATURE_CONFIRM_BEFORE_CALL = 1L << 38;

    static final long FEATURE_CLEAN_TRACKING_URLS = 1L << 39;

    static final long FEATURE_NOTIFICATION_HISTORY = 1L << 40;

    static final long FEATURE_MESSAGE_SHIELD = 1L << 41;

    static final long FEATURE_EXACT_TIMESTAMPS = 1L << 42;

    static final long FEATURE_KEEP_SCREEN_ON_IN_CHAT = 1L << 43;

    static final long FEATURE_CONFIRM_STICKER_SEND = 1L << 44;

    static final long FEATURE_FRIEND_SUGGESTIONS = 1L << 45;

    static final long FEATURE_STICKER_SUGGESTIONS = 1L << 46;

    static final long FEATURE_FEED_VIDEO_SECTION = 1L << 47;

    static final long FEATURE_ORIGINAL_PHOTOS = 1L << 48;

    static final long FEATURE_NOTIFICATION_COOLDOWN = 1L << 49;

    static final long FEATURE_AUTO_HIDE_KEYBOARD = 1L << 50;

    static final long FEATURE_HIDE_IN_RECENTS = 1L << 51;

    static final long FEATURE_PARTIAL_TEXT_COPY = 1L << 52;

    static final long FEATURE_DISABLE_VIDEO_AUTOPLAY = 1L << 53;

    static final long FEATURE_DISABLE_AUTOPLAY_STICKERS = 1L << 54;

    static final long FEATURE_HIDE_STORIES = 1L << 55;

    static final long FEATURE_HIDE_BIRTHDAY_HUB = 1L << 56;

    static final long FEATURE_HIDE_CHAT_TOOLTIPS = 1L << 57;

    static final long FEATURE_CHAT_MEDIA_CACHE_BREAKDOWN = 1L << 58;

    static final long FEATURE_HIGH_CONTRAST_TIMESTAMPS = 1L << 59;

    static final long FEATURE_MINICHAT_BOUNDS_GUARD = 1L << 60;

    // Second 64-bit feature bank (total 128 feature slots) — zero overflow risk for future waves.
    static final long FEATURE2_BLOCK_RATING_PROMPTS = 1L << 0;

    static final long FEATURE2_CLEAN_GLOBAL_SEARCH = 1L << 1;

    static final long FEATURE2_HIDE_ZCLOUD_PROMPTS = 1L << 2;

    static final long FEATURE2_DISABLE_CHAT_EFFECTS = 1L << 3;

    static final long FEATURE2_HIDE_TIMELINE_ZVIDEO_TAB = 1L << 4;

    static final long FEATURE2_HIDE_CHAT_LIST_CALL_BUTTON = 1L << 5;

    static final long FEATURE2_EXPAND_MULTI_SELECT_LIMIT = 1L << 6;

    static final long FEATURE2_BOOST_CALL_VOLUME = 1L << 7;

    static final long FEATURE2_CUSTOM_CHAT_TEXT_COLOR = 1L << 8;

    static final long FEATURE2_HIGH_QUALITY_VOICE = 1L << 9;

    static final long FEATURE2_DISABLE_BUILT_IN_DOH = 1L << 10;

    static final long FEATURE2_UNLOCK_CHAT_LABELS = 1L << 11;

    static final long FEATURE2_ENABLE_GROUP_NICKNAMES = 1L << 12;

    static final long FEATURE2_RESTORE_PROFILE_MUSIC = 1L << 13;

    static final long FEATURE2_CUSTOM_APP_FONT_SCALE = 1L << 14;

    static final long FEATURE2_BLOCK_BACKGROUND_TRACKERS = 1L << 15;

    static final long FEATURE2_DISABLE_AUTO_SHARE_PROFILE = 1L << 16;

    static final long FEATURE2_DISABLE_TIMELINE_PRECACHE_RELOAD = 1L << 17;

    static final long FEATURE2_ENHANCE_VIDEO_CALLS = 1L << 18;

    static final long FEATURE2_UNLOCK_MY_CLOUD_PINNING = 1L << 19;


    static final long FEATURE2_ENABLE_E2EE_EVERYWHERE = 1L << 21;

    static final long FEATURE2_SHARE_HIDDEN_STICKER_PACKS = 1L << 22;

    static final long FEATURE2_ONE_TAP_GHOST_MODE = 1L << 23;

    static final long FEATURE2_FORCE_HIGH_REFRESH_RATE = 1L << 24;

    static final long FEATURE2_NOTIFICATION_PRIVACY_SHIELD = 1L << 25;

    static final long FEATURE2_CUSTOM_CHAT_WALLPAPER = 1L << 26;

    static final long FEATURE2_BLOCK_ZALO_TRACKING_ENDPOINTS = 1L << 27;

    static final long FEATURE2_HOLD_STORIES_AT_END = 1L << 28;

    static final long FEATURE2_RESTORE_DEV_TOOLS_MENU = 1L << 29;

    static final long FEATURE2_HIDE_DISCOVERY_RED_DOTS = 1L << 30;

    static final long FEATURE2_QUICK_RENAME_IN_CHAT_HEADER = 1L << 31;

    static final long FEATURE2_MINIMAL_TOP_BAR = 1L << 32;

    static final long FEATURE2_BIOMETRIC_APP_LOCK = 1L << 33;

    static final long FEATURE2_NOTIFICATION_RULES = 1L << 34;

    static final long FEATURE2_CLEAN_CHAT_LIST = 1L << 35;

    static final long FEATURE2_INSTANT_DELETE_EFFECT = 1L << 36;

    static final long FEATURE2_CHAT_SCREEN_GLASS = 1L << 37;

    static final long FEATURE2_REACTION_CONTROLS = 1L << 38;

    static final long FEATURE2_RESTORE_GOOGLE_DRIVE_BACKUP = 1L << 39;

    static final long FEATURE2_CUSTOM_DISAPPEARING_TTL = 1L << 40;

    static final long FEATURE2_FAST_NOTIFICATIONS = 1L << 41;

    static final long FEATURE2_STRIP_PHOTO_EXIF = 1L << 42;

    static final long FEATURE2_INLINE_TRANSLATOR = 1L << 43;

    static final long FEATURE2_VOICE_NOTE_TOOLS = 1L << 44;

    static final long FEATURE2_MESSAGE_BOOKMARKS = 1L << 45;

    static final long FEATURE2_CONTACT_NOTES = 1L << 46;

    static final long FEATURE2_SAVE_STICKER_GIF = 1L << 47;

    static final long FEATURE2_SMART_AUTO_REPLY = 1L << 48;

    static final long FEATURE2_OFFLINE_CHAT_EXPORTER = 1L << 49;

    static final long FEATURE2_CONFIRM_SEND_GUARD = 1L << 50;

    static final long FEATURE2_PER_CONTACT_SOUNDS = 1L << 51;

    static final long FEATURE2_LOCAL_MESSAGE_REMINDERS = 1L << 52;

    static final long FEATURE2_MEDIA_INFO = 1L << 53;

    static final long FEATURE2_CHAT_FOCUS_READER = 1L << 54;

    static final long FEATURE2_WALL_COMMENT_GOOGLE_PHOTOS = 1L << 55;

    static final long FEATURE2_CONFIRM_UNFRIEND_LEAVE = 1L << 56;

    static final long FEATURE2_CUSTOM_LOCATION_PICKER = 1L << 57;

    static final long FEATURE2_AUTO_SAVE_CHAT_DRAFTS = 1L << 58;

    static final long FEATURE2_CLEAN_TEXT_QUICK_COPY = 1L << 59;

    static final long FEATURE2_QUICK_JUMP_PINNED = 1L << 60;

    static final long FEATURE2_COMPACT_STICKER_BAR = 1L << 61;

    static final long FEATURE2_CALL_NETWORK_HUD = 1L << 62;

    // Third 64-bit feature bank (total 192 feature slots) — zero overflow risk for future waves.
    static final long FEATURE3_PHISHING_LINK_GUARD = 1L << 0;

    static final long FEATURE3_CHAT_ENTITY_EXTRACTOR = 1L << 1;

    static final long FEATURE3_IMAGE_OCR = 1L << 2;

    static final long FEATURE3_OLED_NIGHT_DIMMER = 1L << 3;

    static final long FEATURE3_RECALLED_MESSAGE_VAULT = 1L << 4;

    static final long FEATURE3_CHAT_HEADS = 1L << 5;

    static final long FEATURE3_GOOGLE_MAPS_MICROG = 1L << 6;

    static final long FEATURE3_CHAT_PEEK_PREVIEW = 1L << 7;

    static final long FEATURE3_PROTECTED_CHAT_FREEDOM = 1L << 8;

    static final long FEATURE3_SHARE_SHEET_PINNED = 1L << 9;

    static final long FEATURE3_DUAL_PANE_FOLDABLE = 1L << 10;

    static final long FEATURE3_COMPACT_INBOX_LAYOUT = 1L << 11;

    static final long FEATURE3_HIDE_QUICK_MEDIA_BUTTONS = 1L << 12;

    static final long FEATURE3_HIDDEN_ZALO_FEATURES = 1L << 13;

    static final long FEATURE3_IMPROVE_CAMERA_QUALITY = 1L << 14;

    static final long FEATURE3_CHAT_FILE_KEEPER = 1L << 15;

    static final long FEATURE3_DELETE_ALL_CHAT_MEDIA = 1L << 16;

    static final long FEATURE3_SCHEDULED_MESSAGES = 1L << 17;

    static final long FEATURE3_CALL_AUTOMATION = 1L << 18;

    static final long FEATURE3_VOICE_NOTE_DSP = 1L << 19;

    static final long FEATURE3_MEDIA_AUTO_PURGE = 1L << 20;

    static final long FEATURE3_HIDDEN_CHAT_SHIELD = 1L << 21;

    static final long FEATURE3_GROUP_NOTIFS_BY_CONVERSATION = 1L << 26;

    static final long FEATURE3_INBOX_TYPING_INDICATOR = 1L << 27;

    static final long FEATURE3_CALL_AUDIO_ROUTE_GUARD = 1L << 28;

    static final long FEATURE3_SMARTWATCH_CALL_NOTICE = 1L << 29;
    static final long FEATURE3_COMPOSER_ICON_ARRANGER = 1L << 30;
    static final long FEATURE3_VISIBLE_PROFILE_IMAGE_EXPORT = 1L << 22;
    static final long FEATURE3_WATCH_AUDIO = 1L << 23;
    static final long FEATURE3_CONVERSATION_STYLE = 1L << 24;
    static final long FEATURE3_CUSTOM_SYSTEM_MESSAGE_PILL = 1L << 25;

    static final long FEATURE3_INSTALL_APK_FROM_CHAT = 1L << 31;

    static final long FEATURE3_OPEN_DOCUMENTS_IN_APP = 1L << 32;

    static final long FEATURE3_SEND_LONG_TEXT_AS_FILE = 1L << 33;

    static final long FEATURE3_HIGHLIGHT_CHATS = 1L << 34;

    static final long FEATURE3_FAKE_GROUP_ROLE = 1L << 35;

    private static final String PREF_MASK_1 = "_x0r_cached_mask_1";
    private static final String PREF_MASK_2 = "_x0r_cached_mask_2";
    private static final String PREF_MASK_3 = "_x0r_cached_mask_3";
    private static final String PREF_MASK_BUILD_TIME = "_x0r_cached_mask_build_time";

    static void attach(View root, View anchor, long feature) {
        attach(root, anchor, feature, 0L, 0L);
    }

    static void attach2(View root, View anchor, long feature2) {
        attach(root, anchor, 0L, feature2, 0L);
    }

    static void attach3(View root, View anchor, long feature3) {
        attach(root, anchor, 0L, 0L, feature3);
    }

    private static volatile long cachedApkUpdateTime = -1L;
    private static volatile boolean masksPersisted;

    private static long currentApkUpdateTime(Context context) {
        if (context == null) return 0L;
        long cached = cachedApkUpdateTime;
        if (cached >= 0L) return cached;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long t = info != null ? info.lastUpdateTime : 0L;
            cachedApkUpdateTime = t;
            return t;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static void persistAppliedMasks(Context context, long f1, long f2, long f3) {
        if (context == null || (f1 == 0L && f2 == 0L && f3 == 0L)) return;
        long next1 = lastFeatures | f1;
        long next2 = lastFeatures2 | f2;
        long next3 = lastFeatures3 | f3;
        if (masksPersisted && next1 == lastFeatures && next2 == lastFeatures2 && next3 == lastFeatures3) {
            return;
        }
        lastFeatures = next1;
        lastFeatures2 = next2;
        lastFeatures3 = next3;
        try {
            long buildTime = currentApkUpdateTime(context);
            SharedPreferences sp = ZaxorPrefs.of(context);
            if (sp.getLong(PREF_MASK_BUILD_TIME, -1L) == buildTime
                    && sp.getLong(PREF_MASK_1, 0L) == lastFeatures
                    && sp.getLong(PREF_MASK_2, 0L) == lastFeatures2
                    && sp.getLong(PREF_MASK_3, 0L) == lastFeatures3) {
                masksPersisted = true;
                return;
            }
            sp.edit()
                .putLong(PREF_MASK_BUILD_TIME, buildTime)
                .putLong(PREF_MASK_1, lastFeatures)
                .putLong(PREF_MASK_2, lastFeatures2)
                .putLong(PREF_MASK_3, lastFeatures3)
                .apply();
            masksPersisted = true;
        } catch (Throwable ignored) { }
    }

    /**
     * Opens the X0R Settings Hub directly from quick-access UI shortcuts (e.g. Liquid Glass
     * Header Avatar monogram or Dock "X0R" jump pill), strictly gated by the real applied
     * feature bitmasks recorded for the current APK build.
     */
    public static void openQuickHub(Context context) {
        if (context == null) return;
        android.app.Activity act = ZaloEnv.activityOf(context);
        Context hostCtx = act != null ? act : context;
        long f1 = lastFeatures;
        long f2 = lastFeatures2;
        long f3 = lastFeatures3;
        if (f1 == 0L && f2 == 0L && f3 == 0L) {
            try {
                SharedPreferences sp = ZaxorPrefs.of(hostCtx);
                long buildTime = currentApkUpdateTime(hostCtx);
                if (buildTime != 0L && sp.getLong(PREF_MASK_BUILD_TIME, -1L) == buildTime) {
                    f1 = sp.getLong(PREF_MASK_1, 0L);
                    f2 = sp.getLong(PREF_MASK_2, 0L);
                    f3 = sp.getLong(PREF_MASK_3, 0L);
                }
            } catch (Throwable ignored) { }
        }
        if (f1 == 0L && f2 == 0L && f3 == 0L) {
            boolean vi = ZaloEnv.isVietnamese(Patch.CORE, hostCtx);
            Toast.makeText(hostCtx,
                vi ? "Mở Cài đặt Zalo 1 lần để nạp danh sách tính năng Aurora"
                   : "Open Zalo Settings once to initialize the Aurora feature hub",
                Toast.LENGTH_SHORT).show();
            return;
        }
        boolean darkMode = ZaloUi.isDarkMode(hostCtx);
        show(hostCtx, darkMode, new EntryState(f1, f2, f3, null));
    }

    private static void attach(View root, View anchor, long feature, long feature2, long feature3) {
        if (root == null || anchor == null || !(anchor.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) anchor.getParent();
        for (int index = 0; index < parent.getChildCount(); index++) {
            Object tag = parent.getChildAt(index).getTag();
            if (tag instanceof EntryState) {
                EntryState existing = (EntryState) tag;
                existing.features |= feature;
                existing.features2 |= feature2;
                existing.features3 |= feature3;
                persistAppliedMasks(anchor.getContext(), existing.features, existing.features2, existing.features3);
                return;
            }
        }
        Context context = anchor.getContext();
        persistAppliedMasks(context, feature, feature2, feature3);
        boolean darkMode = ZaloUi.isDarkMode(context, anchor);
        int titleId = context.getResources().getIdentifier("list_title", "id", context.getPackageName());
        View title = titleId == 0 ? null : anchor.findViewById(titleId);
        TextView nativeTitle = title instanceof TextView ? (TextView) title : null;
        View entry = ZaloUi.row(context, SettingsLabel.current(context), ZaloUi.gearIcon(context), true, darkMode, nativeTitle, 49);
        Drawable background = anchor.getBackground();
        if (background != null && background.getConstantState() != null) {
            entry.setBackground(background.getConstantState().newDrawable(context.getResources()).mutate());
        }
        EntryState state = new EntryState(feature, feature2, feature3, ZaloUi.rowTitle(entry));
        entry.setTag(state);
        entry.setOnClickListener(view -> {
            ZaloUi.invalidatePaletteCache();
            show(view.getContext(), ZaloUi.isDarkMode(view.getContext(), view), state);
        });
        parent.addView(entry, parent.indexOfChild(anchor) + 1);
        int dividerId = context.getResources().getIdentifier("list_divider", "id", context.getPackageName());
        View divider = dividerId == 0 ? null : anchor.findViewById(dividerId);
        if (divider != null) divider.post(() -> divider.setVisibility(View.VISIBLE));
    }

    private static final class EntryState {
        private long features;
        private long features2;
        private long features3;
        /** Title of the entry row in Zalo's settings screen, renamed live from the page. */
        private final TextView title;

        private EntryState(long features, long features2, long features3, TextView title) {
            this.features = features;
            this.features2 = features2;
            this.features3 = features3;
            this.title = title;
        }
    }

    private static volatile long lastFeatures;
    private static volatile long lastFeatures2;
    private static volatile long lastFeatures3;
    private static volatile int lastActiveSwitchCount = -1;
    private static final java.util.concurrent.ExecutorService SETTINGS_BG =
        java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "zaxor-settings-io");
            t.setDaemon(true);
            return t;
        });

    private static void show(Context context, boolean darkMode, EntryState state) {
        show(context, darkMode, state, null, null, null, null);
    }

    private static void show(Context context, boolean rawDarkMode, EntryState state,
            Map<String, Object> carriedSnapshot, boolean[] carriedNavTabs,
            boolean[] carriedLiquidGlass, boolean[] carriedRestartPrompted) {
        // Issue #244: Keep Control Center, Command Studios, sub-pages, and dialogs strictly
        // synchronized with the active Aurora Hub palette (dark/light) so no tile or dialog
        // renders black-on-white when the Hub is Dark (or vice versa).
        final boolean darkMode = ZaloUi.auroraPalette(context, rawDarkMode).dark;
        if (AuroraConfig.hasLanguageModeStored(context)) {
            String globalLang = AuroraConfig.getLanguageMode(context);
            String desired = app.zaxor.aurora.AuroraI18n.LANG_AUTO.equals(globalLang) ? "" : globalLang;
            if (!desired.equals(ZaxorPrefs.languageOverride(context))) {
                ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.LANGUAGE_OVERRIDE, desired).apply();
            }
        } else {
            String legacyLang = ZaxorPrefs.languageOverride(context);
            if (!legacyLang.isEmpty()) {
                AuroraConfig.setLanguageMode(context, legacyLang);
            }
        }
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CORE, context);
        long features = state.features;
        long features2 = state.features2;
        long features3 = state.features3;
        lastFeatures = features;
        lastFeatures2 = features2;
        lastFeatures3 = features3;
        persistAppliedMasks(context, features, features2, features3);
        boolean hasChatFeatures = (features & (FEATURE_ONLINE_STATUS |
            FEATURE_TYPING | FEATURE_READ_RECEIPTS | FEATURE_DELIVERY_RECEIPTS |
            FEATURE_RICH_TEXT |
            FEATURE_MESSAGE_INPUT_LINES | FEATURE_HIGH_VIDEO_QUALITY | FEATURE_READ_ONLY_CHATS |
            FEATURE_CLEAN_TRACKING_URLS | FEATURE_MESSAGE_SHIELD | FEATURE_EXACT_TIMESTAMPS |
            FEATURE_KEEP_SCREEN_ON_IN_CHAT | FEATURE_CONFIRM_STICKER_SEND |
            FEATURE_STICKER_SUGGESTIONS | FEATURE_ORIGINAL_PHOTOS |
            FEATURE_AUTO_HIDE_KEYBOARD | FEATURE_HIDE_IN_RECENTS | FEATURE_PARTIAL_TEXT_COPY |
            FEATURE_DISABLE_AUTOPLAY_STICKERS | FEATURE_HIDE_CHAT_TOOLTIPS
            | FEATURE_CHAT_MEDIA_CACHE_BREAKDOWN | FEATURE_HIGH_CONTRAST_TIMESTAMPS
            | FEATURE_MINICHAT_BOUNDS_GUARD)) != 0
            || (features2 & (FEATURE2_DISABLE_CHAT_EFFECTS | FEATURE2_EXPAND_MULTI_SELECT_LIMIT
                | FEATURE2_HIGH_QUALITY_VOICE | FEATURE2_ENABLE_GROUP_NICKNAMES
                | FEATURE2_ENABLE_E2EE_EVERYWHERE
                | FEATURE2_SHARE_HIDDEN_STICKER_PACKS | FEATURE2_ONE_TAP_GHOST_MODE
                | FEATURE2_QUICK_RENAME_IN_CHAT_HEADER | FEATURE2_BIOMETRIC_APP_LOCK
                | FEATURE2_INSTANT_DELETE_EFFECT | FEATURE2_REACTION_CONTROLS
                | FEATURE2_CUSTOM_DISAPPEARING_TTL | FEATURE2_STRIP_PHOTO_EXIF
                | FEATURE2_INLINE_TRANSLATOR | FEATURE2_VOICE_NOTE_TOOLS
                | FEATURE2_MESSAGE_BOOKMARKS | FEATURE2_CONTACT_NOTES
                | FEATURE2_SAVE_STICKER_GIF | FEATURE2_OFFLINE_CHAT_EXPORTER
                | FEATURE2_CONFIRM_SEND_GUARD | FEATURE2_LOCAL_MESSAGE_REMINDERS
                | FEATURE2_MEDIA_INFO | FEATURE2_CHAT_FOCUS_READER
                | FEATURE2_WALL_COMMENT_GOOGLE_PHOTOS | FEATURE2_CONFIRM_UNFRIEND_LEAVE
                | FEATURE2_AUTO_SAVE_CHAT_DRAFTS
                | FEATURE2_CUSTOM_LOCATION_PICKER
                | FEATURE2_CLEAN_TEXT_QUICK_COPY | FEATURE2_QUICK_JUMP_PINNED
                | FEATURE2_COMPACT_STICKER_BAR | FEATURE2_CALL_NETWORK_HUD)) != 0
            || (features3 & (FEATURE3_PHISHING_LINK_GUARD | FEATURE3_CHAT_ENTITY_EXTRACTOR
                | FEATURE3_IMAGE_OCR | FEATURE3_RECALLED_MESSAGE_VAULT
                | FEATURE3_CHAT_HEADS | FEATURE3_CHAT_PEEK_PREVIEW
                | FEATURE3_PROTECTED_CHAT_FREEDOM | FEATURE3_SHARE_SHEET_PINNED
                | FEATURE3_HIDE_QUICK_MEDIA_BUTTONS | FEATURE3_IMPROVE_CAMERA_QUALITY
                | FEATURE3_CHAT_FILE_KEEPER | FEATURE3_DELETE_ALL_CHAT_MEDIA
                | FEATURE3_SCHEDULED_MESSAGES | FEATURE3_CALL_AUTOMATION
                | FEATURE3_VOICE_NOTE_DSP | FEATURE3_MEDIA_AUTO_PURGE
                | FEATURE3_HIDDEN_CHAT_SHIELD
                | FEATURE3_GROUP_NOTIFS_BY_CONVERSATION | FEATURE3_INBOX_TYPING_INDICATOR
                | FEATURE3_CALL_AUDIO_ROUTE_GUARD | FEATURE3_SMARTWATCH_CALL_NOTICE
                | FEATURE3_COMPOSER_ICON_ARRANGER | FEATURE3_CUSTOM_SYSTEM_MESSAGE_PILL
                | FEATURE3_INSTALL_APK_FROM_CHAT | FEATURE3_OPEN_DOCUMENTS_IN_APP
                | FEATURE3_SEND_LONG_TEXT_AS_FILE | FEATURE3_HIGHLIGHT_CHATS
                | FEATURE3_FAKE_GROUP_ROLE)) != 0;
        String typingLabel = vietnamese ? "Ẩn trạng thái đang nhập" : "Hide typing status";
        String readLabel = vietnamese ? "Ẩn trạng thái đã xem" : "Hide read receipts";
        String markAsReadLabel = vietnamese ? "Hiện nút Đánh dấu đã xem" : "Show Mark as read button";
        String deliveryLabel = vietnamese ? "Ẩn trạng thái đã nhận" : "Hide delivery receipts";
        String mediaBoxLabel = vietnamese ? "Ẩn hộp Phương tiện" : "Hide Media Box";
        String businessBoxLabel = vietnamese ? "Ẩn hộp Kinh doanh" : "Hide Business Box";
        String oaMessagesLabel = vietnamese ? "Ẩn tài khoản OA" : "Hide OA accounts";
        String oaMuteLabel = vietnamese ? "Tắt thông báo tài khoản OA" : "Mute OA accounts";
        String feedAdsLabel = vietnamese ? "Ẩn quảng cáo Bảng tin" : "Hide feed ads";
        String videoAdsLabel = vietnamese ? "Ẩn quảng cáo Zalo Video" : "Hide Zalo Video ads";
        String onlineLabel = vietnamese ? "Ẩn trạng thái hoạt động" : "Hide activity status";
        String messageAdsLabel = vietnamese ? "Ẩn quảng cáo trong Tin nhắn" : "Hide ads in Messages";
        SharedPreferences prefs = ZaxorPrefs.of(context);
        if ((features & FEATURE_CUSTOM_FONT) != 0) CustomFont.trackForRestart(context);
        if ((features & FEATURE_ACCENT_COLOR) != 0) AccentColor.trackForRestart(context);
        if ((features2 & FEATURE2_DISABLE_CHAT_EFFECTS) != 0) {
            RestartPrompt.track(ZaxorPrefs.DISABLE_CHAT_EFFECTS, prefs.getBoolean(ZaxorPrefs.DISABLE_CHAT_EFFECTS, false));
        }
        if ((features2 & FEATURE2_EXPAND_MULTI_SELECT_LIMIT) != 0) {
            RestartPrompt.track(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, prefs.getBoolean(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, false));
        }
        if ((features2 & FEATURE2_HIDE_TIMELINE_ZVIDEO_TAB) != 0) {
            RestartPrompt.track(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, prefs.getBoolean(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, false));
        }
        if ((features2 & FEATURE2_DISABLE_BUILT_IN_DOH) != 0) {
            RestartPrompt.track(ZaxorPrefs.DISABLE_BUILT_IN_DOH, prefs.getBoolean(ZaxorPrefs.DISABLE_BUILT_IN_DOH, false));
        }
        if ((features2 & FEATURE2_UNLOCK_CHAT_LABELS) != 0) {
            RestartPrompt.track(ZaxorPrefs.UNLOCK_CHAT_LABELS, prefs.getBoolean(ZaxorPrefs.UNLOCK_CHAT_LABELS, false));
        }
        if ((features2 & FEATURE2_CUSTOM_APP_FONT_SCALE) != 0) {
            int fontScale = ZaxorExtras.normalizeAppFontScalePercent(ZaxorPrefs.integer(context, ZaxorPrefs.APP_FONT_SCALE_PERCENT, 0));
            RestartPrompt.track(ZaxorPrefs.APP_FONT_SCALE_PERCENT, fontScale);
        }
        if ((features2 & FEATURE2_BLOCK_BACKGROUND_TRACKERS) != 0) {
            RestartPrompt.track(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, prefs.getBoolean(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, false));
        }
        if ((features2 & FEATURE2_DISABLE_TIMELINE_PRECACHE_RELOAD) != 0) {
            RestartPrompt.track(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, prefs.getBoolean(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, false));
        }
        if ((features2 & FEATURE2_ENHANCE_VIDEO_CALLS) != 0) {
            RestartPrompt.track(ZaxorPrefs.ENHANCE_VIDEO_CALLS, prefs.getBoolean(ZaxorPrefs.ENHANCE_VIDEO_CALLS, false));
        }
        if ((features2 & FEATURE2_BLOCK_ZALO_TRACKING_ENDPOINTS) != 0) {
            RestartPrompt.track(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, prefs.getBoolean(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, false));
        }
        if ((features2 & FEATURE2_HIDE_DISCOVERY_RED_DOTS) != 0) {
            RestartPrompt.track(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, prefs.getBoolean(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, false));
        }
        if ((features2 & FEATURE2_MINIMAL_TOP_BAR) != 0) {
            RestartPrompt.track(ZaxorPrefs.HIDE_TOP_BAR_QR, prefs.getBoolean(ZaxorPrefs.HIDE_TOP_BAR_QR, false));
            RestartPrompt.track(ZaxorPrefs.HIDE_TOP_BAR_PLUS, prefs.getBoolean(ZaxorPrefs.HIDE_TOP_BAR_PLUS, false));
        }
        if ((features3 & FEATURE3_CHAT_HEADS) != 0) {
            RestartPrompt.track(ZaxorPrefs.USE_LEGACY_MINI_CHAT,
                ZaxorPrefs.rawBool(context, ZaxorPrefs.USE_LEGACY_MINI_CHAT,
                    app.zaxor.extension.zalo.chat.ChatHeadAction.DEFAULT_USE_LEGACY_MINI_CHAT));
        }
        if ((features3 & FEATURE3_GOOGLE_MAPS_MICROG) != 0) {
            RestartPrompt.track(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG,
                prefs.getBoolean(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG, true));
        }
        if ((features3 & FEATURE3_HIDDEN_ZALO_FEATURES) != 0) {
            RestartPrompt.track(ZaxorPrefs.HIDDEN_NETWORK_CAMERA,
                prefs.getBoolean(ZaxorPrefs.HIDDEN_NETWORK_CAMERA, false));
            RestartPrompt.track(ZaxorPrefs.HIDDEN_NEXTGEN_CODECS,
                prefs.getBoolean(ZaxorPrefs.HIDDEN_NEXTGEN_CODECS, false));
        }
        Map<String, Object> restartSnapshot = carriedSnapshot != null ? carriedSnapshot : RestartPrompt.snapshot();
        Dialog page = ZaloUi.page(context, SettingsLabel.current(context), darkMode);
        boolean[] navigationTabsChanged = carriedNavTabs != null ? carriedNavTabs : new boolean[] { false };
        boolean[] liquidGlassChanged = carriedLiquidGlass != null ? carriedLiquidGlass : new boolean[] { false };
        boolean[] restartPrompted = carriedRestartPrompted != null ? carriedRestartPrompted : new boolean[] { false };
        boolean[] reopeningForTheme = { false };
        page.setOnDismissListener(dialog -> {
            if (reopeningForTheme[0]) return;
            Runnable rebuildTabs = () -> {
                // One rebuild covers both: the tabs path rebuilds the tab list and relaunches the screen.
                if (navigationTabsChanged[0]) NavigationTabs.applyAfterChange(context);
                else if (liquidGlassChanged[0]) LiquidGlassNav.recreateAfterChange(context);
            };
            if (!restartPrompted[0] && RestartPrompt.changedSince(restartSnapshot)) RestartPrompt.ask(context, darkMode, rebuildTabs);
            else rebuildTabs.run();
        });
        final List<View> hubCards = new ArrayList<>();
        final android.app.Activity hubActivity = ZaloEnv.activityOf(context);
        LinearLayout realList = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        realList.setLayoutTransition(null);
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(realList,
            app.zaxor.aurora.AuroraI18n.resolveForAurora(context, vietnamese));
        if (RestartPrompt.anyPending()) {
            View restartBanner = ZaloUi.banner(context,
                vietnamese ? "Một số thay đổi cần khởi động lại Zalo để áp dụng." : "Some changes need a Zalo restart to apply.",
                vietnamese ? "Khởi động lại" : "Restart", darkMode, () -> RestartPrompt.restart(context));
            if (hubActivity != null) hubCards.add(restartBanner);
            else realList.addView(restartBanner);
        }
        LinearLayout auroraHeroSlot = new LinearLayout(context);
        auroraHeroSlot.setOrientation(LinearLayout.VERTICAL);
        realList.addView(auroraHeroSlot, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Runnable[] reopenRef = new Runnable[1];
        try {
            int appliedCount = Long.bitCount(features) + Long.bitCount(features2) + Long.bitCount(features3);
            android.app.Activity hostAct = ZaloEnv.activityOf(context);
            if (hostAct != null) {
                AuroraConfig auroraCfg = AuroraConfig.load(context);
                AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(context);
                AuroraTokens.AuroraPalette pal = ZaloUi.auroraPalette(context, darkMode);
                final int baseAppliedCount = appliedCount;
                final long finalF1 = features;
                final long finalF2 = features2;
                final long finalF3 = features3;
                final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
                app.zaxor.aurora.AuroraSafeMode.registerAppHandler(brand.appName,
                    (ctx, safe) -> ZaxorPrefs.setMasterPaused(ctx, safe));
                app.zaxor.aurora.AuroraProfileBackup.registerAppAdapter(brand.appName,
                    app.zaxor.aurora.AuroraProfileBackup.sharedPrefsAdapter("zaxor_settings"));
                app.zaxor.aurora.AuroraPresetProfiles.registerAppHandler(brand.appName, (ctx, presetId) -> {
                    if (ctx == null) return 0;
                    android.content.SharedPreferences.Editor ed = ZaxorPrefs.of(ctx).edit();
                    int changed = 0;
                    if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_STEALTH.equals(presetId)) {
                        if ((finalF2 & FEATURE2_ONE_TAP_GHOST_MODE) != 0) {
                            GhostMode.setEnabled(ctx, true);
                            changed++;
                        }
                        if ((finalF2 & FEATURE2_STRIP_PHOTO_EXIF) != 0) {
                            ed.putBoolean(ZaxorPrefs.STRIP_PHOTO_EXIF, true);
                            ed.putBoolean(ZaxorPrefs.EXIF_KEEP_CAPTURE_TIME, false);
                            changed++;
                        }
                        if ((finalF1 & FEATURE_HIDE_IN_RECENTS) != 0) {
                            ed.putBoolean(ZaxorPrefs.HIDE_IN_RECENTS, true);
                            changed++;
                        }
                        if ((finalF3 & FEATURE3_PHISHING_LINK_GUARD) != 0) {
                            ed.putBoolean(ZaxorPrefs.PHISHING_LINK_GUARD, true);
                            changed++;
                        }
                    } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_OLED_SMOOTH.equals(presetId)) {
                        if ((finalF2 & FEATURE2_FORCE_HIGH_REFRESH_RATE) != 0) {
                            ed.putInt(ZaxorPrefs.HIGH_REFRESH_RATE_MODE, 1);
                            changed++;
                        }
                        if ((finalF3 & FEATURE3_OLED_NIGHT_DIMMER) != 0) {
                            ed.putBoolean(ZaxorPrefs.OLED_DIMMER_ENABLED, true);
                            changed++;
                        }
                    } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_WORK_FOCUS.equals(presetId)) {
                        if ((finalF1 & FEATURE_CONFIRM_BEFORE_CALL) != 0) {
                            ed.putBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, true);
                            changed++;
                        }
                        if ((finalF1 & FEATURE_CONFIRM_STICKER_SEND) != 0) {
                            ed.putBoolean(ZaxorPrefs.CONFIRM_STICKER_SEND, true);
                            changed++;
                        }
                        if ((finalF1 & FEATURE_MESSAGE_ADS) != 0) {
                            ed.putBoolean(ZaxorPrefs.HIDE_MESSAGE_ADS, true);
                            changed++;
                        }
                        if ((finalF1 & FEATURE_MUTE_MENTION_ALL) != 0) {
                            ed.putBoolean(ZaxorPrefs.MUTE_ALL_IN_MUTED_GROUPS, true);
                            changed++;
                        }
                    } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_BATTERY_SAVER.equals(presetId)) {
                        if ((finalF2 & FEATURE2_FORCE_HIGH_REFRESH_RATE) != 0) {
                            ed.putInt(ZaxorPrefs.HIGH_REFRESH_RATE_MODE, 60);
                            changed++;
                        }
                        if ((finalF1 & FEATURE_DISABLE_VIDEO_AUTOPLAY) != 0) {
                            ed.putBoolean(ZaxorPrefs.DISABLE_VIDEO_AUTOPLAY, true);
                            changed++;
                        }
                        if ((finalF1 & FEATURE_DISABLE_AUTOPLAY_STICKERS) != 0) {
                            ed.putBoolean(ZaxorPrefs.DISABLE_AUTOPLAY_STICKERS, true);
                            changed++;
                        }
                    }
                    ed.apply();
                    return changed;
                });
                app.zaxor.aurora.AuroraSupportCenterDialog.registerDiagnosticsProvider(
                    brand.appName,
                    new app.zaxor.aurora.AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                        @Override
                        public String getNonSensitiveFlagsSummary() {
                            String bugLogMode = !ZaxorLog.isAvailable() ? "unpatched"
                                : (ZaxorLog.isOff() ? "off" : (ZaxorLog.isDetailed() ? "detailed" : "standard"));
                            int liveActive = lastActiveSwitchCount < 0 ? 0 : lastActiveSwitchCount;
                            int liveApplied = Math.max(baseAppliedCount, liveActive);
                            return "paused=" + ZaxorPrefs.isMasterPaused(appCtx)
                                + ", active=" + liveActive + "/" + liveApplied
                                + ", masks=0x" + Long.toHexString(finalF1)
                                + "/0x" + Long.toHexString(finalF2)
                                + "/0x" + Long.toHexString(finalF3)
                                + ", bugLog=" + bugLogMode;
                        }

                        @Override
                        public String getLastErrorExcerpt() {
                            return ZaxorLog.recentRedactedExcerpt(3000);
                        }

                        @Override
                        public boolean isLoggingDisabled() {
                            return ZaxorLog.isAvailable() && ZaxorLog.isOff();
                        }

                        @Override
                        public boolean enableLoggingNow(android.app.Activity activity) {
                            if (!ZaxorLog.isAvailable()) return false;
                            ZaxorLog.setOff(activity != null ? activity : appCtx, false);
                            return !ZaxorLog.isOff();
                        }
                    });
                Runnable reopenHub = () -> {
                    ZaloUi.invalidatePaletteCache();
                    reopeningForTheme[0] = true;
                    page.dismiss();
                    show(context, darkMode, state, restartSnapshot, navigationTabsChanged, liquidGlassChanged, restartPrompted);
                };
                reopenRef[0] = reopenHub;
                View studiosDeck = ZaloCommandStudiosDeck.build(
                    hostAct, pal, darkMode, vietnamese, finalF1, finalF2, finalF3, reopenHub);
                hubCards.add(studiosDeck);
            } else {
                addAboutRow(realList, context, darkMode, vietnamese);
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.CORE, "ZaxorSettingsPage", "aurora hero attach failed", failure);
        }

        // Show the full-screen canvas immediately with Hero + Studios already rendered (< 16ms),
        // then progressively inflate the 150+ settings rows across 3 short non-blocking frames.
        page.show();
        Window pageWindow = page.getWindow();
        if (pageWindow != null) {
            pageWindow.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        boolean[] ghostSyncing = { false };
        CompoundButton[] ghostSwitchRef = { null };
        CompoundButton[] stealthSwitches = new CompoundButton[6];
        View[] ghostMarkAsReadRef = { null };
        Runnable syncGhostChildUi = () -> {
            ghostSyncing[0] = true;
            try {
                for (int i = 0; i < stealthSwitches.length; i++) {
                    if (stealthSwitches[i] != null) {
                        boolean val = ZaxorPrefs.rawBool(context, GhostMode.STEALTH_KEYS[i], GhostMode.STEALTH_DEFAULTS[i]);
                        if (stealthSwitches[i].isChecked() != val) stealthSwitches[i].setChecked(val);
                    }
                }
                if (ghostMarkAsReadRef[0] != null) {
                    boolean readHidden = ZaxorPrefs.rawBool(context, ZaxorPrefs.HIDE_READ_RECEIPTS, false);
                    ZaloUi.setChildRowVisible(realList, ghostMarkAsReadRef[0], readHidden, true);
                }
            } finally {
                ghostSyncing[0] = false;
            }
        };
        Runnable notifyGhostChildToggled = () -> {
            if (ghostSyncing[0]) return;
            GhostMode.onChildStealthChanged(context, false);
            if (ghostSwitchRef[0] != null && ghostSwitchRef[0].isChecked()) {
                ghostSyncing[0] = true;
                try {
                    ghostSwitchRef[0].setChecked(false);
                } finally {
                    ghostSyncing[0] = false;
                }
            }
        };

        // Build all 150+ settings rows into a DETACHED staging container across 3 frames,
        // pre-attach Favorite stars while detached (zero layout thrash), then drain 12 views/frame.
        final LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        final Runnable[] searchRefreshHook = new Runnable[1];

        // Chunk 1: General + Chat sections (detached)
        realList.post(() -> {
            if (!page.isShowing()) return;
        // Always present with the page, not gated by a feature bit.
        try {
            addGeneralRows(list, page, state, restartPrompted, reopeningForTheme,
                restartSnapshot, navigationTabsChanged, liquidGlassChanged, context, darkMode, vietnamese);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.CORE, "ZaxorSettingsPage", "general section failed", failure);
        }
        if (hasChatFeatures) ZaloUi.addGroup(list, context, vietnamese ? "Trò chuyện" : "Chat", darkMode);
        if ((features2 & FEATURE2_ONE_TAP_GHOST_MODE) != 0) {
            String ghostLabel = vietnamese ? "Chế độ Ẩn danh 1 chạm (Ghost Mode)" : "One-tap Ghost Mode";
            String ghostNote = vietnamese
                ? "Bật nhanh cả 6 lớp ẩn danh (đã xem, đã nhận, đang gõ, ghi âm, xem Story, hoạt động) và tự khôi phục khi tắt"
                : "Toggles all 6 stealth protections at once (read, delivery, typing, voice, stories, online) and restores prior state on off";
            View ghostRow = ZaloUi.toggleRow(list, context, ghostLabel, "shield",
                GhostMode.isActive(context), darkMode, (button, checked) -> {
                    if (ghostSyncing[0]) return;
                    if (!GhostMode.setEnabled(context, checked)) {
                        ghostSyncing[0] = true;
                        try {
                            button.setChecked(!checked);
                        } finally {
                            ghostSyncing[0] = false;
                        }
                        Toast.makeText(context, vietnamese ? "Không thể đồng bộ trạng thái ẩn danh" :
                            "Unable to synchronize stealth status", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    syncGhostChildUi.run();
                });
            ghostSwitchRef[0] = findSwitch(ghostRow);
            ZaloUi.setRowNote(ZaloUi.rowTitle(ghostRow), ghostLabel, ghostNote, darkMode);
            SettingsSearch.tagKeywords(ghostRow, "ghost stealth privacy incognito an danh 1 cham tat ca rieng tu");
        }
        if (app.zaxor.extension.zalo.buglog.ZaxorLog.isAvailable()) {
            LinearLayout friendGroup = ZaloUi.linkedRows(list, context, darkMode);
            String friendLabel = vietnamese ? "Thông báo xóa kết bạn" : "Unfriend alerts";
            View friendRow = ZaloUi.toggleRow(friendGroup, context, friendLabel, "info",
                app.zaxor.extension.zalo.privacy.UnfriendDetector.isEnabled(context), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.UNFRIEND_ALERT, checked).apply();
                    Context appContext = context.getApplicationContext();
                    if (checked) SETTINGS_BG.execute(() -> app.zaxor.extension.zalo.privacy.UnfriendDetector.check(appContext));
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(friendRow), friendLabel, vietnamese
                ? "So danh sách bạn bè trên máy khi mở hoặc rời Zalo. Tên mất khỏi danh sách có thể do họ hoặc do bạn xóa"
                : "Compares the on-device friend list when you open or leave Zalo. A removal may be theirs or yours", darkMode);
            SettingsSearch.tagKeywords(friendRow, "unfriend xoa ket ban thong bao");
            String historyTitle = vietnamese ? "Lịch sử xóa kết bạn" : "Unfriend history";
            View historyRow = ZaloUi.row(context, historyTitle, ZaloUi.zdsIcon(context, "history", darkMode),
                true, darkMode, null);
            historyRow.setOnClickListener(v -> {
                Context appContext = context.getApplicationContext();
                SETTINGS_BG.execute(() -> {
                    String error = app.zaxor.extension.zalo.privacy.UnfriendDetector.check(appContext);
                    String text = app.zaxor.extension.zalo.privacy.UnfriendDetector.history(appContext, vietnamese)
                        + (error == null ? "" : (vietnamese ? "\n\nKhông đọc được: " : "\n\nRead failed: ") + error);
                    v.post(() -> {
                        if (v.isAttachedToWindow()) new android.app.AlertDialog.Builder(context)
                            .setTitle(historyTitle).setMessage(text)
                            .setPositiveButton(android.R.string.ok, null).show();
                    });
                });
            });
            SettingsSearch.tagKeywords(historyRow, "unfriend history lich su xoa ket ban");
            friendGroup.addView(historyRow);
            String requestLabel = vietnamese ? "Thông báo lời mời kết bạn" : "Friend request alerts";
            View requestRow = ZaloUi.toggleRow(friendGroup, context, requestLabel, "info",
                app.zaxor.extension.zalo.privacy.UnfriendDetector.isRequestAlertEnabled(context), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.FRIEND_REQUEST_ALERT, checked).apply();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(requestRow), requestLabel, vietnamese
                ? "Luôn hiện thông báo của Zalo khi có người gửi lời mời kết bạn"
                : "Always shows Zalo's notification when someone sends a friend request", darkMode);
            SettingsSearch.tagKeywords(requestRow, "friend request loi moi ket ban thong bao");
        }
        if ((features3 & FEATURE3_RECALLED_MESSAGE_VAULT) != 0) {
            LinearLayout recallGroup = ZaloUi.linkedRows(list, context, darkMode);
            String recallLabel = vietnamese ? "L\u01b0u tin nh\u1eafn \u0111\u00e3 thu h\u1ed3i" : "Keep recalled messages";
            String recallNote = vietnamese
                ? "Gi\u1eef l\u1ea1i tin nh\u1eafn \u0111\u1ebfn (k\u1ec3 c\u1ea3 x\u00f3a h\u00e0ng lo\u1ea1t), hi\u1ec7n nh\u00e3n \u0110\u00e3 thu h\u1ed3i v\u00e0 l\u01b0u c\u1ee5c b\u1ed9 tr\u00ean m\u00e1y"
                : "Preserves incoming recalled messages (including deferred batches), shows a badge, and logs snapshots on-device";
            View[] badgeChildRef = { null };
            View[] logChildRef = { null };
            View[] mediaChildRef = { null };
            View[] ownChildRef = { null };
            boolean recallOn = ZaloRecalledMessageKeeper.isEnabled(context);
            View recallRow = ZaloUi.toggleRow(recallGroup, context, recallLabel, "shield",
                recallOn, darkMode, (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.RECALLED_MESSAGE_VAULT, checked).apply();
                    if (badgeChildRef[0] != null) ZaloUi.setChildRowVisible(list, badgeChildRef[0], checked, true);
                    if (logChildRef[0] != null) ZaloUi.setChildRowVisible(list, logChildRef[0], checked, true);
                    if (mediaChildRef[0] != null) ZaloUi.setChildRowVisible(list, mediaChildRef[0], checked, true);
                    if (ownChildRef[0] != null) ZaloUi.setChildRowVisible(list, ownChildRef[0], checked, true);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(recallRow), recallLabel, recallNote, darkMode);
            SettingsSearch.tagKeywords(recallRow, "recall unsend revoke luu tin nhan thu hoi chong thu hoi anti recall");

            String badgeLabel = vietnamese ? "Hi\u1ec7n nh\u00e3n '\u0110\u00e3 thu h\u1ed3i' trong khung chat" : "Show 'Recalled' badge in chat";
            badgeChildRef[0] = ZaloUi.toggleRow(recallGroup, context, badgeLabel, "info",
                ZaloRecalledMessageKeeper.isBadgeEnabled(context), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RECALLED_MESSAGE_BADGE, checked).apply());
            badgeChildRef[0].setVisibility(recallOn ? View.VISIBLE : View.GONE);
            SettingsSearch.tagKeywords(badgeChildRef[0], "recall badge label nhan da thu hoi");

            String logLabel = vietnamese ? "L\u01b0u b\u1ea3n sao v\u00e0o Kho tin thu h\u1ed3i" : "Save snapshots to Recalled Vault";
            logChildRef[0] = ZaloUi.toggleRow(recallGroup, context, logLabel, "history",
                ZaloRecalledMessageKeeper.isVaultLoggingEnabled(context), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RECALLED_MESSAGE_VAULT_LOG, checked).apply());
            logChildRef[0].setVisibility(recallOn ? View.VISIBLE : View.GONE);
            SettingsSearch.tagKeywords(logChildRef[0], "recall vault history kho lich su tin thu hoi");

            String mediaArchiveLabel = vietnamese
                ? "Sao l\u01b0u \u1ea2nh, Ghi \u00e2m, Sticker & T\u1ec7p b\u1ecb thu h\u1ed3i"
                : "Archive recalled photos, voice notes & files";
            String mediaArchiveNote = vietnamese
                ? "T\u1ef1 \u0111\u1ed9ng ch\u00e9p b\u1ea3n sao c\u1ee5c b\u1ed9 (t\u1ed1i \u0111a 8MB/t\u1ec7p, 80MB t\u1ed5ng) \u0111\u1ec3 xem \u1ea3nh & nghe ghi \u00e2m ngay trong Kho"
                : "Locally archives small media copies (max 8 MB/file, 80 MB LRU cap) for inline preview & playback";
            mediaChildRef[0] = ZaloUi.toggleRow(recallGroup, context, mediaArchiveLabel, "gallery",
                ZaloRecalledMessageKeeper.isMediaArchiveEnabled(context), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RECALLED_MEDIA_ARCHIVE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(mediaChildRef[0]), mediaArchiveLabel, mediaArchiveNote, darkMode);
            mediaChildRef[0].setVisibility(recallOn ? View.VISIBLE : View.GONE);
            SettingsSearch.tagKeywords(mediaChildRef[0], "recall media photo voice sticker file anh ghi am thu hoi");

            String ownRecallLabel = vietnamese ? "Gi\u1eef l\u1ea1i c\u1ea3 tin nh\u1eafn do ch\u00ednh m\u00ecnh thu h\u1ed3i" : "Also keep messages recalled by yourself";
            String ownRecallNote = vietnamese
                ? "T\u00f9y ch\u1ecdn: b\u1eadt \u0111\u1ec3 l\u01b0u c\u1ea3 tin nh\u1eafn b\u1ea1n t\u1ef1 thu h\u1ed3i tr\u00ean m\u00e1y c\u1ee7a m\u00ecnh"
                : "Opt-in: preserves your own recalled outgoing messages locally for reference";
            ownChildRef[0] = ZaloUi.toggleRow(recallGroup, context, ownRecallLabel, "chat",
                prefs.getBoolean(ZaxorPrefs.RECALLED_KEEP_OWN, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RECALLED_KEEP_OWN, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(ownChildRef[0]), ownRecallLabel, ownRecallNote, darkMode);
            ownChildRef[0].setVisibility(recallOn ? View.VISIBLE : View.GONE);
            SettingsSearch.tagKeywords(ownChildRef[0], "self recall own outgoing keep giu tin chinh minh tu thu hoi");

            String vaultTitle = vietnamese ? "M\u1edf Kho tin \u0111\u00e3 thu h\u1ed3i" : "Open Recalled Message Vault";
            View vaultRow = ZaloUi.row(context, vaultTitle, ZaloUi.zdsIcon(context, "history", darkMode),
                true, darkMode, null);
            Runnable refreshVaultCount = () -> SETTINGS_BG.execute(() -> {
                int cnt = ZaloRecalledVaultStore.count(context);
                String note = vietnamese
                    ? (cnt + " m\u1ee5c \u0111\u00e3 l\u01b0u c\u1ee5c b\u1ed9 \u2022 T\u00ecm ki\u1ebfm & xu\u1ea5t TXT/JSON")
                    : (cnt + " local snapshots \u2022 Search & export TXT/JSON");
                vaultRow.post(() -> ZaloUi.setRowNote(ZaloUi.rowTitle(vaultRow), vaultTitle, note, darkMode));
            });
            refreshVaultCount.run();
            vaultRow.setOnClickListener(v -> BiometricLock.guardSensitiveAction(context,
                vietnamese ? "Kho tin \u0111\u00e3 thu h\u1ed3i" : "Recalled Message Vault",
                () -> ZaloRecalledVaultStudio.show(context, darkMode, vietnamese, refreshVaultCount)));
            recallGroup.addView(vaultRow);
            SettingsSearch.tagKeywords(vaultRow, "recall vault history export kho tin da thu hoi xem lai");
        }
        if ((features & FEATURE_ONLINE_STATUS) != 0) {
            View onlineItem = ZaloUi.toggleRow(list, context, onlineLabel, "user_status",
                prefs.getBoolean(ZaxorPrefs.HIDE_ONLINE_STATUS, false), darkMode, (button, checked) -> {
                if (ghostSyncing[0]) return;
                if (prefs.getBoolean(ZaxorPrefs.HIDE_ONLINE_STATUS, false) == checked) return;
                boolean originalSharing = OnlineStatus.originalOnlineSharing();
                boolean hasSavedSharing = prefs.contains(ZaxorPrefs.SAVED_ONLINE_SHARING);
                boolean savedSharing = hasSavedSharing ? prefs.getBoolean(ZaxorPrefs.SAVED_ONLINE_SHARING, true) : originalSharing;
                prefs.edit().putBoolean(ZaxorPrefs.HIDE_ONLINE_STATUS, checked).apply();
                try {
                    if (checked) {
                        if (!hasSavedSharing) {
                            prefs.edit().putBoolean(ZaxorPrefs.SAVED_ONLINE_SHARING, originalSharing).apply();
                        }
                        OnlineStatus.applyOriginalOnlineSharing(false);
                    } else {
                        OnlineStatus.applyOriginalOnlineSharing(savedSharing);
                        prefs.edit().remove(ZaxorPrefs.SAVED_ONLINE_SHARING).apply();
                    }
                    OnlineStatus.publishOnlineState(103);
                    if (!checked) notifyGhostChildToggled.run();
                } catch (LinkageError | RuntimeException failure) {
                    ZaxorLog.e(Patch.VIEW_ONLINE_STATUS_PRIVATELY, "ZaxorSettingsPage", "online status toggle failed, reverted", failure);
                    OnlineStatus.applyOriginalOnlineSharing(originalSharing);
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_ONLINE_STATUS, !checked).apply();
                    button.setChecked(!checked);
                    Toast.makeText(context, vietnamese ? "Không thể cập nhật trạng thái kết nối" :
                        "Unable to update connection status", Toast.LENGTH_SHORT).show();
                }
            });
            stealthSwitches[5] = findSwitch(onlineItem);
            onlineItem.setVisibility(OnlineStatus.isOnlinePatchAvailable() ? View.VISIBLE : View.GONE);
        }
        if ((features2 & FEATURE2_BIOMETRIC_APP_LOCK) != 0) {
            try {
                addBiometricLockRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.BIOMETRIC_APP_LOCK, "ZaxorSettingsPage", "biometric lock rows failed", failure);
            }
        }
        if ((features2 & FEATURE2_REACTION_CONTROLS) != 0) {
            try {
                addReactionControlRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.REACTION_CONTROLS, "ZaxorSettingsPage", "reaction control rows failed", failure);
            }
        }
        if ((features & FEATURE_TYPING) != 0) {
            LinearLayout typingGroup = ZaloUi.linkedRows(list, context, darkMode);
            View typingRow = ZaloUi.toggleRow(typingGroup, context, typingLabel, "more_horizontal",
                prefs.getBoolean(ZaxorPrefs.HIDE_TYPING, false), darkMode,
                (button, checked) -> {
                    if (ghostSyncing[0]) return;
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_TYPING, checked).apply();
                    if (!checked) notifyGhostChildToggled.run();
                });
            stealthSwitches[2] = findSwitch(typingRow);
            SettingsSearch.tagKeywords(typingRow, "typing dang nhap text");
            String voiceRecLabel = vietnamese ? "Ẩn trạng thái đang ghi âm" : "Hide voice recording indicator";
            String voiceRecNote = vietnamese
                ? "Không gửi trạng thái \"Đang ghi âm…\" khi nhấn giữ nút mic"
                : "Do not send \"Recording voice…\" while holding the voice button";
            View voiceRecRow = ZaloUi.toggleRow(typingGroup, context, voiceRecLabel, "mic",
                prefs.getBoolean(ZaxorPrefs.HIDE_VOICE_RECORDING, false), darkMode,
                (button, checked) -> {
                    if (ghostSyncing[0]) return;
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_VOICE_RECORDING, checked).apply();
                    if (!checked) notifyGhostChildToggled.run();
                });
            stealthSwitches[3] = findSwitch(voiceRecRow);
            ZaloUi.setRowNote(ZaloUi.rowTitle(voiceRecRow), voiceRecLabel, voiceRecNote, darkMode);
            SettingsSearch.tagKeywords(voiceRecRow, "voice recording mic audio ghi am");
        }
        if ((features & FEATURE_READ_RECEIPTS) != 0) {
            LinearLayout readGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] markAsReadItem = { null };
            View readRow = ZaloUi.toggleRow(readGroup, context, readLabel, "read_message", prefs.getBoolean(ZaxorPrefs.HIDE_READ_RECEIPTS, false), darkMode,
                (button, checked) -> {
                if (ghostSyncing[0]) return;
                prefs.edit().putBoolean(ZaxorPrefs.HIDE_READ_RECEIPTS, checked).apply();
                if (markAsReadItem[0] != null) ZaloUi.setChildRowVisible(list, markAsReadItem[0], checked, true);
                if (!checked) notifyGhostChildToggled.run();
            });
            stealthSwitches[0] = findSwitch(readRow);
            markAsReadItem[0] = ZaloUi.toggleRow(readGroup, context, markAsReadLabel, "bubble_multiselect",
                prefs.getBoolean(ZaxorPrefs.SHOW_MARK_AS_READ_BUTTON, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SHOW_MARK_AS_READ_BUTTON, checked).apply());
            markAsReadItem[0].setVisibility(prefs.getBoolean(ZaxorPrefs.HIDE_READ_RECEIPTS, false) ? View.VISIBLE : View.GONE);
            ghostMarkAsReadRef[0] = markAsReadItem[0];

            String quickSeenLabel = vietnamese
                ? "Nút mắt bật/tắt nhanh 'Ẩn đã xem' trên thanh chat"
                : "Quick 'Hide Seen' eye toggle in chat header";
            String quickSeenNote = vietnamese
                ? "Thêm biểu tượng con mắt ngay trên thanh tiêu đề đoạn chat để bật/tắt Ẩn trạng thái đã xem trong 1 chạm"
                : "Adds a 1-tap eye toggle on the chat header bar to switch Hide Read Receipts on or off live";
            View quickSeenRow = ZaloUi.toggleRow(readGroup, context, quickSeenLabel, "eye",
                prefs.getBoolean(ZaxorPrefs.SHOW_QUICK_SEEN_TOGGLE, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SHOW_QUICK_SEEN_TOGGLE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(quickSeenRow), quickSeenLabel, quickSeenNote, darkMode);
            SettingsSearch.tagKeywords(quickSeenRow, "quick seen toggle eye chat header nut mat an da xem nhanh");
        }
        if ((features & FEATURE_DELIVERY_RECEIPTS) != 0) {
            View deliveryRow = ZaloUi.toggleRow(list, context, deliveryLabel, "check_circle", prefs.getBoolean(ZaxorPrefs.HIDE_DELIVERY_RECEIPTS, false),
                darkMode, (button, checked) -> {
                    if (ghostSyncing[0]) return;
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_DELIVERY_RECEIPTS, checked).apply();
                    if (!checked) notifyGhostChildToggled.run();
                });
            stealthSwitches[1] = findSwitch(deliveryRow);
        }
        if ((features & FEATURE_CLEAN_TRACKING_URLS) != 0) {
            LinearLayout linkGroup = ZaloUi.linkedRows(list, context, darkMode);
            String cleanUrlLabel = vietnamese ? "Làm sạch liên kết khỏi mã theo dõi" : "Clean tracking links";
            String cleanUrlNote = vietnamese
                ? "Tự động gỡ tham số theo dõi (utm, fbclid, gclid, zarsrc…) trước khi mở liên kết"
                : "Automatically strips tracking parameters (utm, fbclid, gclid, zarsrc…) when opening links";
            View cleanUrlRow = ZaloUi.toggleRow(linkGroup, context, cleanUrlLabel, "shield",
                prefs.getBoolean(ZaxorPrefs.CLEAN_TRACKING_URLS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CLEAN_TRACKING_URLS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(cleanUrlRow), cleanUrlLabel, cleanUrlNote, darkMode);

            String askLinkLabel = vietnamese ? "Hỏi chọn ứng dụng khi mở liên kết" : "Ask which app opens links";
            String askLinkNote = vietnamese
                ? "Luôn hiện hộp thoại chọn trình duyệt / ứng dụng thay vì tự mở mặc định"
                : "Always display Android's app chooser instead of auto-opening the default browser";
            View askLinkRow = ZaloUi.toggleRow(linkGroup, context, askLinkLabel, "share",
                prefs.getBoolean(ZaxorPrefs.ASK_LINK_HANDLER, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.ASK_LINK_HANDLER, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(askLinkRow), askLinkLabel, askLinkNote, darkMode);
            SettingsSearch.tagKeywords(askLinkRow, "link url browser chooser open with trinh duyet lien ket chon ung dung");
        }
        if ((features & FEATURE_ORIGINAL_PHOTOS) != 0) {
            addDefaultPhotoQualityRow(list, context, darkMode, vietnamese);
        }
        if ((features3 & FEATURE3_IMPROVE_CAMERA_QUALITY) != 0) {
            int camMode = app.zaxor.extension.zalo.media.CameraQualityEngine.normalizeMode(
                prefs.getInt(ZaxorPrefs.CAMERA_CAPTURE_QUALITY_MODE, 0));
            String camTitle = vietnamese ? "Chất lượng chụp Camera Zalo (Pro)" : "In-app Camera capture quality (Pro)";
            String camVal = camMode == 2
                ? "Pro Lossless (100% JPEG)"
                : (camMode == 1 ? (vietnamese ? "Cao (95% JPEG)" : "High (95% JPEG)")
                    : (vietnamese ? "Mặc định Zalo (Tắt)" : "Zalo default (Off)"));
            String camNote = vietnamese
                ? "Nâng chất lượng JPEG cảm biến Camera2/CameraX và tắt nén mờ ảnh chụp trong Zalo • Hiện tại: " + camVal
                : "Upgrades Camera2/CameraX sensor JPEG quality and lifts in-app photo compression • Current: " + camVal;
            View camRow = ZaloUi.row(context, camTitle, ZaloUi.zdsIcon(context, "camera", darkMode), true, darkMode, null);
            list.addView(camRow);
            camRow.setOnClickListener(v -> {
                String[] choices = new String[] {
                    vietnamese ? "Mặc định Zalo (Tắt)" : "Zalo default (Off)",
                    vietnamese ? "Cao — 95% JPEG + HD Camera" : "High — 95% JPEG + HD Camera",
                    vietnamese ? "Pro Lossless — 100% JPEG + HD Camera" : "Pro Lossless — 100% JPEG + HD Camera"
                };
                int cur = app.zaxor.extension.zalo.media.CameraQualityEngine.normalizeMode(
                    prefs.getInt(ZaxorPrefs.CAMERA_CAPTURE_QUALITY_MODE, 0));
                new android.app.AlertDialog.Builder(context, ZaloUi.dialogTheme(darkMode))
                    .setTitle(camTitle)
                    .setSingleChoiceItems(choices, cur, (dlg, which) -> {
                        app.zaxor.extension.zalo.media.CameraQualityEngine.setMode(context, which);
                        String chosenVal = which == 2
                            ? "Pro Lossless (100% JPEG)"
                            : (which == 1 ? (vietnamese ? "Cao (95% JPEG)" : "High (95% JPEG)")
                                : (vietnamese ? "Mặc định Zalo (Tắt)" : "Zalo default (Off)"));
                        String updatedNote = vietnamese
                            ? "Nâng chất lượng JPEG cảm biến Camera2/CameraX và tắt nén mờ ảnh chụp trong Zalo • Hiện tại: " + chosenVal
                            : "Upgrades Camera2/CameraX sensor JPEG quality and lifts in-app photo compression • Current: " + chosenVal;
                        ZaloUi.setRowNote(ZaloUi.rowTitle(camRow), camTitle, updatedNote, darkMode);
                        dlg.dismiss();
                    })
                    .setNegativeButton(vietnamese ? "Đóng" : "Close", null)
                    .show();
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(camRow), camTitle, camNote, darkMode);
            SettingsSearch.tagKeywords(camRow, "camera capture quality jpeg lossless pro chup anh net trong app");
        }
        if ((features3 & FEATURE3_CHAT_FILE_KEEPER) != 0) {
            LinearLayout keeperGroup = ZaloUi.linkedRows(list, context, darkMode);
            String keeperLabel = vietnamese ? "Tự lưu file chat chống hết hạn (Chat File Keeper)" : "Chat File Keeper (Anti-Expiry Vault)";
            String keeperNote = vietnamese
                ? "Tự động sao lưu tài liệu tải trong Zalo vào két cục bộ chống trùng SHA-256 trước khi server xóa hết hạn"
                : "Automatically archives downloaded Zalo documents locally with SHA-256 dedup before server expiration";
            View keeperRow = ZaloUi.toggleRow(keeperGroup, context, keeperLabel, "my_documents",
                prefs.getBoolean(ZaxorPrefs.CHAT_FILE_KEEPER_ENABLED, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CHAT_FILE_KEEPER_ENABLED, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(keeperRow), keeperLabel, keeperNote, darkMode);
            SettingsSearch.tagKeywords(keeperRow, "chat file keeper archive vault document pdf expired luu file chong het han");

            String docsOnlyLabel = vietnamese ? "Chỉ giữ file tài liệu (PDF, Office, ZIP, Audio...)" : "Documents & archives only (skip temp media)";
            View docsOnlyRow = ZaloUi.toggleRow(keeperGroup, context, docsOnlyLabel, "my_documents",
                prefs.getBoolean(ZaxorPrefs.CHAT_FILE_KEEPER_DOCS_ONLY, true), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CHAT_FILE_KEEPER_DOCS_ONLY, checked).apply());
            SettingsSearch.tagKeywords(docsOnlyRow, "file keeper docs filter pdf office zip");

            int maxMb = app.zaxor.extension.zalo.media.ChatFileKeeper.maxFileSizeMb(context);
            String capLabel = vietnamese ? "Giới hạn kích thước mỗi file lưu" : "Max archived file size";
            String capVal = maxMb == 0 ? (vietnamese ? "Không giới hạn" : "Unlimited") : (maxMb + " MB");
            View capRow = ZaloUi.row(context, capLabel, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
            keeperGroup.addView(capRow);
            capRow.setOnClickListener(v -> {
                final int[] vals = new int[] { 25, 50, 100, 250, 0 };
                String[] opts = new String[] {
                    "25 MB", "50 MB", "100 MB", "250 MB", vietnamese ? "Không giới hạn" : "Unlimited"
                };
                int curVal = app.zaxor.extension.zalo.media.ChatFileKeeper.maxFileSizeMb(context);
                int sel = 1;
                for (int i = 0; i < vals.length; i++) if (vals[i] == curVal) sel = i;
                new android.app.AlertDialog.Builder(context, ZaloUi.dialogTheme(darkMode))
                    .setTitle(capLabel)
                    .setSingleChoiceItems(opts, sel, (dlg, which) -> {
                        prefs.edit().putInt(ZaxorPrefs.CHAT_FILE_KEEPER_MAX_MB, vals[which]).apply();
                        ZaloUi.setRowNote(ZaloUi.rowTitle(capRow), capLabel, opts[which], darkMode);
                        dlg.dismiss();
                    })
                    .setNegativeButton(vietnamese ? "Đóng" : "Close", null)
                    .show();
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(capRow), capLabel, capVal, darkMode);

            String vaultLabel = vietnamese ? "Mở Két Lưu File Đã Giữ" : "Open Chat File Keeper Vault";
            String vaultLoading = vietnamese ? "Đang tính dung lượng két..." : "Calculating vault size...";
            View vaultRow = ZaloUi.row(context, vaultLabel, ZaloUi.zdsIcon(context, "my_documents", darkMode), true, darkMode, null);
            keeperGroup.addView(vaultRow);
            vaultRow.setOnClickListener(v -> {
                android.app.Activity act = ZaloEnv.topActivity(context);
                if (act != null) app.zaxor.extension.zalo.media.ChatFileKeeper.openVaultStudio(act, darkMode);
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(vaultRow), vaultLabel, vaultLoading, darkMode);
            app.zaxor.extension.zalo.media.ChatFileKeeper.loadVaultStatsAsync(context, stats -> {
                String resolved = stats.fileCount + " files • "
                    + app.zaxor.extension.zalo.media.ZaloSmartCacheSweeper.formatSize(stats.totalBytes);
                vaultRow.post(() -> ZaloUi.setRowNote(ZaloUi.rowTitle(vaultRow), vaultLabel, resolved, darkMode));
            });
            SettingsSearch.tagKeywords(vaultRow, "open vault file keeper ket luu file");
        }
        if ((features3 & FEATURE3_DELETE_ALL_CHAT_MEDIA) != 0) {
            LinearLayout purgeGroup = ZaloUi.linkedRows(list, context, darkMode);
            String purgeLabel = vietnamese ? "Xóa toàn bộ media chat 1 chạm (Delete All Media)" : "1-Tap Delete All Chat Media";
            String purgeNote = vietnamese
                ? "Thêm mục 'Xóa toàn bộ media chat' vào menu nhấn giữ hội thoại và Thông tin chat (bảo vệ tuyệt đối tin nhắn, DB & Két file)"
                : "Adds 'Delete all chat media' to conversation long-press menu & Chat Info (strictly protects messages, DBs & vaults)";
            View purgeRow = ZaloUi.toggleRow(purgeGroup, context, purgeLabel, "delete",
                prefs.getBoolean(ZaxorPrefs.DELETE_ALL_CHAT_MEDIA, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.DELETE_ALL_CHAT_MEDIA, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(purgeRow), purgeLabel, purgeNote, darkMode);
            SettingsSearch.tagKeywords(purgeRow, "delete all media purge clear storage xoa toan bo anh video file chat");

            String quickPurgeLabel = vietnamese ? "Quét & Dọn Media Tất Cả Cuộc Trò Chuyện" : "Scan & Purge All Chats Media Now";
            View quickPurgeRow = ZaloUi.row(context, quickPurgeLabel, ZaloUi.zdsIcon(context, "delete", darkMode), true, darkMode, null);
            purgeGroup.addView(quickPurgeRow);
            quickPurgeRow.setOnClickListener(v -> {
                android.app.Activity act = ZaloEnv.topActivity(context);
                if (act != null) {
                    app.zaxor.extension.zalo.media.ChatMediaPurger.openPerChatPurgeDialog(act, null, null, darkMode);
                }
            });
            SettingsSearch.tagKeywords(quickPurgeRow, "scan purge all chats media xoa media tat ca");
        }
        if ((features3 & FEATURE3_SCHEDULED_MESSAGES) != 0) {
            LinearLayout schedGroup = ZaloUi.linkedRows(list, context, darkMode);
            String schedLabel = vietnamese ? "Hẹn giờ gửi tin nhắn (Scheduled Queue)" : "Scheduled Message Queue";
            View schedRow = ZaloUi.toggleRow(schedGroup, context, schedLabel, "clock",
                prefs.getBoolean(ZaxorPrefs.SCHEDULED_MESSAGES_ENABLED, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SCHEDULED_MESSAGES_ENABLED, checked).apply());
            SettingsSearch.tagKeywords(schedRow, "scheduled message queue birthday hen gio gui tin nhan");
            View schedOpen = ZaloUi.row(context, vietnamese ? "Cách hẹn giờ bằng /hen" : "Schedule drafts with /hen",
                ZaloUi.zdsIcon(context, "clock", darkMode), true, darkMode, null);
            schedGroup.addView(schedOpen);
            schedOpen.setOnClickListener(v -> {
                android.app.Activity act = ZaloEnv.topActivity(context);
                if (act != null) ScheduledDrafts.instructions(act);
            });
        }
        if ((features3 & FEATURE3_CALL_AUTOMATION) != 0) {
            LinearLayout callAutoGroup = ZaloUi.linkedRows(list, context, darkMode);
            String callAutoLabel = vietnamese ? "Xác nhận ghi âm theo liên hệ" : "Confirm recording by contact";
            View callAutoRow = ZaloUi.toggleRow(callAutoGroup, context, callAutoLabel, "phone",
                prefs.getBoolean(ZaxorPrefs.CALL_AUTOMATION_ENABLED, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_AUTOMATION_ENABLED, checked).apply());
            SettingsSearch.tagKeywords(callAutoRow, "call auto record consent whitelist cuoc goi tu dong");
            View callAutoCfg = ZaloUi.row(context, vietnamese ? "Chọn liên hệ cần xác nhận ghi âm" : "Choose contacts for recording prompts",
                ZaloUi.zdsIcon(context, "phone", darkMode), true, darkMode, null);
            callAutoGroup.addView(callAutoCfg);
            CallMuteSettings.add(callAutoGroup, context, darkMode);
            callAutoCfg.setOnClickListener(v -> {
                android.app.Activity act = ZaloEnv.topActivity(context);
                if (act != null) app.zaxor.extension.zalo.call.ZaloCallAutomation.openRulesDialog(act);
            });
        }
        if ((features3 & FEATURE3_HIDDEN_CHAT_SHIELD) != 0 && Wave901.installed("message-bookmarks")) {
            String title = ConversationTools.label(context, "Authenticate before searching bookmarks", "Xác thực trước khi tìm trong kho đánh dấu");
            boolean[] restoring = {false};
            View shield = ZaloUi.toggleRow(list, context, title, "lock",
                prefs.getBoolean(ZaxorPrefs.HIDDEN_CHAT_SHIELD_ENABLED, false), darkMode,
                (button, checked) -> {
                    if (restoring[0]) return;
                    android.app.Activity host = ZaloEnv.topActivity(context);
                    Runnable restore = () -> {
                        restoring[0] = true;
                        try { button.setChecked(prefs.getBoolean(ZaxorPrefs.HIDDEN_CHAT_SHIELD_ENABLED, false)); }
                        finally { restoring[0] = false; button.setEnabled(true); }
                    };
                    if (host == null || !app.zaxor.extension.zalo.passcode.BiometricLock.isDeviceSecure(context)) {
                        restore.run();
                        Wave901.note(context, ConversationTools.label(context, "Set a screen lock first", "Cần đặt khóa màn hình trước"));
                        return;
                    }
                    button.setEnabled(false);
                    app.zaxor.extension.zalo.passcode.BiometricLock.authenticate(host, title, () -> {
                        prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_CHAT_SHIELD_ENABLED, checked).apply();
                        restore.run();
                    }, restore);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(shield), title, ConversationTools.label(context,
                "Hide locked contacts in recent suggestions, contact results and compact message results.",
                "Ẩn hội thoại đã khóa trong gợi ý gần đây, kết quả liên hệ và tin nhắn thu gọn."), darkMode);
            SettingsSearch.tagKeywords(shield, "bookmark shield authentication bao ve danh dau tim gan day recent search");
        }
        if ((features3 & FEATURE3_MEDIA_AUTO_PURGE) != 0) {
            String autoPurgeLabel = vietnamese ? "Cho phép dọn bộ nhớ đệm cũ" : "Allow old cache cleanup";
            View autoPurgeRow = ZaloUi.toggleRow(list, context, autoPurgeLabel, "delete",
                prefs.getBoolean(ZaxorPrefs.MEDIA_AUTO_PURGE_ENABLED, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.MEDIA_AUTO_PURGE_ENABLED, checked).apply());
            SettingsSearch.tagKeywords(autoPurgeRow, "smart media cache auto purge don rac tu dong");
            View review = ZaloUi.row(context, ConversationTools.label(context, "Review cache size", "Xem dung lượng trước khi dọn"),
                ZaloUi.zdsIcon(context, "delete", darkMode), true, darkMode, null);
            review.setOnClickListener(v -> CacheReview.open(ZaloEnv.topActivity(context)));
            list.addView(review);
        }
        if ((features2 & FEATURE2_STRIP_PHOTO_EXIF) != 0) {
            String exifLabel = ConversationTools.label(context, "Remove JPEG metadata", "Xóa siêu dữ liệu JPEG");
            String exifNote = ConversationTools.label(context,
                "Cleans a copy up to 40 MiB. Unsupported files or errors may send the original. Motion clips are removed.",
                "Làm sạch bản sao tối đa 40 MiB và bỏ video đính kèm. Khi lỗi hoặc tệp không hỗ trợ, Zalo có thể gửi bản gốc.");
            View[] keep = new View[1];
            boolean scrub = prefs.getBoolean(ZaxorPrefs.STRIP_PHOTO_EXIF, false);
            View exifRow = ZaloUi.toggleRow(list, context, exifLabel, "shield", scrub, darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.STRIP_PHOTO_EXIF, checked).apply();
                if (keep[0] != null) ZaloUi.setChildRowVisible(list, keep[0], checked, true);
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(exifRow), exifLabel, exifNote, darkMode);
            SettingsSearch.tagKeywords(exifRow, "exif gps metadata privacy photo strip cao sach toa do anh");
            String timeLabel = ConversationTools.label(context, "Keep capture date and time", "Giữ ngày giờ chụp");
            keep[0] = ZaloUi.toggleRow(list, context, timeLabel, "clock",
                prefs.getBoolean(ZaxorPrefs.EXIF_KEEP_CAPTURE_TIME, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.EXIF_KEEP_CAPTURE_TIME, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(keep[0]), timeLabel, ConversationTools.label(context,
                "Recipients may see when the photo was taken. GPS and camera details are still removed.",
                "Người nhận có thể xem thời điểm chụp. Vẫn xóa GPS và thông tin máy ảnh."), darkMode);
            SettingsSearch.tagKeywords(keep[0], "exif datetimeoriginal capture date ngay gio chup");
            ZaloUi.setChildRowVisible(list, keep[0], scrub, false);
        }
        if ((features & FEATURE_HIGH_VIDEO_QUALITY) != 0) {
            LinearLayout videoQualGroup = ZaloUi.linkedRows(list, context, darkMode);
            String highVideoLabel = vietnamese ? "Gửi video chất lượng cao nhất" : "Force highest video quality";
            String highVideoNote = vietnamese
                ? "Ưu tiên 1080p, 8 Mbps, 60 fps khi nén video gửi đi"
                : "Prefer 1080p, 8 Mbps, 60 fps when compressing outgoing videos";
            View highVideo = ZaloUi.toggleRow(videoQualGroup, context, highVideoLabel, "video",
                prefs.getBoolean(ZaxorPrefs.FORCE_HIGH_VIDEO_QUALITY, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.FORCE_HIGH_VIDEO_QUALITY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(highVideo), highVideoLabel, highVideoNote, darkMode);

            String skipEncodeLabel = vietnamese
                ? "Hạn chế nén lại video (Trần 25 Mbps / 500 MB)"
                : "Skip heavy video re-encode (25 Mbps / 500 MB ceiling)";
            String skipEncodeNote = vietnamese
                ? "Nâng trần kích thước gửi video lên 500 MB, bitrate 25 Mbps và preset ultrafast để giảm mờ vỡ hình (máy chủ Zalo vẫn áp giới hạn riêng)"
                : "Lifts client transcode ceiling to 500 MB, 25 Mbps bitrate, and ultrafast preset to minimize re-compression loss";
            View skipEncodeRow = ZaloUi.toggleRow(videoQualGroup, context, skipEncodeLabel, "video",
                prefs.getBoolean(ZaxorPrefs.VIDEO_SKIP_REENCODE, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.VIDEO_SKIP_REENCODE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(skipEncodeRow), skipEncodeLabel, skipEncodeNote, darkMode);
            SettingsSearch.tagKeywords(skipEncodeRow, "skip reencode passthrough video bitrate 25mbps 500mb ultrafast goc khong nen");
            addVideoLimitRow(videoQualGroup, context, prefs, darkMode);
            View metered = ZaloUi.toggleRow(videoQualGroup, context, ConversationTools.label(context,
                "Limit video to 2 Mbps on metered networks", "Giới hạn video ở 2 Mbps khi dùng mạng tính phí"), "video",
                ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_LIMIT_METERED, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.VIDEO_LIMIT_METERED, checked).apply());
            SettingsSearch.tagKeywords(metered, "video metered mobile data 4g 5g tiet kiem du lieu");
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                View thermal = ZaloUi.toggleRow(videoQualGroup, context, ConversationTools.label(context,
                    "Limit video to 2 Mbps when the phone gets hot", "Giới hạn video ở 2 Mbps khi máy nóng"), "video",
                    ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_LIMIT_HOT, false), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.VIDEO_LIMIT_HOT, checked).apply());
                SettingsSearch.tagKeywords(thermal, "video thermal temperature nhiet do may nong");
            }
        }
        if ((features2 & FEATURE2_HIGH_QUALITY_VOICE) != 0) {
            String hdVoiceLabel = vietnamese ? "Gửi tin nhắn thoại chất lượng cao (HD)" : "High-quality voice messages (HD)";
            String hdVoiceNote = vietnamese
                ? "Nâng chuẩn thu âm giọng nói AAC từ 16 kHz / 64 kbps lên 44.1 kHz / 128 kbps rõ nét"
                : "Upgrades AAC voice note recording from 16 kHz / 64 kbps to studio 44.1 kHz / 128 kbps";
            View hdVoiceRow = ZaloUi.toggleRow(list, context, hdVoiceLabel, "mic",
                prefs.getBoolean(ZaxorPrefs.HIGH_QUALITY_VOICE, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIGH_QUALITY_VOICE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hdVoiceRow), hdVoiceLabel, hdVoiceNote, darkMode);
            SettingsSearch.tagKeywords(hdVoiceRow, "voice audio mic hd bitrate 128kbps 44khz ghi am giong noi");
        }
        if ((features2 & FEATURE2_VOICE_NOTE_TOOLS) != 0) {
            addVoiceNoteToolsRow(list, context, darkMode, vietnamese);
            if ((features3 & FEATURE3_VOICE_NOTE_DSP) != 0 && app.zaxor.extension.zalo.chat.MessageMenuRegistry.isVoiceDspPatchApplied()) {
                String title = ConversationTools.label(context, "Edit voice copy", "Chỉnh bản sao tin thoại");
                View editor = ZaloUi.toggleRow(list, context, title, "sound",
                    prefs.getBoolean(ZaxorPrefs.VOICE_DSP_ENABLED, false), darkMode,
                    (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.VOICE_DSP_ENABLED, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(editor), title, ConversationTools.label(context,
                    "Long press a downloaded note to trim, adjust volume and preview AAC. First 90 seconds only.",
                    "Nhấn giữ tin đã tải để cắt, chỉnh âm lượng và nghe thử AAC trong 90 giây đầu."), darkMode);
                SettingsSearch.tagKeywords(editor, "voice trim gain normalize AAC DSP cat tin thoai am luong");
            }
            String memLbl = vietnamese ? "Ghi nhớ tốc độ phát tin nhắn thoại" : "Remember voice message playback speed";
            String memNote = vietnamese
                ? "Tự động giữ nguyên tốc độ 1.25x / 1.5x / 2.0x giữa các tin nhắn thoại thay vì đặt lại về 1.0x"
                : "Remembers your preferred 1.25x / 1.5x / 2.0x speed across voice messages instead of resetting to 1.0x";
            View memRow = ZaloUi.toggleRow(list, context, memLbl, "sound",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_VOICE_SPEED_MEMORY, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_VOICE_SPEED_MEMORY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(memRow), memLbl, memNote, darkMode);
            SettingsSearch.tagKeywords(memRow, "voice speed memory toc do tin nhan thoai");

            String sttLbl = vietnamese ? "Chuyển tin nhắn thoại thành chữ (Offline)" : "On-device voice-to-text transcript";
            String sttNote = vietnamese
                ? "Thêm mục 'Chuyển thành văn bản' khi nhấn giữ tin thoại (dùng trình nhận diện giọng nói có sẵn trên máy Android 13+)"
                : "Adds 'Transcribe voice note' to voice message menus using Android's on-device SpeechRecognizer (API 33+)";
            View sttRow = ZaloUi.toggleRow(list, context, sttLbl, "voice_to_text",
                prefs.getBoolean(ZaxorPrefs.VOICE_TRANSCRIPT_ENABLED, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.VOICE_TRANSCRIPT_ENABLED, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(sttRow), sttLbl, sttNote, darkMode);
            SettingsSearch.tagKeywords(sttRow, "voice transcript speech text stt chuyen tin thoai thanh chu van ban");
        }
        if ((features2 & FEATURE2_INLINE_TRANSLATOR) != 0) {
            addInlineTranslatorRows(list, context, prefs, darkMode, vietnamese);
        }
        if ((features2 & FEATURE2_CUSTOM_LOCATION_PICKER) != 0) {
            String locLabel = vietnamese ? "Gửi vị trí tuỳ chọn (Bản đồ & Toạ độ)" : "Send custom location (Map & Coordinates)";
            String locNote = vietnamese
                ? "Thêm mục 'Gửi vị trí tuỳ chọn' vào bảng Vị trí trong chat để ghim bản đồ, tìm địa chỉ hoặc dán toạ độ"
                : "Adds 'Send custom location' to chat's Location picker to pin any point, search addresses or paste coordinates";
            View locRow = ZaloUi.toggleRow(list, context, locLabel, "location",
                prefs.getBoolean(ZaxorPrefs.CUSTOM_LOCATION_PICKER, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CUSTOM_LOCATION_PICKER, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(locRow), locLabel, locNote, darkMode);
            SettingsSearch.tagKeywords(locRow, "custom location map pin coordinates fake gps gui vi tri tuy chon ban do toa do");
        }
        if ((features3 & FEATURE3_CUSTOM_SYSTEM_MESSAGE_PILL) != 0) {
            String pillLabel = vietnamese ? "Tùy chỉnh thông báo hệ thống (Pill)" : "Custom System Message Pill";
            String pillNote = vietnamese
                ? "Biến dòng thông báo vào/rời/duyệt nhóm thành thẻ bo tròn riêng từng nhóm với {name}, {mention}, ảnh nền, gom nhóm và xem trước"
                : "Styles group join/leave/approval notices into custom rounded pills per group with placeholders, media, batching & live preview";
            View pillRow = ZaloUi.toggleRow(list, context, pillLabel, "chat",
                prefs.getBoolean(ZaxorPrefs.CUSTOM_SYSTEM_MESSAGE_PILL, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CUSTOM_SYSTEM_MESSAGE_PILL, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(pillRow), pillLabel, pillNote, darkMode);
            SettingsSearch.tagKeywords(pillRow, "custom system message pill group join leave approved template tuy chinh thong bao he thong nhom");
            String studioTitle = vietnamese ? "Mở Studio thông báo hệ thống & Xem trước" : "Open System Pill Studio & Live Preview";
            View pillStudioBtn = ZaloUi.row(context, studioTitle, ZaloUi.zdsIcon(context, "palette", darkMode), true, darkMode, null);
            pillStudioBtn.setOnClickListener(v -> app.zaxor.extension.zalo.chat.CustomSystemMessagePill.showStudioDialog(context));
            list.addView(pillStudioBtn);
            SettingsSearch.tagKeywords(pillStudioBtn, "system pill studio preview template");
        }
        if ((features3 & FEATURE3_GROUP_NOTIFS_BY_CONVERSATION) != 0) {
            String grpLabel = vietnamese ? "Tách thông báo theo từng cuộc trò chuyện" : "Separate notifications per conversation";
            String grpNote = vietnamese
                ? "Hiển thị riêng từng người/nhóm trên thanh thông báo thay vì gom chung toàn bộ vào 1 thẻ Zalo"
                : "Keeps each chat and group in its own notification stack instead of bundling all chats together";
            View grpRow = ZaloUi.toggleRow(list, context, grpLabel, "notification",
                prefs.getBoolean(ZaxorPrefs.GROUP_NOTIFS_BY_CONVERSATION, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.GROUP_NOTIFS_BY_CONVERSATION, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(grpRow), grpLabel, grpNote, darkMode);
            SettingsSearch.tagKeywords(grpRow, "notification group conversation tach nhom thong bao cuoc tro chuyen");
        }
        if ((features3 & FEATURE3_INBOX_TYPING_INDICATOR) != 0) {
            String typLabel = vietnamese ? "Hiện người đang nhập ngoài danh sách chat" : "Show typing indicator in inbox list";
            String typNote = vietnamese
                ? "Hiển thị trạng thái 'Đang nhập...' ngay ở danh sách tin nhắn chính mà không cần mở cuộc trò chuyện"
                : "Shows live 'Typing...' indicator directly on inbox rows without opening the conversation";
            View typRow = ZaloUi.toggleRow(list, context, typLabel, "chat",
                prefs.getBoolean(ZaxorPrefs.INBOX_TYPING_INDICATOR, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.INBOX_TYPING_INDICATOR, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(typRow), typLabel, typNote, darkMode);
            SettingsSearch.tagKeywords(typRow, "typing indicator inbox dang nhap go phim danh sach chat");
        }
        if ((features3 & FEATURE3_CALL_AUDIO_ROUTE_GUARD) != 0) {
            String btLabel = vietnamese ? "Giữ loa ngoài khi có đồng hồ Bluetooth" : "Keep speakerphone with Bluetooth smartwatch";
            String btNote = vietnamese
                ? "Ngăn đồng hồ Bluetooth tự giật âm thanh cuộc gọi khỏi loa ngoài hoặc thiết bị phát bạn đã chọn"
                : "Blocks automatic Bluetooth audio route hijacking when a smartwatch reconnects mid-call";
            View btRow = ZaloUi.toggleRow(list, context, btLabel, "speaker",
                prefs.getBoolean(ZaxorPrefs.CALL_AUDIO_ROUTE_GUARD, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_AUDIO_ROUTE_GUARD, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(btRow), btLabel, btNote, darkMode);
            SettingsSearch.tagKeywords(btRow, "bluetooth watch speaker audio route loa ngoai dong ho cuoc goi");
        }
        if ((features3 & FEATURE3_SMARTWATCH_CALL_NOTICE) != 0) {
            String swLabel = vietnamese ? "Hiện tên người gọi Zalo lên đồng hồ" : "Show Zalo caller on smartwatch";
            String swNote = vietnamese
                ? "Chuẩn hóa thông báo cuộc gọi đến để đồng hồ thông minh hiển thị rõ tên người gọi"
                : "Enhances incoming call notifications with clean caller identity for smartwatches";
            View swRow = ZaloUi.toggleRow(list, context, swLabel, "call",
                prefs.getBoolean(ZaxorPrefs.SMARTWATCH_CALL_NOTICE, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SMARTWATCH_CALL_NOTICE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(swRow), swLabel, swNote, darkMode);
            SettingsSearch.tagKeywords(swRow, "smartwatch watch call caller notification dong ho thong minh cuoc goi");
        }
        if ((features3 & FEATURE3_COMPOSER_ICON_ARRANGER) != 0) {
            String iconLabel = vietnamese ? "Sắp xếp icon thanh nhập tin" : "Arrange composer buttons";
            View iconRow = ZaloUi.row(context, iconLabel, ZaloUi.zdsIcon(context, "chat", darkMode),
                true, darkMode, null);
            iconRow.setOnClickListener(v -> app.zaxor.extension.zalo.chat.ComposerIconArranger.showDialog(context, vietnamese));
            ZaloUi.setRowNote(ZaloUi.rowTitle(iconRow), iconLabel, vietnamese
                ? "Ẩn hoặc đổi thứ tự các nút cạnh ô nhập tin" : "Hide or reorder the buttons beside the message box", darkMode);
            list.addView(iconRow);
            SettingsSearch.tagKeywords(iconRow, "composer input bar icon button arrange hide reorder sap xep an thanh nhap tin");
        }
        if ((features3 & FEATURE3_INSTALL_APK_FROM_CHAT) != 0) {
            String apkLabel = vietnamese ? "Cài file .APK trực tiếp từ khung chat" : "Install APK files directly from chats";
            String apkNote = vietnamese
                ? "Chạm vào tệp .apk trong chat để mở trình cài đặt Android ngay lập tức thay vì bắt lưu về máy trước"
                : "Opens Android's package installer directly when tapping an .apk attachment in chat";
            View apkRow = ZaloUi.toggleRow(list, context, apkLabel, "my_documents",
                prefs.getBoolean(ZaxorPrefs.INSTALL_APK_FROM_CHAT, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.INSTALL_APK_FROM_CHAT, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(apkRow), apkLabel, apkNote, darkMode);
            SettingsSearch.tagKeywords(apkRow, "apk install package installer chat file cai dat ung dung");
        }
        if ((features3 & FEATURE3_OPEN_DOCUMENTS_IN_APP) != 0) {
            String docLabel = vietnamese ? "Mở tài liệu (PDF/TXT/HTML) ngay trong Zalo" : "Open documents (PDF/TXT/HTML) in app";
            String docNote = vietnamese
                ? "Xem nhanh tệp PDF, văn bản thuần và HTML an toàn bằng trình xem tích hợp mà không cần app ngoài"
                : "Opens PDF, plain text, and sanitized HTML attachments inside KazeXor's built-in viewer";
            View docRow = ZaloUi.toggleRow(list, context, docLabel, "my_documents",
                prefs.getBoolean(ZaxorPrefs.OPEN_DOCUMENTS_IN_APP, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.OPEN_DOCUMENTS_IN_APP, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(docRow), docLabel, docNote, darkMode);
            SettingsSearch.tagKeywords(docRow, "pdf document viewer txt html in app mo tai lieu");
        }
        if ((features3 & FEATURE3_SEND_LONG_TEXT_AS_FILE) != 0) {
            String longLabel = vietnamese ? "Nới giới hạn ký tự & gửi văn bản dài thành .TXT" : "Expand composer limit & send long text as .txt";
            String longNote = vietnamese
                ? "Mở rộng giới hạn nhập liệu lên 100.000 ký tự và tự động đóng gói tin nhắn quá dài thành tệp .txt"
                : "Raises composer limit to 100,000 characters and exports oversized messages as .txt files";
            View longRow = ZaloUi.toggleRow(list, context, longLabel, "edit",
                prefs.getBoolean(ZaxorPrefs.SEND_LONG_TEXT_AS_FILE, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SEND_LONG_TEXT_AS_FILE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(longRow), longLabel, longNote, darkMode);
            SettingsSearch.tagKeywords(longRow, "long text file txt limit composer van ban dai");
        }
        if ((features3 & FEATURE3_HIGHLIGHT_CHATS) != 0) {
            String hlLabel = vietnamese ? "Đánh dấu nổi bật hội thoại (Aurora)" : "Highlight chats (Aurora)";
            String hlNote = vietnamese
                ? "Nhấn giữ hội thoại trong danh sách để tô viền & nền nổi bật Aurora cho các cuộc trò chuyện quan trọng"
                : "Long-press any conversation to toggle an Aurora accent border & tint for priority threads";
            View hlRow = ZaloUi.toggleRow(list, context, hlLabel, "star",
                prefs.getBoolean(ZaxorPrefs.CHAT_HIGHLIGHT_ENABLED, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CHAT_HIGHLIGHT_ENABLED, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hlRow), hlLabel, hlNote, darkMode);
            SettingsSearch.tagKeywords(hlRow, "highlight chat star danh dau noi bat hoi thoai");
        }
        if ((features3 & FEATURE3_FAKE_GROUP_ROLE) != 0) {
            int curRole = app.zaxor.extension.zalo.chat.FakeGroupRoleController.getMode(context);
            String[] roleNames = vietnamese
                ? new String[] { "Mặc định (Vai trò thật)", "Trưởng nhóm (Local)", "Phó nhóm (Local)" }
                : new String[] { "Default (Real role)", "Group Owner (Local)", "Group Admin (Local)" };
            String roleLabel = vietnamese ? "Giả lập vai trò nhóm (Local UI)" : "Group role display override (Local)";
            View roleRow = ZaloUi.row(context, roleLabel, ZaloUi.zdsIcon(context, "shield", darkMode), true, darkMode, null);
            ZaloUi.setRowNote(ZaloUi.rowTitle(roleRow), roleLabel, roleNames[curRole], darkMode);
            roleRow.setOnClickListener(v -> {
                int next = (app.zaxor.extension.zalo.chat.FakeGroupRoleController.getMode(context) + 1) % 3;
                prefs.edit().putInt(ZaxorPrefs.FAKE_GROUP_ROLE_MODE, next).apply();
                ZaloUi.setRowNote(ZaloUi.rowTitle(roleRow), roleLabel, roleNames[next], darkMode);
            });
            list.addView(roleRow);
            SettingsSearch.tagKeywords(roleRow, "fake group role admin owner truong nhom pho nhom");
        }
        if ((features2 & FEATURE2_MESSAGE_BOOKMARKS) != 0) {
            addMessageBookmarksRows(list, context, prefs, darkMode, vietnamese);
        }
        if ((features2 & FEATURE2_CONTACT_NOTES) != 0) {
            addContactNotesRows(list, context, prefs, darkMode, vietnamese);
        }
        if ((features2 & FEATURE2_OFFLINE_CHAT_EXPORTER) != 0) {
            String expLabel = vietnamese ? "Xuất lịch sử đoạn chat (HTML / TXT / ZIP ảnh)" : "Offline chat history exporter (HTML / TXT / ZIP)";
            String expNote = vietnamese
                ? "Xuất lịch sử trò chuyện ngoại tuyến ra HTML, TXT hoặc gói .ZIP kèm ảnh cục bộ trong Tùy chọn chat & menu nhấn giữ hội thoại"
                : "Exports offline HTML, TXT, or .ZIP archives with cached local photos from Chat Info and Conversation long-press menu";
            View expRow = ZaloUi.toggleRow(list, context, expLabel, "my_documents",
                prefs.getBoolean(ZaxorPrefs.OFFLINE_CHAT_EXPORTER, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.OFFLINE_CHAT_EXPORTER, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(expRow), expLabel, expNote, darkMode);
            SettingsSearch.tagKeywords(expRow, "export chat history html txt zip photos media offline xuat lich su tro chuyen anh");
        }
        if ((features2 & FEATURE2_CONFIRM_SEND_GUARD) != 0) {
            LinearLayout guardGroup = ZaloUi.linkedRows(list, context, darkMode);
            String guardLabel = vietnamese ? "Chốt chặn chống gửi nhầm nhóm" : "Confirm send guard (Protected chats)";
            String guardNote = vietnamese
                ? "Vào Tùy chọn (⋮) hoặc nhấn giữ bất kỳ hội thoại nào để bật hỏi xác nhận trước khi gửi tin nhắn"
                : "Mark sensitive chats in Chat Info or Conversation menu to require confirmation before sending";
            View guardRow = ZaloUi.row(context, guardLabel, ZaloUi.zdsIcon(context, "shield", darkMode), true, darkMode, null);
            Runnable refreshGuardSub = () -> {
                int count = app.zaxor.extension.zalo.chat.ConfirmSendGuard.guardedChats(context).size();
                String sub = count > 0
                    ? (vietnamese ? "Đang bảo vệ " + count + " hội thoại — chạm để quản lý" : "Guarding " + count + " chats — tap to manage")
                    : guardNote;
                ZaloUi.setRowNote(ZaloUi.rowTitle(guardRow), guardLabel, sub, darkMode);
            };
            refreshGuardSub.run();
            guardRow.setOnClickListener(v -> app.zaxor.extension.zalo.chat.ConfirmSendGuard.showGuardedChatsDialog(
                context, darkMode, vietnamese, refreshGuardSub));
            SettingsSearch.tagKeywords(guardRow, "confirm send guard protect group chong gui nham xac nhan");
            guardGroup.addView(guardRow);

            String mediaGuardLabel = vietnamese ? "Bảo vệ cả Ảnh, Tệp & Tin nhắn thoại" : "Also guard photos, files & voice notes";
            String mediaGuardNote = vietnamese
                ? "Hỏi xác nhận luôn khi gửi ảnh, video, tệp đính kèm hoặc thả nút ghi âm vào hội thoại đã bật chốt"
                : "Prompt confirmation before sending gallery/camera media, files, or voice messages in protected chats";
            View mediaGuardRow = ZaloUi.toggleRow(guardGroup, context, mediaGuardLabel, "photo",
                prefs.getBoolean(ZaxorPrefs.SEND_GUARD_MEDIA_VOICE, true), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SEND_GUARD_MEDIA_VOICE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(mediaGuardRow), mediaGuardLabel, mediaGuardNote, darkMode);
            SettingsSearch.tagKeywords(mediaGuardRow, "confirm media file voice guard chong gui nham anh tep ghi am");
        }
        if ((features2 & FEATURE2_LOCAL_MESSAGE_REMINDERS) != 0) {
            LinearLayout remGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean remOn = prefs.getBoolean(ZaxorPrefs.LOCAL_MESSAGE_REMINDERS, false);
            String remLabel = vietnamese ? "Hẹn lịch nhắc gửi tin & Thẻ mẫu nhanh" : "Local message reminders & Quick templates";
            String remNote = vietnamese
                ? "Đặt giờ nhắc kèm thẻ mẫu tin nhanh (có thể tự lưu thêm mẫu riêng) — chạm thông báo để tự điền vào khung chat"
                : "Schedule per-chat local reminders with reusable quick template cards that auto-fill the composer on tap";
            View[] remChild = new View[1];
            View remMaster = ZaloUi.toggleRow(remGroup, context, remLabel, "calendar", remOn, darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.LOCAL_MESSAGE_REMINDERS, checked).apply();
                    if (remChild[0] != null) ZaloUi.setChildRowVisible(list, remChild[0], checked, true);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(remMaster), remLabel, remNote, darkMode);
            SettingsSearch.tagKeywords(remMaster, "reminder schedule draft template cards prefill hen gio nhac gui tin mau tin nhanh");

            String remVaultLabel = vietnamese ? "Quản lý lịch nhắc gửi tin" : "Manage scheduled reminders";
            View remVaultRow = ZaloUi.row(context, remVaultLabel, ZaloUi.zdsIcon(context, "calendar", darkMode), true, darkMode, null);
            Runnable refreshRemSub = () -> {
                int pending = app.zaxor.extension.zalo.chat.MessageReminders.totalPendingCount(context);
                String sub = pending > 0
                    ? (vietnamese ? "Đang chờ nhắc " + pending + " tin nhắn — chạm để xem" : pending + " pending reminder(s) — tap to manage")
                    : (vietnamese ? "Xem, chép nhanh, hoãn +15 phút hoặc xóa lịch nhắc" : "View, copy, snooze +15m, or delete reminders");
                ZaloUi.setRowNote(ZaloUi.rowTitle(remVaultRow), remVaultLabel, sub, darkMode);
            };
            refreshRemSub.run();
            app.zaxor.extension.zalo.chat.MessageReminders.warmPendingCountAsync(context, refreshRemSub);
            remVaultRow.setOnClickListener(v -> app.zaxor.extension.zalo.chat.MessageReminders.showVaultPage(
                context, darkMode, vietnamese, refreshRemSub));
            SettingsSearch.tagKeywords(remVaultRow, "reminder vault manage lich nhac gui tin");
            remGroup.addView(remVaultRow);
            remChild[0] = remVaultRow;
            remVaultRow.setVisibility(remOn ? View.VISIBLE : View.GONE);
        }
        if ((features2 & FEATURE2_MEDIA_INFO) != 0) {
            LinearLayout miGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean miOn = prefs.getBoolean(ZaxorPrefs.MEDIA_INFO_ENABLED, false);
            String miLabel = vietnamese ? "Thông tin dung lượng & độ phân giải Media" : "Media size & resolution info";
            String miNote = vietnamese
                ? "Xem dung lượng thật, độ phân giải (MP), bitrate, EXIF/GPS và kiểm tra ảnh Gốc/HD từ menu tin nhắn"
                : "Inspect real file size, pixel dimensions, bitrate, EXIF/GPS, and Original/HD quality from message menu";
            View[] miChild = new View[1];
            View miMaster = ZaloUi.toggleRow(miGroup, context, miLabel, "info_circle", miOn, darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.MEDIA_INFO_ENABLED, checked).apply();
                    if (miChild[0] != null) ZaloUi.setChildRowVisible(list, miChild[0], checked, true);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(miMaster), miLabel, miNote, darkMode);
            SettingsSearch.tagKeywords(miMaster, "media info size resolution megapixel exif original hd dung luong do phan giai");

            String badgeLabel = vietnamese ? "Hiện huy hiệu thông số trong trình xem ảnh" : "Show live info badge in full-screen viewer";
            View badgeRow = ZaloUi.toggleRow(miGroup, context, badgeLabel, "photo",
                prefs.getBoolean(ZaxorPrefs.MEDIA_INFO_VIEWER_BADGE, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.MEDIA_INFO_VIEWER_BADGE, checked).apply());
            SettingsSearch.tagKeywords(badgeRow, "media info badge viewer huy hieu thong so trinh xem anh");
            miChild[0] = badgeRow;
            badgeRow.setVisibility(miOn ? View.VISIBLE : View.GONE);
        }
        if ((features3 & FEATURE3_PHISHING_LINK_GUARD) != 0) {
            LinearLayout pgGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean pgOn = prefs.getBoolean(ZaxorPrefs.PHISHING_LINK_GUARD, true);
            String pgLabel = vietnamese ? "Khiên chống link lừa đảo & Punycode" : "Phishing & Punycode link guard";
            String pgNote = vietnamese
                ? "Cảnh báo trước khi mở link giả mạo Ngân hàng / VNeID / Zalo, tên miền Punycode (xn--), dấu '@', link tải trực tiếp .apk"
                : "Warns before opening Punycode/IDN homoglyphs, '@' spoofs, direct .apk downloads, and bank/gov lookalikes";
            View[] pgChild = new View[1];
            View pgMaster = ZaloUi.toggleRow(pgGroup, context, pgLabel, "shield", pgOn, darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.PHISHING_LINK_GUARD, checked).apply();
                    if (pgChild[0] != null) ZaloUi.setChildRowVisible(list, pgChild[0], checked, true);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(pgMaster), pgLabel, pgNote, darkMode);
            SettingsSearch.tagKeywords(pgMaster, "phishing punycode scam link guard apk vneid bank lua dao canh bao lien ket");

            String unshortLabel = vietnamese ? "Giải mã xem trước link rút gọn (bit.ly, bom.so...)" : "Preview shortened URLs (bit.ly, tinyurl...)";
            String unshortNote = vietnamese
                ? "Tự kiểm tra đích đến an toàn (HEAD-only, không tải trang) trước khi mở các link rút gọn"
                : "Safely resolves shortened link destinations (HEAD-only, SSRF-hardened) before opening";
            View unshortRow = ZaloUi.toggleRow(pgGroup, context, unshortLabel, "search",
                prefs.getBoolean(ZaxorPrefs.PHISHING_UNSHORTEN_PREVIEW, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.PHISHING_UNSHORTEN_PREVIEW, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(unshortRow), unshortLabel, unshortNote, darkMode);
            SettingsSearch.tagKeywords(unshortRow, "shortener bitly tinyurl unshorten preview link rut gon giai ma");
            pgChild[0] = unshortRow;
            unshortRow.setVisibility(pgOn ? View.VISIBLE : View.GONE);
        }
        if ((features3 & FEATURE3_CHAT_ENTITY_EXTRACTOR) != 0) {
            String eeLabel = vietnamese ? "Trích xuất STK · SĐT · Link · Mã vận đơn" : "Chat entity extractor (Bank · Phone · Links · Tracking)";
            String eeNote = vietnamese
                ? "Thêm nút quét cục bộ tin nhắn trong Tùy chọn (⋮) và menu hội thoại để gom & sao chép nhanh STK ngân hàng, SĐT, link và mã vận đơn"
                : "Adds 1-tap offline scanner in Chat Info & Conversation menu to extract & copy bank accounts, phones, links, and courier tracking codes";
            View eeRow = ZaloUi.toggleRow(list, context, eeLabel, "search",
                prefs.getBoolean(ZaxorPrefs.CHAT_ENTITY_EXTRACTOR, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CHAT_ENTITY_EXTRACTOR, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(eeRow), eeLabel, eeNote, darkMode);
            SettingsSearch.tagKeywords(eeRow, "extract entity stk bank phone link tracking spx ghn ghtk trich xuat so tai khoan sdt van don");
        }
        if ((features3 & FEATURE3_IMAGE_OCR) != 0) {
            LinearLayout ocrGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean ocrOn = prefs.getBoolean(ZaxorPrefs.IMAGE_OCR_ENABLED, false);
            String ocrLabel = vietnamese ? "Trích xuất chữ & VietQR từ ảnh (OCR cục bộ)" : "On-device image OCR & VietQR decoder";
            String ocrNote = vietnamese
                ? "Thêm nút \"Trích xuất chữ (OCR)\" khi nhấn giữ ảnh để chép văn bản hoặc giải mã nhanh mã VietQR chuyển khoản ngay trên máy"
                : "Adds \"Extract text (OCR)\" to photo menus to copy image text or decode VietQR banking codes locally with Google Lens fallback";
            View[] ocrChild = new View[1];
            View ocrMaster = ZaloUi.toggleRow(ocrGroup, context, ocrLabel, "photo", ocrOn, darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.IMAGE_OCR_ENABLED, checked).apply();
                    if (ocrChild[0] != null) ZaloUi.setChildRowVisible(list, ocrChild[0], checked, true);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(ocrMaster), ocrLabel, ocrNote, darkMode);
            SettingsSearch.tagKeywords(ocrMaster, "ocr image text scan qr vietqr lens trich xuat chu anh quet ma");

            String pillLabel = vietnamese ? "Hiện nút OCR nổi khi xem ảnh toàn màn hình" : "Show quick OCR button in full-screen image viewer";
            View pillRow = ZaloUi.toggleRow(ocrGroup, context, pillLabel, "full_view",
                prefs.getBoolean(ZaxorPrefs.IMAGE_OCR_VIEWER_BUTTON, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.IMAGE_OCR_VIEWER_BUTTON, checked).apply());
            SettingsSearch.tagKeywords(pillRow, "ocr button viewer image pill nut ocr xem anh");
            ocrChild[0] = pillRow;
            pillRow.setVisibility(ocrOn ? View.VISIBLE : View.GONE);
        }
        if ((features2 & FEATURE2_CHAT_FOCUS_READER) != 0) {
            LinearLayout frGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean frOn = prefs.getBoolean(ZaxorPrefs.CHAT_FOCUS_READER, false);
            String frLabel = vietnamese ? "Đọc tập trung & Nhảy nhanh trong chat" : "Chat focus reader & quick-jump";
            String frNote = vietnamese
                ? "Thêm cụm nút nổi gọn để ẩn khung nhập liệu khi đọc tin dài và nhảy nhanh lên đầu / xuống cuối đoạn chat"
                : "Floating compact pill in Chat to hide the composer for distraction-free reading and jump top/bottom";
            View[] frChildren = new View[2];
            View frMaster = ZaloUi.toggleRow(frGroup, context, frLabel, "chat", frOn, darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.CHAT_FOCUS_READER, checked).apply();
                    for (View c : frChildren) {
                        if (c != null) ZaloUi.setChildRowVisible(list, c, checked, true);
                    }
                    app.zaxor.extension.zalo.ui.ChatFocusReader.refreshAll();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(frMaster), frLabel, frNote, darkMode);
            SettingsSearch.tagKeywords(frMaster, "focus reader quick jump scroll top bottom doc tap trung nhay nhanh");

            frChildren[0] = ZaloUi.toggleRow(frGroup, context,
                vietnamese ? "Hiện nút nhảy nhanh Lên / Xuống (↑ ↓)" : "Show Quick-Jump Up / Down buttons (↑ ↓)", "arrow_up",
                prefs.getBoolean(ZaxorPrefs.CHAT_QUICK_JUMP, false), darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.CHAT_QUICK_JUMP, checked).apply();
                    app.zaxor.extension.zalo.ui.ChatFocusReader.refreshAll();
                });
            SettingsSearch.tagKeywords(frChildren[0], "quick jump scroll top bottom nhay nhanh len xuong");
            frChildren[1] = ZaloUi.toggleRow(frGroup, context,
                vietnamese ? "Ẩn luôn thanh tiêu đề trên cùng khi đọc tập trung" : "Also hide top chat header in Focus Reader", "eye_close",
                prefs.getBoolean(ZaxorPrefs.CHAT_FOCUS_HIDE_HEADER, false), darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.CHAT_FOCUS_HIDE_HEADER, checked).apply();
                    app.zaxor.extension.zalo.ui.ChatFocusReader.refreshAll();
                });
            SettingsSearch.tagKeywords(frChildren[1], "focus reader hide header actionbar an thanh tieu de");
            for (View c : frChildren) c.setVisibility(frOn ? View.VISIBLE : View.GONE);
        }
        if ((features2 & FEATURE2_SAVE_STICKER_GIF) != 0) {
            String stkLabel = vietnamese ? "Tải Sticker & GIF ra thư viện máy" : "Save stickers & GIFs to gallery";
            String stkNote = vietnamese
                ? "Thêm nút \"Lưu Sticker / GIF\" khi nhấn giữ vào sticker hoặc ảnh động trong khung chat (lưu vào Pictures/ZaloStickers)"
                : "Adds \"Save Sticker / GIF\" to the message long-press menu (exports to Pictures/ZaloStickers)";
            View stkRow = ZaloUi.toggleRow(list, context, stkLabel, "photo",
                prefs.getBoolean(ZaxorPrefs.SAVE_STICKER_GIF, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SAVE_STICKER_GIF, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(stkRow), stkLabel, stkNote, darkMode);
            SettingsSearch.tagKeywords(stkRow, "save sticker gif png webp download luu nhan dan anh dong");
        }
        if ((features2 & FEATURE2_CONFIRM_UNFRIEND_LEAVE) != 0) {
            String lbl = vietnamese ? "Hỏi xác nhận trước khi hủy kết bạn / rời nhóm" : "Confirm before unfriend or leave group";
            String note = vietnamese
                ? "Yêu cầu bấm xác nhận 2 lần khi thực hiện thao tác hủy kết bạn, rời nhóm hoặc xóa lịch sử trò chuyện"
                : "Requires two-tap confirmation before unfriend, leave group, or chat wipe actions";
            View row = ZaloUi.toggleRow(list, context, lbl, "shield",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "confirm unfriend leave group xac nhan huy ket ban roi nhom");
        }
        if ((features2 & FEATURE2_AUTO_SAVE_CHAT_DRAFTS) != 0) {
            String lbl = vietnamese ? "Tự lưu bản nháp khung soạn tin cục bộ" : "Auto-save chat drafts locally";
            String note = vietnamese
                ? "Tự động lưu tạm nội dung đang gõ dở khi rời đoạn chat và khôi phục khi mở lại (100% trên máy)"
                : "Automatically caches unsent composer drafts locally on pause and restores them on return";
            View row = ZaloUi.toggleRow(list, context, lbl, "edit_text",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_AUTO_SAVE_DRAFTS, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_AUTO_SAVE_DRAFTS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "drafts auto save ban nhap soan tin");
        }
        if ((features2 & FEATURE2_CLEAN_TEXT_QUICK_COPY) != 0) {
            String lbl = vietnamese ? "Sao chép văn bản sạch (xóa ký tự ẩn)" : "Clean text quick copy";
            String note = vietnamese
                ? "Loại bỏ ký tự ẩn theo dõi zero-width và dòng trống thừa khi sao chép tin nhắn"
                : "Strips zero-width tracking characters and redundant blank lines when copying chat text";
            View row = ZaloUi.toggleRow(list, context, lbl, "copy",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_CLEAN_TEXT_COPY, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_CLEAN_TEXT_COPY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "clean copy text zero width sao chep sach");
        }
        if ((features2 & FEATURE2_QUICK_JUMP_PINNED) != 0) {
            String lbl = vietnamese ? "Nhảy nhanh tin nhắn đã ghim" : "Quick jump pinned messages";
            String note = vietnamese
                ? "Tối ưu thanh ghim đầu đoạn chat để chuyển nhanh tới các tin nhắn quan trọng đã ghim"
                : "Enhances the pinned-message banner for fast jumps to pinned thread messages";
            View row = ZaloUi.toggleRow(list, context, lbl, "pin",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_QUICK_JUMP_PINNED, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_QUICK_JUMP_PINNED, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "pinned messages quick jump ghim tin nhan");
        }
        if ((features2 & FEATURE2_COMPACT_STICKER_BAR) != 0) {
            String lbl = vietnamese ? "Thu gọn thanh gợi ý Sticker & GIF" : "Compact sticker picker bar";
            String note = vietnamese
                ? "Giới hạn chiều cao thanh gợi ý nhãn dán để nhường thêm không gian đọc hội thoại"
                : "Caps oversized sticker suggestion strip height to preserve chat reading space";
            View row = ZaloUi.toggleRow(list, context, lbl, "chat",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_COMPACT_STICKER_BAR, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_COMPACT_STICKER_BAR, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "compact sticker bar thu gon thanh nhan dan");
        }
        if ((features2 & FEATURE2_CALL_NETWORK_HUD) != 0) {
            String lbl = vietnamese ? "Hiển thị chỉ báo mạng khi gọi (HUD)" : "Call network quality HUD";
            String note = vietnamese
                ? "Hiện nhãn nhỏ gọn báo Wi-Fi / 4G-5G và chất lượng băng thông ngay trên màn hình cuộc gọi"
                : "Displays a compact Wi-Fi / 4G-5G link quality pill on VoIP call screens (100% non-root)";
            View row = ZaloUi.toggleRow(list, context, lbl, "call",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_CALL_NETWORK_HUD, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_CALL_NETWORK_HUD, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "call network hud wifi 5g chat luong mang cuoc goi");
        }
        if ((features & FEATURE_CHAT_MEDIA_CACHE_BREAKDOWN) != 0) {
            LinearLayout cacheGroup = ZaloUi.linkedRows(list, context, darkMode);
            String lbl = vietnamese ? "Phân tích dung lượng bộ nhớ đệm media" : "Chat media cache breakdown";
            String note = vietnamese
                ? "Bấm để xem nhanh dung lượng Ảnh / Video / Thoại / Sticker trong bộ nhớ đệm riêng của Zalo"
                : "Inspect categorized Images / Videos / Voice / Stickers size inside Zalo's private cache";
            View row = ZaloUi.toggleRow(cacheGroup, context, lbl, "storage",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_CACHE_BREAKDOWN, false), darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_CACHE_BREAKDOWN, checked).apply();
                    if (checked) {
                        String summary = app.zaxor.extension.zalo.chat.WaveVZaloSuite.formatCacheSummary(context, vietnamese);
                        Toast.makeText(context, summary, Toast.LENGTH_LONG).show();
                    }
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "cache breakdown storage media bo nho dem dung luong");

            String janitorTitle = vietnamese ? "Tự động dọn bộ nhớ đệm media theo lịch" : "Auto media cache janitor";
            View janitorRow = ZaloUi.row(context, janitorTitle, ZaloUi.zdsIcon(context, "delete", darkMode),
                true, darkMode, null);
            TextView janitorLabel = ZaloUi.rowTitle(janitorRow);
            Runnable refreshJanitor = () -> {
                int days = app.zaxor.extension.zalo.chat.AutoCacheJanitor.retentionDays(context);
                String sub = days <= 0
                    ? (vietnamese ? "Đang tắt • Chạm để đặt lịch 30/60/90 ngày hoặc quét dọn ngay (an toàn, không xóa tin nhắn/vault)"
                        : "Off • Tap to schedule 30/60/90-day cleanup or dry-run now (never touches DB/vault)")
                    : (vietnamese ? "Tự dọn tệp đệm cũ hơn " + days + " ngày • Chạm để thay đổi hoặc dọn ngay"
                        : "Auto-clean cache older than " + days + " days • Tap to change or clean now");
                ZaloUi.setRowNote(janitorLabel, janitorTitle, sub, darkMode);
            };
            refreshJanitor.run();
            janitorRow.setOnClickListener(v ->
                app.zaxor.extension.zalo.chat.AutoCacheJanitor.showJanitorDialog(context, darkMode, vietnamese, refreshJanitor));
            SettingsSearch.tagKeywords(janitorRow, "auto cache janitor clean storage 30 60 90 days tu dong don bo nho dem rac");
            cacheGroup.addView(janitorRow);
        }
        if ((features & FEATURE_HIGH_CONTRAST_TIMESTAMPS) != 0) {
            String lbl = vietnamese ? "Tăng độ tương phản mốc thời gian chat" : "High-contrast chat timestamps";
            String note = vietnamese
                ? "Tăng độ sắc nét chuẩn WCAG AA cho mốc giờ và ngày trong cuộc trò chuyện"
                : "Boosts chat timestamp and date divider readability to WCAG AA contrast";
            View row = ZaloUi.toggleRow(list, context, lbl, "eye",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_HIGH_CONTRAST_TIMESTAMPS, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_HIGH_CONTRAST_TIMESTAMPS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "high contrast timestamps tuong phan moc thoi gian");
        }
        if ((features3 & FEATURE3_CHAT_HEADS) != 0) {
            LinearLayout miniChatGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean legacyOn = ZaxorPrefs.rawBool(context, ZaxorPrefs.USE_LEGACY_MINI_CHAT,
                app.zaxor.extension.zalo.chat.ChatHeadAction.DEFAULT_USE_LEGACY_MINI_CHAT);
            View[] boundsChild = { null };
            String legacyLbl = vietnamese
                ? "Dùng bong bóng Mini Chat kiểu cũ (thay Android Bubble)"
                : "Legacy Zalo Mini Chat heads (instead of Android Bubbles)";
            String legacyNote = vietnamese
                ? "Bật để khôi phục bong bóng Mini Chat của Zalo; tắt và khởi động lại để dùng Bong bóng chat gốc của Android"
                : "On restores Zalo's floating Mini Chat; turn off and restart to use native Android Bubbles";
            View legacyRow = ZaloUi.toggleRow(miniChatGroup, context, legacyLbl, "chat",
                legacyOn, darkMode, (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.USE_LEGACY_MINI_CHAT, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.USE_LEGACY_MINI_CHAT, checked);
                    if (boundsChild[0] != null) {
                        ZaloUi.setChildRowVisible(list, boundsChild[0], checked, true);
                    }
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(legacyRow), legacyLbl, legacyNote, darkMode);
            SettingsSearch.tagKeywords(legacyRow, "mini chat bubble android bong bong cu moi chat heads khoi phuc");
            if ((features & FEATURE_MINICHAT_BOUNDS_GUARD) != 0) {
                String lbl = vietnamese ? "Chống lệch bong bóng Mini Chat khi xoay màn hình" : "Mini Chat rotation & bounds guard";
                String note = vietnamese
                    ? "Tự khóa tọa độ bong bóng Mini Chat trong màn hình sau khi xoay ngang/dọc và dọn sạch khi gỡ cửa sổ"
                    : "Clamps floating Mini Chat coordinates inside active display bounds on rotation and cleans state on detach";
                boundsChild[0] = ZaloUi.toggleRow(miniChatGroup, context, lbl, "chat",
                    prefs.getBoolean(ZaxorPrefs.WAVE_V_MINICHAT_BOUNDS_GUARD, true), darkMode,
                    (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_MINICHAT_BOUNDS_GUARD, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(boundsChild[0]), lbl, note, darkMode);
                SettingsSearch.tagKeywords(boundsChild[0], "mini chat bounds rotation guard bong bong xoay man hinh");
                boundsChild[0].setVisibility(legacyOn ? View.VISIBLE : View.GONE);
            }
            String autoBubbleLbl = vietnamese
                ? "Tự động mở bong bóng chat khi có tin nhắn mới"
                : "Auto-open chat bubbles on incoming messages";
            String autoBubbleNote = vietnamese
                ? "Tự bung bong bóng chat (Android Bubbles) khi có tin nhắn đến thay vì chỉ hiện thông báo nổi. Tôn trọng quyền thông báo/bong bóng của Android và tự tắt với đoạn chat đã khóa (tắt mục Mini Chat kiểu cũ ở trên để dùng Android Bubbles)"
                : "Automatically expands incoming message notifications into Android Chat Bubbles instead of floating banners only. Respects Android bubble/notification permissions and locked-chat privacy (turn off Legacy Mini Chat above to use native Android Bubbles)";
            View autoBubbleRow = ZaloUi.toggleRow(miniChatGroup, context, autoBubbleLbl, "chat",
                ZaxorPrefs.rawBool(context, ZaxorPrefs.AUTO_EXPAND_INCOMING_BUBBLES,
                    app.zaxor.extension.zalo.chat.ChatHeadAction.DEFAULT_AUTO_EXPAND_INCOMING_BUBBLES),
                darkMode, (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.AUTO_EXPAND_INCOMING_BUBBLES, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(autoBubbleRow), autoBubbleLbl, autoBubbleNote, darkMode);
            SettingsSearch.tagKeywords(autoBubbleRow, "auto expand incoming chat bubble tu dong mo bong bong tin nhan moi android");
        }
        if ((features3 & FEATURE3_CHAT_PEEK_PREVIEW) != 0) {
            String peekLabel = vietnamese ? "Xem nhanh tin nhắn không báo 'Đã xem' (Peek)" : "Peek & Pop read-only chat preview";
            String peekNote = vietnamese
                ? "Thêm mục 'Xem nhanh (không báo đã xem)' khi nhấn giữ hội thoại để đọc 25 tin gần nhất trực tiếp từ bộ nhớ đệm mà không mở chat"
                : "Adds 'Peek preview (no Seen)' to conversation long-press menus to read the last 25 cached messages silently";
            View peekRow = ZaloUi.toggleRow(list, context, peekLabel, "eye",
                prefs.getBoolean(ZaxorPrefs.CHAT_PEEK_PREVIEW, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CHAT_PEEK_PREVIEW, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(peekRow), peekLabel, peekNote, darkMode);
            SettingsSearch.tagKeywords(peekRow, "peek pop preview silent read only xem nhanh khong bao da xem");

            String digestLabel = vietnamese
                ? "Tóm tắt tin chưa đọc ẩn danh (0 báo Đã xem)"
                : "Stealth Unread Digest (Zero Seen Receipts)";
            View digestRow = ZaloUi.row(context, digestLabel, ZaloUi.zdsIcon(context, "unhide", darkMode), true, darkMode, null);
            digestRow.setOnClickListener(v -> app.zaxor.extension.zalo.chat.StealthUnreadDigest.show(context, darkMode, vietnamese));
            list.addView(digestRow);
            SettingsSearch.tagKeywords(digestRow, "stealth unread digest tom tat tin chua doc an danh xem trom khong bao da xem");
        }
        if ((features3 & FEATURE3_PROTECTED_CHAT_FREEDOM) != 0) {
            String freedomLabel = vietnamese ? "Cho phép chụp màn hình & sao chép trong chat bảo vệ" : "Protected chat capture & copy freedom";
            String freedomNote = vietnamese
                ? "Tùy chọn: gỡ khóa FLAG_SECURE trong màn hình chat & trình xem ảnh (vẫn giữ nguyên bảo mật ở màn hình PIN, mật khẩu và thanh toán)"
                : "Opt-in: lifts FLAG_SECURE in chat & media viewers while strictly preserving passcode, PIN, and payment protection";
            View freedomRow = ZaloUi.toggleRow(list, context, freedomLabel, "shield",
                prefs.getBoolean(ZaxorPrefs.PROTECTED_CHAT_FREEDOM, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.PROTECTED_CHAT_FREEDOM, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(freedomRow), freedomLabel, freedomNote, darkMode);
            SettingsSearch.tagKeywords(freedomRow, "protected chat screenshot copy forward flag secure chup man hinh sao chep bao ve");
        }
        if ((features3 & FEATURE3_SHARE_SHEET_PINNED) != 0) {
            LinearLayout sharePinGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean sharePinOn = prefs.getBoolean(ZaxorPrefs.SHARE_SHEET_PINNED_ENABLED, false);
            View[] shareCloudChild = { null };
            String sharePinLabel = vietnamese ? "Ghim hội thoại lên đầu bảng Chia sẻ / Chuyển tiếp" : "Pin favorite chats in Share & Forward sheet";
            String sharePinNote = vietnamese
                ? "Đưa các hội thoại bạn chọn (từ menu nhấn giữ hội thoại) lên đầu bảng Chia sẻ & Chuyển tiếp tin nhắn"
                : "Hoists your pinned chats (set from conversation long-press menu) to the top of Zalo's Share & Forward picker";
            View sharePinRow = ZaloUi.toggleRow(sharePinGroup, context, sharePinLabel, "pin", sharePinOn, darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.SHARE_SHEET_PINNED_ENABLED, checked).apply();
                    if (shareCloudChild[0] != null) ZaloUi.setChildRowVisible(list, shareCloudChild[0], checked, true);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(sharePinRow), sharePinLabel, sharePinNote, darkMode);
            SettingsSearch.tagKeywords(sharePinRow, "share forward sheet pin favorite cloud chia se chuyen tiep ghim");

            String cloudPinLabel = vietnamese ? "Tự động ghim Cloud của tôi lên đầu bảng Chia sẻ" : "Auto-pin My Cloud at top of Share sheet";
            shareCloudChild[0] = ZaloUi.toggleRow(sharePinGroup, context, cloudPinLabel, "pin",
                prefs.getBoolean(ZaxorPrefs.SHARE_SHEET_PIN_MY_CLOUD, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SHARE_SHEET_PIN_MY_CLOUD, checked).apply());
            shareCloudChild[0].setVisibility(sharePinOn ? View.VISIBLE : View.GONE);
            SettingsSearch.tagKeywords(shareCloudChild[0], "share pin my cloud dam may cua toi");
        }
        if ((features3 & FEATURE3_HIDE_QUICK_MEDIA_BUTTONS) != 0) {
            String mediaBtnLabel = vietnamese ? "Ẩn nút tim & chia sẻ nhanh cạnh ảnh/video" : "Hide quick heart & share buttons beside media";
            String mediaBtnNote = vietnamese
                ? "Ẩn 2 nút thả tim nhanh và nút chuyển tiếp nổi cạnh ảnh/video/file trong khung chat (vẫn nhấn giữ tin nhắn thao tác bình thường)"
                : "Hides floating quick-forward and quick-heart buttons beside chat media bubbles (long-press actions stay intact)";
            View mediaBtnRow = ZaloUi.toggleRow(list, context, mediaBtnLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_QUICK_MEDIA_BUTTONS, false), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_QUICK_MEDIA_BUTTONS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(mediaBtnRow), mediaBtnLabel, mediaBtnNote, darkMode);
            SettingsSearch.tagKeywords(mediaBtnRow, "hide quick media heart forward share buttons an nut tim chia se chuyen tiep anh video");
        } else if ((features & FEATURE_MINICHAT_BOUNDS_GUARD) != 0) {
            String lbl = vietnamese ? "Chống lệch bong bóng Mini Chat khi xoay màn hình" : "Mini Chat rotation & bounds guard";
            String note = vietnamese
                ? "Tự khóa tọa độ bong bóng Mini Chat trong màn hình sau khi xoay ngang/dọc và dọn sạch khi gỡ cửa sổ"
                : "Clamps floating Mini Chat coordinates inside active display bounds on rotation and cleans state on detach";
            View row = ZaloUi.toggleRow(list, context, lbl, "chat",
                prefs.getBoolean(ZaxorPrefs.WAVE_V_MINICHAT_BOUNDS_GUARD, true), darkMode,
                (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WAVE_V_MINICHAT_BOUNDS_GUARD, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), lbl, note, darkMode);
            SettingsSearch.tagKeywords(row, "mini chat bounds rotation guard bong bong xoay man hinh");
        }
        if ((features & FEATURE_RICH_TEXT) != 0) {
            String richTextLabel = vietnamese ? "Thanh định dạng văn bản" : "Text formatting toolbar";
            String richTextNote = vietnamese ? "Hiện nút Aa trên thanh soạn tin" : "Shows the Aa button on the message bar";
            View richText = ZaloUi.toggleRow(list, context, richTextLabel, "edit_text",
                prefs.getBoolean(ZaxorPrefs.RICH_TEXT, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RICH_TEXT, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(richText), richTextLabel, richTextNote, darkMode);

            String calcLabel = vietnamese ? "Máy tính tiền VN nhanh trong ô chat" : "Inline VN money calculator";
            String calcNote = vietnamese
                ? "Gõ =150k*3+30k hoặc =1tr5/4 ngay trong ô chat để hiện kết quả 1 chạm & mở nhanh thẻ ảnh VietQR"
                : "Type =150k*3+30k or =1tr5/4 in the chat box for instant 1-tap result insertion & VietQR card";
            View calcRow = ZaloUi.toggleRow(list, context, calcLabel, "edit_text",
                prefs.getBoolean(ZaxorPrefs.INLINE_CHAT_CALC, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.INLINE_CHAT_CALC, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(calcRow), calcLabel, calcNote, darkMode);
            SettingsSearch.tagKeywords(calcRow, "may tinh tien vietqr inline calc chia tien =150k");

            String snipLabel = vietnamese ? "Mẫu trả lời nhanh (/stk, /dc, /baogia)" : "Quick Reply Slash Snippets (/bank, /addr)";
            String snipNote = vietnamese
                ? "Gõ /stk, /dc, /baogia hoặc lệnh tự tạo trong ô chat để chèn nhanh 1 chạm (hỗ trợ biến {ngay}, {gio}, {thu})"
                : "Type /bank, /addr, /quote or custom shortcuts in chat for 1-tap expansion ({ngay}, {gio}, {thu})";
            View snipRow = ZaloUi.toggleRow(list, context, snipLabel, "edit_text",
                prefs.getBoolean(ZaxorPrefs.SLASH_SNIPPETS_ENABLED, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SLASH_SNIPPETS_ENABLED, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(snipRow), snipLabel, snipNote, darkMode);
            SettingsSearch.tagKeywords(snipRow, "slash snippet quick reply mau tra loi nhanh /stk /dc /baogia /hen");

            String snipMgrLabel = vietnamese ? "Quản lý mẫu trả lời nhanh (/lenh)" : "Manage Quick Reply Slash Snippets";
            View snipMgrRow = ZaloUi.row(context, snipMgrLabel, ZaloUi.zdsIcon(context, "edit", darkMode), true, darkMode, null);
            snipMgrRow.setOnClickListener(v -> app.zaxor.extension.zalo.chat.ZaloSlashSnippetBar.showManagerDialog(context, darkMode, vietnamese));
            list.addView(snipMgrRow);
            SettingsSearch.tagKeywords(snipMgrRow, "slash snippet manager quan ly mau tra loi nhanh /stk /dc /baogia");
        }
        if ((features & FEATURE_READ_ONLY_CHATS) != 0) {
            String readOnlyLabel = vietnamese ? "Khóa chỉ đọc hội thoại" : "Read-only chats";
            String readOnlyNote = vietnamese
                ? "Nhấn giữ hội thoại trong danh sách để khóa/mở, chống nhắn & gọi nhầm"
                : "Long-press a conversation to lock/unlock it against accidental sends or calls";
            View readOnlyRow = ZaloUi.toggleRow(list, context, readOnlyLabel, "lock",
                prefs.getBoolean(ZaxorPrefs.READ_ONLY_CHATS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.READ_ONLY_CHATS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(readOnlyRow), readOnlyLabel, readOnlyNote, darkMode);
        }
        if ((features & FEATURE_MESSAGE_SHIELD) != 0) {
            LinearLayout shieldGroup = ZaloUi.linkedRows(list, context, darkMode);
            boolean shieldOn = prefs.getBoolean(ZaxorPrefs.MESSAGE_SHIELD, false);
            View[] shieldChildren = new View[6];
            String shieldLabel = vietnamese ? "Khiên che tin nhắn chống nhìn trộm" : "Message shield (privacy blur)";
            String shieldNote = vietnamese
                ? "Làm mờ danh sách tin nhắn và nội dung trò chuyện, thêm nút mắt ngay thanh tiêu đề chat, tùy chỉnh độ mờ & tự che lại khi mở app"
                : "Blurs inbox previews and chat bubbles with a 1-tap chat title-bar eye button, blur intensity & auto-resume shield";
            View shieldMaster = ZaloUi.toggleRow(shieldGroup, context, shieldLabel, "shield", shieldOn, darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD, checked).apply();
                    for (View child : shieldChildren) {
                        if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                    }
                    MessageShield.refreshAll();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(shieldMaster), shieldLabel, shieldNote, darkMode);
            SettingsSearch.tagKeywords(shieldMaster, "blur shield anti snooping privacy che mo nhin trom mat tieu de");

            shieldChildren[0] = ZaloUi.toggleRow(shieldGroup, context,
                vietnamese ? "Che danh sách Tin nhắn" : "Shield Messages list", "chat",
                prefs.getBoolean(ZaxorPrefs.MESSAGE_SHIELD_INBOX, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD_INBOX, checked).apply();
                    MessageShield.refreshAll();
                });
            shieldChildren[1] = ZaloUi.toggleRow(shieldGroup, context,
                vietnamese ? "Che nội dung khung trò chuyện" : "Shield chat conversation", "hide",
                prefs.getBoolean(ZaxorPrefs.MESSAGE_SHIELD_CHAT, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD_CHAT, checked).apply();
                    MessageShield.refreshAll();
                });
            String headerEyeLabel = vietnamese ? "Nút mắt che mờ trên thanh tiêu đề chat" : "Chat header blur eye button";
            String headerEyeNote = vietnamese
                ? "Đặt nút mắt bật/tắt nhanh ngay thanh tiêu đề đoạn chat giống nút Ẩn Đã xem (tự ẩn nút nổi góc dưới trong chat)"
                : "Places a 1-tap eye toggle in the chat title bar like Hide Seen (replaces floating pill inside chats)";
            shieldChildren[2] = ZaloUi.toggleRow(shieldGroup, context, headerEyeLabel, "unhide",
                prefs.getBoolean(ZaxorPrefs.MESSAGE_SHIELD_CHAT_HEADER, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD_CHAT_HEADER, checked).apply();
                    MessageShield.refreshAll();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(shieldChildren[2]), headerEyeLabel, headerEyeNote, darkMode);
            SettingsSearch.tagKeywords(shieldChildren[2], "eye header toolbar chat blur shield mat che mo tieu de");
            shieldChildren[3] = ZaloUi.toggleRow(shieldGroup, context,
                vietnamese ? "Hiện nút nổi bật/tắt khiên" : "Show floating shield pill", "full_view",
                prefs.getBoolean(ZaxorPrefs.MESSAGE_SHIELD_FAB, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD_FAB, checked).apply();
                    MessageShield.refreshAll();
                });
            shieldChildren[4] = ZaloUi.toggleRow(shieldGroup, context,
                vietnamese ? "Tự bật che mờ khi mở lại Zalo" : "Auto-blur whenever returning to Zalo", "lock",
                prefs.getBoolean(ZaxorPrefs.MESSAGE_SHIELD_AUTO_RESUME, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD_AUTO_RESUME, checked).apply());
            String blurTitle = vietnamese ? "Độ mờ khiên che" : "Blur intensity";
            View blurRow = ZaloUi.row(context, blurTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
            TextView blurLabel = ZaloUi.rowTitle(blurRow);
            Runnable updateBlurLabel = () -> {
                int dp = MessageShield.blurRadiusDp(context);
                String desc = dp <= MessageShield.BLUR_LIGHT_DP
                    ? (vietnamese ? "Nhẹ (8dp)" : "Light (8dp)")
                    : (dp >= MessageShield.BLUR_STRONG_DP
                        ? (vietnamese ? "Mạnh (22dp)" : "Strong (22dp)")
                        : (vietnamese ? "Vừa (14dp)" : "Medium (14dp)"));
                ZaloUi.setRowNote(blurLabel, blurTitle, desc, darkMode);
            };
            updateBlurLabel.run();
            blurRow.setOnClickListener(v -> {
                int cur = MessageShield.blurRadiusDp(context);
                int next = cur <= MessageShield.BLUR_LIGHT_DP ? MessageShield.BLUR_MEDIUM_DP
                    : (cur <= MessageShield.BLUR_MEDIUM_DP ? MessageShield.BLUR_STRONG_DP : MessageShield.BLUR_LIGHT_DP);
                prefs.edit().putInt(ZaxorPrefs.MESSAGE_SHIELD_BLUR_DP, next).apply();
                updateBlurLabel.run();
                MessageShield.refreshAll();
            });
            shieldGroup.addView(blurRow);
            shieldChildren[5] = blurRow;
            for (View child : shieldChildren) child.setVisibility(shieldOn ? View.VISIBLE : View.GONE);
        }
        if ((features & FEATURE_EXACT_TIMESTAMPS) != 0) {
            String tsLabel = vietnamese ? "Hiện giờ tin nhắn chính xác đến giây" : "Exact message timestamps";
            String tsNote = vietnamese
                ? "Hiển thị giây (HH:mm:ss) trên thời gian tin nhắn trong khung trò chuyện"
                : "Show seconds (HH:mm:ss) on chat message timestamps";
            View tsRow = ZaloUi.toggleRow(list, context, tsLabel, "auto_clockwise",
                prefs.getBoolean(ZaxorPrefs.EXACT_TIMESTAMPS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.EXACT_TIMESTAMPS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(tsRow), tsLabel, tsNote, darkMode);
            SettingsSearch.tagKeywords(tsRow, "timestamp seconds clock time giay gio thoi gian");
        }
        if ((features & FEATURE_KEEP_SCREEN_ON_IN_CHAT) != 0) {
            String awakeLabel = vietnamese ? "Giữ sáng màn hình trong khung chat" : "Keep screen on in chat";
            String awakeNote = vietnamese
                ? "Ngăn màn hình tự tắt khi đang mở khung trò chuyện"
                : "Prevent the screen from sleeping while viewing a chat conversation";
            View awakeRow = ZaloUi.toggleRow(list, context, awakeLabel, "full_view",
                prefs.getBoolean(ZaxorPrefs.KEEP_SCREEN_ON_IN_CHAT, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.KEEP_SCREEN_ON_IN_CHAT, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(awakeRow), awakeLabel, awakeNote, darkMode);
            SettingsSearch.tagKeywords(awakeRow, "keep screen on awake sleep display man hinh sang");
        }
        if ((features & FEATURE_CONFIRM_STICKER_SEND) != 0) {
            String stickerLabel = vietnamese ? "Chạm 2 lần để gửi nhãn dán" : "Confirm before sending stickers";
            String stickerNote = vietnamese
                ? "Yêu cầu chạm 2 lần liên tiếp (trong 2,5 giây) để tránh bấm gửi nhầm sticker"
                : "Require tapping the same sticker twice within 2.5s to prevent accidental sends";
            View stickerRow = ZaloUi.toggleRow(list, context, stickerLabel, "face_smile",
                prefs.getBoolean(ZaxorPrefs.CONFIRM_STICKER_SEND, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.CONFIRM_STICKER_SEND, checked).apply();
                    StickerSendGuard.reset();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(stickerRow), stickerLabel, stickerNote, darkMode);
            SettingsSearch.tagKeywords(stickerRow, "sticker double tap confirm nhan dan gui nham");
        }
        if ((features & FEATURE_STICKER_SUGGESTIONS) != 0) {
            String sugStickerLabel = vietnamese ? "Ẩn thanh gợi ý nhãn dán khi gõ" : "Hide sticker suggestions";
            String sugStickerNote = vietnamese
                ? "Tắt khung gợi ý sticker tự bật lên che khung chat khi nhập tin nhắn"
                : "Disable floating sticker suggestion popups while typing messages";
            View sugStickerRow = ZaloUi.toggleRow(list, context, sugStickerLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_STICKER_SUGGESTIONS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_STICKER_SUGGESTIONS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(sugStickerRow), sugStickerLabel, sugStickerNote, darkMode);
            SettingsSearch.tagKeywords(sugStickerRow, "sticker suggest hint popup goi y nhan dan");
        }
        if ((features & FEATURE_DISABLE_AUTOPLAY_STICKERS) != 0) {
            String staticStickerLabel = vietnamese ? "Tắt tự chạy nhãn dán động" : "Disable animated sticker autoplay";
            String staticStickerNote = vietnamese
                ? "Ngăn sticker động tự chạy liên tục trong chat, bảng sticker và tắt popup sticker bay toàn màn hình"
                : "Stops animated stickers from auto-playing in bubbles/panel and disables full-screen sticker popups";
            View staticStickerRow = ZaloUi.toggleRow(list, context, staticStickerLabel, "face_smile",
                prefs.getBoolean(ZaxorPrefs.DISABLE_AUTOPLAY_STICKERS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.DISABLE_AUTOPLAY_STICKERS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(staticStickerRow), staticStickerLabel, staticStickerNote, darkMode);
            SettingsSearch.tagKeywords(staticStickerRow, "sticker animated autoplay battery pin nhan dan dong");
        }
        if ((features & FEATURE_AUTO_HIDE_KEYBOARD) != 0) {
            String kbLabel = vietnamese ? "Tự ẩn bàn phím khi cuộn tin nhắn" : "Auto-hide keyboard on chat scroll";
            String kbNote = vietnamese
                ? "Tự động thu gọn bàn phím khi bạn vuốt lên/xuống đọc tin nhắn trong cuộc trò chuyện"
                : "Automatically dismisses the soft keyboard when scrolling through chat messages";
            View kbRow = ZaloUi.toggleRow(list, context, kbLabel, "edit_text",
                prefs.getBoolean(ZaxorPrefs.AUTO_HIDE_KEYBOARD, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.AUTO_HIDE_KEYBOARD, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(kbRow), kbLabel, kbNote, darkMode);
            SettingsSearch.tagKeywords(kbRow, "keyboard ime scroll hide chat ban phim cuon");
        }
        if ((features & FEATURE_PARTIAL_TEXT_COPY) != 0) {
            String copyPartLabel = vietnamese ? "Chọn từng đoạn chữ khi sao chép" : "Selectable partial text copy";
            String copyPartNote = vietnamese
                ? "Khi bấm Sao chép tin nhắn, mở khung chọn văn bản để bôi đen riêng OTP, số tài khoản hoặc từng câu"
                : "Opens a selectable text dialog on Copy so you can highlight any exact substring (OTP, numbers, lines)";
            View copyPartRow = ZaloUi.toggleRow(list, context, copyPartLabel, "my_documents",
                prefs.getBoolean(ZaxorPrefs.PARTIAL_TEXT_COPY, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.PARTIAL_TEXT_COPY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(copyPartRow), copyPartLabel, copyPartNote, darkMode);
            SettingsSearch.tagKeywords(copyPartRow, "copy select partial text otp sao chep chon doan chu");
        }
        if ((features & FEATURE_HIDE_IN_RECENTS) != 0) {
            String recentsLabel = vietnamese ? "Che nội dung trong màn hình Đa nhiệm" : "Hide preview in Recents";
            String recentsNote = vietnamese
                ? "Che màn hình xem trước của Zalo khi mở trình chuyển ứng dụng mà vẫn chụp ảnh màn hình trong app bình thường"
                : "Blanks Zalo's thumbnail in Android Recents while still allowing in-app screenshots";
            View recentsRow = ZaloUi.toggleRow(list, context, recentsLabel, "shield",
                prefs.getBoolean(ZaxorPrefs.HIDE_IN_RECENTS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_IN_RECENTS, checked).apply();
                    RecentsPrivacy.refreshAll();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(recentsRow), recentsLabel, recentsNote, darkMode);
            SettingsSearch.tagKeywords(recentsRow, "recents overview switcher blur hide privacy da nhiem che");
        }
        if ((features & FEATURE_HIDE_CHAT_TOOLTIPS) != 0) {
            String tipsLabel = vietnamese ? "Ẩn mẹo & popup gợi ý trong chat" : "Hide chat tooltips & promo popups";
            String tipsNote = vietnamese
                ? "Tắt bong bóng gợi ý sticker hot, nhắc zCloud, nhắc gửi ảnh HD, gợi ý lọc bạn bè và popup cuộc gọi nhỡ"
                : "Suppresses trending sticker tips, zCloud/HD nags, remove-friend prompts, and missed-call popups";
            View tipsRow = ZaloUi.toggleRow(list, context, tipsLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_CHAT_TOOLTIPS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_CHAT_TOOLTIPS, checked).apply();
                    ZaloRemoteConfig.invalidateCache();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(tipsRow), tipsLabel, tipsNote, darkMode);
            SettingsSearch.tagKeywords(tipsRow, "tooltip tip popup promo nag meo goi y thong bao");
        }
        if ((features2 & FEATURE2_DISABLE_CHAT_EFFECTS) != 0) {
            String fxLabel = vietnamese ? "Tắt hiệu ứng chữ & tự phát GIF" : "Disable chat effects & GIF autoplay";
            String fxNote = vietnamese
                ? "Tắt hiệu ứng pháo hoa/chữ rơi toàn màn hình trong chat và ngăn GIF tự chạy trong bảng GIF (cần khởi động lại Zalo)"
                : "Stops full-screen chat keyword effects and disables GIF auto-play in the GIF picker (restart required)";
            View fxRow = ZaloUi.toggleRow(list, context, fxLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.DISABLE_CHAT_EFFECTS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.DISABLE_CHAT_EFFECTS, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.DISABLE_CHAT_EFFECTS, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(fxRow), fxLabel, fxNote, darkMode);
            SettingsSearch.tagKeywords(fxRow, "effect gif fireworks confetti autoplay hieu ung phao hoa");
        }
        if ((features2 & FEATURE2_EXPAND_MULTI_SELECT_LIMIT) != 0) {
            String multiLabel = vietnamese ? "Nâng giới hạn chọn nhiều tin nhắn & ảnh" : "Expand multi-select & photo send limits";
            String multiNote = vietnamese
                ? "Tăng trần chọn cùng lúc lên 200 tin nhắn và 100 ảnh mỗi lượt gửi trong cuộc trò chuyện (cần khởi động lại Zalo)"
                : "Raises client-side selection cap to 200 messages and 100 photos per chat send batch (restart required)";
            View multiRow = ZaloUi.toggleRow(list, context, multiLabel, "grid_view",
                prefs.getBoolean(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(multiRow), multiLabel, multiNote, darkMode);
            SettingsSearch.tagKeywords(multiRow, "multi select photo limit max batch chon nhieu tin nhan anh");
        }
        if ((features2 & FEATURE2_ENABLE_GROUP_NICKNAMES) != 0) {
            String nickLabel = vietnamese ? "Mở khóa đặt biệt danh trong nhóm" : "Enable nicknames in groups";
            String nickNote = vietnamese
                ? "Mở khóa tính năng đặt và hiển thị biệt danh riêng cho từng thành viên trong cuộc trò chuyện nhóm"
                : "Unlocks Zalo's gated custom member nickname feature inside group chats";
            View nickRow = ZaloUi.toggleRow(list, context, nickLabel, "contact",
                prefs.getBoolean(ZaxorPrefs.ENABLE_GROUP_NICKNAMES, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.ENABLE_GROUP_NICKNAMES, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(nickRow), nickLabel, nickNote, darkMode);
            SettingsSearch.tagKeywords(nickRow, "group nickname alias member biet danh nhom thanh vien");
        }
        if ((features2 & FEATURE2_CUSTOM_DISAPPEARING_TTL) != 0) {
            try {
                addCustomDisappearingTtlRow(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CUSTOM_DISAPPEARING_TTL, "ZaxorSettingsPage", "custom ttl row failed", failure);
            }
        }
        if ((features2 & FEATURE2_INSTANT_DELETE_EFFECT) != 0) {
            try {
                addInstantDeleteEffectRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.INSTANT_DELETE_EFFECT, "ZaxorSettingsPage", "instant delete rows failed", failure);
            }
        }
        if ((features2 & FEATURE2_ENABLE_E2EE_EVERYWHERE) != 0) {
            String e2eeLabel = vietnamese ? "Mở khóa mã hóa đầu cuối (E2EE) cho nhóm & người lạ" : "Enable E2EE for groups & strangers";
            String e2eeNote = vietnamese
                ? "Mở điểm bật Mã hóa đầu cuối trong cài đặt nhóm chat và hội thoại với người lạ"
                : "Unlocks End-to-End Encryption entry points for group chats and stranger conversations";
            View e2eeRow = ZaloUi.toggleRow(list, context, e2eeLabel, "lock",
                prefs.getBoolean(ZaxorPrefs.ENABLE_E2EE_EVERYWHERE, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.ENABLE_E2EE_EVERYWHERE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(e2eeRow), e2eeLabel, e2eeNote, darkMode);
            SettingsSearch.tagKeywords(e2eeRow, "e2ee encryption end to end group stranger ma hoa dau cuoi nhom nguoi la");
        }
        if ((features2 & FEATURE2_SHARE_HIDDEN_STICKER_PACKS) != 0) {
            String hidStickerLabel = vietnamese ? "Chia sẻ bộ nhãn dán ẩn / sự kiện" : "Share hidden & event sticker packs";
            String hidStickerNote = vietnamese
                ? "Gỡ khóa cấm chia sẻ các bộ sticker ẩn hoặc sticker sự kiện trong bảng nhãn dán"
                : "Bypasses the hidden-pack restriction so hidden/event sticker packs can be shared";
            View hidStickerRow = ZaloUi.toggleRow(list, context, hidStickerLabel, "face_smile",
                prefs.getBoolean(ZaxorPrefs.SHARE_HIDDEN_STICKER_PACKS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SHARE_HIDDEN_STICKER_PACKS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hidStickerRow), hidStickerLabel, hidStickerNote, darkMode);
            SettingsSearch.tagKeywords(hidStickerRow, "sticker hidden event share pack nhan dan an su kien chia se");
        }
        if ((features2 & FEATURE2_QUICK_RENAME_IN_CHAT_HEADER) != 0) {
            String quickRenameLabel = vietnamese ? "Nhấn giữ tiêu đề chat để đổi tên nhanh" : "Long-press chat header to rename";
            String quickRenameNote = vietnamese
                ? "Nhấn giữ tên người đang chat ở thanh trên cùng để mở nhanh ô đặt tên gợi nhớ (chat 1-1)"
                : "Long-press a 1:1 conversation title in the top header to open a quick nickname editor";
            View quickRenameRow = ZaloUi.toggleRow(list, context, quickRenameLabel, "edit",
                prefs.getBoolean(ZaxorPrefs.QUICK_RENAME_IN_CHAT_HEADER, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.QUICK_RENAME_IN_CHAT_HEADER, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(quickRenameRow), quickRenameLabel, quickRenameNote, darkMode);
            SettingsSearch.tagKeywords(quickRenameRow, "rename nickname alias header title doi ten goi nho biet danh");
        }
        if ((features & FEATURE_MESSAGE_INPUT_LINES) != 0) {
            try {
                addMessageInputLinesRow(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.MESSAGE_INPUT_LINES, "ZaxorSettingsPage", "message input lines row failed", failure);
            }
        }
        // Chunk 2: Navigation + Feed + Zalo Video + Conversation (detached)
        realList.postOnAnimation(() -> {
            if (!page.isShowing()) return;
        if ((features & (FEATURE_NAVIGATION_TABS | FEATURE_LIQUID_GLASS_NAV | FEATURE_SEARCH_CONTACTS_GRID)) != 0
                || (features2 & (FEATURE2_CLEAN_GLOBAL_SEARCH | FEATURE2_HIDE_DISCOVERY_RED_DOTS
                    | FEATURE2_MINIMAL_TOP_BAR | FEATURE2_CHAT_SCREEN_GLASS)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Điều hướng" : "Navigation", darkMode);
        }
        if ((features & FEATURE_NAVIGATION_TABS) != 0) {
            try {
                list.addView(NavigationTabsPage.settingsRow(context, darkMode, vietnamese,
                    () -> navigationTabsChanged[0] = true));
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CUSTOMIZE_NAVIGATION_TABS, "ZaxorSettingsPage", "navigation tabs row failed", failure);
            }
        }
        if ((features & FEATURE_LIQUID_GLASS_NAV) != 0) {
            String liquidGlassLabel = vietnamese ? "Thanh điều hướng kính lỏng" : "Liquid glass navigation bar";
            LinearLayout glassGroup = ZaloUi.linkedRows(list, context, darkMode);
            View[] customizeItem = { null };
            View[] screenGlassChildren = { null, null, null, null, null, null, null, null, null, null };
            boolean glassOn = ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_NAV, LiquidGlassNav.defaultEnabled());
            ZaloUi.toggleRow(glassGroup, context, liquidGlassLabel, "magic_stick",
                glassOn, darkMode, (button, checked) -> {
                if (customizeItem[0] != null) ZaloUi.setChildRowVisible(list, customizeItem[0], checked, true);
                boolean chatGlassCur = ZaxorPrefs.rawBool(context, ZaxorPrefs.CHAT_SCREEN_GLASS, true);
                for (int idx = 0; idx < screenGlassChildren.length; idx++) {
                    View child = screenGlassChildren[idx];
                    if (child == null) continue;
                    boolean show = checked && ((idx != 1 && idx != 5) || chatGlassCur);
                    ZaloUi.setChildRowVisible(list, child, show, true);
                }
                if (ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_NAV, LiquidGlassNav.defaultEnabled()) == checked) return;
                prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, checked).apply();
                liquidGlassChanged[0] = true;
                ChatScreenGlass.refreshAll(context);
            });
            customizeItem[0] = addLiquidGlassCustomizeRow(glassGroup, context, darkMode, vietnamese, () -> {
                View softRow = screenGlassChildren[1];
                if (softRow instanceof ViewGroup) {
                    boolean softNow = ChatScreenGlass.isSoftBlurEnabled(context);
                    syncRowSwitch((ViewGroup) softRow, softNow);
                }
            });
            customizeItem[0].setVisibility(glassOn ? View.VISIBLE : View.GONE);

            int curUiStyle = LiquidGlassNav.designStyle(context);
            String uiStyleTitle = vietnamese ? "Phong cách giao diện (iOS 27 / Android 18)" : "UI Design Style (iOS 27 / Android 18)";
            String uiStyleVal = curUiStyle == LiquidGlassNav.DESIGN_STYLE_ANDROID18_M3
                ? "Android 18 · Material 3 Expressive"
                : "iOS 27.3 RC · Liquid Glass";
            String uiStyleNote = vietnamese
                ? "Chuyển đổi tức thì giữa kính lỏng iOS 27.3 RC (tán sắc quang học) và Android 18 Material 3 Expressive (bề mặt tonal sạch) • Đang dùng: " + uiStyleVal
                : "Switch live between iOS 27.3 RC Liquid Glass (optical refraction) and Android 18 Material 3 Expressive (clean tonal pill) • Current: " + uiStyleVal;
            View uiStyleRow = ZaloUi.row(context, uiStyleTitle, ZaloUi.zdsIcon(context, "magic_stick", darkMode), true, darkMode, null);
            glassGroup.addView(uiStyleRow);
            uiStyleRow.setOnClickListener(v -> {
                String[] choices = new String[] {
                    vietnamese ? "iOS 27.3 RC · Kính lỏng quang học (Liquid Glass)" : "iOS 27.3 RC · Liquid Glass (Optical Refraction)",
                    vietnamese ? "Android 18 · Material 3 Expressive (Tonal Pill)" : "Android 18 · Material 3 Expressive (Clean Tonal Pill)"
                };
                int cur = LiquidGlassNav.designStyle(context);
                new android.app.AlertDialog.Builder(context, ZaloUi.dialogTheme(darkMode))
                    .setTitle(uiStyleTitle)
                    .setSingleChoiceItems(choices, cur, (dlg, which) -> {
                        LiquidGlassNav.applyDesignStyle(context, which);
                        String nextVal = which == LiquidGlassNav.DESIGN_STYLE_ANDROID18_M3
                            ? "Android 18 · Material 3 Expressive"
                            : "iOS 27.3 RC · Liquid Glass";
                        String nextNote = vietnamese
                            ? "Chuyển đổi tức thì giữa kính lỏng iOS 27.3 RC (tán sắc quang học) và Android 18 Material 3 Expressive (bề mặt tonal sạch) • Đang dùng: " + nextVal
                            : "Switch live between iOS 27.3 RC Liquid Glass (optical refraction) and Android 18 Material 3 Expressive (clean tonal pill) • Current: " + nextVal;
                        ZaloUi.setRowNote(ZaloUi.rowTitle(uiStyleRow), uiStyleTitle, nextNote, darkMode);
                        dlg.dismiss();
                    })
                    .setNegativeButton(vietnamese ? "Đóng" : "Close", null)
                    .show();
            });
            ZaloUi.setRowNote(ZaloUi.rowTitle(uiStyleRow), uiStyleTitle, uiStyleNote, darkMode);
            SettingsSearch.tagKeywords(uiStyleRow, "ui style theme ios 27 android 18 material 3 expressive liquid glass giao dien");
            uiStyleRow.setVisibility(glassOn ? View.VISIBLE : View.GONE);
            screenGlassChildren[9] = uiStyleRow;

            String fullBleedLabel = vietnamese ? "Kính lỏng tràn viền nổi (iOS 26)" : "Full-bleed floating glass (iOS 26)";
            String fullBleedNote = vietnamese
                ? "Danh sách tin nhắn cuộn xuyên phía sau cả 3 thanh kính nổi (Tìm kiếm, Lọc tin & Dock đáy) kèm viền sáng bạc; tắt để dùng kiểu chuẩn"
                : "Lets conversations scroll live behind all 3 floating glass capsules (Search, Filter & Bottom Dock) with luminous silver rims";
            screenGlassChildren[6] = ZaloUi.toggleRow(glassGroup, context, fullBleedLabel, "magic_stick",
                ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_FULL_BLEED, true), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_FULL_BLEED, checked).apply();
                    liquidGlassChanged[0] = true;
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[6]), fullBleedLabel, fullBleedNote, darkMode);
            SettingsSearch.tagKeywords(screenGlassChildren[6], "full bleed floating ios 26 liquid glass tran vien noi vien sang bac");
            screenGlassChildren[6].setVisibility(glassOn ? View.VISIBLE : View.GONE);

            String stretchLabel = vietnamese ? "Kính dock co giãn đàn hồi khi chạm" : "Elastic glass stretch on dock touch";
            String stretchNote = vietnamese
                ? "Lớp kính bên dưới thanh dock giãn mềm và nảy nhẹ khi chạm (giữ nguyên độ nét biểu tượng tab)"
                : "Tactile capsule stretch & spring bounce behind dock tabs on touch while icons stay crisp";
            screenGlassChildren[3] = ZaloUi.toggleRow(glassGroup, context, stretchLabel, "magic_stick",
                ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_DOCK_STRETCH, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_DOCK_STRETCH, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[3]), stretchLabel, stretchNote, darkMode);
            SettingsSearch.tagKeywords(screenGlassChildren[3], "dock glass stretch bounce elastic co gian dan hoi kinh dock");
            screenGlassChildren[3].setVisibility(glassOn ? View.VISIBLE : View.GONE);

            String avatarHdrLabel = vietnamese ? "Hiện chữ cái avatar cá nhân trên thanh Tìm kiếm nổi" : "Show self-avatar monogram on floating Search pill";
            String avatarHdrNote = vietnamese
                ? "Gắn huy hiệu tròn mang chữ cái đầu tên bạn lên thanh Tìm kiếm kính lỏng — chạm để mở nhanh Aurora Hub"
                : "Places a circular self monogram badge on the floating Liquid Glass search pill — tap to jump to Aurora Hub";
            screenGlassChildren[7] = ZaloUi.toggleRow(glassGroup, context, avatarHdrLabel, "contact",
                ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_HEADER_AVATAR, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_HEADER_AVATAR, checked).apply();
                    liquidGlassChanged[0] = true;
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[7]), avatarHdrLabel, avatarHdrNote, darkMode);
            SettingsSearch.tagKeywords(screenGlassChildren[7], "header avatar monogram search pill liquid glass anh dai dien thanh tim kiem");
            screenGlassChildren[7].setVisibility(glassOn ? View.VISIBLE : View.GONE);

            String dockX0rLabel = vietnamese ? "Nút tròn mở nhanh Aurora cạnh thanh dock đáy" : "Circular 'Hub' Quick-Hub pill beside bottom dock";
            String dockX0rNote = vietnamese
                ? "Thêm nút kính tròn Aurora nổi ngay bên cạnh thanh điều hướng kính lỏng để mở nhanh Cài đặt Zalo Aurora"
                : "Adds a floating circular PrismGlass 'Hub' shortcut pill beside the bottom dock to open Zalo Aurora Hub in 1 tap";
            screenGlassChildren[8] = ZaloUi.toggleRow(glassGroup, context, dockX0rLabel, "setting",
                ZaxorPrefs.rawBool(context, ZaxorPrefs.DOCK_X0R_SHORTCUT, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.DOCK_X0R_SHORTCUT, checked).apply();
                    liquidGlassChanged[0] = true;
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[8]), dockX0rLabel, dockX0rNote, darkMode);
            SettingsSearch.tagKeywords(screenGlassChildren[8], "dock x0r shortcut quick hub pill liquid glass nut tron mo nhanh");
            screenGlassChildren[8].setVisibility(glassOn ? View.VISIBLE : View.GONE);

            if ((features2 & FEATURE2_CHAT_SCREEN_GLASS) != 0) {
                boolean chatGlassOn = ZaxorPrefs.rawBool(context, ZaxorPrefs.CHAT_SCREEN_GLASS, true);
                String chatGlassLabel = vietnamese ? "Kính lỏng toàn diện (Chat, Tìm kiếm & Thanh đầu)" : "Full Liquid Glass (Chat, Search & Top bar)";
                String chatGlassNote = vietnamese
                    ? "Phủ kính lỏng khúc xạ & viền sáng lên thanh tiêu đề, khung soạn tin, thanh tìm kiếm và hộp thoại (giữ nguyên nút Quay lại)"
                    : "Applies live refractive Liquid Glass & specular sheen to Chat header/composer, Global Search, Top bar, and dialogs (preserves Back button)";
                screenGlassChildren[0] = ZaloUi.toggleRow(glassGroup, context, chatGlassLabel, "magic_stick",
                    chatGlassOn, darkMode, (button, checked) -> {
                        prefs.edit().putBoolean(ZaxorPrefs.CHAT_SCREEN_GLASS, checked).apply();
                        ChatScreenGlass.refreshAll(context);
                        if (screenGlassChildren[1] != null) {
                            ZaloUi.setChildRowVisible(list, screenGlassChildren[1], checked, true);
                        }
                        if (screenGlassChildren[5] != null) {
                            ZaloUi.setChildRowVisible(list, screenGlassChildren[5], checked, true);
                        }
                    });
                ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[0]), chatGlassLabel, chatGlassNote, darkMode);
                SettingsSearch.tagKeywords(screenGlassChildren[0], "liquid glass chat search header composer top bar dialog kinh long toan dien tim kiem");

                String softBlurLabel = vietnamese ? "Hiệu ứng kính mờ nhẹ (Soft Blur)" : "Soft Blur glass preset";
                String softBlurNote = vietnamese
                    ? "Tăng độ mờ nền êm và độ trong suốt cho toàn bộ thanh kính lỏng (Chat, Tìm kiếm, Thanh lọc & Hộp thoại)"
                    : "Softer translucent surface, deeper blur, and refined specular rim across Chat, Search, Filter bar & dialogs";
                screenGlassChildren[1] = ZaloUi.toggleRow(glassGroup, context, softBlurLabel, "magic_stick",
                    ChatScreenGlass.isSoftBlurEnabled(context), darkMode,
                    (button, checked) -> {
                        prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR, checked).apply();
                        app.zaxor.extension.zalo.navigation.LiquidGlassNav.applyConfig(context);
                        ChatScreenGlass.refreshAll(context);
                        InboxFilter.refreshGlassTheme(context);
                    });
                ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[1]), softBlurLabel, softBlurNote, darkMode);
                SettingsSearch.tagKeywords(screenGlassChildren[1], "soft blur glass blur nhe kinh mo");

                String statusBarLabel = vietnamese ? "Thanh trạng thái trong suốt (Status Bar Glass)" : "Transparent glass status bar";
                String statusBarNote = vietnamese
                    ? "Đồng bộ thanh trạng thái trong suốt không nháy icon trên đầu màn hình Kính lỏng"
                    : "Edge-to-edge transparent status bar with flicker-free Light/Dark icon contrast";
                screenGlassChildren[5] = ZaloUi.toggleRow(glassGroup, context, statusBarLabel, "magic_stick",
                    ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_STATUS_BAR, true), darkMode,
                    (button, checked) -> {
                        prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_STATUS_BAR, checked).apply();
                        ChatScreenGlass.refreshAll(context);
                    });
                ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[5]), statusBarLabel, statusBarNote, darkMode);
                SettingsSearch.tagKeywords(screenGlassChildren[5], "status bar transparent glass thanh trang thai trong suot");

                String bubbleGlassLabel = vietnamese ? "Bong bóng tin nhắn kính mờ (Bubble Glass)" : "Frosted glass chat bubbles";
                String bubbleGlassNote = vietnamese
                    ? "Biến khung bóng tin nhắn thành kính mờ viền sáng (hiển thị nổi bật trên cả hình nền chat và nền đen AMOLED, không làm mờ avatar; áp dụng tức thì)"
                    : "Translucent frosted-glass message bubbles with luminous bevel & rim across both wallpapers and pure AMOLED dark themes (never blurs avatars; instant apply)";
                View bubbleGlassRow = ZaloUi.toggleRow(glassGroup, context, bubbleGlassLabel, "chat",
                    ZaxorPrefs.rawBool(context, ZaxorPrefs.CHAT_BUBBLE_GLASS, ChatBubbleGlass.defaultEnabled()), darkMode,
                    (button, checked) -> {
                        prefs.edit().putBoolean(ZaxorPrefs.CHAT_BUBBLE_GLASS, checked).apply();
                        ChatScreenGlass.refreshAll(context);
                    });
                ZaloUi.setRowNote(ZaloUi.rowTitle(bubbleGlassRow), bubbleGlassLabel, bubbleGlassNote, darkMode);
                SettingsSearch.tagKeywords(bubbleGlassRow, "bubble glass chat frosted nen glass bong bong kinh mo hinh nen");

                String glowLabel = vietnamese ? "Hào quang nhấp nháy tab có tin chưa đọc" : "Pulsing unread glow on glass dock";
                String glowNote = vietnamese
                    ? "Tỏa hào quang mềm sau biểu tượng tab đang có thông báo chưa đọc (tự tắt khi máy tắt hiệu ứng)"
                    : "Draws a subtle pulsing halo behind tabs with unread badges (respects system animator scale)";
                screenGlassChildren[2] = ZaloUi.toggleRow(glassGroup, context, glowLabel, "notif",
                    ZaxorPrefs.rawBool(context, ZaxorPrefs.LIQUID_GLASS_UNREAD_GLOW, true), darkMode,
                    (button, checked) -> {
                        prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_UNREAD_GLOW, checked).apply();
                        liquidGlassChanged[0] = true;
                    });
                ZaloUi.setRowNote(ZaloUi.rowTitle(screenGlassChildren[2]), glowLabel, glowNote, darkMode);
                SettingsSearch.tagKeywords(screenGlassChildren[2], "unread glow pulse halo badge dock hao quang nhap nhay chua doc");

                screenGlassChildren[0].setVisibility(glassOn ? View.VISIBLE : View.GONE);
                screenGlassChildren[1].setVisibility((glassOn && chatGlassOn) ? View.VISIBLE : View.GONE);
                screenGlassChildren[2].setVisibility(glassOn ? View.VISIBLE : View.GONE);
                screenGlassChildren[5].setVisibility((glassOn && chatGlassOn) ? View.VISIBLE : View.GONE);
            }
        }
        if ((features & FEATURE_SEARCH_CONTACTS_GRID) != 0) {
            String gridLabel = vietnamese ? "Lưới liên hệ đã tìm 5×2" : "Recent contacts 5×2 grid";
            String gridNote = vietnamese
                ? "Hiển thị tối đa 10 liên hệ gần đây theo lưới 5×2 trong Tìm kiếm"
                : "Show up to 10 recent searched contacts in a 5×2 grid in Global Search";
            View gridRow = ZaloUi.toggleRow(list, context, gridLabel, "search",
                prefs.getBoolean(ZaxorPrefs.SEARCH_RECENT_CONTACTS_GRID, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SEARCH_RECENT_CONTACTS_GRID, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(gridRow), gridLabel, gridNote, darkMode);
        }
        if ((features2 & FEATURE2_CLEAN_GLOBAL_SEARCH) != 0) {
            String searchLabel = vietnamese ? "Dọn sạch rác Tìm kiếm (OA Ads, Game, Xu hướng)" : "Clean Global Search clutter";
            String searchNote = vietnamese
                ? "Chặn quảng cáo OA, từ khóa xu hướng rác và ngăn tự thêm Game Center / Zalo Video vào Tìm kiếm"
                : "Blocks OA ads, trending autocomplete spam, and auto-added Game Center / Zalo Video shortcuts";
            View searchRow = ZaloUi.toggleRow(list, context, searchLabel, "search",
                prefs.getBoolean(ZaxorPrefs.CLEAN_GLOBAL_SEARCH, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CLEAN_GLOBAL_SEARCH, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(searchRow), searchLabel, searchNote, darkMode);
            SettingsSearch.tagKeywords(searchRow, "search global oa ads trending game video tim kiem rac");
        }
        if ((features2 & FEATURE2_HIDE_DISCOVERY_RED_DOTS) != 0) {
            String dotsLabel = vietnamese ? "Ẩn chấm đỏ & huy hiệu \"N\" trên thanh tab" : "Hide Discovery & tab red dots";
            String dotsNote = vietnamese
                ? "Ẩn các chấm đỏ thông báo rác và huy hiệu chữ N trên tab Khám phá / thanh điều hướng (giữ nguyên số tin nhắn chưa đọc, cần khởi động lại Zalo)"
                : "Hides Discovery red dots and 'N' badges on bottom tabs while keeping unread message counts intact (restart required)";
            View dotsRow = ZaloUi.toggleRow(list, context, dotsLabel, "notif_off",
                prefs.getBoolean(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(dotsRow), dotsLabel, dotsNote, darkMode);
            SettingsSearch.tagKeywords(dotsRow, "red dot badge discovery tabbar cham do huy hieu kham pha");
            String[][] tweaks = {
                { ZaxorPrefs.HIDE_ONLINE_DOTS, "Ẩn chấm xanh đang hoạt động", "Hide online green dots",
                    "Ẩn chấm xanh trên ảnh đại diện (cần khởi động lại Zalo)", "Hides the green dot on avatars (restart required)",
                    "online dot green cham xanh hoat dong" },
                { ZaxorPrefs.COLLAPSE_CHAT_HEADER, "Thu gọn nút trên đầu khung chat", "Collapse chat header buttons",
                    "Gom các nút vào một nút ⋮ để tránh bấm nhầm. Chạm ⋮ để hiện lại",
                    "Folds the buttons into one ⋮ to avoid mis-taps. Tap ⋮ to show them", "header call button nut goi thu gon" },
                { ZaxorPrefs.OSM_LOCATION_PICKER, "Bản đồ OSM khi chia sẻ vị trí", "OSM map when sharing location",
                    "Thêm nút chọn điểm trên OpenStreetMap và chép link. Ô bản đồ tải từ openstreetmap.org",
                    "Adds an OpenStreetMap point picker that copies a link. Tiles load from openstreetmap.org",
                    "osm map location vi tri ban do toa do" },
            };
            for (String[] tweak : tweaks) {
                String tweakLabel = vietnamese ? tweak[1] : tweak[2];
                View tweakRow = ZaloUi.toggleRow(list, context, tweakLabel, "info",
                    prefs.getBoolean(tweak[0], tweak[0].equals(ZaxorPrefs.OSM_LOCATION_PICKER)), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(tweak[0], checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(tweakRow), tweakLabel, vietnamese ? tweak[3] : tweak[4], darkMode);
                SettingsSearch.tagKeywords(tweakRow, tweak[5]);
                if (tweak[0].equals(ZaxorPrefs.COLLAPSE_CHAT_HEADER)) {
                    addHeaderFoldDelayRow(list, context, prefs, darkMode, vietnamese);
                }
            }
        }
        if ((features2 & FEATURE2_MINIMAL_TOP_BAR) != 0) {
            LinearLayout topBarGroup = ZaloUi.linkedRows(list, context, darkMode);
            String hideQrLabel = vietnamese ? "Ẩn nút quét mã QR trên thanh đầu" : "Hide QR scanner button in top bar";
            String hideQrNote = vietnamese
                ? "Tối giản thanh tiêu đề chính bằng cách ẩn biểu tượng quét mã QR (cần khởi động lại Zalo)"
                : "Hides the QR code scanner icon from the main top action bar (restart required)";
            View hideQrRow = ZaloUi.toggleRow(topBarGroup, context, hideQrLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_TOP_BAR_QR, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_TOP_BAR_QR, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.HIDE_TOP_BAR_QR, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(hideQrRow), hideQrLabel, hideQrNote, darkMode);
            SettingsSearch.tagKeywords(hideQrRow, "minimal top bar actionbar qr scanner hide an quet ma thanh dau");

            String hidePlusLabel = vietnamese ? "Ẩn nút dấu cộng (+) trên thanh đầu" : "Hide '+' add button in top bar";
            String hidePlusNote = vietnamese
                ? "Ẩn nút thêm bạn / tạo hội thoại mới trên thanh tiêu đề chính (cần khởi động lại Zalo)"
                : "Hides the '+' add-friend / new-chat button from the main top action bar (restart required)";
            View hidePlusRow = ZaloUi.toggleRow(topBarGroup, context, hidePlusLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_TOP_BAR_PLUS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_TOP_BAR_PLUS, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.HIDE_TOP_BAR_PLUS, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(hidePlusRow), hidePlusLabel, hidePlusNote, darkMode);
            SettingsSearch.tagKeywords(hidePlusRow, "minimal top bar actionbar plus add friend new chat dau cong thanh dau");
        }
        if ((features & (FEATURE_FEED_ADS | FEATURE_STORY_VIEWS | FEATURE_FEED_VIDEO_SECTION
                | FEATURE_DISABLE_VIDEO_AUTOPLAY | FEATURE_HIDE_STORIES | FEATURE_HIDE_BIRTHDAY_HUB)) != 0
                || (features2 & (FEATURE2_HIDE_TIMELINE_ZVIDEO_TAB | FEATURE2_RESTORE_PROFILE_MUSIC
                    | FEATURE2_DISABLE_AUTO_SHARE_PROFILE | FEATURE2_DISABLE_TIMELINE_PRECACHE_RELOAD
                    | FEATURE2_HOLD_STORIES_AT_END)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Bảng tin" : "Feed", darkMode);
        }
        if ((features & FEATURE_FEED_ADS) != 0) {
            ZaloUi.toggleRow(list, context, feedAdsLabel, "new_feed", prefs.getBoolean(ZaxorPrefs.HIDE_FEED_ADS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_FEED_ADS, checked).apply());
        }
        if ((features & FEATURE_STORY_VIEWS) != 0) {
            String storyViewsLabel = vietnamese ? "Xem Khoảnh khắc ẩn danh" : "Hide story views";
            String storyViewsNote = vietnamese
                ? "Không gửi trạng thái đã xem khi xem Khoảnh khắc của người khác"
                : "Do not report your view when watching others' Stories";
            View storyViews = ZaloUi.toggleRow(list, context, storyViewsLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_STORY_VIEWS, false), darkMode,
                (button, checked) -> {
                    if (ghostSyncing[0]) return;
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_STORY_VIEWS, checked).apply();
                    if (!checked) notifyGhostChildToggled.run();
                });
            stealthSwitches[4] = findSwitch(storyViews);
            ZaloUi.setRowNote(ZaloUi.rowTitle(storyViews), storyViewsLabel, storyViewsNote, darkMode);
        }
        if ((features2 & FEATURE2_HOLD_STORIES_AT_END) != 0) {
            String holdStoryLabel = vietnamese ? "Giữ Khoảnh khắc ở cuối (không tự chuyển)" : "Hold stories at end";
            String holdStoryNote = vietnamese
                ? "Dừng tự động chuyển sang Story tiếp theo khi hết thanh thời gian (vẫn chạm/vuốt chuyển thủ công bình thường)"
                : "Stops Stories from auto-advancing when the timer finishes (manual tap and swipe still work normally)";
            View holdStoryRow = ZaloUi.toggleRow(list, context, holdStoryLabel, "auto_clockwise",
                prefs.getBoolean(ZaxorPrefs.HOLD_STORIES_AT_END, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HOLD_STORIES_AT_END, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(holdStoryRow), holdStoryLabel, holdStoryNote, darkMode);
            SettingsSearch.tagKeywords(holdStoryRow, "story stories hold pause auto advance khoanh khac tu chuyen giu");
        }
        if ((features & FEATURE_FEED_VIDEO_SECTION) != 0) {
            String feedVideoLabel = vietnamese ? "Ẩn mục video trong Bảng tin" : "Hide video section in Timeline";
            String feedVideoNote = vietnamese
                ? "Ẩn kệ video/Zalo Video tự phát xen giữa Bảng tin Nhật ký"
                : "Hide injected video and Zalo Video cards in the Timeline feed";
            View feedVideoRow = ZaloUi.toggleRow(list, context, feedVideoLabel, "video",
                prefs.getBoolean(ZaxorPrefs.HIDE_FEED_VIDEO_SECTION, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_FEED_VIDEO_SECTION, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(feedVideoRow), feedVideoLabel, feedVideoNote, darkMode);
            SettingsSearch.tagKeywords(feedVideoRow, "feed timeline video shelf zvideo bang tin");
        }
        if ((features & FEATURE_DISABLE_VIDEO_AUTOPLAY) != 0) {
            String autoPlayLabel = vietnamese ? "Tắt tự phát video trên Nhật ký" : "Disable Timeline video autoplay";
            String autoPlayNote = vietnamese
                ? "Ngăn video tự chạy và tự tải trước khi lướt Nhật ký để tiết kiệm pin và dung lượng mạng"
                : "Forces Timeline video autoplay to Never to save battery, RAM, and mobile data";
            View autoPlayRow = ZaloUi.toggleRow(list, context, autoPlayLabel, "video",
                prefs.getBoolean(ZaxorPrefs.DISABLE_VIDEO_AUTOPLAY, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.DISABLE_VIDEO_AUTOPLAY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(autoPlayRow), autoPlayLabel, autoPlayNote, darkMode);
            SettingsSearch.tagKeywords(autoPlayRow, "video autoplay data saver timeline tu phat nhat ky");
        }
        if ((features & FEATURE_HIDE_STORIES) != 0) {
            String storiesLabel = vietnamese ? "Ẩn thanh Khoảnh khắc (Stories)" : "Hide Stories bar";
            String storiesNote = vietnamese
                ? "Ẩn thanh Story và vòng tròn Khoảnh khắc trên Nhật ký, Danh bạ và Trang cá nhân"
                : "Hides the Stories bar and story rings across Timeline, Contacts, and Profiles";
            View storiesRow = ZaloUi.toggleRow(list, context, storiesLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_STORIES, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_STORIES, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(storiesRow), storiesLabel, storiesNote, darkMode);
            SettingsSearch.tagKeywords(storiesRow, "story stories khoanh khac bar hide an");
        }
        if ((features & FEATURE_HIDE_BIRTHDAY_HUB) != 0) {
            String bdayLabel = vietnamese ? "Ẩn mục Sinh nhật & thông báo sinh nhật" : "Hide Birthday hub & reminders";
            String bdayNote = vietnamese
                ? "Ẩn thẻ Sinh nhật, chấm đỏ sinh nhật ở Danh bạ và thông báo nhắc sinh nhật hằng ngày"
                : "Hides the Birthday Hub, Contacts birthday red dots, and daily birthday reminder notifications";
            View bdayRow = ZaloUi.toggleRow(list, context, bdayLabel, "notif_off",
                prefs.getBoolean(ZaxorPrefs.HIDE_BIRTHDAY_HUB, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_BIRTHDAY_HUB, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(bdayRow), bdayLabel, bdayNote, darkMode);
            SettingsSearch.tagKeywords(bdayRow, "birthday reminder red dot sinh nhat thong bao");
        }
        if ((features2 & FEATURE2_HIDE_TIMELINE_ZVIDEO_TAB) != 0) {
            String zvidTabLabel = vietnamese ? "Ẩn tab phụ Zalo Video trên Nhật ký" : "Hide Zalo Video sub-tab in Timeline";
            String zvidTabNote = vietnamese
                ? "Ẩn tab chuyển sang Zalo Video và chấm đỏ thông báo video ngắn trên đầu trang Nhật ký (cần khởi động lại Zalo)"
                : "Hides the Zalo Video sub-tab switcher and short-video badge at the top of Timeline (restart required)";
            View zvidTabRow = ZaloUi.toggleRow(list, context, zvidTabLabel, "video",
                prefs.getBoolean(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(zvidTabRow), zvidTabLabel, zvidTabNote, darkMode);
            SettingsSearch.tagKeywords(zvidTabRow, "timeline zvideo tab short video badge nhat ky");
        }
        if ((features2 & FEATURE2_RESTORE_PROFILE_MUSIC) != 0) {
            String musicLabel = vietnamese ? "Khôi phục nhạc nền trang cá nhân" : "Restore profile background music";
            String musicNote = vietnamese
                ? "Mở lại cờ nhạc nền MP3 trên trang cá nhân và tắt ép chuyển sang nhạc chờ zStyle trả phí"
                : "Re-enables MP3 profile background music flags and stops forcing zStyle RBT migration";
            View musicRow = ZaloUi.toggleRow(list, context, musicLabel, "notif",
                prefs.getBoolean(ZaxorPrefs.RESTORE_PROFILE_MUSIC, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RESTORE_PROFILE_MUSIC, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(musicRow), musicLabel, musicNote, darkMode);
            SettingsSearch.tagKeywords(musicRow, "profile music mp3 rbt zstyle nhac nen trang ca nhan");
        }
        if ((features2 & FEATURE2_DISABLE_AUTO_SHARE_PROFILE) != 0) {
            String shareProfLabel = vietnamese ? "Tắt tự động đăng Nhật ký khi đổi ảnh/tiểu sử" : "Disable auto-share profile updates";
            String shareProfNote = vietnamese
                ? "Tự động bỏ tick mục chia sẻ lên Bảng tin khi bạn đổi ảnh đại diện, ảnh bìa hoặc tiểu sử"
                : "Unchecks sharing to Timeline by default when updating your avatar, cover photo, or bio";
            View shareProfRow = ZaloUi.toggleRow(list, context, shareProfLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.DISABLE_AUTO_SHARE_PROFILE, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.DISABLE_AUTO_SHARE_PROFILE, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(shareProfRow), shareProfLabel, shareProfNote, darkMode);
            SettingsSearch.tagKeywords(shareProfRow, "profile avatar cover bio share timeline feed anh dai dien anh bia tieu su nhat ky");
        }
        if ((features2 & FEATURE2_DISABLE_TIMELINE_PRECACHE_RELOAD) != 0) {
            String precacheLabel = vietnamese ? "Tắt tự tải trước video & tự tải lại Nhật ký" : "Disable Timeline precache & auto-reload";
            String precacheNote = vietnamese
                ? "Chặn Nhật ký tự tải trước video ngầm và ngăn tự làm mới lên đầu trang để tiết kiệm pin & 4G (cần khởi động lại Zalo)"
                : "Stops background Timeline video precaching and prevents the feed from auto-reloading to the top (restart required)";
            View precacheRow = ZaloUi.toggleRow(list, context, precacheLabel, "video",
                prefs.getBoolean(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(precacheRow), precacheLabel, precacheNote, darkMode);
            SettingsSearch.tagKeywords(precacheRow, "timeline precache reload refresh battery data saver nhat ky tai truoc lam moi");
        }
        if ((features2 & FEATURE2_WALL_COMMENT_GOOGLE_PHOTOS) != 0) {
            String wallPhotosLabel = vietnamese ? "Chọn ảnh Google Photos (Bình luận & Đăng bài)" : "Google Photos picker (Comments & New Posts)";
            String wallPhotosNote = vietnamese
                ? "Thêm nút Google Photos nổi bật trên cả giao diện Sáng/Tối/AMOLED cạnh thư viện gốc khi bình luận Tường nhà, trang cá nhân và tạo bài viết mới"
                : "Adds a high-contrast Google Photos / system photo picker button (Light/Dark/AMOLED-ready) next to the default gallery icon in Wall comments, profile post comments, and new wall posts";
            View wallPhotosRow = ZaloUi.toggleRow(list, context, wallPhotosLabel, "photo",
                prefs.getBoolean(ZaxorPrefs.WALL_COMMENT_GOOGLE_PHOTOS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.WALL_COMMENT_GOOGLE_PHOTOS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(wallPhotosRow), wallPhotosLabel, wallPhotosNote, darkMode);
            SettingsSearch.tagKeywords(wallPhotosRow, "google photos wall timeline profile post comment picker photo gallery binh luan dang bai tuong nha trang ca nhan nhat ky chon anh");
        }
        if ((features & FEATURE_VIDEO_ADS) != 0) {
            ZaloUi.addGroup(list, context, "Zalo Video", darkMode);
            ZaloUi.toggleRow(list, context, videoAdsLabel, "video", prefs.getBoolean(ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, checked).apply());
        }
        if ((features & (FEATURE_INBOX_FILTER_CHIPS | FEATURE_MEDIA_BOX | FEATURE_BUSINESS_BOX | FEATURE_OA_MESSAGES | FEATURE_MESSAGE_ADS
                | FEATURE_MUTE_MENTION_ALL | FEATURE_FILTER_PROMO_NOTIFICATIONS
                | FEATURE_STRANGER_NOTIFICATIONS | FEATURE_ZSTYLE_BUSINESS | FEATURE_NOTIFICATION_HISTORY
                | FEATURE_FRIEND_SUGGESTIONS | FEATURE_NOTIFICATION_COOLDOWN)) != 0
                || (features2 & (FEATURE2_HIDE_CHAT_LIST_CALL_BUTTON | FEATURE2_HIDE_ZCLOUD_PROMPTS
                    | FEATURE2_BLOCK_RATING_PROMPTS | FEATURE2_UNLOCK_CHAT_LABELS
                    | FEATURE2_DISABLE_BUILT_IN_DOH | FEATURE2_UNLOCK_MY_CLOUD_PINNING
                    | FEATURE2_BLOCK_BACKGROUND_TRACKERS | FEATURE2_NOTIFICATION_PRIVACY_SHIELD
                    | FEATURE2_BLOCK_ZALO_TRACKING_ENDPOINTS | FEATURE2_NOTIFICATION_RULES
                    | FEATURE2_CLEAN_CHAT_LIST | FEATURE2_FAST_NOTIFICATIONS
                    | FEATURE2_SMART_AUTO_REPLY)) != 0
                || (features3 & FEATURE3_COMPACT_INBOX_LAYOUT) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Hội thoại" : "Conversation", darkMode);
        }
        if ((features & FEATURE_INBOX_FILTER_CHIPS) != 0) {
            LinearLayout chipGroup = ZaloUi.linkedRows(list, context, darkMode);
            String chipLabel = vietnamese ? "Tab phân loại chat & Tem chat" : "Chat filter tabs & Custom tags";
            String chipNote = vietnamese
                ? "Thanh tab kính lỏng nổi thay thế Ưu tiên/Khác: Tất cả · Tab màu tùy chỉnh · Ưu tiên · Khác · Chưa đọc · Nhóm · Người lạ · OA, bấm + thêm tab ngay & nhấn giữ sửa trực tiếp bên trên"
                : "Floating Liquid Glass tab dock replacing Priority/Other: All · Custom colored tabs · Priority · Other · Unread · Groups · Strangers · OA, 1-tap + quick add & direct inline top editor";
            boolean chipMasterOn = prefs.getBoolean(ZaxorPrefs.INBOX_FILTER_CHIPS, false);
            boolean tagsOn = prefs.getBoolean(ZaxorPrefs.CHAT_TAGS_ENABLED, false);
            View[] chipChildren = new View[8];
            View chipRow = ZaloUi.toggleRow(chipGroup, context, chipLabel, "grid_view",
                chipMasterOn, darkMode,
                (button, checked) -> {
                    InboxFilter.setEnabled(context, checked);
                    for (int idx = 0; idx < 6; idx++) {
                        View child = chipChildren[idx];
                        if (child == null) continue;
                        ZaloUi.setChildRowVisible(list, child, checked, true);
                    }
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(chipRow), chipLabel, chipNote, darkMode);
            SettingsSearch.tagKeywords(chipRow, "inbox filter tab phan loai chat tem chat tag badge unread kinh long");

            chipChildren[0] = addDefaultInboxFilterRow(chipGroup, context, darkMode, vietnamese);

            String visibleTabsTitle = vietnamese ? "Bật / tắt từng tab mặc định" : "Show / hide built-in tabs";
            View visibleTabsRow = ZaloUi.row(context, visibleTabsTitle, ZaloUi.zdsIcon(context, "grid_view", darkMode),
                true, darkMode, null);
            TextView visibleTabsLabel = ZaloUi.rowTitle(visibleTabsRow);
            Runnable updateVisibleTabsNote = () -> {
                String summary = InboxFilter.formatVisibleModesSummary(
                    InboxFilter.getEffectiveVisibleModes(context), vietnamese);
                ZaloUi.setRowNote(visibleTabsLabel, visibleTabsTitle, summary, ZaloUi.secondaryText(darkMode));
            };
            updateVisibleTabsNote.run();
            visibleTabsRow.setOnClickListener(view ->
                InboxFilter.showVisibleTabsDialog(context, darkMode, vietnamese, updateVisibleTabsNote));
            SettingsSearch.tagKeywords(visibleTabsRow, "bat tat an hien tab mac dinh nhom nguoi la oa uu tien khac chua doc ca nhan");
            chipGroup.addView(visibleTabsRow);
            chipChildren[1] = visibleTabsRow;

            String hideNativeTabsLabel = vietnamese
                ? "Ẩn thanh \"Ưu tiên | Khác\" gốc của Zalo"
                : "Hide native \"Priority | Other\" bar";
            String hideNativeTabsNote = vietnamese
                ? "Ẩn hoàn toàn hàng tab Ưu tiên / Khác mặc định của Zalo phía trên thanh lọc kính lỏng"
                : "Completely hides Zalo's default Priority / Other row above the Liquid Glass filter bar";
            chipChildren[2] = ZaloUi.toggleRow(chipGroup, context, hideNativeTabsLabel, "eye_off",
                prefs.getBoolean(ZaxorPrefs.HIDE_NATIVE_INBOX_TABS, false), darkMode,
                (button, checked) -> InboxFilter.setHideNativeTabsEnabled(context, checked));
            ZaloUi.setRowNote(ZaloUi.rowTitle(chipChildren[2]), hideNativeTabsLabel, hideNativeTabsNote, darkMode);
            SettingsSearch.tagKeywords(chipChildren[2], "an thanh uu tien khac goc zalo hide native priority other tab bar");

            String countLabel = vietnamese ? "Đếm số tin chưa đọc trên từng tab" : "Show unread counts on filter tabs";
            String countNote = vietnamese
                ? "Hiển thị số lượng hội thoại chưa đọc ngay cạnh tên tab và tem chat (VD: Nhóm · 3)"
                : "Displays live unread conversation counts next to each tab and chat tag (e.g. Groups · 3)";
            chipChildren[3] = ZaloUi.toggleRow(chipGroup, context, countLabel, "notif",
                prefs.getBoolean(ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, false), darkMode,
                (button, checked) -> InboxFilter.setShowCountsEnabled(context, checked));
            ZaloUi.setRowNote(ZaloUi.rowTitle(chipChildren[3]), countLabel, countNote, darkMode);
            SettingsSearch.tagKeywords(chipChildren[3], "inbox filter count unread badge dem so chua doc tab");

            if ((features & FEATURE_LIQUID_GLASS_NAV) != 0) {
                String filterGlassLabel = vietnamese ? "Kính lỏng cho thanh lọc tin nhắn" : "Liquid Glass inbox filter bar";
                String filterGlassNote = vietnamese
                    ? "Phủ kính lỏng khúc xạ trực tiếp khi cuộn danh sách hội thoại phía sau thanh tab phân loại"
                    : "Renders live refractive Liquid Glass behind the filter bar as conversations scroll beneath it";
                chipChildren[4] = ZaloUi.toggleRow(chipGroup, context, filterGlassLabel, "magic_stick",
                    prefs.getBoolean(ZaxorPrefs.INBOX_FILTER_GLASS, true), darkMode,
                    (button, checked) -> InboxFilter.setGlassBarEnabled(context, checked));
                ZaloUi.setRowNote(ZaloUi.rowTitle(chipChildren[4]), filterGlassLabel, filterGlassNote, darkMode);
                SettingsSearch.tagKeywords(chipChildren[4], "liquid glass inbox filter bar kinh long thanh loc");
            }

            String swipeTabsLabel = vietnamese ? "Vuốt trái/phải để chuyển tab lọc" : "Swipe left/right to switch filter tabs";
            String swipeTabsNote = vietnamese
                ? "Vuốt ngang trên danh sách hội thoại để chuyển giữa các tab phân loại chat thay vì chuyển thanh dock bên dưới"
                : "Swipe horizontally on the chat list to switch inbox filter tabs instead of switching bottom dock tabs";
            chipChildren[5] = ZaloUi.toggleRow(chipGroup, context, swipeTabsLabel, "chat",
                prefs.getBoolean(ZaxorPrefs.INBOX_FILTER_SWIPE_TABS, false), darkMode,
                (button, checked) -> InboxFilter.setSwipeTabsEnabled(context, checked));
            ZaloUi.setRowNote(ZaloUi.rowTitle(chipChildren[5]), swipeTabsLabel, swipeTabsNote, darkMode);
            SettingsSearch.tagKeywords(chipChildren[5], "swipe vuot trai phai chuyen tab phan loai chat dock luot ngang");

            String tagLabel = vietnamese ? "Tem chat tùy chỉnh (Chạy 100% nội bộ)" : "Local custom Chat Tags";
            String tagNote = vietnamese
                ? "Tự tạo tem màu (VIP, Công việc, Khách hàng...) gắn khi nhấn giữ hội thoại & lọc ngay trên thanh tab — không cần Zalo Business"
                : "Create custom colored tags, assign on chat long-press, and filter on the tab bar — works offline on any account";
            chipChildren[6] = ZaloUi.toggleRow(chipGroup, context, tagLabel, "grid_view",
                tagsOn, darkMode,
                (button, checked) -> {
                    ChatTags.setEnabled(context, checked);
                    if (chipChildren[7] != null) ZaloUi.setChildRowVisible(list, chipChildren[7], checked, true);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(chipChildren[6]), tagLabel, tagNote, darkMode);
            SettingsSearch.tagKeywords(chipChildren[6], "chat tag tem chat phan loai nhan mau custom local business");

            String badgeLabel = vietnamese ? "Hiện tem màu ngay trên dòng hội thoại" : "Show colored tag pills on chat rows";
            String badgeNote = vietnamese
                ? "Gắn viên thuốc tem màu nhỏ gọn đầu dòng xem trước tin nhắn trong danh sách hội thoại"
                : "Displays compact colored tag pills at the start of each tagged conversation preview row";
            View badgeRow = ZaloUi.toggleRow(chipGroup, context, badgeLabel, "chat",
                prefs.getBoolean(ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE, false), darkMode,
                (button, checked) -> ChatTags.setRowBadgeEnabled(context, checked));
            ZaloUi.setRowNote(ZaloUi.rowTitle(badgeRow), badgeLabel, badgeNote, darkMode);
            SettingsSearch.tagKeywords(badgeRow, "tem chat badge pill row preview nhan mau dong chat");

            String manageTitle = vietnamese ? "Quản lý tab phân loại (Sửa tên / Kéo sắp xếp / Đổi màu)" : "Manage custom tabs (Rename / Reorder / Color)";
            View manageRow = ZaloUi.row(context, manageTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
            TextView manageLabel = ZaloUi.rowTitle(manageRow);
            Runnable updateTagCountNote = () -> {
                int count = ChatTags.getTags(context).size();
                String note = vietnamese
                    ? count + " tem đang bật · Nhấn giữ hội thoại để gắn tem"
                    : count + " active tag(s) · Long-press any chat to assign";
                ZaloUi.setRowNote(manageLabel, manageTitle, note, ZaloUi.secondaryText(darkMode));
            };
            updateTagCountNote.run();
            manageRow.setOnClickListener(view -> ChatTags.showManagerDialog(context, darkMode, vietnamese, () -> {
                updateTagCountNote.run();
                updateVisibleTabsNote.run();
            }));
            SettingsSearch.tagKeywords(manageRow, "manage chat tags tem chat tao sua xoa mau phan loai");
            chipGroup.addView(manageRow);
            chipChildren[7] = manageRow;

            for (int idx = 0; idx < chipChildren.length; idx++) {
                boolean show = idx < 6 ? chipMasterOn : idx == 6 || tagsOn;
                if (chipChildren[idx] != null) {
                    chipChildren[idx].setVisibility(show ? View.VISIBLE : View.GONE);
                }
            }
        }
        if ((features2 & FEATURE2_UNLOCK_CHAT_LABELS) != 0) {
            String labelTitle = vietnamese ? "Mở khóa thẻ phân loại hội thoại (Nhãn chat)" : "Unlock conversation labels & filter";
            String labelNote = vietnamese
                ? "Mở khóa bộ lọc & trình quản lý thẻ phân loại (Chat Labels) cho tài khoản thường (cần khởi động lại Zalo)"
                : "Unlocks Comm4Work conversation tags, label manager, and label filtering (restart required)";
            View labelRow = ZaloUi.toggleRow(list, context, labelTitle, "grid_view",
                prefs.getBoolean(ZaxorPrefs.UNLOCK_CHAT_LABELS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.UNLOCK_CHAT_LABELS, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.UNLOCK_CHAT_LABELS, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(labelRow), labelTitle, labelNote, darkMode);
            SettingsSearch.tagKeywords(labelRow, "chat label tag filter business comm4work phan loai nhan the");
        }
        if ((features & FEATURE_MEDIA_BOX) != 0) {
            ZaloUi.toggleRow(list, context, mediaBoxLabel, "photo", prefs.getBoolean(ZaxorPrefs.HIDE_MEDIA_BOX, false), darkMode,
                (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDE_MEDIA_BOX, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
            });
            ZaloUi.toggleRow(list, context, vietnamese ? "Ghim hộp Người lạ lên đầu" : "Pin the Stranger box to the top", "photo",
                prefs.getBoolean(ZaxorPrefs.PIN_STRANGER_BOX, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.PIN_STRANGER_BOX, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_BUSINESS_BOX) != 0) {
            ZaloUi.toggleRow(list, context, businessBoxLabel, "business_suite", prefs.getBoolean(ZaxorPrefs.HIDE_BUSINESS_BOX, false),
                darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDE_BUSINESS_BOX, checked).apply();
                MessagesTab.refreshList(Patch.HIDE_BUSINESS_BOX_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_OA_MESSAGES) != 0) {
            LinearLayout oaGroup = ZaloUi.linkedRows(list, context, darkMode);
            ZaloUi.toggleRow(oaGroup, context, oaMessagesLabel, "hide", prefs.getBoolean(ZaxorPrefs.HIDE_OA_MESSAGES, false), darkMode,
                (button, checked) -> OfficialAccounts.setOAMessagesHidden(context, checked));
            ZaloUi.toggleRow(oaGroup, context, oaMuteLabel, "notif_off", prefs.getBoolean(ZaxorPrefs.MUTE_OA_MESSAGES, false), darkMode,
                (button, checked) -> OfficialAccounts.setOAMessagesMuted(context, checked));
            String oaAllowTitle = vietnamese
                ? "Danh sách OA ưu tiên (Ngân hàng VN, EVN, Giao hàng)"
                : "OA Allowlist Manager (VN Banks, EVN, Delivery)";
            String oaAllowNote = vietnamese
                ? "Giữ lại OA quan trọng (40+ ngân hàng, điện lực, nhà mạng, vận chuyển hoặc từ khóa tự thêm) dù đang ẩn OA rác"
                : "Keep essential OAs (40+ VN banks, utilities, carriers, or custom keywords) visible while blocking OA spam";
            View oaAllowRow = ZaloUi.row(context, oaAllowTitle, ZaloUi.zdsIcon(context, "shield", darkMode), true, darkMode, null);
            ZaloUi.setRowNote(ZaloUi.rowTitle(oaAllowRow), oaAllowTitle, oaAllowNote, darkMode);
            oaAllowRow.setOnClickListener(v -> OfficialAccounts.showAllowlistManager(context, darkMode, vietnamese));
            SettingsSearch.tagKeywords(oaAllowRow, "oa allowlist whitelist bank evn vcb tcb mb vietcombank ngan hang giu lai chan chon loc");
            oaGroup.addView(oaAllowRow);
        }
        if ((features & FEATURE_MUTE_MENTION_ALL) != 0) {
            String muteAllLabel = vietnamese ? "Chặn @All trong nhóm đã tắt thông báo" : "Block @All in muted chats";
            String muteAllNote = vietnamese ? "Chặn cả thông báo bắt buộc. Có thể đặt riêng trong Tùy chọn của từng nhóm"
                : "Also blocks forced notifications. Can be set per group in its options";
            View muteAll = ZaloUi.toggleRow(list, context, muteAllLabel, "mentioned_message",
                MuteMentionAll.isEnabledGlobally(context), darkMode,
                (button, checked) -> MuteMentionAll.setEnabledGlobally(context, checked));
            String muteQuietLabel = vietnamese ? "Chặn @All trong Giờ yên tĩnh & cuối tuần" : "Block @All during Quiet Hours & weekends";
            String muteQuietNote = vietnamese ? "Tự động tắt thông báo @All ngoài giờ làm việc và ngày nghỉ theo lịch Giờ yên tĩnh"
                : "Suppresses @All notifications outside working hours and on weekends per Quiet Hours schedule";
            View muteQuiet = ZaloUi.toggleRow(list, context, muteQuietLabel, "mentioned_message",
                prefs.getBoolean(ZaxorPrefs.MUTE_ALL_IN_QUIET_HOURS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.MUTE_ALL_IN_QUIET_HOURS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(muteQuiet), muteQuietLabel, muteQuietNote, darkMode);
            app.zaxor.extension.zalo.messages.AutoMute.addSettingsRows(list, context, darkMode, vietnamese);
            ZaloUi.setRowNote(ZaloUi.rowTitle(muteAll), muteAllLabel, muteAllNote, darkMode);
        }
        if ((features & FEATURE_MESSAGE_ADS) != 0) {
            ZaloUi.toggleRow(list, context, messageAdsLabel, "chat_block", prefs.getBoolean(ZaxorPrefs.HIDE_MESSAGE_ADS, false),
                darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDE_MESSAGE_ADS, checked).apply();
                ZaloRemoteConfig.invalidateCache();
                MessagesTab.refreshList(Patch.HIDE_ADS_IN_MESSAGES);
            });
        }
        if ((features & FEATURE_FRIEND_SUGGESTIONS) != 0) {
            String sugFriendLabel = vietnamese ? "Ẩn gợi ý kết bạn trong Tin nhắn" : "Hide friend suggestions in Messages";
            String sugFriendNote = vietnamese
                ? "Ẩn mục \"Làm quen với bạn mới\" / \"Có thể bạn quen\" ở cuối danh sách Tin nhắn"
                : "Hide \"People you may know\" friend suggestion cards from the Messages tab";
            View sugFriendRow = ZaloUi.toggleRow(list, context, sugFriendLabel, "contact",
                prefs.getBoolean(ZaxorPrefs.HIDE_FRIEND_SUGGESTIONS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_FRIEND_SUGGESTIONS, checked).apply();
                    MessagesTab.refreshList(Patch.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(sugFriendRow), sugFriendLabel, sugFriendNote, darkMode);
            SettingsSearch.tagKeywords(sugFriendRow, "friend suggest people may know goi y ket ban lam quen");
        }
        if ((features & FEATURE_FILTER_PROMO_NOTIFICATIONS) != 0) {
            String promoNotifLabel = vietnamese ? "Chặn thông báo Nhật ký, Khoảnh khắc & Zalo Video" : "Filter promo notifications";
            String promoNotifNote = vietnamese
                ? "Tin nhắn, cuộc gọi, kết bạn và sinh nhật vẫn hiện bình thường"
                : "Message, call, friend-request and birthday notifications stay unaffected";
            View promoNotif = ZaloUi.toggleRow(list, context, promoNotifLabel, "notif_off",
                prefs.getBoolean(ZaxorPrefs.FILTER_PROMO_NOTIFICATIONS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.FILTER_PROMO_NOTIFICATIONS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(promoNotif), promoNotifLabel, promoNotifNote, darkMode);
        }
        if ((features2 & FEATURE2_FAST_NOTIFICATIONS) != 0) {
            try {
                addFastNotificationsRows(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.FAST_NOTIFICATIONS, "ZaxorSettingsPage", "fast notifications rows failed", failure);
            }
        }
        if ((features2 & FEATURE2_SMART_AUTO_REPLY) != 0) {
            try {
                addSmartAutoReplyRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.SMART_AUTO_REPLY, "ZaxorSettingsPage", "smart auto-reply rows failed", failure);
            }
        }
        if ((features & FEATURE_NOTIFICATION_HISTORY) != 0) {
            LinearLayout notifGroup = ZaloUi.linkedRows(list, context, darkMode);
            String notifToggleLabel = vietnamese ? "Lưu lịch sử thông báo Zalo" : "Save Zalo notification history";
            String notifToggleNote = vietnamese
                ? "Tự động lưu cục bộ các thông báo Zalo trên máy (tối đa 500 mục, không tải lên mạng)"
                : "Record Zalo notifications locally on-device (max 500 entries, never uploaded)";
            View notifToggleRow = ZaloUi.toggleRow(notifGroup, context, notifToggleLabel, "notif",
                prefs.getBoolean(ZaxorPrefs.NOTIFICATION_HISTORY, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.NOTIFICATION_HISTORY, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(notifToggleRow), notifToggleLabel, notifToggleNote, darkMode);
            SettingsSearch.tagKeywords(notifToggleRow, "notification history log vault thong bao lich su");

            String notifViewerTitle = vietnamese ? "Xem lịch sử thông báo" : "View notification history";
            View notifViewerRow = ZaloUi.row(context, notifViewerTitle, ZaloUi.zdsIcon(context, "my_documents", darkMode),
                true, darkMode, null);
            TextView notifViewerLabel = ZaloUi.rowTitle(notifViewerRow);
            Runnable updateNotifNote = () -> {
                int saved = NotificationHistory.count(context);
                String note = saved > 0
                    ? (vietnamese ? "Đã lưu " + saved + " thông báo cục bộ trên máy" : saved + " notifications saved locally")
                    : (vietnamese ? "Chưa có thông báo nào được lưu" : "No notifications saved yet");
                ZaloUi.setRowNote(notifViewerLabel, notifViewerTitle, note, ZaloUi.secondaryText(darkMode));
            };
            updateNotifNote.run();
            notifViewerRow.setOnClickListener(view ->
                app.zaxor.extension.zalo.passcode.BiometricLock.guardSensitiveAction(context, notifViewerTitle,
                    () -> NotificationHistoryPage.show(context, darkMode, vietnamese, updateNotifNote)));
            SettingsSearch.tagKeywords(notifViewerRow, "notification history viewer log thong bao");
            notifGroup.addView(notifViewerRow);
        }
        if ((features & FEATURE_NOTIFICATION_COOLDOWN) != 0) {
            addNotificationCooldownRow(list, context, prefs, darkMode, vietnamese);
        }
        if ((features2 & FEATURE2_NOTIFICATION_PRIVACY_SHIELD) != 0) {
            addNotificationPrivacyRow(list, context, prefs, darkMode, vietnamese);
            if (LocalNotificationRules.isApplied()) LocalNotificationRules.rows(list, context, prefs, darkMode,
                AuroraI18n.resolveForAurora(context, vietnamese));
            if (Wave901.standaloneNotificationTools()) {
                String language = AuroraI18n.resolveForAurora(context, vietnamese);
                ConversationTools.notificationGroupRow(list, context, prefs, darkMode, language);
                Transparency.notificationPrivacyRows(list, context, prefs, darkMode, language);
            }
            String islandLabel = vietnamese
                ? "Thông báo trên Đảo Động (Dynamic Island / Magic Capsule)"
                : "Dynamic Island & Magic Capsule notifications";
            String islandNote = vietnamese
                ? "Hiển thị tin nhắn mới & cuộc gọi đến dạng viên thuốc Đảo Động (Android 16 Live Updates, Magic Capsule, Now Bar, HyperIsland & viên thuốc kính mờ trong app)"
                : "Surfaces incoming Zalo messages & calls on Dynamic Island / Magic Capsule / Now Bar (Android 16 Live Updates) plus a frosted in-app capsule pill";
            View islandRow = ZaloUi.toggleRow(list, context, islandLabel, "notif",
                app.zaxor.extension.zalo.messages.ZaloDynamicIsland.isEnabled(context), darkMode,
                (button, checked) -> app.zaxor.extension.zalo.messages.ZaloDynamicIsland.setEnabled(context, checked));
            ZaloUi.setRowNote(ZaloUi.rowTitle(islandRow), islandLabel, islandNote, darkMode);
            SettingsSearch.tagKeywords(islandRow, "dynamic island magic capsule now bar hyperisland dao dong thong bao cuoc goi");
        }
        if ((features2 & FEATURE2_NOTIFICATION_RULES) != 0) {
            try {
                addNotificationRulesRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.NOTIFICATION_RULES, "ZaxorSettingsPage", "notification rules rows failed", failure);
            }
        }
        if ((features2 & FEATURE2_CLEAN_CHAT_LIST) != 0) {
            try {
                addCleanChatListRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CLEAN_CHAT_LIST, "ZaxorSettingsPage", "clean chat list rows failed", failure);
            }
        }
        if ((features3 & FEATURE3_COMPACT_INBOX_LAYOUT) != 0) {
            if (Wave901.standaloneHighlightTools()) ConversationTools.highlightRows(list, context, prefs, darkMode,
                AuroraI18n.resolveForAurora(context, vietnamese));
            String compactLabel = vietnamese ? "Bố cục danh sách hội thoại gọn gàng" : "Compact inbox row layout";
            String compactNote = vietnamese
                ? "Thu gọn khoảng đệm mỗi dòng trong tab Tin nhắn để hiển thị nhiều hội thoại hơn cùng lúc trên màn hình"
                : "Tightens conversation row padding in the Messages tab so more chats fit on screen at once";
            View compactRow = ZaloUi.toggleRow(list, context, compactLabel, "grid_view",
                prefs.getBoolean(ZaxorPrefs.COMPACT_INBOX_LAYOUT, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.COMPACT_INBOX_LAYOUT, checked).apply();
                    MessagesTab.refreshList(Patch.COMPACT_INBOX_LAYOUT);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(compactRow), compactLabel, compactNote, darkMode);
            SettingsSearch.tagKeywords(compactRow, "compact inbox layout dense chat list bo cuc gon gang danh sach tin nhan");
        }
        if ((features & FEATURE_STRANGER_NOTIFICATIONS) != 0) {
            String strangerLabel = vietnamese ? "Thông báo tin nhắn người lạ" : "Stranger Box notifications";
            String strangerNote = vietnamese
                ? "Cho phép hiện thông báo ngoài ứng dụng khi có tin nhắn từ người lạ"
                : "Allow out-of-app notifications for messages in Stranger Box";
            View strangerRow = ZaloUi.toggleRow(list, context, strangerLabel, "notif",
                prefs.getBoolean(ZaxorPrefs.STRANGER_NOTIFICATIONS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.STRANGER_NOTIFICATIONS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(strangerRow), strangerLabel, strangerNote, darkMode);
        }
        if ((features2 & FEATURE2_HIDE_CHAT_LIST_CALL_BUTTON) != 0) {
            String callBackLabel = vietnamese ? "Ẩn nút gọi lại trên danh sách Tin nhắn" : "Hide call-back button in Messages list";
            String callBackNote = vietnamese
                ? "Ẩn nút gọi nhanh ở dòng cuộc gọi nhỡ ngoài màn hình Tin nhắn để tránh bấm nhầm gọi lại"
                : "Hides the 1-tap call-back button on missed-call conversation rows to prevent accidental calls";
            View callBackRow = ZaloUi.toggleRow(list, context, callBackLabel, "call",
                prefs.getBoolean(ZaxorPrefs.HIDE_CHAT_LIST_CALL_BUTTON, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_CHAT_LIST_CALL_BUTTON, checked).apply();
                    MessagesTab.refreshList(Patch.HIDE_CHAT_LIST_CALL_BUTTON);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(callBackRow), callBackLabel, callBackNote, darkMode);
            SettingsSearch.tagKeywords(callBackRow, "call back missed accidental inbox button goi lai nham");
        }
        if ((features2 & FEATURE2_HIDE_ZCLOUD_PROMPTS) != 0) {
            String zcLabel = vietnamese ? "Ẩn banner gạ nâng cấp zCloud & chấm đỏ" : "Hide zCloud upgrade banners & red dots";
            String zcNote = vietnamese
                ? "Chặn bảng nhắc bật/nâng cấp zCloud, banner IAP trong chi tiết sao lưu, cảnh báo mất dữ liệu & nạp zCloud ép buộc ở trang chủ"
                : "Suppresses zCloud migration sheets, backup-detail IAP banners, data-loss setup nags, forced home fetches, and Personal-tab red dots";
            View zcRow = ZaloUi.toggleRow(list, context, zcLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, checked).apply();
                    ZaloRemoteConfig.invalidateCache();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(zcRow), zcLabel, zcNote, darkMode);
            SettingsSearch.tagKeywords(zcRow, "zcloud cloud banner red dot upsell remind cham do iap backup");
        }
        if ((features2 & FEATURE2_BLOCK_RATING_PROMPTS) != 0) {
            String rateLabel = vietnamese ? "Chặn popup đánh giá cuộc gọi & đánh giá app" : "Block call rating & app review prompts";
            String rateNote = vietnamese
                ? "Tắt màn hình chấm điểm chất lượng cuộc gọi sau khi cúp máy và hộp thoại xin đánh giá 5 sao"
                : "Blocks the post-call quality rating dialog and Google Play in-app review prompts";
            View rateRow = ZaloUi.toggleRow(list, context, rateLabel, "notif_off",
                prefs.getBoolean(ZaxorPrefs.BLOCK_RATING_PROMPTS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.BLOCK_RATING_PROMPTS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(rateRow), rateLabel, rateNote, darkMode);
            SettingsSearch.tagKeywords(rateRow, "rating review star call feedback danh gia cuoc goi 5 sao");
        }
        if ((features2 & FEATURE2_DISABLE_BUILT_IN_DOH) != 0) {
            String dohLabel = vietnamese ? "Tắt DNS nội bộ của Zalo (dùng DNS máy)" : "Disable Zalo built-in DoH";
            String dohNote = vietnamese
                ? "Ngăn Zalo ép dùng DoH riêng để Private DNS / AdGuard / NextDNS trên máy hoạt động bình thường (cần khởi động lại Zalo)"
                : "Prevents Zalo from forcing its own DoH resolver so Android Private DNS / AdGuard / NextDNS works (restart required)";
            View dohRow = ZaloUi.toggleRow(list, context, dohLabel, "shield",
                prefs.getBoolean(ZaxorPrefs.DISABLE_BUILT_IN_DOH, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.DISABLE_BUILT_IN_DOH, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.DISABLE_BUILT_IN_DOH, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(dohRow), dohLabel, dohNote, darkMode);
            SettingsSearch.tagKeywords(dohRow, "dns doh private adguard nextdns vpn network mang");
        }
        if ((features2 & FEATURE2_UNLOCK_MY_CLOUD_PINNING) != 0) {
            String pinCloudLabel = vietnamese ? "Mở khóa ẩn My Cloud & ghim OA / người lạ" : "Unlock My Cloud hide & extra pinning";
            String pinCloudNote = vietnamese
                ? "Cho phép ẩn trò chuyện My Cloud bằng mã PIN và mở khóa ghim hội thoại OA, người lạ (tối đa 10)"
                : "Allows hiding My Cloud behind a PIN and unlocks pinning OA and stranger conversations (up to 10)";
            View pinCloudRow = ZaloUi.toggleRow(list, context, pinCloudLabel, "lock",
                prefs.getBoolean(ZaxorPrefs.UNLOCK_MY_CLOUD_PINNING, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.UNLOCK_MY_CLOUD_PINNING, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(pinCloudRow), pinCloudLabel, pinCloudNote, darkMode);
            SettingsSearch.tagKeywords(pinCloudRow, "my cloud hide pin oa stranger conversation an ghim dam may");
        }
        if ((features2 & FEATURE2_BLOCK_BACKGROUND_TRACKERS) != 0) {
            String trackLabel = vietnamese ? "Chặn theo dõi vị trí ngầm, CPU/RAM & chia sẻ dữ liệu" : "Block background location & telemetry trackers";
            String trackNote = vietnamese
                ? "Tắt lấy vị trí GPS ngầm, WebView/MainTab/Timeline tracking, QoS log, đồng bộ nhật ký danh bạ và tự đánh thức ZaloSDK (cần khởi động lại Zalo)"
                : "Disables passive GPS, CPU/RAM, WebView/MainTab/Timeline/contact trackers, remote-config logs, and ZaloSDK preload wakeups (restart required)";
            View trackRow = ZaloUi.toggleRow(list, context, trackLabel, "shield",
                prefs.getBoolean(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, checked).apply();
                    ZaloRemoteConfig.invalidateCache();
                    RestartPrompt.changed(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(trackRow), trackLabel, trackNote, darkMode);
            SettingsSearch.tagKeywords(trackRow, "tracker telemetry privacy location gps cpu ram memory webview wakeup sdk qos theo doi vi tri rieng tu");

            String rootLabel = vietnamese ? "Ẩn trạng thái Root & Jailbreak (Chống phát hiện Root)" : "Disable root detection";
            String rootNote = vietnamese
                ? "Báo thiết bị chưa root để chặn hộp thoại cảnh báo và cờ ROOTED/jailbroken trong báo cáo"
                : "Reports device as non-rooted to suppress root prompts and ROOTED/jailbroken flags";
            View rootRow = ZaloUi.toggleRow(list, context, rootLabel, "shield",
                prefs.getBoolean(ZaxorPrefs.DISABLE_ROOT_DETECTION, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.DISABLE_ROOT_DETECTION, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(rootRow), rootLabel, rootNote, darkMode);
            SettingsSearch.tagKeywords(rootRow, "root jailbreak magisk su disable root detection an root chong phat hien root");
        }
        if ((features2 & FEATURE2_BLOCK_ZALO_TRACKING_ENDPOINTS) != 0) {
            String netTrackLabel = vietnamese ? "Chặn máy chủ theo dõi, QoS & nhật ký ngầm Zalo" : "Block Zalo tracking & QoS endpoints";
            String netTrackNote = vietnamese
                ? "Ngắt các cổng thu thập QoS, ADS_PLATFORM, tải nhật ký theo dõi Zalo, WebView tracing và Google CCT telemetry mà không ảnh hưởng nhắn tin/gọi điện (cần khởi động lại Zalo)"
                : "Blocks Zalo QoS, ad-platform, tracking log upload, WebView tracing, and CCT transport telemetry endpoints without affecting chats or calls (restart required)";
            View netTrackRow = ZaloUi.toggleRow(list, context, netTrackLabel, "shield",
                prefs.getBoolean(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, checked).apply();
                    ZaloRemoteConfig.invalidateCache();
                    RestartPrompt.changed(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(netTrackRow), netTrackLabel, netTrackNote, darkMode);
            SettingsSearch.tagKeywords(netTrackRow, "tracking qos telemetry firebase cct ads endpoint firewall webview wakeup chan may chu theo doi");
        }
        if ((features & FEATURE_ZSTYLE_BUSINESS) != 0) {
            LinearLayout meCleanGroup = ZaloUi.linkedRows(list, context, darkMode);
            String zStyleLabel = vietnamese ? "Ẩn mục zStyle và quảng bá zBusiness" : "Hide zStyle & zBusiness promotions";
            String zStyleNote = vietnamese
                ? "Ẩn hội thoại zStyle trong Tin nhắn, biểu ngữ zBusiness/zStyle ở mục Cá nhân và quảng bá zStyle khi xem trang cá nhân"
                : "Hide zStyle conversation, zBusiness/zStyle promos in Personal tab, and profile-visit zStyle promos";
            View zStyleRow = ZaloUi.toggleRow(meCleanGroup, context, zStyleLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_ZSTYLE_BUSINESS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_ZSTYLE_BUSINESS, checked).apply();
                    ZaloRemoteConfig.invalidateCache();
                    MessagesTab.refreshList(Patch.HIDE_ZSTYLE_AND_ZBUSINESS);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(zStyleRow), zStyleLabel, zStyleNote, darkMode);

            String qrLabel = vietnamese ? "Ẩn Ví QR ở mục Cá nhân" : "Hide QR Wallet in Me tab";
            View qrRow = ZaloUi.toggleRow(meCleanGroup, context, qrLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_ME_QR_WALLET, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_ME_QR_WALLET, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(qrRow), qrLabel,
                vietnamese ? "Áp dụng khi mở lại mục Cá nhân" : "Applies when reopening the Me tab", darkMode);

            String zCloudLabel = vietnamese ? "Ẩn mục zCloud ở mục Cá nhân" : "Hide zCloud in Me tab";
            ZaloUi.toggleRow(meCleanGroup, context, zCloudLabel, "hide",
                prefs.getBoolean(ZaxorPrefs.HIDE_ME_ZCLOUD, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_ME_ZCLOUD, checked).apply();
                    ZaloRemoteConfig.invalidateCache();
                });

            String bizToolsLabel = vietnamese ? "Ẩn Công cụ kinh doanh ở mục Cá nhân" : "Hide Business Tools in Me tab";
            ZaloUi.toggleRow(meCleanGroup, context, bizToolsLabel, "business_suite",
                prefs.getBoolean(ZaxorPrefs.HIDE_ME_BUSINESS_TOOLS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_ME_BUSINESS_TOOLS, checked).apply());
        }
        // Chunk 3: Appearance + Sounds + Calls + Backup & Maps + Hidden Lab + Updates + Bug Log (detached)
        realList.postOnAnimation(() -> {
            if (!page.isShowing()) return;
        if ((features & (FEATURE_CUSTOM_FONT | FEATURE_APP_ICON | FEATURE_ACCENT_COLOR | FEATURE_AVATAR_COMET)) != 0
                || (features2 & (FEATURE2_CUSTOM_CHAT_TEXT_COLOR | FEATURE2_CUSTOM_APP_FONT_SCALE
                    | FEATURE2_CUSTOM_CHAT_WALLPAPER | FEATURE2_FORCE_HIGH_REFRESH_RATE)) != 0
                || (features3 & (FEATURE3_OLED_NIGHT_DIMMER | FEATURE3_DUAL_PANE_FOLDABLE)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Giao diện" : "Appearance", darkMode);
        }
        try {
            String lunarTitle = vietnamese ? "Lịch Âm Việt Nam (Xem lịch tháng)" : "Vietnamese Lunar Calendar";
            String lunarNote = VietnameseLunarCalendar.today().fullLabel(vietnamese);
            View lunarRow = ZaloUi.row(context, lunarTitle, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode), true, darkMode, null);
            ZaloUi.setRowNote(ZaloUi.rowTitle(lunarRow), lunarTitle, lunarNote, ZaloUi.secondaryText(darkMode));
            lunarRow.setOnClickListener(view -> VietnameseLunarCalendar.showCalendarDialog(context, darkMode, vietnamese));
            SettingsSearch.tagKeywords(lunarRow, "am lich viet nam lunar calendar tet mung 1 ram can chi lich thang");
            list.addView(lunarRow);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, "ZaxorSettingsPage", "lunar calendar row failed", failure);
        }
        if ((features2 & FEATURE2_CUSTOM_CHAT_TEXT_COLOR) != 0) {
            try {
                ChatTextColorPage.addRows(list, context, darkMode, vietnamese);
                TextBubbleLayout.addRows(list, context, darkMode);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CUSTOM_CHAT_TEXT_COLOR, "ZaxorSettingsPage", "chat text color rows failed", failure);
            }
        }
        if ((features2 & FEATURE2_CUSTOM_CHAT_WALLPAPER) != 0) {
            try {
                ChatWallpaperPage.addRow(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CUSTOM_CHAT_WALLPAPER, "ZaxorSettingsPage", "chat wallpaper row failed", failure);
            }
        }
        if ((features & FEATURE_AVATAR_COMET) != 0) {
            addAvatarCometRows(list, context, prefs, darkMode, vietnamese);
        }
        if ((features & FEATURE_APP_ICON) != 0) {
            View appIconRow = AppIconPage.settingsRow(context, darkMode, vietnamese);
            SettingsSearch.tagKeywords(appIconRow, "app icon disguise notes calculator calendar name nguy trang ten bieu tuong");
            list.addView(appIconRow);
        }
        if ((features & FEATURE_ACCENT_COLOR) != 0) {
            try {
                AccentColorPage.addRows(list, context, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CUSTOM_ACCENT_COLOR, "ZaxorSettingsPage", "accent color rows failed", failure);
            }
        }
        if ((features & FEATURE_CUSTOM_FONT) != 0) {
            String fontTitle = vietnamese ? "Phông chữ tùy chọn" : "Custom font";
            View fontItem = ZaloUi.row(context, fontTitle, ZaloUi.zdsIcon(context, "edit_text", darkMode), true, darkMode, null);
            TextView fontLabel = ZaloUi.rowTitle(fontItem);
            View resetFont = ZaloUi.row(context, vietnamese ? "Dùng phông chữ mặc định" : "Restore default font",
                ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
            // The restore row is linked under the font row and only appears once a custom font is chosen;
            // it expands in or collapses out (no animation on first render, before the page is attached).
            Runnable updateFontLabel = () -> {
                boolean selected = CustomFont.isSelected(context);
                ZaloUi.setChildRowVisible(list, resetFont, selected, true);
                String label = fontTitle + (selected ? (vietnamese ? " (đã chọn)" : " (selected)") : "");
                boolean pending = RestartPrompt.isPending(CustomFont.FONT);
                String note = pending ? (vietnamese ? "Đang chờ khởi động lại" : "Waiting for restart")
                    : (vietnamese ? "Cần khởi động lại để áp dụng" : "Restart required to apply");
                ZaloUi.setRowNote(fontLabel, label, note, pending ? ZaloUi.accentColor(darkMode)
                    : (ZaloUi.secondaryText(darkMode)));
            };
            fontItem.setOnClickListener(view -> {
                if (!CustomFont.pick(context, updateFontLabel)) {
                    Toast.makeText(context, vietnamese ? "Không thể mở trình chọn phông chữ" : "Cannot open font picker",
                        Toast.LENGTH_SHORT).show();
                }
            });
            resetFont.setOnClickListener(view -> {
                CustomFont.reset(context);
                updateFontLabel.run();
            });
            LinearLayout fontGroup = ZaloUi.linkedRows(list, context, darkMode);
            fontGroup.addView(fontItem);
            fontGroup.addView(resetFont);
            updateFontLabel.run();
        }
        if ((features2 & FEATURE2_CUSTOM_APP_FONT_SCALE) != 0) {
            try {
                addAppFontScaleRow(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CUSTOM_APP_FONT_SCALE, "ZaxorSettingsPage", "app font scale row failed", failure);
            }
        }
        if ((features2 & FEATURE2_FORCE_HIGH_REFRESH_RATE) != 0) {
            try {
                addHighRefreshRateRow(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.FORCE_HIGH_REFRESH_RATE, "ZaxorSettingsPage", "high refresh rate row failed", failure);
            }
        }
        if ((features3 & FEATURE3_OLED_NIGHT_DIMMER) != 0) {
            try {
                addOledNightDimmerRows(list, context, prefs, darkMode, vietnamese);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.OLED_NIGHT_DIMMER, "ZaxorSettingsPage", "oled night dimmer rows failed", failure);
            }
        }
        if ((features3 & FEATURE3_DUAL_PANE_FOLDABLE) != 0) {
            String dualLabel = vietnamese ? "Chia đôi màn hình cho máy gập & tablet" : "Adaptive Dual-Pane split layout (Foldables & Tablets)";
            String dualNote = vietnamese
                ? "Tự động chia bố cục 2 khung (38% danh sách / 62% khung chat) khi mở màn hình rộng ≥ 640dp và tự gập gọn khi đóng màn hình"
                : "Enables a responsive 38%/62% split Messages view on unfolded foldables and tablets (≥ 640dp) with auto-collapse on fold";
            View dualRow = ZaloUi.toggleRow(list, context, dualLabel, "grid_view",
                prefs.getBoolean(ZaxorPrefs.DUAL_PANE_FOLDABLE, false), darkMode,
                (b, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.DUAL_PANE_FOLDABLE, checked).apply();
                    app.zaxor.extension.zalo.ui.DualPaneFoldableLayout.refreshAll();
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(dualRow), dualLabel, dualNote, darkMode);
            SettingsSearch.tagKeywords(dualRow, "dual pane split screen foldable tablet galaxy fold ipad chia doi man hinh may gap");
        }
        if ((features & FEATURE_CUSTOM_SOUNDS) != 0 || (features2 & FEATURE2_PER_CONTACT_SOUNDS) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Âm thanh" : "Sounds", darkMode);
            if ((features & FEATURE_CUSTOM_SOUNDS) != 0) {
                addSoundRows(list, context, CustomSounds.NOTIFICATION, "notif",
                    vietnamese ? "Âm báo tin nhắn" : "Notification sound", darkMode, vietnamese);
                addSoundRows(list, context, CustomSounds.RINGTONE, "call",
                    vietnamese ? "Nhạc chuông cuộc gọi" : "Incoming-call ringtone", darkMode, vietnamese);
                String soundGuardLabel = vietnamese
                    ? "Chống Zalo tự xóa / reset âm báo tùy chọn"
                    : "Guard notification channels from sound reset";
                String soundGuardNote = vietnamese
                    ? "Ngăn Zalo tự ghi đè lại âm báo mặc định lên các kênh thông báo Android 8+ khi bạn đã chọn âm riêng"
                    : "Prevents Zalo from wiping or resetting custom Android 8+ NotificationChannel alert tones";
                View soundGuardRow = ZaloUi.toggleRow(list, context, soundGuardLabel, "shield",
                    prefs.getBoolean(ZaxorPrefs.GUARD_NOTIF_SOUND_RESET, true), darkMode,
                    (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.GUARD_NOTIF_SOUND_RESET, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(soundGuardRow), soundGuardLabel, soundGuardNote, darkMode);
                SettingsSearch.tagKeywords(soundGuardRow, "notification sound reset guard channel custom tone chong xoa reset am bao");
            }
            if ((features2 & FEATURE2_PER_CONTACT_SOUNDS) != 0) {
                String pcsTitle = vietnamese ? "Âm báo riêng theo từng người / nhóm" : "Per-contact custom alert sounds";
                View pcsRow = ZaloUi.row(context, pcsTitle, ZaloUi.zdsIcon(context, "notif", darkMode), true, darkMode, null);
                Runnable refreshPcs = () -> {
                    int cnt = app.zaxor.extension.zalo.sound.PerContactSounds.allConfigured(context).size();
                    String pcsSub = cnt > 0
                        ? (vietnamese ? "Đã cài âm báo riêng cho " + cnt + " hội thoại — chạm để quản lý"
                            : cnt + " conversations with custom alert sounds — tap to manage")
                        : (vietnamese ? "Gán âm báo riêng cho người yêu / sếp trong Tùy chọn (⋮) của đoạn chat"
                            : "Assign custom notification sounds per contact in Chat Info or Conversation menu");
                    ZaloUi.setRowNote(ZaloUi.rowTitle(pcsRow), pcsTitle, pcsSub, darkMode);
                };
                refreshPcs.run();
                pcsRow.setOnClickListener(v -> app.zaxor.extension.zalo.sound.PerContactSounds.showManagePage(
                    context, darkMode, vietnamese, refreshPcs));
                SettingsSearch.tagKeywords(pcsRow, "per contact sound ringtone vip am bao rieng nhac chuong");
                list.addView(pcsRow);
            }
        }
        if ((features & (FEATURE_CONFIRM_BEFORE_CALL | FEATURE_CALL_RECORDING | FEATURE_CALL_BACKGROUND | FEATURE_HIDE_CALL_ENDED_TOAST)) != 0
                || (features2 & (FEATURE2_BOOST_CALL_VOLUME | FEATURE2_ENHANCE_VIDEO_CALLS)) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Cuộc gọi" : "Calls", darkMode);
        }
        if ((features2 & FEATURE2_ENHANCE_VIDEO_CALLS) != 0) {
            LinearLayout vidCallGroup = ZaloUi.linkedRows(list, context, darkMode);
            String vidCallLabel = vietnamese ? "Nâng cấp gọi video (xoay ngang, làm đẹp & chặn RBT)" : "Enhance video calls (rotation, filter & no RBT)";
            String vidCallNote = vietnamese
                ? "Mở khóa xoay màn hình và bộ lọc làm đẹp khi gọi video, đồng thời ẩn banner nhạc chờ sau cuộc gọi (cần khởi động lại Zalo)"
                : "Unlocks video call rotation & beauty filters and suppresses post-call RBT upsell banners (restart required)";
            View vidCallRow = ZaloUi.toggleRow(vidCallGroup, context, vidCallLabel, "video",
                prefs.getBoolean(ZaxorPrefs.ENHANCE_VIDEO_CALLS, false), darkMode,
                (button, checked) -> {
                    prefs.edit().putBoolean(ZaxorPrefs.ENHANCE_VIDEO_CALLS, checked).apply();
                    RestartPrompt.changed(ZaxorPrefs.ENHANCE_VIDEO_CALLS, checked);
                });
            ZaloUi.setRowNote(ZaloUi.rowTitle(vidCallRow), vidCallLabel, vidCallNote, darkMode);
            SettingsSearch.tagKeywords(vidCallRow, "video call rotation beauty filter rbt banner goi video xoay man hinh lam dep");

            String beautyLabel = vietnamese ? "Studio Làm đẹp Video Call (Mịn da GPU)" : "Video Call Beauty Studio (GPU)";
            View[] beautyRowRef = { null };
            Runnable refreshBeautyRow = () -> {
                if (beautyRowRef[0] != null) {
                    ZaloUi.setRowNote(
                        ZaloUi.rowTitle(beautyRowRef[0]),
                        beautyLabel,
                        app.zaxor.extension.zalo.call.VideoCallBeautyFilter.formatSummary(context, vietnamese),
                        darkMode);
                }
            };
            beautyRowRef[0] = ZaloUi.row(context, beautyLabel, ZaloUi.zdsIcon(context, "magic_stick", darkMode),
                true, darkMode, null);
            beautyRowRef[0].setOnClickListener(v -> app.zaxor.extension.zalo.call.VideoCallBeautyFilter.showStudioDialog(
                context, darkMode, vietnamese, refreshBeautyRow));
            refreshBeautyRow.run();
            SettingsSearch.tagKeywords(beautyRowRef[0],
                "video call beauty filter skin smooth bilateral gpu lam dep min da sang da hong hao studio bo loc");
            vidCallGroup.addView(beautyRowRef[0]);
        }
        if ((features2 & FEATURE2_BOOST_CALL_VOLUME) != 0) {
            String boostLabel = vietnamese ? "Mở khóa tăng âm lượng cuộc gọi" : "Unlock in-call volume boost";
            String boostNote = vietnamese
                ? "Mở khóa hộp thoại tăng âm lượng cuộc gọi tích hợp của Zalo khi nhấn phím Tăng âm lượng ở mức tối đa"
                : "Unlocks Zalo's native in-call volume boost popup when pressing Volume Up at max call volume";
            View boostRow = ZaloUi.toggleRow(list, context, boostLabel, "call",
                prefs.getBoolean(ZaxorPrefs.BOOST_CALL_VOLUME, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.BOOST_CALL_VOLUME, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(boostRow), boostLabel, boostNote, darkMode);
            SettingsSearch.tagKeywords(boostRow, "call volume boost loud speaker tang am luong cuoc goi");
        }
        if ((features & FEATURE_CONFIRM_BEFORE_CALL) != 0) {
            String confirmCallLabel = vietnamese ? "Xác nhận trước khi gọi" : "Confirm before calling";
            String confirmCallNote = vietnamese
                ? "Hiện hộp thoại xác nhận khi nhấn nút gọi thoại, gọi video hoặc gọi nhóm"
                : "Ask for confirmation before placing voice, video, or group calls";
            View confirmCallRow = ZaloUi.toggleRow(list, context, confirmCallLabel, "call",
                prefs.getBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, true), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CONFIRM_BEFORE_CALL, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(confirmCallRow), confirmCallLabel, confirmCallNote, darkMode);
        }
        if ((features & FEATURE_HIDE_CALL_ENDED_TOAST) != 0) {
            String callToastLabel = vietnamese ? "Ẩn thông báo cuộc gọi kết thúc" : "Hide call ended toast";
            ZaloUi.toggleRow(list, context, callToastLabel, "notif_off",
                prefs.getBoolean(ZaxorPrefs.HIDE_CALL_ENDED_TOAST, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_CALL_ENDED_TOAST, checked).apply());
        }
        if ((features & FEATURE_CALL_BACKGROUND) != 0) {
            String callBackgroundLabel = vietnamese ? "Nền đen cho màn hình cuộc gọi" : "True-black call screen";
            String callBackgroundNote = vietnamese ? "Chỉ áp dụng khi dùng giao diện tối" : "Dark theme only";
            View callBackground = ZaloUi.toggleRow(list, context, callBackgroundLabel, "call",
                prefs.getBoolean(ZaxorPrefs.TRUE_BLACK_CALL_SCREEN, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.TRUE_BLACK_CALL_SCREEN, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(callBackground), callBackgroundLabel, callBackgroundNote, darkMode);
        }
        if ((features & FEATURE_CALL_RECORDING) != 0) addCallRecordingRows(list, context, prefs, darkMode, vietnamese);
        if ((features & FEATURE_BACKUP_INTERVAL) != 0
                || (features2 & FEATURE2_RESTORE_GOOGLE_DRIVE_BACKUP) != 0
                || (features3 & FEATURE3_GOOGLE_MAPS_MICROG) != 0) {
            ZaloUi.addGroup(list, context, vietnamese ? "Sao lưu & Bản đồ" : "Backup & Maps", darkMode);
            if ((features & FEATURE_BACKUP_INTERVAL) != 0) addBackupIntervalRow(list, context, prefs, darkMode, vietnamese);
            if ((features2 & FEATURE2_RESTORE_GOOGLE_DRIVE_BACKUP) != 0) {
                String driveLabel = vietnamese ? "Khôi phục mục sao lưu Google Drive bị ẩn" : "Restore hidden Google Drive backup UI";
                String driveNote = vietnamese
                    ? "Mở lại các mục sao lưu Google Drive đang bị ẩn hoặc khóa bảo trì trong Cài đặt Sao lưu của Zalo"
                    : "Unhides Zalo's hidden and maintenance-gated Google Drive backup UI sections";
                View driveRow = ZaloUi.toggleRow(list, context, driveLabel, "auto_clockwise",
                    prefs.getBoolean(ZaxorPrefs.RESTORE_GOOGLE_DRIVE_BACKUP, true), darkMode,
                    (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RESTORE_GOOGLE_DRIVE_BACKUP, checked).apply());
                ZaloUi.setRowNote(ZaloUi.rowTitle(driveRow), driveLabel, driveNote, darkMode);
                SettingsSearch.tagKeywords(driveRow, "google drive backup restore hidden sao luu khoi phuc");
            }
            {
                String photosSyncTitle = vietnamese
                    ? "Sao lưu Ảnh & Video 0 MB (Google Photos Mod)"
                    : "0 MB Photo & Video Sync (Google Photos Mod)";
                View photosSyncRow = ZaloUi.row(context, photosSyncTitle,
                    ZaloUi.zdsIcon(context, "photo", darkMode), true, darkMode, null);
                TextView photosSyncLabel = ZaloUi.rowTitle(photosSyncRow);
                Runnable refreshPhotosSync = () -> {
                    String sub = app.zaxor.extension.zalo.media.ZaloPhotosZeroMbSync.summaryLine(context, vietnamese)
                        + "\n" + (vietnamese
                            ? "Xuất ảnh & video Zalo ra Pictures/Zalo & Movies/Zalo (chống trùng SHA-256) để Google Photos Mod (Pixel XL) sao lưu 0 MB"
                            : "Exports Zalo photos & videos to Pictures/Zalo & Movies/Zalo (SHA-256 deduplicated) for 0 MB Pixel XL Google Photos backup");
                    ZaloUi.setRowNote(photosSyncLabel, photosSyncTitle, sub, darkMode);
                };
                refreshPhotosSync.run();
                photosSyncRow.setOnClickListener(v ->
                    app.zaxor.extension.zalo.media.ZaloPhotosZeroMbSync.showSyncDialog(
                        context, darkMode, vietnamese, refreshPhotosSync));
                SettingsSearch.tagKeywords(photosSyncRow,
                    "google photos mod pixel xl unlimited zero mb 0mb sao luu anh video khong ton dung luong");
                list.addView(photosSyncRow);
            }
            if ((features3 & FEATURE3_GOOGLE_MAPS_MICROG) != 0) {
                String mapsLabel = vietnamese
                    ? "Bản đồ vị trí qua MicroG (chống văng 16KB)"
                    : "Google Maps via MicroG (16KB crash-safe)";
                View[] mapsRowRef = { null };
                Runnable refreshMapsNote = () -> SETTINGS_BG.execute(() -> {
                    if (mapsRowRef[0] == null) return;
                    String status = app.zaxor.extension.zalo.backup.MapsMicroG.providerStatusSummary(context, vietnamese);
                    String mapsNote = status + "\n" + (vietnamese
                        ? "Tự kiểm tra căn lề 16KB trước khi nạp bản đồ để chống văng; hỗ trợ cả Google Maps API Key tùy chọn khi vá bằng Morphe"
                        : "Preflights 16KB ELF alignment before loading Maps; also supports custom Google Maps API Key patch option");
                    mapsRowRef[0].post(() -> ZaloUi.setRowNote(ZaloUi.rowTitle(mapsRowRef[0]), mapsLabel, mapsNote, darkMode));
                });
                mapsRowRef[0] = ZaloUi.toggleRow(list, context, mapsLabel, "pin",
                    prefs.getBoolean(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG, true), darkMode,
                    (button, checked) -> {
                        prefs.edit().putBoolean(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG, checked).apply();
                        RestartPrompt.changed(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG, checked);
                        refreshMapsNote.run();
                    });
                refreshMapsNote.run();
                SettingsSearch.tagKeywords(mapsRowRef[0], "google maps microg api key location mapbox 16kb crash vi tri ban do gui vi tri");
            }
        }
        if ((features3 & FEATURE3_HIDDEN_ZALO_FEATURES) != 0) {
            addHiddenZaloFeaturesRows(list, context, prefs, darkMode, vietnamese);
        }
        if ((features3 & FEATURE3_VISIBLE_PROFILE_IMAGE_EXPORT) != 0) {
            String language = AuroraI18n.resolveForAurora(context, vietnamese);
            DeviceTools.profileRows(list, context, prefs, darkMode, language);
        }
        if ((features3 & FEATURE3_WATCH_AUDIO) != 0) {
            DeviceTools.watchAudioRow(list, context, prefs, darkMode,
                AuroraI18n.resolveForAurora(context, vietnamese));
        }
        if ((features3 & FEATURE3_CONVERSATION_STYLE) != 0) {
            Studio.conversationStyleRows(list, context, prefs, darkMode,
                AuroraI18n.resolveForAurora(context, vietnamese));
        }
        // Experimental S3 ZVault removed; replaced by offline Local AES-256 (.kxv) Vault Studio in Command Studios Deck.
        // Always present with the page, not gated by a feature bit.
        try {
            addUpdateRows(list, context, features, darkMode, vietnamese);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.CORE, "ZaxorSettingsPage", "updates section failed", failure);
        }
        if (((features & FEATURE_BUG_LOG) != 0 && ZaxorLog.isAvailable())
                || (features2 & FEATURE2_RESTORE_DEV_TOOLS_MENU) != 0) {
            addBugLogRows(list, context, prefs, features, features2, darkMode, vietnamese);
        }
        ZaloUi.trimGroupDividers(list);
        if (hubActivity != null) {
            lastActiveSwitchCount = countActiveSwitches(list);
            AuroraControlHub.attach(hubActivity, page, new ZaloHubHost(
                    hubActivity, darkMode, vietnamese, list, hubCards, reopenRef[0] != null ? reopenRef[0] : () -> { }));
        } else {
            // No Activity to host the hub: show the plain rows.
            drainDetachedChildren(page, list, realList, null);
        }
        });
        });
        });
    }


    /** Moves children from a detached staging LinearLayout into the attached ScrollView list in 12-item slices. */
    private static void drainDetachedChildren(Dialog page, LinearLayout staging, LinearLayout target, Runnable onDone) {
        if (!page.isShowing()) return;
        int batch = Math.min(12, staging.getChildCount());
        for (int i = 0; i < batch; i++) {
            View child = staging.getChildAt(0);
            staging.removeViewAt(0);
            target.addView(child);
        }
        if (staging.getChildCount() > 0) {
            target.postOnAnimation(() -> drainDetachedChildren(page, staging, target, onDone));
        } else if (onDone != null) {
            target.postOnAnimation(() -> {
                if (page.isShowing()) onDone.run();
            });
        }
    }

    static int countActiveSwitches(View root) {
        if (root == null) return 0;
        boolean collapsedByAccordion = Boolean.TRUE.equals(root.getTag(0x5A584143));
        if (!collapsedByAccordion && !SettingsSearch.isNaturallyVisible(root)) return 0;
        if (root instanceof CompoundButton) return ((CompoundButton) root).isChecked() ? 1 : 0;
        if (!(root instanceof ViewGroup)) return 0;
        ViewGroup vg = (ViewGroup) root;
        int sum = 0;
        for (int i = 0; i < vg.getChildCount(); i++) {
            sum += countActiveSwitches(vg.getChildAt(i));
        }
        return sum;
    }



    static int uncheckAllSwitches(View root) {
        if (root instanceof CompoundButton) {
            CompoundButton cb = (CompoundButton) root;
            if (cb.isChecked()) {
                cb.setChecked(false);
                return 1;
            }
            return 0;
        }
        if (!(root instanceof ViewGroup)) return 0;
        ViewGroup vg = (ViewGroup) root;
        int count = 0;
        for (int i = 0; i < vg.getChildCount(); i++) count += uncheckAllSwitches(vg.getChildAt(i));
        return count;
    }

    /** "Customize liquid glass" child row: opens the dialog; the note shows the current style. */
    private static final String REPO_URL = "https://github.com/K4Z3X0R/kazexor-patches";

    private static final String REPO_NAME = "K4Z3X0R/kazexor-patches";

    /** The "KazeXor Patches" row fallback when Activity is unavailable. */
    private static void addAboutRow(ViewGroup list, Context context, boolean darkMode, boolean vietnamese) {
        View spacer = new View(context);
        spacer.setBackgroundColor(ZaloUi.section(context, darkMode));
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 8)));
        String brand = vietnamese ? "Tiện ích KazeXor" : "KazeXor Patches";
        View row = ZaloUi.row(context, brand, ZaxorAvatar.drawable(context, 32, darkMode), true,
            darkMode, null);
        TextView title = ZaloUi.rowTitle(row);
        ZaloUi.setRowNote(title, brand, REPO_NAME, ZaloUi.secondaryText(darkMode));
        if (title.getParent() instanceof LinearLayout) {
            LinearLayout content = (LinearLayout) title.getParent();
            View avatar = content.getChildAt(0);
            ViewGroup.MarginLayoutParams avatarParams = (ViewGroup.MarginLayoutParams) avatar.getLayoutParams();
            avatarParams.width = ZaloUi.px(context, 32);
            avatarParams.height = ZaloUi.px(context, 32);
            avatarParams.rightMargin = ZaloUi.px(context, 14);
            avatar.setLayoutParams(avatarParams);
            TextView version = ZaloUi.text(context, ZaxorBuildInfo.version(), darkMode);
            version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            version.setTextColor(ZaloUi.secondaryText(darkMode));
            version.setSingleLine(true);
            LinearLayout.LayoutParams versionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            versionParams.leftMargin = ZaloUi.px(context, 8);
            versionParams.rightMargin = ZaloUi.px(context, 8);
            // Before the trailing chevron.
            content.addView(version, content.getChildCount() - 1, versionParams);
        }
        row.setOnClickListener(view -> showInfo(context, darkMode, vietnamese));
        list.addView(row);
    }

    /**
     * "General": the "Rename settings entry" row. Its note shows the current name; saving a new one
     * renames this page's title and the entry row in Zalo's settings screen at once, no restart.
     */
    private static void addGeneralRows(LinearLayout list, Dialog page, EntryState state, boolean[] restartPrompted,
            boolean[] reopeningForTheme, Map<String, Object> restartSnapshot,
            boolean[] navigationTabsChanged, boolean[] liquidGlassChanged,
            Context context, boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Chung" : "General", darkMode);

        // Global Master Pause (Biometric App Lock & Recents Privacy stay strictly immune)
        String pauseTitle = vietnamese ? "Tạm dừng toàn bộ tinh chỉnh (Master Pause)" : "Master Pause (pause all tweaks)";
        String pauseNote = vietnamese
            ? "Tạm thời quay về Zalo gốc mà không mất cấu hình (Khóa sinh trắc học vẫn luôn hoạt động)"
            : "Temporarily pause Zalo Aurora tweaks without losing settings (Biometric App Lock remains immune)";
        View pauseRow = ZaloUi.toggleRow(list, context, pauseTitle, "pause",
            ZaxorPrefs.isMasterPaused(context), darkMode, (btn, checked) -> {
                ZaxorPrefs.setMasterPaused(context, checked);
                Toast.makeText(context,
                    checked
                        ? (vietnamese ? "Đã tạm dừng tinh chỉnh Zalo Aurora (Khóa sinh trắc học vẫn bảo vệ)" : "Zalo Aurora tweaks paused (Biometric Lock remains active)")
                        : (vietnamese ? "Đã bật lại tinh chỉnh Zalo Aurora" : "Zalo Aurora tweaks resumed"),
                    Toast.LENGTH_SHORT).show();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(pauseRow), pauseTitle, pauseNote, darkMode);
        SettingsSearch.tagKeywords(pauseRow, "master pause tam dung tat ca goc stock");

        // Unified Language control now lives in the Hero Bento Dock (1-slot auto-detect + 222+ picker).
        String title = vietnamese ? "Đổi tên mục cài đặt" : "Rename settings entry";
        Drawable icon = ZaloUi.zdsIcon(context, "edit", darkMode);
        if (icon == null) icon = ZaloUi.zdsIcon(context, "edit_text", darkMode);
        View row = ZaloUi.row(context, title, icon, true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        View pageTitle = page.findViewById(android.R.id.content).findViewWithTag(ZaloUi.PAGE_TITLE_TAG);
        Runnable update = () -> {
            String name = SettingsLabel.current(context);
            ZaloUi.setRowNote(label, title, name, ZaloUi.secondaryText(darkMode));
            if (pageTitle instanceof TextView) ((TextView) pageTitle).setText(name);
            if (state.title != null) state.title.setText(name);
        };
        update.run();
        row.setOnClickListener(view -> SettingsLabelDialog.show(context, darkMode, vietnamese, update));
        list.addView(row);

        String backupTitle = vietnamese ? "Sao lưu cấu hình Zaxor" : "Backup Zaxor settings";
        String backupNote = vietnamese
            ? "Xuất toàn bộ cài đặt Zaxor ra tệp JSON trong Download/Zaxor"
            : "Export Zaxor preferences to a JSON file in Download/Zaxor";
        View backupRow = ZaloUi.row(context, backupTitle, ZaloUi.zdsIcon(context, "download", darkMode),
            true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(backupRow), backupTitle, backupNote, darkMode);
        backupRow.setOnClickListener(view -> {
            backupRow.setEnabled(false);
            SettingsBackup.exportToDownloads(context, saved -> {
                backupRow.setEnabled(true);
                if (saved == null) {
                    Toast.makeText(context,
                        vietnamese ? "Không thể sao lưu cấu hình Zaxor" : "Unable to backup Zaxor settings",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                android.app.Activity activity = ZaloEnv.activityOf(context);
                if (saved.uri != null && activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    ZaloUi.confirm(activity, darkMode,
                        vietnamese ? "Đã sao lưu cấu hình" : "Settings backed up",
                        vietnamese
                            ? "Đã lưu " + saved.exportedCount + " thiết lập tại:\n" + saved.displayPath
                            : "Saved " + saved.exportedCount + " settings to:\n" + saved.displayPath,
                        vietnamese ? "Đóng" : "Close",
                        vietnamese ? "Chia sẻ" : "Share",
                        null,
                        () -> SettingsBackup.shareBackup(activity, vietnamese, saved.uri));
                } else {
                    Toast.makeText(context,
                        (vietnamese ? "Đã lưu cấu hình tại: " : "Backup saved to: ") + saved.displayPath,
                        Toast.LENGTH_LONG).show();
                }
            });
        });
        list.addView(backupRow);

        String restoreTitle = vietnamese ? "Khôi phục cấu hình Zaxor" : "Restore Zaxor settings";
        String restoreNote = vietnamese
            ? "Nhập lại cài đặt từ tệp sao lưu JSON đã xuất trước đó"
            : "Import preferences from a previously exported JSON backup";
        View restoreRow = ZaloUi.row(context, restoreTitle, ZaloUi.zdsIcon(context, "retry", darkMode),
            true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(restoreRow), restoreTitle, restoreNote, darkMode);
        restoreRow.setOnClickListener(view -> BiometricLock.guardSensitiveAction(context,
            vietnamese ? "Xác thực để khôi phục cấu hình" : "Authenticate to restore settings",
            () -> {
                Runnable onRestored = () -> {
                    update.run();
                    if (OnlineStatus.isOnlinePatchAvailable()) {
                        try {
                            boolean hideOnline = ZaxorPrefs.rawBool(context, ZaxorPrefs.HIDE_ONLINE_STATUS, false);
                            if (hideOnline) {
                                if (!ZaxorPrefs.of(context).contains(ZaxorPrefs.SAVED_ONLINE_SHARING)) {
                                    ZaxorPrefs.of(context).edit()
                                        .putBoolean(ZaxorPrefs.SAVED_ONLINE_SHARING, OnlineStatus.originalOnlineSharing()).apply();
                                }
                                OnlineStatus.applyOriginalOnlineSharing(false);
                                OnlineStatus.publishOnlineState(103);
                            }
                        } catch (LinkageError | RuntimeException ignored) { }
                    }
                    CleanChatList.invalidateCache();
                    restartPrompted[0] = true;
                    page.dismiss();
                };
                if (!SettingsBackup.pickAndRestore(context, darkMode, vietnamese, onRestored)) {
                    Toast.makeText(context,
                        vietnamese ? "Không thể mở trình chọn tệp sao lưu" : "Cannot open backup file picker",
                        Toast.LENGTH_SHORT).show();
                }
            }));
        list.addView(restoreRow);

        String fullVaultTitle = vietnamese
            ? "Sao lưu toàn phần mã hóa AES-256 (.kxbackup)"
            : "Encrypted full Aurora Vault backup (.kxbackup)";
        String fullVaultNote = vietnamese
            ? "Gói toàn bộ cài đặt, ghi chú cuộc gọi, lá chắn VIP, lịch nhắc, tem chat, dấu trang & kho tin thu hồi vào tệp mã hóa mật khẩu (AES-256-GCM)"
            : "Bundles settings, call recording notes/tags, Call Shield VIPs, reminders, tags, bookmarks & recalled vault into an AES-256-GCM archive";
        View fullVaultRow = ZaloUi.row(context, fullVaultTitle, ZaloUi.zdsIcon(context, "lock", darkMode),
            true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(fullVaultRow), fullVaultTitle, fullVaultNote, darkMode);
        SettingsSearch.tagKeywords(fullVaultRow, "encrypted full backup vault kxbackup aes256 restore sao luu toan phan ma hoa khoi phuc");
        fullVaultRow.setOnClickListener(view -> BiometricLock.guardSensitiveAction(context,
            vietnamese ? "Xác thực để mở Sao lưu mã hóa" : "Authenticate for Encrypted Backup",
            () -> EncryptedFullBackup.showBackupManager(context, darkMode, vietnamese, () -> {
                update.run();
                CleanChatList.invalidateCache();
                restartPrompted[0] = true;
                page.dismiss();
            })));
        list.addView(fullVaultRow);

        String resetTitle = vietnamese ? "Khôi phục cài đặt mặc định" : "Reset all settings to defaults";
        String resetNote = vietnamese
            ? "Đưa mọi tùy chọn Zaxor về mặc định (giữ nguyên lịch sử thu hồi, thông báo và khóa hội thoại)"
            : "Restore default Zaxor toggles (preserves recall/notification vaults and per-chat locks)";
        View resetRow = ZaloUi.row(context, resetTitle, ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode),
            false, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(resetRow), resetTitle, resetNote, darkMode);
        SettingsSearch.tagKeywords(resetRow, "reset default factory khoi phuc mac dinh");
        resetRow.setOnClickListener(view -> {
            Runnable showConfirm = () -> ZaloUi.confirm(context, darkMode,
                vietnamese ? "Khôi phục cài đặt mặc định?" : "Reset all Zaxor settings?",
                vietnamese
                    ? "Tất cả tùy chọn Zaxor sẽ trở về mặc định. Lịch sử tin thu hồi, lịch sử thông báo, khóa sinh trắc học và dữ liệu tài khoản sẽ được giữ nguyên."
                    : "All Zaxor preferences will be reset to defaults. Recall history, notification history, biometric lock, and account data remain untouched.",
                vietnamese ? "Hủy" : "Cancel",
                vietnamese ? "Khôi phục" : "Reset",
                null,
                () -> {
                    int removed = SettingsReset.resetAll(context);
                    update.run();
                    MessageShield.refreshAll();
                    RecentsPrivacy.refreshAll();
                    HighRefreshRate.refreshAll();
                    ChatWallpaper.refreshAll();
                    InboxFilter.resetSessionDefault();
                    StickerSendGuard.reset();
                    NotificationCooldown.reset();
                    CleanChatList.invalidateCache();
                    Toast.makeText(context,
                        vietnamese
                            ? "Đã đặt lại " + removed + " thiết lập về mặc định!"
                            : "Reset " + removed + " settings to defaults!",
                        Toast.LENGTH_SHORT).show();
                    restartPrompted[0] = true;
                    page.dismiss();
                    RestartPrompt.ask(context, darkMode, null);
                });
            BiometricLock.guardSensitiveAction(context,
                vietnamese ? "Xác thực để đặt lại cài đặt" : "Authenticate to reset settings",
                showConfirm);
        });
        list.addView(resetRow);
    }

    /** Opens the Aurora X0R About, Live Metrics & Integrated Changelog glass modal. */
    private static void showInfo(Context context, boolean darkMode, boolean vietnamese) {
        android.app.Activity act = ZaloEnv.activityOf(context);
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            int applied = Long.bitCount(lastFeatures) + Long.bitCount(lastFeatures2) + Long.bitCount(lastFeatures3);
            int active = 0;
            try {
                SharedPreferences sp = ZaxorPrefs.of(context);
                if (sp != null) {
                    for (Object v : sp.getAll().values()) {
                        if (Boolean.TRUE.equals(v)) active++;
                    }
                }
            } catch (Throwable ignored) { }
            AuroraAboutDialog.show(act, ZaloUi.brandSpec(context), active, Math.max(applied, active), vietnamese);
            return;
        }
        String patchVersion = ZaxorBuildInfo.version();
        String zaloVersion = zaloVersion(context);
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 22), ZaloUi.px(context, 20), ZaloUi.px(context, 16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, darkMode));
        background.setCornerRadius(ZaloUi.px(context, 12));
        box.setBackground(background);
        View avatar = new View(context);
        avatar.setBackground(ZaxorAvatar.drawable(context, 72, darkMode));
        box.addView(avatar, new LinearLayout.LayoutParams(ZaloUi.px(context, 72), ZaloUi.px(context, 72)));
        TextView heading = ZaloUi.text(context, vietnamese ? "Tiện ích KazeXor" : "KazeXor Patches", darkMode);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingParams.topMargin = ZaloUi.px(context, 12);
        box.addView(heading, headingParams);
        TextView repo = ZaloUi.text(context, REPO_NAME, darkMode);
        repo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        repo.setTextColor(ZaloUi.secondaryText(darkMode));
        repo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams repoParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        repoParams.topMargin = ZaloUi.px(context, 2);
        box.addView(repo, repoParams);
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 6), ZaloUi.px(context, 14), ZaloUi.px(context, 6));
        GradientDrawable panelBackground = new GradientDrawable();
        panelBackground.setColor(ZaloUi.section(context, darkMode));
        panelBackground.setCornerRadius(ZaloUi.px(context, 10));
        panel.setBackground(panelBackground);
        addInfoLine(panel, context, darkMode, vietnamese ? "Phiên bản KazeXor" : "Patch version", patchVersion);
        addInfoLine(panel, context, darkMode, vietnamese ? "Phiên bản Zalo" : "Zalo version", zaloVersion);
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.topMargin = ZaloUi.px(context, 16);
        panelParams.bottomMargin = ZaloUi.px(context, 18);
        box.addView(panel, panelParams);
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView close = ZaloUi.button(context, vietnamese ? "Đóng" : "Close", false, darkMode);
        TextView github = ZaloUi.button(context, vietnamese ? "Mã nguồn" : "GitHub", false, darkMode);
        TextView report = ZaloUi.button(context, vietnamese ? "Báo lỗi" : "Report bug", true, darkMode);
        TextView[] buttons = { close, github, report };
        for (int index = 0; index < buttons.length; index++) {
            TextView button = buttons[index];
            button.setPadding(ZaloUi.px(context, 8), button.getPaddingTop(), ZaloUi.px(context, 8), button.getPaddingBottom());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            if (index > 0) params.leftMargin = ZaloUi.px(context, 8);
            actions.addView(button, params);
        }
        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        close.setOnClickListener(view -> dialog.dismiss());
        github.setOnClickListener(view -> openLink(context, REPO_URL));
        report.setOnClickListener(view -> {
            dialog.dismiss();
            if (ZaxorLog.isAvailable()) {
                FeedbackDialog.show(context, darkMode, vietnamese);
            } else {
                openLink(context, REPO_URL + "/issues/new?template=bug_report.yml"
                    + "&patch-version=" + urlEncode(patchVersion) + "&zalo-version=" + urlEncode(zaloVersion));
            }
        });
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(context, 48),
            ZaloUi.px(context, 320));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** One label/value line of the info dialog's panel, the value right-aligned. */
    private static void addInfoLine(LinearLayout panel, Context context, boolean darkMode, String label, String value) {
        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, ZaloUi.px(context, 8), 0, ZaloUi.px(context, 8));
        TextView name = ZaloUi.text(context, label, darkMode);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        app.zaxor.aurora.AuroraTextSafety.configureTitle(name, 2);
        line.addView(name, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
        TextView shown = ZaloUi.text(context, value, darkMode);
        shown.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        shown.setTextColor(ZaloUi.secondaryText(darkMode));
        app.zaxor.aurora.AuroraTextSafety.configureSubtitle(shown, 2);
        shown.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams shownParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.1f);
        shownParams.setMarginStart(ZaloUi.px(context, 12));
        line.addView(shown, shownParams);
        panel.addView(line);
    }

    /** {@code versionName (versionCode)} of the running Zalo, or "unknown". */
    private static String zaloVersion(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            return info.versionName + " (" + code + ")";
        } catch (Exception failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, "ZaxorSettingsPage", "Zalo version unavailable", failure);
            return "unknown";
        }
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException failure) {
            return "";
        }
    }

    private static void openLink(Context context, String url) {
        Browser.open(context, url, Patch.CORE);
    }

    /**
     * Call recording rows of the "Calls" group: the record button, auto-record with its voice/video/group
     * children, then the recording options. The options only show while recording can happen (record
     * button shown or auto-record on); hidden rows keep their stored values.
     */
    private static void addCallRecordingRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        List<View> options = new ArrayList<>();
        Runnable updateOptions = () -> {
            boolean recording = prefs.getBoolean(ZaxorPrefs.CALL_RECORDING, false)
                || prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_AUTO, false);
            for (View option : options) ZaloUi.setChildRowVisible(list, option, recording, true);
        };
        ZaloUi.toggleRow(list, context, vietnamese ? "Hiện nút ghi âm" : "Show record button", "mic",
            prefs.getBoolean(ZaxorPrefs.CALL_RECORDING, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING, checked).apply();
                updateOptions.run();
            });
        boolean autoRecord = prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_AUTO, false);
        LinearLayout autoGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] autoChildren = { null, null, null };
        ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Tự động ghi âm cuộc gọi" : "Auto-record calls", "auto_clockwise",
            autoRecord, darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_AUTO, checked).apply();
                for (View child : autoChildren) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
                updateOptions.run();
            });
        autoChildren[0] = ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Cuộc gọi thoại" : "Voice calls", "call",
            prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_VOICE, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_VOICE, checked).apply());
        autoChildren[1] = ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Cuộc gọi video" : "Video calls", "video",
            prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_VIDEO, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_VIDEO, checked).apply());
        // Group calls are recorded through WebRTC's Java audio path; off by default.
        autoChildren[2] = ZaloUi.toggleRow(autoGroup, context, vietnamese ? "Cuộc gọi nhóm" : "Group calls", "group",
            prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_GROUP, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_GROUP, checked).apply());
        for (View child : autoChildren) child.setVisibility(autoRecord ? View.VISIBLE : View.GONE);

        // Recording options.
        String audioFormatTitle = vietnamese ? "Định dạng âm thanh" : "Audio format";
        View audioFormat = ZaloUi.row(context, audioFormatTitle, ZaloUi.zdsIcon(context, "voice_to_text", darkMode), true,
            darkMode, null);
        TextView audioFormatLabel = ZaloUi.rowTitle(audioFormat);
        Runnable updateAudioFormat = () -> {
            boolean[] warning = { false };
            String note = AudioFormatDialog.summary(context, vietnamese, warning);
            ZaloUi.setRowNote(audioFormatLabel, audioFormatTitle, note,
                warning[0] ? CodecChoice.WARNING : ZaloUi.secondaryText(darkMode));
        };
        audioFormat.setOnClickListener(view -> AudioFormatDialog.show(context, darkMode, vietnamese, updateAudioFormat));
        list.addView(audioFormat);
        updateAudioFormat.run();
        options.add(audioFormat);

        boolean videoRecord = prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_VIDEO, false);
        LinearLayout videoGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] videoChildren = { null, null };
        String videoLabel = vietnamese ? "Ghi hình cuộc gọi video" : "Record video of video calls";
        View videoRow = ZaloUi.toggleRow(videoGroup, context, videoLabel, "video", videoRecord, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_VIDEO, checked).apply();
                for (View child : videoChildren) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(videoRow), videoLabel, vietnamese
            ? "Lưu tệp MP4 có hình và tiếng, chỉ ghi khi đang mở màn hình cuộc gọi. Có thể gây giật trên máy yếu. Tắt để chỉ ghi âm"
            : "Saves an mp4 with picture and sound, only while the call screen is open. May lag on weak phones. Off records audio only", darkMode);
        String qualityTitle = vietnamese ? "Chất lượng video" : "Video quality";
        View quality = ZaloUi.row(context, qualityTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        TextView qualityLabel = ZaloUi.rowTitle(quality);
        Runnable updateQuality = () -> {
            boolean[] warning = { false };
            String note = VideoQualityDialog.summary(context, vietnamese, warning);
            ZaloUi.setRowNote(qualityLabel, qualityTitle, note,
                warning[0] ? CodecChoice.WARNING : ZaloUi.secondaryText(darkMode));
        };
        quality.setOnClickListener(view -> VideoQualityDialog.show(context, darkMode, vietnamese, updateQuality));
        videoGroup.addView(quality);
        videoChildren[0] = quality;
        updateQuality.run();
        quality.setVisibility(videoRecord ? View.VISIBLE : View.GONE);

        String remoteOnlyLabel = vietnamese
            ? "Chỉ ghi hình đối phương (ẩn khung camera của mình)"
            : "Record remote video only (omit self PiP)";
        String remoteOnlyNote = vietnamese
            ? "Bỏ qua khung hình nhỏ camera trước của bạn khi xuất bản ghi video call"
            : "Omits your local front-camera picture-in-picture overlay from recorded video calls";
        videoChildren[1] = ZaloUi.toggleRow(videoGroup, context, remoteOnlyLabel, "video",
            prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_REMOTE_ONLY, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_REMOTE_ONLY, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(videoChildren[1]), remoteOnlyLabel, remoteOnlyNote, darkMode);
        SettingsSearch.tagKeywords(videoChildren[1], "call recording remote only hide self pip chi ghi hinh doi phuong camera");
        videoChildren[1].setVisibility(videoRecord ? View.VISIBLE : View.GONE);
        options.add(videoGroup);

        boolean autoSend = prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_SEND, false);
        LinearLayout sendGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] deleteItem = { null };
        String autoSendLabel = vietnamese ? "Tự động gửi bản ghi cho người nhận" : "Auto-send recording to the other person";
        View autoSendRow = ZaloUi.toggleRow(sendGroup, context, autoSendLabel, "share", autoSend, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_AUTO_SEND, checked).apply();
                if (deleteItem[0] != null) ZaloUi.setChildRowVisible(list, deleteItem[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(autoSendRow), autoSendLabel,
            vietnamese ? "Gửi dạng tệp vào cuộc trò chuyện khi kết thúc cuộc gọi" : "Sent as a file to your chat when the call ends", darkMode);
        String deleteLabel = vietnamese ? "Xóa bản ghi trên máy sau khi gửi" : "Delete recording after sending";
        deleteItem[0] = ZaloUi.toggleRow(sendGroup, context, deleteLabel, "delete",
            prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_DELETE_AFTER_SEND, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_DELETE_AFTER_SEND, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(deleteItem[0]), deleteLabel,
            vietnamese ? "Chỉ xóa khi đã gửi thành công" : "Only after the send succeeds", darkMode);
        deleteItem[0].setVisibility(autoSend ? View.VISIBLE : View.GONE);
        options.add(sendGroup);

        boolean showProgress = prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_PROGRESS, true);
        LinearLayout progressGroup = ZaloUi.linkedRows(list, context, darkMode);
        View[] postToastItem = { null };
        String progressLabel = vietnamese ? "Hiện tiến trình xử lý bản ghi" : "Show recording progress";
        View progressRow = ZaloUi.toggleRow(progressGroup, context, progressLabel, "info_circle",
            showProgress, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_PROGRESS, checked).apply();
                if (postToastItem[0] != null) ZaloUi.setChildRowVisible(list, postToastItem[0], !checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(progressRow), progressLabel, vietnamese
            ? "Hiện cửa sổ tiến trình khi lưu và gửi bản ghi. Tắt để ghi âm im lặng (không hiện thông báo nhỏ)"
            : "Popup while a call recording is saved and sent. Off keeps call recording completely silent", darkMode);
        SettingsSearch.tagKeywords(progressRow, "call recording progress silent popup thong bao tien trinh ghi am im lang");

        String postToastLabel = vietnamese ? "Hiện thông báo nhỏ (Toast) sau khi ghi âm" : "Show short post-recording toasts";
        postToastItem[0] = ZaloUi.toggleRow(progressGroup, context, postToastLabel, "notif",
            prefs.getBoolean(ZaxorPrefs.CALL_RECORDING_POST_TOAST, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_RECORDING_POST_TOAST, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(postToastItem[0]), postToastLabel, vietnamese
            ? "Tắt (mặc định): ẩn hoàn toàn thông báo nhỏ khi lưu/chuyển ghi âm. Bật để hiện thông báo ngắn"
            : "Off (default): suppresses all small save/status toasts. On restores brief Toast notifications", darkMode);
        SettingsSearch.tagKeywords(postToastItem[0], "call recording toast silent quiet thong bao nho ghi am cuoc goi");
        postToastItem[0].setVisibility(showProgress ? View.GONE : View.VISIBLE);
        options.add(progressGroup);

        String saveFolderTitle = vietnamese ? "Thư mục lưu bản ghi" : "Recordings folder";
        View saveFolder = ZaloUi.row(context, saveFolderTitle, ZaloUi.zdsIcon(context, "my_documents", darkMode),
            true, darkMode, null);
        TextView saveFolderLabel = ZaloUi.rowTitle(saveFolder);
        View resetFolder = ZaloUi.row(context, vietnamese ? "Dùng thư mục mặc định" : "Use default folder",
            ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
        Runnable updateFolder = () -> {
            String custom = RecordingFolder.describe(context);
            String note = custom != null ? custom
                : "Music/ + Movies/ZaloRecordings" + (vietnamese ? " (mặc định)" : " (default)");
            ZaloUi.setRowNote(saveFolderLabel, saveFolderTitle, note, custom != null
                ? ZaloUi.accentColor(darkMode) : (ZaloUi.secondaryText(darkMode)));
            resetFolder.setVisibility(custom != null ? View.VISIBLE : View.GONE);
            ZaloUi.trimGroupDividers(list);
        };
        saveFolder.setOnClickListener(view -> {
            if (!RecordingFolder.pick(context, updateFolder)) {
                Toast.makeText(context, vietnamese ? "Không thể mở trình chọn thư mục" : "Cannot open folder picker",
                    Toast.LENGTH_SHORT).show();
            }
        });
        resetFolder.setOnClickListener(view -> {
            RecordingFolder.reset(context);
            updateFolder.run();
            Toast.makeText(context, vietnamese ? "Đã quay về thư mục mặc định" : "Back to the default folder",
                Toast.LENGTH_SHORT).show();
        });
        LinearLayout folderGroup = ZaloUi.linkedRows(list, context, darkMode);
        folderGroup.addView(saveFolder);
        folderGroup.addView(resetFolder);
        updateFolder.run();
        options.add(folderGroup);

        View libraryRow = ZaloUi.row(context, vietnamese ? "Thư viện bản ghi cuộc gọi" : "Call recording library",
            ZaloUi.zdsIcon(context, "voice_to_text", darkMode), true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(libraryRow),
            vietnamese ? "Thư viện bản ghi cuộc gọi" : "Call recording library",
            vietnamese ? "Lọc cuộc gọi đến/đi, khung giờ, nghe lại hoặc nhấn giữ đoạn chat → Cuộc gọi ghi âm"
                : "Filter incoming/outgoing calls & time slots, play, or long-press any chat → Call recordings", darkMode);
        libraryRow.setOnClickListener(view -> BiometricLock.guardSensitiveAction(context,
            vietnamese ? "Xác thực để mở thư viện bản ghi" : "Authenticate to open recording library",
            () -> RecordingLibrary.show(context, darkMode, vietnamese)));
        SettingsSearch.tagKeywords(libraryRow, "call recording library player audio video thu vien ghi am nghe lai");
        list.addView(libraryRow);

        String shieldTitle = vietnamese ? "Lá chắn cuộc gọi lạ & Giờ nghỉ" : "Smart Call Shield & Quiet Hours";
        View shieldRow = ZaloUi.row(context, shieldTitle, ZaloUi.zdsIcon(context, "shield", darkMode),
            true, darkMode, null);
        TextView shieldLabel = ZaloUi.rowTitle(shieldRow);
        Runnable updateShield = () -> ZaloUi.setRowNote(shieldLabel, shieldTitle,
            SmartCallShield.summary(context, vietnamese), darkMode);
        updateShield.run();
        shieldRow.setOnClickListener(view -> SmartCallShield.showSettingsPage(context, darkMode, vietnamese, updateShield));
        SettingsSearch.tagKeywords(shieldRow, "call shield block stranger quiet hours vip la chan cuoc goi la gio nghi tat chuong tu choi");
        list.addView(shieldRow);

        String announceLabel = vietnamese ? "Đọc tên người gọi khi có cuộc gọi đến" : "Announce caller name on incoming call";
        String announceNote = vietnamese ? "Dùng giọng nói hệ thống (TTS) đọc tên người đang gọi tới"
            : "Speaks the incoming caller's name using system Text-to-Speech";
        View announceRow = ZaloUi.toggleRow(list, context, announceLabel, "call_incoming",
            prefs.getBoolean(ZaxorPrefs.CALL_ANNOUNCE_CALLER, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CALL_ANNOUNCE_CALLER, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(announceRow), announceLabel, announceNote, darkMode);
        SettingsSearch.tagKeywords(announceRow, "announce caller name tts doc ten nguoi goi cuoc goi den giong noi");

        String syncBlockedLabel = vietnamese ? "Đồng bộ ẩn người bị chặn (Tin nhắn & Cuộc gọi)" : "Sync blocked users across Notifications & Calls";
        String syncBlockedNote = vietnamese ? "Ẩn toàn bộ thông báo và chặn cuộc gọi của người trong danh sách chặn; tắt để hiện lại"
            : "Hides notifications and silences calls from your blocked list; toggle off to restore";
        View syncBlockedRow = ZaloUi.toggleRow(list, context, syncBlockedLabel, "block_user",
            prefs.getBoolean(ZaxorPrefs.SYNC_BLOCKED_CONTACTS, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.SYNC_BLOCKED_CONTACTS, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(syncBlockedRow), syncBlockedLabel, syncBlockedNote, darkMode);
        SettingsSearch.tagKeywords(syncBlockedRow, "sync blocked contacts an tin nhan cuoc goi nguoi bi chan nhom group");

        String retentionTitle = vietnamese ? "Tự động xóa bản ghi cũ" : "Auto-delete old recordings";
        View retentionRow = ZaloUi.row(context, retentionTitle, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode),
            true, darkMode, null);
        TextView retentionLabel = ZaloUi.rowTitle(retentionRow);
        int[] retentionChoices = { 0, 30, 60, 90 };
        String[] retentionLabels = vietnamese
            ? new String[] { "Tắt (giữ mãi)", "Sau 30 ngày", "Sau 60 ngày", "Sau 90 ngày" }
            : new String[] { "Off (keep forever)", "After 30 days", "After 60 days", "After 90 days" };
        Runnable updateRetention = () -> {
            int cur = RecordingRetention.retentionDays(context);
            int idx = 0;
            for (int i = 0; i < retentionChoices.length; i++) {
                if (retentionChoices[i] == cur) { idx = i; break; }
            }
            ZaloUi.setRowNote(retentionLabel, retentionTitle, retentionLabels[idx], ZaloUi.secondaryText(darkMode));
        };
        updateRetention.run();
        retentionRow.setOnClickListener(view -> {
            int cur = RecordingRetention.retentionDays(context);
            int checkedIdx = 0;
            for (int i = 0; i < retentionChoices.length; i++) {
                if (retentionChoices[i] == cur) { checkedIdx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, retentionTitle,
                vietnamese ? "Tự động dọn bản ghi cuộc gọi cũ hơn giới hạn" : "Auto-delete recordings older than threshold",
                retentionLabels, checkedIdx, which -> {
                    int days = retentionChoices[which];
                    prefs.edit().putInt(ZaxorPrefs.CALL_RECORDING_RETENTION_DAYS, days).apply();
                    updateRetention.run();
                    if (days > 0) RecordingRetention.maybeSweepAsync(context);
                });
        });
        SettingsSearch.tagKeywords(retentionRow, "call recording retention auto delete cleanup days tu xoa ban ghi cu");
        list.addView(retentionRow);
        options.add(retentionRow);

        View folder = ZaloUi.row(context, vietnamese ? "Mở thư mục bản ghi" : "Open recordings folder",
            ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        folder.setOnClickListener(view -> CallRecorder.openFolder(context));
        list.addView(folder);
        options.add(folder);

        // First render: plain visibility, the page is not attached yet so nothing animates.
        boolean recording = prefs.getBoolean(ZaxorPrefs.CALL_RECORDING, false) || autoRecord;
        for (View option : options) option.setVisibility(recording ? View.VISIBLE : View.GONE);
    }

    /**
     * "Message input lines": 1-25 lines before the chat input scrolls (larger values are clamped to 25),
     * 0 for as tall as the space up to the header. Read when the input changes state, so a change shows
     * the next time a chat's input grows.
     */
    private static void addMessageInputLinesRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String label = vietnamese ? "Số dòng ô nhập tin nhắn" : "Message input lines";
        String fill = vietnamese ? "0 = cao tối đa" : "0 = as tall as possible";
        ZaloForm.numberRow(list, context, darkMode, vietnamese, prefs, ZaxorPrefs.MESSAGE_INPUT_LINES, label, "full_view",
            vietnamese
                ? "Số dòng ô nhập hiện trước khi cuộn, từ 1 đến " + MessageInputLines.MAX_LINES
                    + ". Nhập 0 để ô nhập cao tối đa, tới thanh tiêu đề. Mặc định " + MessageInputLines.DEFAULT_LINES + "."
                : "Lines the input shows before it scrolls, 1 to " + MessageInputLines.MAX_LINES
                    + ". Enter 0 to let it grow up to the chat header. Default " + MessageInputLines.DEFAULT_LINES + ".",
            vietnamese ? "Số dòng" : "Lines",
            value -> {
                int lines = MessageInputLines.clamp(value);
                if (lines == MessageInputLines.FILL) return vietnamese ? "Cao tối đa (0)" : "As tall as possible (0)";
                return lines + (vietnamese ? " dòng · " : (lines == 1 ? " line · " : " lines · ")) + fill;
            },
            MessageInputLines.DEFAULT_LINES, MessageInputLines.FILL, MessageInputLines.MAX_LINES, true,
            Patch.MESSAGE_INPUT_LINES, "ZaxorSettingsPage");
    }

    private static View addLiquidGlassCustomizeRow(LinearLayout group, Context context, boolean darkMode,
            boolean vietnamese, Runnable onAfterApply) {
        String title = vietnamese ? "Tuỳ chỉnh kính lỏng" : "Customize liquid glass";
        View item = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(item);
        Runnable updateNote = () -> {
            try {
                ZaloUi.setRowNote(label, title, LiquidGlassDialog.styleName(LiquidGlassNav.GlassConfig.fromPrefs(context), vietnamese),
                    ZaloUi.secondaryText(darkMode));
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, "ZaxorSettingsPage", "style note failed", failure);
                label.setText(title);
            }
            if (onAfterApply != null) {
                try {
                    onAfterApply.run();
                } catch (RuntimeException ignored) { }
            }
        };
        updateNote.run();
        item.setOnClickListener(view -> LiquidGlassDialog.show(context, darkMode, vietnamese, updateNote));
        group.addView(item);
        return item;
    }

    private static void syncRowSwitch(ViewGroup container, boolean checked) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View ch = container.getChildAt(i);
            if (ch instanceof android.widget.CompoundButton) {
                android.widget.CompoundButton cb = (android.widget.CompoundButton) ch;
                if (cb.isChecked() != checked) cb.setChecked(checked);
                return;
            }
            if (ch instanceof ViewGroup) {
                syncRowSwitch((ViewGroup) ch, checked);
            }
        }
    }

    /**
     * "Updates": the new-patch notification toggle with its two linked children, "Receive preview
     * versions" and "Check for updates now", hidden while notifications are off (the preview value is kept).
     */
    private static void addUpdateRows(LinearLayout list, Context context, long features, boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Cập nhật" : "Updates", darkMode);
        SharedPreferences prefs = ZaxorPrefs.of(context);
        if ((features & FEATURE_HIDE_UPDATE_PROMPTS) != 0) {
            String hideZaloUpdLabel = vietnamese ? "Chặn thông báo cập nhật Zalo gốc" : "Hide Zalo update prompts";
            String hideZaloUpdNote = vietnamese
                ? "Ẩn chấm đỏ cảnh báo, thông báo nhắc cập nhật và cửa sổ cập nhật của Zalo gốc"
                : "Suppress Zalo's native update reminders, warning red dots, and Play update popups";
            View hideZaloUpdRow = ZaloUi.toggleRow(list, context, hideZaloUpdLabel, "notif_off",
                prefs.getBoolean(ZaxorPrefs.HIDE_ZALO_UPDATE_PROMPTS, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.HIDE_ZALO_UPDATE_PROMPTS, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(hideZaloUpdRow), hideZaloUpdLabel, hideZaloUpdNote, darkMode);
        }
        boolean notify = UpdateChecker.isNotifyEnabled(context);
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View[] children = { null, null };
        String notifyLabel = vietnamese ? "Thông báo bản cập nhật mới" : "New patch notifications";
        View notifyRow = ZaloUi.toggleRow(group, context, notifyLabel, "notif", notify, darkMode, (button, checked) -> {
            prefs.edit().putBoolean(ZaxorPrefs.UPDATE_NOTIFY, checked).apply();
            for (View child : children) {
                if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
            }
        });
        String channelLabel = UpdateChecker.isInstalledPreview()
            ? (vietnamese ? "Thử nghiệm" : "Preview")
            : (vietnamese ? "Ổn định" : "Stable");
        ZaloUi.setRowNote(ZaloUi.rowTitle(notifyRow), notifyLabel, (vietnamese ? "Đang dùng " : "Using ")
            + UpdateChecker.installedVersion() + " · " + channelLabel, darkMode);

        String previewLabel = vietnamese ? "Nhận bản thử nghiệm" : "Receive preview versions";
        children[0] = ZaloUi.toggleRow(group, context, previewLabel, "flag", UpdateChecker.isPreviewEnabled(context),
            darkMode, (button, checked) -> UpdateChecker.setPreviewEnabled(context, checked));
        ZaloUi.setRowNote(ZaloUi.rowTitle(children[0]), previewLabel,
            vietnamese ? "Bản thử nghiệm, có thể còn lỗi" : "Test builds, may have bugs", darkMode);

        String checkLabel = vietnamese ? "Kiểm tra cập nhật ngay" : "Check for updates now";
        View check = ZaloUi.row(context, checkLabel, ZaloUi.zdsIcon(context, "retry", darkMode), false, darkMode, null);
        TextView checkTitle = ZaloUi.rowTitle(check);
        Runnable updateCheckNote = () -> ZaloUi.setRowNote(checkTitle, checkLabel, UpdateChecker.isChecking()
            ? (vietnamese ? "Đang kiểm tra…" : "Checking…")
            : (vietnamese ? "Lần kiểm tra gần nhất: " : "Last checked: ")
                + lastCheckedText(UpdateChecker.lastCheck(context), vietnamese), darkMode);
        updateCheckNote.run();
        check.setOnClickListener(view -> {
            if (UpdateChecker.isChecking()) return;
            UpdateChecker.checkNow(context, updateCheckNote);
            updateCheckNote.run();
        });
        group.addView(check);
        children[1] = check;
        for (View child : children) child.setVisibility(notify ? View.VISIBLE : View.GONE);
    }

    /** "just now" within the hour, then whole hours ago; "never" without a check. */
    private static String lastCheckedText(long last, boolean vietnamese) {
        if (last <= 0) return vietnamese ? "chưa có" : "never";
        long hours = Math.max(0, System.currentTimeMillis() - last) / (60L * 60 * 1000);
        if (hours < 1) return vietnamese ? "vừa xong" : "just now";
        return vietnamese ? hours + " giờ trước" : hours + " h ago";
    }

    private static void addAvatarCometRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        View[] children = new View[4];
        boolean master = prefs.getBoolean(ZaxorPrefs.AVATAR_COMET_ENABLED, false);
        String masterLabel = vietnamese ? "Viền sao băng cho ảnh đại diện" : "Avatar comet border";
        String masterNote = vietnamese
            ? "Vòng sáng sao băng chuyển động quanh ảnh đại diện"
            : "Animated glowing comet trail around avatars";
        View masterRow = ZaloUi.toggleRow(group, context, masterLabel, "magic_stick", master, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.AVATAR_COMET_ENABLED, checked).apply();
                for (View child : children) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(masterRow), masterLabel, masterNote, darkMode);

        children[0] = ZaloUi.toggleRow(group, context,
            vietnamese ? "Hiện trong khung trò chuyện" : "Show in chat screen", "chat",
            prefs.getBoolean(ZaxorPrefs.AVATAR_COMET_CHAT, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.AVATAR_COMET_CHAT, checked).apply());
        children[1] = ZaloUi.toggleRow(group, context,
            vietnamese ? "Hiện trong danh sách tin nhắn" : "Show in message list", "contact",
            prefs.getBoolean(ZaxorPrefs.AVATAR_COMET_LIST, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.AVATAR_COMET_LIST, checked).apply());

        children[3] = ChatAvatarComet.preview(context);
        group.addView(children[3], new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        String colorTitle = vietnamese ? "Màu sao băng" : "Comet color";
        View colorRow = ZaloUi.row(context, colorTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        TextView colorLabel = ZaloUi.rowTitle(colorRow);
        int count = ChatAvatarComet.colorCount();
        String[] colorLabels = new String[count];
        for (int i = 0; i < count; i++) colorLabels[i] = ChatAvatarComet.colorName(i, vietnamese);
        Runnable updateColorNote = () -> {
            int current = ChatAvatarComet.clampColor(ZaxorPrefs.integer(context, ZaxorPrefs.AVATAR_COMET_COLOR, 0));
            ZaloUi.setRowNote(colorLabel, colorTitle, ChatAvatarComet.colorName(current, vietnamese),
                ZaloUi.secondaryText(darkMode));
        };
        updateColorNote.run();
        colorRow.setOnClickListener(view -> {
            int current = ChatAvatarComet.clampColor(ZaxorPrefs.integer(context, ZaxorPrefs.AVATAR_COMET_COLOR, 0));
            ZaloUi.showGlassSingleChoice(context, colorTitle,
                vietnamese ? "Chọn màu dải sao băng quay quanh ảnh đại diện" : "Pick comet glow trail color",
                colorLabels, current, which -> {
                    prefs.edit().putInt(ZaxorPrefs.AVATAR_COMET_COLOR, which).apply();
                    children[3].invalidate();
                    updateColorNote.run();
                });
        });
        group.addView(colorRow);
        children[2] = colorRow;
        for (View child : children) child.setVisibility(master ? View.VISIBLE : View.GONE);
    }

    private static void addVideoLimitRow(LinearLayout group, Context context, SharedPreferences prefs, boolean darkMode) {
        String title = ConversationTools.label(context, "Outgoing video bitrate limit", "Giới hạn bitrate video gửi đi");
        String note = ConversationTools.label(context,
            "Applies only when Zalo compresses video. This limit takes priority over both quality options above.",
            "Chỉ áp dụng khi Zalo nén video. Giới hạn này được ưu tiên hơn cả hai tùy chọn chất lượng ở trên.");
        int[] rates = ZaxorExtras.videoLimitsMbps();
        String[] labels = new String[rates.length];
        labels[0] = ConversationTools.label(context, "Automatic", "Tự động");
        for (int i = 1; i < rates.length; i++) labels[i] = rates[i] + " Mbps";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "video", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        java.util.function.IntSupplier selection = () -> java.util.Arrays.binarySearch(rates,
            ZaxorExtras.normalizeVideoLimit(ZaxorPrefs.integer(context, ZaxorPrefs.VIDEO_LIMIT_MBPS, 0)));
        Runnable refresh = () -> ZaloUi.setRowNote(label, title, labels[selection.getAsInt()], darkMode);
        refresh.run();
        row.setOnClickListener(view -> ZaloUi.showGlassSingleChoice(context, title, note, labels,
            selection.getAsInt(), which -> {
                if (which < 0 || which >= rates.length) return;
                prefs.edit().putInt(ZaxorPrefs.VIDEO_LIMIT_MBPS, rates[which]).apply();
                refresh.run();
            }));
        SettingsSearch.tagKeywords(row, "video bitrate mbps limit data gioi han toc do bit tiet kiem dung luong");
        group.addView(row);
    }

    private static void addNotificationCooldownRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Chống rung/chuông thông báo liên thanh" : "Notification burst cooldown";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "notif_off", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        int[] choices = { 0, 5, 15, 30, 60 };
        String[] labels = vietnamese
            ? new String[] { "Tắt (mặc định)", "5 giây", "15 giây", "30 giây", "60 giây" }
            : new String[] { "Off (default)", "5 seconds", "15 seconds", "30 seconds", "60 seconds" };
        Runnable updateNote = () -> {
            int cur = NotificationCooldown.cooldownSeconds(context);
            String note;
            if (cur <= 0) {
                note = vietnamese
                    ? "Tắt · Mọi tin nhắn gửi liên tiếp đều đổ chuông/rung bình thường"
                    : "Off · Every consecutive message chimes/vibrates normally";
            } else {
                note = vietnamese
                    ? "Im lặng tin nhắn kế tiếp từ cùng hội thoại trong " + cur + " giây (vẫn hiện thông báo, không tắt cuộc gọi)"
                    : "Silences rapid consecutive messages from the same chat for " + cur + "s (calls unaffected)";
            }
            ZaloUi.setRowNote(label, title, note, ZaloUi.secondaryText(darkMode));
        };
        updateNote.run();
        row.setOnClickListener(view -> {
            int cur = NotificationCooldown.cooldownSeconds(context);
            int checkedIdx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) {
                    checkedIdx = i;
                    break;
                }
            }
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Giảm rung/chuông liên tiếp từ cùng một hội thoại" : "Cooldown between repeated chimes from the same chat",
                labels, checkedIdx, which -> {
                    prefs.edit().putInt(ZaxorPrefs.NOTIFICATION_COOLDOWN_SEC, choices[which]).apply();
                    NotificationCooldown.reset();
                    updateNote.run();
                });
        });
        SettingsSearch.tagKeywords(row, "notification cooldown burst spam silent vibrate thong bao rung chuong lien tiep");
        list.addView(row);
    }

    private static void addHeaderFoldDelayRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Tự thu gọn lại sau" : "Fold back after";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        int[] choices = { 5, 10, 15 };
        String[] labels = vietnamese
            ? new String[] { "5 giây", "10 giây", "15 giây" }
            : new String[] { "5 seconds", "10 seconds", "15 seconds" };
        Runnable updateNote = () -> ZaloUi.setRowNote(label, title,
            ZaxorPrefs.integer(context, ZaxorPrefs.COLLAPSE_CHAT_HEADER_SECONDS, 5) + (vietnamese ? " giây" : " seconds"),
            ZaloUi.secondaryText(darkMode));
        updateNote.run();
        row.setOnClickListener(view -> {
            int current = ZaxorPrefs.integer(context, ZaxorPrefs.COLLAPSE_CHAT_HEADER_SECONDS, 5);
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Thời gian các nút hiện sau khi chạm ⋮" : "How long the buttons stay after tapping ⋮",
                labels, current == 15 ? 2 : current == 10 ? 1 : 0, which -> {
                    prefs.edit().putInt(ZaxorPrefs.COLLAPSE_CHAT_HEADER_SECONDS, choices[which]).apply();
                    updateNote.run();
                });
        });
        SettingsSearch.tagKeywords(row, "header fold delay seconds thu gon thoi gian nut");
        list.addView(row);
    }

    private static void addAppFontScaleRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Tỷ lệ cỡ chữ riêng cho Zalo" : "Custom Zalo font scale";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "edit_text", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        int[] choices = { 0, 89, 100, 110, 121, 133, 146, 160 };
        String[] labels = vietnamese
            ? new String[] { "Mặc định (theo Zalo / hệ thống)", "89% (Nhỏ gọn)", "100% (Chuẩn)", "110% (Vừa lớn)", "121% (Lớn)", "133% (Rất lớn)", "146% (Cực lớn)", "160% (Siêu lớn)" }
            : new String[] { "Default (Zalo / system)", "89% (Compact)", "100% (Standard)", "110% (Medium-large)", "121% (Large)", "133% (Very large)", "146% (Extra large)", "160% (Maximum)" };
        Runnable updateNote = () -> {
            int cur = ZaxorExtras.normalizeAppFontScalePercent(ZaxorPrefs.integer(context, ZaxorPrefs.APP_FONT_SCALE_PERCENT, 0));
            int idx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { idx = i; break; }
            }
            boolean pending = RestartPrompt.isPending(ZaxorPrefs.APP_FONT_SCALE_PERCENT);
            String suffix = pending
                ? (vietnamese ? " · Đang chờ khởi động lại" : " · Waiting for restart")
                : (vietnamese ? " · Cần khởi động lại để áp dụng" : " · Restart required");
            ZaloUi.setRowNote(label, title, labels[idx] + suffix,
                pending ? ZaloUi.accentColor(darkMode) : ZaloUi.secondaryText(darkMode));
        };
        updateNote.run();
        row.setOnClickListener(view -> {
            int cur = ZaxorExtras.normalizeAppFontScalePercent(ZaxorPrefs.integer(context, ZaxorPrefs.APP_FONT_SCALE_PERCENT, 0));
            int checkedIdx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { checkedIdx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Cần khởi động lại Zalo để áp dụng tỷ lệ chữ mới" : "Restart Zalo to apply custom font scale",
                labels, checkedIdx, which -> {
                    int picked = choices[which];
                    prefs.edit().putInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, picked).apply();
                    RestartPrompt.changed(ZaxorPrefs.APP_FONT_SCALE_PERCENT, picked);
                    updateNote.run();
                });
        });
        SettingsSearch.tagKeywords(row, "font size scale ratio text zoom co chu ty le phong to thu nho");
        list.addView(row);
    }

    private static void addBackupIntervalRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Chu kỳ tự động sao lưu Google Drive" : "Auto Drive backup interval";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        int[] hourChoices = { 0, 1, 3, 6, 12 };
        String[] labels = vietnamese
            ? new String[] { "Mặc định (Zalo gốc - 24 giờ)", "Mỗi 1 giờ", "Mỗi 3 giờ", "Mỗi 6 giờ", "Mỗi 12 giờ" }
            : new String[] { "Default (Zalo - 24 hours)", "Every 1 hour", "Every 3 hours", "Every 6 hours", "Every 12 hours" };
        Runnable updateNote = () -> {
            int current = ZaxorPrefs.integer(context, ZaxorPrefs.BACKUP_INTERVAL_HOURS, 0);
            int idx = 0;
            for (int i = 0; i < hourChoices.length; i++) {
                if (hourChoices[i] == current) { idx = i; break; }
            }
            ZaloUi.setRowNote(label, title, labels[idx], ZaloUi.secondaryText(darkMode));
        };
        updateNote.run();
        row.setOnClickListener(view -> {
            int current = ZaxorPrefs.integer(context, ZaxorPrefs.BACKUP_INTERVAL_HOURS, 0);
            int checked = 0;
            for (int i = 0; i < hourChoices.length; i++) {
                if (hourChoices[i] == current) { checked = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Tần suất tự đồng bộ sao lưu lên Google Drive" : "Automatic Google Drive backup cadence",
                labels, checked, which -> {
                    prefs.edit().putInt(ZaxorPrefs.BACKUP_INTERVAL_HOURS, hourChoices[which]).apply();
                    updateNote.run();
                });
        });
        list.addView(row);
    }

    private static CompoundButton findSwitch(View view) {
        if (view instanceof CompoundButton) return (CompoundButton) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            CompoundButton found = findSwitch(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    private static View addDefaultInboxFilterRow(LinearLayout group, Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Bộ lọc mặc định khi mở Tin nhắn" : "Default inbox filter on launch";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        InboxFilter.Mode[] modes = InboxFilter.supportedModeOptions(true);
        String[] labels = new String[modes.length];
        for (int i = 0; i < modes.length; i++) {
            labels[i] = modes[i].label(vietnamese);
        }
        Runnable updateNote = () -> {
            InboxFilter.Mode cur = InboxFilter.defaultMode(context);
            ZaloUi.setRowNote(label, title, cur.label(vietnamese), ZaloUi.secondaryText(darkMode));
        };
        updateNote.run();
        row.setOnClickListener(view -> {
            InboxFilter.Mode cur = InboxFilter.defaultMode(context);
            int checkedIdx = 0;
            for (int i = 0; i < modes.length; i++) {
                if (modes[i] == cur) { checkedIdx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Thẻ lọc tự chọn sẵn mỗi khi mở tab Tin nhắn" : "Default filter tab when opening Messages",
                labels, checkedIdx, which -> {
                    InboxFilter.setDefaultMode(context, modes[which]);
                    updateNote.run();
                });
        });
        SettingsSearch.tagKeywords(row, "default inbox filter unread groups strangers oa bo loc mac dinh tin nhan");
        group.addView(row);
        return row;
    }

    private static void addNotificationPrivacyRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Khiên che nội dung thông báo" : "Notification privacy shield";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "shield", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        int[] choices = {
            NotificationPrivacyShield.MODE_OFF,
            NotificationPrivacyShield.MODE_LOCK_SCREEN,
            NotificationPrivacyShield.MODE_STEALTH_ALL
        };
        String[] labels = vietnamese
            ? new String[] {
                "Tắt (hiện nội dung bình thường)",
                "Che nội dung trên màn hình khóa",
                "Che kín ở mọi nơi (Stealth — Lịch sử thông báo cục bộ vẫn ghi nếu đang bật)"
            }
            : new String[] {
                "Off (normal notification previews)",
                "Hide sensitive content on lock screen",
                "Stealth everywhere (local Notification History still records if enabled)"
            };
        Runnable updateNote = () -> {
            int cur = NotificationPrivacyShield.currentMode(context);
            int idx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { idx = i; break; }
            }
            ZaloUi.setRowNote(label, title, labels[idx], ZaloUi.secondaryText(darkMode));
        };
        updateNote.run();
        row.setOnClickListener(view -> {
            int cur = NotificationPrivacyShield.currentMode(context);
            int checkedIdx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { checkedIdx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Ẩn nội dung tin nhắn nhạy cảm khỏi màn hình khóa / thanh thông báo" : "Hide sensitive message previews from notifications",
                labels, checkedIdx, which -> {
                    prefs.edit().putInt(ZaxorPrefs.NOTIFICATION_PRIVACY_MODE, choices[which]).apply();
                    updateNote.run();
                });
        });
        SettingsSearch.tagKeywords(row, "notification privacy shield lock screen stealth redact che thong bao man hinh khoa");
        list.addView(row);
    }

    private static void addBiometricLockRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean enabled = BiometricLock.isEnabled(context);
        boolean[] programmatic = { false };
        View[] children = new View[2];
        String masterLabel = vietnamese ? "Khóa sinh trắc học ứng dụng & hội thoại" : "Biometric app & chat lock";
        String masterNote = vietnamese
            ? "Khóa mở Zalo và từng hội thoại đã chọn (nhấn giữ hội thoại để khóa) bằng vân tay, khuôn mặt hoặc mã PIN máy"
            : "Protect Zalo launch and selected chats (long-press any chat) with fingerprint, face, or device PIN";
        View masterRow = ZaloUi.toggleRow(group, context, masterLabel, "lock", enabled, darkMode, (button, checked) -> {
            if (programmatic[0]) return;
            if (checked) {
                if (!BiometricLock.isDeviceSecure(context)) {
                    programmatic[0] = true;
                    try { button.setChecked(false); } finally { programmatic[0] = false; }
                    Toast.makeText(context, vietnamese
                        ? "Thiết bị chưa bật mật khẩu / vân tay màn hình khóa"
                        : "Set up a device screen lock (PIN/biometric) first", Toast.LENGTH_LONG).show();
                    return;
                }
                prefs.edit().putBoolean(ZaxorPrefs.BIOMETRIC_LOCK_ENABLED, true).apply();
                BiometricLock.markAuthenticatedNow();
                for (View child : children) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, true, true);
                }
                return;
            }
            programmatic[0] = true;
            try { button.setChecked(true); } finally { programmatic[0] = false; }
            BiometricLock.guardSensitiveAction(context,
                vietnamese ? "Xác thực để tắt khóa sinh trắc học" : "Authenticate to disable biometric lock",
                () -> {
                    prefs.edit().putBoolean(ZaxorPrefs.BIOMETRIC_LOCK_ENABLED, false).apply();
                    BiometricLock.clearSessionUnlocks();
                    programmatic[0] = true;
                    try { button.setChecked(false); } finally { programmatic[0] = false; }
                    for (View child : children) {
                        if (child != null) ZaloUi.setChildRowVisible(list, child, false, true);
                    }
                });
        });
        ZaloUi.setRowNote(ZaloUi.rowTitle(masterRow), masterLabel, masterNote, darkMode);
        SettingsSearch.tagKeywords(masterRow, "biometric fingerprint face pin app lock chat lock bao mat van tay khuon mat khoa");

        String scopeTitle = vietnamese ? "Phạm vi khóa" : "Lock scope";
        View scopeRow = ZaloUi.row(context, scopeTitle, ZaloUi.zdsIcon(context, "shield", darkMode), true, darkMode, null);
        TextView scopeLabel = ZaloUi.rowTitle(scopeRow);
        String[] scopeValues = { BiometricLock.SCOPE_BOTH, BiometricLock.SCOPE_APP, BiometricLock.SCOPE_CHAT };
        String[] scopeLabels = vietnamese
            ? new String[] { "Cả ứng dụng & hội thoại đã chọn", "Chỉ khóa mở ứng dụng Zalo", "Chỉ khóa từng hội thoại đã chọn" }
            : new String[] { "Both app launch & selected chats", "App launch only", "Selected chats only" };
        Runnable updateScope = () -> {
            String cur = BiometricLock.currentScope(context);
            int idx = 0;
            for (int i = 0; i < scopeValues.length; i++) {
                if (scopeValues[i].equals(cur)) { idx = i; break; }
            }
            ZaloUi.setRowNote(scopeLabel, scopeTitle, scopeLabels[idx], ZaloUi.secondaryText(darkMode));
        };
        updateScope.run();
        scopeRow.setOnClickListener(v -> BiometricLock.guardSensitiveAction(context,
            vietnamese ? "Xác thực để đổi phạm vi khóa" : "Authenticate to change lock scope",
            () -> {
                String cur = BiometricLock.currentScope(context);
                int checkedIdx = 0;
                for (int i = 0; i < scopeValues.length; i++) {
                    if (scopeValues[i].equals(cur)) { checkedIdx = i; break; }
                }
                ZaloUi.showGlassSingleChoice(context, scopeTitle,
                    vietnamese ? "Chọn đối tượng cần bảo vệ bằng vân tay / khuôn mặt / PIN" : "Choose biometric protection scope",
                    scopeLabels, checkedIdx, which -> {
                        prefs.edit().putString(ZaxorPrefs.BIOMETRIC_LOCK_SCOPE, scopeValues[which]).apply();
                        BiometricLock.clearChatUnlocks();
                        updateScope.run();
                    });
            }));
        SettingsSearch.tagKeywords(scopeRow, "biometric lock scope app chat pham vi khoa van tay");
        group.addView(scopeRow);
        children[0] = scopeRow;

        String timeoutTitle = vietnamese ? "Thời gian tự khóa lại" : "Auto-relock timeout";
        View timeoutRow = ZaloUi.row(context, timeoutTitle, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode), true, darkMode, null);
        TextView timeoutLabel = ZaloUi.rowTitle(timeoutRow);
        int[] timeoutChoices = { 0, 30, 60, 300, 900 };
        String[] timeoutLabels = vietnamese
            ? new String[] { "Ngay lập tức khi rời ứng dụng", "30 giây", "1 phút (mặc định)", "5 phút", "15 phút" }
            : new String[] { "Immediately on background", "30 seconds", "1 minute (default)", "5 minutes", "15 minutes" };
        Runnable updateTimeout = () -> {
            int cur = BiometricLock.timeoutSec(context);
            String labelText = null;
            for (int i = 0; i < timeoutChoices.length; i++) {
                if (timeoutChoices[i] == cur) { labelText = timeoutLabels[i]; break; }
            }
            if (labelText == null) labelText = cur + (vietnamese ? " giây" : " seconds");
            ZaloUi.setRowNote(timeoutLabel, timeoutTitle, labelText, ZaloUi.secondaryText(darkMode));
        };
        updateTimeout.run();
        timeoutRow.setOnClickListener(v -> BiometricLock.guardSensitiveAction(context,
            vietnamese ? "Xác thực để đổi thời gian khóa lại" : "Authenticate to change relock timeout",
            () -> {
                int cur = BiometricLock.timeoutSec(context);
                int checkedIdx = -1;
                for (int i = 0; i < timeoutChoices.length; i++) {
                    if (timeoutChoices[i] == cur) { checkedIdx = i; break; }
                }
                ZaloUi.showGlassSingleChoice(context, timeoutTitle,
                    vietnamese ? "Thời gian ân hạn trước khi yêu cầu xác thực lại" : "Grace delay before re-locking Zalo",
                    timeoutLabels, checkedIdx, which -> {
                        prefs.edit().putInt(ZaxorPrefs.BIOMETRIC_LOCK_TIMEOUT_SEC, timeoutChoices[which]).apply();
                        BiometricLock.clearChatUnlocks();
                        updateTimeout.run();
                    });
            }));
        SettingsSearch.tagKeywords(timeoutRow, "biometric relock timeout grace delay thoi gian khoa lai");
        group.addView(timeoutRow);
        children[1] = timeoutRow;
        for (View child : children) child.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private static void addReactionControlRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean hideBar = ReactionControls.isReactionBarHidden(context);
        View[] customEmojiRowRef = { null };
        View[] nativeExpandRowRef = { null };
        CompoundButton[] customEmojiSwitchRef = { null };

        String hideLabel = vietnamese ? "Ẩn thanh cảm xúc & chống bấm nhầm thả tim" : "Hide reaction bar & quick-heart";
        String hideNote = vietnamese
            ? "Ẩn hoàn toàn thanh thả cảm xúc trong khung chat và menu tin nhắn để tránh thả tim nhầm"
            : "Hides reaction pickers in chat bubbles and context menu to prevent accidental heart taps";
        View hideRow = ZaloUi.toggleRow(group, context, hideLabel, "hide", hideBar, darkMode, (button, checked) -> {
            prefs.edit().putBoolean(ZaxorPrefs.HIDE_REACTION_BAR, checked).apply();
            if (checked) {
                prefs.edit().putBoolean(ZaxorPrefs.CUSTOM_EMOJI_REACTION, false).apply();
                if (customEmojiSwitchRef[0] != null && customEmojiSwitchRef[0].isChecked()) {
                    customEmojiSwitchRef[0].setChecked(false);
                }
            }
            if (customEmojiRowRef[0] != null) ZaloUi.setChildRowVisible(list, customEmojiRowRef[0], !checked, true);
            if (nativeExpandRowRef[0] != null) ZaloUi.setChildRowVisible(list, nativeExpandRowRef[0], !checked, true);
        });
        ZaloUi.setRowNote(ZaloUi.rowTitle(hideRow), hideLabel, hideNote, darkMode);
        SettingsSearch.tagKeywords(hideRow, "reaction hide heart accidental bar cam xuc tha tim an");

        String nativeExpandLabel = vietnamese ? "Nút '+' mở bảng Emoji tùy chỉnh miễn phí" : "Native '+' opens free custom emoji picker";
        String nativeExpandNote = vietnamese
            ? "Hiển thị nút '+' gốc ngay trên thanh cảm xúc và chuyển hướng thẳng sang bộ chọn Emoji bất kỳ của Aurora (hoạt động miễn phí không cần gói zStyle)"
            : "Shows Zalo's native '+' button on the reaction bar and routes taps directly to Aurora's free arbitrary emoji picker (no paid zStyle needed)";
        View nativeExpandRow = ZaloUi.toggleRow(group, context, nativeExpandLabel, "face_smile",
            prefs.getBoolean(ZaxorPrefs.UNLOCK_NATIVE_EXPAND_REACTION, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.UNLOCK_NATIVE_EXPAND_REACTION, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(nativeExpandRow), nativeExpandLabel, nativeExpandNote, darkMode);
        SettingsSearch.tagKeywords(nativeExpandRow, "native expand reaction picker plus unlock cam xuc mo rong dau cong goc");
        nativeExpandRowRef[0] = nativeExpandRow;
        nativeExpandRow.setVisibility(hideBar ? View.GONE : View.VISIBLE);

        String customLabel = vietnamese ? "Thả cảm xúc bằng Emoji bất kỳ" : "Custom Unicode emoji reaction";
        String customNote = vietnamese
            ? "Thêm nút \"+ Emoji bất kỳ\" vào cả thanh thả cảm xúc nhanh lẫn menu nhấn giữ tin nhắn"
            : "Adds an \"+ Any emoji\" pill to both quick reaction popups and message long-press menus";
        View customRow = ZaloUi.toggleRow(group, context, customLabel, "face_smile",
            !hideBar && prefs.getBoolean(ZaxorPrefs.CUSTOM_EMOJI_REACTION, false), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.CUSTOM_EMOJI_REACTION, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(customRow), customLabel, customNote, darkMode);
        SettingsSearch.tagKeywords(customRow, "custom emoji unicode reaction picker bieu tuong cam xuc bat ky");
        customEmojiRowRef[0] = customRow;
        customEmojiSwitchRef[0] = findSwitch(customRow);
        customRow.setVisibility(hideBar ? View.GONE : View.VISIBLE);

        String currentDefault = app.zaxor.extension.zalo.chat.ReactionControls.getDefaultReactionEmoji(context);
        String defLabel = vietnamese ? "Cảm xúc mặc định (thay nút tim)" : "Default reaction (replaces heart)";
        String defSub = currentDefault.isEmpty()
            ? (vietnamese ? "Mặc định của Zalo (❤️) — chạm để chọn, giữ để đặt lại" : "Zalo default (❤️) — tap to pick, long-press to reset")
            : (vietnamese ? "Đang chọn: " + currentDefault + " — chạm để đổi, giữ để đặt lại" : "Active: " + currentDefault + " — tap to change, long-press to reset");
        View defRow = ZaloUi.row(context, defLabel, ZaloUi.zdsIcon(context, "heart", darkMode), true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(defRow), defLabel, defSub, darkMode);
        defRow.setOnClickListener(v -> app.zaxor.extension.zalo.chat.EmojiReactionDialog.show(context, darkMode, vietnamese, emoji -> {
            prefs.edit().putString(ZaxorPrefs.DEFAULT_REACTION_EMOJI, emoji).apply();
            ZaloUi.setRowNote(ZaloUi.rowTitle(defRow), defLabel, vietnamese ? "Đang chọn: " + emoji + " — chạm để đổi, giữ để đặt lại" : "Active: " + emoji + " — tap to change, long-press to reset", darkMode);
        }));
        defRow.setOnLongClickListener(v -> {
            prefs.edit().remove(ZaxorPrefs.DEFAULT_REACTION_EMOJI).apply();
            ZaloUi.setRowNote(ZaloUi.rowTitle(defRow), defLabel, vietnamese ? "Mặc định của Zalo (❤️) — chạm để chọn, giữ để đặt lại" : "Zalo default (❤️) — tap to pick, long-press to reset", darkMode);
            return true;
        });
        group.addView(defRow);
        SettingsSearch.tagKeywords(defRow, "default reaction emoji heart cam xuc mac dinh tha tim");
    }

    private static void addInstantDeleteEffectRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        String instantLabel = vietnamese ? "Xóa tin nhắn 1 chạm (chỉ ở phía tôi)" : "Instant 1-tap delete for me";
        String instantNote = vietnamese
            ? "Bỏ qua hộp thoại xác nhận xóa và thanh Hoàn tác khi xóa tin nhắn phía bạn"
            : "Skips the delete confirmation popup and undo snackbar when deleting messages for yourself";
        View instantRow = ZaloUi.toggleRow(group, context, instantLabel, "delete",
            InstantDeleteEffect.isInstantDeleteEnabled(context), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.INSTANT_DELETE_FOR_ME, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(instantRow), instantLabel, instantNote, darkMode);
        SettingsSearch.tagKeywords(instantRow, "instant delete message skip confirm snackbar xoa nhanh 1 cham");

        String thanosLabel = vietnamese ? "Hiệu ứng tan biến Thanos khi xóa / thu hồi tin" : "Thanos dust effect on delete and recall";
        String thanosNote = vietnamese
            ? "Phát hiệu ứng hạt bụi tan biến khi xóa tin nhắn trong cuộc trò chuyện"
            : "Plays a particle dust disintegration animation over deleted chat message bubbles";
        View thanosRow = ZaloUi.toggleRow(group, context, thanosLabel, "magic_stick",
            InstantDeleteEffect.isThanosEffectEnabled(context), darkMode,
            (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.THANOS_DELETE_EFFECT, checked).apply());
        ZaloUi.setRowNote(ZaloUi.rowTitle(thanosRow), thanosLabel, thanosNote, darkMode);
        SettingsSearch.tagKeywords(thanosRow, "thanos dust particle animation delete hieu ung tan bien bui");
    }

    private static void addCustomDisappearingTtlRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Thời gian tin nhắn tự hủy tùy chỉnh" : "Custom disappearing message timer";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        int[] choices = { 0, 10, 30, 60, 300, 900, 3600, 21600, 43200, 86400, 604800 };
        String[] labels = vietnamese
            ? new String[] {
                "Mặc định theo Zalo", "10 giây", "30 giây", "1 phút", "5 phút",
                "15 phút", "1 giờ", "6 giờ", "12 giờ", "24 giờ", "7 ngày"
            }
            : new String[] {
                "Zalo default", "10 seconds", "30 seconds", "1 minute", "5 minutes",
                "15 minutes", "1 hour", "6 hours", "12 hours", "24 hours", "7 days"
            };
        Runnable updateNote = () -> {
            int cur = ZaxorExtras.normalizeCustomTtlSeconds(ZaxorPrefs.integer(context, ZaxorPrefs.CUSTOM_TTL_SECONDS, 0));
            String text = null;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { text = labels[i]; break; }
            }
            if (text == null) text = cur + (vietnamese ? " giây" : " seconds");
            ZaloUi.setRowNote(label, title, text, ZaloUi.secondaryText(darkMode));
        };
        updateNote.run();
        row.setOnClickListener(v -> {
            int cur = ZaxorExtras.normalizeCustomTtlSeconds(ZaxorPrefs.integer(context, ZaxorPrefs.CUSTOM_TTL_SECONDS, 0));
            int checkedIdx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { checkedIdx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Ghi đè thời gian tự hủy trong cuộc trò chuyện có bật tin tự xóa" : "Override outgoing timer in disappearing chats",
                labels, checkedIdx, which -> {
                    prefs.edit().putInt(ZaxorPrefs.CUSTOM_TTL_SECONDS, choices[which]).apply();
                    updateNote.run();
                });
        });
        SettingsSearch.tagKeywords(row, "disappearing ttl timer self destruct seconds minutes tin nhan tu huy thoi gian");
        list.addView(row);
    }

    private static void addNotificationRulesRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean enabled = ZaxorPrefs.rawBool(context, ZaxorPrefs.NOTIFICATION_RULES_ENABLED, false);
        View[] manageRowRef = { null };
        String toggleLabel = vietnamese ? "Bộ lọc thông báo theo từ khóa & người gửi" : "Custom notification filter rules";
        String toggleNote = vietnamese
            ? "Chặn hoặc ưu tiên (VIP) thông báo theo từ khóa và người gửi không phân biệt dấu (không chặn cuộc gọi)"
            : "Block or allow (VIP) notifications by keyword or sender, diacritic-insensitive (calls never blocked)";
        View toggleRow = ZaloUi.toggleRow(group, context, toggleLabel, "notif_off", enabled, darkMode, (button, checked) -> {
            prefs.edit().putBoolean(ZaxorPrefs.NOTIFICATION_RULES_ENABLED, checked).apply();
            if (manageRowRef[0] != null) ZaloUi.setChildRowVisible(list, manageRowRef[0], checked, true);
        });
        ZaloUi.setRowNote(ZaloUi.rowTitle(toggleRow), toggleLabel, toggleNote, darkMode);
        SettingsSearch.tagKeywords(toggleRow, "notification rules keyword sender block allow vip loc thong bao tu khoa");

        String manageTitle = vietnamese ? "Quản lý quy tắc lọc thông báo" : "Manage notification rules";
        View manageRow = ZaloUi.row(context, manageTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        TextView manageLabel = ZaloUi.rowTitle(manageRow);
        Runnable updateCount = () -> {
            int count = NotificationRules.load(context).totalCount();
            String note = count > 0
                ? (vietnamese ? "Đang có " + count + " quy tắc lọc" : count + " active rules")
                : (vietnamese ? "Chưa thiết lập quy tắc nào — chạm để thêm" : "No rules yet — tap to add");
            ZaloUi.setRowNote(manageLabel, manageTitle, note, ZaloUi.secondaryText(darkMode));
        };
        updateCount.run();
        manageRow.setOnClickListener(v -> NotificationRulesPage.show(context, darkMode, vietnamese, updateCount));
        SettingsSearch.tagKeywords(manageRow, "notification rules list edit block allow tu khoa nguoi gui");
        group.addView(manageRow);
        manageRowRef[0] = manageRow;
        manageRow.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private static void addFastNotificationsRows(LinearLayout list, Context context,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean enabled = ZaxorPrefs.rawBool(context, ZaxorPrefs.FAST_NOTIFICATIONS_ENABLED, false);
        boolean keepAlive = FastNotifications.isKeepAlivePreferenceEnabled(context);

        String masterLabel = vietnamese ? "Thông báo nhanh & chống trễ nền" : "Fast notifications & anti-delay";
        String masterNote = vietnamese
            ? "Giữ CPU tỉnh 8 giây có giới hạn khi nhận FCM, rút ngắn độ trễ nối lại socket tối đa 15 giây khi có mạng và hỗ trợ Keep-Alive / miễn Doze"
            : "Holds a rate-budgeted 8s partial WakeLock on FCM wakeup, caps online socket reconnect backoff at 15s, with Keep-Alive & Doze tools";

        View[] childRows = new View[3];
        View masterRow = ZaloUi.toggleRow(group, context, masterLabel, "notif", enabled, darkMode,
            (button, checked) -> {
                FastNotifications.setEnabled(context, checked);
                for (View child : childRows) {
                    if (child != null) ZaloUi.setChildRowVisible(list, child, checked, true);
                }
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(masterRow), masterLabel, masterNote, darkMode);
        SettingsSearch.tagKeywords(masterRow,
            "fast notifications instant push delay fcm doze keep alive socket battery pin ngu dong channel kenh heads up wifi 4g thong bao nhanh cham tre nen");

        String keepAliveLabel = vietnamese ? "Giữ tiến trình nền liên tục (Keep-Alive)" : "Persistent Keep-Alive service";
        String keepAliveNote = vietnamese
            ? "Chạy dịch vụ nền ẩn (không âm thanh, không rung) chống ROM đóng băng socket khi tắt màn hình và tự nối lại ngay khi đổi Wi-Fi/4G"
            : "Runs a silent low-profile foreground service to prevent OEM sleep freezes and reconnect immediately on network change";
        View keepAliveRow = ZaloUi.toggleRow(group, context, keepAliveLabel, "auto_clockwise", keepAlive, darkMode,
            (button, checked) -> FastNotifications.setKeepAliveEnabled(context, checked));
        ZaloUi.setRowNote(ZaloUi.rowTitle(keepAliveRow), keepAliveLabel, keepAliveNote, darkMode);
        SettingsSearch.tagKeywords(keepAliveRow, "keep alive foreground service persistent background network wifi 4g giu nen");
        childRows[0] = keepAliveRow;

        String batteryTitle = vietnamese ? "Miễn tối ưu pin (Chống ngủ đông Doze)" : "Bypass battery optimization (Doze)";
        View batteryRow = ZaloUi.row(context, batteryTitle, ZaloUi.zdsIcon(context, "shield", darkMode),
            true, darkMode, null);
        TextView batteryLabel = ZaloUi.rowTitle(batteryRow);
        Runnable updateBatteryNote = () -> {
            boolean exempted = FastNotifications.isIgnoringBatteryOptimizations(context);
            String note = exempted
                ? (vietnamese ? "Đang bật: Không hạn chế pin (Tối ưu tối đa)" : "Active: Unrestricted battery (Optimal)")
                : (vietnamese ? "Đang bị giới hạn pin — chạm để cấp quyền Không hạn chế" : "Restricted — tap to allow Unrestricted background");
            ZaloUi.setRowNote(batteryLabel, batteryTitle, note, ZaloUi.secondaryText(darkMode));
        };
        updateBatteryNote.run();
        batteryRow.setOnClickListener(v -> FastNotifications.openBatteryOptimizationSettings(context));
        SettingsSearch.tagKeywords(batteryRow, "battery optimization doze unrestricted whitelist pin ngu dong khong han che");
        group.addView(batteryRow);
        childRows[1] = batteryRow;

        String channelTitle = vietnamese ? "Kiểm tra kênh thông báo Tin nhắn" : "Inspect Messages notification channel";
        View channelRow = ZaloUi.row(context, channelTitle, ZaloUi.zdsIcon(context, "setting", darkMode),
            true, darkMode, null);
        TextView channelLabel = ZaloUi.rowTitle(channelRow);
        Runnable updateChannelNote = () -> {
            int imp = FastNotifications.getPrimaryMessageChannelImportance(context);
            String impDesc = FastNotifications.describeChannelImportance(imp, vietnamese);
            int wakes = FastNotifications.fcmWakeCount();
            int clamps = FastNotifications.clampedReconnectCount();
            String stats = (wakes > 0 || clamps > 0) ? (" • FCM: " + wakes + " | Socket: " + clamps) : "";
            ZaloUi.setRowNote(channelLabel, channelTitle, impDesc + stats, ZaloUi.secondaryText(darkMode));
        };
        updateChannelNote.run();
        channelRow.setOnClickListener(v -> FastNotifications.openMessageChannelSettings(context));
        SettingsSearch.tagKeywords(channelRow, "notification channel heads up importance high kenh thong bao tin nhan noi");
        group.addView(channelRow);
        childRows[2] = channelRow;

        // Refresh live Doze/channel status whenever the user returns from Android Settings, and
        // clean up the listener on detach so detached views/context are never retained.
        ViewTreeObserver.OnWindowFocusChangeListener focusListener = hasFocus -> {
            if (hasFocus) {
                updateBatteryNote.run();
                updateChannelNote.run();
            }
        };
        group.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto.isAlive()) vto.addOnWindowFocusChangeListener(focusListener);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto.isAlive()) vto.removeOnWindowFocusChangeListener(focusListener);
            }
        });

        for (View child : childRows) {
            child.setVisibility(enabled ? View.VISIBLE : View.GONE);
        }
    }

    private static void addCleanChatListRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        String hideTimeLabel = vietnamese ? "Ẩn thời gian trên danh sách Tin nhắn" : "Hide timestamps in Messages list";
        String hideTimeNote = vietnamese
            ? "Mẹo: Nhấn giữ bất kỳ hội thoại nào để ẩn xem trước, ẩn avatar, đổi tên cục bộ hoặc tắt tô đậm chưa đọc"
            : "Tip: Long-press any chat in Messages to hide preview/avatar, set local name, or mute unread highlight";
        View hideTimeRow = ZaloUi.toggleRow(group, context, hideTimeLabel, "hide",
            ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_HIDE_TIME, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CLEAN_CHAT_HIDE_TIME, checked).apply();
                CleanChatList.invalidateCache();
                MessagesTab.refreshList(Patch.CLEAN_CHAT_LIST);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(hideTimeRow), hideTimeLabel, hideTimeNote, darkMode);
        SettingsSearch.tagKeywords(hideTimeRow, "clean chat list hide time preview avatar rename an thoi gian danh sach");

        String hideDraftLabel = vietnamese ? "Ẩn nhãn \"Bản nháp\" trong danh sách chat" : "Hide \"Draft\" label in Messages list";
        View hideDraftRow = ZaloUi.toggleRow(group, context, hideDraftLabel, "edit_text",
            ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_HIDE_DRAFT, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CLEAN_CHAT_HIDE_DRAFT, checked).apply();
                CleanChatList.invalidateCache();
                MessagesTab.refreshList(Patch.CLEAN_CHAT_LIST);
            });
        SettingsSearch.tagKeywords(hideDraftRow, "draft ban nhap hide clean chat list");

        String stripEmojiLabel = vietnamese ? "Lược bỏ emoji trong xem trước tin nhắn" : "Strip emojis from chat list previews";
        View stripEmojiRow = ZaloUi.toggleRow(group, context, stripEmojiLabel, "face_smile",
            ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_STRIP_EMOJIS, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CLEAN_CHAT_STRIP_EMOJIS, checked).apply();
                CleanChatList.invalidateCache();
                MessagesTab.refreshList(Patch.CLEAN_CHAT_LIST);
            });
        SettingsSearch.tagKeywords(stripEmojiRow, "strip emoji preview clean chat list bieu tuong cam xuc");

        String roUnreadLabel = vietnamese ? "Tắt tô đậm chưa đọc trên hội thoại Chỉ đọc" : "Suppress unread highlights on Read-only chats";
        String roUnreadNote = vietnamese
            ? "Tự động bỏ tô đậm & số chưa đọc cho các hội thoại đang khóa chỉ đọc"
            : "Automatically hides bold text and unread badge on locked Read-only conversations";
        View roUnreadRow = ZaloUi.toggleRow(group, context, roUnreadLabel, "lock",
            ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_READONLY_NO_UNREAD, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CLEAN_CHAT_READONLY_NO_UNREAD, checked).apply();
                CleanChatList.invalidateCache();
                MessagesTab.refreshList(Patch.CLEAN_CHAT_LIST);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(roUnreadRow), roUnreadLabel, roUnreadNote, darkMode);
        SettingsSearch.tagKeywords(roUnreadRow, "read only unread badge highlight chi doc chua doc");
    }

    private static void addHighRefreshRateRow(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Ép tần số quét màn hình cao (120Hz)" : "Force high refresh rate (120Hz)";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        int[] choices = {
            HighRefreshRate.MODE_DEFAULT,
            HighRefreshRate.MODE_MAX,
            HighRefreshRate.MODE_90,
            HighRefreshRate.MODE_60
        };
        String[] labels = vietnamese
            ? new String[] { "Mặc định hệ thống", "Tối đa (120–144Hz)", "90Hz", "60Hz (Tiết kiệm pin)" }
            : new String[] { "System default", "Maximum (120–144Hz)", "90Hz", "60Hz (Battery saver)" };
        Runnable updateNote = () -> {
            int cur = HighRefreshRate.currentMode(context);
            int idx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { idx = i; break; }
            }
            ZaloUi.setRowNote(label, title, labels[idx], ZaloUi.secondaryText(darkMode));
        };
        updateNote.run();
        row.setOnClickListener(view -> {
            int cur = HighRefreshRate.currentMode(context);
            int checkedIdx = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == cur) { checkedIdx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, title,
                vietnamese ? "Khóa tần số quét mượt trên mọi màn hình Zalo" : "Preferred display refresh rate inside Zalo",
                labels, checkedIdx, which -> {
                    prefs.edit().putInt(ZaxorPrefs.HIGH_REFRESH_RATE_MODE, choices[which]).apply();
                    HighRefreshRate.refreshAll();
                    updateNote.run();
                });
        });
        SettingsSearch.tagKeywords(row, "refresh rate fps 120hz 90hz 60hz smooth display tan so quet muot man hinh");
        list.addView(row);
    }

    private static void addOledNightDimmerRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        String title = ConversationTools.label(context, "Live AMOLED backgrounds", "Nền đen AMOLED trực tiếp");
        View live = ZaloUi.toggleRow(group, context, title, "settings",
            prefs.getBoolean(ZaxorPrefs.LIVE_BLACK, false), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.LIVE_BLACK, checked).apply();
                app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(live), title, ConversationTools.label(context,
            "Turn large dark gray backgrounds black in dark mode. Keeps wallpapers and custom colors.",
            "Đổi nền xám đậm diện tích lớn sang đen khi dùng giao diện tối. Giữ ảnh nền và màu riêng."), darkMode);
        SettingsSearch.tagKeywords(live, "AMOLED OLED live black dark nền đen trực tiếp");
        boolean enabled = ZaxorPrefs.rawBool(context, ZaxorPrefs.OLED_DIMMER_ENABLED, false);
        View[] children = new View[3];

        String masterLabel = vietnamese ? "Giảm độ sáng sâu OLED & Lọc ánh sáng xanh" : "OLED night dimmer & blue-light filter";
        String masterNote = vietnamese
            ? "Phủ lớp làm tối êm mắt & ám vàng ấm riêng trong Zalo (không cần quyền vẽ đè, giới hạn an toàn tối đa 75%)"
            : "Per-app ultra-dimmer & warm amber tint inside Zalo only (zero overlay permission, safety-capped at 75%)";
        View master = ZaloUi.toggleRow(group, context, masterLabel, "eye", enabled, darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.OLED_DIMMER_ENABLED, checked).apply();
                for (View c : children) {
                    if (c != null) ZaloUi.setChildRowVisible(list, c, checked, true);
                }
                app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(master), masterLabel, masterNote, darkMode);
        SettingsSearch.tagKeywords(master, "oled night dimmer dark brightness blue light filter amber eye care ban dem giam sang loc anh sang xanh");

        // 1. Dim intensity picker (15%..75%)
        String dimTitle = vietnamese ? "Độ tối màn hình (Dimmer)" : "Dim intensity";
        View dimRow = ZaloUi.row(context, dimTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        TextView dimLabel = ZaloUi.rowTitle(dimRow);
        int[] dimChoices = { 15, 25, 35, 50, 65, 75 };
        String[] dimLabels = { "15%", "25%", "35%", "50%", "65%", "75% (Max)" };
        Runnable updateDim = () -> {
            int cur = app.zaxor.extension.zalo.ui.OledNightDimmer.currentIntensity(context);
            ZaloUi.setRowNote(dimLabel, dimTitle, cur + "%", ZaloUi.secondaryText(darkMode));
        };
        updateDim.run();
        dimRow.setOnClickListener(v -> {
            int cur = app.zaxor.extension.zalo.ui.OledNightDimmer.currentIntensity(context);
            int idx = 2;
            for (int i = 0; i < dimChoices.length; i++) {
                if (dimChoices[i] == cur) { idx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, dimTitle,
                vietnamese ? "Giới hạn an toàn tối đa 75% để không bao giờ đen kịt màn hình" : "Safety-capped at 75% to keep controls legible",
                dimLabels, idx, which -> {
                    prefs.edit().putInt(ZaxorPrefs.OLED_DIMMER_INTENSITY, dimChoices[which]).apply();
                    app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
                    updateDim.run();
                });
        });
        group.addView(dimRow);
        children[0] = dimRow;

        // 2. Warm amber blue-light filter picker
        String warmTitle = vietnamese ? "Mức lọc ánh sáng xanh (Ám vàng)" : "Warm amber blue-light filter";
        View warmRow = ZaloUi.row(context, warmTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        TextView warmLabel = ZaloUi.rowTitle(warmRow);
        int[] warmChoices = { 0, 15, 30, 50 };
        String[] warmLabels = vietnamese
            ? new String[] { "Tắt (0% — Đen trung tính)", "Nhẹ (15%)", "Vừa (30%)", "Ấm sâu (50%)" }
            : new String[] { "Off (0% — Pure neutral dim)", "Light (15%)", "Medium (30%)", "Deep warm (50%)" };
        Runnable updateWarm = () -> {
            int cur = app.zaxor.extension.zalo.ui.OledNightDimmer.currentWarmth(context);
            ZaloUi.setRowNote(warmLabel, warmTitle, cur + "%", ZaloUi.secondaryText(darkMode));
        };
        updateWarm.run();
        warmRow.setOnClickListener(v -> {
            int cur = app.zaxor.extension.zalo.ui.OledNightDimmer.currentWarmth(context);
            int idx = 1;
            for (int i = 0; i < warmChoices.length; i++) {
                if (warmChoices[i] == cur) { idx = i; break; }
            }
            ZaloUi.showGlassSingleChoice(context, warmTitle,
                vietnamese ? "Phủ tông hổ phách ấm giảm mỏi mắt ban đêm" : "Warm amber tint for comfortable night reading",
                warmLabels, idx, which -> {
                    prefs.edit().putInt(ZaxorPrefs.OLED_DIMMER_WARMTH, warmChoices[which]).apply();
                    app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
                    updateWarm.run();
                });
        });
        group.addView(warmRow);
        children[1] = warmRow;

        // 3. Auto-night schedule (22:00-06:00)
        String schedLabel = vietnamese ? "Chỉ tự bật vào ban đêm (22:00 – 06:00)" : "Auto-night schedule only (22:00 – 06:00)";
        View schedRow = ZaloUi.toggleRow(group, context, schedLabel, "auto_clockwise",
            ZaxorPrefs.rawBool(context, ZaxorPrefs.OLED_DIMMER_AUTO_NIGHT, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.OLED_DIMMER_AUTO_NIGHT, checked).apply();
                app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
            });
        children[2] = schedRow;

        for (View c : children) c.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private static void addBugLogRows(LinearLayout list, Context context, SharedPreferences prefs,
            long features, long features2, boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context, vietnamese ? "Gỡ lỗi" : "Debugging", darkMode);
        if ((features2 & FEATURE2_RESTORE_DEV_TOOLS_MENU) != 0) {
            String devLabel = vietnamese ? "Hiện menu Công cụ nhà phát triển (Dev Tools)" : "Restore Zalo Dev Tools menu";
            String devNote = vietnamese
                ? "Chỉ dành cho kiểm thử: mở mục Dev Tools khả dụng bên trong Cài đặt → Thông tin về Zalo (không sao lưu qua JSON)"
                : "Debug use only: unhides functional Dev Tools inside Settings → About Zalo (excluded from JSON backups)";
            View devRow = ZaloUi.toggleRow(list, context, devLabel, "warning",
                prefs.getBoolean(ZaxorPrefs.RESTORE_DEV_TOOLS_MENU, false), darkMode,
                (button, checked) -> prefs.edit().putBoolean(ZaxorPrefs.RESTORE_DEV_TOOLS_MENU, checked).apply());
            ZaloUi.setRowNote(ZaloUi.rowTitle(devRow), devLabel, devNote, darkMode);
            SettingsSearch.tagKeywords(devRow, "dev tools developer about debug menu cong cu nha phat trien");
        }
        if ((features & FEATURE_BUG_LOG) == 0 || !ZaxorLog.isAvailable()) return;
        View diagnostics = ZaloUi.row(context, ConversationTools.label(context, "Patch diagnostics", "Chẩn đoán bản vá"),
            ZaloUi.zdsIcon(context, "warning", darkMode), true, darkMode, null);
        diagnostics.setOnClickListener(v -> PatchDiagnostics.show(ZaloEnv.topActivity(context)));
        SettingsSearch.tagKeywords(diagnostics, "diagnostics status runtime chan doan trang thai ban va");
        list.addView(diagnostics);
        String feedbackTitle = vietnamese ? "Gửi phản hồi & báo lỗi" : "Send feedback & bug report";
        String feedbackNote = vietnamese
            ? "Gửi nhanh 1 chạm kèm nhật ký lỗi ẩn danh về cho nhà phát triển"
            : "1-tap report with optional anonymous log to GitHub Issues & Telegram";
        View feedbackRow = ZaloUi.row(context, feedbackTitle, ZaloUi.zdsIcon(context, "chat", darkMode), true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(feedbackRow), feedbackTitle, feedbackNote, darkMode);
        feedbackRow.setOnClickListener(view -> FeedbackDialog.show(context, darkMode, vietnamese));
        list.addView(feedbackRow);

        String detailedLabel = vietnamese ? "Ghi nhật ký lỗi chi tiết" : "Detailed logging";
        String detailedNote = vietnamese ? "Lỗi và sự cố luôn được ghi lại" : "Errors and crashes are always recorded";
        View detailed = ZaloUi.toggleRow(list, context, detailedLabel, "warning",
            ZaxorLog.isDetailed(), darkMode, (button, checked) -> {
                if (ZaxorLog.isDetailed() == checked) return;
                ZaxorLog.setDetailed(context, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(detailed), detailedLabel, detailedNote, darkMode);
        String offLabel = vietnamese ? "Tắt hoàn toàn nhật ký lỗi" : "Turn off bug log completely";
        String offNote = vietnamese ? "Không ghi lại gì, kể cả sự cố" : "Nothing is recorded, not even crashes";
        View off = ZaloUi.toggleRow(list, context, offLabel, "hide",
            ZaxorLog.isOff(), darkMode, (button, checked) -> {
                if (ZaxorLog.isOff() == checked) return;
                ZaxorLog.setOff(context, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(off), offLabel, offNote, darkMode);
        String exportTitle = vietnamese ? "Xuất nhật ký lỗi" : "Export log";
        View export = ZaloUi.row(context, exportTitle, ZaloUi.zdsIcon(context, "download", darkMode), true, darkMode, null);
        TextView exportLabel = ZaloUi.rowTitle(export);
        Runnable updateSize = () -> exportLabel.setText(exportTitle + " (" + formatSize(BugLogExport.totalBytes(context)) + ")");
        updateSize.run();
        export.setOnClickListener(view -> {
            export.setEnabled(false);
            BugLogExport.export(context, path -> {
                export.setEnabled(true);
                String message = path != null
                    ? (vietnamese ? "Đã lưu nhật ký tại: " : "Log saved to: ") + path
                    : (vietnamese ? "Không thể xuất nhật ký lỗi" : "Unable to export log");
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
            });
        });
        list.addView(export);
        String shareTitle = vietnamese ? "Chia sẻ tệp nhật ký lỗi" : "Share bug log";
        View shareRow = ZaloUi.row(context, shareTitle, ZaloUi.zdsIcon(context, "share", darkMode), true, darkMode, null);
        shareRow.setOnClickListener(view -> {
            shareRow.setEnabled(false);
            BugLogExport.share(context, vietnamese, path -> {
                shareRow.setEnabled(true);
                if (path == null) {
                    Toast.makeText(context, vietnamese ? "Không thể chia sẻ nhật ký lỗi" : "Unable to share log",
                        Toast.LENGTH_SHORT).show();
                }
            });
        });
        list.addView(shareRow);
        View clear = ZaloUi.row(context, vietnamese ? "Xóa nhật ký lỗi" : "Clear log",
            ZaloUi.zdsIcon(context, "delete", darkMode), false, darkMode, null);
        clear.setOnClickListener(view -> {
            BugLogExport.clear(context);
            updateSize.run();
            Toast.makeText(context, vietnamese ? "Đã xóa nhật ký lỗi" : "Log cleared", Toast.LENGTH_SHORT).show();
        });
        list.addView(clear);
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static void addSoundRows(LinearLayout list, Context context, String kind, String icon, String title,
            boolean darkMode, boolean vietnamese) {
        View item = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, icon, darkMode), true, darkMode, null);
        TextView text = ZaloUi.rowTitle(item);
        View reset = ZaloUi.row(context, vietnamese ? "Khôi phục: " + title : "Restore: " + title,
            ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
        // Each sound gets its own linked group, so the notification and ringtone pairs show separate
        // link bars. The restore row only appears once a custom sound is chosen and expands/collapses.
        Runnable update = () -> {
            boolean selected = CustomSounds.isSelected(context, kind);
            text.setText(title + (selected ? (vietnamese ? " (đã chọn)" : " (selected)") : ""));
            ZaloUi.setChildRowVisible(list, reset, selected, true);
        };
        item.setOnClickListener(view -> {
            if (!CustomSounds.pick(context, kind, update)) {
                Toast.makeText(context, vietnamese ? "Không thể mở trình chọn âm thanh"
                    : "Cannot open audio picker", Toast.LENGTH_SHORT).show();
            }
        });
        reset.setOnClickListener(view -> {
            CustomSounds.reset(context, kind);
            update.run();
        });
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        group.addView(item);
        group.addView(reset);
        update.run();
    }

    private static void addDefaultPhotoQualityRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Chất lượng ảnh gửi đi mặc định" : "Default outgoing photo quality";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "photo", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> {
            String mode = ChatOptions.photoQualityMode(context);
            String desc;
            if (ChatOptions.PHOTO_QUALITY_ORIGINAL.equals(mode)) {
                desc = vietnamese ? "Ảnh gốc không nén (Original — cao nhất)" : "Original uncompressed (Highest)";
            } else if (ChatOptions.PHOTO_QUALITY_HD.equals(mode)) {
                desc = vietnamese ? "Luôn bật HD (Nét cao, tiết kiệm dung lượng)" : "Always HD (Sharp & bandwidth-friendly)";
            } else {
                desc = vietnamese ? "Mặc định của Zalo" : "Zalo default";
            }
            ZaloUi.setRowNote(label, title, desc, darkMode);
        };
        update.run();
        row.setOnClickListener(v -> {
            String cur = ChatOptions.photoQualityMode(context);
            String next = ChatOptions.PHOTO_QUALITY_ORIGINAL.equals(cur) ? ChatOptions.PHOTO_QUALITY_HD
                : (ChatOptions.PHOTO_QUALITY_HD.equals(cur) ? ChatOptions.PHOTO_QUALITY_DEFAULT : ChatOptions.PHOTO_QUALITY_ORIGINAL);
            ChatOptions.setPhotoQualityMode(context, next);
            update.run();
        });
        SettingsSearch.tagKeywords(row, "photo original hd quality default camera paste anh goc chat luong cao");
        list.addView(row);
    }

    private static void addVoiceNoteToolsRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Tốc độ phát & tải tin nhắn thoại" : "Voice note playback speed & saver";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "mic", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> {
            String spd = app.zaxor.extension.zalo.media.VoiceNoteTools.formatSpeed(
                app.zaxor.extension.zalo.media.VoiceNoteTools.playbackSpeed(context));
            String note = vietnamese
                ? "Tốc độ hiện tại: " + spd + " (chạm để đổi 0.75x–2.0x) • Nhấn giữ tin thoại để tải file"
                : "Speed: " + spd + " (tap to cycle 0.75x–2.0x) • Long-press any voice note to save";
            ZaloUi.setRowNote(label, title, note, darkMode);
        };
        update.run();
        row.setOnClickListener(v -> {
            float cur = app.zaxor.extension.zalo.media.VoiceNoteTools.playbackSpeed(context);
            float[] steps = app.zaxor.extension.zalo.media.VoiceNoteTools.SPEED_STEPS;
            int nextIdx = 0;
            for (int i = 0; i < steps.length; i++) {
                if (Math.abs(steps[i] - cur) < 0.05f) {
                    nextIdx = (i + 1) % steps.length;
                    break;
                }
            }
            app.zaxor.extension.zalo.media.VoiceNoteTools.setPlaybackSpeed(context, steps[nextIdx]);
            update.run();
        });
        SettingsSearch.tagKeywords(row, "voice note speed 0.75x 1.25x 1.5x 1.75x 2x download save m4a toc do phat tin nhan thoai tai");
        list.addView(row);
    }

    private static void addInlineTranslatorRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean enabled = prefs.getBoolean(ZaxorPrefs.INLINE_TRANSLATOR, false);
        View[] childRef = new View[1];
        String label = vietnamese ? "Dịch tin nhắn ngay trong khung chat" : "Inline message translator";
        String note = vietnamese
            ? "Thêm nút \"Dịch tin nhắn\" khi nhấn giữ vào tin nhắn bất kỳ (hỗ trợ 8 ngôn ngữ). Nút \"Dịch\" sẵn có của Zalo cũng gửi nội dung tin tới Google Dịch"
            : "Adds a Translate action to the message long-press menu (8 target languages). Zalo's own Translate also sends the message text to Google";
        View master = ZaloUi.toggleRow(group, context, label, "search", enabled, darkMode,
            (b, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.INLINE_TRANSLATOR, checked).apply();
                if (childRef[0] != null) ZaloUi.setChildRowVisible(list, childRef[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(master), label, note, darkMode);
        SettingsSearch.tagKeywords(master, "translate translator dich tin nhan ngon ngu language");

        String langTitle = vietnamese ? "Ngôn ngữ dịch đích mặc định" : "Default target language";
        View langRow = ZaloUi.row(context, langTitle, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        TextView langLabel = ZaloUi.rowTitle(langRow);
        Runnable updateLang = () -> ZaloUi.setRowNote(langLabel, langTitle,
            app.zaxor.extension.zalo.chat.MessageTranslator.langDisplayLabel(
                app.zaxor.extension.zalo.chat.MessageTranslator.targetLang(context)), darkMode);
        updateLang.run();
        langRow.setOnClickListener(v -> {
            String cur = app.zaxor.extension.zalo.chat.MessageTranslator.targetLang(context);
            String[] codes = app.zaxor.extension.zalo.chat.MessageTranslator.LANG_CODES;
            int next = 0;
            for (int i = 0; i < codes.length; i++) {
                if (codes[i].equals(cur)) { next = (i + 1) % codes.length; break; }
            }
            app.zaxor.extension.zalo.chat.MessageTranslator.setTargetLang(context, codes[next]);
            updateLang.run();
        });
        group.addView(langRow);
        childRef[0] = langRow;
        langRow.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private static void addMessageBookmarksRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean enabled = prefs.getBoolean(ZaxorPrefs.MESSAGE_BOOKMARKS, false);
        View[] childRef = new View[1];
        String label = vietnamese ? "Đánh dấu tin nhắn cục bộ (không giới hạn)" : "Local message bookmarks (unlimited)";
        String note = vietnamese
            ? "Nhấn giữ tin nhắn để lưu dấu cục bộ (không báo đối phương, không giới hạn 3 ghim)"
            : "Long-press messages to bookmark privately on-device with no 3-pin cap";
        View master = ZaloUi.toggleRow(group, context, label, "pin", enabled, darkMode,
            (b, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.MESSAGE_BOOKMARKS, checked).apply();
                if (childRef[0] != null) ZaloUi.setChildRowVisible(list, childRef[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(master), label, note, darkMode);
        SettingsSearch.tagKeywords(master, "bookmark star pin save message danh dau ghim sao kho tin nhan");

        String viewTitle = vietnamese ? "Mở Kho tin nhắn đã đánh dấu" : "Open Message Bookmarks Vault";
        View viewRow = ZaloUi.row(context, viewTitle, ZaloUi.zdsIcon(context, "my_documents", darkMode), true, darkMode, null);
        Runnable refreshCount = () -> {
            int count = app.zaxor.extension.zalo.chat.MessageBookmarks.loadAll(context).size();
            ZaloUi.setRowNote(ZaloUi.rowTitle(viewRow), viewTitle,
                vietnamese ? "Đang lưu " + count + " tin nhắn" : count + " saved bookmarks", darkMode);
        };
        refreshCount.run();
        viewRow.setOnClickListener(v ->
            app.zaxor.extension.zalo.passcode.BiometricLock.guardSensitiveAction(context, viewTitle,
                () -> app.zaxor.extension.zalo.chat.MessageBookmarks.showVaultPage(
                    context, darkMode, vietnamese, null, null, refreshCount)));
        group.addView(viewRow);
        childRef[0] = viewRow;
        viewRow.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private static void addContactNotesRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean enabled = prefs.getBoolean(ZaxorPrefs.CONTACT_NOTES, false);
        View[] childRef = new View[1];
        String label = vietnamese ? "Ghi chú bí mật theo từng người / nhóm" : "Per-contact private notes";
        String note = vietnamese
            ? "Lưu STK, sinh nhật, sổ nợ riêng tư cho từng liên hệ trong Tùy chọn (⋮) hoặc nhấn giữ hội thoại"
            : "Attach private offline notes per contact or group via Chat Info or Conversation menu";
        View master = ZaloUi.toggleRow(group, context, label, "edit", enabled, darkMode,
            (b, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CONTACT_NOTES, checked).apply();
                if (childRef[0] != null) ZaloUi.setChildRowVisible(list, childRef[0], checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(master), label, note, darkMode);
        SettingsSearch.tagKeywords(master, "contact notes private memo ghi chu rieng tu so no stk");

        String viewTitle = vietnamese ? "Mở Sổ ghi chú riêng tư" : "Open Private Notes Vault";
        View viewRow = ZaloUi.row(context, viewTitle, ZaloUi.zdsIcon(context, "my_documents", darkMode), true, darkMode, null);
        Runnable refreshNotesCount = () -> {
            int count = app.zaxor.extension.zalo.chat.ContactNotes.loadAll(context).size();
            ZaloUi.setRowNote(ZaloUi.rowTitle(viewRow), viewTitle,
                vietnamese ? "Đang lưu " + count + " ghi chú" : count + " saved notes", darkMode);
        };
        refreshNotesCount.run();
        viewRow.setOnClickListener(v ->
            app.zaxor.extension.zalo.passcode.BiometricLock.guardSensitiveAction(context, viewTitle,
                () -> app.zaxor.extension.zalo.chat.ContactNotes.showNotesVaultPage(
                    context, darkMode, vietnamese, refreshNotesCount)));
        group.addView(viewRow);
        childRef[0] = viewRow;
        viewRow.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private static void addSmartAutoReplyRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        boolean enabled = ZaxorPrefs.rawBool(context, ZaxorPrefs.AUTO_REPLY_ENABLED, false);
        View[] children = new View[3];
        String masterLabel = vietnamese ? "Tự động trả lời khi bận / lái xe (Away)" : "Smart auto-reply (Away / Driving)";
        String masterNote = vietnamese
            ? "Tự trả lời tin nhắn cá nhân qua Quick Reply chuẩn Android (chống spam, không lo khóa tài khoản)"
            : "Auto-replies to incoming direct messages via official Android RemoteInput with cooldown";
        View master = ZaloUi.toggleRow(group, context, masterLabel, "chat", enabled, darkMode,
            (b, checked) -> {
                app.zaxor.extension.zalo.messages.SmartAutoReply.setEnabled(context, checked);
                for (View c : children) if (c != null) ZaloUi.setChildRowVisible(list, c, checked, true);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(master), masterLabel, masterNote, darkMode);
        SettingsSearch.tagKeywords(master, "auto reply away driving busy tu dong tra loi ban lai xe");

        String msgTitle = vietnamese ? "Nội dung câu trả lời tự động" : "Auto-reply message text";
        View msgRow = ZaloUi.row(context, msgTitle, ZaloUi.zdsIcon(context, "edit_text", darkMode), true, darkMode, null);
        TextView msgLabel = ZaloUi.rowTitle(msgRow);
        Runnable updateMsg = () -> ZaloUi.setRowNote(msgLabel, msgTitle,
            app.zaxor.extension.zalo.messages.SmartAutoReply.replyText(context), darkMode);
        updateMsg.run();
        msgRow.setOnClickListener(v -> promptEditAutoReplyText(context, darkMode, vietnamese, updateMsg));
        group.addView(msgRow);
        children[0] = msgRow;

        String cdTitle = vietnamese ? "Thời gian chờ lặp lại mỗi người" : "Per-chat cooldown";
        View cdRow = ZaloUi.row(context, cdTitle, ZaloUi.zdsIcon(context, "auto_clockwise", darkMode), true, darkMode, null);
        TextView cdLabel = ZaloUi.rowTitle(cdRow);
        int[] cdSteps = { 5, 15, 30, 60 };
        Runnable updateCd = () -> {
            int mins = app.zaxor.extension.zalo.messages.SmartAutoReply.cooldownMinutes(context);
            int sent = app.zaxor.extension.zalo.messages.SmartAutoReply.sentCount();
            String sub = (vietnamese ? mins + " phút" : mins + " min")
                + (sent > 0 ? (vietnamese ? " • Đã trả lời: " + sent : " • Sent: " + sent) : "");
            ZaloUi.setRowNote(cdLabel, cdTitle, sub, darkMode);
        };
        updateCd.run();
        cdRow.setOnClickListener(v -> {
            int cur = app.zaxor.extension.zalo.messages.SmartAutoReply.cooldownMinutes(context);
            int next = cdSteps[0];
            for (int i = 0; i < cdSteps.length; i++) {
                if (cdSteps[i] == cur) { next = cdSteps[(i + 1) % cdSteps.length]; break; }
            }
            prefs.edit().putInt(ZaxorPrefs.AUTO_REPLY_COOLDOWN_MIN, next).apply();
            updateCd.run();
        });
        group.addView(cdRow);
        children[1] = cdRow;

        children[2] = ZaloUi.toggleRow(group, context,
            vietnamese ? "Áp dụng cả với nhóm chat" : "Also reply in group chats", "group",
            prefs.getBoolean(ZaxorPrefs.AUTO_REPLY_GROUPS, false), darkMode,
            (b, checked) -> prefs.edit().putBoolean(ZaxorPrefs.AUTO_REPLY_GROUPS, checked).apply());

        for (View c : children) c.setVisibility(enabled ? View.VISIBLE : View.GONE);
        app.zaxor.extension.zalo.messages.AiChat.addSettingsRows(group, context, darkMode, vietnamese);
    }

    private static void promptEditAutoReplyText(Context context, boolean darkMode, boolean vi, Runnable onSaved) {
        ZaloUi.showGlassInput(context,
            vi ? "Câu trả lời tự động (Away)" : "Auto-reply message",
            vi ? "Tin nhắn này sẽ tự gửi qua Android Quick Reply khi bạn bận / lái xe"
                : "Sent automatically via Android RemoteInput while Away/Driving",
            vi ? "Mình đang bận, sẽ nhắn lại sau…" : "I'm currently busy, will reply soon…",
            app.zaxor.extension.zalo.messages.SmartAutoReply.replyText(context),
            android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE,
            300,
            vi ? "Lưu" : "Save",
            text -> {
                app.zaxor.extension.zalo.messages.SmartAutoReply.setReplyText(context, text);
                if (onSaved != null) onSaved.run();
            });
    }

    static void addLabSwitch(LinearLayout list, Context context, SharedPreferences prefs,
            boolean dark, String language, String key, String en, String vi, String noteEn, String noteVi,
            String keywords) {
        String label = AuroraI18n.selectEnViOrTr(language, en, vi);
        View row = ZaloUi.toggleRow(list, context, label, "settings", prefs.getBoolean(key, false), dark,
            (button, checked) -> {
                prefs.edit().putBoolean(key, checked).apply();
                ZaloRemoteConfig.invalidateCache();
                if (Wave901.standaloneHighlightTools() && ConversationTools.isHighlightKey(key)) ConversationTools.refreshHighlights();
                if (LocalNotificationRules.isApplied() && DeviceTools.OA.equals(key)) LocalNotificationRules.refresh();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(row), label, AuroraI18n.selectEnViOrTr(language, noteEn, noteVi), dark);
        SettingsSearch.tagKeywords(row, en + " " + vi + " " + keywords);
    }

    private static void addHiddenZaloFeaturesRows(LinearLayout list, Context context, SharedPreferences prefs,
            boolean darkMode, boolean vietnamese) {
        ZaloUi.addGroup(list, context,
            vietnamese ? "Phòng thí nghiệm tính năng ẩn Zalo" : "Hidden Zalo Client Features Lab", darkMode);

        String language = AuroraI18n.resolveForAurora(context, vietnamese);
        ConversationTools.rows(list, context, prefs, darkMode, language);
        DeviceTools.rows(list, context, prefs, darkMode, language);
        Studio.rows(list, context, prefs, darkMode, language);
        String gifLabel = AuroraI18n.selectEnViOrTr(language,
            "GIF search button (@GIF)", "Nút tìm kiếm GIF (@GIF)");
        String gifNote = AuroraI18n.selectEnViOrTr(language,
            "Show @GIF search in chat attachment/sticker panel (enabled by default).",
            "Hiện nút tìm @GIF trong bảng đính kèm/sticker khi chat (mặc định bật sẵn).");
        View gifRow = ZaloUi.toggleRow(list, context, gifLabel, "sticker",
            prefs.getBoolean(ZaxorPrefs.SEARCH_GIF_IN_PANEL, true), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.SEARCH_GIF_IN_PANEL, checked).apply();
                ZaloRemoteConfig.invalidateCache();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(gifRow), gifLabel, gifNote, darkMode);
        SettingsSearch.tagKeywords(gifRow, "gif search @gif panel sticker tim kiem anh dong");
        addLabSwitch(list, context, prefs, darkMode, language, ZaxorPrefs.HIDDEN_SHORTCUTS,
            "Chat shortcuts", "Lối tắt trò chuyện",
            "Quote selected text, edit after pinning at least two items, search GIFs, keep sticker suggestions and open storage from chat.",
            "Trích dẫn đoạn đã chọn, sửa bảng ghim khi có ít nhất hai mục, tìm GIF, giữ gợi ý sticker và mở quản lý dung lượng từ chat.",
            "partial quote gif sticker pin storage trich dan ghim dung luong");
        addLabSwitch(list, context, prefs, darkMode, language, ZaxorPrefs.HIDDEN_VOICE_FIRST,
            "Start in voice message mode", "Ưu tiên ghi âm tin nhắn",
            "Start with audio instead of dictation when Zalo reads the default. You can still switch modes.",
            "Khi Zalo đọc chế độ mặc định, ưu tiên ghi âm thay cho đọc chính tả. Bạn vẫn có thể đổi chế độ.",
            "talkback voice only dictation accessibility ghi am chinh ta tro nang");
        addLabSwitch(list, context, prefs, darkMode, language, ZaxorPrefs.HIDDEN_VOICE_MEDIA,
            "Voice messages and media search", "Tin thoại và tìm kiếm tệp",
            "Request the new recorder, earpiece control and media search. Recording gestures depend on the conversation.",
            "Dùng giao diện ghi âm mới, tùy chọn loa trong và tìm kiếm tệp. Thao tác ghi âm tùy thuộc cuộc trò chuyện.",
            "voice preview hands free earpiece ghi am ranh tay nghe lai loa trong");
        addLabSwitch(list, context, prefs, darkMode, language, ZaxorPrefs.HIDDEN_PROFILE_TOOLS,
            "Profile and contact shortcuts", "Lối tắt hồ sơ và danh bạ",
            "Show profile privacy shortcuts, the contact menu, friend requests, Story music, emoji reactions and video settings when available.",
            "Hiện lối tắt riêng tư, menu danh bạ, lời mời kết bạn, nhạc Story, phản ứng trạng thái và cài đặt video khi được hỗ trợ.",
            "contacts story music emoji privacy nhac danh ba rieng tu");
        addLabSwitch(list, context, prefs, darkMode, language, ZaxorPrefs.HIDDEN_BUILD_INFO,
            "Open build info with one tap", "Chạm một lần để xem bản dựng",
            "Tap Version in About Zalo. This does not grant developer permissions.",
            "Chạm Phiên bản trong Thông tin về Zalo. Thao tác này không cấp quyền nhà phát triển.",
            "version build info phien ban");

        // 1. Chat UX: 10s Undo Delete, Floating Date, Realtime Inbox Preview & Reaction Detail/Undo
        String chatUxLabel = vietnamese
            ? "Hoàn tác xóa tin (10s), Ngày nổi & Xem trước tức thì"
            : "10s Undo Delete, Floating Date & Realtime Inbox Preview";
        String chatUxNote = vietnamese
            ? "Hoàn tác xóa tin 10s, hiệu ứng bàn phím IME mượt, ngày nổi, xem trước tức thì, ghi âm UI v2.3, gợi ý/Sheet cửa hàng Sticker, ghim thẻ QR E2EE, gửi POI, màu tên nhóm, Mini Profile, Focus Mode nhãn & tag không cần @"
            : "10s undo-delete, smooth IME keyboard animation, floating date, realtime preview, voice UI v2.3, sticker sheet store, pin/forward bank QR in E2EE, POI location, group name colors, Mini Profile, Focus Mode & prefix-free @mention";
        View chatUxRow = ZaloUi.toggleRow(list, context, chatUxLabel, "chat",
            prefs.getBoolean(ZaxorPrefs.HIDDEN_CHAT_UX, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_CHAT_UX, checked).apply();
                ZaloRemoteConfig.invalidateCache();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(chatUxRow), chatUxLabel, chatUxNote, darkMode);
        SettingsSearch.tagKeywords(chatUxRow, "undo delete floating date realtime inbox preview reaction detail hidden flag hoan tac xoa ngay noi");

        // 2. Media Reader: In-Chat Audio Player, MiniApp PDF, Native View Origin, EXIF Clear & Auto-HD
        String mediaLabel = vietnamese
            ? "Trình phát Audio chat, Xem PDF MiniApp & Ảnh Gốc Native"
            : "In-Chat Audio Player, MiniApp PDF & Native View Origin";
        String mediaNote = vietnamese
            ? "Trình phát Audio trong chat, xem PDF MiniApp, Google Photo Picker chuẩn Android, tab Thoại trong Kho Media, vuốt chọn nhiều ảnh, tự mở tệp sau tải, ảnh gốc/xóa EXIF native và tự tải HD"
            : "In-chat audio player, MiniApp PDF preview, native Google Photo Picker, MediaStore voice tab, gallery swipe multi-select, auto-open downloaded files, native original/EXIF clear, and auto-HD";
        View mediaRow = ZaloUi.toggleRow(list, context, mediaLabel, "my_documents",
            prefs.getBoolean(ZaxorPrefs.HIDDEN_MEDIA_READER, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_MEDIA_READER, checked).apply();
                ZaloRemoteConfig.invalidateCache();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(mediaRow), mediaLabel, mediaNote, darkMode);
        SettingsSearch.tagKeywords(mediaRow, "audio player pdf miniapp view origin original photo exif auto download hd caption share am thanh");

        // 3. Network & Camera: HTTP/3 (QUIC), Modern CameraX, Hardware ESC Back & Sync OS Font Size
        String netCamLabel = vietnamese
            ? "Tăng tốc mạng HTTP/3 (QUIC), CameraX, Quét PDF & phím ESC"
            : "HTTP/3 (QUIC), Modern CameraX, Doc Scanner & Hardware ESC";
        String netCamNote = vietnamese
            ? "HTTP/3 QUIC, CameraX + máy quét tài liệu PDF, Tìm kiếm toàn cục v3, tăng giới hạn 8 cửa sổ đa nhiệm thu nhỏ, phím ESC quay lại và đồng bộ cỡ chữ hệ thống (cần khởi động lại)"
            : "HTTP/3 QUIC, CameraX + Camera Doc Scanner, Global Search v3, 8 parallel minimized tasks, hardware ESC back, and OS font size sync (restart required)";
        View netCamRow = ZaloUi.toggleRow(list, context, netCamLabel, "setting",
            prefs.getBoolean(ZaxorPrefs.HIDDEN_NETWORK_CAMERA, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_NETWORK_CAMERA, checked).apply();
                ZaloRemoteConfig.invalidateCache();
                RestartPrompt.changed(ZaxorPrefs.HIDDEN_NETWORK_CAMERA, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(netCamRow), netCamLabel, netCamNote, darkMode);
        SettingsSearch.tagKeywords(netCamRow, "http3 quic network camerax camera legacy esc back keyboard os font size tang toc mang");

        // 4. Social & Visual: MediaPipe Face FX, Story Beauty, Multi-Photo Feed, Emoji Status, Reactions v3 & Unified Browser
        String socialLabel = vietnamese
            ? "Hiệu ứng MediaPipe, Làm đẹp Story & Bảng tin nâng cao"
            : "MediaPipe Face FX, Story Beauty & Enhanced Feed UI v3";
        String socialNote = vietnamese
            ? "MediaPipe Face FX, làm đẹp Story, ẩn thông tin người lạ sâu hơn, Feed Snapshot & phân loại danh mục, sảnh chờ nhóm mới, Mini Profile, tìm bạn mới, font Text Story, Emoji Status & Reactions v3"
            : "MediaPipe Face FX, Story beauty, hide stranger profile info, Feed Snapshot & categories, group lobby sheet, new Mini Profile, friend finder UI, Text Story fonts, Emoji Status & Reactions v3";
        View socialRow = ZaloUi.toggleRow(list, context, socialLabel, "search",
            prefs.getBoolean(ZaxorPrefs.HIDDEN_SOCIAL_BEAUTY, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_SOCIAL_BEAUTY, checked).apply();
                ZaloRemoteConfig.invalidateCache();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(socialRow), socialLabel, socialNote, darkMode);
        SettingsSearch.tagKeywords(socialRow, "mediapipe face effect story beauty multi photo feed emoji status reactions v3 unified browser hieu ung lam dep");

        // 5. Account & Group Tools: Friend Cleanup, E2EE Incognito, Clone Group, Account Data Export & PC-to-Mobile Backup
        String toolsLabel = vietnamese
            ? "Dọn bạn bè, E2EE Ẩn danh, Nhân bản nhóm & Xuất dữ liệu"
            : "Friend Cleanup, E2EE Incognito, Clone Group & Data Export";
        String toolsNote = vietnamese
            ? "Dọn bạn bè, lọc bạn bè đã khóa tài khoản, liên kết Email tài khoản, phân tích dung lượng chat, E2EE Ẩn danh, Nhân bản nhóm, OCR đăng nhập QR PC/Web, Trung tâm Dữ liệu nhạy cảm & Xuất dữ liệu"
            : "Friend Cleanup, Deactivated Friends list, Account Email setup, Chat Resource Analyzer, E2EE Incognito, Clone Group, QR PC-Web OCR, Sensitive Data Hub & Account Data Export";
        View toolsRow = ZaloUi.toggleRow(list, context, toolsLabel, "group",
            prefs.getBoolean(ZaxorPrefs.HIDDEN_TOOLS_CLEANUP, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_TOOLS_CLEANUP, checked).apply();
                ZaloRemoteConfig.invalidateCache();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(toolsRow), toolsLabel, toolsNote, darkMode);
        SettingsSearch.tagKeywords(toolsRow, "friend relation cleanup e2ee incognito clone group export data pc2mobile backup don ban be nhan ban nhom");

        // 6. Native Speech, AI Vision, Translate & CallStyle
        String speechLabel = vietnamese
            ? "Đọc chữ TTS / Thoại STT (E2EE), Dịch Native & CallStyle"
            : "Native TTS/STT (incl. E2EE), AI OCR, Translate & CallStyle";
        String speechNote = AuroraI18n.selectEnViOrTr(language,
            "Speech, OCR, translation controls and call connection warnings. Zalo manages caption availability and consent.",
            "Giọng nói, OCR, giao diện dịch và cảnh báo kết nối cuộc gọi. Zalo quản lý phụ đề và yêu cầu đồng ý.");
        View speechRow = ZaloUi.toggleRow(list, context, speechLabel, "edit",
            prefs.getBoolean(ZaxorPrefs.HIDDEN_SPEECH_TRANSLATE_CALL, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_SPEECH_TRANSLATE_CALL, checked).apply();
                ZaloRemoteConfig.invalidateCache();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(speechRow), speechLabel, speechNote, darkMode);
        SettingsSearch.tagKeywords(speechRow, "tts stt text to speech voice e2ee ai vision ocr auto translate feed callstyle voip notification doc chu dich");

        // 7. Next-Gen Image Codecs: JPEG XL (JXL) & HEIC
        String codecsLabel = vietnamese
            ? "Gửi ảnh JPEG XL (JXL) thế hệ mới & hỗ trợ HEIC"
            : "Next-Gen JPEG XL (JXL) Upload & HEIC Format Support";
        String codecsNote = vietnamese
            ? "Mở khóa tải ảnh định dạng JPEG XL nén siêu nét (chat thường, E2EE, Bảng tin, Story) và hỗ trợ đọc/gửi định dạng HEIC (cần khởi động lại)"
            : "Unlocks next-generation JPEG XL photo uploads (chat, E2EE, feed, story) and native HEIC image format support (restart required)";
        View codecsRow = ZaloUi.toggleRow(list, context, codecsLabel, "auto_clockwise",
            prefs.getBoolean(ZaxorPrefs.HIDDEN_NEXTGEN_CODECS, false), darkMode,
            (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.HIDDEN_NEXTGEN_CODECS, checked).apply();
                ZaloRemoteConfig.invalidateCache();
                RestartPrompt.changed(ZaxorPrefs.HIDDEN_NEXTGEN_CODECS, checked);
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(codecsRow), codecsLabel, codecsNote, darkMode);
        SettingsSearch.tagKeywords(codecsRow, "jxl jpeg xl heic heif codec photo upload e2ee feed story nen anh");

        // 8. Dynamic FeatureConfig Flag Inspector & Dev Activity Lab
        String dynLabel = vietnamese
            ? "Trình Quét Cờ Động & Dev Lab (Dynamic Flag Inspector)"
            : "Dynamic Flag Inspector & Dev Activity Lab";
        String dynNote = vietnamese
            ? "Tự động quét & ghi đè các cờ cấu hình mới phát sinh trên mọi bản Zalo tương lai (ẩn hoàn toàn token/PII)"
            : "Dynamically scans & overrides newly added Zalo client config flags across future updates (PII/token redacted)";
        View dynRow = ZaloUi.row(context, dynLabel, ZaloUi.zdsIcon(context, "setting", darkMode), true, darkMode, null);
        ZaloUi.setRowNote(ZaloUi.rowTitle(dynRow), dynLabel, dynNote, darkMode);
        dynRow.setOnClickListener(v -> app.zaxor.extension.zalo.extras.ZaloDynamicFlagLab.open(context, vietnamese));
        SettingsSearch.tagKeywords(dynRow, "dynamic flag inspector remote config feature flag dev activity lab quet co an");
        list.addView(dynRow);
    }
}
