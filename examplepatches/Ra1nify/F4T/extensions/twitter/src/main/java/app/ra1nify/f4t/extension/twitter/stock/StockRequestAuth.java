package app.ra1nify.f4t.extension.twitter.stock;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Shared per-user request signing for the single HTTP wrapper (StockHttpJsonEngine).
 * Produces OAuth1.0a headers from the host account tokens (Bearer grant fallback) and
 * clones the host signed OkHttp client with an interceptor that replaces Authorization.
 */
final class StockRequestAuth {

    static final String AUTH_HEADER = "X-F4T-Auth-Override";
    private static final String TAG = "F4TStockP0";
    private static final SecureRandom RANDOM = new SecureRandom();

    private static volatile Context appContext;
    private static volatile String[] consumerAuth;

    private StockRequestAuth() {
    }

    static final class Prepared {
        final Object callFactory;
        final Map<String, String> headers;
        final String mode;

        Prepared(Object callFactory, Map<String, String> headers, String mode) {
            this.callFactory = callFactory;
            this.headers = headers;
            this.mode = mode;
        }
    }

    private static final class OAuthCreds {
        final String consumerKey;
        final String consumerSecret;
        final String token;
        final String tokenSecret;

        OAuthCreds(String consumerKey, String consumerSecret, String token, String tokenSecret) {
            this.consumerKey = consumerKey;
            this.consumerSecret = consumerSecret;
            this.token = token;
            this.tokenSecret = tokenSecret;
        }
    }

    static void setAppContext(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    static String authModeLabel(long userId) {
        if (resolveOAuthCreds(userId) != null) return "oauth1a";
        if (resolveOAuthGrant(userId) != null) return "bearer-pref";
        return "stock-client";
    }

    static Prepared prepare(long userId, Object baseCallFactory, String method, String url,
                            Map<String, String> formParams) throws Exception {
        if (baseCallFactory == null) throw new IllegalStateException("No Call.Factory");
        OAuthCreds creds = resolveOAuthCreds(userId);
        String grant = creds == null ? resolveOAuthGrant(userId) : null;
        String override = null;
        String mode = "stock-client";
        if (creds != null) {
            override = buildOAuth1Header(method, url, formParams, creds);
            if (override != null) mode = "oauth1a";
        }
        if (override == null && grant != null && !grant.isEmpty()) {
            override = "Bearer " + grant;
            mode = "bearer-pref";
        }
        if (override == null) {
            return new Prepared(baseCallFactory, null, mode);
        }
        Map<String, String> headers = new HashMap<>();
        headers.put(AUTH_HEADER, override);
        Object wrapped = wrapClientWithAuth(baseCallFactory);
        return new Prepared(wrapped, headers, mode);
    }

    private static Object wrapClientWithAuth(Object baseClient) throws Exception {
        final ClassLoader cl = baseClient.getClass().getClassLoader();
        final Class<?> interceptorCls = Class.forName("okhttp3.Interceptor", false, cl);
        final Class<?> reqCls = Class.forName("okhttp3.Request", false, cl);
        final Class<?> chainCls = Class.forName("okhttp3.Interceptor$Chain", false, cl);
        final Method chainRequest = chainCls.getMethod("request");
        final Method chainProceed = chainCls.getMethod("proceed", reqCls);
        final Method reqHeader = reqCls.getMethod("header", String.class);
        final Method reqNewBuilder = reqCls.getMethod("newBuilder");
        Object interceptor = Proxy.newProxyInstance(cl, new Class<?>[]{interceptorCls}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();
                if ("intercept".equals(name) && args != null && args.length == 1 && args[0] != null) {
                    try {
                        Object chain = args[0];
                        Object request = chainRequest.invoke(chain);
                        Object marker = reqHeader.invoke(request, AUTH_HEADER);
                        if (marker != null && !String.valueOf(marker).isEmpty()) {
                            Object rb = reqNewBuilder.invoke(request);
                            Class<?> rbCls = rb.getClass();
                            rbCls.getMethod("removeHeader", String.class).invoke(rb, "Authorization");
                            rbCls.getMethod("removeHeader", String.class).invoke(rb, AUTH_HEADER);
                            rbCls.getMethod("header", String.class, String.class)
                                    .invoke(rb, "Authorization", String.valueOf(marker));
                            request = rbCls.getMethod("build").invoke(rb);
                        }
                        return chainProceed.invoke(chain, request);
                    } catch (InvocationTargetException e) {
                        Throwable target = e.getTargetException();
                        throw target != null ? target : e;
                    }
                }
                if ("toString".equals(name)) return "F4TAuthInterceptor";
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("equals".equals(name)) return proxy == (args != null && args.length > 0 ? args[0] : null);
                return null;
            }
        });
        Object builder = baseClient.getClass().getMethod("newBuilder").invoke(baseClient);
        Object builder2 = builder.getClass().getMethod("addInterceptor", interceptorCls).invoke(builder, interceptor);
        return builder2.getClass().getMethod("build").invoke(builder2);
    }

    private static OAuthCreds resolveOAuthCreds(long userId) {
        if (userId <= 0L) return null;
        Context ctx = appContext;
        if (ctx == null) return null;
        try {
            AccountManager am = AccountManager.get(ctx);
            Account[] accounts = am.getAccounts();
            if (accounts == null) return null;
            String want = String.valueOf(userId);
            String token = null;
            String secret = null;
            for (Account acc : accounts) {
                if (acc == null) continue;
                String type = acc.type == null ? "" : acc.type.toLowerCase(Locale.ROOT);
                if (!type.contains("twitter") && !type.contains("x.android")) continue;
                String uid = null;
                try {
                    uid = am.getUserData(acc, "account_user_id");
                } catch (Throwable ignored) {
                }
                if (!want.equals(uid)) continue;
                try {
                    token = am.peekAuthToken(acc, "com.twitter.android.oauth.token");
                    secret = am.peekAuthToken(acc, "com.twitter.android.oauth.token.secret");
                } catch (Throwable ignored) {
                }
                break;
            }
            if (token == null || token.isEmpty() || secret == null || secret.isEmpty()) {
                return null;
            }
            String[] keys = resolveConsumerAuth();
            if (keys[0] == null || keys[0].isEmpty() || keys[1] == null || keys[1].isEmpty()) {
                return null;
            }
            return new OAuthCreds(keys[0], keys[1], token, secret);
        } catch (Throwable t) {
            Log.w(TAG, "resolveOAuthCreds failed", t);
            return null;
        }
    }

    private static String[] resolveConsumerAuth() {
        String[] cached = consumerAuth;
        if (cached != null) return cached;
        String key = null;
        String secret = null;
        try {
            Context ctx = appContext;
            ClassLoader cl = ctx != null ? ctx.getClassLoader() : StockRequestAuth.class.getClassLoader();
            Class<?> cls = Class.forName("com.x.android.di.module.j", false, cl);
            Object inst = cls.getConstructor().newInstance();
            key = (String) cls.getMethod("b").invoke(inst);
            secret = (String) cls.getMethod("c").invoke(inst);
        } catch (Throwable ignored) {
        }
        if (key == null || key.isEmpty() || secret == null || secret.isEmpty()) {
            key = "3nVuSoBZnx6U4vzUxf5w";
            secret = "Bcs59EFbbsdF6Sl9Ng71smgStWEGwXXKSjYvPVt7qys";
        }
        String[] resolved = new String[]{key, secret};
        consumerAuth = resolved;
        return resolved;
    }

    private static String resolveOAuthGrant(long userId) {
        if (userId <= 0L) return null;
        Context ctx = appContext;
        if (ctx == null) return null;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(
                    "x-user-" + userId, Context.MODE_PRIVATE);
            String grant = prefs.getString("OAUTH_GRANT", null);
            if (grant != null && !grant.isEmpty()) return grant;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String buildOAuth1Header(String method, String url,
                                            Map<String, String> formParams,
                                            OAuthCreds creds) {
        try {
            String oauthNonce = nonce();
            String oauthTimestamp = String.valueOf(System.currentTimeMillis() / 1000L);
            Map<String, String> oauth = new LinkedHashMap<>();
            oauth.put("oauth_consumer_key", creds.consumerKey);
            oauth.put("oauth_nonce", oauthNonce);
            oauth.put("oauth_signature_method", "HMAC-SHA1");
            oauth.put("oauth_timestamp", oauthTimestamp);
            oauth.put("oauth_token", creds.token);
            oauth.put("oauth_version", "1.0");

            List<String[]> params = new ArrayList<>();
            for (Map.Entry<String, String> e : oauth.entrySet()) {
                params.add(new String[]{percentEncode(e.getKey()), percentEncode(e.getValue())});
            }
            URI uri = URI.create(url);
            String rawQuery = uri.getRawQuery();
            if (rawQuery != null && !rawQuery.isEmpty()) {
                for (String pair : rawQuery.split("&")) {
                    if (pair.isEmpty()) continue;
                    int eq = pair.indexOf('=');
                    String k = eq >= 0 ? pair.substring(0, eq) : pair;
                    String v = eq >= 0 ? pair.substring(eq + 1) : "";
                    params.add(new String[]{
                            percentEncode(percentDecode(k)),
                            percentEncode(percentDecode(v))
                    });
                }
            }
            if (formParams != null) {
                for (Map.Entry<String, String> e : formParams.entrySet()) {
                    if (e.getKey() == null || e.getValue() == null) continue;
                    params.add(new String[]{percentEncode(e.getKey()), percentEncode(e.getValue())});
                }
            }
            Collections.sort(params, new Comparator<String[]>() {
                @Override
                public int compare(String[] a, String[] b) {
                    int c = a[0].compareTo(b[0]);
                    return c != 0 ? c : a[1].compareTo(b[1]);
                }
            });
            StringBuilder paramString = new StringBuilder();
            for (String[] p : params) {
                if (paramString.length() > 0) paramString.append('&');
                paramString.append(p[0]).append('=').append(p[1]);
            }
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "https";
            String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
            int port = uri.getPort();
            boolean defaultPort = ("https".equals(scheme) && port == 443)
                    || ("http".equals(scheme) && port == 80);
            String path = uri.getRawPath();
            if (path == null || path.isEmpty()) path = "/";
            String baseUrl = scheme + "://" + host
                    + (port != -1 && !defaultPort ? ":" + port : "") + path;
            String baseString = method.toUpperCase(Locale.ROOT) + "&"
                    + percentEncode(baseUrl) + "&" + percentEncode(paramString.toString());
            String signingKey = percentEncode(creds.consumerSecret) + "&"
                    + percentEncode(creds.tokenSecret);
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(signingKey.getBytes("UTF-8"), "HmacSHA1"));
            String signature = Base64.encodeToString(
                    mac.doFinal(baseString.getBytes("UTF-8")), Base64.NO_WRAP);

            StringBuilder header = new StringBuilder("OAuth ");
            List<String> keys = new ArrayList<>(oauth.keySet());
            keys.add("oauth_signature");
            Collections.sort(keys);
            for (int i = 0; i < keys.size(); i++) {
                String k = keys.get(i);
                if (i > 0) header.append(", ");
                String v = "oauth_signature".equals(k) ? signature : oauth.get(k);
                header.append(percentEncode(k)).append("=\"")
                        .append(percentEncode(v)).append('"');
            }
            return header.toString();
        } catch (Throwable t) {
            Log.w(TAG, "OAuth1a sign failed", t);
            return null;
        }
    }

    private static String nonce() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    /** Decodes %XX UTF-8 sequences without turning '+' into space (RFC 3986 / OAuth 1.0a). */
    private static String percentDecode(String s) {
        if (s == null || s.indexOf('%') < 0) return s == null ? "" : s;
        try {
            int len = s.length();
            byte[] out = new byte[len];
            int pos = 0;
            for (int i = 0; i < len; i++) {
                char c = s.charAt(i);
                if (c == '%' && i + 2 < len) {
                    int hi = Character.digit(s.charAt(i + 1), 16);
                    int lo = Character.digit(s.charAt(i + 2), 16);
                    if (hi >= 0 && lo >= 0) {
                        out[pos++] = (byte) ((hi << 4) | lo);
                        i += 2;
                        continue;
                    }
                }
                if (c < 0x80) {
                    out[pos++] = (byte) c;
                } else {
                    byte[] utf = String.valueOf(c).getBytes("UTF-8");
                    if (pos + utf.length > out.length) {
                        byte[] grown = new byte[Math.max(out.length * 2, pos + utf.length)];
                        System.arraycopy(out, 0, grown, 0, pos);
                        out = grown;
                    }
                    System.arraycopy(utf, 0, out, pos, utf.length);
                    pos += utf.length;
                }
            }
            return new String(out, 0, pos, "UTF-8");
        } catch (Throwable t) {
            return s;
        }
    }

    private static String percentEncode(String value) {
        if (value == null) return "";
        try {
            byte[] bytes = value.getBytes("UTF-8");
            StringBuilder sb = new StringBuilder(bytes.length * 3);
            for (byte b : bytes) {
                int c = b & 0xFF;
                if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                        || (c >= '0' && c <= '9') || c == '-' || c == '.' || c == '_' || c == '~') {
                    sb.append((char) c);
                } else {
                    sb.append('%');
                    sb.append(Character.toUpperCase(Character.forDigit((c >> 4) & 0xF, 16)));
                    sb.append(Character.toUpperCase(Character.forDigit(c & 0xF, 16)));
                }
            }
            return sb.toString();
        } catch (Throwable t) {
            return value;
        }
    }
}
