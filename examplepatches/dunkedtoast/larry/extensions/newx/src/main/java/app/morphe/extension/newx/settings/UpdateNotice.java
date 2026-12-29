package app.morphe.extension.newx.settings;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.crimera.theme.PikoTheme;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/** A line at the top of the settings when a newer version of Larry is out. */
final class UpdateNotice {
    private static final String SETTING = "newx.advanced.update_notice";
    private static final String SOURCE = "https://raw.githubusercontent.com/dunkedtoast/larry/main/patches-bundle.json";
    private static final String RELEASES = "https://github.com/dunkedtoast/larry/releases/latest";
    private static final String LATEST = "latest";
    private static final String CHECKED_AT = "checked_at";
    private static final long INTERVAL_MS = 24 * 60 * 60_000L;
    private static final int TIMEOUT_MS = 8_000;
    private static final int MAX_BYTES = 256 * 1024;

    private UpdateNotice() {
    }

    /** Shows what the last check found right away, and looks again when that was a day ago. */
    static void attach(Activity activity) {
        try {
            if (!SettingsRegistry.getBooleanOrDefault(SETTING, false)) return;
            SharedPreferences preferences = activity.getApplicationContext().getSharedPreferences("piko_newx_updates", Context.MODE_PRIVATE);
            if (show(activity, preferences.getString(LATEST, null))) return;
            long since = System.currentTimeMillis() - preferences.getLong(CHECKED_AT, 0);
            if (since >= 0 && since < INTERVAL_MS) return;
            Thread thread = new Thread(() -> check(activity, preferences), "larry-update-check");
            thread.setDaemon(true);
            thread.start();
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to show the update notice", exception);
        }
    }

    private static void check(Activity activity, SharedPreferences preferences) {
        try {
            String latest = new JSONObject(download()).getString("version");
            preferences.edit().putString(LATEST, latest).putLong(CHECKED_AT, System.currentTimeMillis()).apply();
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) show(activity, latest);
            });
        } catch (IOException | JSONException | RuntimeException exception) {
            // No connection is normal, and the next visit tries again.
            NewXLogger.printInfo(() -> "Could not check for updates: " + exception);
        }
    }

    private static String download() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(SOURCE).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("User-Agent", "larry");
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + connection.getResponseCode());
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int read; (read = input.read(buffer)) != -1; ) {
                    output.write(buffer, 0, read);
                    if (output.size() > MAX_BYTES) throw new IOException("The answer is too large");
                }
                return output.toString(StandardCharsets.UTF_8.name());
            }
        } finally {
            connection.disconnect();
        }
    }

    private static boolean show(Activity activity, String latest) {
        String installed = Utils.getPatchesReleaseVersion();
        if (!isNewer(latest, installed)) return false;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content.getChildCount() == 0 || !(content.getChildAt(0) instanceof LinearLayout root)) return false;

        TextView notice = new TextView(activity);
        notice.setText(StringRef.str("piko_newx_update_notice_text", latest, installed));
        notice.setTextColor(PikoTheme.primaryAccent(activity));
        notice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        notice.setTypeface(PikoTheme.typeface(activity, notice.getTypeface()));
        int side = PikoTheme.dpToPx(activity, 16f), edge = PikoTheme.dpToPx(activity, 14f);
        notice.setPadding(side, edge, side, edge);
        notice.setBackgroundColor(PikoTheme.surfaceContainerHigh(activity));
        notice.setOnClickListener(ignored -> openReleases(activity));
        // Below the toolbar, which is the first row.
        root.addView(notice, 1, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return true;
    }

    private static void openReleases(Activity activity) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES)));
        } catch (ActivityNotFoundException exception) {
            NewXLogger.printException(() -> "No app can open the release page", exception);
        }
    }

    /** Compares versions such as 1.10.0 and 1.9.2 by their numbers. Anything unreadable is not newer. */
    static boolean isNewer(String latest, String installed) {
        int[] newer = parse(latest), current = parse(installed);
        if (newer == null || current == null) return false;
        for (int i = 0; i < 3; i++) {
            if (newer[i] != current[i]) return newer[i] > current[i];
        }
        return false;
    }

    private static int[] parse(String version) {
        if (version == null || !version.matches("v?\\d{1,6}\\.\\d{1,6}\\.\\d{1,6}")) return null;
        String[] parts = version.replace("v", "").split("\\.");
        return new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])};
    }
}
