/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.Nullable;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ToastText;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Copy a profile's name (#145). With its switch on, a long press on the name at the top of a
 * person's, bot's, group's or channel's profile copies that name, and the profile's menu gets Copy
 * name, which does the same. The name is the one Telegram already holds for that profile, so
 * nothing is asked of the server.
 *
 * <p>Telegram leaves the name untouchable, so a drag that starts on it moves the page under it. The
 * name takes a press only while the switch is on, decided again as each touch starts; off, or
 * paused, it stays the way Telegram has it.
 */
public final class ProfileNames {
    private ProfileNames() {}

    private static final String FAMILY = FamilyNames.SHOW_LOCAL_IDS;

    static Telegram telegram = new Reflected();

    /** Called by {@link LocalIds#addToProfile}: Copy name, on any profile while the switch is on. */
    static void addToProfile(View menu, long userId, long chatId) {
        if (menu == null || !LocalIds.valid(userId, chatId) || !on()) return;
        try {
            View row = LocalIds.nativeAddRow(menu, L10n.t(menu.getContext(), "Copy name"));
            if (row == null) return;
            row.setOnClickListener(clicked -> {
                if (!on()) return;
                if (copy(clicked.getContext(), userId, chatId)) LocalIds.nativeDismiss(menu);
            });
            // A switch change, Pause or safe mode hides an already built menu before its next draw.
            row.getViewTreeObserver().addOnPreDrawListener(() -> {
                int visibility = on() ? View.VISIBLE : View.GONE;
                if (row.getVisibility() != visibility) row.setVisibility(visibility);
                return true;
            });
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "copy name row", failure);
        }
    }

    /**
     * Called as the profile's view is made, with the name at its top and the IDs of the user or chat
     * the profile shows.
     *
     * @param name the profile's name
     */
    public static void bindName(View name, long userId, long chatId) {
        HookStatus.invoked(FAMILY);
        if (name == null || !LocalIds.valid(userId, chatId)) return;
        try {
            boolean stock = name.isLongClickable();
            name.setOnLongClickListener(pressed -> on() && copy(pressed.getContext(), userId, chatId));
            name.setLongClickable(stock);
            name.setOnTouchListener((touched, event) -> {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) touched.setLongClickable(stock || on());
                return false;
            });
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "copy name long press", failure);
        }
    }

    /** Copies the profile's name and says so. False, with a toast saying it didn't, when there's no name to copy. */
    static boolean copy(Context context, long userId, long chatId) {
        try {
            String name = telegram.name(Accounts.selected(), userId, chatId);
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (name == null || name.trim().isEmpty() || clipboard == null) {
                ToastText.show(context, L10n.t(context, "Couldn't copy that. Try again."), Toast.LENGTH_SHORT);
                return false;
            }
            clipboard.setPrimaryClip(ClipData.newPlainText(name, name));
            ToastText.show(context, L10n.t(context, "Name copied"), Toast.LENGTH_SHORT);
            HookStatus.counted(FAMILY, "profile name copied");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "copy name", failure);
            ToastText.show(context, L10n.t(context, "Couldn't copy that. Try again."), Toast.LENGTH_SHORT);
            return false;
        }
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.COPY_PROFILE_NAME.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "copy name switch", failure);
            return false;
        }
    }

    interface Telegram {
        /** The name a profile shows for [userId] or [chatId] on [account], or null when Telegram doesn't hold one. */
        @Nullable
        String name(int account, long userId, long chatId);
    }

    private static final class Reflected implements Telegram {
        @Override public String name(int account, long userId, long chatId) {
            if (account < 0) return null;
            try {
                Object controller = HostNames.method(Class.forName("org.telegram.messenger.MessagesController"), "getInstance", int.class)
                        .invoke(null, account);
                if (controller == null) return null;
                if (userId > 0) {
                    Object user = HostNames.method(controller.getClass(), "getUser", Long.class).invoke(controller, Long.valueOf(userId));
                    if (user == null) return null;
                    ClassLoader loader = user.getClass().getClassLoader();
                    Object name = HostNames.method(Class.forName("org.telegram.messenger.UserObject", true, loader), "getUserName",
                            Class.forName("org.telegram.tgnet.TLRPC$User", true, loader)).invoke(null, user);
                    return name instanceof String ? (String) name : null;
                }
                Object chat = HostNames.method(controller.getClass(), "getChat", Long.class).invoke(controller, Long.valueOf(chatId));
                Object title = chat == null ? null : HostNames.field(chat.getClass(), "title").get(chat);
                return title instanceof String ? (String) title : null;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                HookStatus.threw(FAMILY, "profile name lookup", failure);
                return null;
            }
        }
    }
}
