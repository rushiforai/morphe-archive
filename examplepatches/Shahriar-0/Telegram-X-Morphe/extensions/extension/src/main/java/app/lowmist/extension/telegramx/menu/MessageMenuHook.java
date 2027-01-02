package app.lowmist.extension.telegramx.menu;

import android.app.Activity;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Adds the items of the patches to the menu of a message. The app has the ids, titles and icons in three arrays. Only
 * one menu can be open, so this remembers what it was opened for. Everything runs on the main thread.
 */
@SuppressWarnings("unused")
public final class MessageMenuHook {

    private static final MessageMenuItem[] items = createItems();

    /**
     * The items in the open menu, with their titles.
     */
    private static final Map<MessageMenuItem, String> shownItems = new LinkedHashMap<>();
    private static int clientId;
    @Nullable
    private static StoredMessage message;

    private MessageMenuHook() {
    }

    private static MessageMenuItem[] createItems() {
        List<MessageMenuItem> list = new ArrayList<>();
        addItems(list);
        return list.toArray(new MessageMenuItem[0]);
    }

    private static void addItems(List<MessageMenuItem> list) {
        // Modified during patching.
    }

    /**
     * Injection point. Called before the methods below.
     *
     * @param isSubmenu If it's the menu that "More" opens.
     */
    public static void onOpen(@Nullable TdApi.Message opened, boolean isSubmenu) {
        shownItems.clear();
        message = null;
        if (opened == null || isSubmenu) return;

        try {
            Integer openedBy = ChatStore.getClientOfOpenChat(opened.chatId);
            if (openedBy == null) return;
            clientId = openedBy;
            // Not stored if it's no real message, such as the ones in the list of recent actions.
            message = MessageStore.get(clientId, opened.chatId, opened.id);
            if (message == null) return;

            for (MessageMenuItem item : items) {
                String title = item.getTitle(clientId, message);
                if (title != null) shownItems.put(item, title);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onOpen failure", ex);
        }
    }

    /**
     * Injection point.
     */
    public static int[] addIds(int[] ids) {
        int index = ids.length;
        ids = Arrays.copyOf(ids, index + shownItems.size());
        for (MessageMenuItem item : shownItems.keySet()) {
            ids[index++] = ResourceUtils.getIdIdentifier(item.getIdName());
        }
        return ids;
    }

    /**
     * Injection point.
     */
    public static String[] addTitles(String[] titles) {
        int index = titles.length;
        titles = Arrays.copyOf(titles, index + shownItems.size());
        for (String title : shownItems.values()) {
            titles[index++] = title;
        }
        return titles;
    }

    /**
     * Injection point.
     */
    public static int[] addIcons(int[] icons) {
        int index = icons.length;
        icons = Arrays.copyOf(icons, index + shownItems.size());
        for (MessageMenuItem item : shownItems.keySet()) {
            icons[index++] = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, item.getIconName());
        }
        return icons;
    }

    /**
     * Injection point.
     *
     * @return If it's an item that was added above.
     */
    public static boolean onPressed(int id) {
        try {
            for (MessageMenuItem item : shownItems.keySet()) {
                if (id != ResourceUtils.getIdIdentifier(item.getIdName())) continue;

                Activity activity = Utils.getActivity();
                if (activity != null && message != null) item.onPressed(activity, clientId, message);
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onPressed failure", ex);
        }
        return false;
    }
}
