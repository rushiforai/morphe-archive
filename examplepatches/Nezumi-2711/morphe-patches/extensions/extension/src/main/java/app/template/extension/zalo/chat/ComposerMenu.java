package app.template.extension.zalo.chat;

import android.content.Context;

import java.util.List;

/** Nezumi's items at the top of the composer's more menu, always in the order of their ids. */
public final class ComposerMenu {
    private ComposerMenu() { }

    /** Item ids; Zalo's own are far below. */
    public static final int SCHEDULE_MESSAGE = 0x4e90;
    public static final int TRANSLATION_LANGUAGE = 0x4e91;

    public static void add(Context context, List<Object> items, int id, String icon, String name) {
        int position = 0;
        while (position < items.size()) {
            int other = ComposerMenuBridge.itemId(items.get(position));
            if (other < SCHEDULE_MESSAGE || other >= id) break;
            position++;
        }
        items.add(position, ComposerMenuBridge.newItem(id,
            context.getResources().getIdentifier(icon, "drawable", context.getPackageName()), name));
    }

    /** Conversation uid of the chat whose {@code menu} was tapped: a user id or {@code group_<id>}. */
    public static String chatId(Object menu) {
        return ComposerMenuBridge.chatId(menu);
    }
}
