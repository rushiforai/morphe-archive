package dev.materialtidal.extension.tidal.cache;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import java.lang.reflect.Field;
import java.util.List;

import dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;

/**
 * Static smali-friendly entry points invoked from TIDAL bytecode hooks injected by
 * {@code DynamicCachePatch}.
 */
@SuppressWarnings("unused")
public final class DynamicCacheBridge {

    private static volatile boolean coilFieldsResolved = false;
    private static volatile Field coilRespectCacheHeadersField;
    private static volatile Field coilMaxParallelismField;

    private DynamicCacheBridge() {
    }

    public static void onAppCreate(Context context) {
        if (context == null) {
            return;
        }
        try {
            PatchSettingsPrefs.ensureInitialized(context);
            DynamicCacheConfig.initFromContext(context);
            DynamicCacheRegistry.init(context);
        } catch (Throwable ignored) {
        }
    }

    public static void attachHttpCacheInterceptor(OkHttpClient.Builder builder) {
        if (builder == null) {
            return;
        }
        try {
            List<Interceptor> interceptors = builder.interceptors();
            TidalHttpCacheInterceptor target = TidalHttpCacheInterceptor.getInstance();
            for (int i = 0; i < interceptors.size(); i++) {
                if (interceptors.get(i) instanceof TidalHttpCacheInterceptor) {
                    return;
                }
            }
            // Prepend so our SWR cache responds before downstream logging/network layers.
            interceptors.add(0, target);
        } catch (Throwable ignored) {
            try {
                builder.addInterceptor(TidalHttpCacheInterceptor.getInstance());
            } catch (Throwable ignored2) {
            }
        }
    }

    public static Object wrapAlbumPage(int id, String refreshToken, Object originalObservable) {
        return wrapDynamicPageInt("album", id, refreshToken, originalObservable);
    }

    public static Object wrapArtistPage(int id, String refreshToken, Object originalObservable) {
        return wrapDynamicPageInt("artist", id, refreshToken, originalObservable);
    }

    public static Object wrapMixPage(String id, String refreshToken, Object originalObservable) {
        return wrapDynamicPageString("mix", id, refreshToken, originalObservable);
    }

    public static Object wrapGenericPage(String path, String refreshToken, Object originalObservable) {
        return wrapDynamicPageString("page", path, refreshToken, originalObservable);
    }

    public static Object wrapDynamicPageInt(
            String pageKind,
            int id,
            String refreshToken,
            Object originalObservable
    ) {
        return DynamicPageRamCache.wrapObservable(
                pageKind,
                Integer.toString(id),
                refreshToken,
                originalObservable
        );
    }

    public static Object wrapDynamicPageString(
            String pageKind,
            String idOrPath,
            String refreshToken,
            Object originalObservable
    ) {
        return DynamicPageRamCache.wrapObservable(
                pageKind,
                idOrPath,
                refreshToken,
                originalObservable
        );
    }

    public static Object wrapPlaylistItems(
            Object owner,
            int offset,
            int limit,
            Object originalObservable
    ) {
        return PlaylistRamCache.wrapObservable(owner, offset, limit, originalObservable);
    }

    public static boolean interceptFragmentNavigation(
            Object mainActivity,
            int containerId,
            Bundle args,
            Intent intent,
            boolean addToBackStack
    ) {
        return TabFragmentCacheController.interceptNavigate(
                mainActivity,
                containerId,
                args,
                intent,
                addToBackStack
        );
    }

    public static void onHomeViewEvent(Object eventObj) {
        if (eventObj == null) {
            return;
        }
        try {
            String name = eventObj.getClass().getName();
            if (name.endsWith("$e") || name.endsWith("$f")) {
                String str = eventObj.toString();
                if (str.startsWith("PullToRefreshEvent") || "RefreshEvent".equals(str)) {
                    DynamicCacheRegistry.markPullToRefresh("HOME");
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onPullToRefresh(String scope) {
        DynamicCacheRegistry.markPullToRefresh(scope);
    }

    /**
     * Tunes Coil's {@code ImageLoaderOptions} ({@code Lcm8;}) constructed inside {@code ImageLoader.Builder}:
     * disables redundant HTTP cache-header revalidation for immutable CDN cover URLs and scales
     * decoder parallelism dynamically to the device's CPU count and cache profile.
     */
    public static void tuneCoilOptions(Object coilOptions) {
        if (coilOptions == null || !DynamicCacheConfig.isImageCacheTuningEnabled()) {
            return;
        }
        try {
            if (!coilFieldsResolved) {
                synchronized (DynamicCacheBridge.class) {
                    if (!coilFieldsResolved) {
                        Field[] fields = coilOptions.getClass().getDeclaredFields();
                        Field thirdBool = null;
                        int boolIdx = 0;
                        Field intField = null;
                        for (Field f : fields) {
                            if (f.getType() == boolean.class) {
                                boolIdx++;
                                // Lcm8; has 3 booleans: addLastModifiedToFileCacheKey, networkObserverEnabled, respectCacheHeaders
                                if (boolIdx == 3) {
                                    thirdBool = f;
                                }
                            } else if (f.getType() == int.class && intField == null) {
                                intField = f;
                            }
                        }
                        if (thirdBool != null) {
                            thirdBool.setAccessible(true);
                            coilRespectCacheHeadersField = thirdBool;
                        }
                        if (intField != null) {
                            intField.setAccessible(true);
                            coilMaxParallelismField = intField;
                        }
                        coilFieldsResolved = true;
                    }
                }
            }
            if (coilRespectCacheHeadersField != null) {
                coilRespectCacheHeadersField.setBoolean(coilOptions, false);
            }
            if (coilMaxParallelismField != null) {
                coilMaxParallelismField.setInt(
                        coilOptions,
                        DynamicCacheConfig.getCurrentBudgets().coilMaxParallelism
                );
            }
        } catch (Throwable ignored) {
        }
    }
}
