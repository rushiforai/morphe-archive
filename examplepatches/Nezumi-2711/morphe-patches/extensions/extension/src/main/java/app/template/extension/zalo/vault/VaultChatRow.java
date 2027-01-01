package app.template.extension.zalo.vault;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONException;
import org.json.JSONObject;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.ChatInfoRows;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The "Back up media with Chat File Keeper" switch in a conversation's ChatInfo list (users and groups;
 * not OA, My Documents or disbanded groups). It shows whether the conversation is backed up; tapping
 * stores the opposite as a per-conversation override, or removes the override when the new value is the
 * default. Shown whenever the patch is applied, also while backups are off.
 */
public final class VaultChatRow {
    private VaultChatRow() { }

    private static final String TAG = "VaultChatRow";
    /** ChatInfo row id; native ids stay below 100, chat heads use 0x4e7a and Mute @All 0x4e7b. */
    static final int ROW_ID = 0x4e7c;
    /** Zalo's "My Documents" (Cloud của tôi) conversation. */
    private static final String MY_DOCUMENTS_UID = "204278670";

    /** ChatInfo types ({@code ChatInfoRows.Chat.type}) that never get the row. */
    private static final int TYPE_OFFICIAL_ACCOUNT = 3;
    private static final int TYPE_MY_DOCUMENTS = 4;
    private static final int TYPE_DISBANDED_GROUP = 6;

    /** Toggles run here: they may read Zalo's group cache (SQLite) and must not wait behind uploads. */
    private static final ExecutorService TOGGLES = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "zvault-chatinfo");
        thread.setDaemon(true);
        return thread;
    });

    private static volatile Method profileLookup;
    private static volatile Method profileName;

    /** Called through the shared ChatInfo rows registry when the Chat File Keeper patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.CHAT_FILE_KEEPER;
            }

            @Override
            public int[] ids() {
                return new int[] { ROW_ID };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                addRow(chat, rows);
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                toggle(chat);
                return false;
            }
        });
    }

    /** Effective state of one conversation. */
    private static final class State {
        String mode;
        boolean group;
        boolean byDefault;
        boolean backedUp;
        int groupLimit;
    }

    private static State state(Context context, String owner) {
        State state = new State();
        state.mode = VaultConfig.overrideMode(VaultConfig.overrides(context), owner);
        state.group = owner.startsWith("group_");
        state.groupLimit = VaultConfig.groupLimit(context);
        state.byDefault = VaultWorker.backedUpByDefault(context, owner, state.groupLimit);
        state.backedUp = !VaultConfig.EXCLUDE.equals(state.mode)
            && (VaultConfig.INCLUDE.equals(state.mode) || state.byDefault);
        return state;
    }

    private static boolean shownFor(Context context, ChatInfoRows.Chat chat, String owner) {
        if (chat.type == TYPE_OFFICIAL_ACCOUNT || chat.type == TYPE_MY_DOCUMENTS || chat.type == TYPE_DISBANDED_GROUP) {
            return false;
        }
        if (MY_DOCUMENTS_UID.equals(owner)) return false;
        return owner.startsWith("group_") || !OfficialAccounts.isOfficialAccount(context, owner);
    }

    /** ChatInfo list builder thread. */
    private static void addRow(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
        Context context = VaultServices.context();
        String owner = VaultConfig.normalizeOwner(chat.uid);
        if (context == null || owner == null || !shownFor(context, chat, owner)) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_FILE_KEEPER, context);
        State state = state(context, owner);
        String subtitle;
        if (!VaultConfig.enabled(context)) {
            subtitle = vi ? "Đang tắt toàn bộ sao lưu" : "Backups are turned off";
        } else if (state.group && !state.byDefault && state.mode == null) {
            subtitle = vi ? "Nhóm trên " + state.groupLimit + " thành viên, mặc định không sao lưu"
                : "Groups over " + state.groupLimit + " members are not backed up by default";
        } else if (VaultConfig.EXCLUDE.equals(state.mode)) {
            subtitle = vi ? "Đã tắt riêng cho hội thoại này" : "Turned off for this conversation";
        } else {
            subtitle = "";
        }
        String pkg = context.getPackageName();
        int icon = context.getResources().getIdentifier("zds_ic_cloud_upload_line_24", "drawable", pkg);
        int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
        rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint,
            vi ? "Sao lưu file bằng Chat File Keeper" : "Back up media with Chat File Keeper", subtitle, state.backedUp));
    }

    /** Main thread: flips the effective state off the main thread, then rebuilds the list. */
    private static void toggle(ChatInfoRows.Chat chat) {
        String owner = VaultConfig.normalizeOwner(chat.uid);
        if (owner == null) return;
        TOGGLES.execute(() -> {
            try {
                Context context = VaultServices.context();
                if (context == null) return;
                State state = state(context, owner);
                boolean next = !state.backedUp;
                String mode = next == state.byDefault ? null : next ? VaultConfig.INCLUDE : VaultConfig.EXCLUDE;
                VaultConfig.setOverride(context, owner, mode, chat.name());
                NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "conversation " + (state.group ? "(group) " : "")
                    + "override set to " + (mode == null ? "default" : mode));
                VaultWorker.purgeIfIneligible(owner);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "unable to change the conversation setting", failure);
            }
            chat.refresh();
        });
    }

    /**
     * Current display name of a conversation owner, or null: the group name from Zalo's group cache, or
     * the user's alias-aware name from the profile cache. Background thread (may hit SQLite).
     */
    static String lookupName(String owner) {
        if (owner == null) return null;
        try {
            String name = owner.startsWith("group_") ? ZVaultBridge.groupName(owner) : contactName(owner);
            if (name == null || name.trim().isEmpty()) name = owner.startsWith("group_") ? leftGroupName(owner) : null;
            return name == null || name.trim().isEmpty() ? null : name.trim();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "conversation name unavailable", failure);
            return null;
        }
    }

    /**
     * Zalo forgets a group you left or deleted, but keeps its last name ({@code gj7.i}). Null when it does not, and
     * for one that was hidden: those are not named.
     */
    private static String leftGroupName(String owner) {
        Context context = VaultServices.context();
        String uid = ZVaultBridge.currentUid();
        if (context == null || uid == null || uid.isEmpty()) return null;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(context.getDatabasePath("zalo").getPath(), null,
                SQLiteDatabase.OPEN_READONLY);
             Cursor cursor = db.rawQuery("SELECT thread_info FROM tbl_deleted_group_info WHERE current_user_uid = ? AND thread_id = ?",
                 new String[] { uid, owner })) {
            if (!cursor.moveToFirst()) return null;
            JSONObject info = new JSONObject(cursor.getString(0));
            return info.optInt("hidden") == 1 ? null : info.optString("name");
        } catch (SQLiteException | JSONException failure) {
            // Zalo creates the table with the first group that goes.
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "names of left groups unavailable", failure);
            return null;
        }
    }

    /**
     * {@code aak.l(uid)} (profile cache, the lookup OfficialAccounts also uses; not {@code aak.n}, which caches
     * blank profiles) then {@code ContactProfile.C0(true)} (alias when set, else the display name).
     */
    private static String contactName(String uid) {
        try {
            Method lookup = profileLookup;
            if (lookup == null) {
                lookup = Class.forName("aak").getMethod("l", String.class);
                profileLookup = lookup;
            }
            Object profile = lookup.invoke(null, uid);
            if (profile == null) return null;
            Method name = profileName;
            if (name == null || !name.getDeclaringClass().isInstance(profile)) {
                name = profile.getClass().getMethod("C0", boolean.class);
                profileName = name;
            }
            Object value = name.invoke(profile, true);
            return value instanceof String && !uid.equals(value) ? (String) value : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "contact name unavailable (aak.l / C0)", failure);
            return null;
        }
    }
}
