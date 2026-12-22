package app.tweakbox.extension.reddit;

import android.content.Context;
import android.view.View;

/**
 * How unread chats look in the Chats list once Mark messages unread is on: a mark (the orange bar on the left,
 * Reddit's own dot on the right, both or neither) and bold text. Applies to chats Reddit counts as unread and to
 * chats marked unread on this device alike.
 */
final class ChatUnreadStyle {
    /** Stored. Append only. */
    static final int BAR = 0, DOT = 1, BAR_AND_DOT = 2, NONE = 3;
    private static final String FILE = "tweakbox_chat_unread_style";
    private static final String MARK = "mark", BOLD = "bold";
    private static volatile int mark = -1;
    private static volatile Boolean bold;

    private ChatUnreadStyle() {}

    static int clamp(int value) {
        return value < BAR || value > NONE ? BAR : value;
    }

    static int mark() {
        int cached = mark;
        if (cached >= 0) return cached;
        Context context = AppContext.get();
        if (context == null) return BAR;
        return mark = clamp(context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(MARK, BAR));
    }

    static void mark(int value) {
        mark = clamp(value);
        Context context = AppContext.get();
        if (context != null) context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(MARK, mark).apply();
    }

    /** Bold like Reddit's own unread rows. On by default, so Reddit's look stays unless turned off. */
    static boolean bold() {
        Boolean cached = bold;
        if (cached != null) return cached;
        Context context = AppContext.get();
        if (context == null) return true;
        return bold = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(BOLD, true);
    }

    static void bold(Context context, boolean value) {
        bold = value;
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(BOLD, value).apply();
    }

    static boolean bar(int mark, boolean unread) { return unread && (mark == BAR || mark == BAR_AND_DOT); }
    static boolean dot(int mark, boolean unread) { return unread && (mark == DOT || mark == BAR_AND_DOT); }
    static boolean bold(boolean on, boolean unread) { return on && unread; }

    /** The mark choice and the bold switch, shown under Mark messages unread. */
    static View[] rows(SettingsPage page) {
        Context context = page.activity;
        String[] labels = {
                context.getString(SettingsPage.string(context, "chat_unread_mark_bar")),
                context.getString(SettingsPage.string(context, "chat_unread_mark_dot")),
                context.getString(SettingsPage.string(context, "chat_unread_mark_both")),
                context.getString(SettingsPage.string(context, "chat_unread_mark_none")),
        };
        View choice = page.choice(context.getString(SettingsPage.string(context, "chat_unread_mark")),
                "icon_mark_read", labels, ChatUnreadStyle::mark, ChatUnreadStyle::mark);
        String title = context.getString(SettingsPage.string(context, "chat_unread_bold"));
        String summary = context.getString(SettingsPage.string(context, "chat_unread_bold_summary"));
        View weight = SettingsToggle.create(context, c -> SettingsToggle.label(c, title, summary),
                c -> bold(), ChatUnreadStyle::bold);
        return new View[]{choice, weight};
    }
}
