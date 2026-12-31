/*
 * Copyright (C) 2026 Vetra contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings.preference;

import static app.morphe.extension.instagram.utils.IgStr.str;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.preference.Preference;
import android.text.format.Formatter;

import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import app.hushgram.extension.instagram.misc.MediaCache;
import app.hushgram.extension.instagram.misc.SpoofLocation;
import app.hushgram.extension.instagram.profile.SentRequests;
import app.hushgram.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.settings.BooleanSetting;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.StringSetting;
import app.morphe.extension.instagram.settings.preference.widgets.ButtonPref;
import app.morphe.extension.instagram.settings.preference.widgets.ChoicePref;
import app.morphe.extension.instagram.settings.preference.widgets.InstagramPreferenceStyle;
import app.morphe.extension.instagram.settings.preference.widgets.ValueTextPref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * The switches of the features ported from HushGram, one each, and the rows under them.
 * A setting's strings are named after its key: {@code vetra_x} is {@code piko_x} and {@code piko_x_desc}.
 */
public enum PortedFeatures {
    ASK_BEFORE_CALL(Page.DM, SettingsStatus::askBeforeCall, Settings.ASK_BEFORE_CALL),
    CHAT_HISTORY(Page.DM, SettingsStatus::chatHistory, Settings.JUMP_IN_CHAT),

    ASK_BEFORE_FOLLOW(Page.PROFILE, SettingsStatus::askBeforeFollow, Settings.ASK_BEFORE_FOLLOW),
    SENT_REQUESTS(Page.PROFILE, SettingsStatus::sentRequests, Settings.SENT_FOLLOW_REQUESTS),

    FEED_SEEK_BAR(Page.POSTS, SettingsStatus::feedSeekBar, Settings.FEED_SEEK_BAR, Settings.FEED_SEEK_TIME),
    FEED_TAP_PAUSE(Page.POSTS, SettingsStatus::feedTapPause, Settings.TAP_FEED_VIDEO_TO_PAUSE, Settings.FEED_TAP_MIDDLE_ONLY),
    POST_TIME(Page.POSTS, SettingsStatus::postTime, Settings.SHOW_POST_TIME),
    HIDDEN_LIKE_COUNTS(Page.POSTS, SettingsStatus::hiddenLikeCounts, Settings.SHOW_HIDDEN_LIKE_COUNTS),
    COMMENT_SEARCH(Page.POSTS, SettingsStatus::commentSearch, Settings.COMMENT_SEARCH),
    COMMENT_TRANSLATE(Page.POSTS, SettingsStatus::autoTranslateComments, Settings.AUTO_TRANSLATE_COMMENTS),

    DOUBLE_TAP_SKIP(Page.REELS, SettingsStatus::reelDoubleTapSkip, Settings.DOUBLE_TAP_SKIP_REELS, Settings.REEL_SKIP_ARROWS),
    PINCH_ZOOM(Page.REELS, SettingsStatus::reelZoom, Settings.PINCH_ZOOM_REELS),
    KEEP_REEL_SPEED(Page.REELS, SettingsStatus::keepReelSpeed, Settings.KEEP_REEL_SPEED),
    REEL_POST_TIME(Page.REELS, SettingsStatus::reelPostTime, Settings.SHOW_REEL_POST_TIME,
            Settings.REEL_POST_TIME_AGO, Settings.REEL_POST_TIME_SECONDS),
    SEEN_REELS(Page.REELS, SettingsStatus::seenReels, Settings.HIDE_SEEN_REELS),
    LOW_VIEW_REELS(Page.REELS, SettingsStatus::lowViewReels, Settings.HIDE_LOW_VIEW_REELS),
    CAPTION_WORD_REELS(Page.REELS, SettingsStatus::captionWordReels, Settings.HIDE_CAPTION_WORD_REELS,
            Settings.CAPTION_WORDS_AS_PATTERNS),
    AI_LABELED_REELS(Page.REELS, SettingsStatus::aiLabeledReels, Settings.HIDE_AI_LABELED_REELS),
    PAID_PARTNERSHIP_REELS(Page.REELS, SettingsStatus::paidPartnershipReels, Settings.HIDE_PAID_PARTNERSHIP_REELS),

    STORY_SEEK_BAR(Page.STORY, SettingsStatus::storySeekBar, Settings.STORY_SEEK_BAR, Settings.STORY_SEEK_TIME),
    STORY_SPEED(Page.STORY, SettingsStatus::storySpeed, Settings.STORY_SPEED_BUTTON),
    STORY_UPLOAD_QUALITY(Page.STORY, SettingsStatus::storyUploadQuality, Settings.UPLOAD_STORIES_AT_FULL_QUALITY),

    BACKGROUND_PLAY(Page.SYSTEM, SettingsStatus::backgroundPlay, Settings.KEEP_PLAYING_IN_BACKGROUND),
    DATA_SAVER(Page.SYSTEM, SettingsStatus::dataSaver, Settings.DATA_SAVER, Settings.DATA_SAVER_MOBILE_DATA_ONLY),
    MEDIA_CACHE(Page.SYSTEM, SettingsStatus::mediaCache, Settings.CLEAR_MEDIA_CACHE),
    SPOOF_LOCATION(Page.SYSTEM, SettingsStatus::spoofLocation, Settings.SPOOF_LOCATION);

    /** The settings page a switch is on. */
    public enum Page { DM, PROFILE, POSTS, REELS, STORY, SYSTEM }

    public final Page page;
    /** Whether the feature's patch was applied to this app. */
    private final BooleanSupplier applied;
    public final BooleanSetting setting;
    /** Switches that change how the feature works, usable while it is on. */
    public final BooleanSetting[] options;

    PortedFeatures(Page page, BooleanSupplier applied, BooleanSetting setting, BooleanSetting... options) {
        this.page = page;
        this.applied = applied;
        this.setting = setting;
        this.options = options;
    }

    public static boolean any(Page page) {
        for (PortedFeatures feature : values()) {
            if (feature.page == page && feature.applied.getAsBoolean()) return true;
        }
        return false;
    }

    /** Lists the features on the About page. */
    public static void addStatus(Map<String, Boolean> flags) {
        for (PortedFeatures feature : values()) {
            flags.put(str(title(feature.setting.key)), feature.applied.getAsBoolean());
        }
    }

    static void addRows(ScreenBuilder screen, Helper helper, Context context, Page page) {
        for (PortedFeatures feature : values()) {
            if (feature.page != page || !feature.applied.getAsBoolean()) continue;
            screen.addPreference(toggle(helper, feature.setting));
            feature.addOptions(screen, helper, context);
        }
    }

    private void addOptions(ScreenBuilder screen, Helper helper, Context context) {
        for (BooleanSetting option : options) screen.addPreference(whenOn(helper, toggle(helper, option)));

        switch (this) {
            case DOUBLE_TAP_SKIP:
                choice(screen, helper, context, Settings.DOUBLE_TAP_SKIP_REELS_SECONDS,
                        value -> str("piko_seconds_value", value), "5", "10", "15", "20", "30");
                break;
            case LOW_VIEW_REELS:
                text(screen, helper, context, Settings.MIN_REEL_VIEWS).setNumericOnly(true);
                text(screen, helper, context, Settings.MIN_REEL_LIKES).setNumericOnly(true);
                break;
            case CAPTION_WORD_REELS:
                text(screen, helper, context, Settings.REELS_BLOCKED_WORDS);
                break;
            case COMMENT_TRANSLATE:
                text(screen, helper, context, Settings.AUTO_TRANSLATE_SKIP_LANGUAGES);
                break;
            case STORY_UPLOAD_QUALITY:
                choice(screen, helper, context, Settings.UPLOAD_VIDEO_RESOLUTION,
                        value -> own(value, value.substring(1) + "p"), "INSTAGRAM", "P1080", "P1440", "P2160");
                choice(screen, helper, context, Settings.UPLOAD_VIDEO_BITRATE,
                        value -> own(value, value.substring(5) + " Mbps"),
                        "INSTAGRAM", "MBPS_12", "MBPS_16", "MBPS_20", "MBPS_25", "MBPS_35", "MBPS_50");
                choice(screen, helper, context, Settings.UPLOAD_PHOTO_QUALITY,
                        value -> own(value, value.substring(1) + "%"), "INSTAGRAM", "Q90", "Q95", "Q100");
                choice(screen, helper, context, Settings.UPLOAD_QUALITY_APPLIES_TO,
                        value -> str("ALL".equals(value) ? "piko_upload_scope_all" : "piko_upload_scope_stories"),
                        "STORIES", "ALL");
                break;
            case SPOOF_LOCATION:
                text(screen, helper, context, Settings.SPOOF_LOCATION_PLACE).setCheck(
                        place -> place.trim().isEmpty() || SpoofLocation.parse(place) != null,
                        "piko_spoof_location_place_invalid");
                break;
            case MEDIA_CACHE:
                choice(screen, helper, context, Settings.MEDIA_CACHE_LIMIT_MB,
                        value -> value + " MB", "100", "250", "500", "1000", "2000", "4000");
                screen.addPreference(clearCacheRow(helper, context));
                break;
            case SENT_REQUESTS:
                screen.addPreference(whenOn(helper, helper.buttonPreference(
                        str("piko_view_sent_requests"),
                        str("piko_view_sent_requests_desc"),
                        Constants.PIKO_FRAGMENT_SENT_REQUESTS)));
                break;
            default:
        }
    }

    /** Instagram's own value, or the text for a chosen one. */
    private static String own(String value, String chosen) {
        return "INSTAGRAM".equals(value) ? str("piko_upload_instagram") : chosen;
    }

    static String title(String key) {
        return "piko_" + key.substring("vetra_".length());
    }

    private static Preference toggle(Helper helper, BooleanSetting setting) {
        String title = title(setting.key);
        return helper.switchPreference(str(title), str(title + "_desc"), setting);
    }

    private Preference whenOn(Helper helper, Preference row) {
        return helper.availableWhen(row, () -> SharedPref.getBooleanPref(setting));
    }

    private void choice(ScreenBuilder screen, Helper helper, Context context, StringSetting option,
                        ChoicePref.Label label, String... values) {
        ChoicePref row = new ChoicePref(context, values, label);
        String title = title(option.key);
        row.setTitle(str(title));
        row.setDialogTitle(str(title));
        row.setKey(option.key);
        row.setDefaultValue(option.defaultValue);
        screen.addPreference(whenOn(helper, row));
    }

    private ValueTextPref text(ScreenBuilder screen, Helper helper, Context context, StringSetting option) {
        ValueTextPref row = new ValueTextPref(context);
        String title = title(option.key);
        row.setTitle(str(title));
        row.setDialogTitle(str(title));
        row.setDialogMessage(str(title + "_desc"));
        row.setSummary(str(title + "_desc"));
        row.setKey(option.key);
        row.setDefaultValue(option.defaultValue);
        screen.addPreference(whenOn(helper, row));
        return row;
    }

    private static Preference clearCacheRow(Helper helper, Context context) {
        ButtonPref row = helper.buttonPreference(
                str("piko_media_cache_clear_now"), str("piko_media_cache_clear_now_desc"), "piko_media_cache_clear_now");
        row.setOnPreferenceClickListener(preference -> {
            new AlertDialog.Builder(InstagramPreferenceStyle.dialogContext(context))
                    .setTitle(str("piko_media_cache_clear_now"))
                    .setMessage(str("piko_media_cache_clear_now_desc"))
                    .setNegativeButton(str("piko_cancel"), null)
                    .setPositiveButton(str("piko_media_cache_clear"), (dialog, which) -> clearCache(context))
                    .show();
            return true;
        });
        return row;
    }

    private static void clearCache(Context context) {
        Context application = context.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            long freed = Math.max(0, MediaCache.clearNow(application));
            Utils.runOnMainThread(() -> Utils.showToastShort(
                    str("piko_media_cache_cleared", Formatter.formatShortFileSize(application, freed))));
        });
    }

    /** The accounts asked to follow that haven't answered. A tap opens the profile, where the request can be taken back. */
    static void addSentRequests(ScreenBuilder screen, Helper helper, Context context) {
        // The list is read from a file the first time.
        Utils.runOnBackgroundThread(() -> {
            List<SentRequests.Request> requests = SentRequests.all(SentRequests.shownOwner());
            Utils.runOnMainThread(() -> {
                if (requests.isEmpty()) {
                    Preference empty = helper.buttonPreference(
                            str("piko_sent_requests_empty"), str("piko_sent_requests_empty_desc"), null);
                    empty.setSelectable(false);
                    screen.addPreference(empty);
                }
                for (SentRequests.Request request : requests) {
                    Preference row = helper.buttonPreference("@" + request.username, request.name, null);
                    row.setOnPreferenceClickListener(preference -> {
                        openProfile(context, request.username);
                        return true;
                    });
                    screen.addPreference(row);
                }
            });
        });
    }

    private static void openProfile(Context context, String username) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.instagram.com/" + Uri.encode(username) + "/"))
                    .setPackage(context.getPackageName()));
        } catch (RuntimeException e) {
            Logger.printException(() -> "Failed to open a requested profile", e);
        }
    }
}
