package app.lowmist.extension.telegramx.menu;

import android.app.Activity;

import androidx.annotation.Nullable;

import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;

/**
 * An item in the menu that opens when a message is tapped.
 * <p>
 * A patch registers its item with addMessageMenuItem() of MessageMenuHookPatch.kt.
 */
public interface MessageMenuItem {

    /**
     * @return The name of the view id of the item, that the patch adds with addId().
     */
    String getIdName();

    /**
     * @return The name of a drawable of the app.
     */
    String getIconName();

    /**
     * @return The text of the item, or null to not show it.
     */
    @Nullable
    String getTitle(int clientId, StoredMessage message);

    void onPressed(Activity activity, int clientId, StoredMessage message);
}
