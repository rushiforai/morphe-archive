/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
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
import app.hushtelegram.extension.telegram.settings.JsonViewer;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * View JSON (#144): a message's long-press menu, and the menu on a person's, bot's, group's or
 * channel's profile, show the Telegram object behind it as indented JSON ({@link TlJson}): a
 * message's TL message, a person's or bot's user and full user, a group's or channel's chat and
 * full chat, as this phone holds them. The dialog filters its lines, copies the text and shares it
 * as a .json file through Telegram's own file provider. Nothing is asked of Telegram's servers.
 * Access hashes, file references and secret chat file keys show as hidden until the dialog's box
 * says otherwise, so a pasted or shared dump can't open anything by accident ({@link TlJson}).
 * Off by default, under Add Repeat to the message menu; the profile item rides Show user and chat
 * IDs' profile menu hook.
 */
public final class ViewJson {
    private ViewJson() {}

    /** The shared files' folder in the app's cache, cleared of files older than a day. */
    static final String FOLDER = "hushtelegram_json";
    private static final long KEEP_MS = 24L * 60 * 60 * 1000;

    /** Whether the switch is on, HushTelegram isn't paused and the patch wrote the stubs. */
    static boolean on() {
        try {
            return MessageMenu.on(Settings.VIEW_JSON) && PatchFamily.Capability.VIEW_JSON.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON switch", failure);
            return false;
        }
    }

    /** Whether the message menu offers View JSON for this message. */
    static boolean offered(Object message) {
        try {
            return on() && owner(message) != null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON item", failure);
            return false;
        }
    }

    /** The message's own TL message as JSON, read when the item is chosen. */
    static void showMessage(Context context, Object message) {
        Object owner = owner(message);
        if (owner == null) {
            MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
            return;
        }
        String name = "message-" + Math.abs(MessageMenu.dialog(message)) + "-" + MessageMenu.id(message) + ".json";
        open(context, keys -> TlJson.of(owner, keys), name);
    }

    /** Called by {@link LocalIds#addToProfile} after its rows: View JSON, on any profile. */
    static void addToProfile(View menu, long userId, long chatId) {
        if (menu == null || !LocalIds.valid(userId, chatId)) return;
        try {
            if (!on()) return;
            View row = LocalIds.nativeAddRow(menu, L10n.t(menu.getContext(), "View JSON"));
            if (row == null) return;
            int account = Accounts.selected();
            row.setOnClickListener(clicked -> {
                try {
                    LocalIds.nativeDismiss(menu);
                    if (!on()) return;
                    String name = userId > 0 ? "user-" + userId + ".json" : "chat-" + chatId + ".json";
                    open(clicked.getContext(), keys -> profileJson(account, userId, chatId, keys), name);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON profile", failure);
                }
            });
            // A switch change, Pause or safe mode hides an already built menu before its next draw.
            row.getViewTreeObserver().addOnPreDrawListener(() -> {
                int visibility = on() ? View.VISIBLE : View.GONE;
                if (row.getVisibility() != visibility) row.setVisibility(visibility);
                return true;
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON profile row", failure);
        }
    }

    /**
     * A profile's objects as one JSON object: a person's or bot's {@code "user"} and {@code "full"},
     * or a group's or channel's {@code "chat"} and {@code "full"}. Full details Telegram hasn't
     * loaded yet come out as null.
     */
    static String profileJson(int account, long userId, long chatId) {
        return profileJson(account, userId, chatId, false);
    }

    /** {@link #profileJson(int, long, long)} with its key fields written out when [keys] is true. */
    static String profileJson(int account, long userId, long chatId, boolean keys) {
        Map<String, Object> parts = new LinkedHashMap<>();
        if (userId > 0) {
            parts.put("user", user(account, userId));
            parts.put("full", userFull(account, userId));
        } else {
            parts.put("chat", chat(account, chatId));
            parts.put("full", chatFull(account, chatId));
        }
        return TlJson.named(parts, keys);
    }

    /** What makes the JSON, read off the main thread, with or without its key fields. */
    interface Source {
        String json(boolean keys) throws Exception;
    }

    /**
     * Builds the JSON off the main thread, key fields hidden and shown, then shows it over the
     * screen the item was chosen on.
     */
    static void open(Context context, Source source, String fileName) {
        if (!Utils.runOnBackgroundThread(() -> {
            String json;
            String withKeys;
            try {
                json = source.json(false);
                withKeys = source.json(true);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON build", failure);
                MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
                return;
            }
            Utils.runOnMainThread(() -> show(context, json, withKeys, fileName));
        })) {
            MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
        }
    }

    static void show(Context context, String json, String withKeys, String fileName) {
        try {
            Activity activity = activityOf(context);
            if (activity == null || activity.isFinishing()) {
                MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
                return;
            }
            JsonViewer.show(activity, L10n.t(activity, "View JSON"), json, withKeys, TlJson::filter,
                    text -> copy(activity, text), text -> share(activity, text, fileName));
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON shown");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON dialog", failure);
            MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
        }
    }

    static void copy(Context context, String json) {
        try {
            Utils.setClipboard(context, L10n.t(context, "View JSON"), json);
            ToastText.show(context, L10n.t(context, "JSON copied"), Toast.LENGTH_SHORT);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON copy", failure);
            MessageMenu.feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
        }
    }

    /** Writes the JSON to a file in the app's cache and offers it to the phone's share sheet. */
    static void share(Context context, String json, String fileName) {
        try {
            File file = write(context, json, fileName);
            Uri uri = MessageMenu.uri(context, file);
            if (uri == null) {
                MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
                return;
            }
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("application/json")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .putExtra(Intent.EXTRA_TITLE, fileName)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(android.content.ClipData.newRawUri(fileName, uri));
            Intent chooser = Intent.createChooser(send, L10n.t(context, "Share"));
            if (!(context instanceof Activity)) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON shared");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "view JSON share", failure);
            MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
        }
    }

    /** The JSON as a UTF-8 file named [fileName] in the app's cache, older ones cleared first. */
    static File write(Context context, String json, String fileName) throws IOException {
        File shared = context.getExternalCacheDir();
        File folder = new File(shared != null ? shared : context.getCacheDir(), FOLDER);
        if (!folder.mkdirs() && !folder.isDirectory()) throw new IOException("no cache folder");
        File target = new File(folder, fileName.replace('/', '_'));
        try (OutputStream out = new FileOutputStream(target)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        }
        // The new file's own time, from the clock the old files' times came from.
        long written = target.lastModified();
        long cutoff = (written > 0 ? written : System.currentTimeMillis()) - KEEP_MS;
        File[] old = folder.listFiles();
        if (old != null) for (File each : old) if (each.lastModified() < cutoff && !each.delete()) each.deleteOnExit();
        return target;
    }

    @Nullable
    private static Activity activityOf(@Nullable Context context) {
        for (Context each = context; each != null; each = each instanceof ContextWrapper ? ((ContextWrapper) each).getBaseContext() : null) {
            if (each instanceof Activity) return (Activity) each;
            if (!(each instanceof ContextWrapper)) break;
        }
        return SettingsEntry.inFront();
    }

    // Stubs. The patch writes their bodies.

    /** The message's TL message (MessageObject.messageOwner). Replaced when patching. */
    public static Object owner(Object message) { return null; }

    /** Telegram's stored user for the id on the account. Replaced when patching. */
    public static Object user(int account, long id) { return null; }

    /** Telegram's loaded full user for the id on the account, or null. Replaced when patching. */
    public static Object userFull(int account, long id) { return null; }

    /** Telegram's stored chat for the id on the account. Replaced when patching. */
    public static Object chat(int account, long id) { return null; }

    /** Telegram's loaded full chat for the id on the account, or null. Replaced when patching. */
    public static Object chatFull(int account, long id) { return null; }
}
