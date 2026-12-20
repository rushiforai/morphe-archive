package dev.jason.gboardpatches.extension.languagemodels;

import java.util.*;

/** Reviewed delivery tuples for the admitted 18.5.4 APK; never infer versions from URL dates. */
public final class GboardLanguageModelCatalog {
    public static final String APK = "apk", PIXEL = "pixel_20261027",
            PREVIOUS = "pixel_20261014", NWP_2023 = "nwp_2023", S25 = "s25_20261027";
    private static final String DELIGHT_BAKED_LIST = "2026092222", DELIGHT_PIXEL_LIST = "2026102122",
            GS = "https://www.gstatic.com/android/keyboard/";

    public enum Family {
        HMM("hmm", "2025110701", "hmm_superpacks_manifest_url", "hmm_superpacks_manifest_version"),
        DELIGHT("delight", "2026092900", "delight_metadata_uri", "delight_latest_metadata_version"),
        NWP("nwp", "20210507", "enable_nwp_tflite_engine", "nwp_superpacks_manifest_uri",
                "nwp_manifest_version", "nwp_min_supported_version"),
        KEY_CORRECTION("key_correction", "2020062001", "key_correction_tflite_model_superpacks_manifest_url",
                "key_correction_tflite_model_superpacks_manifest_version", "enable_tflite_triggering_model",
                "enable_tflite_triggering_model_on_all_keys", "enable_tflite_triggering_model_on_latin",
                "enable_tflite_triggering_model_on_function"),
        SAFT("saft", "2026061502", "saft_model_superpacks_manifest_url", "saft_model_superpacks_manifest_version"),
        MOZC("mozc", "2023100109", "mozc_main_lm_mdd_data_file_group"),
        MOZC_SPELL("mozc_spell", "0", "mozc_spell_checker_lm_mdd_data_file_group"),
        GRAMMAR("grammar", "2021082601", "grammar_checker_use_grammar_checker_manager",
                "grammar_checker_manifest_uri", "grammar_checker_min_sentence_length"),
        LANG_ID("lang_id", "20190527", "lang_id_superpacks_manifest_uri", "lang_id_manifest_version");

        public final String id, bakedVersion;
        public final List<String> flagNames;

        Family(String id, String bakedVersion, String... flags) {
            this.id = id;
            this.bakedVersion = bakedVersion;
            this.flagNames = Collections.unmodifiableList(Arrays.asList(flags));
        }

        public String preferenceKey() { return "pref_language_models_" + id; }
    }

    private static final Map<String, Family> FLAG_FAMILIES;
    static {
        Map<String, Family> m = new LinkedHashMap<>();
        for (Family f : Family.values()) for (String flag : f.flagNames) m.put(flag, f);
        FLAG_FAMILIES = Collections.unmodifiableMap(m);
    }

    private GboardLanguageModelCatalog() {}
    public static Family forFlag(String name) { return FLAG_FAMILIES.get(name); }
    public static Family forId(String id) {
        for (Family f : Family.values()) if (f.id.equals(id)) return f;
        return null;
    }

    public static String defaultChoice(Family f) {
        return f == Family.NWP ? NWP_2023 : f == Family.KEY_CORRECTION ? S25 : PIXEL;
    }

    public static List<String> choices(Family f) {
        if (f == Family.HMM) return Arrays.asList(APK, PREVIOUS, PIXEL);
        if (f == Family.NWP) return Arrays.asList(APK, NWP_2023, PIXEL);
        return f == Family.KEY_CORRECTION ? Arrays.asList(APK, PIXEL, S25) : Arrays.asList(APK, PIXEL);
    }

    public static String version(Family f, String ch) {
        if (APK.equals(ch)) return f.bakedVersion;
        return switch (f) {
            case HMM -> PREVIOUS.equals(ch) ? "2026081806" : "2026101403";
            case DELIGHT -> "2026110200";
            case NWP -> NWP_2023.equals(ch) ? "20240611" : "20180920";
            case KEY_CORRECTION -> S25.equals(ch) ? "2024052201" : "2020082801";
            case SAFT -> "2026070801";
            case MOZC -> "2026081709";
            case MOZC_SPELL -> "2026082700";
            case GRAMMAR -> "2026101600";
            case LANG_ID -> "20230119";
        };
    }

    public static String displayVersion(Family f, String ch) {
        return f == Family.DELIGHT ? (APK.equals(ch) ? DELIGHT_BAKED_LIST : DELIGHT_PIXEL_LIST) : version(f, ch);
    }

    public static Map<String, Object> values(Family f, String ch) {
        if (!choices(f).contains(ch)) throw new IllegalArgumentException("Unknown model preset");
        if (APK.equals(ch)) return Collections.emptyMap();
        Map<String, Object> r = new LinkedHashMap<>();
        List<String> fn = f.flagNames;
        String v = version(f, ch);
        switch (f) {
            case HMM -> put(r, fn, GS + "hmmpack/" + v + "/metadata_" + v + ".json", Long.parseLong(v));
            case DELIGHT -> put(r, fn, GS + "dictionarypack/" + DELIGHT_PIXEL_LIST + "/metadata.json", Long.parseLong(v));
            case NWP -> {
                boolean u = NWP_2023.equals(ch);
                put(r, fn, u, GS + "next_word_predictor/prod/superpacks-manifest-" + (u ? "20230719_210421" : "20180920") + ".json", u ? 20240611L : 20180920L, 20190717L);
            }
            case KEY_CORRECTION -> {
                boolean u = S25.equals(ch);
                put(r, fn, GS + "kc_triggering_model/superpacks-manifest-" + (u ? "20240423_102657" : "20200828_154332") + ".json", u ? 2024052201L : 2020082801L, u, true, false, false);
            }
            case SAFT -> put(r, fn, GS + "saft_model/superpacks-manifest-20260708_143929.json", 2026070801L);
            case GRAMMAR -> put(r, fn, true, GS + "spell_checker/prod/" + v + "/metadata_cpu_" + v + ".json", 3L);
            case LANG_ID -> put(r, fn, GS + "langid/20230119/superpacks_manifest.json", 20230119L);
            case MOZC -> r.put(fn.get(0), hex("0a195f5f4d4f5a435041434b5f6d6f7a636d61696e5f6a615f4a501277125568747470733a2f2f646c2e676f6f676c652e636f6d2f646c2f65646765646c2f6a6170616e6573652d696d652f64696374696f6e6172792f32342f6d6f7a63646174612d32342e32303236303831372e392e7a697020f09ad2123a086d6f7a63646174615a070a0522030a012a78018001e991da0d50ad9b8ec607"));
            case MOZC_SPELL -> r.put(fn.get(0), hex("0a215f5f4d4f5a435041434b5f6d6f7a637370656c6c636865636b65725f6a615f4a50129a01126c68747470733a2f2f646c2e676f6f676c652e636f6d2f646c2f65646765646c2f6a6170616e6573652d696d652f64696374696f6e6172792f737475646965732f7370656c6c696e672f6d6f7a637370656c6c636865636b6572646174612d323032363038323730302e7a6970209f98b2203a146d6f7a637370656c6c636865636b6572646174615a070a0522030a012a78018001a9a59616508ca38ec607"));
        }
        return Collections.unmodifiableMap(r);
    }

    private static void put(Map<String, Object> m, List<String> names, Object... vals) {
        for (int i = 0; i < vals.length; i++) m.put(names.get(i), vals[i]);
    }

    private static byte[] hex(String h) {
        byte[] b = new byte[h.length() / 2];
        for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(h.substring(i * 2, i * 2 + 2), 16);
        return b;
    }
}
