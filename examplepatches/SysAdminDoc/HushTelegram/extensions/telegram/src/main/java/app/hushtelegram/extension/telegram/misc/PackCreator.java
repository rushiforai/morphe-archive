/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.Nullable;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ToastText;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Pack creator: the menu on a sticker or emoji pack's sheet gets a row that opens a chat with the
 * account that made the pack. A pack's ID carries that account's ID, so Telegram is asked nothing:
 * the person is looked for in the app's own tables, and their ID is copied when they aren't there.
 * Telegram's own packs get no row. Off by default, under Show user and chat IDs.
 *
 * <p>The way the account's ID sits in the pack's was worked out by kotecat for 64Gram
 * (https://github.com/TDesktop-x64/tdesktop/pull/218) and read from AyuGram Desktop
 * (https://github.com/AyuGram/AyuGramDesktop), both GPL-3.0. {@link #creatorId} follows it.
 */
public final class PackCreator {
    private PackCreator() {}

    /** The tag a menu keeps its row under. */
    static final int ROW = 0x48545043;

    /** Whether the switch is on, HushTelegram isn't paused and the patch wrote the hooks. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.SHOW_PACK_CREATOR.get() && PatchFamily.Capability.PACK_CREATOR.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "pack creator switch", failure);
            return false;
        }
    }

    /**
     * Called right before a pack's sheet opens its [menu]. [pack] is the one it shows, null while it
     * loads, and [holder] is the sheet, or the view on it that holds the menu.
     */
    public static void opened(Object menu, Object pack, Object holder) {
        HookStatus.invoked(FamilyNames.SHOW_LOCAL_IDS);
        if (!(menu instanceof View)) return;
        try {
            View button = (View) menu;
            Object kept = button.getTag(ROW);
            View row = kept instanceof View ? (View) kept : null;
            long creator = on() ? creatorOf(pack) : 0;
            if (creator <= 0) {
                // The sheet keeps its menu, so a row from before Pause or a switch change goes out of sight.
                if (row != null) row.setVisibility(View.GONE);
                return;
            }
            if (row == null) {
                row = addRow(menu, L10n.t(button.getContext(), "Pack creator"));
                if (row == null) return;
                button.setTag(ROW, row);
            }
            row.setVisibility(View.VISIBLE);
            row.setOnClickListener(clicked -> {
                try {
                    closeMenu(menu);
                    if (on()) look(clicked.getContext(), creator, dialogOf(holder));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "pack creator", failure);
                }
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "pack creator row", failure);
        }
    }

    /** The account that made [pack], a TL_messages_stickerSet, or 0 when it's Telegram's own or says nothing. */
    static long creatorOf(@Nullable Object pack) {
        Object set = read(pack, "set");
        if (set == null || Boolean.TRUE.equals(read(set, "official"))) return 0;
        Object id = read(set, "id");
        return id instanceof Long && (Long) id != 0 ? creatorId((Long) id) : 0;
    }

    /**
     * The account ID in a pack's: its upper half, whose top bit is told apart by the third byte from
     * the bottom, with one more bit for IDs past 32 bits when the byte above that isn't zero.
     */
    static long creatorId(long pack) {
        long creator = pack >>> 32;
        if ((pack >> 16 & 0xff) == 0x3f) creator |= 0x80000000L;
        if ((pack >> 24 & 0xff) != 0) creator += 0x100000000L;
        return creator;
    }

    /** Opens a chat with [creator] and closes the sheet, or copies their ID when this phone doesn't know them. */
    private static void look(Context context, long creator, @Nullable Dialog sheet) {
        boolean started = OpenById.findPerson(Accounts.selected(), creator, (link, failed) -> {
            try {
                // Backing out of the sheet while it looked calls it off.
                if (sheet != null && !sheet.isShowing()) return;
                if (link == null || !openChat(context, link)) {
                    copy(context, creator, link == null && !failed);
                    return;
                }
                if (sheet != null) sheet.dismiss();
                HookStatus.counted(FamilyNames.SHOW_LOCAL_IDS, "pack creator opened");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "pack creator answer", failure);
            }
        });
        if (!started) copy(context, creator, false);
    }

    private static boolean openChat(Context context, String link) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link))
                    .setClassName(context, SettingsEntry.LAUNCHER_ACTIVITY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "pack creator chat", failure);
            return false;
        }
    }

    private static void copy(Context context, long creator, boolean unknown) {
        String said;
        try {
            Utils.setClipboard(context, L10n.t(context, "ID"), Long.toString(creator));
            said = unknown ? L10n.t(context, "Unknown on this phone. ID copied") : L10n.t(context, "ID copied");
            HookStatus.counted(FamilyNames.SHOW_LOCAL_IDS, "pack creator ID copied");
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.SHOW_LOCAL_IDS, "pack creator ID copy", failure);
            said = L10n.t(context, "Couldn't copy that. Try again.");
        }
        ToastText.show(context, said, Toast.LENGTH_SHORT);
    }

    /** The sheet itself, or the one the view that holds the menu belongs to. */
    @Nullable
    static Dialog dialogOf(@Nullable Object holder) {
        if (holder == null || holder instanceof Dialog) return (Dialog) holder;
        for (Field field : holder.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !Dialog.class.isAssignableFrom(field.getType())) continue;
            try {
                field.setAccessible(true);
                return (Dialog) field.get(holder);
            } catch (ReflectiveOperationException | RuntimeException unread) {
                return null;
            }
        }
        return null;
    }

    @Nullable
    private static Object read(@Nullable Object owner, String name) {
        if (owner == null) return null;
        try {
            return owner.getClass().getField(name).get(owner);
        } catch (ReflectiveOperationException | RuntimeException absent) {
            return null;
        }
    }

    /** Replaced when patching with Telegram's own row maker for these menus. */
    public static View addRow(Object menu, String text) { return null; }
    /** Replaced when patching with Telegram's own way to close the open menu. */
    public static void closeMenu(Object menu) {}
}
