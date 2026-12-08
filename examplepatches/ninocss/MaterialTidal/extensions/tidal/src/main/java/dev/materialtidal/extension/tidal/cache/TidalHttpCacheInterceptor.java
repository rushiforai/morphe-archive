package dev.materialtidal.extension.tidal.cache;

import java.io.IOException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy.Category;
import dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy.Rule;
import dev.materialtidal.extension.tidal.cache.TidalHttpSwrStore.CachedEntry;
import dev.materialtidal.extension.tidal.cache.TidalHttpSwrStore.LookupResult;
import dev.materialtidal.extension.tidal.cache.TidalHttpSwrStore.Status;
import okhttp3.Call;
import okhttp3.Headers;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * OkHttp application interceptor implementing memory-aware Stale-While-Revalidate (SWR)
 * caching for read-only TIDAL pages, playlists, collection lists, and search queries,
 * plus automatic targeted invalidation on successful mutating requests.
 */
public final class TidalHttpCacheInterceptor implements Interceptor {

    private static final TidalHttpCacheInterceptor INSTANCE = new TidalHttpCacheInterceptor();
    private static final Map<Call, Boolean> REVALIDATING_CALLS =
            Collections.synchronizedMap(new IdentityHashMap<>());

    private static final ExecutorService SWR_EXECUTOR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "MaterialTidal-SwrRevalidate");
        t.setDaemon(true);
        return t;
    });

    private TidalHttpCacheInterceptor() {
    }

    public static TidalHttpCacheInterceptor getInstance() {
        return INSTANCE;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Call activeCall = chain.call();
        boolean isSwrRevalidation = activeCall != null && REVALIDATING_CALLS.remove(activeCall) != null;

        if (!DynamicCacheConfig.isDynamicCacheEnabled()
                || !DynamicCacheConfig.isPagesAndPlaylistsCacheEnabled()) {
            return chain.proceed(request);
        }

        String method = request.method();
        String url = request.url().toString();

        // Mutating request -> proceed, then invalidate affected entities on success.
        if (!"GET".equalsIgnoreCase(method)) {
            Response resp = chain.proceed(request);
            try {
                if (resp.isSuccessful()) {
                    DynamicCacheRegistry.invalidateForMutation(method, url);
                }
            } catch (Throwable ignored) {
            }
            return resp;
        }

        Rule rule;
        String cacheKey;
        try {
            rule = TidalHttpCachePolicy.classify(method, url, DynamicCacheConfig.getTtlMultiplier());
            if (rule.category == Category.NONE) {
                return chain.proceed(request);
            }
            cacheKey = TidalHttpCachePolicy.canonicalKey(method, url);
        } catch (Throwable ignored) {
            return chain.proceed(request);
        }

        boolean bypassCache = isSwrRevalidation;
        if (!bypassCache) {
            String cc = request.header("Cache-Control");
            if (cc != null && (cc.contains("no-cache") || cc.contains("no-store") || cc.contains("max-age=0"))) {
                bypassCache = true;
            } else if (DynamicCacheRegistry.consumePullToRefresh(rule.category)) {
                bypassCache = true;
            }
        }

        TidalHttpSwrStore store = DynamicCacheRegistry.getHttpSwrStore();

        if (!bypassCache) {
            try {
                LookupResult lookup = store.get(cacheKey, rule.allowDisk, System.currentTimeMillis());
                if (lookup.status == Status.FRESH && lookup.entry != null) {
                    DynamicCacheRegistry.recordHttpHit();
                    return buildCachedResponse(request, lookup.entry, "HIT");
                }
                if (lookup.status == Status.STALE && lookup.entry != null) {
                    DynamicCacheRegistry.recordHttpStaleHit();
                    dispatchBackgroundRefresh(activeCall, cacheKey, store);
                    return buildCachedResponse(request, lookup.entry, "STALE");
                }
            } catch (Throwable ignored) {
                // Fall through to network
            }
        }

        if (!isSwrRevalidation) {
            DynamicCacheRegistry.recordHttpMiss();
        }

        Response networkResponse = chain.proceed(request);
        try {
            if (networkResponse.code() == 200 && networkResponse.body() != null) {
                long contentLen = networkResponse.body().contentLength();
                if (contentLen <= TidalHttpSwrStore.MAX_ENTRY_BYTES) {
                    MediaType mediaType = networkResponse.body().contentType();
                    byte[] bytes = networkResponse.body().bytes();
                    if (bytes.length > 0 && bytes.length <= TidalHttpSwrStore.MAX_ENTRY_BYTES) {
                        String ctStr = mediaType != null ? mediaType.toString() : "application/json; charset=utf-8";
                        String etag = networkResponse.header("ETag");
                        CachedEntry entry = new CachedEntry(
                                cacheKey,
                                rule.category,
                                200,
                                ctStr,
                                etag,
                                System.currentTimeMillis(),
                                rule.freshMs,
                                rule.swrMs,
                                bytes
                        );
                        store.put(entry, !isSwrRevalidation);
                    }
                    ResponseBody rebuiltBody = ResponseBody.create(mediaType, bytes);
                    return networkResponse.newBuilder().body(rebuiltBody).build();
                }
            }
        } catch (Throwable ignored) {
        }
        return networkResponse;
    }

    private static void dispatchBackgroundRefresh(
            Call originCall,
            String cacheKey,
            TidalHttpSwrStore store
    ) {
        if (originCall == null || !store.tryBeginSwrRefresh(cacheKey)) {
            return;
        }
        try {
            final Call cloned = originCall.clone();
            SWR_EXECUTOR.execute(() -> {
                REVALIDATING_CALLS.put(cloned, Boolean.TRUE);
                try (Response ignored = cloned.execute()) {
                    // intercept() updates store when 200 OK arrives
                } catch (Throwable ignored) {
                } finally {
                    REVALIDATING_CALLS.remove(cloned);
                    store.finishSwrRefresh(cacheKey);
                }
            });
        } catch (Throwable ignored) {
            store.finishSwrRefresh(cacheKey);
        }
    }

    private static Response buildCachedResponse(Request request, CachedEntry entry, String cacheTag) {
        MediaType mt = MediaType.parse(entry.contentType);
        ResponseBody body = ResponseBody.create(mt, entry.body);
        Headers.Builder hb = new Headers.Builder()
                .add("Content-Type", entry.contentType)
                .add("X-MT-Cache", cacheTag);
        if (entry.etag != null && !entry.etag.isEmpty()) {
            hb.add("ETag", entry.etag);
        }
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(entry.statusCode)
                .message("OK")
                .headers(hb.build())
                .body(body)
                .build();
    }
}
