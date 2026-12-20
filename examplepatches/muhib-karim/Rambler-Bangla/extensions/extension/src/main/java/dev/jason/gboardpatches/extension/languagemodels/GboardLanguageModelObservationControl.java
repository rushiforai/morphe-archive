package dev.jason.gboardpatches.extension.languagemodels;

import android.content.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelSettings.Observation;

/** Cached diagnostic control; no polling or preference reads on normal native callbacks. */
final class GboardLanguageModelObservationControl {
    private static volatile Observation state = Observation.disabled();
    private static volatile SharedPreferences watched;
    private static final Object RELOAD_LOCK = new Object();
    private static final SharedPreferences.OnSharedPreferenceChangeListener listener = (p, k) -> {
        if (k == null || GboardLanguageModelSettings.OBSERVATION_ENABLED.equals(k)
                || GboardLanguageModelSettings.OBSERVATION_SESSION.equals(k)) reload(p);
    };

    private GboardLanguageModelObservationControl() {}

    static Observation state() {
        try {
            if (watched == null) initialize(GboardLanguageModelRuntime.application());
            return state;
        } catch (Throwable ignored) { return Observation.disabled(); }
    }

    static void initialize(Context ctx) {
        SharedPreferences p = GboardPatchesSettings.preferencesOrNull(ctx);
        if (p == null) return;
        synchronized (GboardLanguageModelObservationControl.class) {
            if (watched == p) return;
            if (watched != null) watched.unregisterOnSharedPreferenceChangeListener(listener);
            p.registerOnSharedPreferenceChangeListener(listener);
            watched = p;
        }
        reload(p);
    }

    private static void reload(SharedPreferences prefs) {
        try {
            boolean changed;
            synchronized (RELOAD_LOCK) {
                Observation next = GboardLanguageModelSettings.observation(prefs);
                changed = !next.equals(state);
                state = next;
            }
            if (changed) GboardLanguageModelRuntime.resetObservation();
        } catch (Throwable ignored) {
            state = Observation.disabled();
            GboardLanguageModelRuntime.resetObservation();
        }
    }
}
