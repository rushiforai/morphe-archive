package app.markgyoni.extension.beeper;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.Configuration;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.format.DateUtils;
import android.util.Log;
import android.util.LruCache;
import android.widget.Toast;

import java.util.concurrent.TimeUnit;

import app.markgyoni.extension.beeper.settings.Settings;

/**
 * Keeps the text of messages that the app is about to erase or overwrite, in a small database of its own.
 * The database of the app is not changed. The "Keep deleted messages" and "Edit history" patches call this.
 */
@SuppressWarnings("unused")
public final class SavedMessages {
    private static final String TAG = "MorpheSavedMessages";

    /** These must be the same as in SavedMessagesPatches.kt. */
    private static final String KEEP_DELETED_KEY = "keep_deleted_messages";
    private static final String KEEP_DISAPPEARING_KEY = "keep_disappearing_messages";
    private static final String EDIT_HISTORY_KEY = "edit_history";

    private static final String DATABASE_NAME = "morphe_saved_messages.db";
    private static final long MAX_AGE_MILLIS = TimeUnit.DAYS.toMillis(90);

    private static final int KIND_EDITED = 0;
    private static final int KIND_REMOVED = 1;

    /** Text of removed messages by message id. An empty text means that nothing is saved. */
    private static final LruCache<String, String> removedTexts = new LruCache<>(500);

    private static SQLiteOpenHelper helper;

    /** Main thread only: the message of the deleted text or "Edited" label that the app draws now. */
    private static Object deletedMessage;
    private static Object editedMessage;

    private SavedMessages() {
    }

    // region Called by the patched app code.

    /**
     * Called when the app makes the copy of a message that has no content any more.
     *
     * @param redactionId id of the deletion, or null if the message expired or the user removed it only here.
     */
    public static void onMessageCleared(Object message, String redactionId) {
        try {
            String id = getId(message);
            boolean disappearing = hasExpiry(message);
            if (redactionId == null && !(disappearing && isExpired(message, System.currentTimeMillis()))) {
                // "Delete for me", so also forget what was saved.
                forget(id);
                return;
            }
            String text = getText(message);
            if (text == null || text.isEmpty()) {
                return;
            }
            boolean keep = disappearing ? Settings.isEnabled(KEEP_DISAPPEARING_KEY)
                    : !isSentByMe(message) && Settings.isEnabled(KEEP_DELETED_KEY);
            if (keep) {
                save(id, KIND_REMOVED, text);
                removedTexts.remove(id);
            } else {
                forget(id);
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not handle a removed message", throwable);
        }
    }

    /** Called before the app replaces the text of a message with an edited one. */
    public static void onMessageEdited(Object message) {
        try {
            if (message == null || !Settings.isEnabled(EDIT_HISTORY_KEY)) {
                return;
            }
            String text = getText(message);
            if (text != null && !text.isEmpty()) {
                save(getId(message), KIND_EDITED, text);
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not save an edited message", throwable);
        }
    }

    /** Called when the app chooses the label of a deleted message, for example "Message Deleted". */
    public static void setDeletedMessage(Object message) {
        deletedMessage = message;
    }

    /** Called with the label, right after {@link #setDeletedMessage}. */
    public static String getDeletedText(String label) {
        Object message = deletedMessage;
        deletedMessage = null;
        try {
            if (message == null || !Settings.isEnabled(
                    hasExpiry(message) ? KEEP_DISAPPEARING_KEY : KEEP_DELETED_KEY)) {
                return label;
            }
            String text = removedText(getId(message));
            return text.isEmpty() ? label : label + "\n" + text;
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not read a removed message", throwable);
            return label;
        }
    }

    /** Called when the app starts to draw the time and "Edited" label of a message. */
    public static void setEditedLabel(Object label) {
        editedMessage = getLabelMessage(label);
    }

    /** Called with the Compose modifier of the "Edited" label. Makes the label open the edit history. */
    public static Object getEditedModifier(Object modifier) {
        Object message = editedMessage;
        if (message == null || !Settings.isEnabled(EDIT_HISTORY_KEY)) {
            return modifier;
        }
        return addClick(modifier, new EditedLabelClick(message));
    }

    // endregion

    static void showEditHistory(Object message) {
        Activity activity = Settings.getActivity();
        if (activity == null) {
            return;
        }
        try {
            String current = getText(message);
            StringBuilder history = new StringBuilder();
            try (Cursor cursor = database().query("versions", new String[]{"text", "saved_at"},
                    "message_id = ? AND kind = ?", new String[]{getId(message), String.valueOf(KIND_EDITED)},
                    null, null, "rowid")) {
                while (cursor.moveToNext()) {
                    String text = cursor.getString(0);
                    if (text.equals(current)) {
                        continue;
                    }
                    history.append("Before ")
                            .append(DateUtils.formatDateTime(activity, cursor.getLong(1),
                                    DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME
                                            | DateUtils.FORMAT_ABBREV_ALL))
                            .append(":\n").append(text).append("\n\n");
                }
            }
            if (history.length() == 0) {
                Toast.makeText(activity, "No earlier version was saved", Toast.LENGTH_SHORT).show();
                return;
            }
            history.append("Now:\n").append(current == null ? "" : current);
            dialog(activity).setTitle("Edit history").setMessage(history)
                    .setPositiveButton(android.R.string.ok, null).show();
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not show the edit history", throwable);
        }
    }

    /** Asks the user, and then deletes everything that was saved. */
    public static void confirmClear() {
        Activity activity = Settings.getActivity();
        if (activity == null) {
            return;
        }
        dialog(activity).setTitle("Clear saved messages?")
                .setMessage("This deletes all saved texts of deleted, disappearing and edited messages.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    try {
                        database().delete("versions", null, null);
                        removedTexts.evictAll();
                        Toast.makeText(activity, "Saved messages cleared", Toast.LENGTH_SHORT).show();
                    } catch (Throwable throwable) {
                        Log.e(TAG, "Could not clear the saved messages", throwable);
                        Toast.makeText(activity, "Could not clear the saved messages", Toast.LENGTH_LONG).show();
                    }
                }).show();
    }

    private static AlertDialog.Builder dialog(Activity activity) {
        boolean dark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return new AlertDialog.Builder(activity, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
    }

    private static String removedText(String id) {
        String text = removedTexts.get(id);
        if (text == null) {
            text = "";
            try (Cursor cursor = database().query("versions", new String[]{"text"},
                    "message_id = ? AND kind = ?", new String[]{id, String.valueOf(KIND_REMOVED)},
                    null, null, "rowid DESC", "1")) {
                if (cursor.moveToFirst()) {
                    text = cursor.getString(0);
                }
            }
            removedTexts.put(id, text);
        }
        return text;
    }

    private static void save(String id, int kind, String text) {
        ContentValues values = new ContentValues();
        values.put("message_id", id);
        values.put("kind", kind);
        values.put("text", text);
        values.put("saved_at", System.currentTimeMillis());
        database().insertWithOnConflict("versions", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private static void forget(String id) {
        Context context = Settings.getContext();
        // Do not create the database for users who never turned these settings on.
        if (context != null && context.getDatabasePath(DATABASE_NAME).exists()) {
            database().delete("versions", "message_id = ?", new String[]{id});
            removedTexts.remove(id);
        }
    }

    private static synchronized SQLiteDatabase database() {
        if (helper == null) {
            SQLiteOpenHelper newHelper = new SQLiteOpenHelper(Settings.getContext(), DATABASE_NAME, null, 1) {
                @Override
                public void onCreate(SQLiteDatabase database) {
                    database.execSQL("CREATE TABLE versions (message_id TEXT NOT NULL, kind INTEGER NOT NULL, "
                            + "text TEXT NOT NULL, saved_at INTEGER NOT NULL, UNIQUE (message_id, kind, text))");
                }

                @Override
                public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
                }
            };
            newHelper.getWritableDatabase().delete("versions", "saved_at < ?",
                    new String[]{String.valueOf(System.currentTimeMillis() - MAX_AGE_MILLIS)});
            helper = newHelper;
        }
        return helper.getWritableDatabase();
    }

    // region Placeholders. The patches replace them with code that reads the obfuscated message class.

    private static String getId(Object message) {
        return "";
    }

    private static String getText(Object message) {
        return null;
    }

    private static boolean isSentByMe(Object message) {
        return false;
    }

    private static boolean hasExpiry(Object message) {
        return false;
    }

    private static boolean isExpired(Object message, long now) {
        return false;
    }

    private static Object getLabelMessage(Object label) {
        return null;
    }

    private static Object addClick(Object modifier, Object onClick) {
        return modifier;
    }

    // endregion
}
