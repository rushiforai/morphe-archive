package app.template.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

public final class RecordingRetention {
    private static final String DAYS = "recording_retention_days";
    private static final String CONFIRMED = "recording_retention_confirmed";
    private static final String LAST_RUN = "recording_retention_last_run";
    private static final long DAY = 86400000L;
    private static final java.util.concurrent.ExecutorService WORK =
        java.util.concurrent.Executors.newSingleThreadExecutor();
    private static final Uri AUDIO = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
    private static final String FILTER =
        "relative_path = ? AND owner_package_name = ? AND is_pending = 0 AND date_added > 0 AND date_added <= ? AND _display_name LIKE ?";

    private RecordingRetention() {}

    public static String label(Context context) {
        int days = ZenPrefs.of(context).getInt(DAYS, 60);
        return days == 0 ? "Không tự xóa" : days + " ngày";
    }

    public static void choose(android.view.View anchor, Runnable onChanged) {
        Context context = anchor.getContext();
        if (Build.VERSION.SDK_INT < 29) return;
        int[] options = {30, 60, 90, 0};
        String[] labels = {"30 ngày", "60 ngày", "90 ngày", "Không tự xóa"};

        var menu = new app.template.extension.zalo.navigation.AnchoredPopover(anchor);
        for (int position = 0; position < options.length; position++) {
            final int index = position;
            menu.addAction(labels[index], android.R.drawable.ic_menu_recent_history, app.template.extension.zalo.ui.ZaloUi.isDarkMode(context), () -> {
                int days = options[index];
                ZenPrefs.of(context).edit().putInt(DAYS, days).putLong(LAST_RUN, 0)
                    .putBoolean(CONFIRMED, false).apply();

                onChanged.run();
                check(ZaloEnv.activityOf(context));
            });
        }
        menu.show(210);
    }

    public static void check(Activity activity) {
        if (Build.VERSION.SDK_INT < 29 || activity == null) return;
        WORK.execute(() -> {
            SharedPreferences prefs = ZenPrefs.of(activity);
            int days = prefs.getInt(DAYS, 60);
            long now = System.currentTimeMillis();
            if (days <= 0 || now - prefs.getLong(LAST_RUN, 0) < DAY) return;
            String[] args = {RecordingSaver.RELATIVE_PATH + "/", activity.getPackageName(),
                Long.toString((now - days * DAY) / 1000), "ZC-%"};
            java.util.ArrayList<Uri> expired = new java.util.ArrayList<>();
            try (Cursor cursor = activity.getContentResolver().query(AUDIO,
                    new String[] {"_id", "_display_name"}, FILTER, args, null)) {
                while (cursor != null && cursor.moveToNext()) {
                    String name = cursor.getString(1);
                    if (name != null && name.matches("ZC-[0-9a-f-]{36}-.+\\.(m4a|wav)")) {
                        expired.add(ContentUris.withAppendedId(AUDIO, cursor.getLong(0)));
                    }
                }
            } catch (RuntimeException unavailable) { /* Private recordings are still available. */ }
            // [Antigravity 2026-12-06] Include .mp4 video call recordings in retention cleanup
            java.io.File[] privateExpired = RecordingSaver.privateDirectory(activity).listFiles(
                file -> isPrivateRecordingFile(file.getName())
                    && file.lastModified() > 0 && file.lastModified() <= now - days * DAY);
            int privateCount = privateExpired == null ? 0 : privateExpired.length;
            prefs.edit().putLong(LAST_RUN, now).apply();
            if (expired.isEmpty() && privateCount == 0) return;
            Runnable cleanup = () -> {
                if (prefs.getInt(DAYS, 60) != days) return;
                if (privateExpired != null) for (java.io.File file : privateExpired) file.delete();
                for (Uri uri : expired) {
                    try { activity.getContentResolver().delete(uri, FILTER, args); }
                    catch (RuntimeException unavailable) { /* Retry at the next daily check. */ }
                }
            };
            if (prefs.getBoolean(CONFIRMED, false)) cleanup.run();
            else activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed() || prefs.getInt(DAYS, 60) != days) return;
                new AlertDialog.Builder(activity).setTitle("Tự xóa bản ghi")
                    .setMessage("Có " + (expired.size() + privateCount) + " bản ghi quá " + days + " ngày. Bật tự xóa và dọn các bản này?")
                    .setNegativeButton("Để sau", null)
                    .setPositiveButton("Bật và xóa", (dialog, button) -> {
                        if (prefs.getInt(DAYS, 60) != days) return;
                        prefs.edit().putBoolean(CONFIRMED, true).apply();
                        WORK.execute(cleanup);
                    }).show();
            });
        });
    }

    // [Antigravity 2026-12-06] Shared filename predicate for retention cleanup (.m4a, .ogg, .wav, .mp4)
    static boolean isPrivateRecordingFile(String name) {
        if (name == null) return false;
        return name.endsWith(".m4a") || name.endsWith(".ogg") || name.endsWith(".wav") || name.endsWith(".mp4");
    }
}
