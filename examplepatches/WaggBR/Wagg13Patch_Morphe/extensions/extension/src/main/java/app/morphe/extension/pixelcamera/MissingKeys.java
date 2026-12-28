// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.MissingKeys.java
package app.morphe.extension.pixelcamera;

import android.hardware.camera2.CaptureRequest;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Le chiavi fotocamera "sperimentali" dei Pixel sugli altri telefoni non esistono e restano null.
 * Al loro posto si usa una chiave segnaposto, che non viene mai scritta nelle richieste alla fotocamera.
 */
@SuppressWarnings("unused")
public final class MissingKeys {
    private MissingKeys() {}

    public static final CaptureRequest.Key<Object> MISSING =
            new CaptureRequest.Key<>("app.euthopiar.missing_pixel_key", Object.class);

    /** Restituisce la chiave, o il segnaposto se è null. */
    @SuppressWarnings("rawtypes")
    public static CaptureRequest.Key orPlaceholder(CaptureRequest.Key key) {
        return key != null ? key : MISSING;
    }

    /** Nomi delle chiavi che il telefono ha già rifiutato ("Could not find tag for key"). */
    private static final Set<String> UNSUPPORTED = ConcurrentHashMap.newKeySet();

    /**
     * Come CaptureRequest.Builder.set, ma salta il segnaposto, le chiavi null e le chiavi solo-Pixel che
     * il telefono non conosce (es. com.google.pixel.experimental.eisTrackRegion): altrimenti l'eccezione
     * interrompe la creazione della richiesta e la modalità resta col mirino nero.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void set(CaptureRequest.Builder builder, CaptureRequest.Key key, Object value) {
        // Diagnostica OpenCL: questo metodo gira sempre quando la fotocamera è attiva, quindi parte da qui.
        OpenClProbe.probe();
        if (key == null || key == MISSING) return;
        String name = key.getName();
        if (UNSUPPORTED.contains(name)) return;
        try {
            SfZoom.set(builder, key, value);
        } catch (IllegalArgumentException e) {
            UNSUPPORTED.add(name);
        }
    }
}
