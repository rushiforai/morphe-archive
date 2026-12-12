package app.geminipatch.extension;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.widget.Toast;
import java.util.Locale;

/** Runs in the launcher, including when Google predates this check. */
public final class PatchPair {
    private static final String KEY = "app.geminipatch.MPP_VERSION";
    private static final String GOOGLE = "com.google.android.googlequicksearchbox.morphe";
    private static final long DAY = 86400000L;

    private PatchPair() {}

    static boolean valid(String value) {
        return value != null && value.matches("[0-9]{1,9}([.][0-9]{1,9}){2}(-[a-z0-9-]+([.][a-z0-9-]+)*)?");
    }

    private static int comparePart(String x, String y) {
        boolean a = x.matches("[0-9]+"), b = y.matches("[0-9]+");
        if (a != b) return a ? -1 : 1;
        if (a && x.length() != y.length()) return x.length() - y.length();
        return x.compareTo(y);
    }

    // Both inputs must already be validated. A stable release follows its previews.
    static boolean older(String google, String gemini) {
        String[] a = google.split("-", 2), b = gemini.split("-", 2);
        String[] left = a[0].split("[.]"), right = b[0].split("[.]");
        for (int i = 0; i < 3; i++) {
            int order = Integer.compare(Integer.parseInt(left[i]), Integer.parseInt(right[i]));
            if (order != 0) return order < 0;
        }
        if (a.length != b.length) return a.length > b.length;
        if (a.length == 1) return false;
        left = a[1].split("[.]");
        right = b[1].split("[.]");
        for (int i = 0; i < Math.min(left.length, right.length); i++) {
            int order = comparePart(left[i], right[i]);
            if (order != 0) return order < 0;
        }
        return left.length < right.length;
    }

    private static String version(PackageManager pm, String name) throws PackageManager.NameNotFoundException {
        ApplicationInfo app = pm.getApplicationInfo(name, PackageManager.GET_META_DATA);
        return app.metaData == null ? null : app.metaData.getString(KEY);
    }

    public static void check(Activity activity) {
        try {
            Context app = activity.getApplicationContext();
            PackageManager pm = app.getPackageManager();
            String gemini = version(pm, app.getPackageName());
            if (!valid(gemini)) return;
            String google = version(pm, GOOGLE);
            boolean known = valid(google);
            if (known && !older(google, gemini)) return;

            SharedPreferences prefs = app.getSharedPreferences("gemini_mpp_pair", Context.MODE_PRIVATE);
            String pair = (known ? google : "?") + "/" + gemini;
            long now = System.currentTimeMillis();
            long elapsed = now - prefs.getLong("time", 0);
            if (pair.equals(prefs.getString("pair", null)) && elapsed >= 0 && elapsed < DAY) return;

            String message;
            switch (Locale.getDefault().getLanguage()) {
                case "ja":
                    message = known ? "Google側のMPPが古いです。v" + gemini + "で再パッチしてください"
                            : "Google側のMPPが不明です。v" + gemini + "で再パッチしてください";
                    break;
                case "ko":
                    message = (known ? "Google 패치가 오래됐습니다. " : "Google 패치 버전 미확인. ")
                            + "MPP " + gemini + "로 다시 패치하세요.";
                    break;
                default:
                    message = (known ? "Old Google patch. " : "Google patch version unknown. ")
                            + "Repatch Google with MPP " + gemini + ".";
            }
            Toast.makeText(app, message, Toast.LENGTH_LONG).show();
            prefs.edit().putString("pair", pair).putLong("time", now).apply();
        } catch (PackageManager.NameNotFoundException missing) {
            // The launcher's existing missing-app screen handles this case.
        } catch (RuntimeException ignored) {
            // A package lookup or notification must never prevent launching Gemini.
        }
    }
}
