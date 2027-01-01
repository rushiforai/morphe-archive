package xyz.russianmusicarchive.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/** Раз в день узнаёт, вышла ли новая версия, и один раз о ней говорит. Поставить её может только сам человек через Morphe. */
final class Update {
    /** Отсюда же версию берёт build.sh. */
    static final String VERSION = "0.2.4";
    private static final String LATEST = "https://raw.githubusercontent.com/ReduxHubDev/morphe-russian-music-archive/main/patches-bundle.json";
    static final String GUIDE = "https://github.com/ReduxHubDev/morphe-russian-music-archive";
    private static final long DAY_MS = 24 * 60 * 60 * 1000L;

    private Update() {}

    static boolean newer(String latest, String mine) {
        if (!latest.matches("\\d{1,4}(\\.\\d{1,4}){2}")) return false;
        String[] a = latest.split("\\."), b = mine.split("\\.");
        for (int i = 0; i < 3; i++) {
            int d = Integer.parseInt(a[i]) - Integer.parseInt(b[i]);
            if (d != 0) return d > 0;
        }
        return false;
    }

    /** Новая версия или null. */
    static String available(Context c) {
        String latest = Settings.store(c).getString("latest", "");
        return newer(latest, VERSION) ? latest : null;
    }

    static void check(Activity a) {
        long now = System.currentTimeMillis();
        if (Math.abs(now - Settings.store(a).getLong("checked", 0)) < DAY_MS) {
            tell(a);
            return;
        }
        Settings.store(a).edit().putLong("checked", now).apply();
        new Thread(() -> {
            try {
                String latest = new JSONObject(new String(Song.get(LATEST, 0, 0, null), StandardCharsets.UTF_8)).getString("version");
                Settings.store(a).edit().putString("latest", latest).apply();
                Settings.MAIN.post(() -> tell(a));
            } catch (Exception e) {
                Log.i(Archive.TAG, "версию не узнали: " + e);
            }
        }, "rma-update").start();
    }

    private static void tell(Activity a) {
        String latest = available(a);
        if (latest == null || latest.equals(Settings.store(a).getString("told", "")) || a.isFinishing() || a.isDestroyed() || !a.hasWindowFocus()) return;
        try {
            new AlertDialog.Builder(a, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle("Вышло обновление архива")
                    .setMessage("Версия " + latest + ", у вас " + VERSION + ". Обновить можно в Morphe, входить в Spotify заново не нужно.")
                    .setPositiveButton("Как обновить", (d, w) -> guide(a))
                    .setNegativeButton("Позже", null)
                    .show();
            Settings.store(a).edit().putString("told", latest).apply();
        } catch (RuntimeException e) {
            Log.w(Archive.TAG, "окно обновления", e);
        }
    }

    static void guide(Context c) {
        try {
            c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GUIDE + "#как-обновить")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Log.w(Archive.TAG, "нет браузера", e);
        }
    }
}
