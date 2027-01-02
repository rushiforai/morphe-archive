package app.lowmist.extension.telegramx.names;

import android.app.Activity;

import androidx.annotation.Nullable;

import app.lowmist.extension.telegramx.menu.MenuItem;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.morphe.extension.shared.ResourceUtils;

@SuppressWarnings("unused")
public final class CustomNameMenuItem implements MenuItem {

    @Override
    public String getIdName() {
        return "lowmist_custom_name";
    }

    @Nullable
    @Override
    public String getTitle(long chatId) {
        return ChatIds.isGroupOrChannel(chatId) ? ResourceUtils.getString("lowmist_custom_name") : null;
    }

    @Override
    public void onPressed(Activity activity, Object screen, long chatId) {
        CustomNameDialog.show(activity, chatId, null);
    }
}
