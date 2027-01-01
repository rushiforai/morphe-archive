package app.mcpengu.extension.sbraccount;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.util.LruCache;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.GZIPInputStream;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Pure-Java TLS/ALPN HTTP/2 + HPACK + Protobuf gRPC client for Samsung Cloud SCS
 * ({@code scs-config-use2.bixbyllm.com} and {@code scs-use2.bixbyllm.com}).
 *
 * <p>Compiles strictly against {@code android.jar} with zero external dependencies.
 */
public final class SamsungScsGrpcClient {
    private static final String TAG = "app.mcpengu.sbr.ScsGrpc";

    private static final String DEFAULT_API_KEY_RAW = "CMpLBsNxP89w4YBP";
    private static final String DEFAULT_SIGNING_KEY =
            "34DF0E7A9F1CF1892E45C056B4973CD81CCF148A4050D11AEA4AC5A65F900A42";
    private static final String DEFAULT_APP_ID = "4oe3617251";
    private static final String DEFAULT_SERVER_URL = "us-auth2.samsungosp.com";
    private static final String CONFIG_HOST = "scs-config-use2.bixbyllm.com";
    private static final String DEFAULT_LLM_HOST = "scs-use2.bixbyllm.com";

    private static final long ENDPOINT_CACHE_TTL_MS = 6L * 60L * 60L * 1000L;
    private static final long SUPPORT_LANG_CACHE_TTL_MS = 60L * 60L * 1000L;
    private static final long FALLBACK_CACHE_TTL_MS = 10L * 60L * 1000L;
    private static final long RPC_TIMEOUT_MS = 45_000L;

    private static final AtomicLong sRequestIdCounter = new AtomicLong(System.currentTimeMillis());
    private static final ConcurrentHashMap<String, Http2Connection> sConnections =
            new ConcurrentHashMap<>();
    private static volatile LruCache<String, String> sTranslateCache;

    private static LruCache<String, String> translateCache() {
        LruCache<String, String> c = sTranslateCache;
        if (c == null) {
            try {
                c = new LruCache<>(512);
                sTranslateCache = c;
            } catch (Throwable ignored) {
            }
        }
        return c;
    }

    private static volatile String sHashedApiKey;
    private static volatile String sCachedLlmHost;
    private static volatile long sCachedLlmHostTime;
    private static volatile String sCachedSupportLangJson;
    private static volatile long sCachedSupportLangTime;
    private static volatile String sCachedLlmSupportLangJson;
    private static volatile long sCachedLlmSupportLangTime;

    public static final class ScsResultItem {
        public final String content;
        public final String safety;
        public final String modelAlias;

        public ScsResultItem(String content, String safety, String modelAlias) {
            this.content = content != null ? content : "";
            this.safety = safety != null ? safety : "";
            this.modelAlias = modelAlias != null ? modelAlias : "";
        }
    }

    public static final class GrpcException extends IOException {
        public final int errorCode;

        public GrpcException(int errorCode, String message) {
            super(message != null ? message : ("gRPC error " + errorCode));
            this.errorCode = errorCode;
        }
    }

    private SamsungScsGrpcClient() {
    }

    // -------------------------------------------------------------------------
    // Public High-Level RPCs
    // -------------------------------------------------------------------------

    public static List<ScsResultItem> summarize(
            Context ctx,
            Map<String, String> callerHeaders,
            String inputText,
            String levelStr,
            String subTaskStr,
            Map<String, String> extraPrompt) throws IOException {
        byte[] reqPayload = encodeScsSummarizeRequest(inputText, levelStr, subTaskStr, extraPrompt);
        String host = resolveLlmHost(ctx);
        byte[] respBytes = executeScsStreamWithRetry(ctx, host, callerHeaders, reqPayload);
        List<ScsResultItem> items = parseLanguageResponseList(respBytes);
        if (ctx != null && !items.isEmpty()) {
            StringBuilder combined = new StringBuilder();
            for (ScsResultItem item : items) {
                combined.append(item.content);
            }
            String content = combined.toString();
            if (!TextUtils.isEmpty(content)) {
                OfflineAiEngine.putCachedSummary(
                        ctx,
                        OfflineAiEngine.buildSummaryCacheKey(
                                inputText, levelStr, subTaskStr, extraPrompt),
                        content);
            }
        }
        return items;
    }

    public static String translateSingle(
            Context ctx,
            Map<String, String> callerHeaders,
            String text,
            String fromLang,
            String toLang) throws IOException {
        if (TextUtils.isEmpty(text) || TextUtils.isEmpty(text.trim())) {
            return text != null ? text : "";
        }
        String normFrom = normalizeLangCode(fromLang);
        String normTo = normalizeLangCode(toLang);
        if (normFrom.equalsIgnoreCase(normTo)) {
            return text;
        }
        String cacheKey = normFrom + "|" + normTo + "|" + text;
        LruCache<String, String> memCache = translateCache();
        String cached = memCache != null ? memCache.get(cacheKey) : null;
        if (cached != null) {
            return cached;
        }

        byte[] reqPayload = encodeScsTranslateRequest(text, normFrom, normTo, null);
        String host = resolveLlmHost(ctx);
        byte[] respBytes = executeScsStreamWithRetry(ctx, host, callerHeaders, reqPayload);
        List<ScsResultItem> items = parseLanguageResponseList(respBytes);
        StringBuilder sb = new StringBuilder();
        for (ScsResultItem item : items) {
            sb.append(item.content);
        }
        String result = sb.toString();
        if (!TextUtils.isEmpty(result)) {
            if (memCache != null) memCache.put(cacheKey, result);
            OfflineAiEngine.putCachedTranslation(ctx, normFrom, normTo, text, result);
        }
        return result;
    }

    public static List<ScsResultItem> translateList(
            Context ctx,
            Map<String, String> callerHeaders,
            List<String> texts,
            String fromLang,
            String toLang,
            Map<String, String> extraPrompt) throws IOException {
        String normFrom = normalizeLangCode(fromLang);
        String normTo = normalizeLangCode(toLang);
        LruCache<String, String> memCache = translateCache();
        byte[] reqPayload = encodeScsTranslateListRequest(texts, normFrom, normTo, extraPrompt);
        String host = resolveLlmHost(ctx);
        byte[] respBytes = executeScsStreamWithRetry(ctx, host, callerHeaders, reqPayload);
        List<ScsResultItem> items = parseLanguageResponseList(respBytes);
        if (ctx != null && texts != null && items.size() == texts.size()) {
            for (int i = 0; i < texts.size(); i++) {
                String src = texts.get(i);
                String dst = items.get(i).content;
                if (!TextUtils.isEmpty(src) && !TextUtils.isEmpty(dst)) {
                    if (memCache != null) memCache.put(normFrom + "|" + normTo + "|" + src, dst);
                    OfflineAiEngine.putCachedTranslation(ctx, normFrom, normTo, src, dst);
                }
            }
        }
        return items;
    }

    public static String getTranslateSupportLanguage(
            Context ctx, Map<String, String> callerHeaders) {
        long now = System.currentTimeMillis();
        if (sCachedSupportLangJson != null && now - sCachedSupportLangTime < SUPPORT_LANG_CACHE_TTL_MS) {
            return sCachedSupportLangJson;
        }
        if (ctx != null && !SamsungAiExternalBridge.canUseCloudAi(ctx)) {
            return sCachedSupportLangJson != null
                    ? sCachedSupportLangJson : FALLBACK_TRANSLATE_SUPPORT_LANG_JSON;
        }
        try {
            Map<String, String> headers = buildHeaders(ctx, callerHeaders, false);
            GrpcResponse resp = unaryGrpc(
                    CONFIG_HOST,
                    "/scs.config.ScsConfig/GetTranslateSupportLanguage",
                    headers,
                    new byte[0]);
            if (resp.payloads.size() > 0) {
                String info = parseTranslateSupportLangResponse(resp.payloads.get(0));
                if (!TextUtils.isEmpty(info) && info.contains("translateSupportLanguageInfo")) {
                    sCachedSupportLangJson = info;
                    sCachedSupportLangTime = now;
                    return info;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "GetTranslateSupportLanguage failed, using fallback", t);
        }
        sCachedSupportLangJson = FALLBACK_TRANSLATE_SUPPORT_LANG_JSON;
        sCachedSupportLangTime = now - (SUPPORT_LANG_CACHE_TTL_MS - FALLBACK_CACHE_TTL_MS);
        return FALLBACK_TRANSLATE_SUPPORT_LANG_JSON;
    }

    public static String getLlmSupportLanguage(
            Context ctx, Map<String, String> callerHeaders) {
        long now = System.currentTimeMillis();
        if (sCachedLlmSupportLangJson != null && now - sCachedLlmSupportLangTime < SUPPORT_LANG_CACHE_TTL_MS) {
            return sCachedLlmSupportLangJson;
        }
        if (ctx != null && !SamsungAiExternalBridge.canUseCloudAi(ctx)) {
            return sCachedLlmSupportLangJson != null
                    ? sCachedLlmSupportLangJson : FALLBACK_LLM_SUPPORT_LANG_JSON;
        }
        try {
            Map<String, String> headers = buildHeaders(ctx, callerHeaders, false);
            GrpcResponse resp = unaryGrpc(
                    CONFIG_HOST,
                    "/scs.config.ScsConfig/GetLLMSupportLanguageList",
                    headers,
                    new byte[0]);
            if (!resp.payloads.isEmpty()) {
                String info = parseStringField(resp.payloads.get(0), 1);
                if (!TextUtils.isEmpty(info)) {
                    sCachedLlmSupportLangJson = info;
                    sCachedLlmSupportLangTime = now;
                    return info;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "GetLLMSupportLanguageList failed, using fallback", t);
        }
        sCachedLlmSupportLangJson = FALLBACK_LLM_SUPPORT_LANG_JSON;
        sCachedLlmSupportLangTime = now - (SUPPORT_LANG_CACHE_TTL_MS - FALLBACK_CACHE_TTL_MS);
        return FALLBACK_LLM_SUPPORT_LANG_JSON;
    }

    public static String getConfig(Context ctx, Map<String, String> callerHeaders) {
        if (ctx != null && !SamsungAiExternalBridge.canUseCloudAi(ctx)) {
            return "{}";
        }
        try {
            Map<String, String> headers = buildHeaders(ctx, callerHeaders, false);
            ProtoWriter pw = new ProtoWriter();
            pw.writeVarint(1, 0);
            pw.writeString(2, SamsungAccountBridge.getOriginalSbrowserPackageName());
            pw.writeString(3, Locale.getDefault().toLanguageTag());
            pw.writeString(4, getCountryIso2());
            GrpcResponse resp = unaryGrpc(
                    CONFIG_HOST,
                    "/scs.config.ScsConfig/GetConfig",
                    headers,
                    pw.toByteArray());
            if (!resp.payloads.isEmpty()) {
                String cfg = parseStringField(resp.payloads.get(0), 1);
                if (!TextUtils.isEmpty(cfg)) {
                    return cfg;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "GetConfig failed, using fallback", t);
        }
        return "{}";
    }

    public static String resolveLlmHost(Context ctx) {
        long now = System.currentTimeMillis();
        if (sCachedLlmHost != null && now - sCachedLlmHostTime < ENDPOINT_CACHE_TTL_MS) {
            return sCachedLlmHost;
        }
        try {
            Map<String, String> headers = buildHeaders(ctx, null, false);
            GrpcResponse resp = unaryGrpc(
                    CONFIG_HOST,
                    "/scs.config.ScsConfig/GetEndpoint",
                    headers,
                    new byte[0]);
            if (!resp.payloads.isEmpty()) {
                String endpoint = parseEndpointResponse(resp.payloads.get(0));
                if (!TextUtils.isEmpty(endpoint)) {
                    String host = stripSchemeAndPort(endpoint);
                    if (isTrustedLlmHost(host)) {
                        sCachedLlmHost = host;
                        sCachedLlmHostTime = now;
                        Log.i(TAG, "Resolved LLM host: " + host);
                        return host;
                    }
                    Log.w(TAG, "Ignoring untrusted LLM host from GetEndpoint");
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "GetEndpoint failed, falling back to " + DEFAULT_LLM_HOST, t);
        }
        sCachedLlmHost = DEFAULT_LLM_HOST;
        sCachedLlmHostTime = now - (ENDPOINT_CACHE_TTL_MS - FALLBACK_CACHE_TTL_MS);
        return DEFAULT_LLM_HOST;
    }

    private static boolean isTrustedLlmHost(String host) {
        if (TextUtils.isEmpty(host) || host.length() > 253) return false;
        String lower = host.toLowerCase(Locale.US);
        if (!lower.endsWith(".bixbyllm.com") && !"bixbyllm.com".equals(lower)) {
            return false;
        }
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-')) {
                return false;
            }
        }
        return true;
    }

    private static String stripSchemeAndPort(String endpoint) {
        String h = endpoint.trim();
        if (h.startsWith("https://")) h = h.substring(8);
        else if (h.startsWith("http://")) h = h.substring(7);
        int slash = h.indexOf('/');
        if (slash > 0) h = h.substring(0, slash);
        int colon = h.indexOf(':');
        if (colon > 0) h = h.substring(0, colon);
        return h;
    }

    private static byte[] executeScsStreamWithRetry(
            Context ctx,
            String host,
            Map<String, String> callerHeaders,
            byte[] reqPayload) throws IOException {
        Map<String, String> headers = buildHeaders(ctx, callerHeaders, false);
        try {
            GrpcResponse resp = unaryGrpc(host, "/scs.Scs/ScsLanguageStream", headers, reqPayload);
            return concatPayloads(resp.payloads);
        } catch (GrpcException ge) {
            if (isAuthError(ge.errorCode)) {
                Log.w(TAG, "Auth error (" + ge.errorCode + "), refreshing Samsung Account token and retrying");
                Map<String, String> refreshedHeaders = buildHeaders(ctx, callerHeaders, true);
                GrpcResponse resp = unaryGrpc(host, "/scs.Scs/ScsLanguageStream", refreshedHeaders, reqPayload);
                return concatPayloads(resp.payloads);
            }
            throw ge;
        }
    }

    private static boolean isAuthError(int code) {
        return code == 16 || code == 401 || code == 403 || code == 1001 || code == 1002
                || code == 2200 || code == 2201;
    }

    private static byte[] concatPayloads(List<byte[]> payloads) throws IOException {
        if (payloads.isEmpty()) return new byte[0];
        if (payloads.size() == 1) return payloads.get(0);
        // Merge multiple streamed ScsLanguageResponse frames if server streams chunks
        List<ScsResultItem> combined = new ArrayList<>();
        StringBuilder textBuf = new StringBuilder();
        String lastModel = "";
        String lastSafety = "";
        for (byte[] p : payloads) {
            for (ScsResultItem item : parseLanguageResponseList(p)) {
                textBuf.append(item.content);
                if (!TextUtils.isEmpty(item.modelAlias)) lastModel = item.modelAlias;
                if (!TextUtils.isEmpty(item.safety)) lastSafety = item.safety;
            }
        }
        combined.add(new ScsResultItem(textBuf.toString(), lastSafety, lastModel));
        // Re-encode into single ScsLanguageResponse bytes
        ProtoWriter itemW = new ProtoWriter();
        itemW.writeString(1, combined.get(0).content);
        if (!TextUtils.isEmpty(lastSafety)) itemW.writeString(2, lastSafety);
        ProtoWriter dataW = new ProtoWriter();
        dataW.writeBytes(1, itemW.toByteArray());
        if (!TextUtils.isEmpty(lastModel)) dataW.writeString(9, lastModel);
        ProtoWriter respW = new ProtoWriter();
        respW.writeBytes(1, dataW.toByteArray());
        return respW.toByteArray();
    }

    // -------------------------------------------------------------------------
    // Headers & Credentials
    // -------------------------------------------------------------------------

    private static Map<String, String> buildHeaders(
            Context ctx, Map<String, String> callerHeaders, boolean forceTokenRefresh) {
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        map.put("request-id", String.valueOf(nextRequestId()));
        map.put("country-code", getCountryIso2());
        map.put("device-locale", Locale.getDefault().toLanguageTag());
        map.put("device-type", "mobile");
        boolean normalizeDevice = !SamsungAiExternalBridge.isSamsungDevice()
                || Build.VERSION.SDK_INT < 34;
        map.put("device-model", normalizeDevice
                ? "SM-S938B" : (Build.MODEL != null ? Build.MODEL : "Android"));
        map.put("device-os-type", "Android");
        map.put("device-os-ver", normalizeDevice ? "35" : String.valueOf(Build.VERSION.SDK_INT));
        map.put("device-one-ui-ver", resolveOneUiVersionString());

        if (callerHeaders != null) {
            for (Map.Entry<String, String> e : callerHeaders.entrySet()) {
                if (e.getKey() != null && e.getValue() != null) {
                    map.put(e.getKey().toLowerCase(Locale.US), e.getValue());
                }
            }
        }

        // Enforce original package name & CLOUD mode for Samsung Cloud SCS
        map.put("package-name", SamsungAccountBridge.getOriginalSbrowserPackageName());
        map.put("request-type", "CLOUD");

        if (TextUtils.isEmpty(map.get("api-key"))) {
            map.put("api-key", getHashedApiKey());
        }
        if (TextUtils.isEmpty(map.get("package-signing-key"))) {
            map.put("package-signing-key", DEFAULT_SIGNING_KEY);
        }
        if (TextUtils.isEmpty(map.get("ssp-app-id"))) {
            map.put("ssp-app-id", DEFAULT_APP_ID);
        }
        if (TextUtils.isEmpty(map.get("ssp-account-type"))) {
            map.put("ssp-account-type", "B2C");
        }
        if (TextUtils.isEmpty(map.get("ssp-server-url"))) {
            map.put("ssp-server-url", DEFAULT_SERVER_URL);
        }

        if (forceTokenRefresh || TextUtils.isEmpty(map.get("ssp-access-token"))) {
            SamsungAccountBridge.AccountAuthInfo auth =
                    SamsungAccountBridge.getValidAccountAuthBlocking(ctx, forceTokenRefresh);
            if (auth != null) {
                if (!TextUtils.isEmpty(auth.accessToken)) {
                    map.put("ssp-access-token", auth.accessToken);
                }
                if (!TextUtils.isEmpty(auth.userId)) {
                    map.put("ssp-user-id", auth.userId);
                }
            }
        }
        if (TextUtils.isEmpty(map.get("ssp-user-id"))) {
            String uid = SamsungAccountBridge.getSamsungAccountId();
            if (!TextUtils.isEmpty(uid)) {
                map.put("ssp-user-id", uid);
            }
        }
        return map;
    }

    private static long nextRequestId() {
        long now = System.currentTimeMillis();
        while (true) {
            long prev = sRequestIdCounter.get();
            long next = now > prev ? now : prev + 1;
            if (sRequestIdCounter.compareAndSet(prev, next)) {
                return next;
            }
        }
    }

    private static String getCountryIso2() {
        String c = Locale.getDefault().getCountry();
        if (!TextUtils.isEmpty(c) && c.length() == 2) {
            return c.toUpperCase(Locale.US);
        }
        return "US";
    }

    private static volatile String sCachedOneUiVersion;

    private static String resolveOneUiVersionString() {
        String cached = sCachedOneUiVersion;
        if (cached != null) return cached;
        String res = "8.5";
        try {
            Class<?> pi = Class.forName(
                    "com.sec.sbrowser.spl.util.PlatformInfo",
                    false,
                    SamsungScsGrpcClient.class.getClassLoader());
            int ver = pi.getField("ONEUI_VERSION").getInt(null);
            if (ver >= 80500) {
                int major = ver / 10000;
                int minor = (ver % 10000) / 100;
                res = major + "." + minor;
            }
        } catch (Throwable ignored) {
        }
        sCachedOneUiVersion = res;
        return res;
    }

    private static String getHashedApiKey() {
        if (sHashedApiKey != null) return sHashedApiKey;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = DEFAULT_API_KEY_RAW.getBytes(StandardCharsets.UTF_8);
            for (int i = 0; i < 7; i++) {
                bytes = md.digest(bytes);
            }
            char[] hex = new char[bytes.length * 2];
            char[] digits = "0123456789abcdef".toCharArray();
            for (int i = 0; i < bytes.length; i++) {
                int v = bytes[i] & 0xFF;
                hex[i * 2] = digits[v >>> 4];
                hex[i * 2 + 1] = digits[v & 0x0F];
            }
            sHashedApiKey = new String(hex);
            return sHashedApiKey;
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    public static String normalizeLangCode(String code) {
        if (TextUtils.isEmpty(code)) return "en";
        String c = code.trim().toLowerCase(Locale.US);
        if ("iw".equals(c)) return "he";
        if ("in".equals(c)) return "id";
        if ("jp".equals(c)) return "ja";
        if ("nb".equals(c) || "nn".equals(c)) return "no";
        if ("fl".equals(c)) return "tl";
        if ("zh-cn".equals(c) || "zh-hans".equals(c) || "zh_cn".equals(c) || "zh".equals(c)) {
            return "zh";
        }
        if ("zh-tw".equals(c) || "zh-hant".equals(c) || "zh_tw".equals(c) || "zhtw".equals(c) || "tc".equals(c)) {
            return "zh-TW";
        }
        if ("zh-hk".equals(c) || "zh_hk".equals(c) || "zhhk".equals(c)) {
            return "zh-HK";
        }
        if ("ptbr".equals(c) || "pt-br".equals(c) || "pt_br".equals(c) || "ptpt".equals(c)) {
            return "pt";
        }
        if ("esmx".equals(c) || "esus".equals(c)) {
            return "es";
        }
        if ("frca".equals(c)) {
            return "fr";
        }
        if ("enau".equals(c) || "engb".equals(c) || "enin".equals(c)) {
            return "en";
        }
        int dash = c.indexOf('-');
        if (dash > 0) c = c.substring(0, dash);
        int under = c.indexOf('_');
        if (under > 0) c = c.substring(0, under);
        if ("iw".equals(c)) return "he";
        if ("in".equals(c)) return "id";
        if ("nb".equals(c) || "nn".equals(c)) return "no";
        return c;
    }

    // -------------------------------------------------------------------------
    // Protobuf Encoding & Decoding
    // -------------------------------------------------------------------------

    private static byte[] encodeScsSummarizeRequest(
            String inputText, String levelStr, String subTaskStr, Map<String, String> extraPrompt) {
        ProtoWriter dataReq = new ProtoWriter();
        dataReq.writeString(1, inputText != null ? inputText : "");

        ProtoWriter sumW = new ProtoWriter();
        sumW.writeBytes(1, dataReq.toByteArray());
        sumW.writeVarint(2, mapSummarizeLevel(levelStr));
        sumW.writeVarint(3, mapSummarizeSubTask(subTaskStr));

        ProtoWriter scsReq = new ProtoWriter();
        scsReq.writeBytes(1, sumW.toByteArray());
        writePromptParams(scsReq, extraPrompt);
        scsReq.writeVarint(21, 0); // streamMode = false
        return scsReq.toByteArray();
    }

    private static byte[] encodeScsTranslateRequest(
            String text, String fromLang, String toLang, Map<String, String> extraPrompt) {
        ProtoWriter dataReq = new ProtoWriter();
        dataReq.writeString(1, text != null ? text : "");

        ProtoWriter trW = new ProtoWriter();
        trW.writeBytes(1, dataReq.toByteArray());
        trW.writeString(2, fromLang);
        trW.writeString(3, toLang);

        ProtoWriter scsReq = new ProtoWriter();
        scsReq.writeBytes(2, trW.toByteArray());
        writePromptParams(scsReq, extraPrompt);
        scsReq.writeVarint(21, 0);
        return scsReq.toByteArray();
    }

    private static byte[] encodeScsTranslateListRequest(
            List<String> texts, String fromLang, String toLang, Map<String, String> extraPrompt) {
        ProtoWriter listReq = new ProtoWriter();
        if (texts != null) {
            for (String t : texts) {
                listReq.writeString(1, t != null ? t : "");
            }
        }
        ProtoWriter trW = new ProtoWriter();
        trW.writeBytes(5, listReq.toByteArray());
        trW.writeString(2, fromLang);
        trW.writeString(3, toLang);

        ProtoWriter scsReq = new ProtoWriter();
        scsReq.writeBytes(2, trW.toByteArray());
        writePromptParams(scsReq, extraPrompt);
        scsReq.writeVarint(21, 0);
        return scsReq.toByteArray();
    }

    private static void writePromptParams(ProtoWriter scsReq, Map<String, String> extraPrompt) {
        if (extraPrompt == null || extraPrompt.isEmpty()) return;
        ProtoWriter ppW = new ProtoWriter();
        for (Map.Entry<String, String> e : extraPrompt.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            ProtoWriter entryW = new ProtoWriter();
            entryW.writeString(1, e.getKey());
            entryW.writeString(2, e.getValue());
            ppW.writeBytes(1, entryW.toByteArray());
        }
        scsReq.writeBytes(20, ppW.toByteArray());
    }

    private static int mapSummarizeLevel(String levelStr) {
        if (levelStr == null) return 2; // BRIEFLY
        String s = levelStr.trim().toUpperCase(Locale.US);
        if ("IN_MORE_DETAIL".equals(s) || "0".equals(s)) return 0;
        if ("IN_DETAIL".equals(s) || "DETAIL".equals(s) || "1".equals(s)) return 1;
        if ("MORE_BRIEFLY".equals(s) || "3".equals(s)) return 3;
        return 2; // BRIEFLY
    }

    private static int mapSummarizeSubTask(String subTaskStr) {
        if (subTaskStr == null) return 0; // ARTICLE
        String s = subTaskStr.trim().toUpperCase(Locale.US);
        if ("CONFERENCE".equals(s) || "1".equals(s)) return 1;
        if ("LECTURE".equals(s) || "2".equals(s)) return 2;
        if ("DIALOGUE".equals(s) || "3".equals(s)) return 3;
        return 0; // ARTICLE
    }

    private static List<ScsResultItem> parseLanguageResponseList(byte[] data) throws IOException {
        List<ScsResultItem> out = new ArrayList<>();
        if (data == null || data.length == 0) return out;
        ProtoReader r = new ProtoReader(data);
        byte[] responseDataBytes = null;
        String resultCode = "";
        String resultMessage = "";
        while (r.hasRemaining()) {
            int tag = r.readVarint32();
            int field = tag >>> 3;
            int wire = tag & 7;
            if (field == 1 && wire == 2) {
                responseDataBytes = r.readLengthDelimited();
            } else if (field == 10 && wire == 2) {
                resultCode = r.readString();
            } else if (field == 11 && wire == 2) {
                resultMessage = r.readString();
            } else {
                r.skipField(wire);
            }
        }
        if (responseDataBytes != null) {
            String modelAlias = "";
            List<byte[]> resultItems = new ArrayList<>();
            ProtoReader dr = new ProtoReader(responseDataBytes);
            while (dr.hasRemaining()) {
                int tag = dr.readVarint32();
                int field = tag >>> 3;
                int wire = tag & 7;
                if (field == 1 && wire == 2) {
                    resultItems.add(dr.readLengthDelimited());
                } else if (field == 9 && wire == 2) {
                    modelAlias = dr.readString();
                } else {
                    dr.skipField(wire);
                }
            }
            for (byte[] itemBytes : resultItems) {
                String content = "";
                String safety = "";
                ProtoReader ir = new ProtoReader(itemBytes);
                while (ir.hasRemaining()) {
                    int tag = ir.readVarint32();
                    int field = tag >>> 3;
                    int wire = tag & 7;
                    if (field == 1 && wire == 2) {
                        content = ir.readString();
                    } else if (field == 2 && wire == 2) {
                        safety = ir.readString();
                    } else {
                        ir.skipField(wire);
                    }
                }
                out.add(new ScsResultItem(content, safety, modelAlias));
            }
        }
        if (out.isEmpty() && !TextUtils.isEmpty(resultCode)
                && !"200".equals(resultCode) && !"0".equals(resultCode) && !"OK".equalsIgnoreCase(resultCode)) {
            int code = 2000;
            try {
                code = Integer.parseInt(resultCode);
            } catch (NumberFormatException ignored) {
            }
            throw new GrpcException(code, resultMessage);
        }
        return out;
    }

    private static String parseEndpointResponse(byte[] data) throws IOException {
        ProtoReader r = new ProtoReader(data);
        while (r.hasRemaining()) {
            int tag = r.readVarint32();
            int field = tag >>> 3;
            int wire = tag & 7;
            if (field == 1 && wire == 2) {
                byte[] epBytes = r.readLengthDelimited();
                return parseStringField(epBytes, 1);
            } else {
                r.skipField(wire);
            }
        }
        return "";
    }

    private static String parseTranslateSupportLangResponse(byte[] data) throws IOException {
        return parseStringField(data, 1);
    }

    private static String parseStringField(byte[] data, int targetField) throws IOException {
        if (data == null || data.length == 0) return "";
        ProtoReader r = new ProtoReader(data);
        while (r.hasRemaining()) {
            int tag = r.readVarint32();
            int field = tag >>> 3;
            int wire = tag & 7;
            if (field == targetField && wire == 2) {
                return r.readString();
            }
            r.skipField(wire);
        }
        return "";
    }

    private static final class ProtoWriter {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        void writeVarint(int field, long value) {
            writeRawVarint((field << 3) | 0);
            writeRawVarint(value);
        }

        void writeString(int field, String value) {
            byte[] b = value.getBytes(StandardCharsets.UTF_8);
            writeBytes(field, b);
        }

        void writeBytes(int field, byte[] bytes) {
            writeRawVarint((field << 3) | 2);
            writeRawVarint(bytes.length);
            out.write(bytes, 0, bytes.length);
        }

        private void writeRawVarint(long v) {
            long val = v;
            while (true) {
                if ((val & ~0x7FL) == 0) {
                    out.write((int) val);
                    return;
                }
                out.write(((int) val & 0x7F) | 0x80);
                val >>>= 7;
            }
        }

        byte[] toByteArray() {
            return out.toByteArray();
        }
    }

    private static final class ProtoReader {
        private final byte[] buf;
        private int pos;

        ProtoReader(byte[] buf) {
            this.buf = buf;
        }

        boolean hasRemaining() {
            return pos < buf.length;
        }

        int readVarint32() throws IOException {
            return (int) readVarint64();
        }

        long readVarint64() throws IOException {
            long result = 0;
            int shift = 0;
            while (shift < 64) {
                if (pos >= buf.length) throw new EOFException("Truncated varint");
                byte b = buf[pos++];
                result |= (long) (b & 0x7F) << shift;
                if ((b & 0x80) == 0) return result;
                shift += 7;
            }
            throw new IOException("Malformed varint");
        }

        byte[] readLengthDelimited() throws IOException {
            int len = readVarint32();
            if (len < 0 || len > buf.length - pos) throw new IOException("Bad len: " + len);
            byte[] b = new byte[len];
            System.arraycopy(buf, pos, b, 0, len);
            pos += len;
            return b;
        }

        String readString() throws IOException {
            return new String(readLengthDelimited(), StandardCharsets.UTF_8);
        }

        void skipField(int wire) throws IOException {
            switch (wire) {
                case 0:
                    readVarint64();
                    break;
                case 1:
                    if (8 > buf.length - pos) throw new EOFException();
                    pos += 8;
                    break;
                case 2:
                    int len = readVarint32();
                    if (len < 0 || len > buf.length - pos) throw new IOException("Bad skip len");
                    pos += len;
                    break;
                case 5:
                    if (4 > buf.length - pos) throw new EOFException();
                    pos += 4;
                    break;
                default:
                    throw new IOException("Unsupported wire type " + wire);
            }
        }
    }

    // -------------------------------------------------------------------------
    // gRPC over HTTP/2 Transport
    // -------------------------------------------------------------------------

    private static final class GrpcResponse {
        final List<byte[]> payloads = new ArrayList<>();
        final Map<String, String> headers = new HashMap<>();
    }

    private static GrpcResponse unaryGrpc(
            String host,
            String path,
            Map<String, String> metadata,
            byte[] message) throws IOException {
        IOException lastEx = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            Http2Connection conn = getOrCreateConnection(host);
            try {
                return conn.executeUnaryGrpc(host, path, metadata, message);
            } catch (IOException e) {
                if (e instanceof GrpcException) {
                    throw e;
                }
                lastEx = e;
                sConnections.remove(host, conn);
                conn.closeQuietly();
            }
        }
        throw lastEx != null ? lastEx : new IOException("gRPC call failed");
    }

    private static final ConcurrentHashMap<String, Object> sHostLocks = new ConcurrentHashMap<>();

    private static Http2Connection getOrCreateConnection(String host) throws IOException {
        Http2Connection existing = sConnections.get(host);
        if (existing != null && existing.isAlive()) {
            return existing;
        }
        Object lock = sHostLocks.computeIfAbsent(host, k -> new Object());
        synchronized (lock) {
            existing = sConnections.get(host);
            if (existing != null && existing.isAlive()) {
                return existing;
            }
            Http2Connection created = new Http2Connection(host);
            sConnections.put(host, created);
            return created;
        }
    }

    private static final class StreamState {
        final String path;
        final CompletableFuture<GrpcResponse> future = new CompletableFuture<>();
        final ByteArrayOutputStream dataBuffer = new ByteArrayOutputStream();
        final ByteArrayOutputStream headerBlockBuffer = new ByteArrayOutputStream();
        final GrpcResponse response = new GrpcResponse();
        int unackedBytes = 0;
        boolean expectingContinuation = false;

        StreamState(String path) {
            this.path = path;
        }
    }

    private static final class Http2Connection {
        private static final byte[] PREFACE =
                "PRI * HTTP/2.0\r\n\r\nSM\r\n\r\n".getBytes(StandardCharsets.US_ASCII);

        private final String host;
        private final SSLSocket socket;
        private final DataInputStream in;
        private final OutputStream out;
        private final Object writeLock = new Object();
        private final Semaphore streamPermits = new Semaphore(8);
        private final Object windowLock = new Object();
        private long remoteConnWindow = 65535L;
        private final AtomicInteger nextStreamId = new AtomicInteger(1);
        private final ConcurrentHashMap<Integer, StreamState> streams = new ConcurrentHashMap<>();
        private final HpackDecoder hpackDecoder = new HpackDecoder();
        private volatile boolean alive = true;
        private int connUnackedBytes = 0;

        Http2Connection(String host) throws IOException {
            this.host = host;
            SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            Socket raw = factory.createSocket();
            SSLSocket ssl = null;
            try {
                raw.connect(new InetSocketAddress(host, 443), 15_000);
                ssl = (SSLSocket) raw;
                SSLParameters params = ssl.getSSLParameters();
                params.setServerNames(Collections.singletonList(new SNIHostName(host)));
                params.setApplicationProtocols(new String[]{"h2"});
                params.setEndpointIdentificationAlgorithm("HTTPS");
                ssl.setSSLParameters(params);
                ssl.setSoTimeout(30_000);
                ssl.startHandshake();
                if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, ssl.getSession())) {
                    throw new SSLPeerUnverifiedException("Hostname verification failed for " + host);
                }
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    String alpn = ssl.getApplicationProtocol();
                    if (alpn != null && !alpn.isEmpty() && !"h2".equals(alpn)) {
                        throw new IOException("Unexpected ALPN protocol: " + alpn);
                    }
                }
            } catch (IOException | RuntimeException e) {
                try {
                    if (ssl != null) ssl.close();
                    else raw.close();
                } catch (Throwable ignored) {
                }
                throw e;
            }
            ssl.setSoTimeout(0); // reader thread blocks cleanly between RPCs
            this.socket = ssl;
            this.in = new DataInputStream(new java.io.BufferedInputStream(ssl.getInputStream(), 16384));
            this.out = new java.io.BufferedOutputStream(ssl.getOutputStream(), 16384);

            synchronized (writeLock) {
                out.write(PREFACE);
                // SETTINGS: INITIAL_WINDOW_SIZE (4) = 1048576, MAX_FRAME_SIZE (5) = 65536
                byte[] settings = new byte[]{
                        0, 4, 0, 16, 0, 0,
                        0, 5, 0, 1, 0, 0
                };
                writeFrameLocked(0x4, 0x0, 0, settings);
                // Connection WINDOW_UPDATE +1048576
                writeFrameLocked(0x8, 0x0, 0, intToBytes(1048576));
                out.flush();
            }

            Thread reader = new Thread(this::readLoop, "scs-h2-" + host);
            reader.setDaemon(true);
            reader.start();
        }

        boolean isAlive() {
            return alive && !socket.isClosed();
        }

        GrpcResponse executeUnaryGrpc(
                String authority,
                String path,
                Map<String, String> metadata,
                byte[] message) throws IOException {
            if (!isAlive()) throw new IOException("Connection closed");
            boolean acquired = false;
            try {
                acquired = streamPermits.tryAcquire(RPC_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted waiting for gRPC stream permit", e);
            }
            if (!acquired) {
                throw new IOException("Too many concurrent gRPC streams");
            }

            int streamId = 0;
            StreamState state = new StreamState(path);
            try {
                byte[] headerBlock = encodeRequestHeaders(authority, path, metadata);
                byte[] grpcFrame = new byte[5 + message.length];
                grpcFrame[0] = 0; // uncompressed
                grpcFrame[1] = (byte) (message.length >>> 24);
                grpcFrame[2] = (byte) (message.length >>> 16);
                grpcFrame[3] = (byte) (message.length >>> 8);
                grpcFrame[4] = (byte) (message.length);
                System.arraycopy(message, 0, grpcFrame, 5, message.length);

                final int maxFrame = 16384;
                synchronized (writeLock) {
                    if (!isAlive()) throw new IOException("Connection closed");
                    // Allocate streamId inside writeLock so HEADERS are sent in strictly increasing order (RFC 7540 §5.1.1).
                    streamId = nextStreamId.getAndAdd(2);
                    streams.put(streamId, state);

                    int hOff = 0;
                    boolean firstHdr = true;
                    while (hOff < headerBlock.length || firstHdr) {
                        int chunkLen = Math.min(maxFrame, headerBlock.length - hOff);
                        byte[] chunk = new byte[chunkLen];
                        if (chunkLen > 0) {
                            System.arraycopy(headerBlock, hOff, chunk, 0, chunkLen);
                        }
                        hOff += chunkLen;
                        int hdrFlags = (hOff >= headerBlock.length) ? 0x4 : 0x0;
                        writeFrameLocked(firstHdr ? 0x1 : 0x9, hdrFlags, streamId, chunk);
                        firstHdr = false;
                    }
                    out.flush();
                }

                // DATA chunks <= 16384 bytes (END_STREAM = 0x1 on final chunk), respecting connection flow-control window
                int dOff = 0;
                boolean firstData = true;
                long deadline = System.currentTimeMillis() + RPC_TIMEOUT_MS;
                while (dOff < grpcFrame.length || firstData) {
                    int remaining = grpcFrame.length - dOff;
                    int chunkLen = 0;
                    if (remaining > 0) {
                        synchronized (windowLock) {
                            while (remoteConnWindow <= 0 && isAlive()) {
                                long waitMs = Math.min(1000L, deadline - System.currentTimeMillis());
                                if (waitMs <= 0) {
                                    throw new IOException("Timed out waiting for HTTP/2 flow control window");
                                }
                                try {
                                    windowLock.wait(waitMs);
                                } catch (InterruptedException ie) {
                                    Thread.currentThread().interrupt();
                                    throw new IOException("Interrupted waiting for HTTP/2 window", ie);
                                }
                            }
                            if (!isAlive()) throw new IOException("Connection closed");
                            chunkLen = (int) Math.min(maxFrame, Math.min(remaining, remoteConnWindow));
                            remoteConnWindow -= chunkLen;
                        }
                    }
                    byte[] chunk = new byte[chunkLen];
                    if (chunkLen > 0) {
                        System.arraycopy(grpcFrame, dOff, chunk, 0, chunkLen);
                    }
                    dOff += chunkLen;
                    int dataFlags = (dOff >= grpcFrame.length) ? 0x1 : 0x0;
                    synchronized (writeLock) {
                        if (!isAlive()) throw new IOException("Connection closed");
                        writeFrameLocked(0x0, dataFlags, streamId, chunk);
                        out.flush();
                    }
                    firstData = false;
                }

                return state.future.get(RPC_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                if (streamId > 0) {
                    streams.remove(streamId);
                }
                if (e.getCause() instanceof IOException) {
                    throw (IOException) e.getCause();
                }
                if (e instanceof IOException) {
                    throw (IOException) e;
                }
                throw new IOException("gRPC request failed: " + e.getMessage(), e);
            } finally {
                streamPermits.release();
            }
        }

        private void readLoop() {
            try {
                while (alive) {
                    byte[] fh = new byte[9];
                    in.readFully(fh);
                    int len = ((fh[0] & 0xFF) << 16) | ((fh[1] & 0xFF) << 8) | (fh[2] & 0xFF);
                    if (len > 4 * 1024 * 1024) {
                        throw new IOException("HTTP/2 frame too large: " + len);
                    }
                    int type = fh[3] & 0xFF;
                    int flags = fh[4] & 0xFF;
                    int streamId = ((fh[5] & 0x7F) << 24)
                            | ((fh[6] & 0xFF) << 16)
                            | ((fh[7] & 0xFF) << 8)
                            | (fh[8] & 0xFF);
                    byte[] payload = new byte[len];
                    if (len > 0) {
                        in.readFully(payload);
                    }
                    handleFrame(type, flags, streamId, payload);
                }
            } catch (Throwable t) {
                if (alive) {
                    Log.d(TAG, "HTTP/2 reader closed for " + host + ": " + t.getMessage());
                }
            } finally {
                closeAll(new IOException("HTTP/2 connection closed"));
            }
        }

        private void handleFrame(int type, int flags, int streamId, byte[] payload)
                throws IOException {
            switch (type) {
                case 0x4: // SETTINGS
                    if ((flags & 0x1) == 0) {
                        synchronized (writeLock) {
                            writeFrameLocked(0x4, 0x1, 0, new byte[0]);
                            out.flush();
                        }
                    }
                    break;
                case 0x6: // PING
                    if ((flags & 0x1) == 0 && payload.length == 8) {
                        synchronized (writeLock) {
                            writeFrameLocked(0x6, 0x1, 0, payload);
                            out.flush();
                        }
                    }
                    break;
                case 0x7: // GOAWAY
                    int lastStreamId = payload.length >= 4
                            ? ((payload[0] & 0x7F) << 24) | ((payload[1] & 0xFF) << 16)
                            | ((payload[2] & 0xFF) << 8) | (payload[3] & 0xFF)
                            : 0;
                    int goawayErr = payload.length >= 8
                            ? ((payload[4] & 0xFF) << 24) | ((payload[5] & 0xFF) << 16)
                            | ((payload[6] & 0xFF) << 8) | (payload[7] & 0xFF)
                            : -1;
                    Log.w(TAG, "HTTP/2 GOAWAY host=" + host + " lastStreamId=" + lastStreamId + " err=" + goawayErr);
                    for (Map.Entry<Integer, StreamState> e : streams.entrySet()) {
                        if (e.getKey() > lastStreamId) {
                            e.getValue().future.completeExceptionally(new IOException("GOAWAY err=" + goawayErr));
                            streams.remove(e.getKey());
                        }
                    }
                    alive = false;
                    break;
                case 0x8: // WINDOW_UPDATE
                    if (streamId == 0 && payload.length >= 4) {
                        int inc = ((payload[0] & 0x7F) << 24)
                                | ((payload[1] & 0xFF) << 16)
                                | ((payload[2] & 0xFF) << 8)
                                | (payload[3] & 0xFF);
                        if (inc > 0) {
                            synchronized (windowLock) {
                                remoteConnWindow += inc;
                                windowLock.notifyAll();
                            }
                        }
                    }
                    break;
                case 0x3: // RST_STREAM
                    StreamState rstState = streams.remove(streamId);
                    if (rstState != null) {
                        int err = payload.length >= 4
                                ? ((payload[0] & 0xFF) << 24) | ((payload[1] & 0xFF) << 16)
                                | ((payload[2] & 0xFF) << 8) | (payload[3] & 0xFF)
                                : -1;
                        rstState.future.completeExceptionally(
                                new IOException("RST_STREAM error=" + err));
                    }
                    break;
                case 0x1: // HEADERS
                    StreamState hs = streams.get(streamId);
                    if (hs == null) break;
                    int offset = 0;
                    int end = payload.length;
                    if ((flags & 0x8) != 0) { // PADDED
                        if (offset >= end) throw new IOException("Truncated PADDED HEADERS");
                        int padLen = payload[offset++] & 0xFF;
                        end -= padLen;
                    }
                    if ((flags & 0x20) != 0) { // PRIORITY
                        offset += 5;
                    }
                    if (end < offset) throw new IOException("Malformed HEADERS padding");
                    if (end > offset) {
                        int addLen = end - offset;
                        if (hs.headerBlockBuffer.size() + addLen > 256 * 1024) {
                            throw new IOException("Header block exceeds 256 KiB cap");
                        }
                        hs.headerBlockBuffer.write(payload, offset, addLen);
                    }
                    hs.expectingContinuation = (flags & 0x4) == 0;
                    if (!hs.expectingContinuation) {
                        decodeHeadersInto(hs);
                    }
                    if ((flags & 0x1) != 0) { // END_STREAM
                        finishStream(streamId, hs);
                    }
                    break;
                case 0x9: // CONTINUATION
                    StreamState cs = streams.get(streamId);
                    if (cs == null) break;
                    if (cs.headerBlockBuffer.size() + payload.length > 256 * 1024) {
                        throw new IOException("Header block exceeds 256 KiB cap");
                    }
                    cs.headerBlockBuffer.write(payload, 0, payload.length);
                    if ((flags & 0x4) != 0) {
                        cs.expectingContinuation = false;
                        decodeHeadersInto(cs);
                    }
                    break;
                case 0x0: // DATA
                    StreamState ds = streams.get(streamId);
                    if (ds == null) break;
                    int dOff = 0;
                    int dEnd = payload.length;
                    if ((flags & 0x8) != 0) {
                        if (dOff >= dEnd) throw new IOException("Truncated PADDED DATA");
                        int pad = payload[dOff++] & 0xFF;
                        dEnd -= pad;
                    }
                    int dataLen = Math.max(0, dEnd - dOff);
                    if (dataLen > 0) {
                        if (ds.dataBuffer.size() + dataLen > 16 * 1024 * 1024) {
                            throw new IOException("gRPC response exceeds 16 MB cap");
                        }
                        ds.dataBuffer.write(payload, dOff, dataLen);
                        ds.unackedBytes += dataLen;
                        connUnackedBytes += dataLen;
                        if (connUnackedBytes >= 32768) {
                            int delta = connUnackedBytes;
                            connUnackedBytes = 0;
                            synchronized (writeLock) {
                                writeFrameLocked(0x8, 0x0, 0, intToBytes(delta));
                                out.flush();
                            }
                        }
                        if (ds.unackedBytes >= 32768) {
                            int delta = ds.unackedBytes;
                            ds.unackedBytes = 0;
                            synchronized (writeLock) {
                                writeFrameLocked(0x8, 0x0, streamId, intToBytes(delta));
                                out.flush();
                            }
                        }
                    }
                    if ((flags & 0x1) != 0) {
                        finishStream(streamId, ds);
                    }
                    break;
                default:
                    break;
            }
        }

        private void decodeHeadersInto(StreamState state) throws IOException {
            byte[] block = state.headerBlockBuffer.toByteArray();
            state.headerBlockBuffer.reset();
            hpackDecoder.decode(block, state.response.headers);
        }

        private void finishStream(int streamId, StreamState state) {
            streams.remove(streamId);
            try {
                byte[] raw = state.dataBuffer.toByteArray();
                int pos = 0;
                while (pos + 5 <= raw.length) {
                    int compressed = raw[pos] & 0xFF;
                    int msgLen = ((raw[pos + 1] & 0xFF) << 24)
                            | ((raw[pos + 2] & 0xFF) << 16)
                            | ((raw[pos + 3] & 0xFF) << 8)
                            | (raw[pos + 4] & 0xFF);
                    pos += 5;
                    if (msgLen < 0 || msgLen > raw.length - pos) break;
                    byte[] msg = new byte[msgLen];
                    System.arraycopy(raw, pos, msg, 0, msgLen);
                    pos += msgLen;
                    if (compressed == 1) {
                        msg = gunzip(msg);
                    }
                    state.response.payloads.add(msg);
                }

                String httpStatus = state.response.headers.get(":status");
                String grpcStatus = state.response.headers.get("grpc-status");
                String errorCodeStr = state.response.headers.get("error-code");
                String errorMsg = state.response.headers.get("error-message");
                String grpcMsg = state.response.headers.get("grpc-message");

                Log.i(TAG, "gRPC " + state.path
                        + " status=" + httpStatus
                        + " grpc=" + grpcStatus
                        + " errCode=" + errorCodeStr
                        + " payloads=" + state.response.payloads.size());

                if (httpStatus != null && !"200".equals(httpStatus)) {
                    state.future.completeExceptionally(
                            new GrpcException(Integer.parseInt(httpStatus),
                                    "HTTP " + httpStatus + " " + nonNull(grpcMsg)));
                    return;
                }
                if (!TextUtils.isEmpty(errorCodeStr)) {
                    int ec = parseIntSafe(errorCodeStr, 2000);
                    state.future.completeExceptionally(
                            new GrpcException(ec, !TextUtils.isEmpty(errorMsg) ? errorMsg : grpcMsg));
                    return;
                }
                if (!TextUtils.isEmpty(grpcStatus) && !"0".equals(grpcStatus)) {
                    int gs = parseIntSafe(grpcStatus, 2);
                    state.future.completeExceptionally(
                            new GrpcException(gs, !TextUtils.isEmpty(grpcMsg) ? grpcMsg : ("grpc-status=" + gs)));
                    return;
                }
                state.future.complete(state.response);
            } catch (Throwable t) {
                state.future.completeExceptionally(t);
            }
        }

        private void writeFrameLocked(int type, int flags, int streamId, byte[] payload)
                throws IOException {
            int len = payload.length;
            byte[] h = new byte[9];
            h[0] = (byte) (len >>> 16);
            h[1] = (byte) (len >>> 8);
            h[2] = (byte) len;
            h[3] = (byte) type;
            h[4] = (byte) flags;
            h[5] = (byte) ((streamId >>> 24) & 0x7F);
            h[6] = (byte) (streamId >>> 16);
            h[7] = (byte) (streamId >>> 8);
            h[8] = (byte) streamId;
            out.write(h);
            if (len > 0) {
                out.write(payload);
            }
        }

        private void closeAll(IOException cause) {
            alive = false;
            sConnections.remove(host, this);
            synchronized (windowLock) {
                windowLock.notifyAll();
            }
            for (StreamState s : streams.values()) {
                s.future.completeExceptionally(cause);
            }
            streams.clear();
            closeQuietly();
        }

        void closeQuietly() {
            alive = false;
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static byte[] encodeRequestHeaders(
            String authority, String path, Map<String, String> metadata) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0x83); // :method: POST
        out.write(0x87); // :scheme: https
        writeHpackLiteral(out, ":path", path);
        writeHpackLiteral(out, ":authority", authority);
        writeHpackLiteral(out, "content-type", "application/grpc");
        writeHpackLiteral(out, "te", "trailers");
        writeHpackLiteral(out, "grpc-accept-encoding", "gzip");
        writeHpackLiteral(out, "user-agent", "grpc-java-okhttp/1.62.2");
        if (metadata != null) {
            for (Map.Entry<String, String> e : metadata.entrySet()) {
                String k = e.getKey();
                String v = e.getValue();
                if (!TextUtils.isEmpty(k) && v != null && isValidH2Header(k, v)) {
                    writeHpackLiteral(out, k.toLowerCase(Locale.US), v);
                }
            }
        }
        return out.toByteArray();
    }

    private static boolean isValidH2Header(String name, String value) {
        if (name.charAt(0) == ':') return false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c <= ' ' || c >= 127 || c == ':') return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\r' || c == '\n' || c == '\0') return false;
        }
        return true;
    }

    private static void writeHpackLiteral(ByteArrayOutputStream out, String name, String value) {
        out.write(0x00); // Literal Header Field without Indexing, new name
        writeHpackString(out, name.getBytes(StandardCharsets.US_ASCII));
        writeHpackString(out, value.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeHpackString(ByteArrayOutputStream out, byte[] bytes) {
        writeHpackInt(out, bytes.length, 7, 0);
        out.write(bytes, 0, bytes.length);
    }

    private static void writeHpackInt(ByteArrayOutputStream out, int value, int prefixBits, int firstByteMask) {
        int maxPrefix = (1 << prefixBits) - 1;
        if (value < maxPrefix) {
            out.write(firstByteMask | value);
            return;
        }
        out.write(firstByteMask | maxPrefix);
        int rem = value - maxPrefix;
        while (rem >= 128) {
            out.write((rem & 0x7F) | 0x80);
            rem >>>= 7;
        }
        out.write(rem);
    }

    private static byte[] gunzip(byte[] data) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(data));
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = gis.read(buf)) >= 0) {
                total += n;
                if (total > 16 * 1024 * 1024) {
                    throw new IOException("gunzip output exceeds 16 MB cap");
                }
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        }
    }

    private static byte[] intToBytes(int v) {
        return new byte[]{
                (byte) (v >>> 24), (byte) (v >>> 16), (byte) (v >>> 8), (byte) v
        };
    }

    private static int parseIntSafe(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String nonNull(String s) {
        return s != null ? s : "";
    }

    // -------------------------------------------------------------------------
    // RFC 7541 HPACK Decoder (Static + Dynamic Table + Full Huffman)
    // -------------------------------------------------------------------------

    private static final class HpackDecoder {
        private static final String[][] STATIC_TABLE = {
                null,
                {":authority", ""},
                {":method", "GET"},
                {":method", "POST"},
                {":path", "/"},
                {":path", "/index.html"},
                {":scheme", "http"},
                {":scheme", "https"},
                {":status", "200"},
                {":status", "204"},
                {":status", "206"},
                {":status", "304"},
                {":status", "400"},
                {":status", "404"},
                {":status", "500"},
                {"accept-charset", ""},
                {"accept-encoding", "gzip, deflate"},
                {"accept-language", ""},
                {"accept-ranges", ""},
                {"accept", ""},
                {"access-control-allow-origin", ""},
                {"age", ""},
                {"allow", ""},
                {"authorization", ""},
                {"cache-control", ""},
                {"content-disposition", ""},
                {"content-encoding", ""},
                {"content-language", ""},
                {"content-length", ""},
                {"content-location", ""},
                {"content-range", ""},
                {"content-type", ""},
                {"cookie", ""},
                {"date", ""},
                {"etag", ""},
                {"expect", ""},
                {"expires", ""},
                {"from", ""},
                {"host", ""},
                {"if-match", ""},
                {"if-modified-since", ""},
                {"if-none-match", ""},
                {"if-range", ""},
                {"if-unmodified-since", ""},
                {"last-modified", ""},
                {"link", ""},
                {"location", ""},
                {"max-forwards", ""},
                {"proxy-authenticate", ""},
                {"proxy-authorization", ""},
                {"range", ""},
                {"referer", ""},
                {"refresh", ""},
                {"retry-after", ""},
                {"server", ""},
                {"set-cookie", ""},
                {"strict-transport-security", ""},
                {"transfer-encoding", ""},
                {"user-agent", ""},
                {"vary", ""},
                {"via", ""},
                {"www-authenticate", ""}
        };

        private final List<String[]> dynamicTable = new ArrayList<>();
        private int dynamicBytes = 0;
        private int maxDynamicBytes = 4096;

        void decode(byte[] block, Map<String, String> out) throws IOException {
            int[] posRef = {0};
            while (posRef[0] < block.length) {
                int b = block[posRef[0]] & 0xFF;
                if ((b & 0x80) != 0) {
                    int idx = readInt(block, posRef, 7);
                    String[] entry = getEntry(idx);
                    if (entry != null) out.put(entry[0], entry[1]);
                } else if ((b & 0x40) != 0) {
                    int idx = readInt(block, posRef, 6);
                    String name;
                    if (idx == 0) {
                        name = readString(block, posRef);
                    } else {
                        String[] entry = getEntry(idx);
                        name = entry != null ? entry[0] : "";
                    }
                    String val = readString(block, posRef);
                    out.put(name, val);
                    addDynamic(name, val);
                } else if ((b & 0x20) != 0) {
                    int newSize = readInt(block, posRef, 5);
                    if (newSize < 0 || newSize > 4096) {
                        throw new IOException("HPACK dynamic table size exceeds 4096: " + newSize);
                    }
                    maxDynamicBytes = newSize;
                    evictDynamic();
                } else {
                    int idx = readInt(block, posRef, 4);
                    String name;
                    if (idx == 0) {
                        name = readString(block, posRef);
                    } else {
                        String[] entry = getEntry(idx);
                        name = entry != null ? entry[0] : "";
                    }
                    String val = readString(block, posRef);
                    out.put(name, val);
                }
            }
        }

        private String[] getEntry(int idx) {
            if (idx <= 0) return null;
            if (idx < STATIC_TABLE.length) return STATIC_TABLE[idx];
            int dynIdx = idx - STATIC_TABLE.length;
            if (dynIdx < dynamicTable.size()) return dynamicTable.get(dynIdx);
            return null;
        }

        private void addDynamic(String name, String value) {
            int entrySize = 32 + name.length() + value.length();
            if (entrySize > maxDynamicBytes) {
                dynamicTable.clear();
                dynamicBytes = 0;
                return;
            }
            dynamicTable.add(0, new String[]{name, value});
            dynamicBytes += entrySize;
            evictDynamic();
        }

        private void evictDynamic() {
            while (dynamicBytes > maxDynamicBytes && !dynamicTable.isEmpty()) {
                String[] removed = dynamicTable.remove(dynamicTable.size() - 1);
                dynamicBytes -= (32 + removed[0].length() + removed[1].length());
            }
        }

        private static int readInt(byte[] buf, int[] posRef, int prefixBits) throws IOException {
            int pos = posRef[0];
            if (pos >= buf.length) throw new IOException("Truncated HPACK int");
            int maxPrefix = (1 << prefixBits) - 1;
            int val = buf[pos++] & maxPrefix;
            if (val < maxPrefix) {
                posRef[0] = pos;
                return val;
            }
            int m = 0;
            while (pos < buf.length) {
                if (m > 28) throw new IOException("HPACK int overflow");
                int b = buf[pos++] & 0xFF;
                int add = (b & 0x7F) << m;
                if (val > Integer.MAX_VALUE - add) throw new IOException("HPACK int overflow");
                val += add;
                if ((b & 0x80) == 0) {
                    posRef[0] = pos;
                    return val;
                }
                m += 7;
            }
            throw new IOException("Truncated HPACK int");
        }

        private static String readString(byte[] buf, int[] posRef) throws IOException {
            int pos = posRef[0];
            if (pos >= buf.length) throw new IOException("Truncated HPACK string");
            boolean huffman = (buf[pos] & 0x80) != 0;
            int len = readInt(buf, posRef, 7);
            int start = posRef[0];
            if (len < 0 || len > buf.length - start) throw new IOException("Truncated HPACK string");
            byte[] raw = new byte[len];
            System.arraycopy(buf, start, raw, 0, len);
            posRef[0] = start + len;
            return huffman
                    ? HuffmanDecoder.decode(raw)
                    : new String(raw, StandardCharsets.UTF_8);
        }
    }

    /**
     * Complete RFC 7541 Appendix B Huffman decoder.
     */
    private static final class HuffmanDecoder {
        private static final int[] CODES = {
                0x1ff8, 0x7fffd8, 0xfffffe2, 0xfffffe3, 0xfffffe4, 0xfffffe5, 0xfffffe6, 0xfffffe7,
                0xfffffe8, 0xffffea, 0x3ffffffc, 0xfffffe9, 0xfffffea, 0x3ffffffd, 0xfffffeb, 0xfffffec,
                0xfffffed, 0xfffffee, 0xfffffef, 0xffffff0, 0xffffff1, 0xffffff2, 0x3ffffffe, 0xffffff3,
                0xffffff4, 0xffffff5, 0xffffff6, 0xffffff7, 0xffffff8, 0xffffff9, 0xffffffa, 0xffffffb,
                0x14, 0x3f8, 0x3f9, 0xffa, 0x1ff9, 0x15, 0xf8, 0x7fa,
                0x3fa, 0x3fb, 0xf9, 0x7fb, 0xfa, 0x16, 0x17, 0x18,
                0x0, 0x1, 0x2, 0x19, 0x1a, 0x1b, 0x1c, 0x1d,
                0x1e, 0x1f, 0x5c, 0xfb, 0x7ffc, 0x20, 0xffb, 0x3fc,
                0x1ffa, 0x21, 0x5d, 0x5e, 0x5f, 0x60, 0x61, 0x62,
                0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x6a,
                0x6b, 0x6c, 0x6d, 0x6e, 0x6f, 0x70, 0x71, 0x72,
                0xfc, 0x73, 0xfd, 0x1ffb, 0x7fff0, 0x1ffc, 0x3ffc, 0x22,
                0x7ffd, 0x3, 0x23, 0x4, 0x24, 0x5, 0x25, 0x26,
                0x27, 0x6, 0x74, 0x75, 0x28, 0x29, 0x2a, 0x7,
                0x2b, 0x76, 0x2c, 0x8, 0x9, 0x2d, 0x77, 0x78,
                0x79, 0x7a, 0x7b, 0x7ffe, 0x7fc, 0x3ffd, 0x1ffd, 0xffffffc,
                0xfffe6, 0x3fffd2, 0xfffe7, 0xfffe8, 0x3fffd3, 0x3fffd4, 0x3fffd5, 0x7fffd9,
                0x3fffd6, 0x7fffda, 0x7fffdb, 0x7fffdc, 0x7fffdd, 0x7fffde, 0xffffeb, 0x7fffdf,
                0xffffec, 0xffffed, 0x3fffd7, 0x7fffe0, 0xffffee, 0x7fffe1, 0x7fffe2, 0x7fffe3,
                0x7fffe4, 0x1fffdc, 0x3fffd8, 0x7fffe5, 0x3fffd9, 0x7fffe6, 0x7fffe7, 0xffffef,
                0x3fffda, 0x1fffdd, 0xfffe9, 0x3fffdb, 0x3fffdc, 0x7fffe8, 0x7fffe9, 0x1fffde,
                0x7fffea, 0x3fffdd, 0x3fffde, 0xfffff0, 0x1fffdf, 0x3fffdf, 0x7fffeb, 0x7fffec,
                0x1fffe0, 0x1fffe1, 0x3fffe0, 0x1fffe2, 0x7fffed, 0x3fffe1, 0x7fffee, 0x7fffef,
                0xfffea, 0x3fffe2, 0x3fffe3, 0x3fffe4, 0x7ffff0, 0x3fffe5, 0x3fffe6, 0x7ffff1,
                0x3ffffe0, 0x3ffffe1, 0xfffeb, 0x7fff1, 0x3fffe7, 0x7ffff2, 0x3fffe8, 0x1ffffec,
                0x3ffffe2, 0x3ffffe3, 0x3ffffe4, 0x7ffffde, 0x7ffffdf, 0x3ffffe5, 0xfffff1, 0x1ffffed,
                0x7fff2, 0x1fffe3, 0x3ffffe6, 0x7ffffe0, 0x7ffffe1, 0x3ffffe7, 0x7ffffe2, 0xfffff2,
                0x1fffe4, 0x1fffe5, 0x3ffffe8, 0x3ffffe9, 0xffffffd, 0x7ffffe3, 0x7ffffe4, 0x7ffffe5,
                0xfffec, 0xfffff3, 0xfffed, 0x1fffe6, 0x3fffe9, 0x1fffe7, 0x1fffe8, 0x7ffff3,
                0x3fffea, 0x3fffeb, 0x1ffffee, 0x1ffffef, 0xfffff4, 0xfffff5, 0x3ffffea, 0x7ffff4,
                0x3ffffeb, 0x7ffffe6, 0x3ffffec, 0x3ffffed, 0x7ffffe7, 0x7ffffe8, 0x7ffffe9, 0x7ffffea,
                0x7ffffeb, 0xffffffe, 0x7ffffec, 0x7ffffed, 0x7ffffee, 0x7ffffef, 0x7fffff0, 0x3ffffee,
                0x3fffffff
        };

        private static final byte[] LENGTHS = {
                13, 23, 28, 28, 28, 28, 28, 28, 28, 24, 30, 28, 28, 30, 28, 28,
                28, 28, 28, 28, 28, 28, 30, 28, 28, 28, 28, 28, 28, 28, 28, 28,
                6, 10, 10, 12, 13, 6, 8, 11, 10, 10, 8, 11, 8, 6, 6, 6,
                5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 7, 8, 15, 6, 12, 10,
                13, 6, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7,
                7, 7, 7, 7, 7, 7, 7, 7, 8, 7, 8, 13, 19, 13, 14, 6,
                15, 5, 6, 5, 6, 5, 6, 6, 6, 5, 7, 7, 6, 6, 6, 5,
                6, 7, 6, 5, 5, 6, 7, 7, 7, 7, 7, 15, 11, 14, 13, 28,
                20, 22, 20, 20, 22, 22, 22, 23, 22, 23, 23, 23, 23, 23, 24, 23,
                24, 24, 22, 23, 24, 23, 23, 23, 23, 21, 22, 23, 22, 23, 23, 24,
                22, 21, 20, 22, 22, 23, 23, 21, 23, 22, 22, 24, 21, 22, 23, 23,
                21, 21, 22, 21, 23, 22, 23, 23, 20, 22, 22, 22, 23, 22, 22, 23,
                26, 26, 20, 19, 22, 23, 22, 25, 26, 26, 26, 27, 27, 26, 24, 25,
                19, 21, 26, 27, 27, 26, 27, 24, 21, 21, 26, 26, 28, 27, 27, 27,
                20, 24, 20, 21, 22, 21, 21, 23, 22, 22, 25, 25, 24, 24, 26, 23,
                26, 27, 26, 26, 27, 27, 27, 27, 27, 28, 27, 27, 27, 27, 27, 26,
                30
        };

        private static final class Node {
            Node left;
            Node right;
            int symbol = -1;
        }

        private static final Node ROOT = buildTree();

        private static Node buildTree() {
            Node root = new Node();
            for (int sym = 0; sym < CODES.length; sym++) {
                int code = CODES[sym];
                int len = LENGTHS[sym] & 0xFF;
                Node cur = root;
                for (int bit = len - 1; bit >= 0; bit--) {
                    int b = (code >>> bit) & 1;
                    if (b == 0) {
                        if (cur.left == null) cur.left = new Node();
                        cur = cur.left;
                    } else {
                        if (cur.right == null) cur.right = new Node();
                        cur = cur.right;
                    }
                }
                cur.symbol = sym;
            }
            return root;
        }

        static String decode(byte[] data) throws IOException {
            ByteArrayOutputStream out = new ByteArrayOutputStream(data.length * 2);
            Node cur = ROOT;
            int current = 0;
            int bits = 0;
            for (byte datum : data) {
                int b = datum & 0xFF;
                for (int i = 7; i >= 0; i--) {
                    int bit = (b >>> i) & 1;
                    current = (current << 1) | bit;
                    bits++;
                    cur = (bit == 0) ? cur.left : cur.right;
                    if (cur == null) throw new IOException("Invalid Huffman code");
                    if (cur.symbol >= 0) {
                        if (cur.symbol == 256) {
                            return out.toString(StandardCharsets.UTF_8.name());
                        }
                        out.write(cur.symbol);
                        cur = ROOT;
                        current = 0;
                        bits = 0;
                    }
                }
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    private static final String FALLBACK_TRANSLATE_SUPPORT_LANG_JSON =
            "{\"translateSupportLanguageInfo\":{\"default\":["
                    + "{\"ondeviceLangCode\":\"en\",\"displayLangCode\":\"en\",\"langpackCode\":\"en-US\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"ko\",\"displayLangCode\":\"ko\",\"langpackCode\":\"ko-KR\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"ja\",\"displayLangCode\":\"ja\",\"langpackCode\":\"ja-JP\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"zh\",\"displayLangCode\":\"zh-CN\",\"langpackCode\":\"zh-CN\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"zhtw\",\"displayLangCode\":\"zh-TW\",\"langpackCode\":\"zh-TW\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"zhhk\",\"displayLangCode\":\"zh-HK\",\"langpackCode\":\"zh-HK\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"es\",\"displayLangCode\":\"es-ES\",\"langpackCode\":\"es-ES\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"esmx\",\"displayLangCode\":\"es-MX\",\"langpackCode\":\"es-MX\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"esus\",\"displayLangCode\":\"es-US\",\"langpackCode\":\"es-US\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"fr\",\"displayLangCode\":\"fr\",\"langpackCode\":\"fr-FR\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"frca\",\"displayLangCode\":\"fr-CA\",\"langpackCode\":\"fr-CA\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"de\",\"displayLangCode\":\"de\",\"langpackCode\":\"de-DE\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"it\",\"displayLangCode\":\"it\",\"langpackCode\":\"it-IT\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"pt\",\"displayLangCode\":\"pt-PT\",\"langpackCode\":\"pt-PT\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"ptbr\",\"displayLangCode\":\"pt-BR\",\"langpackCode\":\"pt-BR\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"ru\",\"displayLangCode\":\"ru\",\"langpackCode\":\"ru-RU\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"ar\",\"displayLangCode\":\"ar\",\"langpackCode\":\"ar-AE\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"hi\",\"displayLangCode\":\"hi\",\"langpackCode\":\"hi-IN\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"vi\",\"displayLangCode\":\"vi\",\"langpackCode\":\"vi-VN\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"th\",\"displayLangCode\":\"th\",\"langpackCode\":\"th-TH\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"id\",\"displayLangCode\":\"id\",\"langpackCode\":\"id-ID\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"pl\",\"displayLangCode\":\"pl\",\"langpackCode\":\"pl-PL\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"tr\",\"displayLangCode\":\"tr\",\"langpackCode\":\"tr-TR\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"nl\",\"displayLangCode\":\"nl\",\"langpackCode\":\"nl-NL\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"sv\",\"displayLangCode\":\"sv\",\"langpackCode\":\"sv-SE\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"ro\",\"displayLangCode\":\"ro\",\"langpackCode\":\"ro-RO\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"da\",\"displayLangCode\":\"da\",\"langpackCode\":\"da-DK\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"fi\",\"displayLangCode\":\"fi\",\"langpackCode\":\"fi-FI\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"no\",\"displayLangCode\":\"no\",\"langpackCode\":\"nb-NO\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"cs\",\"displayLangCode\":\"cs\",\"langpackCode\":\"cs-CZ\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"hu\",\"displayLangCode\":\"hu\",\"langpackCode\":\"hu-HU\",\"supportOndevice\":true,\"supportServer\":true},"
                    + "{\"ondeviceLangCode\":\"he\",\"displayLangCode\":\"he\",\"langpackCode\":\"he-IL\",\"supportOndevice\":true,\"supportServer\":true}"
                    + "]}}";

    private static final String FALLBACK_LLM_SUPPORT_LANG_JSON =
            "{\"llmSupportLanguageInfo\":{\"default\":["
                    + "\"en\",\"ko\",\"ja\",\"zh\",\"zhtw\",\"zhhk\",\"es\",\"esmx\",\"esus\","
                    + "\"fr\",\"frca\",\"de\",\"it\",\"pt\",\"ptbr\",\"ru\",\"ar\",\"hi\","
                    + "\"vi\",\"th\",\"id\",\"pl\",\"tr\",\"nl\",\"sv\",\"ro\",\"da\",\"fi\","
                    + "\"no\",\"cs\",\"hu\",\"he\""
                    + "]}}";
}
