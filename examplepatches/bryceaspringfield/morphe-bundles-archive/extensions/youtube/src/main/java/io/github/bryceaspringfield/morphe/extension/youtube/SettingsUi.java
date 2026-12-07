package io.github.bryceaspringfield.morphe.extension.youtube;

import android.content.Context;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.MultiSelectListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.text.InputType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;

@SuppressWarnings({"deprecation", "unused"})
public final class SettingsUi {

    private SettingsUi() {
    }

    private static java.lang.ref.WeakReference<Object> fragmentRef = new java.lang.ref.WeakReference<>(null);

    public static void setFragment(Object fragment) {
        fragmentRef = new java.lang.ref.WeakReference<>(fragment);
    }

    public static void addSettings() {
        Object f = fragmentRef.get();
        if (f != null) addSettings(f);
    }

    public static void addSettings(Object fragmentObject) {
        try {
            XSettings.load();
            PreferenceFragment fragment = (PreferenceFragment) fragmentObject;
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null || root.findPreference("yx_channel_filters") != null) return;
            Context ctx = fragment.getContext();
            PreferenceGroup feed = screenOf(root, "feed");
            PreferenceGroup player = category(ctx, screenOf(root, "player"), "cat_extras");
            PreferenceGroup video = category(ctx, screenOf(root, "video"), "cat_extras");
            PreferenceGroup dearrow = category(ctx, screenOf(root, "dearrow"), "cat_extras");
            PreferenceGroup ryd = category(ctx, screenOf(root, "return_youtube_dislike"), "cat_extras");
            PreferenceGroup misc = category(ctx, screenOf(root, "misc"), "cat_extras");

            PreferenceCategory filters = category(ctx, feed, "cat_filters");
            Preference channels = new Preference(ctx);
            channels.setKey("yx_channel_filters");
            channels.setTitle(Strings.get("channel_rules"));
            channels.setSummary(channelSummary());
            channels.setOnPreferenceClickListener(pref -> {
                ChannelFilterUi.showList(ctx, () -> pref.setSummary(channelSummary()));
                return true;
            });
            filters.addPreference(channels);
            text(ctx, filters, XSettings.MAX_AGE, "max_age", "max_age_summary", false);
            toggle(ctx, filters, XSettings.HIDE_MEMBERS_ONLY, "members_only", "members_only_summary");
            toggle(ctx, filters, XSettings.HIDE_UPCOMING, "upcoming", "upcoming_summary");
            toggle(ctx, filters, XSettings.HIDE_HOME_PLAYLISTS, "home_playlists", "home_playlists_summary");
            toggle(ctx, filters, XSettings.HIDE_HOME_COURSES, "home_courses", "home_courses_summary");
            toggle(ctx, filters, XSettings.HIDE_HOME_PODCASTS, "home_podcasts", "home_podcasts_summary");
            if (!mergeIntoMorphe(root, XSettings.HIDE_HOME_LIVE, XSettings.MORPHE_HIDE_LIVE)) {
                toggle(ctx, filters, XSettings.HIDE_HOME_LIVE, "home_live", "home_live_summary");
            }
            toggle(ctx, filters, XSettings.HIDE_PAST_STREAMS, "past_streams", "past_streams_summary");
            String[] topicLabels = new String[Topics.KEYS.length];
            for (int i = 0; i < topicLabels.length; i++) topicLabels[i] = Topics.label(i);
            multi(ctx, filters, XSettings.TOPICS, "yx_topics_list", "topics", "topics_summary", topicLabels, Topics.KEYS);
            multi(ctx, filters, XSettings.HIDDEN_CATEGORIES, "yx_categories_list", "categories", "categories_summary",
                    Categories.ALL, Categories.ALL);
            toggle(ctx, filters, XSettings.HIDE_DISLIKE_SHARE, "dislike_share", "dislike_share_summary");
            text(ctx, filters, XSettings.DISLIKE_SHARE_PERCENT, "dislike_share_percent", "dislike_share_percent_summary", false);
            text(ctx, filters, XSettings.DISLIKE_SHARE_MIN_VOTES, "dislike_share_min_votes", "dislike_share_min_votes_summary", false);

            PreferenceCategory where = category(ctx, feed, "cat_where");
            toggle(ctx, where, XSettings.APPLY_HOME, "apply_home", null);
            toggle(ctx, where, XSettings.APPLY_SUBSCRIPTIONS, "apply_subscriptions", null);
            toggle(ctx, where, XSettings.APPLY_SEARCH, "apply_search", null);
            toggle(ctx, where, XSettings.APPLY_RELATED, "apply_related", null);

            PreferenceCategory auto = category(ctx, feed, "cat_auto");
            toggle(ctx, auto, XSettings.AUTO_DISLIKE_FILTERED, "auto_dislike", "auto_dislike_summary");
            toggle(ctx, auto, XSettings.AUTO_REASON, "auto_reason", "auto_reason_summary");
            toggle(ctx, auto, XSettings.SWIPE_NOT_INTERESTED, "swipe_not_interested", "swipe_not_interested_summary");
            ListPreference watched = new ListPreference(ctx);
            watched.setKey(XSettings.AUTO_WATCHED.key);
            watched.setTitle(Strings.get("auto_watched"));
            watched.setDialogTitle(Strings.get("auto_watched"));
            watched.setEntries(new String[]{Strings.get("auto_watched_off"), Strings.get("auto_watched_partly"),
                    Strings.get("auto_watched_fully")});
            watched.setEntryValues(new String[]{"off", "partly", "fully"});
            watched.setValue(XSettings.AUTO_WATCHED.get());
            watched.setSummary(Strings.get("auto_watched_summary"));
            auto.addPreference(watched);
            PreferenceCategory watchedWhere = category(ctx, feed, "cat_watched_where");
            toggle(ctx, watchedWhere, XSettings.WATCHED_HOME, "apply_home", null);
            toggle(ctx, watchedWhere, XSettings.WATCHED_SUBSCRIPTIONS, "apply_subscriptions", null);
            toggle(ctx, watchedWhere, XSettings.WATCHED_CHANNEL, "apply_channel", null);
            toggle(ctx, watchedWhere, XSettings.WATCHED_SEARCH, "apply_search", null);
            toggle(ctx, watchedWhere, XSettings.WATCHED_RELATED, "apply_related", null);
            EditTextPreference resuggested = new EditTextPreference(ctx);
            resuggested.setKey(XSettings.RESUGGESTED_LIMIT.key);
            resuggested.setTitle(Strings.get("resuggested"));
            resuggested.setDialogTitle(Strings.get("resuggested"));
            resuggested.setDialogMessage(Strings.get("resuggested_dialog"));
            resuggested.setText(XSettings.RESUGGESTED_LIMIT.get());
            resuggested.getEditText().setInputType(InputType.TYPE_CLASS_NUMBER);
            resuggested.setSummary(resuggestedSummary(XSettings.RESUGGESTED_LIMIT.get()));
            resuggested.setOnPreferenceChangeListener((pref, value) -> {
                String v = String.valueOf(value).trim();
                if (!v.matches("\\d{1,4}")) {
                    Utils.showToastShort(Strings.get("resuggested_invalid"));
                    return false;
                }
                v = String.valueOf(Integer.parseInt(v));
                XSettings.RESUGGESTED_LIMIT.save(v);
                pref.setSummary(resuggestedSummary(v));
                ((EditTextPreference) pref).setText(v);
                return false;
            });
            auto.addPreference(resuggested);
            toggle(ctx, auto, XSettings.RESUGGESTED_RELATED, "resuggested_related", "resuggested_related_summary");
            toggle(ctx, auto, XSettings.AUTO_LIKE, "auto_like", "auto_like_summary");
            text(ctx, auto, XSettings.DISLIKE_CHANNELS, "dislike_channels", "dislike_channels_summary", true);
            toggle(ctx, video, XSettings.LIVE_CATCH_UP, "live_catch_up", "live_catch_up_summary");
            text(ctx, video, XSettings.LIVE_CATCH_UP_SPEED, "live_catch_up_speed", "live_catch_up_speed_summary", false);
            text(ctx, video, XSettings.LIVE_CATCH_UP_DELAY, "live_catch_up_delay", "live_catch_up_delay_summary", false);

            text(ctx, video, XSettings.SLEEP_MINUTES, "sleep_timer", "sleep_timer_summary", false);

            PreferenceGroup playback = video;
            toggle(ctx, playback, XSettings.KEEP_PLAYING_SCREEN_OFF, "keep_playing", "keep_playing_summary");
            toggle(ctx, playback, XSettings.AUDIO_ONLY, "audio_only", "audio_only_summary");
            toggle(ctx, playback, XSettings.AUDIO_ONLY_ROW, "audio_only_row", "audio_only_row_summary");
            toggle(ctx, playback, XSettings.AUDIO_ONLY_SCREEN_OFF, "audio_only_off", "audio_only_off_summary");
            toggle(ctx, playback, XSettings.AUDIO_ONLY_LOW_DATA, "audio_only_low", "audio_only_low_summary");
            toggle(ctx, playback, XSettings.AUTO_PIP, "auto_pip", "auto_pip_summary");

            toggle(ctx, player, XSettings.SAVE_OPENS_CHOOSER, "save_chooser", "save_chooser_summary");
            ListPreference saveStyle = new ListPreference(ctx);
            saveStyle.setKey(XSettings.SAVE_STYLE.key);
            saveStyle.setTitle(Strings.get("save_style"));
            saveStyle.setDialogTitle(Strings.get("save_style"));
            saveStyle.setEntries(new String[]{Strings.get("save_style_sheet"), Strings.get("save_style_list")});
            saveStyle.setEntryValues(new String[]{"sheet", "list"});
            saveStyle.setValue(XSettings.SAVE_STYLE.get());
            saveStyle.setSummary(Strings.get("save_style_summary"));
            player.addPreference(saveStyle);
            toggle(ctx, player, XSettings.HIDE_COMMENTS_COMMUNITY, "hide_community", "hide_community_summary");
            toggle(ctx, player, XSettings.HIDE_CHANNEL_BAR_DOTS, "hide_dots", null);
            toggle(ctx, player, XSettings.LIVE_CHAT_ALL_MESSAGES, "live_chat_all", "live_chat_all_summary");
            toggle(ctx, dearrow, XSettings.DEARROW_TAP, "dearrow_tap", "dearrow_tap_summary");
            toggle(ctx, dearrow, XSettings.DEARROW_SUGGEST, "dearrow_suggest", "dearrow_suggest_summary");
            toggle(ctx, player, XSettings.COMMENT_TITLE, "comment_title", "comment_title_summary");
            toggle(ctx, player, XSettings.CHAT_AVATAR_CHANNEL, "chat_avatar", "chat_avatar_summary");
            ListPreference votes = new ListPreference(ctx);
            votes.setKey(XSettings.VOTE_FORMAT.key);
            votes.setTitle(Strings.get("vote_format"));
            votes.setDialogTitle(Strings.get("vote_format"));
            votes.setEntries(new String[]{Strings.get("vote_format_count"), Strings.get("vote_format_percent"),
                    Strings.get("vote_format_both")});
            votes.setEntryValues(new String[]{"count", "percent", "both"});
            votes.setValue(XSettings.VOTE_FORMAT.get());
            votes.setSummary(Strings.get("vote_format_summary"));
            ryd.addPreference(votes);

            toggle(ctx, misc, XSettings.FIX_NAVIGATION_TAPS, "fix_nav", null);
            toggle(ctx, misc, XSettings.FIX_NETWORK_RECOVERY, "fix_network", "fix_network_summary");
            toggle(ctx, misc, XSettings.DEBUG, "debug", "debug_summary");
            hideUnusedMorpheFilter(root, "morphe_hide_videos_by_duration");
            hideUnusedMorpheFilter(root, "morphe_hide_videos_by_views");
        } catch (Exception e) {
            Logger.printException(() -> "YouTube Extras: settings screen failed", e);
        }
    }

    private static boolean mergeIntoMorphe(PreferenceScreen root, BooleanSetting ours, String morpheKey) {
        Setting<?> morphe = XSettings.morphe(morpheKey);
        if (!(morphe instanceof BooleanSetting) || root.findPreference(morpheKey) == null) return false;
        if (ours.get()) {
            ((BooleanSetting) morphe).save(true);
            ours.save(false);
            Preference row = root.findPreference(morpheKey);
            if (row instanceof SwitchPreference) ((SwitchPreference) row).setChecked(true);
        }
        Logger.printInfo(() -> "YouTube Extras: " + ours.key + " merged into " + morpheKey);
        return true;
    }

    private static void hideUnusedMorpheFilter(PreferenceScreen root, String prefix) {
        String[] parts = {"_minimum", "_maximum"};
        Preference first = root.findPreference(prefix + parts[0]);
        if (first == null) return;
        for (String part : parts) {
            Setting<?> value = XSettings.morphe(prefix + part);
            if (value == null) return;
            Object v = value.get();
            if (v != null && !"0".equals(String.valueOf(v)) && !String.valueOf(v).isEmpty()) return;
        }
        PreferenceGroup holder = parentOf(root, first);
        while (holder != null && !(holder instanceof PreferenceScreen) && holder != root) holder = parentOf(root, holder);
        if (holder == null || holder == root) return;
        PreferenceGroup outer = parentOf(root, holder);
        if (outer == null) return;
        outer.removePreference(holder);
        Logger.printInfo(() -> "YouTube Extras: Morphe's unused " + prefix + " screen hidden; YouTube Extras filters by it");
    }

    private static PreferenceGroup parentOf(PreferenceGroup group, Preference child) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference p = group.getPreference(i);
            if (p == child) return group;
            if (p instanceof PreferenceGroup g) {
                PreferenceGroup found = parentOf(g, child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static PreferenceGroup screenOf(PreferenceScreen root, String name) {
        PreferenceGroup g = find(root, java.util.regex.Pattern.compile("morphe_settings_screen_\\d+_" + name + "(_sort_.*)?"));
        if (g != null) return g;
        Logger.printException(() -> "YouTube Extras: Morphe screen " + name + " not found, using the root");
        return root;
    }

    private static PreferenceGroup find(PreferenceGroup group, java.util.regex.Pattern key) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference p = group.getPreference(i);
            if (p instanceof PreferenceGroup g) {
                if (g.getKey() != null && key.matcher(g.getKey()).matches()) return g;
                PreferenceGroup inner = find(g, key);
                if (inner != null) return inner;
            }
        }
        return null;
    }

    private static String channelSummary() {
        java.util.List<ChannelFilterUi.Entry> entries = ChannelFilterUi.read(XSettings.CHANNEL_RULES.get(), new java.util.ArrayList<>());
        if (entries.isEmpty()) return Strings.get("cf_summary_none");
        java.util.List<String> names = new java.util.ArrayList<>();
        for (ChannelFilterUi.Entry e : entries) names.add(e.channel);
        return String.format(Strings.get("cf_summary"), entries.size()) + ": " + String.join(", ", names);
    }

    private static PreferenceCategory category(Context ctx, PreferenceGroup parent, String titleKey) {
        PreferenceCategory c = new PreferenceCategory(ctx);
        c.setTitle(Strings.get(titleKey));
        parent.addPreference(c);
        return c;
    }

    private static void toggle(Context ctx, PreferenceGroup parent, BooleanSetting s, String titleKey, String summaryKey) {
        SwitchPreference p = new SwitchPreference(ctx);
        p.setKey(s.key);
        p.setTitle(Strings.get(titleKey));
        if (summaryKey != null) p.setSummary(Strings.get(summaryKey));
        p.setDefaultValue(s.defaultValue);
        p.setChecked(s.get());
        parent.addPreference(p);
    }

    private static String resuggestedSummary(String value) {
        int n;
        try {
            n = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            n = Resuggested.DEFAULT_LIMIT;
        }
        return n <= 0 ? Strings.get("resuggested_off") : String.format(Strings.get("resuggested_summary"), n);
    }

    private static void text(Context ctx, PreferenceGroup parent, StringSetting s, String titleKey, String summaryKey,
                             boolean multiline) {
        EditTextPreference p = new EditTextPreference(ctx);
        p.setKey(s.key);
        p.setTitle(Strings.get(titleKey));
        p.setDialogTitle(Strings.get(titleKey));
        p.setSummary(Strings.get(summaryKey));
        p.setText(s.get());
        p.getEditText().setInputType(InputType.TYPE_CLASS_TEXT | (multiline
                ? InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS : 0));
        if (multiline) p.getEditText().setMinLines(4);
        parent.addPreference(p);
    }

    private static void multi(Context ctx, PreferenceGroup parent, StringSetting s, String key, String titleKey,
                              String summaryKey, String[] labels, String[] values) {
        MultiSelectListPreference p = new MultiSelectListPreference(ctx);
        p.setKey(key);
        p.setPersistent(false);
        p.setTitle(Strings.get(titleKey));
        p.setDialogTitle(Strings.get(titleKey));
        p.setEntries(labels);
        p.setEntryValues(values);
        Set<String> chosen = new HashSet<>();
        for (String v : s.get().split(",")) if (!v.trim().isEmpty()) chosen.add(v.trim());
        p.setValues(chosen);
        p.setSummary(summary(summaryKey, chosen));
        p.setOnPreferenceChangeListener((pref, value) -> {
            @SuppressWarnings("unchecked") Set<String> set = (Set<String>) value;
            String[] ordered = set.toArray(new String[0]);
            Arrays.sort(ordered);
            s.save(String.join(",", ordered));
            pref.setSummary(summary(summaryKey, set));
            return true;
        });
        parent.addPreference(p);
    }

    private static String summary(String summaryKey, Set<String> chosen) {
        return chosen.isEmpty() ? Strings.get(summaryKey) : String.join(", ", chosen);
    }
}
