/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.util.Log;

import com.android.volley.AuthFailureError;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Standard okio.Buffer cannot read Sync's obfuscated OkHttp body; capture the form at Volley. */
@SuppressWarnings("unused")
public final class RequestForms {
    private static final String TAG = "MixWebSession";

    private static final ThreadLocal<Form> PENDING = new ThreadLocal<>();

    private static final class Form {
        final String url;
        final String body;

        Form(String url, String body) {
            this.url = url;
            this.body = body;
        }
    }

    private RequestForms() {
    }

    public static void capture(com.android.volley.Request<?> request) {
        PENDING.remove();
        try {
            capture(request, request.getBody());
        } catch (AuthFailureError | RuntimeException error) {
            Log.w(TAG, "form capture failed: " + error.getClass().getSimpleName());
        }
    }

    public static void capture(com.android.volley.Request<?> request, byte[] body) {
        PENDING.remove();
        if (body != null) PENDING.set(new Form(request.getUrl(), new String(body, StandardCharsets.UTF_8)));
    }

    /** Shared by interceptors; each request-body build replaces the captured form. */
    public static String peek(String url) {
        Form form = PENDING.get();
        return form != null && url.equals(form.url) ? form.body : null;
    }

    public static String param(String form, String key) {
        if (form == null) return null;
        for (String pair : form.split("&")) {
            int split = pair.indexOf('=');
            if (split < 0 || !key.equals(pair.substring(0, split))) continue;
            try {
                return URLDecoder.decode(pair.substring(split + 1), "UTF-8");
            } catch (UnsupportedEncodingException error) {
                return null;
            }
        }
        return null;
    }
}
