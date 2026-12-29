/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.Toast;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ToastText;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Local IDs from the inspected ProfileActivity. Never reads a peer object or access hash. */
public final class LocalIds {
    private LocalIds() {}

    public static void addToProfile(View menu, long userId, long chatId) {
        HookStatus.invoked(FamilyNames.SHOW_LOCAL_IDS);
        if (menu == null || !valid(userId, chatId)) return;
        if (enabled()) {
            try {
                View row = nativeAddRow(menu, label(menu.getContext(), userId, chatId));
                if (row != null) bindRow(menu, row, userId, chatId);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "local inspection row", failure);
            }
        }
        // The registration month has its own switch and goes right under the ID row, for a person only.
        RegistrationDate.addToProfile(menu, userId, chatId);
        // The data center row has its own switch and goes under those.
        ProfileDc.addToProfile(menu, userId, chatId);
        // So does the track row, which only a user's profile gets.
        SpecialContacts.addToProfile(menu, userId, chatId);
        // Copy name has its own switch and goes under the ID rows, on any profile.
        ProfileNames.addToProfile(menu, userId, chatId);
        // Rename on this phone goes next, on anyone's profile but your own.
        LocalNames.addToProfile(menu, userId, chatId);
        // Ignore in groups follows, on a person's profile only (#127).
        IgnoredUsers.addToProfile(menu, userId, chatId);
        // So does Hide profile picture.
        HiddenPhotos.addToProfile(menu, userId, chatId);
        // A group's or channel's Administrators, with its own switch.
        AdminList.addToProfile(menu, userId, chatId);
        // View JSON goes last; its switch sits with the message menu's.
        ViewJson.addToProfile(menu, userId, chatId);
    }

    static boolean valid(long userId, long chatId) {
        return (userId > 0 && chatId == 0) || (chatId > 0 && userId == 0);
    }

    static String label(Context context, long userId, long chatId) {
        return L10n.f(context, userId > 0 ? "User ID %1$s" : "Chat ID %1$s",
                Long.toString(userId > 0 ? userId : chatId));
    }

    static void bindRow(View menu, View row, long userId, long chatId) {
        if (!valid(userId, chatId)) { row.setVisibility(View.GONE); return; }
        row.setContentDescription(L10n.f(row.getContext(), userId > 0 ? "Copy user ID %1$s" : "Copy chat ID %1$s",
                Long.toString(userId > 0 ? userId : chatId)));
        row.setOnClickListener(clicked -> {
            if (!enabled()) return;
            try {
                ClipboardManager clipboard = (ClipboardManager) clicked.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard == null) {
                    ToastText.show(clicked.getContext(), L10n.t(clicked.getContext(),
                            "Couldn't copy that. Try again."), Toast.LENGTH_SHORT);
                    return;
                }
                clipboard.setPrimaryClip(ClipData.newPlainText(L10n.t(clicked.getContext(), "ID"),
                        Long.toString(userId > 0 ? userId : chatId)));
                nativeDismiss(menu);
                ToastText.show(clicked.getContext(), L10n.t(clicked.getContext(), "ID copied"), Toast.LENGTH_SHORT);
                HookStatus.counted(FamilyNames.SHOW_LOCAL_IDS, "local ID copied");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "local ID copy", failure);
                ToastText.show(clicked.getContext(), L10n.t(clicked.getContext(),
                        "Couldn't copy that. Try again."), Toast.LENGTH_SHORT);
            }
        });
        // A switch change, Pause or safe mode hides an already built menu before its next draw.
        row.getViewTreeObserver().addOnPreDrawListener(() -> {
            row.setVisibility(enabled() ? View.VISIBLE : View.GONE);
            return true;
        });
        row.setVisibility(enabled() ? View.VISIBLE : View.GONE);
    }

    private static boolean enabled() {
        try {
            return Utils.settingsReady() && Settings.SHOW_LOCAL_IDS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "inspection switch", failure);
            return false;
        }
    }

    /** Replaced with the verified native submenu factory when patching. */
    public static View nativeAddRow(Object menu, String text) { return null; }
    /** Replaced with the verified native popup dismissal when patching. */
    public static void nativeDismiss(Object menu) {}
}
