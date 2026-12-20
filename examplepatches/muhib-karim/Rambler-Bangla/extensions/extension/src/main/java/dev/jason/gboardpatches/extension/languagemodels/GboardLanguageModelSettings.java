package dev.jason.gboardpatches.extension.languagemodels;

import android.content.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelCatalog.Family;

public final class GboardLanguageModelSettings {
    public static final String ENABLED = "pref_language_models_enabled",
            OBSERVATION_ENABLED = "pref_language_models_observation_enabled",
            OBSERVATION_SESSION = "pref_language_models_observation_session";
    public static final boolean DEFAULT_ENABLED = true;

    private GboardLanguageModelSettings() {}

    public static final class Observation {
        private final boolean enabled;
        private final String session;
        public Observation(boolean enabled, String session) { this.enabled = enabled; this.session = session; }
        public boolean enabled() { return enabled; }
        public String session() { return session; }
        public static Observation disabled() { return new Observation(false, ""); }
        @Override public boolean equals(Object v) {
            return v instanceof Observation o && enabled == o.enabled && Objects.equals(session, o.session);
        }
        @Override public int hashCode() { return Objects.hash(enabled, session); }
    }

    public static Observation observation(SharedPreferences p) {
        if (p == null) return Observation.disabled();
        try {
            Object v = p.getAll().get(OBSERVATION_ENABLED);
            String s = p.getString(OBSERVATION_SESSION, "");
            return (Boolean.TRUE.equals(v) || "true".equals(v)) && !s.isEmpty() ? new Observation(true, s) : Observation.disabled();
        } catch (Throwable ignored) { return Observation.disabled(); }
    }

    public static boolean writeObservation(Context ctx, boolean enabled) {
        try {
            SharedPreferences p = GboardPatchesSettings.preferencesOrNull(ctx);
            if (p == null) return false;
            return observation(p).enabled() == enabled || p.edit().putBoolean(OBSERVATION_ENABLED, enabled)
                    .putString(OBSERVATION_SESSION, UUID.randomUUID().toString()).commit();
        } catch (Throwable ignored) { return false; }
    }

    public static Snapshot read(SharedPreferences p) {
        if (p == null) return null;
        try { return fromValues(p.getAll()); } catch (RuntimeException ignored) { return null; }
    }

    public static Snapshot fromValues(Map<String, ?> values) {
        Object en = values.get(ENABLED);
        if (en instanceof String t) {
            if ("true".equalsIgnoreCase(t)) en = Boolean.TRUE;
            else if ("false".equalsIgnoreCase(t)) en = Boolean.FALSE;
            else return null;
        }
        if (en != null && !(en instanceof Boolean)) return null;
        boolean enabled = en == null ? DEFAULT_ENABLED : Boolean.TRUE.equals(en);
        Map<Family, String> choices = new EnumMap<>(Family.class);
        for (Family f : Family.values()) {
            Object ch = values.get(f.preferenceKey());
            if (ch == null) ch = GboardLanguageModelCatalog.defaultChoice(f);
            if (!(ch instanceof String t) || !GboardLanguageModelCatalog.choices(f).contains(t)) return null;
            choices.put(f, t);
        }
        return new Snapshot(enabled, choices);
    }

    public static boolean write(Context ctx, Family f, String ch, Boolean en) {
        if (ctx == null || (f != null && !GboardLanguageModelCatalog.choices(f).contains(ch))) return false;
        SharedPreferences p = GboardPatchesSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        SharedPreferences.Editor ed = p.edit();
        if (f != null) ed.putString(f.preferenceKey(), ch);
        if (en != null) ed.putBoolean(ENABLED, en);
        return ed.commit();
    }

    public static final class Snapshot {
        public final boolean enabled;
        private final Map<Family, String> choices;

        public Snapshot(boolean enabled, Map<Family, String> choices) {
            this.enabled = enabled;
            this.choices = Collections.unmodifiableMap(new EnumMap<>(choices));
        }

        public String choice(Family f) { return choices.get(f); }
        public String effectiveChoice(Family f) { return enabled ? choice(f) : GboardLanguageModelCatalog.APK; }
        public String signature() {
            StringBuilder out = new StringBuilder(Boolean.toString(enabled));
            for (Family f : Family.values()) out.append('|').append(f.id).append('=').append(choice(f));
            return out.append("|policy=flagship-default-v4").toString();
        }
    }
}
