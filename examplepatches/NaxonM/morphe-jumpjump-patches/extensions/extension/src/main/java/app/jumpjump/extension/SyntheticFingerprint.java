package app.jumpjump.extension;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;
import java.util.UUID;

@SuppressWarnings("unused")
public final class SyntheticFingerprint {

    private SyntheticFingerprint() {
    }

    /**
     * Returns a stable-per-install synthetic identifier.
     * kind: 0 = hex16 (androidID), 1 = hex32 (gsfID), 2 = UUID (googleID), 3 = hex64 (mediaID).
     */
    public static String get(Context context, String key, int kind) {
        SharedPreferences prefs = context.getSharedPreferences(key, Context.MODE_PRIVATE);
        String existing = prefs.getString(key, null);
        if (existing != null) {
            return existing;
        }

        String value;
        if (kind == 2) {
            value = UUID.randomUUID().toString();
        } else {
            int length = (kind == 0) ? 16 : (kind == 1 ? 32 : 64);
            SecureRandom random = new SecureRandom();
            StringBuilder sb = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                sb.append(Character.forDigit(random.nextInt(16), 16));
            }
            value = sb.toString();
        }

        prefs.edit().putString(key, value).apply();
        return value;
    }

    public static void replyGsf(Context context, Object result) {
        reply(result, get(context, "jj_synth_gsf", 1));
    }

    public static void replyAid(Context context, Object result) {
        reply(result, get(context, "jj_synth_aid", 0));
    }

    public static void replyMid(Context context, Object result) {
        reply(result, get(context, "jj_synth_mid", 3));
    }

    public static void replyGid(Context context, Object result) {
        reply(result, get(context, "jj_synth_gid", 2));
    }

    private static void reply(Object result, String value) {
        try {
            result.getClass().getMethod("success", Object.class).invoke(result, value);
        } catch (Exception ignored) {
        }
    }
}
