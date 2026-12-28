// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfExtraKeys.java
package app.morphe.extension.pixelcamera;

import android.hardware.camera2.CaptureRequest;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Chiavi extra per il driver, per le prove: la stringa "extra_keys" delle impostazioni SF, nel formato
 * nome=tipo:valore separati da ";" (tipi: i intero, f decimale, b byte, l long, s testo). Esempio:
 *   org.codeaurora.qcamera3.sessionParameters.EnableInsensorZoom=i:0;com.oplus.quad2binning=i:1
 * Vengono aggiunte una volta a ogni richiesta (e ai parametri di sessione) che l'app prepara.
 */
public final class SfExtraKeys {
    private SfExtraKeys() {}

    private static final String TAG = "EuthopiarKeys";

    private static final class Entry {
        final CaptureRequest.Key<Object> key;
        final Object value;

        Entry(CaptureRequest.Key<Object> key, Object value) {
            this.key = key;
            this.value = value;
        }
    }

    private static final Map<CaptureRequest.Builder, Boolean> DONE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<String> FAILED = Collections.synchronizedSet(new HashSet<>());
    private static volatile String parsedFrom;
    private static volatile List<Entry> entries = Collections.emptyList();

    static void apply(CaptureRequest.Builder builder) {
        String spec = SfSettings.string(SfSettings.EXTRA_KEYS, "");
        if (SfSettings.bool(SfSettings.SNAPDRAGON_MODE, false) || SfIsp.enabled()) {
            // Come l'app OnePlus in modalità foto (chiavi di sessione viste nel suo log).
            spec = "com.oplus.camera.mode=s:photo_mode" + (spec.isEmpty() ? "" : ";" + spec);
        }
        if (spec.isEmpty() || builder == null || DONE.put(builder, Boolean.TRUE) != null) return;
        for (Entry e : parse(spec)) {
            try {
                builder.set(e.key, e.value);
            } catch (Throwable t) {
                if (FAILED.add(e.key.getName())) Log.w(TAG, "chiave non accettata dal driver: " + e.key.getName() + " (" + t + ")");
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Entry> parse(String spec) {
        if (spec.equals(parsedFrom)) return entries;
        List<Entry> out = new ArrayList<>();
        for (String part : spec.split(";")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            try {
                int eq = part.indexOf('='), colon = part.indexOf(':', eq + 1);
                String name = part.substring(0, eq).trim();
                String type = part.substring(eq + 1, colon).trim();
                String v = part.substring(colon + 1).trim();
                Class cls;
                Object value;
                switch (type) {
                    case "i": cls = Integer.class; value = Integer.parseInt(v); break;
                    case "f": cls = Float.class; value = Float.parseFloat(v); break;
                    case "b": cls = Byte.class; value = (byte) Integer.parseInt(v); break;
                    case "l": cls = Long.class; value = Long.parseLong(v); break;
                    case "s": cls = String.class; value = v; break;
                    default: throw new IllegalArgumentException("tipo sconosciuto " + type);
                }
                out.add(new Entry(new CaptureRequest.Key<Object>(name, cls), value));
                Log.i(TAG, "chiave extra: " + name + " = " + value);
            } catch (Throwable t) {
                Log.w(TAG, "voce non valida in extra_keys: \"" + part + "\" (" + t + ")");
            }
        }
        entries = out;
        parsedFrom = spec;
        FAILED.clear();
        return out;
    }
}
