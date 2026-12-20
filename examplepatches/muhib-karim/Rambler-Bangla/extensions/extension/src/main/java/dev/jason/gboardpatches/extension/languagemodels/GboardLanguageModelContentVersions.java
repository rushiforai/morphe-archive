package dev.jason.gboardpatches.extension.languagemodels;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.*;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelCatalog.Family;

/** Reviewed manifest contents, separate from catalog versions and live observations. */
public final class GboardLanguageModelContentVersions {
    private static volatile JSONArray dictionaries;
    private static volatile JSONObject hmm;
    private GboardLanguageModelContentVersions() {}

    static String asset(Context ctx, String name) throws Exception {
        try (InputStream in = ctx.getAssets().open("language-models/" + name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) != -1; ) out.write(buf, 0, n);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    public static JSONArray dictionaries(Context ctx) throws Exception {
        JSONArray res = dictionaries;
        return res != null ? res : (dictionaries = new JSONArray(asset(ctx, "delight-versions.json")));
    }

    public static long expected(Context ctx, Family f, String ch, String locale) {
        try {
            if (f == Family.NWP) return GboardLanguageModelCatalog.PIXEL.equals(ch) ? -1
                    : Long.parseLong(GboardLanguageModelCatalog.version(f, ch));
            if (f == Family.KEY_CORRECTION) return GboardLanguageModelCatalog.S25.equals(ch) ? 2024052201L : -1;
            if (f == Family.HMM) {
                if (hmm == null) hmm = new JSONObject(asset(ctx, "hmm-versions.json"));
                JSONObject r = hmm.optJSONObject(locale);
                return r == null ? -1 : r.optLong(GboardLanguageModelCatalog.APK.equals(ch) ? "apk"
                        : GboardLanguageModelCatalog.PREVIOUS.equals(ch) ? "previous" : "pixel", -1);
            }
            if (f == Family.DELIGHT) {
                JSONArray all = dictionaries(ctx);
                String k = GboardLanguageModelCatalog.APK.equals(ch) ? "apk" : "pixel";
                for (int i = 0; i < all.length(); i++) if (locale.equals(all.getJSONObject(i).getString("locale")))
                    return all.getJSONObject(i).optLong(k, -1);
            }
        } catch (Exception ignored) {}
        return -1;
    }
}
