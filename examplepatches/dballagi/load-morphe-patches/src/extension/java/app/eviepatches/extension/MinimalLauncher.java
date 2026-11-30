package app.eviepatches.extension;

import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;
import java.util.List;

public final class MinimalLauncher {
    private MinimalLauncher() {}

    static boolean enabled() {
        return false;
    }

    public static void removeContacts(SQLiteDatabase database) {
        database.beginTransaction();
        try {
            database.delete("search", "item_id IN (SELECT _id FROM item WHERE type=?)", new String[] {"CONTACT"});
            database.delete("item", "type=?", new String[] {"CONTACT"});
            database.delete("recents", "item_type IN (?, ?)", new String[] {"CONTACT", "ACTION_CONTACT"});
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    public static void clearNotificationChannels(Context context) {
        NotificationManager notifications = context.getSystemService(NotificationManager.class);
        if (notifications == null) throw new IllegalStateException("Android notification service is unavailable.");
        notifications.cancelAll();
        for (NotificationChannel channel : notifications.getNotificationChannels()) {
            notifications.deleteNotificationChannel(channel.getId());
        }
    }

    private static boolean allowed(Enum<?> action) {
        String name = action.name();
        return !name.startsWith("SCREEN_LOCK_");
    }

    public static Enum<?> gesture(Enum<?> action) {
        if (allowed(action)) return action;
        for (Enum<?> candidate : action.getDeclaringClass().getEnumConstants()) {
            if (candidate.name().equals("NONE")) return candidate;
        }
        throw new IllegalStateException("Missing Evie no-action gesture.");
    }

    public static void gestures(Object adapter) {
        try {
            List<?> actions = (List<?>) EvieSettings.field(adapter, "mActions").get(adapter);
            actions.removeIf(action -> !allowed(Enum.class.cast(action)));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not remove permission-backed gestures.", error);
        }
    }

    public static void wallpaperRemoved(Context context) {
        Toast.makeText(context, "Change your wallpaper through Android settings.", Toast.LENGTH_LONG).show();
    }

    static void privacy(Context context) {
        new AlertDialog.Builder(context).setTitle("Privacy")
                .setMessage("Minimal offline build\n\nOptional Android and third-party permission declarations are removed. "
                        + "Only Evie's private launcher-integration permissions and permissions to expand the notification shade "
                        + "and request Android-confirmed app uninstall are retained. "
                        + "Expanding the shade does not give Evie access to read notifications. Android may still list "
                        + "an automatic compatibility notification permission; Evie removes its notification channels and does not request it.\n\n"
                        + "Contact search, direct calling, unread badges, Gmail access, wallpaper picking, screen-lock "
                        + "features and launcher imports are removed.\n\n"
                        + "Home, local app search, folders, icon customization, themes and local ZIP backups remain available. "
                        + "Long-press an app to request uninstall through Android. Use Android settings to change wallpaper.")
                .setPositiveButton("Close", null).show();
    }
}
