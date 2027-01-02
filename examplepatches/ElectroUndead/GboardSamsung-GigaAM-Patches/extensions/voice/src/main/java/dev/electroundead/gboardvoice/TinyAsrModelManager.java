package dev.electroundead.gboardvoice;

import android.content.Context;
import android.os.Build;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.GZIPInputStream;

/**
 * Downloads, decompresses, and manages offline TinyASR language packs (.tzf),
 * Silero VAD (.onnx), and TinyLID spoken language identification model (tinylid.bin).
 */
public final class TinyAsrModelManager {
    public static final String VAD_FILE_NAME = "silero_vad.onnx";
    public static final String LID_FILE_NAME = "tinylid.bin";

    public static final String PACK_ID_RU_IT = "en-ru-uk-it";
    /** Latest upstream release of alesha-pro/TinyASR-RU-IT (v2, commit f485418f, 2026-12-31T15:13:59Z). */
    public static final int TINYASR_RUIT_LATEST_VERSION = 2;
    public static final long TINYASR_RUIT_V2_RELEASE_MS = 1798729200000L; // 2026-12-31T15:00:00Z

    private static final String BASE_URL_PRIMARY =
            "https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models/";
    private static final String BASE_URL_FALLBACK =
            "https://raw.githubusercontent.com/dkaraush/tinyasr/main/models/";
    private static final String RU_KY_PACK_URL =
            "https://huggingface.co/ElectroUndead/TinyASR-ru-ky/resolve/main/models/ru-ky.tzf.gz";
    private static final String RU_UZ_PACK_URL =
            "https://huggingface.co/ElectroUndead/TinyASR-ru-uz/resolve/main/models/ru-uz.tzf.gz";
    private static final String RU_KK_PACK_URL =
            "https://huggingface.co/ElectroUndead/TinyASR-ru-kk/resolve/main/models/ru-kk.tzf.gz";
    private static final String RU_KK_DIGITS_PACK_URL =
            "https://huggingface.co/ElectroUndead/TinyASR-ru-kk/resolve/main/models/ru-kk-digits.tzf.gz";
    private static final String RU_IT_PACK_URL =
            "https://huggingface.co/alesha-pro/TinyASR-RU-IT/resolve/main/en-ru-uk.tzf.gz";

    private static final long MIN_MODEL_BYTES = 10L * 1024L * 1024L;
    private static final long MIN_VAD_BYTES = 500L * 1024L;
    private static final long MIN_LID_BYTES = 500L * 1024L;
    // Silence/noise produces ~0.04 while real close-pair speech (e.g. Kyrgyz with 80-class softmax)
    // produces 0.32..0.65; 0.22 reliably rejects silence without dropping valid Kyrgyz/Kazakh utterances.
    public static final float MIN_LID_CONFIDENCE = 0.22f;

    /** Rejects low-confidence TinyLID guesses caused by silence or background noise. */
    public static boolean shouldAcceptLidResult(String lang, float probability) {
        return lang != null && !lang.trim().isEmpty() && probability >= MIN_LID_CONFIDENCE;
    }

    public static final class LanguagePreset {
        public final String id;
        public final String label;
        public final String subtitle;
        public final String[] languages;
        public final String preferredPackId;

        public LanguagePreset(String id, String label, String subtitle, String[] languages) {
            this(id, label, subtitle, languages, null);
        }

        public LanguagePreset(String id, String label, String subtitle, String[] languages, String preferredPackId) {
            this.id = id;
            this.label = label;
            this.subtitle = subtitle;
            this.languages = languages;
            this.preferredPackId = preferredPackId;
        }

        /** True for author/community presets that force a custom (non-stock) pack. */
        public boolean isAuthor() {
            return preferredPackId != null && isCustomPackId(preferredPackId);
        }
    }

    public static final LanguagePreset[] LANGUAGE_PRESETS = {
            new LanguagePreset("ru_en", "RU + EN", "~32 МБ · сток", new String[]{"ru", "en"}, "en-ru-uk"),
            new LanguagePreset("ru_it", "RU + IT v2 (EN/UK)", "~32 МБ · IT, англицизмы, числа", new String[]{"ru", "en", "uk"}, PACK_ID_RU_IT),
            new LanguagePreset("ru_en_uk", "RU + EN + UK", "~32 МБ · сток", new String[]{"ru", "en", "uk"}, "en-ru-uk"),
            new LanguagePreset("ru_kk", "RU + KK", "~68 МБ · 2 пакета", new String[]{"ru", "kk"}),
            new LanguagePreset("ru_kk_author", "RU + KK", "~36 МБ · пунктуация+", new String[]{"ru", "kk"}, "ru-kk"),
            new LanguagePreset("ru_kk_digits", "RU + KK (цифры)", "~36 МБ · пунктуация+, цифры", new String[]{"ru", "kk"}, "ru-kk-digits"),
            new LanguagePreset("ru_ky", "RU + KY", "~68 МБ · 2 пакета", new String[]{"ru", "ky"}),
            new LanguagePreset("ru_ky_author", "RU + KY", "~36 МБ · пунктуация+", new String[]{"ru", "ky"}, "ru-ky"),
            new LanguagePreset("ru_en_ky", "RU + EN + KY", "~68 МБ · 2 пакета", new String[]{"ru", "en", "ky"}),
            new LanguagePreset("kk_ky", "KK + KY", "~36 МБ · 1 пакет", new String[]{"kk", "ky"}),
            new LanguagePreset("ru_uz", "RU + UZ", "~65 МБ · 2 пакета", new String[]{"ru", "uz-Latn"}),
            new LanguagePreset("ru_uz_author", "RU + UZ", "~36 МБ · пунктуация+", new String[]{"ru", "uz-Latn"}, "ru-uz")
    };

    public static final class CatalogLanguage {
        public final String code;
        public final String label;
        public final String packId;

        public CatalogLanguage(String code, String label, String packId) {
            this.code = code;
            this.label = label;
            this.packId = packId;
        }
    }

    public interface MultiPackProgressListener {
        void onPackProgress(int packIndex, int totalPacks, String packId, long bytesRead, long totalBytes);
    }

    public static final class ModelPack {
        public final String id;
        public final String label;
        public final String[] languages;
        public final String[] languageLabels;
        public final String downloadUrl;

        public ModelPack(String id, String label, String[] languages, String[] languageLabels) {
            this(id, label, languages, languageLabels, null);
        }

        public ModelPack(String id, String label, String[] languages, String[] languageLabels, String downloadUrl) {
            this.id = id;
            this.label = label;
            this.languages = languages;
            this.languageLabels = languageLabels;
            this.downloadUrl = downloadUrl;
        }

        /** True for author/community packs that are fetched from a custom URL (never auto-selected). */
        public boolean isCustom() {
            return downloadUrl != null && !downloadUrl.isEmpty();
        }

        public String getFileName() {
            return id + ".tzf";
        }

        public String getDefaultLanguage() {
            return languages.length > 0 ? languages[0] : "ru";
        }
    }

    public static final ModelPack[] PACKS = {
            new ModelPack("en-ru-uk", "Русский / English / Українська (~36 МБ)",
                    new String[]{"ru", "en", "uk"},
                    new String[]{"Русский (ru)", "English (en)", "Українська (uk)"}),
            new ModelPack(PACK_ID_RU_IT, "Русский + IT v2 / EN / UK (~32 МБ · alesha-pro)",
                    new String[]{"ru", "en", "uk"},
                    new String[]{"Русский (ru)", "English (en)", "Українська (uk)"},
                    RU_IT_PACK_URL),
            new ModelPack("ru-ky", "Русский / Кыргызча (~36 МБ)",
                    new String[]{"ru", "ky"},
                    new String[]{"Русский (ru)", "Кыргызча (ky)"},
                    RU_KY_PACK_URL),
            new ModelPack("ru-uz", "Русский / Oʻzbekcha (~36 МБ)",
                    new String[]{"ru", "uz-Latn"},
                    new String[]{"Русский (ru)", "Oʻzbekcha Latin (uz-Latn)"},
                    RU_UZ_PACK_URL),
            new ModelPack("fr-de", "Français / Deutsch (~31 МБ)",
                    new String[]{"de", "fr"},
                    new String[]{"Deutsch (de)", "Français (fr)"}),
            new ModelPack("en-es-it-pt", "English / Español / Italiano / Português (~32 МБ)",
                    new String[]{"en", "es", "it", "pt"},
                    new String[]{"English (en)", "Español (es)", "Italiano (it)", "Português (pt)"}),
            new ModelPack("pl-cs-sk", "Polski / Čeština / Slovenčina (~30 МБ)",
                    new String[]{"pl", "cs", "sk"},
                    new String[]{"Polski (pl)", "Čeština (cs)", "Slovenčina (sk)"}),
            new ModelPack("tr-az", "Türkçe / Azərbaycanca (~30 МБ)",
                    new String[]{"tr", "az"},
                    new String[]{"Türkçe (tr)", "Azərbaycanca (az)"}),
            new ModelPack("kk-ky", "Қазақша / Кыргызча (~36 МБ)",
                    new String[]{"kk", "ky"},
                    new String[]{"Қазақша (kk)", "Кыргызча (ky)"}),
            new ModelPack("ru-kk", "Русский / Қазақша (~36 МБ · v5 Hybrid)",
                    new String[]{"ru", "kk"},
                    new String[]{"Русский (ru)", "Қазақша (kk)"},
                    RU_KK_PACK_URL),
            new ModelPack("ru-kk-digits", "Русский / Қазақша · цифры (~36 МБ · v3)",
                    new String[]{"ru", "kk"},
                    new String[]{"Русский (ru)", "Қазақша (kk)"},
                    RU_KK_DIGITS_PACK_URL),
            new ModelPack("uz", "Oʻzbekcha (~33 МБ)",
                    new String[]{"uz-Latn", "uz-Cyrl"},
                    new String[]{"Oʻzbekcha Latin (uz-Latn)", "Ўзбекча Кирилл (uz-Cyrl)"}),
            new ModelPack("be", "Беларуская (~35 МБ)",
                    new String[]{"be"},
                    new String[]{"Беларуская (be)"}),
            new ModelPack("ka-hy", "ქართული / Հայերեն (~35 МБ)",
                    new String[]{"ka", "hy"},
                    new String[]{"ქართული (ka)", "Հայերեն (hy)"}),
            new ModelPack("zh", "中文 (~36 МБ)",
                    new String[]{"zh-Hans", "zh-Hant"},
                    new String[]{"中文 简体 (zh-Hans)", "中文 繁體 (zh-Hant)"}),
            new ModelPack("ja", "日本語 (~37 МБ)",
                    new String[]{"ja"},
                    new String[]{"日本語 (ja)"}),
            new ModelPack("ko", "한국어 (~36 МБ)",
                    new String[]{"ko"},
                    new String[]{"한국어 (ko)"}),
            new ModelPack("ar", "العربية (~30 МБ)",
                    new String[]{"ar"},
                    new String[]{"العربية (ar)"}),
            new ModelPack("he", "עברית (~36 МБ)",
                    new String[]{"he"},
                    new String[]{"עברית (he)"}),
            new ModelPack("nl-sv-no-da-is-af", "Nederlands / Svenska / Norsk / Dansk / Íslenska / Afrikaans (~36 МБ)",
                    new String[]{"nl", "sv", "no-Bokmål", "no-Nynorsk", "da", "is", "af"},
                    new String[]{"Nederlands (nl)", "Svenska (sv)", "Norsk Bokmål (no)", "Norsk Nynorsk (nn)", "Dansk (da)", "Íslenska (is)", "Afrikaans (af)"}),
            new ModelPack("ro-sq", "Română / Shqip (~35 МБ)",
                    new String[]{"ro", "sq"},
                    new String[]{"Română (ro)", "Shqip (sq)"}),
            new ModelPack("hu-fi-et", "Magyar / Suomi / Eesti (~36 МБ)",
                    new String[]{"hu", "fi", "et"},
                    new String[]{"Magyar (hu)", "Suomi (fi)", "Eesti (et)"}),
            new ModelPack("el", "Ελληνικά (~34 МБ)",
                    new String[]{"el"},
                    new String[]{"Ελληνικά (el)"}),
            new ModelPack("bg-sr-hr-bs-sl-mk", "Български / Српски / Hrvatski / Bosanski / Slovenščina / Македонски (~35 МБ)",
                    new String[]{"bg", "sr", "hr", "bs", "sl", "mk"},
                    new String[]{"Български (bg)", "Српски (sr)", "Hrvatski (hr)", "Bosanski (bs)", "Slovenščina (sl)", "Македонски (mk)"}),
            new ModelPack("lt-lv", "Lietuvių / Latviešu (~35 МБ)",
                    new String[]{"lt", "lv"},
                    new String[]{"Lietuvių (lt)", "Latviešu (lv)"}),
            new ModelPack("hi-mr-ur", "हिन्दी / मराठी / اردو (~30 МБ)",
                    new String[]{"hi", "mr", "ur"},
                    new String[]{"हिन्दी (hi)", "मराठी (mr)", "اردو (ur)"}),
            new ModelPack("bn", "বাংলা (~34 МБ)",
                    new String[]{"bn"},
                    new String[]{"বাংলা (bn)"}),
            new ModelPack("gu-bn-pa-si-or-as", "ગુજરાતી / ਪੰਜਾਬੀ / සිංහල / ଓଡ଼ିଆ / অসমীয়া (~36 МБ)",
                    new String[]{"gu", "pa", "si", "or", "as"},
                    new String[]{"ગુજરાતી (gu)", "ਪੰਜਾਬੀ (pa)", "සිංහල (si)", "ଓଡ଼ିଆ (or)", "অসমীয়া (as)"}),
            new ModelPack("ta-te-kn-ml", "தமிழ் / తెలుగు / ಕನ್ನಡ / മലയാളം (~37 МБ)",
                    new String[]{"ta", "te", "kn", "ml"},
                    new String[]{"தமிழ் (ta)", "తెలుగు (te)", "ಕನ್ನಡ (kn)", "മലയാളം (ml)"}),
            new ModelPack("yue", "粵語 (~38 МБ)",
                    new String[]{"yue"},
                    new String[]{"粵語 (yue)"}),
            new ModelPack("fa", "فارسی (~34 МБ)",
                    new String[]{"fa"},
                    new String[]{"فارسی (fa)"}),
            new ModelPack("am", "አማርኛ (~35 МБ)",
                    new String[]{"am"},
                    new String[]{"አማርኛ (am)"}),
            new ModelPack("ku", "Kurdî / کوردی (~35 МБ)",
                    new String[]{"ku-Kurmanji", "ku-Sorani"},
                    new String[]{"Kurdî Kurmanji (ku)", "کوردی Sorani (ckb)"}),
            new ModelPack("id-ms", "Bahasa Indonesia / Melayu (~30 МБ)",
                    new String[]{"id", "ms"},
                    new String[]{"Bahasa Indonesia (id)", "Bahasa Melayu (ms)"}),
            new ModelPack("vi", "Tiếng Việt (~35 МБ)",
                    new String[]{"vi"},
                    new String[]{"Tiếng Việt (vi)"}),
            new ModelPack("th-lo", "ไทย / ລາວ (~35 МБ)",
                    new String[]{"th", "lo"},
                    new String[]{"ไทย (th)", "ລາວ (lo)"}),
            new ModelPack("my", "မြန်မာ (~34 МБ)",
                    new String[]{"my"},
                    new String[]{"မြန်မာ (my)"}),
            new ModelPack("en-km", "ខ្មែរ (~29 МБ)",
                    new String[]{"km"},
                    new String[]{"ខ្មែរ (km)"}),
            new ModelPack("tg", "Тоҷикӣ (~35 МБ)",
                    new String[]{"tg"},
                    new String[]{"Тоҷикӣ (tg)"}),
            new ModelPack("tk", "Türkmençe (~35 МБ)",
                    new String[]{"tk"},
                    new String[]{"Türkmençe (tk)"}),
            new ModelPack("mn", "Монгол (~35 МБ)",
                    new String[]{"mn"},
                    new String[]{"Монгол (mn)"}),
            new ModelPack("tt-ba", "Татарча / Башҡортса (~36 МБ)",
                    new String[]{"tt", "ba"},
                    new String[]{"Татарча (tt)", "Башҡортса (ba)"})
    };

    /** Coarse region bucket ("cis", "europe", "asia", "mideast", "other") used by the language filter chips. */
    public static String regionForLanguage(String code) {
        if (code == null) return "other";
        String low = code.trim().toLowerCase(Locale.US);
        int dash = low.indexOf('-');
        String base = dash > 0 ? low.substring(0, dash) : low;
        switch (base) {
            case "ru": case "uk": case "be": case "kk": case "ky": case "uz":
            case "tg": case "tk": case "tt": case "ba": case "ka": case "hy": case "az":
                return "cis";
            case "en": case "fr": case "de": case "es": case "it": case "pt": case "pl":
            case "cs": case "sk": case "nl": case "sv": case "no": case "da": case "is":
            case "af": case "ro": case "sq": case "hu": case "fi": case "et": case "el":
            case "bg": case "sr": case "hr": case "bs": case "sl": case "mk": case "lt":
            case "lv":
                return "europe";
            case "zh": case "ja": case "ko": case "yue": case "hi": case "mr": case "ur":
            case "bn": case "gu": case "pa": case "si": case "or": case "as": case "ta":
            case "te": case "kn": case "ml": case "id": case "ms": case "vi": case "th":
            case "lo": case "my": case "km": case "mn":
                return "asia";
            case "ar": case "he": case "fa": case "am": case "ku": case "tr":
                return "mideast";
            default:
                return "other";
        }
    }

    /** True when {@code packId} is an author/community pack (ru-ky, ru-uz, ru-kk, ru-kk-digits, en-ru-uk-it). */
    public static boolean isCustomPackId(String packId) {
        ModelPack p = findPackExact(packId);
        return p != null && p.isCustom();
    }

    private TinyAsrModelManager() {}

    public static ModelPack findPack(String packId) {
        ModelPack exact = findPackExact(packId);
        return exact != null ? exact : PACKS[0];
    }

    static ModelPack findPackExact(String packId) {
        if (packId != null) {
            for (ModelPack p : PACKS) {
                if (p.id.equals(packId)) return p;
            }
        }
        return null;
    }

    /** Strictly matches a requested language tag against a pack's supported codes, or returns null. */
    public static String matchPackLanguageStrict(ModelPack pack, String requested) {
        if (pack == null || requested == null || requested.trim().isEmpty()) return null;
        String req = requested.trim().replace('_', '-').toLowerCase(Locale.US);
        for (String code : pack.languages) {
            if (code.equalsIgnoreCase(req)) {
                return code;
            }
        }
        for (String code : pack.languages) {
            String cLow = code.toLowerCase(Locale.US);
            if (req.startsWith(cLow + "-")) {
                return code;
            }
        }
        String[] parts = req.split("-");
        String base = parts[0];
        String reqScript = (parts.length >= 2 && parts[1].length() == 4) ? parts[1] : null;
        for (String code : pack.languages) {
            String cLow = code.toLowerCase(Locale.US);
            if (cLow.equals(base)) {
                return code;
            }
            if (cLow.startsWith(base + "-")
                    && (reqScript == null || cLow.equals(base + "-" + reqScript))) {
                return code;
            }
        }
        return null;
    }

    /** Matches a requested language tag (e.g. "ru-RU", "uz-Latn", "en") against a pack's supported codes. */
    public static String matchPackLanguage(ModelPack pack, String requested) {
        if (pack == null) return "ru";
        String strict = matchPackLanguageStrict(pack, requested);
        return strict != null ? strict : pack.getDefaultLanguage();
    }

    /** Ordered list of ready packs: primary pack first (if downloaded), then other downloaded packs. */
    static List<ModelPack> listReadyPacksFromIds(String primaryId, Set<String> downloadedIds) {
        List<ModelPack> out = new ArrayList<>();
        if (downloadedIds == null || downloadedIds.isEmpty()) return out;
        ModelPack primary = findPack(primaryId);
        if (downloadedIds.contains(primary.id)) {
            out.add(primary);
        }
        for (ModelPack p : PACKS) {
            if (!p.id.equals(primary.id) && downloadedIds.contains(p.id)) {
                out.add(p);
            }
        }
        return out;
    }

    /** Pure routing helper: resolves requested language across ready packs, returning {packId, langCode}. */
    static String[] resolvePackAndLang(List<ModelPack> readyPacks, ModelPack primaryPack, String requested) {
        if (readyPacks != null && !readyPacks.isEmpty()) {
            for (ModelPack p : readyPacks) {
                String m = matchPackLanguageStrict(p, requested);
                if (m != null) {
                    return new String[]{p.id, m};
                }
            }
            ModelPack fallbackPack = readyPacks.get(0);
            return new String[]{fallbackPack.id, fallbackPack.getDefaultLanguage()};
        }
        ModelPack fb = primaryPack != null ? primaryPack : PACKS[0];
        return new String[]{fb.id, matchPackLanguage(fb, requested)};
    }

    /**
     * Collects deduplicated TinyLID base language codes across all supplied packs
     * (normalizing regional/script tags like uz-Latn -> uz and zh-Hans -> zh to match tinylid.bin).
     */
    static String[] collectLidCandidatesForPacks(List<ModelPack> packs) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        if (packs != null) {
            for (ModelPack p : packs) {
                if (p == null) continue;
                for (String code : p.languages) {
                    if (code == null || code.trim().isEmpty()) continue;
                    String low = code.trim().toLowerCase(Locale.US);
                    int dash = low.indexOf('-');
                    set.add(dash > 0 ? low.substring(0, dash) : low);
                }
            }
        }
        return set.toArray(new String[0]);
    }

    /** Collects unique {code, label} language options across the supplied packs in priority order. */
    static String[][] collectLanguageOptionsForPacks(List<ModelPack> packs) {
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        if (packs != null) {
            for (ModelPack p : packs) {
                if (p == null) continue;
                for (int i = 0; i < p.languages.length; i++) {
                    String code = p.languages[i];
                    if (code == null || code.isEmpty()) continue;
                    if (!map.containsKey(code)) {
                        String lbl = i < p.languageLabels.length ? p.languageLabels[i] : code;
                        map.put(code, lbl);
                    }
                }
            }
        }
        String[][] out = new String[map.size()][2];
        int idx = 0;
        for (Map.Entry<String, String> e : map.entrySet()) {
            out[idx][0] = e.getKey();
            out[idx][1] = e.getValue();
            idx++;
        }
        return out;
    }

    public static final class ResolvedPackLang {
        public final ModelPack pack;
        public final String lang;
        public final File modelFile;

        public ResolvedPackLang(ModelPack pack, String lang, File modelFile) {
            this.pack = pack;
            this.lang = lang;
            this.modelFile = modelFile;
        }
    }

    public static File resolvePackModelFile(Context ctx, String packId) {
        ModelPack pack = findPack(packId);
        return resolveFile(ctx, pack.getFileName(), MIN_MODEL_BYTES);
    }

    public static boolean isPackDownloaded(Context ctx, String packId) {
        return resolvePackModelFile(ctx, packId) != null;
    }

    public static List<ModelPack> listReadyPacks(Context ctx) {
        Set<String> downloaded = new LinkedHashSet<>();
        for (ModelPack p : PACKS) {
            if (resolveFile(ctx, p.getFileName(), MIN_MODEL_BYTES) != null) {
                downloaded.add(p.id);
            }
        }
        return listReadyPacksFromIds(VoiceSettings.getTinyAsrPack(ctx), downloaded);
    }

    /** Collects all unique languages across PACKS in a user-friendly order (CIS first, then European/Asian). */
    public static List<CatalogLanguage> collectAllCatalogLanguages() {
        String[] priorityPacks = {"en-ru-uk", "kk-ky", "uz", "be", "tr-az", "ka-hy", "fr-de", "en-es-it-pt", "pl-cs-sk", "zh", "ja", "ko", "ar", "he"};
        LinkedHashMap<String, CatalogLanguage> map = new LinkedHashMap<>();
        for (String pid : priorityPacks) {
            ModelPack p = findPack(pid);
            if (!p.id.equals(pid) || p.isCustom()) continue;
            for (int i = 0; i < p.languages.length; i++) {
                String code = p.languages[i];
                if (!map.containsKey(code)) {
                    String lbl = i < p.languageLabels.length ? p.languageLabels[i] : code;
                    map.put(code, new CatalogLanguage(code, lbl, p.id));
                }
            }
        }
        for (ModelPack p : PACKS) {
            if (p.isCustom()) continue;
            for (int i = 0; i < p.languages.length; i++) {
                String code = p.languages[i];
                if (!map.containsKey(code)) {
                    String lbl = i < p.languageLabels.length ? p.languageLabels[i] : code;
                    map.put(code, new CatalogLanguage(code, lbl, p.id));
                }
            }
        }
        return new ArrayList<>(map.values());
    }

    /** Returns the ordered unique ModelPacks required to cover all requested language codes. */
    public static List<ModelPack> resolveRequiredPacksForLanguages(List<String> langs) {
        return resolveRequiredPacksForLanguages(langs, null);
    }

    /**
     * Returns the ordered unique ModelPacks required to cover all requested language codes,
     * preferring {@code preferredPackId} (e.g. {@link #PACK_ID_RU_IT}) when it covers a language
     * or the entire requested set.
     */
    public static List<ModelPack> resolveRequiredPacksForLanguages(List<String> langs, String preferredPackId) {
        List<String> cleanLangs = new ArrayList<>();
        if (langs != null) {
            for (String code : langs) {
                if (code == null) continue;
                String trimmed = code.trim();
                if (!trimmed.isEmpty() && !cleanLangs.contains(trimmed)) {
                    cleanLangs.add(trimmed);
                }
            }
        }
        ModelPack preferred = findPackExact(preferredPackId);
        if (cleanLangs.size() >= 2) {
            if (preferred != null && packCoversAll(preferred, cleanLangs)) {
                return Collections.singletonList(preferred);
            }
            for (ModelPack p : PACKS) {
                if (p.isCustom()) continue;
                if (packCoversAll(p, cleanLangs)) {
                    return Collections.singletonList(p);
                }
            }
        }
        LinkedHashMap<String, ModelPack> out = new LinkedHashMap<>();
        for (String code : cleanLangs) {
            if (preferred != null && matchPackLanguageStrict(preferred, code) != null) {
                out.putIfAbsent(preferred.id, preferred);
                continue;
            }
            for (ModelPack p : PACKS) {
                if (p.isCustom()) continue;
                if (matchPackLanguageStrict(p, code) != null) {
                    out.putIfAbsent(p.id, p);
                    break;
                }
            }
        }
        return new ArrayList<>(out.values());
    }

    private static boolean packCoversAll(ModelPack p, List<String> langs) {
        for (String code : langs) {
            if (matchPackLanguageStrict(p, code) == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Filters configured enabled languages to those whose pack is downloaded.
     * When configuredLangs is empty (legacy users), falls back to all languages of readyPacks.
     */
    static List<String> filterEnabledLanguagesForRuntime(
            List<String> configuredLangs,
            List<ModelPack> readyPacks,
            ModelPack primaryPack) {
        List<String> out = new ArrayList<>();
        if (configuredLangs != null && !configuredLangs.isEmpty()) {
            if (readyPacks != null && !readyPacks.isEmpty()) {
                for (String code : configuredLangs) {
                    for (ModelPack p : readyPacks) {
                        String matched = matchPackLanguageStrict(p, code);
                        if (matched != null) {
                            if (!out.contains(matched)) out.add(matched);
                            break;
                        }
                    }
                }
                if (!out.isEmpty()) return out;
            } else {
                for (String code : configuredLangs) {
                    if (code != null && !code.trim().isEmpty() && !out.contains(code.trim())) {
                        out.add(code.trim());
                    }
                }
                if (!out.isEmpty()) return out;
            }
        }
        if (readyPacks != null && !readyPacks.isEmpty()) {
            for (ModelPack p : readyPacks) {
                for (String code : p.languages) {
                    if (!out.contains(code)) out.add(code);
                }
            }
            return out;
        }
        ModelPack fb = primaryPack != null ? primaryPack : PACKS[0];
        for (String code : fb.languages) {
            if (!out.contains(code)) out.add(code);
        }
        return out;
    }

    /** Normalizes explicit language codes to deduplicated base ISO codes for tinylid.bin. */
    static String[] collectLidCandidatesForLanguages(List<String> langs) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        if (langs != null) {
            for (String code : langs) {
                if (code == null || code.trim().isEmpty()) continue;
                String low = code.trim().toLowerCase(Locale.US);
                int dash = low.indexOf('-');
                set.add(dash > 0 ? low.substring(0, dash) : low);
            }
        }
        return set.toArray(new String[0]);
    }

    /** Looks up a human label for any catalog language code. */
    public static String getLanguageDisplayLabel(String code) {
        if (code == null) return "";
        for (ModelPack p : PACKS) {
            for (int i = 0; i < p.languages.length; i++) {
                if (p.languages[i].equalsIgnoreCase(code)) {
                    return i < p.languageLabels.length ? p.languageLabels[i] : code;
                }
            }
        }
        return code;
    }

    public static List<String> resolveSelectedLanguages(Context ctx) {
        List<String> configured = VoiceSettings.getTinyAsrEnabledLangs(ctx);
        if (!configured.isEmpty()) return configured;
        return filterEnabledLanguagesForRuntime(null, listReadyPacks(ctx), findPack(VoiceSettings.getTinyAsrPack(ctx)));
    }

    public static List<String> resolveRuntimeEnabledLanguages(Context ctx) {
        return filterEnabledLanguagesForRuntime(
                VoiceSettings.getTinyAsrEnabledLangs(ctx),
                listReadyPacks(ctx),
                findPack(VoiceSettings.getTinyAsrPack(ctx)));
    }

    public static List<ModelPack> listRequiredPacksForSelectedLanguages(Context ctx) {
        List<String> configured = VoiceSettings.getTinyAsrEnabledLangs(ctx);
        String preferredPackId = VoiceSettings.getTinyAsrPack(ctx);
        if (!configured.isEmpty()) {
            List<ModelPack> req = resolveRequiredPacksForLanguages(configured, preferredPackId);
            if (!req.isEmpty()) return req;
        }
        List<ModelPack> single = new ArrayList<>(1);
        single.add(findPack(preferredPackId));
        return single;
    }

    public static List<ModelPack> listMissingPacksForSelectedLanguages(Context ctx) {
        List<ModelPack> missing = new ArrayList<>();
        for (ModelPack p : listRequiredPacksForSelectedLanguages(ctx)) {
            if (!isPackDownloaded(ctx, p.id)) {
                missing.add(p);
            }
        }
        return missing;
    }

    public static List<ModelPack> listEffectivePacks(Context ctx) {
        List<ModelPack> ready = listReadyPacks(ctx);
        if (!ready.isEmpty()) {
            List<ModelPack> required = listRequiredPacksForSelectedLanguages(ctx);
            LinkedHashMap<String, ModelPack> ordered = new LinkedHashMap<>();
            for (ModelPack p : required) {
                if (isPackDownloaded(ctx, p.id)) ordered.put(p.id, p);
            }
            for (ModelPack p : ready) {
                ordered.putIfAbsent(p.id, p);
            }
            return new ArrayList<>(ordered.values());
        }
        return listRequiredPacksForSelectedLanguages(ctx);
    }

    public static String[] collectLidCandidates(Context ctx) {
        return collectLidCandidatesForLanguages(resolveRuntimeEnabledLanguages(ctx));
    }

    public static String[][] collectReadyLanguageOptions(Context ctx) {
        List<String> langs = resolveRuntimeEnabledLanguages(ctx);
        String[][] out = new String[langs.size()][2];
        for (int i = 0; i < langs.size(); i++) {
            String code = langs.get(i);
            out[i][0] = code;
            out[i][1] = getLanguageDisplayLabel(code);
        }
        return out;
    }

    public static String formatLanguagesShort(List<String> langs, String separator) {
        if (langs == null || langs.isEmpty()) return "RU";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < langs.size(); i++) {
            if (i > 0) sb.append(separator);
            String c = langs.get(i);
            int dash = c.indexOf('-');
            sb.append((dash > 0 ? c.substring(0, dash) : c).toUpperCase(Locale.US));
        }
        return sb.toString();
    }

    public static String formatReadyLanguagesSummary(Context ctx) {
        return formatLanguagesShort(resolveRuntimeEnabledLanguages(ctx), ", ");
    }

    public static String formatSelectedLanguagesBundle(Context ctx) {
        String base = formatLanguagesShort(resolveSelectedLanguages(ctx), " + ");
        if (PACK_ID_RU_IT.equals(VoiceSettings.getTinyAsrPack(ctx))) {
            return base + " · IT v2";
        }
        return base;
    }

    /** Returns true when an older TinyASR-RU-IT v1 file is installed and upstream v2 is available. */
    public static boolean isRuItUpdateAvailable(Context ctx) {
        if (ctx == null) return false;
        boolean usesRuIt = PACK_ID_RU_IT.equals(VoiceSettings.getTinyAsrPack(ctx));
        if (!usesRuIt) {
            for (ModelPack p : listRequiredPacksForSelectedLanguages(ctx)) {
                if (PACK_ID_RU_IT.equals(p.id)) {
                    usesRuIt = true;
                    break;
                }
            }
        }
        if (!usesRuIt) return false;
        File model = resolvePackModelFile(ctx, PACK_ID_RU_IT);
        return isRuItFileOutdated(model, VoiceSettings.getTinyAsrRuitInstalledVersion(ctx));
    }

    static boolean isRuItFileOutdated(File modelFile, int installedVersion) {
        if (modelFile == null || !modelFile.isFile()) return false;
        if (installedVersion >= TINYASR_RUIT_LATEST_VERSION) return false;
        long mtime = modelFile.lastModified();
        return mtime > 0L && mtime < TINYASR_RUIT_V2_RELEASE_MS;
    }

    public static ResolvedPackLang resolveModelForLanguage(Context ctx, String requested) {
        ModelPack primary = findPack(VoiceSettings.getTinyAsrPack(ctx));
        List<ModelPack> ready = listEffectivePacks(ctx);
        // Only treat packs that actually exist on disk as ready
        List<ModelPack> downloaded = new ArrayList<>();
        for (ModelPack p : ready) {
            if (isPackDownloaded(ctx, p.id)) downloaded.add(p);
        }
        String[] pair = resolvePackAndLang(downloaded, primary, requested);
        ModelPack target = findPack(pair[0]);
        File modelFile = resolvePackModelFile(ctx, target.id);
        return new ResolvedPackLang(target, pair[1], modelFile);
    }

    /** Reads the active Gboard keyboard layout language tag (e.g. "ru-RU", "en-US"), or null. */
    public static String resolveKeyboardLayoutLanguage(Context ctx) {
        if (ctx == null) return null;
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                InputMethodSubtype subtype = imm.getCurrentInputMethodSubtype();
                if (subtype != null) {
                    if (Build.VERSION.SDK_INT >= 24) {
                        String tag = subtype.getLanguageTag();
                        if (tag != null && !tag.trim().isEmpty()) {
                            return tag.trim();
                        }
                    }
                    @SuppressWarnings("deprecation")
                    String loc = subtype.getLocale();
                    if (loc != null && !loc.trim().isEmpty()) {
                        return loc.trim();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static boolean isLanguageInEnabledList(List<String> enabledLangs, String lang) {
        if (enabledLangs == null || enabledLangs.isEmpty() || lang == null || lang.trim().isEmpty()) {
            return false;
        }
        String norm = lang.trim().replace('_', '-').toLowerCase(Locale.US);
        int dash = norm.indexOf('-');
        String base = dash > 0 ? norm.substring(0, dash) : norm;
        for (String code : enabledLangs) {
            if (code == null) continue;
            String low = code.toLowerCase(Locale.US);
            if (low.equals(norm) || low.equals(base) || low.startsWith(base + "-")) {
                return true;
            }
        }
        return false;
    }

    static String normalizeBaseCodeUpper(String lang) {
        if (lang == null || lang.trim().isEmpty()) return "";
        String norm = lang.trim().replace('_', '-');
        int dash = norm.indexOf('-');
        return (dash > 0 ? norm.substring(0, dash) : norm).toUpperCase(Locale.US);
    }

    /**
     * Returns a concise hint when the active keyboard layout is not part of the user's
     * enabled TinyASR bundle (e.g. "Раскладка EN не в связке (RU, UZ) → RU"), or null if aligned.
     */
    public static String buildLayoutMismatchHint(Context ctx) {
        String layoutLang = resolveKeyboardLayoutLanguage(ctx);
        if (layoutLang == null || layoutLang.trim().isEmpty()) return null;
        List<String> enabled = resolveRuntimeEnabledLanguages(ctx);
        if (enabled == null || enabled.isEmpty() || isLanguageInEnabledList(enabled, layoutLang)) {
            return null;
        }
        String layoutShort = normalizeBaseCodeUpper(layoutLang);
        String fallbackShort = normalizeBaseCodeUpper(enabled.get(0));
        String bundle = formatReadyLanguagesSummary(ctx);
        return "Раскладка " + layoutShort + " не в связке (" + bundle + ") \u2192 " + fallbackShort;
    }

    public static String formatCurrentLayoutShort(Context ctx) {
        return normalizeBaseCodeUpper(resolveKeyboardLayoutLanguage(ctx));
    }

    static String resolveFallbackLanguageForEnabled(List<String> enabledLangs, String layoutLang) {
        if (enabledLangs == null || enabledLangs.isEmpty()) {
            return (layoutLang == null || layoutLang.trim().isEmpty()) ? "ru" : layoutLang.trim();
        }
        if (layoutLang != null && !layoutLang.trim().isEmpty()) {
            String norm = layoutLang.trim().replace('_', '-').toLowerCase(Locale.US);
            int dash = norm.indexOf('-');
            String base = dash > 0 ? norm.substring(0, dash) : norm;
            for (String code : enabledLangs) {
                if (code == null) continue;
                String low = code.toLowerCase(Locale.US);
                if (low.equals(norm) || low.equals(base) || low.startsWith(base + "-")) {
                    return code;
                }
            }
        }
        return enabledLangs.get(0);
    }

    public static String resolveEffectiveLanguage(Context ctx) {
        String configured = VoiceSettings.getTinyAsrLanguage(ctx);
        if (VoiceSettings.TINYASR_LANG_AUTO_VOICE.equalsIgnoreCase(configured)
                || VoiceSettings.TINYASR_LANG_AUTO_LAYOUT.equalsIgnoreCase(configured)) {
            String layoutLang = resolveKeyboardLayoutLanguage(ctx);
            List<String> enabled = resolveRuntimeEnabledLanguages(ctx);
            String picked = resolveFallbackLanguageForEnabled(enabled, layoutLang);
            return resolveModelForLanguage(ctx, picked).lang;
        }
        return resolveModelForLanguage(ctx, configured).lang;
    }

    public static File getSharedDir() {
        return new File(VoiceModelManager.getSharedDir(), "tinyasr");
    }

    public static File[] getSharedCandidateDirs() {
        File gigaRoot = VoiceModelManager.getSharedDir();
        return new File[]{
                getSharedDir(),
                gigaRoot,
                new File(gigaRoot, "models")
        };
    }

    public static File getPrivateDir(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "tinyasr");
    }

    public static File resolveTargetDir(Context ctx) {
        if (VoiceSettings.isUseSharedFolder(ctx) && VoiceModelManager.hasAllFilesAccess()) {
            return getSharedDir();
        }
        return getPrivateDir(ctx);
    }

    public static File resolveActiveModelFile(Context ctx) {
        ModelPack pack = findPack(VoiceSettings.getTinyAsrPack(ctx));
        return resolveFile(ctx, pack.getFileName(), MIN_MODEL_BYTES);
    }

    public static File resolveVadFile(Context ctx) {
        return resolveFile(ctx, VAD_FILE_NAME, MIN_VAD_BYTES);
    }

    public static File resolveLidFile(Context ctx) {
        File model = resolveActiveModelFile(ctx);
        if (model != null && model.getParentFile() != null) {
            File sibling = new File(model.getParentFile(), LID_FILE_NAME);
            if (isValidFile(sibling, MIN_LID_BYTES)) return sibling;
        }
        return resolveFile(ctx, LID_FILE_NAME, MIN_LID_BYTES);
    }

    public static boolean isLidReady(Context ctx) {
        return resolveLidFile(ctx) != null;
    }

    public static boolean isActiveModelReady(Context ctx) {
        if (resolveVadFile(ctx) == null) return false;
        return resolveActiveModelFile(ctx) != null || !listReadyPacks(ctx).isEmpty();
    }

    public static boolean isSelectedPackReady(Context ctx) {
        return resolveVadFile(ctx) != null && listMissingPacksForSelectedLanguages(ctx).isEmpty();
    }

    private static final long FILE_INDEX_TTL_MS = 2500L;
    private static final Object FILE_INDEX_LOCK = new Object();
    private static volatile Map<String, File> cachedFileIndex;
    private static volatile long cachedFileIndexTimeMs = 0L;
    private static volatile boolean cachedFileIndexSharedPref = false;
    private static volatile boolean cachedFileIndexAllFiles = false;

    /** Clears the short-lived directory filename index (call after downloads, deletes, or folder switch). */
    public static void invalidateFileCache() {
        synchronized (FILE_INDEX_LOCK) {
            cachedFileIndex = null;
            cachedFileIndexTimeMs = 0L;
        }
    }

    private static Map<String, File> getOrBuildFileIndex(Context ctx) {
        boolean allFiles = VoiceModelManager.hasAllFilesAccess();
        boolean preferShared = VoiceSettings.isUseSharedFolder(ctx) && allFiles;
        long now = System.nanoTime() / 1_000_000L;
        Map<String, File> snap = cachedFileIndex;
        if (snap != null
                && (now - cachedFileIndexTimeMs) < FILE_INDEX_TTL_MS
                && cachedFileIndexSharedPref == preferShared
                && cachedFileIndexAllFiles == allFiles) {
            return snap;
        }
        synchronized (FILE_INDEX_LOCK) {
            now = System.nanoTime() / 1_000_000L;
            if (cachedFileIndex != null
                    && (now - cachedFileIndexTimeMs) < FILE_INDEX_TTL_MS
                    && cachedFileIndexSharedPref == preferShared
                    && cachedFileIndexAllFiles == allFiles) {
                return cachedFileIndex;
            }
            List<File> dirs = new ArrayList<>();
            if (preferShared) {
                Collections.addAll(dirs, getSharedCandidateDirs());
            }
            dirs.add(getPrivateDir(ctx));
            if (allFiles) {
                if (!preferShared) {
                    Collections.addAll(dirs, getSharedCandidateDirs());
                }
                dirs.add(VoiceModelManager.getDownloadDir());
            }
            Map<String, File> index = new LinkedHashMap<>();
            for (File dir : dirs) {
                if (dir == null || !dir.isDirectory()) continue;
                String[] names = dir.list();
                if (names == null) continue;
                for (String name : names) {
                    if (name == null) continue;
                    String low = name.toLowerCase(Locale.US);
                    if (low.endsWith(".tzf") || low.equals(VAD_FILE_NAME) || low.equals(LID_FILE_NAME)) {
                        index.putIfAbsent(low, new File(dir, name));
                    }
                }
            }
            cachedFileIndex = index;
            cachedFileIndexTimeMs = now;
            cachedFileIndexSharedPref = preferShared;
            cachedFileIndexAllFiles = allFiles;
            return index;
        }
    }

    private static File resolveFile(Context ctx, String name, long minBytes) {
        if (ctx == null || name == null || name.isEmpty()) return null;
        Map<String, File> index = getOrBuildFileIndex(ctx);
        File candidate = index.get(name.toLowerCase(Locale.US));
        if (candidate != null && candidate.isFile() && candidate.length() >= minBytes) {
            return candidate;
        }
        return null;
    }

    static boolean hasValidFileHeader(File f) {
        if (f == null || !f.isFile() || f.length() < 4L) return false;
        String name = f.getName().toLowerCase(Locale.US);
        byte[] hdr = new byte[4];
        try (java.io.FileInputStream fis = new java.io.FileInputStream(f)) {
            if (fis.read(hdr) < 4) return false;
        } catch (Throwable ignored) {
            return false;
        }
        if (name.endsWith(".tzf") || name.endsWith(".tzf.part")) {
            return hdr[0] == 'T' && hdr[1] == 'Z' && hdr[2] == 'F';
        }
        if (name.contains("tinylid")) {
            return hdr[0] == 'T' && hdr[1] == 'L' && hdr[2] == 'I' && hdr[3] == 'D';
        }
        if (name.endsWith(".onnx") || name.endsWith(".onnx.part")) {
            return hdr[0] == 0x08;
        }
        return true;
    }

    private static boolean isValidFile(File f, long minBytes) {
        return f != null && f.isFile() && f.length() >= minBytes && hasValidFileHeader(f);
    }

    public static File downloadPack(
            Context ctx,
            String packId,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        File dir = resolveTargetDir(ctx);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Не удалось создать папку: " + dir.getAbsolutePath());
        }

        File vadTarget = new File(dir, VAD_FILE_NAME);
        if (!isValidFile(vadTarget, MIN_VAD_BYTES)) {
            downloadAndGunzipWithFallback(
                    VAD_FILE_NAME + ".gz", vadTarget, MIN_VAD_BYTES, cancelled, null);
        }

        File lidTarget = new File(dir, LID_FILE_NAME);
        if (!isValidFile(lidTarget, MIN_LID_BYTES)) {
            try {
                downloadAndGunzipWithFallback(
                        LID_FILE_NAME + ".gz", lidTarget, MIN_LID_BYTES, cancelled, null);
            } catch (InterruptedException e) {
                throw e;
            } catch (Exception ignored) {
                // TinyLID is optional; pack still works via layout auto-lang or manual lang
            }
        }

        ModelPack pack = findPack(packId);
        File modelTarget = new File(dir, pack.getFileName());
        downloadModelPack(pack, modelTarget, cancelled, listener);
        if (PACK_ID_RU_IT.equals(pack.id)) {
            VoiceSettings.setTinyAsrRuitInstalledVersion(ctx, TINYASR_RUIT_LATEST_VERSION);
        }
        invalidateFileCache();
        TinyAsrNative.unload();
        return modelTarget;
    }

    public static File downloadPacks(
            Context ctx,
            List<ModelPack> packs,
            AtomicBoolean cancelled,
            MultiPackProgressListener listener) throws Exception {
        File dir = resolveTargetDir(ctx);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Не удалось создать папку: " + dir.getAbsolutePath());
        }

        File vadTarget = new File(dir, VAD_FILE_NAME);
        if (!isValidFile(vadTarget, MIN_VAD_BYTES)) {
            downloadAndGunzipWithFallback(
                    VAD_FILE_NAME + ".gz", vadTarget, MIN_VAD_BYTES, cancelled, null);
        }

        File lidTarget = new File(dir, LID_FILE_NAME);
        if (!isValidFile(lidTarget, MIN_LID_BYTES)) {
            try {
                downloadAndGunzipWithFallback(
                        LID_FILE_NAME + ".gz", lidTarget, MIN_LID_BYTES, cancelled, null);
            } catch (InterruptedException e) {
                throw e;
            } catch (Exception ignored) {
                // TinyLID is optional
            }
        }

        File lastFile = lidTarget;
        int total = packs != null ? packs.size() : 0;
        for (int i = 0; i < total; i++) {
            final int idx = i;
            final ModelPack pack = packs.get(i);
            File modelTarget = new File(dir, pack.getFileName());
            boolean needRefresh = !isValidFile(modelTarget, MIN_MODEL_BYTES)
                    || (PACK_ID_RU_IT.equals(pack.id)
                    && isRuItFileOutdated(modelTarget, VoiceSettings.getTinyAsrRuitInstalledVersion(ctx)));
            if (needRefresh) {
                downloadModelPack(
                        pack,
                        modelTarget,
                        cancelled,
                        listener != null
                                ? (done, tot) -> listener.onPackProgress(idx, total, pack.id, done, tot)
                                : null);
                if (PACK_ID_RU_IT.equals(pack.id)) {
                    VoiceSettings.setTinyAsrRuitInstalledVersion(ctx, TINYASR_RUIT_LATEST_VERSION);
                }
            }
            lastFile = modelTarget;
        }
        invalidateFileCache();
        TinyAsrNative.unload();
        return lastFile;
    }

    public static File downloadLid(
            Context ctx,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        File model = resolveActiveModelFile(ctx);
        File dir = (model != null && model.getParentFile() != null && model.getParentFile().canWrite())
                ? model.getParentFile()
                : resolveTargetDir(ctx);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Не удалось создать папку: " + dir.getAbsolutePath());
        }
        File lidTarget = new File(dir, LID_FILE_NAME);
        downloadAndGunzipWithFallback(
                LID_FILE_NAME + ".gz", lidTarget, MIN_LID_BYTES, cancelled, listener);
        invalidateFileCache();
        TinyAsrNative.unload();
        return lidTarget;
    }

    private static void downloadModelPack(
            ModelPack pack,
            File target,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        if (pack.downloadUrl != null && !pack.downloadUrl.isEmpty()) {
            downloadAndGunzip(pack.downloadUrl, target, MIN_MODEL_BYTES, cancelled, listener);
            return;
        }
        downloadAndGunzipWithFallback(
                pack.getFileName() + ".gz", target, MIN_MODEL_BYTES, cancelled, listener);
    }

    private static void downloadAndGunzipWithFallback(
            String remoteGzName,
            File target,
            long minBytes,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        try {
            downloadAndGunzip(BASE_URL_PRIMARY + remoteGzName, target, minBytes, cancelled, listener);
        } catch (InterruptedException e) {
            throw e;
        } catch (Exception primaryErr) {
            if (cancelled != null && cancelled.get()) throw primaryErr;
            downloadAndGunzip(BASE_URL_FALLBACK + remoteGzName, target, minBytes, cancelled, listener);
        }
    }

    private static void downloadAndGunzip(
            String urlStr,
            File target,
            long minBytes,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        File tmp = new File(target.getParentFile(), target.getName() + ".part");
        if (tmp.exists()) tmp.delete();

        HttpURLConnection conn = openWithRedirects(urlStr, 5);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code + " при скачивании " + target.getName());
            }
            long totalCompressed = conn.getContentLengthLong();
            CountingInputStream counted = new CountingInputStream(conn.getInputStream());
            long written = 0L;
            byte[] buf = new byte[65536];
            try (GZIPInputStream gz = new GZIPInputStream(counted, 65536);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                int r;
                long lastNotify = 0L;
                while ((r = gz.read(buf)) > 0) {
                    if (cancelled != null && cancelled.get()) {
                        tmp.delete();
                        throw new InterruptedException("Скачивание отменено");
                    }
                    out.write(buf, 0, r);
                    written += r;
                    long now = System.currentTimeMillis();
                    if (listener != null && (now - lastNotify >= 200)) {
                        lastNotify = now;
                        listener.onProgress(counted.bytesRead, totalCompressed);
                    }
                }
                out.flush();
                if (listener != null) {
                    listener.onProgress(
                            totalCompressed > 0 ? totalCompressed : counted.bytesRead,
                            totalCompressed);
                }
            }
            if (written < minBytes) {
                tmp.delete();
                throw new IllegalStateException("Скачанный файл слишком мал (" + written + " байт)");
            }
            if (!hasValidFileHeader(tmp)) {
                tmp.delete();
                throw new IllegalStateException("Файл " + target.getName() + " повреждён (неверный заголовок)");
            }
            if (target.exists()) target.delete();
            if (!tmp.renameTo(target)) {
                throw new IllegalStateException("Не удалось сохранить файл " + target.getName());
            }
        } finally {
            conn.disconnect();
        }
    }

    private static HttpURLConnection openWithRedirects(String urlStr, int maxRedirects) throws Exception {
        String current = urlStr;
        for (int i = 0; i <= maxRedirects; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "GboardVoice/1.0");
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new IllegalStateException("Пустой редирект");
                current = new URL(new URL(current), loc).toString();
                continue;
            }
            return conn;
        }
        throw new IllegalStateException("Слишком много редиректов");
    }

    public static void deleteAllModels(Context ctx) {
        TinyAsrNative.unload();
        VoiceSettings.setTinyAsrRuitInstalledVersion(ctx, 0);
        deleteInDir(getPrivateDir(ctx));
        if (VoiceModelManager.hasAllFilesAccess()) {
            deleteInDir(getSharedDir());
            deleteTinyAsrFilesOnlyInDir(VoiceModelManager.getSharedDir());
        }
        invalidateFileCache();
    }

    private static void deleteTinyAsrFilesOnlyInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String name = f.getName().toLowerCase(java.util.Locale.US);
            if (name.endsWith(".tzf") || name.equals(VAD_FILE_NAME) || name.equals(LID_FILE_NAME)
                    || name.endsWith(".tzf.part") || name.endsWith(".onnx.part") || name.endsWith(".bin.part")) {
                f.delete();
            }
        }
    }

    private static void deleteInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String name = f.getName();
            if (name.endsWith(".tzf") || name.endsWith(".onnx") || name.equals(LID_FILE_NAME) || name.endsWith(".part")) {
                f.delete();
            }
        }
    }

    private static final class CountingInputStream extends FilterInputStream {
        long bytesRead = 0L;

        CountingInputStream(InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            int r = super.read();
            if (r >= 0) bytesRead++;
            return r;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int r = super.read(b, off, len);
            if (r > 0) bytesRead += r;
            return r;
        }
    }
}
