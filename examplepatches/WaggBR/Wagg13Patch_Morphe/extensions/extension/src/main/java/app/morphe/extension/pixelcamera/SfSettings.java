// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfSettings.java
package app.morphe.extension.pixelcamera;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

/**
 * Impostazioni "SF patches" modificabili mentre l'app è installata, senza ripatchare.
 * I valori predefiniti sono quelli scelti in Morphe; le modifiche si salvano nelle preferenze
 * "euthopiar_sf" dell'app (si possono cambiare dalla schermata SF patches, con un intent, oppure con root
 * modificando shared_prefs/euthopiar_sf.xml e chiudendo forzatamente l'app).
 */
public final class SfSettings {
    private SfSettings() {}

    static final String PREFS = "euthopiar_sf";

    // Chiavi.
    static final String AI_ENABLED = "ai_enabled";
    static final String AI_STRENGTH = "ai_strength";
    static final String AI_ACCELERATOR = "ai_accelerator";   // 0 NPU, 1 GPU, 2 CPU
    static final String ZOOM_AI = "zoom_ai";
    static final String ZOOM_AI_THRESHOLD = "zoom_ai_threshold_x10"; // 30 = 3,0x
    static final String WB_FORCE = "wb_force";
    static final String WB_NEUTRAL = "wb_neutral";
    static final String VIEWER = "viewer";
    static final String TELE_CROP = "tele_crop";
    static final String ZOOM_RATIO = "zoom_ratio";
    /** Zoom minimo per l'app = 1,0: avvio e pulsanti a 1x vero (l'ultragrandangolo 0,67 non è raggiungibile col ritaglio). */
    static final String ZOOM_START_1X = "zoom_start_1x";
    /** Tele a piena risoluzione: stream RAW della camera fisica 4 sviluppato dall'ISP (vedi SfTele). */
    static final String TELE_FULL = "tele_full";
    static final String PHYSICAL_COLORS = "physical_colors";
    /** Ordine dei filtri colore forzato per la tele: -1 automatico, 0 RGGB, 1 GRBG, 2 GBRG, 3 BGGR. */
    static final String TELE_CFA = "tele_cfa";
    static final String CFA_CAM2 = "cfa_cam2";
    static final String CFA_CAM3 = "cfa_cam3";
    static final String WB_SWAP_RB = "wb_swap_rb";
    /** Chiavi extra per il driver (vedi SfExtraKeys). */
    static final String EXTRA_KEYS = "extra_keys";
    /** Sessione come l'app OnePlus: modalità del driver 0x8001 e com.oplus.camera.mode = photo_mode. */
    static final String SNAPDRAGON_MODE = "snapdragon_mode";
    /** Calibrazione colore OnePlus per HDR+ (illuminanti corretti e forward matrix calcolate). */
    static final String OP_CALIBRATION = "op_calibration";
    /** Sviluppo del RAW fuso di HDR+ sul chip d'immagine Snapdragon (ISP), come root. */
    static final String ISP_ENABLED = "isp_enabled";
    /** Tiene il DNG del RAW fuso dopo lo sviluppo ISP (altrimenti viene cancellato). */
    static final String ISP_KEEP_DNG = "isp_keep_dng";
    /** Sviluppo sull'ISP solo con luce sufficiente: ISO massimo dell'anteprima (0 = sempre). */
    static final String ISP_MAX_ISO = "isp_max_iso";
    /** Sviluppo veloce: RAW del sensore principale preso allo scatto e sviluppato subito, senza il RAW fuso di HDR+. */
    static final String ISP_FAST = "isp_fast";
    /** Foto subito: l'immagine dello sviluppo veloce va in galleria appena pronta, senza aspettare HDR+. */
    static final String ISP_SAVE_NOW = "isp_save_now";
    /** Modalità di sessione del driver forzata (0 = quella dell'app; 32769 = 0x8001 come OnePlus). */
    static final String SESSION_OP_MODE = "session_op_mode";

    private static SharedPreferences prefs;

    @SuppressLint("PrivateApi")
    static synchronized SharedPreferences prefs() {
        if (prefs != null) return prefs;
        try {
            Context app = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (app != null) prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
        return prefs;
    }

    static boolean bool(String key, boolean def) {
        SharedPreferences p = prefs();
        try {
            return p == null ? def : p.getBoolean(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    static int integer(String key, int def) {
        SharedPreferences p = prefs();
        int v;
        try {
            v = p == null ? def : p.getInt(key, def);
        } catch (Throwable t) {
            v = def;
        }
        // Anche un valore scritto a mano in euthopiar_sf.xml resta nell'intervallo valido.
        int[] r = range(key);
        return r == null ? v : Math.max(r[0], Math.min(r[1], v));
    }

    /** Chiavi booleane note. */
    static boolean isString(String key) {
        return EXTRA_KEYS.equals(key);
    }

    static String string(String key, String def) {
        SharedPreferences p = prefs();
        try {
            String v = p == null ? def : p.getString(key, def);
            return v == null ? def : v;
        } catch (Throwable t) {
            return def;
        }
    }

    /** Chiave dell'ordine dei filtri colore forzato per una camera fisica, o null. */
    static String cfaKey(String cameraId) {
        if ("2".equals(cameraId)) return CFA_CAM2;
        if ("3".equals(cameraId)) return CFA_CAM3;
        if ("4".equals(cameraId)) return TELE_CFA;
        return null;
    }

    static boolean isBool(String key) {
        return AI_ENABLED.equals(key) || ZOOM_AI.equals(key) || WB_FORCE.equals(key)
                || VIEWER.equals(key) || TELE_CROP.equals(key) || ZOOM_RATIO.equals(key) || ZOOM_START_1X.equals(key) || TELE_FULL.equals(key) || PHYSICAL_COLORS.equals(key)
                || WB_SWAP_RB.equals(key) || SNAPDRAGON_MODE.equals(key)
                || OP_CALIBRATION.equals(key) || ISP_ENABLED.equals(key) || ISP_KEEP_DNG.equals(key)
                || ISP_FAST.equals(key) || ISP_SAVE_NOW.equals(key);
    }

    /** Valore predefinito delle chiavi booleane (tutte accese tranne lo zoom sperimentale). */
    static boolean defaultBool(String key) {
        return !ZOOM_RATIO.equals(key) && !WB_SWAP_RB.equals(key) && !SNAPDRAGON_MODE.equals(key)
                && !ISP_ENABLED.equals(key) && !ISP_KEEP_DNG.equals(key) && !TELE_FULL.equals(key)
                && !ISP_SAVE_NOW.equals(key);
    }

    /** Intervallo {min, max} delle chiavi intere note, null se la chiave non è intera. */
    static int[] range(String key) {
        if (AI_STRENGTH.equals(key) || WB_NEUTRAL.equals(key)) return new int[] {0, 100};
        if (AI_ACCELERATOR.equals(key)) return new int[] {0, 2};
        if (ZOOM_AI_THRESHOLD.equals(key)) return new int[] {15, 100};
        if (TELE_CFA.equals(key) || CFA_CAM2.equals(key) || CFA_CAM3.equals(key)) return new int[] {-1, 3};
        if (SESSION_OP_MODE.equals(key)) return new int[] {0, 65535};
        if (ISP_MAX_ISO.equals(key)) return new int[] {0, 20000};
        return null;
    }

    static int defaultInt(String key) {
        if (AI_STRENGTH.equals(key)) return AiEnhance.defaultStrength();
        if (WB_NEUTRAL.equals(key)) return WhiteBalance.defaultStrength();
        if (AI_ACCELERATOR.equals(key)) return AiRunner.defaultPreferred();
        if (ZOOM_AI_THRESHOLD.equals(key)) return 30;
        if (ISP_MAX_ISO.equals(key)) return SfIsp.DEFAULT_MAX_ISO;
        if (TELE_CFA.equals(key) || CFA_CAM2.equals(key) || CFA_CAM3.equals(key)) return -1;
        return 0;
    }

    static final String[] ALL_KEYS = {
            AI_ENABLED, AI_STRENGTH, AI_ACCELERATOR, ZOOM_AI, ZOOM_AI_THRESHOLD, WB_FORCE, WB_NEUTRAL, TELE_CROP, VIEWER,
            ZOOM_RATIO, ZOOM_START_1X, TELE_FULL, PHYSICAL_COLORS, TELE_CFA, CFA_CAM2, CFA_CAM3, WB_SWAP_RB, EXTRA_KEYS,
            SNAPDRAGON_MODE, SESSION_OP_MODE, OP_CALIBRATION, ISP_ENABLED, ISP_KEEP_DNG, ISP_MAX_ISO, ISP_FAST, ISP_SAVE_NOW,
    };

    /** Valore corrente di una chiave, con l'indicazione "(predefinito)" se non è stato cambiato. */
    static String describe(String key) {
        SharedPreferences p = prefs();
        boolean custom = p != null && p.contains(key);
        Object v = isString(key) ? (Object) ("\"" + string(key, "") + "\"")
                : isBool(key) ? (Object) bool(key, defaultBool(key)) : (Object) integer(key, defaultInt(key));
        return key + " = " + v + (custom ? "" : " (predefinito)");
    }

    static void put(String key, Object value) {
        SharedPreferences p = prefs();
        if (p == null) return;
        SharedPreferences.Editor e = p.edit();
        if (value instanceof Boolean) e.putBoolean(key, (Boolean) value);
        else if (value instanceof Integer) e.putInt(key, (Integer) value);
        else if (value instanceof String) e.putString(key, (String) value);
        e.apply();
    }

    static void resetAll() {
        SharedPreferences p = prefs();
        if (p != null) p.edit().clear().apply();
    }
}
