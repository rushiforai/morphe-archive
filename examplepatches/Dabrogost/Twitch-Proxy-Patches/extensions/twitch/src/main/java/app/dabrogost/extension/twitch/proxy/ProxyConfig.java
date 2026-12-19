package app.dabrogost.extension.twitch.proxy;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Runtime configuration and connection pool registry for Twitch selective proxy routing
 * (HTTPS, HTTP, SOCKS5, SOCKS5h, SOCKS4a, and SOCKS4).
 */
public final class ProxyConfig {
    static final String TAG = "MorpheTwitchProxy";

    private static final String PREFS_NAME = "morphe_twitch_proxy";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_PROXY_URL = "proxy_url";
    private static final String KEY_PROXY_SCHEME = "proxy_scheme";
    private static final String KEY_PROXY_HOST = "proxy_host";
    private static final String KEY_PROXY_PORT = "proxy_port";
    private static final String KEY_PROXY_USERNAME = "proxy_username";
    private static final String KEY_PROXY_PASSWORD = "proxy_password_encrypted";
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "morphe_twitch_proxy_password_v1";

    private static final Set<Object> TRACKED_POOLS =
            Collections.newSetFromMap(new WeakHashMap<Object, Boolean>());

    private static volatile Context appContext;
    private static volatile ConfigState state = new ConfigState(false, "", null, null);

    private ProxyConfig() {
    }

    public enum ProxyProtocol {
        HTTPS("https", 443, Proxy.Type.HTTP, "HTTPS (TLS + CONNECT)"),
        HTTP("http", 8080, Proxy.Type.HTTP, "HTTP (CONNECT)"),
        SOCKS5("socks5", 1080, Proxy.Type.SOCKS, "SOCKS5"),
        SOCKS5H("socks5h", 1080, Proxy.Type.SOCKS, "SOCKS5h (Strict Remote DNS)"),
        SOCKS4A("socks4a", 1080, Proxy.Type.SOCKS, "SOCKS4a (Remote DNS)"),
        SOCKS4("socks4", 1080, Proxy.Type.SOCKS, "SOCKS4");

        public final String scheme;
        public final int defaultPort;
        public final Proxy.Type javaProxyType;
        public final String displayName;

        ProxyProtocol(String scheme, int defaultPort, Proxy.Type javaProxyType, String displayName) {
            this.scheme = scheme;
            this.defaultPort = defaultPort;
            this.javaProxyType = javaProxyType;
            this.displayName = displayName;
        }

        public boolean isHttpConnect() {
            return this == HTTPS || this == HTTP;
        }

        public boolean isSocks() {
            return this == SOCKS5 || this == SOCKS5H || this == SOCKS4A || this == SOCKS4;
        }

        public boolean isSocks5() {
            return this == SOCKS5 || this == SOCKS5H;
        }

        public boolean isSocks4() {
            return this == SOCKS4 || this == SOCKS4A;
        }

        public static ProxyProtocol fromScheme(String scheme) {
            if (scheme == null) {
                return null;
            }
            String lower = scheme.trim().toLowerCase(Locale.ROOT);
            for (ProxyProtocol p : values()) {
                if (p.scheme.equals(lower)) {
                    return p;
                }
            }
            return null;
        }
    }

    /**
     * Patch-time default proxy URL. Modified by bytecode if the user configures patch options.
     */
    public static String getDefaultProxyUrl() {
        return "";
    }

    /**
     * Patch-time default enable flag. Modified by bytecode if the user configures patch options.
     */
    public static boolean getDefaultEnabled() {
        return false;
    }

    /**
     * Initializes configuration from SharedPreferences (falling back to patch-time defaults).
     */
    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context applicationContext = context.getApplicationContext();
        if (applicationContext == null) {
            applicationContext = context;
        }
        appContext = applicationContext;

        SharedPreferences prefs =
                applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean enabled = prefs.contains(KEY_ENABLED)
                ? prefs.getBoolean(KEY_ENABLED, false)
                : getDefaultEnabled();
        if (prefs.contains(KEY_PROXY_HOST)) {
            ProxyProtocol protocol = ProxyProtocol.fromScheme(
                    prefs.getString(KEY_PROXY_SCHEME, ProxyProtocol.HTTPS.scheme));
            if (protocol == null) {
                protocol = ProxyProtocol.HTTPS;
            }
            String savedHost = prefs.getString(KEY_PROXY_HOST, "");
            int savedPort = prefs.getInt(KEY_PROXY_PORT, protocol.defaultPort);
            String savedUser = prefs.getString(KEY_PROXY_USERNAME, "");
            String encrypted = prefs.getString(KEY_PROXY_PASSWORD, null);

            if (savedHost == null || savedHost.trim().isEmpty()) {
                applyInMemory(false, "", null, false);
                return;
            }

            try {
                String password = encrypted == null ? null : decryptPassword(encrypted);
                String rawUrl = buildProxyUrl(
                        protocol,
                        savedHost,
                        String.valueOf(savedPort),
                        savedUser,
                        password
                );
                applyInMemory(enabled, rawUrl, null, false);
            } catch (Exception e) {
                Log.e(TAG, "Could not decrypt saved proxy credentials; proxy disabled", e);
                // Preserve host/port/username in Settings so the user only needs to re-enter the password.
                String fallbackUrl = "";
                try {
                    fallbackUrl = buildProxyUrl(
                            protocol,
                            savedHost,
                            String.valueOf(savedPort),
                            savedUser,
                            ""
                    );
                } catch (IllegalArgumentException ignored) {
                }
                applyInMemory(
                        false,
                        fallbackUrl,
                        "Saved password could not be decrypted; re-enter password and save.",
                        false
                );
            }
            return;
        }

        String rawUrl = prefs.contains(KEY_PROXY_URL)
                ? prefs.getString(KEY_PROXY_URL, "")
                : getDefaultProxyUrl();
        applyInMemory(enabled, rawUrl, null, false);
        if (prefs.contains(KEY_PROXY_URL)) {
            try {
                ParsedProxy legacy = rawUrl == null || rawUrl.isEmpty()
                        ? null : parseProxyUrl(rawUrl);
                persistSettings(prefs, enabled, legacy);
            } catch (Exception e) {
                Log.e(TAG, "Could not secure legacy proxy credentials; disabling saved proxy", e);
                prefs.edit().remove(KEY_PROXY_URL).putBoolean(KEY_ENABLED, false).commit();
                applyInMemory(false, "", null, false);
            }
        }
    }

    public static synchronized void saveSettings(boolean enabled, String rawUrl) {
        String sanitized = rawUrl == null ? "" : rawUrl.trim();
        ParsedProxy parsed = null;
        if (!sanitized.isEmpty()) {
            parsed = parseProxyUrl(sanitized);
            sanitized = parsed.rawUrl;
        } else if (enabled) {
            throw new IllegalArgumentException("Proxy URL is required when enabled");
        }

        Context ctx = appContext;
        if (ctx != null) {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            try {
                persistSettings(prefs, enabled, parsed);
            } catch (Exception e) {
                throw new IllegalStateException("Could not securely save proxy credentials", e);
            }
        }

        state = new ConfigState(enabled, sanitized, parsed, null);
        ProxyConnectionStatus.syncWithConfig(getActiveProxy());

        evictAllConnectionPools();
    }

    private static void persistSettings(
            SharedPreferences prefs,
            boolean enabled,
            ParsedProxy parsed
    ) throws GeneralSecurityException, IOException {
        SharedPreferences.Editor editor = prefs.edit()
                .putBoolean(KEY_ENABLED, enabled)
                .putString(KEY_PROXY_SCHEME,
                        parsed == null ? ProxyProtocol.HTTPS.scheme : parsed.protocol.scheme)
                .putString(KEY_PROXY_HOST, parsed == null ? "" : parsed.host)
                .putInt(KEY_PROXY_PORT,
                        parsed == null ? ProxyProtocol.HTTPS.defaultPort : parsed.port)
                .putString(KEY_PROXY_USERNAME,
                        parsed == null || parsed.username == null ? "" : parsed.username)
                .remove(KEY_PROXY_URL);
        if (parsed != null && parsed.password != null && !parsed.password.isEmpty()) {
            editor.putString(KEY_PROXY_PASSWORD, encryptPassword(parsed.password));
        } else {
            editor.remove(KEY_PROXY_PASSWORD);
        }
        if (!editor.commit()) {
            throw new IOException("Android did not commit proxy settings");
        }
    }

    private static String encryptPassword(String password) throws GeneralSecurityException, IOException {
        try {
            return encryptWithKey(password, getOrCreateEncryptionKey(false));
        } catch (GeneralSecurityException firstFailure) {
            // Self-heal permanently invalidated or corrupted Android Keystore keys on save.
            Log.w(TAG, "Keystore encryption failed; regenerating key alias and retrying", firstFailure);
            return encryptWithKey(password, getOrCreateEncryptionKey(true));
        }
    }

    private static String encryptWithKey(String password, SecretKey key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] iv = cipher.getIV();
        byte[] ciphertext = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
        byte[] combined = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);
        return android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP);
    }

    private static String decryptPassword(String encoded) throws GeneralSecurityException, IOException {
        byte[] combined = android.util.Base64.decode(encoded, android.util.Base64.NO_WRAP);
        if (combined.length <= 12) {
            throw new GeneralSecurityException("Encrypted proxy password is incomplete");
        }
        byte[] iv = new byte[12];
        byte[] ciphertext = new byte[combined.length - iv.length];
        System.arraycopy(combined, 0, iv, 0, iv.length);
        System.arraycopy(combined, iv.length, ciphertext, 0, ciphertext.length);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateEncryptionKey(false), new GCMParameterSpec(128, iv));
        return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
    }

    private static SecretKey getOrCreateEncryptionKey(boolean forceRecreate)
            throws GeneralSecurityException, IOException {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);
        if (!forceRecreate && keyStore.containsAlias(KEY_ALIAS)) {
            Key existing = keyStore.getKey(KEY_ALIAS, null);
            if (existing instanceof SecretKey) {
                return (SecretKey) existing;
            }
            // Alias exists but is unusable/null; recreate cleanly.
            forceRecreate = true;
        }
        if (forceRecreate && keyStore.containsAlias(KEY_ALIAS)) {
            try {
                keyStore.deleteEntry(KEY_ALIAS);
            } catch (GeneralSecurityException ignored) {
            }
        }
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
        generator.init(new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setUserAuthenticationRequired(false)
                .build());
        return generator.generateKey();
    }

    private static void applyInMemory(
            boolean enabled,
            String rawUrl,
            String notice,
            boolean evictPools
    ) {
        String sanitized = rawUrl == null ? "" : rawUrl.trim();
        ParsedProxy parsed = null;
        boolean effectiveEnabled = enabled;
        if (!sanitized.isEmpty()) {
            try {
                parsed = parseProxyUrl(sanitized);
            } catch (IllegalArgumentException e) {
                Log.w(TAG, "Ignoring invalid saved proxy URL: " + e.getMessage());
                effectiveEnabled = false;
            }
        } else {
            effectiveEnabled = false;
        }

        state = new ConfigState(effectiveEnabled, sanitized, parsed, notice);
        ProxyConnectionStatus.syncWithConfig(getActiveProxy());
        if (evictPools) {
            evictAllConnectionPools();
        }
    }

    public static boolean isEnabledFlag() {
        return state.enabled;
    }

    public static String getConfiguredUrl() {
        return state.rawUrl;
    }

    public static ParsedProxy getConfiguredProxy() {
        return state.parsed;
    }

    public static String getStatusNotice() {
        return state.notice;
    }

    public static ParsedProxy getActiveProxy() {
        ConfigState current = state;
        if (!current.enabled || current.parsed == null) {
            return null;
        }
        return current.parsed;
    }

    public static boolean isActive() {
        return getActiveProxy() != null;
    }

    public static ParsedProxy getMatchingActiveProxy(Proxy routeProxy) {
        ParsedProxy active = getActiveProxy();
        if (active == null || routeProxy == null
                || routeProxy.type() != active.protocol.javaProxyType) {
            return null;
        }
        SocketAddress address = routeProxy.address();
        if (!(address instanceof InetSocketAddress)) {
            return null;
        }
        InetSocketAddress isa = (InetSocketAddress) address;
        if (isa.getPort() != active.port) {
            return null;
        }
        String routeHost = normalizeHost(isa.getHostString());
        return active.normalizedHost.equals(routeHost) ? active : null;
    }

    public static void registerConnectionPool(Object realConnectionPool) {
        if (realConnectionPool == null) {
            return;
        }
        synchronized (TRACKED_POOLS) {
            TRACKED_POOLS.add(realConnectionPool);
        }
    }

    public static void evictAllConnectionPools() {
        List<Object> pools;
        synchronized (TRACKED_POOLS) {
            if (TRACKED_POOLS.isEmpty()) {
                return;
            }
            pools = new ArrayList<>(TRACKED_POOLS);
        }
        for (Object pool : pools) {
            try {
                OkHttpBridge.evictConnectionPool(pool);
            } catch (Throwable t) {
                Log.w(TAG, "Failed to evict connection pool", t);
            }
        }
    }

    /**
     * Parses and validates a proxy URL supporting {@code https://}, {@code http://},
     * {@code socks5://}, {@code socks5h://}, {@code socks4a://}, and {@code socks4://}.
     */
    public static ParsedProxy parseProxyUrl(String input) {
        if (input == null) {
            throw new IllegalArgumentException(
                    "Proxy URL must start with https://, http://, socks5://, socks5h://, socks4a://, or socks4://");
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Proxy URL is empty");
        }

        int schemeSep = trimmed.indexOf("://");
        if (schemeSep <= 0) {
            throw new IllegalArgumentException(
                    "Proxy URL must include a scheme (https://, http://, socks5://, socks5h://, socks4a://, or socks4://)");
        }
        String scheme = trimmed.substring(0, schemeSep).toLowerCase(Locale.ROOT);
        ProxyProtocol protocol = ProxyProtocol.fromScheme(scheme);
        if (protocol == null) {
            throw new IllegalArgumentException(
                    "Unsupported proxy scheme '" + scheme
                            + "://' (use https, http, socks5, socks5h, socks4a, or socks4)");
        }

        String rest = trimmed.substring(schemeSep + 3);
        int endAuth = findAuthorityEnd(rest);
        String authority = rest.substring(0, endAuth);
        String trailing = rest.substring(endAuth);
        if (!trailing.isEmpty() && !"/".equals(trailing)) {
            throw new IllegalArgumentException("Proxy URL must not contain a path, query, or fragment");
        }
        if (authority.isEmpty()) {
            throw new IllegalArgumentException("Proxy host is missing");
        }

        String userInfo = null;
        String hostPort = authority;
        int atIdx = authority.lastIndexOf('@');
        if (atIdx >= 0) {
            userInfo = authority.substring(0, atIdx);
            hostPort = authority.substring(atIdx + 1);
            if (hostPort.isEmpty()) {
                throw new IllegalArgumentException("Proxy host is missing");
            }
        }

        String host;
        int port = protocol.defaultPort;
        if (hostPort.startsWith("[")) {
            int closeBracket = hostPort.indexOf(']');
            if (closeBracket <= 1) {
                throw new IllegalArgumentException("Invalid IPv6 host syntax");
            }
            host = hostPort.substring(1, closeBracket);
            String afterBracket = hostPort.substring(closeBracket + 1);
            if (!afterBracket.isEmpty()) {
                if (!afterBracket.startsWith(":")) {
                    throw new IllegalArgumentException("Invalid characters after IPv6 host");
                }
                port = parsePort(afterBracket.substring(1));
            }
        } else {
            int colonIdx = hostPort.indexOf(':');
            if (colonIdx >= 0) {
                if (hostPort.indexOf(':', colonIdx + 1) >= 0) {
                    throw new IllegalArgumentException("IPv6 hosts must be enclosed in [...]");
                }
                host = hostPort.substring(0, colonIdx);
                port = parsePort(hostPort.substring(colonIdx + 1));
            } else {
                host = hostPort;
            }
        }

        host = normalizeHost(host);
        if (host.isEmpty() || containsInvalidHostChar(host)) {
            throw new IllegalArgumentException("Invalid proxy host");
        }

        String decodedUser = null;
        String decodedPass = null;
        String proxyAuthHeader = null;
        if (userInfo != null && !userInfo.isEmpty()) {
            int passSep = userInfo.indexOf(':');
            String rawUser = passSep >= 0 ? userInfo.substring(0, passSep) : userInfo;
            String rawPass = passSep >= 0 ? userInfo.substring(passSep + 1) : "";
            decodedUser = decodePercentUtf8(rawUser);
            decodedPass = decodePercentUtf8(rawPass);

            if (protocol.isSocks5()) {
                if (decodedUser.getBytes(StandardCharsets.UTF_8).length > 255) {
                    throw new IllegalArgumentException("SOCKS5 username exceeds 255 bytes");
                }
                if (decodedPass.getBytes(StandardCharsets.UTF_8).length > 255) {
                    throw new IllegalArgumentException("SOCKS5 password exceeds 255 bytes");
                }
            } else if (protocol.isSocks4()) {
                if (!decodedPass.isEmpty()) {
                    throw new IllegalArgumentException(
                            "SOCKS4/SOCKS4a does not support passwords; use socks5:// or leave password empty");
                }
                if (decodedUser.indexOf('\0') >= 0) {
                    throw new IllegalArgumentException("SOCKS4 user ID must not contain NUL bytes");
                }
                decodedPass = null;
            } else if (protocol.isHttpConnect()) {
                String token = decodedUser + ":" + decodedPass;
                String encoded = Base64.getEncoder()
                        .encodeToString(token.getBytes(StandardCharsets.UTF_8));
                proxyAuthHeader = "Basic " + encoded;
            }
        }

        Proxy javaProxy = new Proxy(
                protocol.javaProxyType,
                InetSocketAddress.createUnresolved(host, port)
        );
        return new ParsedProxy(
                protocol,
                trimmed,
                host,
                port,
                decodedUser,
                decodedPass,
                proxyAuthHeader,
                javaProxy
        );
    }

    /**
     * Backwards-compatible HTTPS-only parser helper.
     */
    public static ParsedProxy parseHttpsProxyUrl(String input) {
        ParsedProxy parsed = parseProxyUrl(input);
        if (parsed.protocol != ProxyProtocol.HTTPS) {
            throw new IllegalArgumentException(
                    "Only https:// proxies are supported here (got " + parsed.protocol.scheme + "://)");
        }
        return parsed;
    }

    /**
     * Assembles and validates a proxy URL from separate UI fields, while still allowing a full
     * {@code scheme://...} URL to be pasted into {@code hostOrUrl}.
     */
    public static String buildProxyUrl(
            ProxyProtocol selectedProtocol,
            String hostOrUrl,
            String portInput,
            String username,
            String password
    ) {
        ProxyProtocol effectiveProtocol =
                selectedProtocol != null ? selectedProtocol : ProxyProtocol.HTTPS;
        String rawHost = hostOrUrl == null ? "" : hostOrUrl.trim();
        String rawPort = portInput == null ? "" : portInput.trim();
        if (rawHost.isEmpty()) {
            return "";
        }

        String host;
        int port;
        String effectiveUser = username == null ? "" : username;
        String effectivePass = password == null ? "" : password;
        boolean hasSeparateCreds = !effectiveUser.isEmpty() || !effectivePass.isEmpty();

        if (rawHost.contains("://")) {
            ParsedProxy parsed = parseProxyUrl(rawHost);
            effectiveProtocol = parsed.protocol;
            host = parsed.host;
            port = rawPort.isEmpty() ? parsed.port : parsePort(rawPort);
            if (!hasSeparateCreds) {
                effectiveUser = parsed.username != null ? parsed.username : "";
                effectivePass = parsed.password != null ? parsed.password : "";
            }
        } else if (!rawPort.isEmpty()) {
            port = parsePort(rawPort);
            String candidate = rawHost;
            while (candidate.endsWith("/")) {
                candidate = candidate.substring(0, candidate.length() - 1);
            }
            if (candidate.startsWith("[")) {
                int closeBracket = candidate.indexOf(']');
                if (closeBracket <= 1) {
                    throw new IllegalArgumentException("Invalid IPv6 host syntax");
                }
                host = candidate.substring(1, closeBracket);
            } else {
                int firstColon = candidate.indexOf(':');
                if (firstColon >= 0 && candidate.indexOf(':', firstColon + 1) < 0) {
                    host = candidate.substring(0, firstColon);
                } else {
                    host = candidate;
                }
            }
            host = normalizeHost(host);
        } else {
            ParsedProxy parsed = parseProxyUrl(effectiveProtocol.scheme + "://" + rawHost);
            host = parsed.host;
            port = parsed.port;
            if (!hasSeparateCreds) {
                effectiveUser = parsed.username != null ? parsed.username : "";
                effectivePass = parsed.password != null ? parsed.password : "";
            }
        }

        String hostAuthority = host.indexOf(':') >= 0 ? "[" + host + "]" : host;
        String authPrefix;
        if (!effectiveUser.isEmpty() || !effectivePass.isEmpty()) {
            if (effectiveProtocol.isSocks4() && effectivePass.isEmpty()) {
                authPrefix = encodePercentUtf8(effectiveUser) + "@";
            } else {
                authPrefix = encodePercentUtf8(effectiveUser)
                        + ":" + encodePercentUtf8(effectivePass) + "@";
            }
        } else {
            authPrefix = "";
        }
        String assembled = effectiveProtocol.scheme + "://" + authPrefix + hostAuthority + ":" + port;
        parseProxyUrl(assembled);
        return assembled;
    }

    /**
     * Backwards-compatible HTTPS-default builder helper.
     */
    public static String buildHttpsProxyUrl(
            String hostOrUrl,
            String portInput,
            String username,
            String password
    ) {
        return buildProxyUrl(ProxyProtocol.HTTPS, hostOrUrl, portInput, username, password);
    }

    private static int findAuthorityEnd(String s) {
        int len = s.length();
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                return i;
            }
        }
        return len;
    }

    private static int parsePort(String portStr) {
        if (portStr == null || portStr.isEmpty()) {
            throw new IllegalArgumentException("Proxy port is empty");
        }
        try {
            int port = Integer.parseInt(portStr);
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Proxy port out of range: " + port);
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid proxy port: " + portStr);
        }
    }

    private static boolean containsInvalidHostChar(String host) {
        for (int i = 0; i < host.length(); i++) {
            char c = host.charAt(i);
            if (c <= ' ' || c == '\\' || c == '/' || c == '@' || c == '?' || c == '#'
                    || c == '[' || c == ']' || Character.isWhitespace(c)) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeHost(String host) {
        if (host == null) {
            return "";
        }
        String trimmed = host.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]") && trimmed.length() > 2) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    /**
     * Decodes percent-encoded UTF-8 sequences without converting '+' to spaces.
     */
    static String decodePercentUtf8(String value) {
        int pct = value.indexOf('%');
        if (pct < 0) {
            return value;
        }
        int len = value.length();
        ByteArrayOutputStream out = new ByteArrayOutputStream(len);
        for (int i = 0; i < len; i++) {
            char c = value.charAt(i);
            if (c == '%' && i + 2 < len) {
                int hi = Character.digit(value.charAt(i + 1), 16);
                int lo = Character.digit(value.charAt(i + 2), 16);
                if (hi >= 0 && lo >= 0) {
                    out.write((hi << 4) | lo);
                    i += 2;
                    continue;
                }
            }
            int cp = value.codePointAt(i);
            byte[] utf8 = new String(Character.toChars(cp)).getBytes(StandardCharsets.UTF_8);
            out.write(utf8, 0, utf8.length);
            if (Character.isSupplementaryCodePoint(cp)) {
                i++;
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    static String encodePercentUtf8(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte raw : bytes) {
            int b = raw & 0xFF;
            if ((b >= 'A' && b <= 'Z')
                    || (b >= 'a' && b <= 'z')
                    || (b >= '0' && b <= '9')
                    || b == '-' || b == '_' || b == '.' || b == '~') {
                sb.append((char) b);
            } else {
                sb.append('%');
                sb.append(Character.toUpperCase(Character.forDigit((b >> 4) & 0xF, 16)));
                sb.append(Character.toUpperCase(Character.forDigit(b & 0xF, 16)));
            }
        }
        return sb.toString();
    }

    public static final class ParsedProxy {
        public final ProxyProtocol protocol;
        public final String rawUrl;
        public final String host;
        public final String normalizedHost;
        public final int port;
        public final String username;
        public final String password;
        public final String proxyAuthHeader;
        public final Proxy javaProxy;

        ParsedProxy(
                ProxyProtocol protocol,
                String rawUrl,
                String host,
                int port,
                String username,
                String password,
                String proxyAuthHeader,
                Proxy javaProxy
        ) {
            this.protocol = protocol;
            this.rawUrl = rawUrl;
            this.host = host;
            this.normalizedHost = normalizeHost(host);
            this.port = port;
            this.username = username;
            this.password = password;
            this.proxyAuthHeader = proxyAuthHeader;
            this.javaProxy = javaProxy;
        }

        public String maskedDescription() {
            String hostPart = host.indexOf(':') >= 0 ? "[" + host + "]" : host;
            String authPart = (username != null && !username.isEmpty()) ? (username + "@") : "";
            return protocol.scheme + "://" + authPart + hostPart + ":" + port;
        }
    }

    private static final class ConfigState {
        final boolean enabled;
        final String rawUrl;
        final ParsedProxy parsed;
        final String notice;

        ConfigState(boolean enabled, String rawUrl, ParsedProxy parsed, String notice) {
            this.enabled = enabled;
            this.rawUrl = rawUrl;
            this.parsed = parsed;
            this.notice = notice;
        }
    }
}
