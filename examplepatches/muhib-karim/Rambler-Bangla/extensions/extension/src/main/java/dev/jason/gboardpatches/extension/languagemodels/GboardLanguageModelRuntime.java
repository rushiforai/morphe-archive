package dev.jason.gboardpatches.extension.languagemodels;

import android.content.Context;
import android.os.Process;
import android.util.Printer;
import java.io.*;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelCatalog.Family;
import dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelSettings.Snapshot;
import dev.jason.gboardpatches.extension.settings.*;

/** Typed resource policy, one process snapshot, and optional native-boundary observations. */
public final class GboardLanguageModelRuntime {
    private static volatile Snapshot snapshot;
    private static final Map<String, Object> effective = new LinkedHashMap<>();
    private static final Map<String, JSONObject> loaded = new LinkedHashMap<>();
    private static final AtomicBoolean PENDING = new AtomicBoolean();
    private static volatile ScheduledExecutorService worker;

    private GboardLanguageModelRuntime() {}
    private static Object r(Object o, String k) throws Exception { return GboardLanguageModelBindings.read(o, k); }
    private static long num(Object o, String k) throws Exception { return ((Number) r(o, k)).longValue(); }

    static Context application() throws Exception {
        Method m = GboardReflect.findMethod(GboardReflect.classOrNull("android.app.ActivityThread", null), "currentApplication");
        return m == null ? null : (Context) m.invoke(null);
    }

    static Snapshot settings() {
        Snapshot st = snapshot;
        if (st != null) return st;
        synchronized (GboardLanguageModelRuntime.class) {
            if (snapshot != null) return snapshot;
            try {
                Context ctx = application();
                if (!GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_LANGUAGE_MODELS)) return null;
                if ((st = GboardPatchesSettings.readRuntimeSetting(ctx, GboardLanguageModelSettings::read, null)) != null) snapshot = st;
            } catch (Exception ignored) { return null; }
        }
        return st;
    }

    static boolean isObservationEnabled() {
        try { return GboardLanguageModelObservationControl.state().enabled(); } catch (Throwable ignored) { return false; }
    }

    static synchronized void resetObservation() {
        try {
            loaded.clear(); effective.clear(); PENDING.set(false);
            if (worker != null) { worker.shutdownNow(); worker = null; }
        } catch (Throwable ignored) {}
    }

    public static Object applyOverriddenFlagValue(Object receiver, Object stock) {
        try {
            String name = (String) r(receiver, "flag_name_field");
            Family fam = GboardLanguageModelCatalog.forFlag(name);
            if (fam == null) return stock;
            Snapshot st = settings();
            Object baked = st != null && GboardLanguageModelCatalog.APK.equals(st.effectiveChoice(fam))
                    ? GboardLanguageModelBindings.call(receiver, "language_models_baked_getter") : null;
            Object res = GboardLanguageModelPolicy.apply(name, stock, baked, st);
            try { observe(name, res); } catch (Throwable ignored) {}
            return res;
        } catch (Throwable ignored) { return stock; }
    }

    public static Object restrictNwpCachedPack(Object manager, Object pack) {
        if (pack == null) return null;
        try {
            if (!manager.getClass().getName().equals(GboardLanguageModelBindings.owner("language_models_nwp_manager_factory"))) return pack;
            Snapshot st = settings();
            if (st == null || GboardLanguageModelCatalog.PIXEL.equals(st.effectiveChoice(Family.NWP))) return pack;
            long exp = Long.parseLong(GboardLanguageModelCatalog.version(Family.NWP, st.effectiveChoice(Family.NWP)));
            Object meta = GboardLanguageModelBindings.call(pack, "language_models_pack_metadata");
            Object parent = GboardLanguageModelBindings.call(meta, "language_models_pack_parent");
            if (((Number) GboardLanguageModelBindings.call(parent, "language_models_parent_version")).longValue() == exp) return pack;
            try { ((Closeable) pack).close(); } catch (Throwable ignored) {}
            return null;
        } catch (Throwable ignored) { return pack; }
    }

    public static void afterHmmEnroll(Object provider, String scheme, boolean succeeded) {
        if (!succeeded || "en_data_scheme".equals(scheme)) return;
        try {
            if (!isObservationEnabled()) return;
            File pack = (File) r(provider, "language_models_hmm_pack");
            long ver = num(r(provider, "language_models_hmm_provider"), "language_models_hmm_version");
            String p = pack.getAbsolutePath();
            String loc = p.contains("zh_TW") ? "zh-TW" : p.contains("zh_CN") ? "zh-CN" : p.contains("zh_HK") ? "zh-HK" : p.contains("ko_") ? "ko" : "unknown";
            record("hmm", loc, "enrolled", ver, pack.getName() + "/" + scheme, 0, null);
        } catch (Throwable ignored) {}
    }

    public static void afterLanguageModelLoad(Object d, Object w, boolean ok) { onModelEvent(d, w, ok, true); }
    public static void afterLanguageModelUnload(Object d, Object w, boolean ok) { onModelEvent(d, w, ok, false); }

    private static void onModelEvent(Object decoder, Object wrapper, boolean ok, boolean load) {
        if (!ok) return;
        try {
            if (!isObservationEnabled()) return;
            Object m = r(wrapper, "language_models_descriptor");
            int type = (int) num(m, "language_models_model_type");
            if (type != 1 && type != 29) return;
            String fam = type == 1 ? "delight" : "key_correction";
            String lang = (String) r(m, "language_models_model_language"), ctry = (String) r(m, "language_models_model_country");
            String loc = lang + (ctry.isEmpty() ? "" : "-" + ctry);
            File f = new File((String) r(m, "language_models_model_file"));
            if (!load) { remove(fam, loc, f.getName(), System.identityHashCode(decoder)); return; }
            String hash = type == 29 ? GboardKeyCorrectionIdentity.hash(f) : null;
            long ver = type == 29 ? GboardKeyCorrectionIdentity.versionForHash(hash) : num(m, "language_models_model_version");
            record(fam, loc, "loaded", ver, f.getName(), System.identityHashCode(decoder), hash);
        } catch (Throwable ignored) {}
    }

    public static void afterEngineAdded(Object decoder, Object engine) {
        try {
            if (!isObservationEnabled() || num(engine, "language_models_engine_type") != 7) return;
            for (Object m : (List<?>) r(engine, "language_models_engine_models")) {
                File f = new File((String) r(m, "language_models_engine_model_file"));
                if (!f.getName().endsWith(".tflite")) continue;
                String stage = "submitted";
                try {
                    NwpReadiness probe = new NwpReadiness();
                    GboardLanguageModelBindings.method(decoder, "language_models_decoder_dump", Printer.class, boolean.class)
                            .invoke(decoder, (Printer) probe::accept, false);
                    if (probe.isReady()) stage = "ready";
                } catch (Throwable ignored) {}
                record("nwp", "en-US", stage, num(m, "language_models_engine_model_version"), f.getName(), System.identityHashCode(decoder), null);
                break;
            }
        } catch (Throwable ignored) {}
    }

    public static void afterEngineRemoved(Object decoder, Object engine) {
        try {
            if (isObservationEnabled() && num(engine, "language_models_engine_type") == 7) remove("nwp", "en-US", null, System.identityHashCode(decoder));
        } catch (Throwable ignored) {}
    }

    public static synchronized void beforeDecoderReset(Object decoder) {
        try {
            if (!isObservationEnabled()) return;
            int id = System.identityHashCode(decoder);
            if (loaded.entrySet().removeIf(e -> e.getValue().optInt("decoder") == id)) schedule();
        } catch (Throwable ignored) {}
    }

    private static synchronized void observe(String name, Object value) {
        if (!isObservationEnabled()) return;
        Object safe = value instanceof byte[] b ? "MDD descriptor (" + b.length + " bytes)" : value;
        if (!Objects.equals(effective.get(name), safe)) { effective.put(name, safe); schedule(); }
    }

    private static synchronized void record(String fam, String loc, String st, long ver, String pack, int dec, String hash) throws Exception {
        if (!isObservationEnabled()) return;
        String key = fam + "/" + loc;
        JSONObject row = new JSONObject().put("family", fam).put("locale", loc).put("stage", st)
                .put("version", ver).put("pack", pack).put("decoder", dec);
        if (hash != null && !hash.isEmpty()) row.put("content_sha256", hash);
        if (!row.toString().equals(String.valueOf(loaded.get(key)))) { loaded.put(key, row); schedule(); }
    }

    private static synchronized void remove(String fam, String loc, String pack, int dec) {
        if (!isObservationEnabled()) return;
        String key = fam + "/" + loc;
        JSONObject prev = loaded.get(key);
        if (prev != null && prev.optInt("decoder") == dec && (pack == null || pack.equals(prev.optString("pack")))) {
            loaded.remove(key);
            schedule();
        }
    }

    private static void schedule() {
        if (!isObservationEnabled() || !PENDING.compareAndSet(false, true)) return;
        try { publisher().schedule(GboardLanguageModelRuntime::publish, 250, TimeUnit.MILLISECONDS); }
        catch (Throwable ignored) { PENDING.set(false); }
    }

    private static synchronized ScheduledExecutorService publisher() {
        if (worker == null) worker = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "gboard-language-model-status"); t.setDaemon(true); return t;
        });
        return worker;
    }

    private static void publish() {
        try {
            PENDING.set(false);
            var obs = GboardLanguageModelObservationControl.state();
            if (!obs.enabled()) return;
            Context app = application();
            if (app == null) { schedule(); return; }
            if (android.os.Build.VERSION.SDK_INT >= 28 && !app.getPackageName().equals(android.app.Application.getProcessName())) return;
            JSONObject status;
            synchronized (GboardLanguageModelRuntime.class) {
                Snapshot st = settings();
                status = new JSONObject().put("pid", Process.myPid()).put("package", app.getPackageName())
                        .put("observed_at", System.currentTimeMillis())
                        .put("signature", st == null ? "unavailable" : st.signature())
                        .put("observation_session", obs.session())
                        .put("effective", new JSONObject(effective)).put("models", new JSONObject(loaded));
            }
            GboardLanguageModelStatusStore.write(app, status);
        } catch (Throwable ignored) {}
    }

    static final class NwpReadiness {
        private boolean inNwp, ready;
        void accept(String text) {
            if (text == null) return;
            for (String line : text.split("\\r?\\n")) {
                String v = line.trim();
                if (v.startsWith("[")) inNwp = v.startsWith("[TfLiteNwpEngine]");
                if (inNwp && v.matches("Ready\\?\\s*1(?:\\D.*)?")) ready = true;
            }
        }
        boolean isReady() { return ready; }
    }
}
