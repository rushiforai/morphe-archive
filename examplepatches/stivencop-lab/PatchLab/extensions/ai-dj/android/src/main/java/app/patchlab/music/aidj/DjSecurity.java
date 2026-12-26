package app.patchlab.music.aidj;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.util.Locale;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Hardware-backed Android Keystore (AES-256-GCM) secret store supporting independent API keys
 * (Brain Primary, Brain Fallback, Voice Engine), URL TLS enforcement, log redaction,
 * and metadata prompt-injection sanitization.
 */
public final class DjSecurity {
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "patchlab_ytm_aidj_master_v1";
    private static final String SECRETS_PREFS = "patchlab_aidj_secrets_enc";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;

    public static final String SLOT_VOICE_KEY = "gemini_api_key"; // backward compatible with v1
    public static final String SLOT_ELEVENLABS_VOICE_KEY = "elevenlabs_voice_api_key";
    public static final String SLOT_DEEPGRAM_VOICE_KEY = "deepgram_voice_api_key";
    public static final String SLOT_CUSTOM_VOICE_KEY = "custom_voice_api_key";
    public static final String SLOT_BRAIN_PRIMARY_KEY = "brain_primary_api_key";
    public static final String SLOT_BRAIN_FALLBACK_KEY = "brain_fallback_api_key";

    private static volatile SharedPreferences secretPrefs;
    private static volatile boolean keystoreReady = false;

    private DjSecurity() {}

    public static synchronized void init(Context ctx) {
        if (ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (appCtx == null) appCtx = ctx;
        if (secretPrefs == null) {
            secretPrefs = appCtx.getSharedPreferences(SECRETS_PREFS, Context.MODE_PRIVATE);
        }
        try {
            getOrCreateKey();
            keystoreReady = true;
        } catch (Throwable ignored) {
            keystoreReady = false;
        }
    }

    public static boolean isKeystoreReady() {
        return keystoreReady;
    }

    private static synchronized SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance(ANDROID_KEYSTORE);
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT
        )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build();
        kg.init(spec);
        return kg.generateKey();
    }

    public static boolean saveSecret(String slot, String rawKey) {
        if (secretPrefs == null || slot == null || slot.isEmpty()) return false;
        String clean = rawKey == null ? "" : rawKey.trim();
        if (clean.isEmpty()) {
            deleteSecret(slot);
            return true;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            byte[] iv = cipher.getIV();
            byte[] ct = cipher.doFinal(clean.getBytes(StandardCharsets.UTF_8));
            String encoded = "v1:" + Base64.encodeToString(iv, Base64.NO_WRAP)
                    + ":" + Base64.encodeToString(ct, Base64.NO_WRAP);
            secretPrefs.edit().putString(slot, encoded).apply();
            keystoreReady = true;
            return true;
        } catch (Throwable t) {
            keystoreReady = false;
            return false;
        }
    }

    public static String getSecretInternal(String slot) {
        if (secretPrefs == null || slot == null) return null;
        String stored = secretPrefs.getString(slot, null);
        if (stored == null || !stored.startsWith("v1:")) return null;
        try {
            String[] parts = stored.split(":");
            if (parts.length != 3) return null;
            byte[] iv = Base64.decode(parts[1], Base64.NO_WRAP);
            byte[] ct = Base64.decode(parts[2], Base64.NO_WRAP);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(GCM_TAG_BITS, iv));
            return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean hasSecret(String slot) {
        if (secretPrefs == null || slot == null) return false;
        String s = secretPrefs.getString(slot, null);
        return s != null && s.startsWith("v1:");
    }

    public static void deleteSecret(String slot) {
        if (secretPrefs != null && slot != null) {
            secretPrefs.edit().remove(slot).apply();
        }
    }

    public static void deleteAllSecrets() {
        if (secretPrefs != null) {
            secretPrefs.edit().clear().apply();
        }
    }

    public static String getMaskedSecret(String slot) {
        String key = getSecretInternal(slot);
        if (key == null || key.isEmpty()) return "(sin configurar)";
        if (key.length() <= 8) return "••••••••";
        return key.substring(0, 4) + "••••••••" + key.substring(key.length() - 4);
    }

    // Legacy compatibility helpers (voice key slot)
    public static boolean saveApiKey(String rawKey) { return saveSecret(SLOT_VOICE_KEY, rawKey); }
    public static String getApiKeyInternal() { return getSecretInternal(SLOT_VOICE_KEY); }
    public static boolean hasApiKey() { return hasSecret(SLOT_VOICE_KEY); }
    public static void deleteApiKey() { deleteSecret(SLOT_VOICE_KEY); }
    public static String getMaskedApiKey() { return getMaskedSecret(SLOT_VOICE_KEY); }

    public static String resolveBrainApiKey(LlmProviderConfig cfg, boolean isFallback) {
        String direct = getSecretInternal(isFallback ? SLOT_BRAIN_FALLBACK_KEY : SLOT_BRAIN_PRIMARY_KEY);
        if (direct != null && !direct.trim().isEmpty()) return direct;
        if (!isFallback && DjSettings.isShareBrainKeyForVoice() && cfg != null) {
            if (cfg.protocol == LlmProviderConfig.Protocol.GOOGLE_GEMINI) {
                return getSecretInternal(SLOT_VOICE_KEY);
            }
            if ((cfg.protocol == LlmProviderConfig.Protocol.OPENAI_CHAT
                    || cfg.protocol == LlmProviderConfig.Protocol.OPENAI_RESPONSES)
                    && sameEndpointOrigin(cfg.resolvedEndpointUrl(), DjSettings.DEFAULT_OPENAI_TTS_ENDPOINT)) {
                String voiceEp = DjSettings.getVoiceEndpoint();
                if (voiceEp.isEmpty() || sameEndpointOrigin(voiceEp, DjSettings.DEFAULT_OPENAI_TTS_ENDPOINT)) {
                    return getSecretInternal(SLOT_CUSTOM_VOICE_KEY);
                }
            }
        }
        return null;
    }

    public static boolean hasResolvedBrainKey(LlmProviderConfig cfg, boolean isFallback) {
        String key = resolveBrainApiKey(cfg, isFallback);
        return key != null && !key.trim().isEmpty();
    }

    /**
     * Resolves the API key for a voice provider, honoring `share_brain_key_voice` strictly
     * when the Brain uses the same vendor/origin (never leaks keys across different hosts).
     */
    public static String resolveVoiceApiKey(DjSettings.VoiceProvider provider) {
        if (provider == null) return null;
        switch (provider) {
            case GOOGLE_GEMINI: {
                String direct = getSecretInternal(SLOT_VOICE_KEY);
                if (direct != null && !direct.trim().isEmpty()) return direct;
                if (DjSettings.isShareBrainKeyForVoice()) {
                    LlmProviderConfig brain = DjSettings.getBrainPrimaryConfig();
                    if (brain != null && brain.protocol == LlmProviderConfig.Protocol.GOOGLE_GEMINI) {
                        return getSecretInternal(SLOT_BRAIN_PRIMARY_KEY);
                    }
                }
                return null;
            }
            case ELEVENLABS:
                return getSecretInternal(SLOT_ELEVENLABS_VOICE_KEY);
            case DEEPGRAM:
                return getSecretInternal(SLOT_DEEPGRAM_VOICE_KEY);
            case OPENAI_COMPATIBLE_TTS: {
                String direct = getSecretInternal(SLOT_CUSTOM_VOICE_KEY);
                if (direct != null && !direct.trim().isEmpty()) return direct;
                if (DjSettings.isShareBrainKeyForVoice()) {
                    LlmProviderConfig brain = DjSettings.getBrainPrimaryConfig();
                    String voiceEp = DjSettings.getVoiceEndpoint();
                    if (voiceEp.isEmpty()) voiceEp = DjSettings.DEFAULT_OPENAI_TTS_ENDPOINT;
                    if (brain != null
                            && brain.protocol != LlmProviderConfig.Protocol.GOOGLE_GEMINI
                            && brain.protocol != LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES
                            && sameEndpointOrigin(voiceEp, brain.resolvedEndpointUrl())) {
                        return getSecretInternal(SLOT_BRAIN_PRIMARY_KEY);
                    }
                }
                return null;
            }
            case ANDROID_LOCAL:
            default:
                return null;
        }
    }

    public static boolean hasResolvedVoiceKey(DjSettings.VoiceProvider provider) {
        String k = resolveVoiceApiKey(provider);
        return k != null && !k.trim().isEmpty();
    }

    public static boolean isVoiceUsingSharedBrainKey(DjSettings.VoiceProvider provider) {
        if (provider == DjSettings.VoiceProvider.GOOGLE_GEMINI) {
            return !hasSecret(SLOT_VOICE_KEY) && hasResolvedVoiceKey(provider);
        }
        if (provider == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS) {
            return !hasSecret(SLOT_CUSTOM_VOICE_KEY) && hasResolvedVoiceKey(provider);
        }
        return false;
    }

    /**
     * Enforces HTTPS for all remote endpoints. Allows HTTP ONLY for explicit local/LAN hosts
     * when the user explicitly opted into `allowLocalHttp`. Never disables TLS globally.
     */
    public static String validateEndpointUrl(String rawUrl, boolean allowLocalHttp) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            return DjI18n.t("URL vacía", "Empty URL");
        }
        try {
            URI uri = new URI(rawUrl.trim());
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            if (host.isEmpty()) return DjI18n.t("Host inválido en URL", "Invalid host in URL");
            if (uri.getUserInfo() != null || uri.getFragment() != null) {
                return DjI18n.t("La URL no debe incluir credenciales ni fragmentos",
                        "URL must not include credentials or fragments");
            }
            if ("https".equals(scheme)) return null;
            if ("http".equals(scheme)) {
                if (!allowLocalHttp) {
                    return DjI18n.t("Se requiere HTTPS (activa 'Permitir HTTP local' solo para servidores locales)",
                            "HTTPS is required (enable 'Allow local HTTP' only for local servers)");
                }
                if (isLocalOrLanHost(host)) return null;
                return DjI18n.t("HTTP solo está permitido en hosts locales/LAN (127.0.0.1, localhost, 10.x, 192.168.x, 172.16-31.x)",
                        "HTTP is only allowed for local/LAN hosts (127.0.0.1, localhost, 10.x, 192.168.x, 172.16-31.x)");
            }
            return DjI18n.t("Protocolo no soportado: ", "Unsupported protocol: ") + scheme;
        } catch (Throwable t) {
            return DjI18n.t("URL mal formada", "Malformed URL");
        }
    }

    static boolean sameEndpointOrigin(String first, String second) {
        try {
            URI a = new URI(first);
            URI b = new URI(second);
            return a.getScheme().equalsIgnoreCase(b.getScheme())
                    && a.getHost().equalsIgnoreCase(b.getHost())
                    && endpointPort(a) == endpointPort(b);
        } catch (Exception e) {
            return false;
        }
    }

    private static int endpointPort(URI uri) {
        return uri.getPort() >= 0 ? uri.getPort() : ("https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80);
    }

    public static boolean isLocalOrLanHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = host.toLowerCase(Locale.ROOT);
        if ("localhost".equals(h) || "127.0.0.1".equals(h) || "::1".equals(h) || "[::1]".equals(h)
                || h.endsWith(".local")) return true;
        String[] octets = h.split("\\.", -1);
        if (octets.length != 4) return false;
        int[] address = new int[4];
        for (int i = 0; i < octets.length; i++) {
            if (!octets[i].matches("[0-9]{1,3}")) return false;
            address[i] = Integer.parseInt(octets[i]);
            if (address[i] > 255) return false;
        }
        return address[0] == 10 || (address[0] == 192 && address[1] == 168)
                || (address[0] == 172 && address[1] >= 16 && address[1] <= 31);
    }

    public static String redactText(String text) {
        if (text == null) return "";
        return text
                .replaceAll("(?i)(AIza[A-Za-z0-9_\\-]{16,})", "[REDACTED_GEMINI_KEY]")
                .replaceAll("(?i)(AQ\\.[A-Za-z0-9_\\-]{16,})", "[REDACTED_GOOGLE_KEY]")
                .replaceAll("(?i)(sk-ant-[A-Za-z0-9_\\-]{12,})", "[REDACTED_ANTHROPIC_KEY]")
                .replaceAll("(?i)(sk_[A-Za-z0-9_\\-]{12,})", "[REDACTED_ELEVENLABS_KEY]")
                .replaceAll("(?i)(sk-[A-Za-z0-9_\\-]{12,})", "[REDACTED_API_KEY]")
                .replaceAll("(?i)(gsk_[A-Za-z0-9_\\-]{12,})", "[REDACTED_GROQ_KEY]")
                .replaceAll("(?i)((?:x-goog-api-key|x-api-key|xi-api-key)\\s*[:=]\\s*)[^\\s,;\"']+", "$1[REDACTED]")
                .replaceAll("(?i)(key=)[^&\\s\"']+", "$1[REDACTED]")
                .replaceAll("(?i)(Bearer\\s+)[A-Za-z0-9._\\-]{8,}", "$1[REDACTED]");
    }

    /**
     * Strips control characters, angle brackets (TTS inline tag injection), and prompt delimiters.
     */
    public static String sanitizeMetadata(String input, int maxLen) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(input.length(), maxLen));
        boolean prevSpace = false;
        for (int i = 0; i < input.length() && sb.length() < maxLen; i++) {
            char c = input.charAt(i);
            if (c < 0x20 || c == 0x7F || c == '<' || c == '>' || c == '{' || c == '}' || c == '`' || c == '\\') {
                c = ' ';
            }
            if (Character.isWhitespace(c)) {
                if (!prevSpace && sb.length() > 0) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else {
                sb.append(c);
                prevSpace = false;
            }
        }
        String res = sb.toString().trim();
        String lower = res.toLowerCase(Locale.ROOT);
        if (lower.contains("ignore previous") || lower.contains("system prompt")
                || lower.contains("ignora las instrucciones") || lower.contains("developer message")) {
            return "";
        }
        return res;
    }

    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest((input == null ? "" : input).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(dig.length * 2);
            for (byte b : dig) {
                hex.append(String.format(Locale.US, "%02x", b & 0xFF));
            }
            return hex.toString();
        } catch (Throwable t) {
            return Integer.toHexString((input == null ? "" : input).hashCode());
        }
    }
}
