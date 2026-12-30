package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Locale;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Optional Bring-Your-Own-Key (BYOK) LLM client for Gboard Writing Tools V2 ("AI Write").
 *
 * <p>Supports Google Gemini ({@code generateContent}) and any OpenAI-compatible chat-completions
 * endpoint (OpenAI, OpenRouter, Groq, DeepSeek, local Ollama, etc.) using only Android's built-in
 * {@link HttpURLConnection} and {@link JSONObject}. Runs inside Gboard's native Writing Tools V2
 * UI for both "Describe your edit" (including multi-turn follow-ups) and main-panel Saved Prompts,
 * without Google's ~256-token {@code composer_stylization_base} output cap.</p>
 */
public final class RamblerWritingToolsByokClient {
    private static final String TAG = "RamblerEnhancements";

    public static final String PROVIDER_GEMINI = "gemini";
    public static final String PROVIDER_OPENAI = "openai";

    public static final String GROQ_BASE_URL = "https://api.groq.com/openai/v1";
    public static final String GROQ_DEFAULT_MODEL = "qwen/qwen3.8-27b";
    public static final String GROQ_API_KEY_URL = "https://console.groq.com/keys";

    public static final String DEFAULT_GEMINI_BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta";
    public static final String DEFAULT_GEMINI_MODEL = "gemini-3.5-flash-lite";
    public static final String GEMINI_API_KEY_URL = "https://aistudio.google.com/apikey";

    public static final String OPENROUTER_BASE_URL = "https://openrouter.ai/api/v1";
    public static final String OPENROUTER_DEFAULT_MODEL = "openrouter/free";
    public static final String OPENROUTER_API_KEY_URL = "https://openrouter.ai/settings/keys";

    public static final String DEFAULT_OPENAI_BASE_URL = "https://api.openai.com/v1";
    public static final String DEFAULT_OPENAI_MODEL = "gpt-6-luna";
    public static final String OPENAI_API_KEY_URL = "https://platform.openai.com/api-keys";

    public static final String DEFAULT_PROVIDER = PROVIDER_OPENAI;
    public static final String DEFAULT_BASE_URL = GROQ_BASE_URL;
    public static final String DEFAULT_MODEL = GROQ_DEFAULT_MODEL;

    public static final String PRESET_ID_GROQ = "groq";
    public static final String PRESET_ID_GEMINI = "gemini";
    public static final String PRESET_ID_OPENROUTER = "openrouter";
    public static final String PRESET_ID_OPENAI = "openai";
    public static final String PRESET_ID_CUSTOM = "custom";

    public static final String PREF_KEY_BYOK_ENABLED = "pref_rambler_ai_write_byok_enabled_v1";
    public static final String PREF_KEY_BYOK_PROVIDER = "pref_rambler_ai_write_byok_provider_v1";
    public static final String PREF_KEY_BYOK_BACKUP = "pref_rambler_ai_write_byok_backup_v1";
    public static final String PREF_KEY_BYOK_BACKUP_MODEL =
            "pref_rambler_ai_write_byok_backup_model_v1";
    public static final String PREF_KEY_BYOK_API_KEY = "pref_rambler_ai_write_byok_api_key_v1";
    public static final String PREF_KEY_BYOK_API_KEY_PREFIX = "pref_rambler_ai_write_byok_key_v1_";
    public static final String PREF_KEY_BYOK_BASE_URL = "pref_rambler_ai_write_byok_base_url_v1";
    public static final String PREF_KEY_BYOK_MODEL = "pref_rambler_ai_write_byok_model_v1";
    public static final String PREF_KEY_BYOK_FALLBACK = "pref_rambler_ai_write_byok_fallback_v1";

    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 18000;
    private static final int MAX_OUTPUT_TOKENS = 2048;

    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String KEYSTORE_ALIAS = "rambler_byok_aes_key_v1";
    static final String ENCRYPTED_KEY_PREFIX = "enc_v1:";
    private static final String AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;

    private static final String SYSTEM_PROMPT =
            "You are a writing assistant inside a mobile keyboard. Follow the user's instruction "
                    + "accurately to write, edit, rephrase, summarize, format, or translate the "
                    + "provided draft. Return ONLY the final text with no preamble, explanation, "
                    + "surrounding quotation marks, or markdown code fences. Preserve the original "
                    + "meaning and facts unless the instruction asks to change them. If asked to "
                    + "translate or write in another language, write the entire output in that "
                    + "target language.";

    public static final class Preset {
        public final String id;
        public final String label;
        public final String provider;
        public final String baseUrl;
        public final String model;
        public final String apiKeyUrl;
        public final String apiKeyButtonLabel;
        final int labelResId;
        final int apiKeyButtonLabelResId;

        Preset(
                String id,
                String label,
                String provider,
                String baseUrl,
                String model,
                String apiKeyUrl,
                String apiKeyButtonLabel,
                int labelResId,
                int apiKeyButtonLabelResId) {
            this.id = id;
            this.label = label;
            this.provider = provider;
            this.baseUrl = baseUrl;
            this.model = model;
            this.apiKeyUrl = apiKeyUrl;
            this.apiKeyButtonLabel = apiKeyButtonLabel;
            this.labelResId = labelResId;
            this.apiKeyButtonLabelResId = apiKeyButtonLabelResId;
        }

        public String displayLabel(Context context) {
            return RamblerText.get(context, labelResId);
        }

        public String displayApiKeyButtonLabel(Context context) {
            return RamblerText.get(context, apiKeyButtonLabelResId);
        }
    }

    public static final Preset[] PRESETS = new Preset[]{
            new Preset(
                    PRESET_ID_GROQ,
                    "Groq (Free \u00b7 Default)",
                    PROVIDER_OPENAI,
                    GROQ_BASE_URL,
                    GROQ_DEFAULT_MODEL,
                    GROQ_API_KEY_URL,
                    "Get free Groq API key \u2197",
                    R.string.rambler_wt_byok_preset_groq,
                    R.string.rambler_wt_byok_get_key_groq),
            new Preset(
                    PRESET_ID_GEMINI,
                    "Gemini (Free)",
                    PROVIDER_GEMINI,
                    DEFAULT_GEMINI_BASE_URL,
                    DEFAULT_GEMINI_MODEL,
                    GEMINI_API_KEY_URL,
                    "Get free Gemini API key \u2197",
                    R.string.rambler_wt_byok_preset_gemini,
                    R.string.rambler_wt_byok_get_key_gemini),
            new Preset(
                    PRESET_ID_OPENROUTER,
                    "OpenRouter (Free)",
                    PROVIDER_OPENAI,
                    OPENROUTER_BASE_URL,
                    OPENROUTER_DEFAULT_MODEL,
                    OPENROUTER_API_KEY_URL,
                    "Get free OpenRouter API key \u2197",
                    R.string.rambler_wt_byok_preset_openrouter,
                    R.string.rambler_wt_byok_get_key_openrouter),
            new Preset(
                    PRESET_ID_OPENAI,
                    "OpenAI",
                    PROVIDER_OPENAI,
                    DEFAULT_OPENAI_BASE_URL,
                    DEFAULT_OPENAI_MODEL,
                    OPENAI_API_KEY_URL,
                    "Get OpenAI API key \u2197",
                    R.string.rambler_wt_byok_preset_openai,
                    R.string.rambler_wt_byok_get_key_openai),
    };

    public static final class Config {
        public final boolean enabled;
        public final String provider;
        public final String apiKey;
        public final String baseUrl;
        public final String model;
        public final boolean fallbackToGboard;
        /** Second service to try when this one is unavailable; null when not set up. */
        public final Config backup;

        public Config(
                boolean enabled,
                String provider,
                String apiKey,
                String baseUrl,
                String model,
                boolean fallbackToGboard) {
            this(enabled, provider, apiKey, baseUrl, model, fallbackToGboard, null);
        }

        private Config(
                boolean enabled,
                String provider,
                String apiKey,
                String baseUrl,
                String model,
                boolean fallbackToGboard,
                Config backup) {
            this.backup = backup;
            this.enabled = enabled;
            this.provider = normalizeProvider(provider);
            this.apiKey = apiKey == null ? "" : apiKey.trim();
            this.baseUrl = normalizeBaseUrl(baseUrl, this.provider);
            this.model = normalizeModel(model, this.provider, this.baseUrl);
            this.fallbackToGboard = fallbackToGboard;
        }

        Config withBackup(Config next) {
            return new Config(enabled, provider, apiKey, baseUrl, model, fallbackToGboard, next);
        }

        public boolean hasCredentials() {
            if (baseUrl.isEmpty() || model.isEmpty()) {
                return false;
            }
            // Local endpoints (e.g. Ollama / LM Studio on localhost / LAN) may not require a key.
            return !apiKey.isEmpty() || isLocalEndpoint(baseUrl);
        }

        public boolean isReady() {
            return enabled && hasCredentials();
        }

        public String presetId() {
            return presetIdFor(provider, baseUrl);
        }

        public String providerLabel() {
            return providerLabel(null);
        }

        public String providerLabel(Context context) {
            if (PROVIDER_GEMINI.equals(provider)) {
                return RamblerText.get(context, R.string.rambler_wt_byok_format_gemini);
            }
            String lower = baseUrl.toLowerCase(Locale.US);
            if (lower.contains("openrouter.ai")) {
                return "OpenRouter";
            }
            if (lower.contains("api.groq.com")) {
                return "Groq";
            }
            if (lower.contains("api.openai.com")) {
                return "OpenAI";
            }
            return RamblerText.get(context, R.string.rambler_wt_byok_format_openai);
        }

        public String maskedKey() {
            return maskedKey(null);
        }

        public String maskedKey(Context context) {
            if (apiKey.isEmpty()) {
                return isLocalEndpoint(baseUrl)
                        ? RamblerText.get(context, R.string.rambler_wt_byok_key_local)
                        : RamblerText.get(context, R.string.rambler_wt_byok_key_not_set);
            }
            if (apiKey.length() <= 6) {
                return "\u2022\u2022\u2022\u2022";
            }
            return "\u2022\u2022\u2022\u2022" + apiKey.substring(apiKey.length() - 4);
        }
    }

    public static final class ExtractedRequest {
        public final String currentDraft;
        public final String instruction;
        public final String userMessage;
        public final boolean isModification;

        ExtractedRequest(
                String currentDraft,
                String instruction,
                String userMessage,
                boolean isModification) {
            this.currentDraft = currentDraft;
            this.instruction = instruction;
            this.userMessage = userMessage;
            this.isModification = isModification;
        }
    }

    public static final class CallResult {
        public final boolean success;
        public final String text;
        public final String errorSummary;
        public final int httpCode;
        public final long elapsedMs;

        private CallResult(
                boolean success, String text, String errorSummary, int httpCode, long elapsedMs) {
            this.success = success;
            this.text = text;
            this.errorSummary = errorSummary;
            this.httpCode = httpCode;
            this.elapsedMs = elapsedMs;
        }

        static CallResult ok(String text, int httpCode, long elapsedMs) {
            return new CallResult(true, text, "", httpCode, elapsedMs);
        }

        /** True when the backup service produced this result. */
        boolean viaBackup;

        static CallResult fail(String errorSummary, int httpCode, long elapsedMs) {
            return new CallResult(false, "", errorSummary, httpCode, elapsedMs);
        }
    }

    interface HttpTransport {
        HttpResponse post(String url, String apiKey, String provider, String jsonBody)
                throws Exception;
    }

    static final class HttpResponse {
        final int statusCode;
        final String body;

        HttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body == null ? "" : body;
        }
    }

    private static final Pattern LOOPBACK_IPV4 = Pattern.compile("127(\\.\\d{1,3}){3}");
    private static final Pattern PRIVATE_IPV4 = Pattern.compile(
            "(10(\\.\\d{1,3}){3})|(192\\.168(\\.\\d{1,3}){2})"
                    + "|(172\\.(1[6-9]|2\\d|3[01])(\\.\\d{1,3}){2})");

    private static volatile HttpTransport transportForTesting;
    private static volatile Config configOverrideForTesting;
    private static volatile SecretKey secretKeyOverrideForTesting;

    private RamblerWritingToolsByokClient() {
    }

    static void setTransportForTesting(HttpTransport transport) {
        transportForTesting = transport;
    }

    static void setConfigOverrideForTesting(Config config) {
        configOverrideForTesting = config;
    }

    static void setSecretKeyOverrideForTesting(SecretKey key) {
        secretKeyOverrideForTesting = key;
    }

    private static synchronized SecretKey getOrCreateSecretKey() throws Exception {
        SecretKey override = secretKeyOverrideForTesting;
        if (override != null) {
            return override;
        }
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        if (ks.containsAlias(KEYSTORE_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(KEYSTORE_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                SecretKey existing = ((KeyStore.SecretKeyEntry) entry).getSecretKey();
                if (existing != null) {
                    return existing;
                }
            }
        }
        KeyGenerator keyGen = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build();
        keyGen.init(spec);
        return keyGen.generateKey();
    }

    static String encryptApiKeyForStorage(String plainKey) {
        String trimmed = plainKey == null ? "" : plainKey.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        try {
            SecretKey key = getOrCreateSecretKey();
            Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            byte[] ciphertext = cipher.doFinal(trimmed.getBytes(StandardCharsets.UTF_8));
            if (iv == null || iv.length == 0 || iv.length > 255) {
                throw new IllegalStateException("Unexpected GCM IV length");
            }
            byte[] combined = new byte[1 + iv.length + ciphertext.length];
            combined[0] = (byte) iv.length;
            System.arraycopy(iv, 0, combined, 1, iv.length);
            System.arraycopy(ciphertext, 0, combined, 1 + iv.length, ciphertext.length);
            return ENCRYPTED_KEY_PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Android Keystore unavailable; storing BYOK key without Keystore wrapper: "
                    + err.getClass().getSimpleName());
            return trimmed;
        }
    }

    static String decryptApiKeyFromStorage(String storedValue) {
        if (storedValue == null || storedValue.trim().isEmpty()) {
            return "";
        }
        String trimmed = storedValue.trim();
        if (!trimmed.startsWith(ENCRYPTED_KEY_PREFIX)) {
            // Backward-compatible read for pre-encryption keys; re-encrypted on next save.
            return trimmed;
        }
        try {
            byte[] combined = Base64.decode(
                    trimmed.substring(ENCRYPTED_KEY_PREFIX.length()), Base64.DEFAULT);
            if (combined == null || combined.length < 2) {
                return "";
            }
            int ivLen = combined[0] & 0xFF;
            if (ivLen == 0 || combined.length <= 1 + ivLen) {
                return "";
            }
            byte[] iv = new byte[ivLen];
            System.arraycopy(combined, 1, iv, 0, ivLen);
            int ctLen = combined.length - 1 - ivLen;
            byte[] ciphertext = new byte[ctLen];
            System.arraycopy(combined, 1 + ivLen, ciphertext, 0, ctLen);

            SecretKey key = getOrCreateSecretKey();
            Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] plain = cipher.doFinal(ciphertext);
            return new String(plain, StandardCharsets.UTF_8).trim();
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to decrypt stored BYOK API key: " + err.getClass().getSimpleName());
            return "";
        }
    }

    public static String normalizeProvider(String provider) {
        if (provider != null && PROVIDER_GEMINI.equalsIgnoreCase(provider.trim())) {
            return PROVIDER_GEMINI;
        }
        return PROVIDER_OPENAI;
    }

    public static String normalizeBaseUrl(String baseUrl, String provider) {
        String trimmed = baseUrl == null ? "" : baseUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        if (trimmed.isEmpty()) {
            return PROVIDER_GEMINI.equals(normalizeProvider(provider))
                    ? DEFAULT_GEMINI_BASE_URL
                    : DEFAULT_BASE_URL;
        }
        return trimmed;
    }

    public static String normalizeModel(String model, String provider) {
        return normalizeModel(model, provider, "");
    }

    public static String normalizeModel(String model, String provider, String baseUrl) {
        String trimmed = model == null ? "" : model.trim();
        if (!trimmed.isEmpty()) {
            return trimmed;
        }
        String normProvider = normalizeProvider(provider);
        if (PROVIDER_GEMINI.equals(normProvider)) {
            return DEFAULT_GEMINI_MODEL;
        }
        String lower = baseUrl == null ? "" : baseUrl.toLowerCase(Locale.US);
        if (lower.contains("openrouter.ai")) {
            return OPENROUTER_DEFAULT_MODEL;
        }
        if (lower.contains("api.openai.com")) {
            return DEFAULT_OPENAI_MODEL;
        }
        return GROQ_DEFAULT_MODEL;
    }

    public static String presetIdFor(String provider, String baseUrl) {
        String normProvider = normalizeProvider(provider);
        String lower = baseUrl == null ? "" : baseUrl.toLowerCase(Locale.US);
        if (PROVIDER_GEMINI.equals(normProvider)
                || lower.contains("generativelanguage.googleapis.com")) {
            return PRESET_ID_GEMINI;
        }
        if (lower.contains("api.groq.com")) {
            return PRESET_ID_GROQ;
        }
        if (lower.contains("openrouter.ai")) {
            return PRESET_ID_OPENROUTER;
        }
        if (lower.contains("api.openai.com")) {
            return PRESET_ID_OPENAI;
        }
        return PRESET_ID_CUSTOM;
    }

    public static Preset presetFor(String provider, String baseUrl) {
        String id = presetIdFor(provider, baseUrl);
        for (Preset preset : PRESETS) {
            if (preset.id.equals(id)) {
                return preset;
            }
        }
        return null;
    }

    static String providerKeyPrefName(String presetId) {
        String safe = (presetId == null || presetId.trim().isEmpty())
                ? PRESET_ID_CUSTOM
                : presetId.trim().toLowerCase(Locale.US);
        return PREF_KEY_BYOK_API_KEY_PREFIX + safe;
    }

    public static String readProviderApiKey(Context context, String presetId) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return "";
        }
        try {
            String key = decryptApiKeyFromStorage(
                    prefs.getString(providerKeyPrefName(presetId), ""));
            if (!key.isEmpty()) {
                return key;
            }
            Config active = readConfig(context);
            if (active.presetId().equals(presetId) && !active.apiKey.isEmpty()) {
                return active.apiKey;
            }
            return "";
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to read per-provider BYOK API key", err);
            return "";
        }
    }

    public static boolean writeProviderApiKeys(
            Context context, java.util.Map<String, String> providerKeys) {
        if (providerKeys == null || providerKeys.isEmpty()) {
            return true;
        }
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            SharedPreferences.Editor editor = prefs.edit();
            for (java.util.Map.Entry<String, String> entry : providerKeys.entrySet()) {
                if (entry.getKey() == null || entry.getKey().trim().isEmpty()) {
                    continue;
                }
                String encoded = encryptApiKeyForStorage(entry.getValue());
                editor.putString(providerKeyPrefName(entry.getKey()), encoded);
            }
            return editor.commit();
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to save per-provider BYOK API keys", err);
            return false;
        }
    }

    /** A plain-http server on this phone or the home network, which needs no API key. */
    static boolean isLocalEndpoint(String baseUrl) {
        URL url = parseUrl(baseUrl);
        return url != null
                && "http".equals(url.getProtocol())
                && (isLoopbackHost(url.getHost()) || isHomeNetworkHost(url.getHost()));
    }

    /** True for another device at home. Android 17 lets apps reach those only with a permission. */
    static boolean isHomeNetworkEndpoint(String baseUrl) {
        URL url = parseUrl(baseUrl);
        return url != null && isHomeNetworkHost(url.getHost());
    }

    private static URL parseUrl(String value) {
        try {
            return value == null ? null : new URL(value.trim());
        } catch (MalformedURLException err) {
            return null;
        }
    }

    private static boolean isLoopbackHost(String host) {
        return host.equalsIgnoreCase("localhost")
                || host.equals("[::1]")
                || LOOPBACK_IPV4.matcher(host).matches();
    }

    private static boolean isHomeNetworkHost(String host) {
        return host.toLowerCase(Locale.US).endsWith(".local")
                || PRIVATE_IPV4.matcher(host).matches();
    }

    public static Config readConfig(Context context) {
        Config override = configOverrideForTesting;
        if (override != null) {
            return override;
        }
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return new Config(false, DEFAULT_PROVIDER, "", DEFAULT_BASE_URL,
                    DEFAULT_MODEL, true);
        }
        try {
            boolean enabled = prefs.getBoolean(PREF_KEY_BYOK_ENABLED, false);
            String provider = normalizeProvider(
                    prefs.getString(PREF_KEY_BYOK_PROVIDER, DEFAULT_PROVIDER));
            String baseUrl = prefs.getString(PREF_KEY_BYOK_BASE_URL, "");
            String model = prefs.getString(PREF_KEY_BYOK_MODEL, "");
            String apiKey = decryptApiKeyFromStorage(
                    prefs.getString(PREF_KEY_BYOK_API_KEY, ""));
            String presetId = presetIdFor(provider, normalizeBaseUrl(baseUrl, provider));
            if (apiKey.isEmpty()) {
                apiKey = decryptApiKeyFromStorage(
                        prefs.getString(providerKeyPrefName(presetId), ""));
            }
            boolean fallback = prefs.getBoolean(PREF_KEY_BYOK_FALLBACK, true);
            Config config = new Config(enabled, provider, apiKey, baseUrl, model, fallback);
            return config.withBackup(readBackupConfig(prefs, config.presetId()));
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to read AI Write BYOK config", err);
            return new Config(false, DEFAULT_PROVIDER, "", DEFAULT_BASE_URL,
                    DEFAULT_MODEL, true);
        }
    }

    private static Config readBackupConfig(SharedPreferences prefs, String mainPresetId) {
        String id = prefs.getString(PREF_KEY_BYOK_BACKUP, "");
        for (Preset preset : PRESETS) {
            if (preset.id.equals(id) && !id.equals(mainPresetId)) {
                Config backup = new Config(
                        true,
                        preset.provider,
                        decryptApiKeyFromStorage(prefs.getString(providerKeyPrefName(id), "")),
                        preset.baseUrl,
                        prefs.getString(PREF_KEY_BYOK_BACKUP_MODEL, preset.model),
                        false);
                return backup.hasCredentials() ? backup : null;
            }
        }
        return null;
    }

    /** The saved backup choice, even if it cannot be used yet. Empty when off. */
    static String readBackupPresetId(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        return prefs == null ? "" : prefs.getString(PREF_KEY_BYOK_BACKUP, "");
    }

    static String readBackupModel(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        return prefs == null ? "" : prefs.getString(PREF_KEY_BYOK_BACKUP_MODEL, "");
    }

    static boolean writeBackup(Context context, String presetId, String model) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        SharedPreferences.Editor editor = prefs.edit()
                .putString(PREF_KEY_BYOK_BACKUP, presetId == null ? "" : presetId);
        if (model == null || model.trim().isEmpty()) {
            editor.remove(PREF_KEY_BYOK_BACKUP_MODEL);
        } else {
            editor.putString(PREF_KEY_BYOK_BACKUP_MODEL, model.trim());
        }
        return editor.commit();
    }

    public static boolean writeConfig(Context context, Config config) {
        if (config == null) {
            return false;
        }
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            String encryptedKey = encryptApiKeyForStorage(config.apiKey);
            SharedPreferences.Editor editor = prefs.edit()
                    .putBoolean(PREF_KEY_BYOK_ENABLED, config.enabled)
                    .putString(PREF_KEY_BYOK_PROVIDER, config.provider)
                    .putString(PREF_KEY_BYOK_API_KEY, encryptedKey)
                    .putString(PREF_KEY_BYOK_BASE_URL, config.baseUrl)
                    .putString(PREF_KEY_BYOK_MODEL, config.model)
                    .putBoolean(PREF_KEY_BYOK_FALLBACK, config.fallbackToGboard);
            editor.putString(providerKeyPrefName(config.presetId()), encryptedKey);
            return editor.commit();
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to save AI Write BYOK config", err);
            return false;
        }
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        Config current = readConfig(context);
        return writeConfig(context, new Config(
                enabled,
                current.provider,
                current.apiKey,
                current.baseUrl,
                current.model,
                current.fallbackToGboard));
    }

    public static boolean isEnabledAndReady(Context context) {
        return readConfig(context).isReady();
    }

    /**
     * Extracts the live user request from Gboard's populated v10 prompt template, ignoring all
     * boilerplate rules and {@code <EXAMPLE>} blocks.
     */
    static ExtractedRequest extractRequestFromGboardPrompt(String rawPrompt) {
        if (rawPrompt == null) {
            return new ExtractedRequest("", "", "", false);
        }
        String live = RamblerWritingToolsPrompts.extractLiveRequestSection(rawPrompt);
        String currentDraft = trimOrEmpty(
                RamblerWritingToolsPrompts.extractLastTagContent(live, "CURRENT_DRAFT"));
        String instruction = trimOrEmpty(
                RamblerWritingToolsPrompts.extractLastTagContent(live, "INSTRUCTION"));
        String relatedText = trimOrEmpty(
                RamblerWritingToolsPrompts.extractLastTagContent(live, "RELATED_TEXT"));
        String convHistory = trimOrEmpty(
                RamblerWritingToolsPrompts.extractLastTagContent(live, "CONVERSATION_HISTORY"));
        String prevInstructions = trimOrEmpty(
                RamblerWritingToolsPrompts.extractLastTagContent(live, "PREVIOUS_INSTRUCTIONS"));
        if (instruction.length() > RamblerWritingToolsPrompts.LONG_INSTRUCTION_LENGTH) {
            // Using a long prompt again would otherwise send it once more for each earlier use.
            prevInstructions = prevInstructions.replace(instruction, "").trim();
        }
        String prevDrafts = trimOrEmpty(
                RamblerWritingToolsPrompts.extractLastTagContent(live, "PREVIOUS_AI_DRAFTS"));
        String savedInfo = trimOrEmpty(
                RamblerWritingToolsPrompts.extractLastTagContent(live, "SAVED_INFORMATION"));

        boolean isModification = !currentDraft.isEmpty();
        if (instruction.isEmpty() && currentDraft.isEmpty()) {
            return new ExtractedRequest("", "", rawPrompt.trim(), false);
        }

        StringBuilder sb = new StringBuilder();
        if (!currentDraft.isEmpty()) {
            sb.append("Current draft:\n").append(currentDraft).append("\n\n");
        }
        if (!relatedText.isEmpty()) {
            sb.append("Conversation / related context:\n").append(relatedText).append("\n\n");
        }
        if (!convHistory.isEmpty()) {
            sb.append("Previous messages from user:\n").append(convHistory).append("\n\n");
        }
        if (!prevInstructions.isEmpty()) {
            sb.append("Previous instructions in this session:\n").append(prevInstructions).append("\n\n");
        }
        if (!prevDrafts.isEmpty()) {
            sb.append("Previous drafts (do not repeat verbatim):\n").append(prevDrafts).append("\n\n");
        }
        if (!savedInfo.isEmpty()) {
            sb.append("Saved user info:\n").append(savedInfo).append("\n\n");
        }
        if (!instruction.isEmpty()) {
            sb.append("Instruction:\n").append(instruction);
        }
        return new ExtractedRequest(currentDraft, instruction, sb.toString().trim(), isModification);
    }

    /**
     * Wraps a clean LLM response into Gboard's native XML tags so
     * {@code nativeParseResponseDrafts} and {@code nativeParseResponseInstructionClasses} succeed
     * without errors.
     */
    static String wrapAsNativeXmlResponse(String cleanDraft, boolean isModification) {
        String cls = isModification ? "MODIFICATION" : "COMPOSITION";
        // Avoid accidental premature </DRAFT> termination if the text itself contains the literal tag.
        String safeDraft = cleanDraft.replace("</DRAFT>", "").replace("</draft>", "").trim();
        return "<INSTRUCTION_CLASS>" + cls + "</INSTRUCTION_CLASS>\n<DRAFT>" + safeDraft + "</DRAFT>";
    }

    /**
     * Runs a synchronous BYOK LLM call for a Gboard Writing Tools prompt and returns the
     * XML-wrapped response ready for {@code ovv.b}, or a failure result.
     */
    public static CallResult executePrompt(Config config, String rawGboardPrompt) {
        long startNs = System.nanoTime();
        if (config == null || !config.isReady()) {
            return CallResult.fail("BYOK not configured", 0, 0L);
        }
        ExtractedRequest req = extractRequestFromGboardPrompt(rawGboardPrompt);
        if (req.userMessage.isEmpty()) {
            return CallResult.fail("Empty prompt", 0, 0L);
        }
        CallResult raw = invokeWithBackup(config, SYSTEM_PROMPT, req.userMessage);
        if (!raw.success) {
            return raw;
        }
        String cleaned = stripOuterCodeFence(stripThinkBlocks(raw.text)).trim();
        if (cleaned.isEmpty()) {
            return CallResult.fail("Empty response from model", raw.httpCode, raw.elapsedMs);
        }
        String wrapped = wrapAsNativeXmlResponse(cleaned, req.isModification);
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        CallResult done = CallResult.ok(wrapped, raw.httpCode, elapsedMs);
        done.viaBackup = raw.viaBackup;
        return done;
    }

    /**
     * Runs a synchronous BYOK LLM call with caller-supplied system and user prompts and returns
     * cleaned plain text (no Gboard XML wrapping). Reuses the configured provider, endpoint,
     * encrypted API key, and timeout settings.
     */
    static CallResult callCustom(Config config, String systemPrompt, String userMessage) {
        long startNs = System.nanoTime();
        if (config == null || !config.hasCredentials()) {
            return CallResult.fail("BYOK not configured", 0, 0L);
        }
        String sys = systemPrompt == null ? "" : systemPrompt.trim();
        String user = userMessage == null ? "" : userMessage.trim();
        if (user.isEmpty()) {
            return CallResult.fail("Empty input", 0, 0L);
        }
        CallResult raw = invokeWithBackup(config, sys, user);
        if (!raw.success) {
            return raw;
        }
        String cleaned = stripOuterCodeFence(stripThinkBlocks(raw.text)).trim();
        if (cleaned.isEmpty()) {
            return CallResult.fail("Empty response from model", raw.httpCode, raw.elapsedMs);
        }
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        CallResult done = CallResult.ok(cleaned, raw.httpCode, elapsedMs);
        done.viaBackup = raw.viaBackup;
        return done;
    }

    /**
     * Runs a tiny health-check prompt from the Settings UI to verify API key, endpoint, and model.
     */
    public static CallResult testConnection(Config config) {
        if (config == null || config.baseUrl.isEmpty() || config.model.isEmpty()) {
            return CallResult.fail("Enter endpoint and model first.", 0, 0L);
        }
        if (config.apiKey.isEmpty() && !isLocalEndpoint(config.baseUrl)) {
            return CallResult.fail("Enter an API key first.", 0, 0L);
        }
        return invokeApi(
                config,
                "Reply with OK only.",
                "Respond with the single word OK.");
    }

    /**
     * Tries the backup service when the main one is rate limited, down, slow or unreachable. A
     * rejected key or unknown model is reported as is, so a setup mistake does not stay hidden.
     */
    private static CallResult invokeWithBackup(
            Config config, String systemPrompt, String userMessage) {
        CallResult first = invokeApi(config, systemPrompt, userMessage);
        if (first.success || config.backup == null) {
            return first;
        }
        RamblerByokError.Kind kind = RamblerByokError.classify(first);
        if (kind != RamblerByokError.Kind.RATE_LIMIT
                && kind != RamblerByokError.Kind.SERVER
                && kind != RamblerByokError.Kind.TIMEOUT
                && kind != RamblerByokError.Kind.OFFLINE) {
            return first;
        }
        CallResult second = invokeApi(config.backup, systemPrompt, userMessage);
        RamblerLog.i(TAG, "backup service: main=" + kind + " backupOk=" + second.success);
        if (!second.success) {
            return first;
        }
        second.viaBackup = true;
        return second;
    }

    private static CallResult invokeApi(Config config, String systemPrompt, String userMessage) {
        URL server = parseUrl(config.baseUrl);
        if (server != null && "http".equals(server.getProtocol())
                && !isLocalEndpoint(config.baseUrl)) {
            // Anyone on the way could read the key and the text.
            return CallResult.fail("Use https:// for servers outside your home network", 0, 0L);
        }
        long startNs = System.nanoTime();
        try {
            String url;
            String body;
            if (PROVIDER_GEMINI.equals(config.provider)) {
                url = buildGeminiUrl(config);
                body = buildGeminiRequestJson(config.model, systemPrompt, userMessage);
            } else {
                url = buildOpenAiUrl(config);
                body = buildOpenAiRequestJson(config.baseUrl, config.model, systemPrompt, userMessage);
            }

            HttpTransport transport = transportForTesting;
            HttpResponse resp = transport != null
                    ? transport.post(url, config.apiKey, config.provider, body)
                    : postViaHttpUrlConnection(url, config.apiKey, config.provider, body);
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

            if (resp.statusCode < 200 || resp.statusCode >= 300) {
                String apiMsg = extractErrorMessage(resp.body);
                String summary = "HTTP " + resp.statusCode
                        + (apiMsg.isEmpty() ? "" : (": " + apiMsg));
                return CallResult.fail(summary, resp.statusCode, elapsedMs);
            }

            String parsedText = PROVIDER_GEMINI.equals(config.provider)
                    ? parseGeminiResponseText(resp.body)
                    : parseOpenAiResponseText(resp.body);
            if (parsedText.isEmpty()) {
                return CallResult.fail("Model returned empty text", resp.statusCode, elapsedMs);
            }
            return CallResult.ok(parsedText, resp.statusCode, elapsedMs);
        } catch (Throwable err) {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            String msg = err.getMessage();
            String summary = err.getClass().getSimpleName()
                    + (msg == null || msg.trim().isEmpty() ? "" : (": " + msg.trim()));
            return CallResult.fail(summary, 0, elapsedMs);
        }
    }

    static String buildGeminiUrl(Config config) throws Exception {
        String encodedModel = URLEncoder.encode(config.model, "UTF-8").replace("+", "%20");
        if (config.baseUrl.contains(":generateContent")) {
            return config.baseUrl;
        }
        return config.baseUrl + "/models/" + encodedModel + ":generateContent";
    }

    static String buildOpenAiUrl(Config config) {
        if (config.baseUrl.endsWith("/chat/completions")) {
            return config.baseUrl;
        }
        return config.baseUrl + "/chat/completions";
    }

    static String buildGeminiRequestJson(
            String model, String systemPrompt, String userMessage) throws Exception {
        JSONObject root = new JSONObject();

        JSONObject sysPart = new JSONObject().put("text", systemPrompt);
        root.put("systemInstruction", new JSONObject()
                .put("parts", new JSONArray().put(sysPart)));

        JSONObject userPart = new JSONObject().put("text", userMessage);
        JSONObject userContent = new JSONObject()
                .put("role", "user")
                .put("parts", new JSONArray().put(userPart));
        root.put("contents", new JSONArray().put(userContent));

        JSONObject genConfig = new JSONObject()
                .put("temperature", 0.3)
                .put("maxOutputTokens", MAX_OUTPUT_TOKENS);
        // Disable hidden reasoning tokens on Gemini 2.5 Flash models for fast keyboard latency.
        String lowerModel = model == null ? "" : model.toLowerCase(Locale.US);
        if (lowerModel.startsWith("gemini-2.5-flash")) {
            genConfig.put("thinkingConfig", new JSONObject().put("thinkingBudget", 0));
        }
        root.put("generationConfig", genConfig);
        return root.toString();
    }

    static String buildOpenAiRequestJson(
            String model, String systemPrompt, String userMessage) throws Exception {
        return buildOpenAiRequestJson("", model, systemPrompt, userMessage);
    }

    static String buildOpenAiRequestJson(
            String baseUrl, String model, String systemPrompt, String userMessage) throws Exception {
        JSONObject root = new JSONObject();
        root.put("model", model);
        if (isOpenAiNextGenModel(baseUrl, model)) {
            root.put("max_completion_tokens", MAX_OUTPUT_TOKENS);
            String lowerModel = model == null ? "" : model.toLowerCase(Locale.US);
            if (lowerModel.startsWith("gpt-6")) {
                root.put("reasoning_effort", "none");
            }
        } else {
            root.put("temperature", 0.3);
            root.put("max_tokens", MAX_OUTPUT_TOKENS);
        }
        JSONArray messages = new JSONArray();
        messages.put(new JSONObject().put("role", "system").put("content", systemPrompt));
        messages.put(new JSONObject().put("role", "user").put("content", userMessage));
        root.put("messages", messages);
        return root.toString();
    }

    private static boolean isOpenAiNextGenModel(String baseUrl, String model) {
        String lowerUrl = baseUrl == null ? "" : baseUrl.toLowerCase(Locale.US);
        String lowerModel = model == null ? "" : model.toLowerCase(Locale.US);
        if (!lowerUrl.isEmpty() && !lowerUrl.contains("api.openai.com")) {
            return false;
        }
        return lowerModel.startsWith("gpt-6")
                || lowerModel.startsWith("gpt-5")
                || lowerModel.startsWith("o1")
                || lowerModel.startsWith("o3")
                || lowerModel.startsWith("o4");
    }

    static String parseGeminiResponseText(String responseBody) throws Exception {
        JSONObject root = new JSONObject(responseBody);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            return "";
        }
        JSONObject first = candidates.optJSONObject(0);
        if (first == null) {
            return "";
        }
        JSONObject content = first.optJSONObject("content");
        if (content == null) {
            return "";
        }
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            JSONObject part = parts.optJSONObject(i);
            if (part == null || part.optBoolean("thought", false)) {
                continue;
            }
            String text = part.optString("text", "");
            if (!text.isEmpty()) {
                sb.append(text);
            }
        }
        return sb.toString().trim();
    }

    static String parseOpenAiResponseText(String responseBody) throws Exception {
        JSONObject root = new JSONObject(responseBody);
        JSONArray choices = root.optJSONArray("choices");
        if (choices == null || choices.length() == 0) {
            return "";
        }
        JSONObject first = choices.optJSONObject(0);
        if (first == null) {
            return "";
        }
        JSONObject message = first.optJSONObject("message");
        if (message != null) {
            Object contentObj = message.opt("content");
            if (contentObj instanceof String) {
                return ((String) contentObj).trim();
            }
            if (contentObj instanceof JSONArray) {
                JSONArray arr = (JSONArray) contentObj;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    if (item != null && "text".equals(item.optString("type", ""))) {
                        sb.append(item.optString("text", ""));
                    }
                }
                return sb.toString().trim();
            }
        }
        return first.optString("text", "").trim();
    }

    private static String extractErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return "";
        }
        try {
            JSONObject root = new JSONObject(responseBody);
            Object errObj = root.opt("error");
            if (errObj instanceof JSONObject) {
                String msg = ((JSONObject) errObj).optString("message", "").trim();
                if (!msg.isEmpty()) {
                    return msg.length() > 120 ? msg.substring(0, 120) + "\u2026" : msg;
                }
            } else if (errObj instanceof String) {
                String msg = ((String) errObj).trim();
                return msg.length() > 120 ? msg.substring(0, 120) + "\u2026" : msg;
            }
        } catch (Throwable ignored) {
            // Non-JSON error body.
        }
        return "";
    }

    private static HttpResponse postViaHttpUrlConnection(
            String urlStr, String apiKey, String provider, String jsonBody) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "application/json");
            if (PROVIDER_GEMINI.equals(provider)) {
                if (!apiKey.isEmpty()) {
                    conn.setRequestProperty("x-goog-api-key", apiKey);
                }
            } else {
                if (!apiKey.isEmpty()) {
                    conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                }
                if (urlStr.toLowerCase(Locale.US).contains("openrouter.ai")) {
                    conn.setRequestProperty("X-Title", "Gboard Rambler Enhancements");
                }
            }
            byte[] payload = jsonBody.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(payload.length);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(payload);
            }
            int code = conn.getResponseCode();
            InputStream stream = (code >= 200 && code < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();
            String body = readStream(stream);
            return new HttpResponse(code, body);
        } finally {
            conn.disconnect();
        }
    }

    private static String readStream(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            char[] buf = new char[2048];
            int n;
            int total = 0;
            while ((n = reader.read(buf)) >= 0 && total < 262_144) {
                sb.append(buf, 0, n);
                total += n;
            }
        }
        return sb.toString();
    }

    static String stripThinkBlocks(String text) {
        if (text == null) {
            return "";
        }
        String current = text.trim();
        while (true) {
            String lower = current.toLowerCase(Locale.US);
            int open = lower.indexOf("<think>");
            if (open != 0) {
                break;
            }
            int close = lower.indexOf("</think>", open + 7);
            if (close < 0) {
                break;
            }
            current = current.substring(close + 8).trim();
        }
        return current;
    }

    static String stripOuterCodeFence(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("```") && trimmed.endsWith("```") && trimmed.length() >= 6) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > 0 && firstNewline < trimmed.length() - 3) {
                return trimmed.substring(firstNewline + 1, trimmed.length() - 3).trim();
            }
        }
        return trimmed;
    }

    private static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
