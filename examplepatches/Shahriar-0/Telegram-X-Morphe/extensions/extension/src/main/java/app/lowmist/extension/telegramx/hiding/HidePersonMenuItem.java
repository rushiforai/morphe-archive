package app.lowmist.extension.telegramx.hiding;

import android.app.Activity;

import androidx.annotation.Nullable;

import app.lowmist.extension.telegramx.menu.MenuItem;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class HidePersonMenuItem implements MenuItem {

    @Override
    public String getIdName() {
        return "lowmist_hide_person";
    }

    @Nullable
    @Override
    public String getTitle(long chatId) {
        if (!ChatIds.isPrivate(chatId) || UserStore.isOwnAccount(chatId)) return null;

        return ResourceUtils.getString(
                HiddenPeople.list.contains(chatId) ? "lowmist_stop_hiding" : "lowmist_hide_person");
    }

    @Override
    public void onPressed(Activity activity, Object screen, long chatId) {
        boolean isHidden = !HiddenPeople.list.contains(chatId);
        HiddenPeople.setHidden(chatId, isHidden);
        Utils.showToastLong(ResourceUtils.getString(
                isHidden ? "lowmist_person_hidden" : "lowmist_person_not_hidden"));
    }
}
