package dev.jason.gboardpatches.extension.languagemodels;

import android.content.*;
import org.json.JSONObject;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Device-local observations, kept outside portable user settings. */
final class GboardLanguageModelStatusStore {
    private static final String FILE = "gboard_language_model_status";
    private GboardLanguageModelStatusStore() {}

    static SharedPreferences preferences(Context ctx) {
        if (!GboardPatchesSettings.isUserUnlocked(ctx)) return null;
        try { return ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE); } catch (Throwable ignored) { return null; }
    }

    static JSONObject read(Context ctx) {
        try {
            SharedPreferences p = preferences(ctx);
            return p == null ? new JSONObject() : new JSONObject(p.getString("status", "{}"));
        } catch (Throwable ignored) { return new JSONObject(); }
    }

    static void write(Context ctx, JSONObject status) {
        try {
            SharedPreferences p = preferences(ctx);
            if (p == null) return;
            var obs = GboardLanguageModelSettings.observation(GboardPatchesSettings.preferencesOrNull(ctx));
            if (obs.enabled() && obs.session().equals(status.optString("observation_session"))) {
                p.edit().putString("status", status.toString()).apply();
            }
        } catch (Throwable ignored) {}
    }
}
