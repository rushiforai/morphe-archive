package app.lowmist.extension.telegramx.menu;

import android.app.Activity;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Adds the items of the patches to the menus of the app. The app has the ids and the titles of a menu in two arrays.
 */
@SuppressWarnings("unused")
public final class MenuHook {

    private static final MenuItem[] items = createItems();

    private MenuHook() {
    }

    private static MenuItem[] createItems() {
        List<MenuItem> list = new ArrayList<>();
        addItems(list);
        return list.toArray(new MenuItem[0]);
    }

    private static void addItems(List<MenuItem> list) {
        // Modified during patching.
    }

    /**
     * Injection point.
     */
    public static int[] addIds(int[] ids, @Nullable TdApi.Chat chat) {
        return addIds(ids, getId(chat));
    }

    /**
     * Injection point.
     */
    public static int[] addIds(int[] ids, @Nullable TdApi.User user) {
        return addIds(ids, getId(user));
    }

    /**
     * Injection point.
     */
    public static String[] addTitles(String[] titles, @Nullable TdApi.Chat chat) {
        return addTitles(titles, getId(chat));
    }

    /**
     * Injection point.
     */
    public static String[] addTitles(String[] titles, @Nullable TdApi.User user) {
        return addTitles(titles, getId(user));
    }

    /**
     * Injection point.
     *
     * @return If it's an item that was added above.
     */
    public static boolean onPressed(int id, Object screen, @Nullable TdApi.Chat chat) {
        return onPressed(id, screen, getId(chat));
    }

    /**
     * Injection point.
     *
     * @return If it's an item that was added above.
     */
    public static boolean onPressed(int id, Object screen, @Nullable TdApi.User user) {
        return onPressed(id, screen, getId(user));
    }

    private static int[] addIds(int[] ids, long chatId) {
        for (MenuItem item : items) {
            if (getTitle(item, chatId) == null) continue;
            ids = Arrays.copyOf(ids, ids.length + 1);
            ids[ids.length - 1] = ResourceUtils.getIdIdentifier(item.getIdName());
        }
        return ids;
    }

    private static String[] addTitles(String[] titles, long chatId) {
        for (MenuItem item : items) {
            String title = getTitle(item, chatId);
            if (title == null) continue;
            titles = Arrays.copyOf(titles, titles.length + 1);
            titles[titles.length - 1] = title;
        }
        return titles;
    }

    private static boolean onPressed(int id, Object screen, long chatId) {
        try {
            for (MenuItem item : items) {
                if (id != ResourceUtils.getIdIdentifier(item.getIdName())) continue;

                Activity activity = Utils.getActivity();
                if (activity != null && chatId != 0) item.onPressed(activity, screen, chatId);
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onPressed failure", ex);
        }
        return false;
    }

    /**
     * The same result for the ids and the titles, also if it fails.
     */
    @Nullable
    private static String getTitle(MenuItem item, long chatId) {
        if (chatId == 0) return null;
        try {
            return item.getTitle(chatId);
        } catch (Exception ex) {
            Logger.printException(() -> "getTitle failure", ex);
            return null;
        }
    }

    private static long getId(@Nullable TdApi.Chat chat) {
        if (chat == null) return 0;
        return chat.type instanceof TdApi.ChatTypeSecret secret ? secret.userId : chat.id;
    }

    private static long getId(@Nullable TdApi.User user) {
        return user == null ? 0 : user.id;
    }
}
