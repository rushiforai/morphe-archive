package com.hfbauman.morphe.extension.colgate;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Dynamic proxy implementing Colgate Connect's obfuscated OkHttp Interceptor (mb1.w).
 *
 * Behavior:
 * - While live servers are reachable (and forceOffline == false), requests pass through normally
 *   so users can sync their real account and brushing history before Dec 11.
 * - If offline, forceOffline == true, or the backend fails / returns 404/410/5xx/401/403,
 *   returns synthetic 200 OK JSON responses so login, BLE pairing, and local brushing keep working.
 */
@SuppressWarnings("unused")
public final class OfflineInterceptor implements InvocationHandler {
    private static final String TAG = "ColgateOfflineNet";
    private static final AtomicLong NEXT_BRUSHING_ID = new AtomicLong(900000L);

    private static Class<?> clsInterceptor;       // mb1.w
    private static Method mChainRequest;          // mb1.w$a.f() -> mb1.b0
    private static Method mChainProceed;          // mb1.w$a.b(mb1.b0) -> mb1.d0
    private static Method mReqUrl;                // mb1.b0.j() -> mb1.v
    private static Method mReqMethod;             // mb1.b0.g() -> String
    private static Method mReqBody;               // mb1.b0.a() -> mb1.c0
    private static Method mReqBodyWriteTo;        // mb1.c0.g(ac1.d)
    private static Class<?> clsBuffer;            // ac1.c
    private static Method mBufferReadUtf8;        // ac1.c.v0() -> byte[]
    private static Method mRespCode;              // mb1.d0.h() -> int
    private static Constructor<?> ctorRespBuilder;// mb1.d0$a()
    private static Method mBuilderRequest;        // d0$a.s(b0)
    private static Method mBuilderProtocol;       // d0$a.q(a0)
    private static Method mBuilderCode;           // d0$a.g(int)
    private static Method mBuilderMessage;        // d0$a.n(String)
    private static Method mBuilderHeader;         // d0$a.a(String, String)
    private static Method mBuilderBody;           // d0$a.b(e0)
    private static Method mBuilderBuild;          // d0$a.c() -> d0
    private static Object protoHttp11;            // mb1.a0.HTTP_1_1
    private static Object jsonMediaType;          // mb1.x ("application/json; charset=utf-8")
    private static Object respBodyCompanion;      // mb1.e0.f46076e
    private static Method mRespBodyCreate;        // mb1.e0$b.c(byte[], mb1.x) -> mb1.e0

    private static volatile boolean reflectionReady = false;

    private OfflineInterceptor() {}

    public static void attach(Object okHttpBuilder) {
        if (okHttpBuilder == null) return;
        try {
            Object interceptor = create();
            if (interceptor != null) {
                Method mAddInterceptor = okHttpBuilder.getClass().getMethod("a", clsInterceptor);
                mAddInterceptor.invoke(okHttpBuilder, interceptor);
                Log.i(TAG, "Attached OfflineInterceptor to OkHttpClient.Builder");
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to attach OfflineInterceptor", t);
        }
    }

    public static Object create() {
        try {
            initReflection();
            return Proxy.newProxyInstance(
                    clsInterceptor.getClassLoader(),
                    new Class<?>[]{clsInterceptor},
                    new OfflineInterceptor()
            );
        } catch (Throwable t) {
            Log.e(TAG, "Failed to create OfflineInterceptor proxy", t);
            return null;
        }
    }

    private static synchronized void initReflection() throws Exception {
        if (reflectionReady) return;
        ClassLoader cl = OfflineInterceptor.class.getClassLoader();
        if (cl == null) cl = Thread.currentThread().getContextClassLoader();

        clsInterceptor = Class.forName("mb1.w", false, cl);
        Class<?> clsChain = Class.forName("mb1.w$a", false, cl);
        Class<?> clsRequest = Class.forName("mb1.b0", false, cl);
        Class<?> clsRequestBody = Class.forName("mb1.c0", false, cl);
        Class<?> clsResponse = Class.forName("mb1.d0", false, cl);
        Class<?> clsRespBuilder = Class.forName("mb1.d0$a", false, cl);
        Class<?> clsRespBody = Class.forName("mb1.e0", false, cl);
        Class<?> clsRespBodyCompanion = Class.forName("mb1.e0$b", false, cl);
        Class<?> clsProtocol = Class.forName("mb1.a0", false, cl);
        Class<?> clsMediaType = Class.forName("mb1.x", false, cl);
        Class<?> clsMediaTypeCompanion = Class.forName("mb1.x$a", false, cl);
        Class<?> clsSink = Class.forName("ac1.d", false, cl);
        clsBuffer = Class.forName("ac1.c", false, cl);

        mChainRequest = clsChain.getMethod("f");
        mChainProceed = clsChain.getMethod("b", clsRequest);
        mReqUrl = clsRequest.getMethod("j");
        mReqMethod = clsRequest.getMethod("g");
        mReqBody = clsRequest.getMethod("a");
        mReqBodyWriteTo = clsRequestBody.getMethod("g", clsSink);
        mBufferReadUtf8 = clsBuffer.getMethod("v0");

        mRespCode = clsResponse.getMethod("h");
        ctorRespBuilder = clsRespBuilder.getConstructor();
        mBuilderRequest = clsRespBuilder.getMethod("s", clsRequest);
        mBuilderProtocol = clsRespBuilder.getMethod("q", clsProtocol);
        mBuilderCode = clsRespBuilder.getMethod("g", int.class);
        mBuilderMessage = clsRespBuilder.getMethod("n", String.class);
        mBuilderHeader = clsRespBuilder.getMethod("a", String.class, String.class);
        mBuilderBody = clsRespBuilder.getMethod("b", clsRespBody);
        mBuilderBuild = clsRespBuilder.getMethod("c");

        Field fHttp11 = clsProtocol.getField("HTTP_1_1");
        protoHttp11 = fHttp11.get(null);

        Field fMtComp = clsMediaType.getField("f46261e");
        Object mtComp = fMtComp.get(null);
        Method mParseMt = clsMediaTypeCompanion.getMethod("b", String.class);
        jsonMediaType = mParseMt.invoke(mtComp, "application/json; charset=utf-8");

        Field fRbComp = clsRespBody.getField("f46076e");
        respBodyCompanion = fRbComp.get(null);
        mRespBodyCreate = clsRespBodyCompanion.getMethod("c", byte[].class, clsMediaType);

        reflectionReady = true;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (!"a".equals(method.getName()) || args == null || args.length != 1) {
            return method.invoke(this, args);
        }

        Object chain = args[0];
        Object request = mChainRequest.invoke(chain);
        String url = String.valueOf(mReqUrl.invoke(request));
        String httpMethod = String.valueOf(mReqMethod.invoke(request));

        // 1. If not forced offline, try the live server first (allows real sync before Dec 11)
        if (!OfflineConfig.isForceOffline()) {
            try {
                Object liveResp = mChainProceed.invoke(chain, request);
                int code = (Integer) mRespCode.invoke(liveResp);
                if (code >= 200 && code < 400) {
                    return liveResp;
                }
                Log.w(TAG, "Live server returned HTTP " + code + " for " + httpMethod + " " + url + "; falling back to offline mock");
            } catch (Throwable t) {
                Log.w(TAG, "Live request failed for " + httpMethod + " " + url + "; falling back to offline mock");
            }
        }

        // 2. Build synthetic 200 OK offline response
        String reqBodyStr = readRequestBody(request);
        String mockJson = buildMockJson(httpMethod, url, reqBodyStr);
        Log.i(TAG, "Offline mock -> " + httpMethod + " " + url);
        return buildOkJsonResponse(request, mockJson);
    }

    private String readRequestBody(Object request) {
        try {
            Object body = mReqBody.invoke(request);
            if (body == null) return "";
            Object buffer = clsBuffer.getDeclaredConstructor().newInstance();
            mReqBodyWriteTo.invoke(body, buffer);
            byte[] bytes = (byte[]) mBufferReadUtf8.invoke(buffer);
            return bytes != null ? new String(bytes, StandardCharsets.UTF_8) : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private Object buildOkJsonResponse(Object request, String json) throws Exception {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        Object respBody = mRespBodyCreate.invoke(respBodyCompanion, bytes, jsonMediaType);
        Object builder = ctorRespBuilder.newInstance();
        mBuilderRequest.invoke(builder, request);
        mBuilderProtocol.invoke(builder, protoHttp11);
        mBuilderCode.invoke(builder, 200);
        mBuilderMessage.invoke(builder, "OK");
        mBuilderHeader.invoke(builder, "Content-Type", "application/json; charset=utf-8");
        mBuilderBody.invoke(builder, respBody);
        return mBuilderBuild.invoke(builder);
    }

    private String buildMockJson(String method, String url, String reqBody) {
        try {
            // Email verification code request
            if (url.contains("/accounts/authorization_code")) {
                return "{}";
            }

            // Email verification code validation
            if (url.contains("/accounts/validate_code")) {
                JSONObject req = safeJsonObject(reqBody);
                JSONObject resp = new JSONObject();
                resp.put("code", req.optString("code", "000000"));
                resp.put("email", req.optString("email", OfflineConfig.email));
                resp.put("token", "offline_validation_token");
                return resp.toString();
            }

            // Login / Sign-up / Account fetch & update
            if (url.contains("/accounts/request_token")
                    || url.contains("/accounts/signup_with_mail_confirmation")
                    || url.contains("/accounts/loginWithGoogle")
                    || url.contains("/accounts/signUpWithGoogle")
                    || url.matches(".*/v3/accounts/[0-9]+/?(\\?.*)?$")) {
                JSONObject req = safeJsonObject(reqBody);
                String reqEmail = req.optString("email", "");
                return OfflineConfig.buildAccountResponseJson(reqEmail).toString();
            }

            // Token refresh
            if (url.contains("/accounts/refresh_token")) {
                JSONObject resp = new JSONObject();
                resp.put("access_token", "offline_access_token_" + OfflineConfig.accountId);
                resp.put("refresh_token", "offline_refresh_token_" + OfflineConfig.accountId);
                return resp.toString();
            }

            // Toothbrush pairing / update
            if (url.contains("/toothbrushes/accounts/")) {
                JSONObject req = safeJsonObject(reqBody);
                JSONObject resp = new JSONObject();
                resp.put("account_id", OfflineConfig.accountId);
                resp.put("profile_id", OfflineConfig.profileId);
                if (req.has("mac_address")) resp.put("mac_address", req.optString("mac_address"));
                if (req.has("device_id")) resp.put("device_id", req.optString("device_id"));
                if (req.has("fw_version")) resp.put("fw_version", req.optLong("fw_version", 0L));
                if (req.has("hw_version")) resp.put("hw_version", req.optLong("hw_version", 0L));
                resp.put("OTA_disable", true);
                if (req.has("bluetooth_id")) resp.put("bluetooth_id", req.optString("bluetooth_id"));
                resp.put("name", req.optString("name", "Colgate Toothbrush"));
                if (req.has("serial")) resp.put("serial", req.optString("serial"));
                resp.put("tokens", new JSONArray());
                return resp.toString();
            }

            // Brushings sync (POST = echo back with generated IDs; GET = seed brushings or empty)
            if (url.contains("/brushings")) {
                if ("POST".equalsIgnoreCase(method)) {
                    JSONObject req = safeJsonObject(reqBody);
                    JSONArray submitted = req.optJSONArray("brushings");
                    JSONArray echoed = new JSONArray();
                    if (submitted != null) {
                        for (int i = 0; i < submitted.length(); i++) {
                            JSONObject b = submitted.optJSONObject(i);
                            if (b != null) {
                                if (!b.has("id") || b.optLong("id", 0L) == 0L) {
                                    b.put("id", NEXT_BRUSHING_ID.incrementAndGet());
                                }
                                if (!b.has("profile")) {
                                    b.put("profile", OfflineConfig.profileId);
                                }
                                echoed.put(b);
                            }
                        }
                    }
                    JSONObject resp = new JSONObject();
                    resp.put("brushings", echoed);
                    resp.put("total_count", echoed.length());
                    return resp.toString();
                } else if ("GET".equalsIgnoreCase(method)) {
                    JSONArray seed = OfflineConfig.getSeedBrushings();
                    JSONArray list = seed != null ? seed : new JSONArray();
                    JSONObject resp = new JSONObject();
                    resp.put("brushings", list);
                    resp.put("total_count", list.length());
                    return resp.toString();
                }
                return "{}";
            }

            // List-shaped endpoints
            if (url.contains("/list/")
                    || url.contains("/products")
                    || url.contains("/whatsnew")
                    || url.contains("/journal/")) {
                return "[]";
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error building mock JSON for " + url, t);
        }
        return "{}";
    }

    private static JSONObject safeJsonObject(String s) {
        if (s == null || s.trim().isEmpty()) return new JSONObject();
        try {
            return new JSONObject(s);
        } catch (Throwable t) {
            return new JSONObject();
        }
    }
}
