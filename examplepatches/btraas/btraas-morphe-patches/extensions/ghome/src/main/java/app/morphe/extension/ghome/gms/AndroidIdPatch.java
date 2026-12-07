package app.morphe.extension.ghome.gms;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.Settings;

import app.morphe.extension.shared.Logger;

/**
 * Google's notification SDK registers the device with its android ID, read from Google Play
 * services' settings provider. GmsCore's provider has no "android_id" key, so the registration is
 * sent without one and Google rejects it (HTTP 400): camera notifications never arrive.
 */
@SuppressWarnings("unused")
public final class AndroidIdPatch {
    private static final Uri GSERVICES = Uri.parse("content://app.revanced.android.gsf.gservices");
    private static volatile long cached = -1;

    /** Injection point. The android ID for notification registration, or -1. */
    public static long androidId(Context context) {
        long id = cached;
        if (id != -1 || context == null) return id;
        id = fromGservices(context);
        if (id == -1) id = fromSettings(context);
        cached = id;
        long logged = id;
        Logger.printInfo(() -> "Notification android ID " + (logged == -1 ? "not found" : "set"));
        return id;
    }

    private static long fromGservices(Context context) {
        try (Cursor cursor = context.getContentResolver().query(GSERVICES, null, null,
                new String[]{"android_id"}, null)) {
            if (cursor != null && cursor.moveToFirst()) return Long.parseLong(cursor.getString(1));
        } catch (Exception ignored) {
        }
        return -1;
    }

    /** The app's own android ID (64-bit hex, set per app signing key). */
    private static long fromSettings(Context context) {
        try {
            String hex = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (hex == null || hex.isEmpty()) return -1;
            long id = Long.parseUnsignedLong(hex, 16);
            return id == 0 ? -1 : id;
        } catch (Exception ex) {
            return -1;
        }
    }
}
