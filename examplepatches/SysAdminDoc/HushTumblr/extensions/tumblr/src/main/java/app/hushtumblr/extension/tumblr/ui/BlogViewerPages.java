/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import java.io.IOException;
import java.util.List;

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

    private BlogViewerPages() {
    }

    /**
     * Called first thing in OkHttpClient.Builder.build(): puts this in front of the client's
     * interceptors, once, when the blog viewer hooks are in this build.
     */
    public static void install(OkHttpClient.Builder builder) {
        try {
            if (!PatchFamily.Capability.BLOG_VIEWER.installed()) return;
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
            after = BlogPages.blogPage(request.method(), url.host(), url.encodedPath()) ? BlogPages.marker(url.encodedQuery()) : null;
            page = after == null && BlogPages.blogPage(request.method(), url.host(), url.encodedPath()) && BlogViewer.on();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, BlogViewer.STEP, failure);
            return chain.proceed(request);
        }
        if (after != null) return viewerPage(chain, request, url, after);
        Response response = chain.proceed(request);
        if (!page || !response.isSuccessful()) return response;
        String body = read(response);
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
        String body = read(response);
        try {
            return answer(response, BlogPages.asViewerPage(body, after));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, BlogViewer.STEP, failure);
            return answer(response, BlogPages.emptyViewerPage());
        }
    }

    private static Response answer(Response response, String body) {
        return response.newBuilder().removeHeader("Content-Length").body(ResponseBody.create(body, jsonType())).build();
    }

    private static String read(Response response) throws IOException {
        try {
            ResponseBody body = response.body();
            return body == null ? "" : body.string();
        } finally {
            response.close();
        }
    }

    private static MediaType jsonType() {
        return MediaType.parse("application/json; charset=utf-8");
    }
}
