package app.lowmist.extension.telegramx.menu;

import android.app.Activity;

import androidx.annotation.Nullable;

/**
 * An item in the menu at the top right of a chat and of a profile.
 * <p>
 * A patch registers its item with addMenuItem() of MenuHookPatch.kt.
 */
public interface MenuItem {

    /**
     * @return The name of the view id of the item, that the patch adds with addId().
     */
    String getIdName();

    /**
     * @param chatId The chat. For a private or secret chat, and a profile, it's the id of the user.
     * @return The text of the item, or null to not show it.
     */
    @Nullable
    String getTitle(long chatId);

    /**
     * @param screen The object of the app for the open chat or profile.
     */
    void onPressed(Activity activity, Object screen, long chatId);
}
