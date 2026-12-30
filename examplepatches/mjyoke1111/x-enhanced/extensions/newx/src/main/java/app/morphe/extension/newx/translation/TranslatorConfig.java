package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.settings.StringSetting;

public final class TranslatorConfig {
    public static final String GOOGLE_ID = "google";
    public static final String BING_ID = "bing";
    public static final String LINGVA_ID = "lingva";
    public static final String FXTWITTER_ID = "fxtwitter";

    private static final String PROVIDER_KEY = "newx.translation.provider";
    private static final String TARGET_LANGUAGE_KEY = "newx.translation.target_language";
    private static final String EXCLUDED_LANGUAGES_KEY = "newx.translation.excluded_languages";
    private static final String CUSTOM_PROVIDERS_KEY = "newx.translation.custom_providers";
    // Kept out of settings export so API keys never end up in a backup file.
    private static final String CUSTOM_PROVIDER_KEYS_KEY = "newx.translation.custom_provider_keys";
    private static final String[][] TARGET_LANGUAGES = {
            {"", "Device language"},
            {"af", "Afrikaans"},
            {"sq", "Albanian"},
            {"am", "Amharic"},
            {"ar", "Arabic"},
            {"hy", "Armenian"},
            {"as", "Assamese"},
            {"az", "Azerbaijani"},
            {"eu", "Basque"},
            {"be", "Belarusian"},
            {"bn", "Bengali"},
            {"bs", "Bosnian"},
            {"bg", "Bulgarian"},
            {"my", "Burmese (Myanmar)"},
            {"yue", "Cantonese"},
            {"ca", "Catalan"},
            {"ceb", "Cebuano"},
            {"zh-CN", "Chinese (Simplified)"},
            {"zh-TW", "Chinese (Traditional)"},
            {"hr", "Croatian"},
            {"cs", "Czech"},
            {"da", "Danish"},
            {"nl", "Dutch"},
            {"en", "English"},
            {"en-GB", "English (UK)"},
            {"eo", "Esperanto"},
            {"et", "Estonian"},
            {"tl", "Filipino (Tagalog)"},
            {"fi", "Finnish"},
            {"fr", "French"},
            {"fr-CA", "French (Canada)"},
            {"gl", "Galician"},
            {"ka", "Georgian"},
            {"de", "German"},
            {"el", "Greek"},
            {"gu", "Gujarati"},
            {"ht", "Haitian Creole"},
            {"ha", "Hausa"},
            {"he", "Hebrew"},
            {"hi", "Hindi"},
            {"hu", "Hungarian"},
            {"is", "Icelandic"},
            {"ig", "Igbo"},
            {"id", "Indonesian"},
            {"ga", "Irish"},
            {"it", "Italian"},
            {"ja", "Japanese"},
            {"jv", "Javanese"},
            {"kn", "Kannada"},
            {"kk", "Kazakh"},
            {"km", "Khmer"},
            {"rw", "Kinyarwanda"},
            {"ko", "Korean"},
            {"ku", "Kurdish (Kurmanji)"},
            {"ckb", "Kurdish (Sorani)"},
            {"ky", "Kyrgyz"},
            {"lo", "Lao"},
            {"la", "Latin"},
            {"lv", "Latvian"},
            {"lt", "Lithuanian"},
            {"lb", "Luxembourgish"},
            {"mk", "Macedonian"},
            {"mg", "Malagasy"},
            {"ms", "Malay"},
            {"ml", "Malayalam"},
            {"mt", "Maltese"},
            {"mi", "Maori"},
            {"mr", "Marathi"},
            {"mn", "Mongolian"},
            {"ne", "Nepali"},
            {"no", "Norwegian"},
            {"or", "Odia (Oriya)"},
            {"ps", "Pashto"},
            {"fa", "Persian (Farsi)"},
            {"pl", "Polish"},
            {"pt-BR", "Portuguese (Brazil)"},
            {"pt-PT", "Portuguese (Portugal)"},
            {"pa", "Punjabi"},
            {"ro", "Romanian"},
            {"ru", "Russian"},
            {"sm", "Samoan"},
            {"gd", "Scottish Gaelic"},
            {"sr", "Serbian"},
            {"sr-Latn", "Serbian (Latin)"},
            {"sn", "Shona"},
            {"sd", "Sindhi"},
            {"si", "Sinhala"},
            {"sk", "Slovak"},
            {"sl", "Slovenian"},
            {"so", "Somali"},
            {"es", "Spanish"},
            {"es-419", "Spanish (Latin America)"},
            {"su", "Sundanese"},
            {"sw", "Swahili"},
            {"sv", "Swedish"},
            {"tg", "Tajik"},
            {"ta", "Tamil"},
            {"tt", "Tatar"},
            {"te", "Telugu"},
            {"th", "Thai"},
            {"bo", "Tibetan"},
            {"ti", "Tigrinya"},
            {"tr", "Turkish"},
            {"tk", "Turkmen"},
            {"uk", "Ukrainian"},
            {"ur", "Urdu"},
            {"ug", "Uyghur"},
            {"uz", "Uzbek"},
            {"vi", "Vietnamese"},
            {"cy", "Welsh"},
            {"xh", "Xhosa"},
            {"yi", "Yiddish"},
            {"yo", "Yoruba"},
            {"zu", "Zulu"},
    };
    private static final Set<String> NON_TRANSLATABLE_LANGUAGES =
            new HashSet<>(Arrays.asList("und", "zxx", "qme", "qam", "qht", "qct", "qst", "art"));
    private static final Map<String, Set<Character.UnicodeScript>> LANGUAGE_SCRIPTS = buildLanguageScripts();

    public enum CustomType {
        OPENAI("OpenAI-compatible"),
        ANTHROPIC("Anthropic Claude"),
        GEMINI("Google Gemini"),
        DEEPL("DeepL"),
        DEEPLX("DeepLX"),
        LIBRETRANSLATE("LibreTranslate"),
        LINGVA("Lingva (self-hosted)");

        public final String label;

        CustomType(String label) {
            this.label = label;
        }
    }

    public static final class CustomProvider {
        public final String id;
        public final CustomType type;
        public final String name;
        public final String url;
        public final String model;
        public final String apiKey;
        public final String systemPrompt;

        public CustomProvider(String id, CustomType type, String name, String url, String model, String apiKey) {
            this(id, type, name, url, model, apiKey, "");
        }

        public CustomProvider(
                String id,
                CustomType type,
                String name,
                String url,
                String model,
                String apiKey,
                String systemPrompt
        ) {
            this.id = id;
            this.type = type;
            this.name = name;
            this.url = url;
            this.model = model;
            this.apiKey = apiKey;
            this.systemPrompt = systemPrompt == null ? "" : systemPrompt;
        }
    }

    private final Object cacheLock = new Object();
    private final StringSetting providerSetting = new StringSetting(PROVIDER_KEY, GOOGLE_ID);
    private final StringSetting targetLanguage = new StringSetting(TARGET_LANGUAGE_KEY, "");
    private final StringSetting excludedLanguagesSetting = new StringSetting(EXCLUDED_LANGUAGES_KEY, "");
    private final StringSetting customProvidersSetting = new StringSetting(CUSTOM_PROVIDERS_KEY, "");
    private final StringSetting customProviderKeysSetting =
            new StringSetting(CUSTOM_PROVIDER_KEYS_KEY, "", false, false);
    private final TranslationProvider google = new GoogleProvider();
    private final TranslationProvider bing = new BingProvider();
    private final TranslationProvider lingva = new LingvaProvider();
    private final TranslationProvider fxTwitter = new FxTwitterProvider();

    private String cachedProvidersJson;
    private String cachedKeysJson;
    private List<CustomProvider> cachedCustomProviders;
    private Map<String, CustomProvider> cachedCustomProvidersById;
    private String cachedExcludedRaw;
    private Set<String> cachedExcludedLanguages;

    private TranslatorConfig() {
    }

    public static TranslatorConfig shared() {
        return Holder.INSTANCE;
    }

    public List<TranslationProvider> providers() {
        List<TranslationProvider> providers = new ArrayList<>();
        providers.add(google);
        providers.add(bing);
        providers.add(lingva);
        providers.add(fxTwitter);
        for (CustomProvider custom : customProviders()) {
            providers.add(providerFor(custom));
        }
        return providers;
    }

    public TranslationProvider byId(String id) {
        if (id == null) return null;
        if (GOOGLE_ID.equals(id)) return google;
        if (BING_ID.equals(id)) return bing;
        if (LINGVA_ID.equals(id)) return lingva;
        if (FXTWITTER_ID.equals(id)) return fxTwitter;
        CustomProvider custom = customProvider(id);
        return custom == null ? null : providerFor(custom);
    }

    public TranslationProvider selected() {
        TranslationProvider provider = byId(selectedId());
        return provider == null ? google : provider;
    }

    public String selectedId() {
        return providerSetting.get();
    }

    public void select(String providerId) {
        if (Objects.equals(providerId, providerSetting.get())) return;
        providerSetting.save(providerId);
        TranslationCache.clear();
    }

    public List<CustomProvider> customProviders() {
        String serialized = customProvidersSetting.get();
        String keysSerialized = customProviderKeysSetting.get();
        synchronized (cacheLock) {
            if (cachedCustomProviders != null
                    && Objects.equals(serialized, cachedProvidersJson)
                    && Objects.equals(keysSerialized, cachedKeysJson)) {
                return cachedCustomProviders;
            }
            List<CustomProvider> parsed = parseCustomProviders(serialized, keysSerialized);
            Map<String, CustomProvider> byId = new HashMap<>(parsed.size());
            for (CustomProvider provider : parsed) {
                byId.put(provider.id, provider);
            }
            cachedProvidersJson = serialized;
            cachedKeysJson = keysSerialized;
            cachedCustomProviders = Collections.unmodifiableList(parsed);
            cachedCustomProvidersById = Collections.unmodifiableMap(byId);
            return cachedCustomProviders;
        }
    }

    public CustomProvider customProvider(String id) {
        if (id == null) return null;
        customProviders();
        synchronized (cacheLock) {
            return cachedCustomProvidersById == null ? null : cachedCustomProvidersById.get(id);
        }
    }

    static boolean usesLlmFields(CustomType type) {
        return type == CustomType.OPENAI
                || type == CustomType.ANTHROPIC
                || type == CustomType.GEMINI;
    }

    public static String normalizeCustomUrl(CustomType type, String url) {
        String cleanUrl = stripTrailingSlashes(clean(url));
        if (type == null) return cleanUrl;
        String lower = cleanUrl.toLowerCase(Locale.ROOT);
        switch (type) {
            case OPENAI:
                return stripTrailingSuffix(cleanUrl, lower, "/chat/completions");
            case ANTHROPIC:
                return stripTrailingSuffix(cleanUrl, lower, "/v1/messages", "/messages", "/v1");
            case GEMINI:
                int modelsIndex = lower.indexOf("/v1beta/models");
                if (modelsIndex >= 0) {
                    return stripTrailingSlashes(cleanUrl.substring(0, modelsIndex));
                }
                return stripTrailingSuffix(cleanUrl, lower, "/v1beta", "/models");
            case LIBRETRANSLATE:
                return stripTrailingSuffix(cleanUrl, lower, "/translate");
            case LINGVA:
                return stripTrailingSuffix(cleanUrl, lower, "/api/v1");
            default:
                return cleanUrl;
        }
    }

    private static String stripTrailingSlashes(String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        return end == value.length() ? value : value.substring(0, end);
    }

    private static String stripTrailingSuffix(String value, String lower, String... suffixes) {
        for (String suffix : suffixes) {
            if (lower.endsWith(suffix)) {
                return stripTrailingSlashes(value.substring(0, value.length() - suffix.length()));
            }
        }
        return value;
    }

    public static boolean isLocalUrl(String url) {
        if (url == null || url.trim().isEmpty()) return false;
        try {
            String host = URI.create(url.trim()).getHost();
            if (host == null || host.isEmpty()) return false;
            String lower = host.toLowerCase(Locale.ROOT);
            return "localhost".equals(lower)
                    || "127.0.0.1".equals(lower)
                    || "::1".equals(lower)
                    || "[::1]".equals(lower)
                    || lower.endsWith(".local")
                    || lower.startsWith("10.")
                    || lower.startsWith("192.168.")
                    || isPrivate172(lower);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static boolean isPrivate172(String host) {
        if (!host.startsWith("172.")) return false;
        int dot = host.indexOf('.', 4);
        if (dot <= 4) return false;
        try {
            int second = Integer.parseInt(host.substring(4, dot));
            return second >= 16 && second <= 31;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    public static CustomProvider validateCustom(
            String idOrNull,
            CustomType type,
            String name,
            String url,
            String model,
            String apiKey
    ) {
        return validateCustom(idOrNull, type, name, url, model, apiKey, "");
    }

    public static CustomProvider validateCustom(
            String idOrNull,
            CustomType type,
            String name,
            String url,
            String model,
            String apiKey,
            String systemPrompt
    ) {
        if (type == null) throw new IllegalArgumentException("Choose a translator type");
        String cleanName = clean(name);
        String cleanUrl = normalizeCustomUrl(type, url);
        String cleanModel = clean(model);
        String cleanKey = clean(apiKey);
        String cleanPrompt = clean(systemPrompt);
        if (cleanName.isEmpty()) throw new IllegalArgumentException("Enter a name");
        if (type != CustomType.DEEPL && !cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            throw new IllegalArgumentException("Enter a valid URL");
        }
        boolean usesLlm = usesLlmFields(type);
        if (usesLlm && cleanModel.isEmpty()) throw new IllegalArgumentException("Enter a model");
        if (type == CustomType.DEEPL && cleanKey.isEmpty()) {
            throw new IllegalArgumentException("Enter an API key");
        }
        if ((type == CustomType.ANTHROPIC || type == CustomType.GEMINI)
                && cleanKey.isEmpty()
                && !isLocalUrl(cleanUrl)) {
            throw new IllegalArgumentException("Enter an API key");
        }

        return new CustomProvider(
                idOrNull == null ? UUID.randomUUID().toString() : idOrNull,
                type,
                cleanName,
                type == CustomType.DEEPL ? "" : cleanUrl,
                usesLlm ? cleanModel : "",
                cleanKey,
                usesLlm ? cleanPrompt : ""
        );
    }

    public CustomProvider saveCustom(
            String idOrNull,
            CustomType type,
            String name,
            String url,
            String model,
            String apiKey
    ) {
        return saveCustom(idOrNull, type, name, url, model, apiKey, "");
    }

    public CustomProvider saveCustom(
            String idOrNull,
            CustomType type,
            String name,
            String url,
            String model,
            String apiKey,
            String systemPrompt
    ) {
        CustomProvider saved = validateCustom(idOrNull, type, name, url, model, apiKey, systemPrompt);

        List<CustomProvider> providers = new ArrayList<>(customProviders());
        int index = indexOf(providers, saved.id);
        if (index < 0) {
            providers.add(saved);
        } else {
            providers.set(index, saved);
        }
        writeCustomProviders(providers);

        Map<String, String> keys = readKeys(customProviderKeysSetting.get());
        if (saved.apiKey.isEmpty()) {
            keys.remove(saved.id);
        } else {
            keys.put(saved.id, saved.apiKey);
        }
        writeKeys(keys);
        invalidateProviderCache();
        TranslationCache.clear();
        return saved;
    }

    public void removeCustom(String id) {
        List<CustomProvider> providers = new ArrayList<>(customProviders());
        providers.removeIf(provider -> provider.id.equals(id));
        writeCustomProviders(providers);

        Map<String, String> keys = readKeys(customProviderKeysSetting.get());
        keys.remove(id);
        writeKeys(keys);
        invalidateProviderCache();

        if (selectedId().equals(id)) {
            providerSetting.save(GOOGLE_ID);
        }
        TranslationCache.clear();
    }

    private void invalidateProviderCache() {
        synchronized (cacheLock) {
            cachedProvidersJson = null;
            cachedKeysJson = null;
            cachedCustomProviders = null;
            cachedCustomProvidersById = null;
        }
    }

    public String targetLanguageSetting() {
        return targetLanguage.get();
    }

    public void setTargetLanguage(String languageTag) {
        String next = languageTag == null ? "" : languageTag;
        if (next.equals(targetLanguage.get())) return;
        targetLanguage.save(next);
        TranslationCache.clear();
    }

    public Set<String> excludedLanguages() {
        String raw = excludedLanguagesSetting.get();
        synchronized (cacheLock) {
            if (cachedExcludedLanguages != null && Objects.equals(raw, cachedExcludedRaw)) {
                return cachedExcludedLanguages;
            }
            Set<String> parsed = parseExcludedLanguages(raw);
            cachedExcludedRaw = raw;
            cachedExcludedLanguages = parsed;
            return parsed;
        }
    }

    public void setExcludedLanguages(Collection<String> tags) {
        TreeSet<String> normalized = new TreeSet<>();
        if (tags != null) {
            for (String tag : tags) {
                String cleanTag = normalizeLanguage(tag);
                if (cleanTag != null) normalized.add(cleanTag);
            }
        }
        String serialized = String.join(",", normalized);
        if (serialized.equals(excludedLanguagesSetting.get())) return;
        excludedLanguagesSetting.save(serialized);
        synchronized (cacheLock) {
            cachedExcludedRaw = serialized;
            cachedExcludedLanguages = Collections.unmodifiableSet(new LinkedHashSet<>(normalized));
        }
        TranslationCache.clear();
    }

    public boolean isLanguageExcluded(String languageTag) {
        return isLanguageExcluded(languageTag, excludedLanguages());
    }

    static Set<String> parseExcludedLanguages(String raw) {
        if (raw == null || raw.trim().isEmpty()) return Collections.emptySet();
        Set<String> result = new LinkedHashSet<>();
        int start = 0;
        int len = raw.length();
        while (start <= len) {
            int comma = raw.indexOf(',', start);
            int end = comma < 0 ? len : comma;
            String normalized = normalizeLanguage(raw.substring(start, end));
            if (normalized != null) result.add(normalized);
            if (comma < 0) break;
            start = comma + 1;
        }
        return Collections.unmodifiableSet(result);
    }

    static boolean isLanguageExcluded(String languageTag, Set<String> excluded) {
        if (languageTag == null || excluded == null || excluded.isEmpty()) return false;
        for (String tag : excluded) {
            if (sameTranslationLanguage(languageTag, tag)) return true;
        }
        return false;
    }

    /** Human-readable label for a preset or custom BCP-47 language tag. */
    public static String displayLanguageName(String tag) {
        if (tag == null || tag.isEmpty()) return TARGET_LANGUAGES[0][1];
        for (String[] choice : TARGET_LANGUAGES) {
            if (choice[0].equalsIgnoreCase(tag)) return choice[1];
        }
        Locale locale = Locale.forLanguageTag(tag);
        String display = locale.getDisplayName(Locale.getDefault());
        if (display == null || display.isEmpty() || display.equalsIgnoreCase(tag)) {
            display = locale.getDisplayLanguage(Locale.getDefault());
        }
        if (display == null || display.isEmpty() || display.equalsIgnoreCase(tag)) {
            return tag;
        }
        return display + " (" + tag + ")";
    }

    public String resolvedTargetLanguage() {
        String setting = targetLanguage.get();
        return setting.isEmpty() ? Locale.getDefault().toLanguageTag() : setting;
    }

    public static List<String[]> targetLanguageChoices() {
        return new ArrayList<>(Arrays.asList(TARGET_LANGUAGES));
    }

    public static List<String[]> selectableLanguages() {
        List<String[]> choices = new ArrayList<>(TARGET_LANGUAGES.length - 1);
        for (int index = 1; index < TARGET_LANGUAGES.length; index++) {
            choices.add(TARGET_LANGUAGES[index]);
        }
        return choices;
    }

    public static TranslationProvider providerFor(CustomProvider provider) {
        switch (provider.type) {
            case OPENAI:
                return new OpenAiCompatibleProvider(provider);
            case ANTHROPIC:
                return new AnthropicProvider(provider);
            case GEMINI:
                return new GeminiProvider(provider);
            case DEEPL:
                return new DeepLProvider(provider);
            case DEEPLX:
                return new DeepLxProvider(provider);
            case LIBRETRANSLATE:
                return new LibreTranslateProvider(provider);
            case LINGVA:
                return new LingvaProvider(provider);
            default:
                throw new IllegalArgumentException("Unknown translation provider type");
        }
    }

    /**
     * Lowercase canonical BCP-47 primary language subtag, such as "pt" for "pt-BR" and "id" for
     * legacy Android API 29-34 "in" (as well as "he" for "iw" and "yi" for "ji").
     */
    static String primaryLanguage(String languageTag) {
        if (languageTag == null || languageTag.trim().isEmpty()) return "";
        String normalized = languageTag.trim().replace('_', '-');
        String tag = Locale.forLanguageTag(normalized).toLanguageTag();
        if (tag == null || tag.isEmpty() || "und".equals(tag)) return "";
        int dash = tag.indexOf('-');
        String primary = (dash < 0 ? tag : tag.substring(0, dash)).toLowerCase(Locale.ROOT);
        return canonicalizePrimaryCode(primary);
    }

    private static String canonicalizePrimaryCode(String code) {
        if ("in".equals(code)) return "id";
        if ("iw".equals(code)) return "he";
        if ("ji".equals(code)) return "yi";
        return code;
    }

    /**
     * True when source and target are the same language for auto-translate purposes. Regional
     * variants such as en/en-AU and pt/pt-BR count as the same language, while simplified and
     * traditional Chinese (including zh-CN vs zh-TW) remain distinct so they still translate.
     */
    static boolean sameTranslationLanguage(String source, String target) {
        String normalizedSource = normalizeLanguage(source);
        String normalizedTarget = normalizeLanguage(target);
        if (normalizedSource == null || normalizedTarget == null) return false;
        String srcLang = primaryLanguage(normalizedSource);
        String dstLang = primaryLanguage(normalizedTarget);
        if (srcLang.isEmpty() || !srcLang.equals(dstLang)) return false;
        if (!"zh".equals(srcLang)) return true;
        Locale src = Locale.forLanguageTag(normalizedSource);
        Locale dst = Locale.forLanguageTag(normalizedTarget);
        String srcScript = src.getScript();
        String dstScript = dst.getScript();
        String srcCountry = src.getCountry();
        String dstCountry = dst.getCountry();
        if (!srcScript.isEmpty() || !dstScript.isEmpty()
                || !srcCountry.isEmpty() || !dstCountry.isEmpty()) {
            if (srcScript.isEmpty()) srcScript = chineseScript(srcCountry);
            if (dstScript.isEmpty()) dstScript = chineseScript(dstCountry);
            return srcScript.equals(dstScript);
        }
        return true;
    }

    private static String chineseScript(String country) {
        if ("TW".equalsIgnoreCase(country) || "HK".equalsIgnoreCase(country)
                || "MO".equalsIgnoreCase(country)) return "Hant";
        return "Hans";
    }

    /** BCP-47 tag for a language reported by a provider, or null when it is missing or unknown. */
    static String normalizeLanguage(String language) {
        if (language == null || language.trim().isEmpty()) return null;
        String normalized = language.trim().replace('_', '-');
        Locale locale = Locale.forLanguageTag(normalized);
        String languageTag = locale.toLanguageTag();
        if (languageTag == null || languageTag.isEmpty() || "und".equals(languageTag)) return null;
        int dash = languageTag.indexOf('-');
        String primary = (dash < 0 ? languageTag : languageTag.substring(0, dash)).toLowerCase(Locale.ROOT);
        String canonicalPrimary = canonicalizePrimaryCode(primary);
        if (canonicalPrimary.isEmpty() || NON_TRANSLATABLE_LANGUAGES.contains(canonicalPrimary)) return null;
        if (!canonicalPrimary.equals(primary)) {
            languageTag = dash < 0 ? canonicalPrimary : canonicalPrimary + languageTag.substring(dash);
        }
        return languageTag;
    }

    /**
     * Fallback script detector for posts whose reported language is missing/und/qst. Returns true
     * when the dominant Unicode script clearly differs from the target language's script (and does
     * not match an excluded language's script).
     */
    static boolean hasDistinctForeignScript(String text, String targetLanguage) {
        return hasDistinctForeignScript(text, targetLanguage, Collections.emptySet());
    }

    static boolean hasDistinctForeignScript(
            String text,
            String targetLanguage,
            Set<String> excludedLanguages
    ) {
        if (text == null || text.trim().isEmpty() || targetLanguage == null) return false;
        Map<Character.UnicodeScript, Integer> counts = new EnumMap<>(Character.UnicodeScript.class);
        int total = 0;
        for (int index = 0; index < text.length(); ) {
            int skipEnd = nonContentTokenEnd(text, index);
            if (skipEnd > index) {
                index = skipEnd;
                continue;
            }
            int codePoint = text.codePointAt(index);
            index += Character.charCount(codePoint);
            Character.UnicodeScript script = Character.UnicodeScript.of(codePoint);
            if (script == Character.UnicodeScript.COMMON
                    || script == Character.UnicodeScript.INHERITED
                    || script == Character.UnicodeScript.UNKNOWN) {
                continue;
            }
            counts.put(script, counts.getOrDefault(script, 0) + 1);
            total++;
        }
        if (total == 0) return false;

        boolean hasJapaneseKana = counts.containsKey(Character.UnicodeScript.HIRAGANA)
                || counts.containsKey(Character.UnicodeScript.KATAKANA);

        String targetPrimary = primaryLanguage(targetLanguage);
        Set<Character.UnicodeScript> targetScripts = scriptsForLanguage(targetLanguage);
        if (targetScripts == null) return false;

        // Japanese text containing Hiragana/Katakana is distinct from Chinese even if Han dominates.
        if (("zh".equals(targetPrimary) || "yue".equals(targetPrimary))
                && hasJapaneseKana
                && !isJapaneseExcluded(excludedLanguages)) {
            return true;
        }

        Set<Character.UnicodeScript> excludedScripts = EnumSet.noneOf(Character.UnicodeScript.class);
        if (excludedLanguages != null && !excludedLanguages.isEmpty()) {
            for (String excluded : excludedLanguages) {
                String excludedPrimary = primaryLanguage(excluded);
                // Do not let an excluded Chinese language suppress Japanese kana text.
                if (("zh".equals(excludedPrimary) || "yue".equals(excludedPrimary)) && hasJapaneseKana) continue;
                // Do not let an excluded Japanese language suppress pure-Han Chinese text with no kana.
                if ("ja".equals(excludedPrimary) && !hasJapaneseKana) continue;
                Set<Character.UnicodeScript> scripts = scriptsForLanguage(excluded);
                if (scripts != null) {
                    excludedScripts.addAll(scripts);
                }
            }
        }

        int foreignRawChars = 0;
        long totalWeight = 0L;
        long targetWeight = 0L;
        long foreignWeight = 0L;
        long excludedWeight = 0L;
        for (Map.Entry<Character.UnicodeScript, Integer> entry : counts.entrySet()) {
            Character.UnicodeScript script = entry.getKey();
            int count = entry.getValue();
            long weighted = count * (long) scriptSemanticWeight(script);
            totalWeight += weighted;
            if (targetScripts.contains(script)) {
                targetWeight += weighted;
            } else if (!excludedScripts.contains(script)) {
                foreignRawChars += count;
                foreignWeight += weighted;
            } else {
                excludedWeight += weighted;
            }
        }

        return foreignRawChars >= 2
                && (foreignWeight * 4L >= totalWeight
                || (excludedWeight == 0L && foreignWeight >= targetWeight));
    }

    static int scriptSemanticWeight(Character.UnicodeScript script) {
        if (script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA
                || script == Character.UnicodeScript.HANGUL) {
            return 3;
        }
        return 1;
    }

    static Set<Character.UnicodeScript> scriptsForLanguage(String languageTag) {
        if (languageTag == null || languageTag.trim().isEmpty()) return null;
        Locale locale = Locale.forLanguageTag(languageTag.trim().replace('_', '-'));
        String script = locale.getScript();
        if ("Latn".equalsIgnoreCase(script)) return EnumSet.of(Character.UnicodeScript.LATIN);
        if ("Cyrl".equalsIgnoreCase(script)) return EnumSet.of(Character.UnicodeScript.CYRILLIC);
        if ("Arab".equalsIgnoreCase(script)) return EnumSet.of(Character.UnicodeScript.ARABIC);
        if ("Hans".equalsIgnoreCase(script) || "Hant".equalsIgnoreCase(script)) {
            return EnumSet.of(Character.UnicodeScript.HAN);
        }
        String primary = primaryLanguage(languageTag);
        return primary.isEmpty() ? null : LANGUAGE_SCRIPTS.get(primary);
    }

    private static boolean isJapaneseExcluded(Set<String> excludedLanguages) {
        if (excludedLanguages == null || excludedLanguages.isEmpty()) return false;
        for (String excluded : excludedLanguages) {
            if ("ja".equals(primaryLanguage(excluded))) return true;
        }
        return false;
    }

    private static Map<String, Set<Character.UnicodeScript>> buildLanguageScripts() {
        Map<String, Set<Character.UnicodeScript>> map = new HashMap<>();
        Set<Character.UnicodeScript> latin = EnumSet.of(Character.UnicodeScript.LATIN);
        for (String lang : Arrays.asList(
                "en", "es", "fr", "de", "it", "pt", "nl", "pl", "tr", "vi", "id", "ms", "tl", "fil",
                "sv", "da", "no", "nb", "nn", "fi", "cs", "sk", "hu", "ro", "hr", "sl", "ca", "eu",
                "gl", "sq", "et", "lv", "lt", "is", "ga", "cy", "af", "sw", "la", "az", "uz", "ht",
                "bs", "ceb", "eo", "gd", "ha", "haw", "hmn", "ig", "jv", "ku", "lb", "mg", "mi",
                "mt", "ny", "rw", "sm", "sn", "so", "st", "su", "tk", "xh", "yo", "zu", "fy", "co",
                "qu", "gn", "ay", "fo", "oc", "om", "ln", "lg", "ak", "ee", "ts", "bm", "ilo"
        )) {
            map.put(lang, latin);
        }
        Set<Character.UnicodeScript> cyrillic = EnumSet.of(Character.UnicodeScript.CYRILLIC);
        for (String lang : Arrays.asList("ru", "uk", "bg", "sr", "be", "mk", "kk", "ky", "mn", "tg", "tt")) {
            map.put(lang, cyrillic);
        }
        Set<Character.UnicodeScript> arabic = EnumSet.of(Character.UnicodeScript.ARABIC);
        for (String lang : Arrays.asList("ar", "fa", "ur", "ps", "sd", "ug", "ckb")) {
            map.put(lang, arabic);
        }
        Set<Character.UnicodeScript> devanagari = EnumSet.of(Character.UnicodeScript.DEVANAGARI);
        for (String lang : Arrays.asList("hi", "mr", "ne", "sa", "bho", "mai", "doi", "gom")) {
            map.put(lang, devanagari);
        }
        map.put("ja", EnumSet.of(
                Character.UnicodeScript.HIRAGANA,
                Character.UnicodeScript.KATAKANA,
                Character.UnicodeScript.HAN
        ));
        map.put("zh", EnumSet.of(Character.UnicodeScript.HAN));
        map.put("yue", EnumSet.of(Character.UnicodeScript.HAN));
        map.put("ko", EnumSet.of(Character.UnicodeScript.HANGUL));
        map.put("th", EnumSet.of(Character.UnicodeScript.THAI));
        map.put("el", EnumSet.of(Character.UnicodeScript.GREEK));
        map.put("he", EnumSet.of(Character.UnicodeScript.HEBREW));
        map.put("yi", EnumSet.of(Character.UnicodeScript.HEBREW));
        map.put("bn", EnumSet.of(Character.UnicodeScript.BENGALI));
        map.put("as", EnumSet.of(Character.UnicodeScript.BENGALI));
        map.put("ta", EnumSet.of(Character.UnicodeScript.TAMIL));
        map.put("te", EnumSet.of(Character.UnicodeScript.TELUGU));
        map.put("kn", EnumSet.of(Character.UnicodeScript.KANNADA));
        map.put("ml", EnumSet.of(Character.UnicodeScript.MALAYALAM));
        map.put("gu", EnumSet.of(Character.UnicodeScript.GUJARATI));
        map.put("pa", EnumSet.of(Character.UnicodeScript.GURMUKHI));
        map.put("or", EnumSet.of(Character.UnicodeScript.ORIYA));
        map.put("ka", EnumSet.of(Character.UnicodeScript.GEORGIAN));
        map.put("hy", EnumSet.of(Character.UnicodeScript.ARMENIAN));
        map.put("my", EnumSet.of(Character.UnicodeScript.MYANMAR));
        map.put("km", EnumSet.of(Character.UnicodeScript.KHMER));
        map.put("lo", EnumSet.of(Character.UnicodeScript.LAO));
        map.put("si", EnumSet.of(Character.UnicodeScript.SINHALA));
        map.put("am", EnumSet.of(Character.UnicodeScript.ETHIOPIC));
        map.put("ti", EnumSet.of(Character.UnicodeScript.ETHIOPIC));
        map.put("bo", EnumSet.of(Character.UnicodeScript.TIBETAN));
        map.put("dz", EnumSet.of(Character.UnicodeScript.TIBETAN));
        map.put("dv", EnumSet.of(Character.UnicodeScript.THAANA));
        return Collections.unmodifiableMap(map);
    }

    private List<CustomProvider> parseCustomProviders(String serialized, String keysSerialized) {
        List<CustomProvider> providers = new ArrayList<>();
        if (serialized == null || serialized.isEmpty()) return providers;

        Map<String, String> keys = readKeys(keysSerialized);
        try {
            JSONArray array = new JSONArray(serialized);
            for (int index = 0; index < array.length(); index++) {
                JSONObject value = array.getJSONObject(index);
                String id = value.getString("id");
                CustomType type = CustomType.valueOf(value.getString("type"));
                providers.add(new CustomProvider(
                        id,
                        type,
                        value.getString("name"),
                        normalizeCustomUrl(type, TranslationHttp.optNonNullString(value, "url", "")),
                        TranslationHttp.optNonNullString(value, "model", ""),
                        keys.getOrDefault(id, ""),
                        TranslationHttp.optNonNullString(value, "systemPrompt", "")
                ));
            }
        } catch (JSONException | IllegalArgumentException exception) {
            NewXLogger.printException(() -> "Failed to read NewX translation providers", exception);
            return new ArrayList<>();
        }
        return providers;
    }

    private static Map<String, String> readKeys(String serialized) {
        Map<String, String> keys = new HashMap<>();
        if (serialized == null || serialized.isEmpty()) return keys;
        try {
            JSONObject object = new JSONObject(serialized);
            Iterator<String> names = object.keys();
            while (names.hasNext()) {
                String name = names.next();
                keys.put(name, TranslationHttp.optNonNullString(object, name, ""));
            }
        } catch (JSONException exception) {
            // The JSON parser echoes its input in error messages, so the keys must not be logged.
            NewXLogger.printException(() -> "Failed to read NewX translation API keys");
        }
        return keys;
    }

    private void writeKeys(Map<String, String> keys) {
        customProviderKeysSetting.save(new JSONObject(keys).toString());
    }

    private void writeCustomProviders(List<CustomProvider> providers) {
        JSONArray array = new JSONArray();
        try {
            for (CustomProvider provider : providers) {
                JSONObject item = new JSONObject()
                        .put("id", provider.id)
                        .put("type", provider.type.name())
                        .put("name", provider.name)
                        .put("url", provider.url)
                        .put("model", provider.model);
                if (provider.systemPrompt != null && !provider.systemPrompt.isEmpty()) {
                    item.put("systemPrompt", provider.systemPrompt);
                }
                array.put(item);
            }
        } catch (JSONException exception) {
            throw new IllegalStateException("Could not save translation providers", exception);
        }
        customProvidersSetting.save(array.toString());
    }

    private static int indexOf(List<CustomProvider> providers, String id) {
        for (int index = 0; index < providers.size(); index++) {
            if (providers.get(index).id.equals(id)) return index;
        }
        return -1;
    }

    static int nonContentTokenEnd(String text, int index) {
        int len = text.length();
        char ch = text.charAt(index);
        if (ch == 'h') {
            int afterScheme = -1;
            if (text.startsWith("https://", index)) {
                afterScheme = index + 8;
            } else if (text.startsWith("http://", index)) {
                afterScheme = index + 7;
            }
            if (afterScheme > 0 && afterScheme < len && !isRegexSpace(text.charAt(afterScheme))) {
                int end = afterScheme + 1;
                while (end < len && !isRegexSpace(text.charAt(end))) {
                    end++;
                }
                return end;
            }
        } else if (ch == '@') {
            int end = index + 1;
            if (end < len && isMentionChar(text.charAt(end))) {
                end++;
                while (end < len && isMentionChar(text.charAt(end))) {
                    end++;
                }
                return end;
            }
        }
        return -1;
    }

    static boolean isRegexSpace(char ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\u000B' || ch == '\f' || ch == '\r';
    }

    private static boolean isMentionChar(char ch) {
        return (ch >= 'A' && ch <= 'Z')
                || (ch >= 'a' && ch <= 'z')
                || (ch >= '0' && ch <= '9')
                || ch == '_';
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static final class Holder {
        private static final TranslatorConfig INSTANCE = new TranslatorConfig();
    }
}
