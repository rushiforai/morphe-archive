package app.bin0culars.extension.reddit.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import app.bin0culars.extension.reddit.settings.BinocularsMods.DialogState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class BuiltInSettings {

    static final String PAGE_ID = "reddit";
    static final String KEY_PREFIX = "builtin_";

    private static final String TARGET_ROOT = "reddit://reddit/settings";
    private static final String TARGET_ACCOUNT = "reddit://reddit/settings/account";
    private static final String TARGET_NOTIFICATIONS = "reddit://reddit/settings/notifications";

    static final class Entry {
        final String id;
        final String target;
        final String[] keywords;

        Entry(String id, String target, String... keywords) {
            this.id = id;
            this.target = target;
            this.keywords = keywords;
        }
    }

    static final List<Entry> ENTRIES = Collections.unmodifiableList(Arrays.asList(
            new Entry("dark_mode", TARGET_ROOT,
                    "dark", "night", "black", "theme", "light", "white"),
            new Entry("auto_dark_mode", TARGET_ROOT,
                    "dark", "automatic", "auto", "sunset", "sunrise", "system", "os"),
            new Entry("themes", TARGET_ROOT,
                    "theme", "colour", "color", "amoled", "midnight", "black", "mint", "pony", "trees", "night"),
            new Entry("default_view", TARGET_ROOT,
                    "card", "compact", "view", "layout", "list", "classic"),
            new Entry("thumbnails", TARGET_ROOT,
                    "thumbnail", "preview", "image"),
            new Entry("show_mature", TARGET_ROOT,
                    "nsfw", "mature", "adult", "18"),
            new Entry("blur_mature", TARGET_ROOT,
                    "nsfw", "mature", "blur", "adult"),
            new Entry("low_data", TARGET_ROOT,
                    "data", "saver", "mobile", "cellular", "quality", "bandwidth"),
            new Entry("text_size", TARGET_ROOT,
                    "text", "font", "size", "bigger", "smaller", "larger", "read"),
            new Entry("autoplay_videos", TARGET_ROOT,
                    "autoplay", "video", "play", "wifi"),
            new Entry("autoplay_gifs", TARGET_ROOT,
                    "autoplay", "gif", "animated", "animation"),
            new Entry("reduce_motion", TARGET_ROOT,
                    "motion", "animation", "transition", "accessibility"),
            new Entry("language", TARGET_ROOT,
                    "language", "translate", "translation", "english"),
            new Entry("open_links", TARGET_ROOT,
                    "link", "browser", "chrome", "url", "web"),
            new Entry("comment_sort", TARGET_ROOT,
                    "comment", "sort", "order", "best", "top", "new"),
            new Entry("comment_jump", TARGET_ROOT,
                    "comment", "jump", "next", "button", "navigate"),
            new Entry("keyword_highlights", TARGET_ROOT,
                    "comment", "keyword", "highlight", "search"),
            new Entry("image_attribution", TARGET_ROOT,
                    "save", "image", "watermark", "attribution", "share", "download"),
            new Entry("notifications", TARGET_NOTIFICATIONS,
                    "notification", "push", "alert", "notify", "inbox", "upvote", "reply"),
            new Entry("chat_permissions", TARGET_ACCOUNT,
                    "chat", "message", "dm", "request", "permission"),
            new Entry("muted_communities", TARGET_ACCOUNT,
                    "mute", "community", "subreddit", "hide"),
            new Entry("blocked_accounts", TARGET_ACCOUNT,
                    "block", "blocked", "user", "account"),
            new Entry("account", TARGET_ACCOUNT,
                    "account", "email", "password", "login", "location")
    ));

    private BuiltInSettings() {
    }

    static Entry findByKey(String key) {
        if (key == null || !key.startsWith(KEY_PREFIX)) {
            return null;
        }
        String id = key.substring(KEY_PREFIX.length());
        for (Entry entry : ENTRIES) {
            if (id.equals(entry.id)) {
                return entry;
            }
        }
        return null;
    }

    static String getTitle(Context context, Entry entry) {
        return BinocularsMods.getString(context, "bin0culars_builtin_" + entry.id + "_title");
    }

    static String getPath(Context context, Entry entry) {
        return BinocularsMods.getString(context, "bin0culars_builtin_" + entry.id + "_path");
    }

    static String getDoes(Context context, Entry entry) {
        return BinocularsMods.getString(context, "bin0culars_builtin_" + entry.id + "_does");
    }

    static String getCatalogTitles(Context context) {
        List<String> titles = new ArrayList<>(ENTRIES.size());
        for (Entry entry : ENTRIES) {
            String title = getTitle(context, entry);
            if (!title.isEmpty()) {
                titles.add(BinocularsMods.sanitizeCatalogField(title));
            }
        }
        return String.join(", ", titles);
    }

    static String getDetail(Context context, Entry entry) {
        String title = getTitle(context, entry);
        if (title.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(KEY_PREFIX).append(entry.id).append(']');
        String path = getPath(context, entry);
        if (!path.isEmpty()) {
            sb.append("\nwhere: ").append(BinocularsMods.sanitizeCatalogField(path));
        }
        sb.append("\ntitle: ").append(BinocularsMods.sanitizeCatalogField(title));
        String does = getDoes(context, entry);
        if (!does.isEmpty()) {
            sb.append("\ndoes: ").append(BinocularsMods.sanitizeCatalogField(does));
        }
        return sb.toString();
    }

    static void open(DialogState state, Entry entry) {
        if (state == null || state.context == null || entry == null) {
            return;
        }
        Context context = state.context;
        Activity activity = state.activity;
        BinocularsMods.dismissSettings();
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(entry.target))
                    .setPackage(context.getPackageName());
            SettingsAssistant.startExternalIntent(context, activity, intent);
        } catch (Exception ignored) {
        }
    }
}
