/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import app.zaxor.extension.zalo.chat.MessageReminders;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import java.util.concurrent.atomic.AtomicBoolean;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** A send-local decision. Never retain a recipient, view, path or account. */
public final class ChatPhotoPolicy {
    private ChatPhotoPolicy() {}
    private static final AtomicBoolean observed = new AtomicBoolean();
    private static final String OPTION = "chatphoto";
    private static final int INHERIT = 0, KEEP = 1, HD = 2;

    static int mode(int stored) { return stored == KEEP || stored == HD ? stored : INHERIT; }

    static void choose(Activity activity, String account, String id) {
        String key = Studio.key(OPTION, account, id);
        if (key == null || !Studio.accessible(activity, account, id) || !Studio.enabled(activity, OPTION)) return;
        SharedPreferences prefs = ZaxorPrefs.of(activity);
        String[] choices = {
            label(activity, "Follow global and network settings", "Theo cài đặt chung và mạng"),
            label(activity, "Keep Zalo’s selection", "Giữ lựa chọn của Zalo"),
            label(activity, "Prefer HD", "Ưu tiên HD")
        };
        new AlertDialog.Builder(activity).setTitle(Studio.title(activity, OPTION))
            .setSingleChoiceItems(choices, mode(prefs.getInt(key, INHERIT)), (dialog, selected) -> {
                dialog.dismiss();
                if (!Studio.accessible(activity, account, id) || !Studio.enabled(activity, OPTION)) return;
                SharedPreferences.Editor edit = prefs.edit();
                if (mode(selected) == INHERIT) edit.remove(key);
                else edit.putInt(key, selected);
                edit.apply();
            }).setNegativeButton(android.R.string.cancel, null).show();
    }

    public static int camera(String owner, String source) {
        return "chat_send".equals(source) ? resolve(owner, null) : INHERIT;
    }

    public static int paste(Object view, int source) {
        return source == 50 && view != null ? resolve(null, view) : INHERIT;
    }

    private static int resolve(String owner, Object view) {
        try {
            Context context = Wave901.ctx();
            if (!Studio.enabled(context, OPTION)) return INHERIT;
            String account = Wave901.account();
            String id = view == null ? owner : MessageReminders.extractConvIdFromChatView(view);
            if (!Studio.accessible(context, account, id)) return INHERIT;
            String key = Studio.key(OPTION, account, id);
            if (key == null) return INHERIT;
            int value = mode(ZaxorPrefs.of(context).getInt(key, INHERIT));
            if (value != INHERIT) {
                Transparency.hit(OPTION);
                if (observed.compareAndSet(false, true)) {
                    ZaxorLog.i(Patch.SEND_PHOTOS_IN_ORIGINAL_QUALITY, "PhotoPolicy", "chatphoto preference resolved");
                }
            }
            return value;
        } catch (RuntimeException | LinkageError ignored) { return INHERIT; }
    }
}
