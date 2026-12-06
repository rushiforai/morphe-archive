/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.cache;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import app.morphe.extension.shared.Utils;

import androidx.annotation.NonNull;

import app.mix.extension.syncforreddit.media.inline.InlineLinkedImages;
import app.mix.extension.syncforreddit.media.providers.GiphyMedia;
import app.mix.extension.syncforreddit.media.providers.TenorMedia;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Downloads the GIFs and images of a thread's comments when the thread loads, and remembers
 * their order so the inline player can prepare the next ones ahead of the scroll.
 */
@SuppressWarnings("unused")
public final class ThreadMedia implements Interceptor {
    private static final String TAG = "MixSyncThreadMedia";
    // Sync's preload types for SettingsSingleton's "preload over this connection" check.
    private static final int PRELOAD_IMAGES = 0;
    private static final int PRELOAD_GIFS = 3;
    private static final int MAX_THREADS = 4;
    private static final long MAX_BODY_BYTES = 8L << 20;
    private static final int MAX_FILES = 60;

    private static final Pattern LINK = Pattern.compile("https://[^\\s()\\[\\]<>\"]+");

    private static final ExecutorService SCAN = Executors.newSingleThreadExecutor();
    private static volatile String currentThread;
    private static boolean observing;
    private static final Application.ActivityLifecycleCallbacks LIFECYCLE = new Application.ActivityLifecycleCallbacks() {
        @Override public void onActivityStopped(Activity activity) {
            String thread = threadOf(activity);
            leave(thread);
        }
        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityResumed(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override public void onActivityDestroyed(Activity activity) { }
    };
    /** Video files of recent threads in display order, newest thread last. */
    private static final Map<String, List<String>> VIDEOS = Collections.synchronizedMap(
            new LinkedHashMap<String, List<String>>(MAX_THREADS, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, List<String>> eldest) {
                    return size() > MAX_THREADS;
                }
            });

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        synchronized (ThreadMedia.class) {
            if (!observing) {
                ((Application) Utils.getContext().getApplicationContext())
                        .registerActivityLifecycleCallbacks(LIFECYCLE);
                observing = true;
            }
        }
        return builder.addInterceptor(new ThreadMedia());
    }

    /** Whether Sync's preload setting for the type allows downloading over this connection. */
    public static boolean preloadAllowed(int type) {
        throw new IllegalStateException("Sync preload settings bridge not installed");
    }

    public static boolean previewsEnabled() {
        throw new IllegalStateException("Sync inline preview settings bridge not installed");
    }

    /** The videos that follow the given one in the displayed Reddit discussion. */
    public static List<String> after(String thread, String video, int count) {
        if (thread == null) return Collections.emptyList();
        List<String> next = new ArrayList<>();
        synchronized (VIDEOS) {
            List<String> order = VIDEOS.get(thread);
            if (order == null) return next;
            int index = order.indexOf(video);
            for (int i = index + 1; i > 0 && i < order.size() && next.size() < count; i++)
                next.add(order.get(i));
        }
        return next;
    }

    public static String displayedThread(TextView text) {
        Context context = text.getContext();
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return threadOf((Activity) context);
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static String threadOf(Activity activity) {
        if (!"CommentsActivity".equals(activity.getClass().getSimpleName())) return null;
        String id = activity.getIntent().getStringExtra("POST_ID");
        if (id == null) {
            Object post = serializable(activity.getIntent(), "Post");
            if (post != null) id = postId(post);
        }
        return id;
    }

    /** The typed form from Android 13, which deprecates the untyped one that older versions need. */
    @SuppressWarnings("deprecation")
    private static Object serializable(android.content.Intent intent, String name) {
        return android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU
                ? intent.getSerializableExtra(name, java.io.Serializable.class)
                : intent.getSerializableExtra(name);
    }

    public static String postId(Object post) {
        throw new IllegalStateException("Sync post-id bridge not installed");
    }

    public static synchronized void leave(String thread) {
        if (thread == null || !thread.equals(currentThread)) return;
        currentThread = null;
        MediaCache.cancelPrefetch(thread);
    }

    public static boolean warmingAllowed() {
        return TenorMedia.animationsEnabled() && preloadAllowed(PRELOAD_GIFS);
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Response response = chain.proceed(request);
        // Load-more belongs to the displayed discussion, so its comments add to that thread's media.
        boolean more = isLoadMore(request);
        String thread = more ? currentThread : threadId(request);
        if (thread == null || !response.isSuccessful() || response.body() == null) return response;
        if (!more) {
            synchronized (ThreadMedia.class) {
                String previous = currentThread;
                currentThread = thread;
                if (previous != null && !previous.equals(thread)) MediaCache.cancelPrefetch(previous);
            }
        }
        if (response.body().contentLength() > MAX_BODY_BYTES) {
            Log.d(TAG, "thread media scan skipped: response exceeds limit");
            return response;
        }
        okhttp3.ResponseBody sample = response.peekBody(MAX_BODY_BYTES + 1);
        if (sample.contentLength() > MAX_BODY_BYTES) {
            Log.d(TAG, "thread media scan skipped: response exceeds limit");
            return response;
        }
        String body = sample.string();
        SCAN.execute(() -> scan(thread, body, more));
        return response;
    }

    private static boolean isLoadMore(Request request) {
        List<String> segments = request.url().pathSegments();
        return "oauth.reddit.com".equals(request.url().host()) && segments.size() == 2
                && "api".equals(segments.get(0)) && segments.get(1).startsWith("morechildren");
    }

    private static String threadId(Request request) {
        if (!"GET".equals(request.method())) return null;
        String host = request.url().host();
        if (!"oauth.reddit.com".equals(host) && !"www.reddit.com".equals(host)) return null;
        List<String> segments = request.url().pathSegments();
        int comments = segments.indexOf("comments");
        if (comments < 0 || comments + 1 >= segments.size()) return null;
        String id = segments.get(comments + 1);
        return id.endsWith(".json") ? id.substring(0, id.length() - 5) : id;
    }

    /** [more] adds a load-more page's media after what the thread already has. */
    private static void scan(String thread, String body, boolean more) {
        if (!thread.equals(currentThread)) return;
        try {
            boolean previews = previewsEnabled();
            boolean gifs = warmingAllowed();
            boolean images = preloadAllowed(PRELOAD_IMAGES);
            if (!previews || !gifs && !images) return;
            List<String> texts = new ArrayList<>();
            collect(new JSONTokener(body).nextValue(), texts);
            Set<String> videos = new LinkedHashSet<>();
            Set<String> stills = new LinkedHashSet<>();
            Set<String> order = new LinkedHashSet<>();
            for (String text : texts) {
                if (!thread.equals(currentThread)) return;
                media(text, videos, stills, order);
            }
            synchronized (VIDEOS) {
                List<String> known = VIDEOS.get(thread);
                if (!more || known == null) {
                    VIDEOS.put(thread, new ArrayList<>(videos));
                } else {
                    for (String video : videos) if (!known.contains(video)) known.add(video);
                }
            }
            if (!thread.equals(currentThread)) return;
            Set<String> selected = new LinkedHashSet<>();
            for (String url : order) {
                if (selected.size() >= MAX_FILES) break;
                if (!gifs && videos.contains(url) || !images && stills.contains(url)) continue;
                selected.add(url);
            }
            Set<String> first = new LinkedHashSet<>();
            for (String url : selected) {
                if (first.size() >= 3) break;
                first.add(url);
            }
            if (!thread.equals(currentThread)) return;
            if (!more) MediaCache.pin(first);
            for (String url : selected) {
                if (!thread.equals(currentThread)) break;
                MediaCache.prefetch(thread, url);
            }
            Log.d(TAG, (more ? "load-more" : "thread") + " media videos=" + videos.size()
                    + " images=" + stills.size() + " queued=" + selected.size());
        } catch (JSONException | RuntimeException error) {
            Log.w(TAG, "scan failed: " + error.getClass().getSimpleName());
        }
    }

    /** Post and comment bodies in thread order, replies after their parent. */
    private static void collect(Object node, List<String> texts) {
        if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int i = 0; i < array.length(); i++) collect(array.opt(i), texts);
        } else if (node instanceof JSONObject) {
            JSONObject object = (JSONObject) node;
            for (String key : new String[]{"selftext", "body"}) {
                String text = object.optString(key, null);
                if (text != null && !text.isEmpty()) texts.add(text);
            }
            // "json" and "things" hold a load-more page's comments.
            for (String key : new String[]{"json", "data", "things", "children", "replies"})
                collect(object.opt(key), texts);
        }
    }

    /** The files the inline previews of a body will load, as they appear in it. */
    private static void media(String text, Set<String> videos, Set<String> stills,
                              Set<String> order) {
        text = text.replace("&amp;", "&");
        Matcher giphy = GiphyMedia.KEY.matcher(text);
        while (giphy.find()) {
            String video = GiphyMedia.video(giphy.group());
            if (video != null) { videos.add(video); order.add(video); }
            String poster = GiphyMedia.poster(giphy.group());
            if (poster != null) { stills.add(poster); order.add(poster); }
        }
        // Every link that inlines, bare or with its own text.
        Matcher link = LINK.matcher(text);
        while (link.find()) {
            String url = link.group();
            if (TenorMedia.isTenorLanding(url)) {
                tenor(url, videos, stills, order);
                continue;
            }
            String image = InlineLinkedImages.imageUrl(url, url, true);
            if (image != null) { stills.add(image); order.add(image); }
        }
    }

    private static void tenor(String url, Set<String> videos, Set<String> stills, Set<String> order) {
        try {
            String target = TenorMedia.prefetchTarget(url);
            if (target != null) {
                (TenorMedia.animationsEnabled() ? videos : stills).add(target);
                order.add(target);
            }
        } catch (IOException | RuntimeException error) {
            Log.w(TAG, "tenor lookup failed: " + error.getClass().getSimpleName());
        }
    }
}
