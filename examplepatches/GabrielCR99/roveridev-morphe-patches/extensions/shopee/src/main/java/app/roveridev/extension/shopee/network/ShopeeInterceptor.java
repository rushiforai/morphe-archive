/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.network;

import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * The first interceptor of every OkHttp client the app builds. Shopee's native screens and its
 * React Native screens both load their data through OkHttp, so this sees every API response,
 * and lets the registered {@link ResponseFilter}s edit Shopee's JSON before the app reads it.
 */
@SuppressWarnings("unused")
public final class ShopeeInterceptor implements Interceptor {

    private static final String TAG = "ShopeeInterceptor";

    private static final ShopeeInterceptor INSTANCE = new ShopeeInterceptor();

    private static final List<ResponseFilter> filters = new CopyOnWriteArrayList<>();

    /** Host fragments whose requests are answered locally with an empty response, never sent. */
    private static final List<String> blockedHosts = new CopyOnWriteArrayList<>();

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private ShopeeInterceptor() {
    }

    /** Called by the patch at the start of OkHttpClient.Builder.build(). */
    public static void install(OkHttpClient.Builder builder) {
        List<Interceptor> interceptors = builder.interceptors();
        if (!interceptors.contains(INSTANCE)) {
            // First, so no other interceptor can answer a request before this one sees it.
            interceptors.add(0, INSTANCE);
        }
    }

    public static void register(ResponseFilter filter) {
        filters.add(filter);
    }

    public static void block(String hostFragment) {
        blockedHosts.add(hostFragment);
    }

    private static boolean isBlocked(String host) {
        for (String fragment : blockedHosts) {
            if (host.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Shopee's OkHttp adds this method to Interceptor. Its dex has it abstract, so every interceptor
     * must declare it; OkHttp uses the name for request tracing and to find its Cronet interceptors.
     */
    public String getName() {
        return "Interceptor";
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String host = request.url().host();
        String path = request.url().encodedPath();

        if (isBlocked(host)) {
            return new Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(ResponseBody.create(JSON, "{}"))
                    .build();
        }

        Response response = chain.proceed(request);
        if (filters.isEmpty() || !host.contains("shopee.")) {
            return response;
        }

        List<ResponseFilter> matching = new ArrayList<>();
        for (ResponseFilter filter : filters) {
            if (filter.matches(path)) {
                matching.add(filter);
            }
        }
        if (matching.isEmpty()) {
            return response;
        }
        return filter(path, response, matching);
    }

    private static Response filter(String path, Response response, List<ResponseFilter> matching) throws IOException {
        ResponseBody body = response.body();
        MediaType type = body == null ? null : body.contentType();
        String encoding = response.header("Content-Encoding");
        if (body == null || type == null || !"json".equals(type.subtype())
                || (encoding != null && !"identity".equalsIgnoreCase(encoding))) {
            return response;
        }

        String text = body.string();
        boolean changed = false;
        try {
            JSONObject json = new JSONObject(text);
            for (ResponseFilter filter : matching) {
                changed |= filter.apply(path, json);
            }
            if (changed) {
                text = json.toString();
            }
        } catch (Throwable ex) {
            Log.w(TAG, "Could not filter " + path, ex);
        }
        // The original body was consumed by string(), so it is always replaced.
        return response.newBuilder()
                .removeHeader("Content-Length")
                .body(ResponseBody.create(type, text))
                .build();
    }
}
