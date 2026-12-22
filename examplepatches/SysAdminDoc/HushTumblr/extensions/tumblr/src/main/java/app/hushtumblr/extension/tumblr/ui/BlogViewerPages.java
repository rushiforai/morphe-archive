/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * The network side of Full screen stays on the blog (#28, {@link BlogPages} has the why). It sits
 * first among every OkHttp client's interceptors, ahead of the ones that sign and send Tumblr's
 * requests, so the request it sends in place of the viewer's is signed like the app's own. While the
 * switch is on it notes the posts on each blog page that comes back, and answers the viewer's marked
 * requests with that blog's posts. Every other request goes on as the app wrote it.
 */
public final class BlogViewerPages implements Interceptor {
    private static final BlogViewerPages INSTANCE = new BlogViewerPages();
    private static final Object MEMORY_CALLBACK_LOCK = new Object();
    @Nullable
    private static WeakReference<Context> memoryCallbackContext;
    private static final ComponentCallbacks2 MEMORY_CALLBACKS = new ComponentCallbacks2() {
        @Override
        public void onTrimMemory(int level) {
            BlogViewerPages.onTrimMemory(level);
        }

        @Override
        public void onConfigurationChanged(Configuration newConfig) {
        }

        @Override
        public void onLowMemory() {
            BlogViewerPages.onLowMemory();
        }
    };

    private BlogViewerPages() {
    }

    /**
     * Registers a {@link ComponentCallbacks2} listener on [context]'s application context so
     * Android trim and low-memory callbacks evict cached blog viewer pages. Safe to call more than
     * once and never throws.
     */
    public static void registerMemoryCallbacks(@Nullable Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context candidate = app != null ? app : context;
        if (!(candidate instanceof Application)) return;
        synchronized (MEMORY_CALLBACK_LOCK) {
            Context previous = memoryCallbackContext == null ? null : memoryCallbackContext.get();
            if (previous == candidate) return;
            if (previous != null) {
                try {
                    previous.unregisterComponentCallbacks(MEMORY_CALLBACKS);
                } catch (Throwable ignored) {
                }
            }
            try {
                candidate.registerComponentCallbacks(MEMORY_CALLBACKS);
                memoryCallbackContext = new WeakReference<>(candidate);
            } catch (Throwable ignored) {
                memoryCallbackContext = null;
            }
        }
    }

    /** Trims or clears cached blog viewer pages in response to {@link ComponentCallbacks2#onTrimMemory}. */
    public static void onTrimMemory(int level) {
        BlogPages.onTrimMemory(level);
    }

    /** Clears cached blog viewer pages in response to {@link ComponentCallbacks2#onLowMemory}. */
    public static void onLowMemory() {
        BlogPages.onLowMemory();
    }

    /** Unregisters the memory callback from any test application context. */
    static void resetMemoryCallbacksForTests() {
        synchronized (MEMORY_CALLBACK_LOCK) {
            Context previous = memoryCallbackContext == null ? null : memoryCallbackContext.get();
            memoryCallbackContext = null;
            if (previous != null) {
                try {
                    previous.unregisterComponentCallbacks(MEMORY_CALLBACKS);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /**
     * Called first thing in OkHttpClient.Builder.build(): puts this in front of the client's
     * interceptors, once, when the blog viewer hooks are in this build.
     */
    public static void install(OkHttpClient.Builder builder) {
        try {
            if (!PatchFamily.Capability.BLOG_VIEWER.installed()) return;
            registerMemoryCallbacks(Utils.getContext());
            List<Interceptor> interceptors = builder.interceptors();
            for (Interceptor each : interceptors) if (each instanceof BlogViewerPages) return;
            interceptors.add(0, INSTANCE);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, BlogViewer.STEP, failure);
        }
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl url = request.url();
        String after;
        boolean page;
        try {
            boolean blogPage = BlogPages.blogPage(request.method(), url.host(), url.encodedPath());
            after = blogPage ? BlogPages.marker(url.encodedQuery()) : null;
            page = after == null && blogPage && BlogViewer.on();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, BlogViewer.STEP, failure);
            return chain.proceed(request);
        }
        if (after != null) return viewerPage(chain, request, url, after);
        Response response = chain.proceed(request);
        if (!page || !response.isSuccessful()) return response;
        String body = ReplyText.read(response);
        if (body == null) return response;
        try {
            String query = url.encodedQuery();
            BlogPages.remember(url.encodedPath() + (query == null ? "" : "?" + query), body);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, BlogViewer.STEP, failure);
        }
        return answer(response, body);
    }

    /** The viewer's request for a blog page: the page sent without the marker, answered as the viewer reads it. */
    private static Response viewerPage(Chain chain, Request request, HttpUrl url, String after) throws IOException {
        HttpUrl unmarked = url.newBuilder().encodedQuery(BlogPages.unmarked(url.encodedQuery())).build();
        Response response = chain.proceed(request.newBuilder().url(unmarked).build());
        if (!response.isSuccessful()) return response;
        String body = ReplyText.read(response);
        if (body == null) {
            // The viewer can't read a blog page's shape, so a page too big or still encoded ends its posts here.
            response.close();
            return answer(response, BlogPages.emptyViewerPage());
        }
        try {
            return answer(response, BlogPages.asViewerPage(body, after));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, BlogViewer.STEP, failure);
            return answer(response, BlogPages.emptyViewerPage());
        }
    }

    private static Response answer(Response response, String body) {
        return response.newBuilder().removeHeader("Content-Length").removeHeader("Content-Encoding")
                .body(ResponseBody.create(body, jsonType())).build();
    }

    private static MediaType jsonType() {
        return MediaType.parse("application/json; charset=utf-8");
    }
}
