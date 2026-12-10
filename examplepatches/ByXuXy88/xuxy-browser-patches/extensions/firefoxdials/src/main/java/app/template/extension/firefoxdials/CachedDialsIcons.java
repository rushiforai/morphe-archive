package app.template.extension.firefoxdials;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Already loaded normal-tab favicons and Firefox's non-private disk cache. Never does network I/O. */
final class CachedDialsIcons {
    private static final String PKG = "mozilla.components.browser.icons.";
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int MAX_SIDE = 128;
    private static final int MAX_RESOURCES = 12;
    private static final int MAX_TAB_KEYS_PER_ORIGIN = 4;
    private final Map<String, TabIcons> normalTabs = new HashMap<>();
    private Object disk, size;
    private Constructor<?> newRequest;
    private Method diskResources, diskBytes;

    CachedDialsIcons(Context app, List<String> wantedUrls) {
        try {
            ClassLoader loader = CachedDialsIcons.class.getClassLoader();
            Class<?> request = loader.loadClass(PKG + "IconRequest");
            Class<?> iconSize = loader.loadClass(PKG + "IconRequest$Size");
            Class<?> resource = loader.loadClass(PKG + "IconRequest$Resource");
            Class<?> caches = loader.loadClass(PKG + "BrowserIconsKt");
            size = iconSize.getField("DEFAULT").get(null);
            newRequest = request.getConstructor(String.class, iconSize, List.class, Integer.class,
                boolean.class, boolean.class);
            Field sharedDisk = caches.getDeclaredField("sharedDiskCache");
            sharedDisk.setAccessible(true);
            disk = sharedDisk.get(null);
            diskResources = disk.getClass().getMethod("getResources", Context.class, request);
            diskBytes = disk.getClass().getMethod("getIconData", Context.class, resource);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            disk = null;
        }
        try {
            snapshotNormalTabs(app, wantedUrls);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Use independently available disk results, or the standard fallback.
        }
    }

    private void snapshotNormalTabs(Context app, List<String> wantedUrls) throws ReflectiveOperationException {
        Set<String> wantedOrigins = new HashSet<>();
        for (String url : wantedUrls) {
            String origin = origin(url);
            if (origin != null) wantedOrigins.add(origin);
        }
        if (wantedOrigins.isEmpty()) return;
        ClassLoader loader = CachedDialsIcons.class.getClassLoader();
        Class<?> contextKt = loader.loadClass("org.mozilla.fenix.ext.ContextKt");
        Object components = contextKt.getMethod("getComponents", Context.class).invoke(null, app);
        Object core = components.getClass().getMethod("getCore").invoke(components);
        Object store = core.getClass().getMethod("getStore").invoke(core);
        Object state = store.getClass().getMethod("getState").invoke(store);
        List<?> tabs = (List<?>) state.getClass().getField("tabs").get(state);
        Class<?> tab = loader.loadClass("mozilla.components.browser.state.state.TabSessionState");
        Class<?> content = loader.loadClass("mozilla.components.browser.state.state.ContentState");
        Field tabContent = tab.getField("content"), privateFlag = content.getField("private");
        Field tabUrl = content.getField("url"), tabIcon = content.getField("icon");
        for (Object session : tabs) {
            if (Thread.currentThread().isInterrupted()) return;
            Object screen = tabContent.get(session);
            if (screen == null || privateFlag.getBoolean(screen)) continue;
            // Do not touch the private tab's URL or icon. Other origins are not retained.
            String url = (String) tabUrl.get(screen), owner = origin(url);
            if (!wantedOrigins.contains(owner)) continue;
            TabIcons byOrigin = normalTabs.get(owner);
            if (byOrigin == null) {
                byOrigin = new TabIcons();
                normalTabs.put(owner, byOrigin);
            }
            if (byOrigin.keys.size() < MAX_TAB_KEYS_PER_ORIGIN) byOrigin.keys.add(url);
            Bitmap icon = (Bitmap) tabIcon.get(screen);
            if (icon != null && !icon.isRecycled()) {
                for (String wanted : wantedUrls)
                    if (noFragment(wanted).equals(noFragment(url))) byOrigin.exact.put(wanted, icon);
                if (byOrigin.first == null) byOrigin.first = icon;
            }
        }
    }

    private static final class TabIcons {
        final Set<String> keys = new LinkedHashSet<>();
        final Map<String, Bitmap> exact = new HashMap<>();
        Bitmap first;
    }

    Bitmap load(Context app, String url) {
        String owner = origin(url);
        if (owner == null) return null;
        TabIcons tabs = normalTabs.get(owner);
        Bitmap exactLive = tabs == null ? null : tabs.exact.get(url);
        if (exactLive != null) return exactLive;
        // The disk metadata keys are exact strings; query/fragment differences miss.
        Set<String> candidates = new LinkedHashSet<>();
        candidates.add(url);
        String unfragmented = noFragment(url);
        candidates.add(unfragmented);
        int queryStart = unfragmented.indexOf('?');
        if (queryStart >= 0) candidates.add(unfragmented.substring(0, queryStart));
        candidates.add(owner + "/");
        if (tabs != null) candidates.addAll(tabs.keys);
        for (String key : candidates) {
            if (Thread.currentThread().isInterrupted()) return null;
            if (!owner.equals(origin(key))) continue;
            Bitmap cached = fromDisk(app, key);
            if (cached != null) return cached;
        }
        return tabs == null ? null : tabs.first;
    }

    static String origin(String url) {
        if (url == null) return null;
        try {
            URI uri = URI.create(url);
            String scheme = uri.getScheme();
            if ((!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) ||
                uri.getHost() == null || uri.getRawUserInfo() != null) return null;
            int port = uri.getPort();
            if (port == 0 || port > 65535) return null;
            if (("https".equalsIgnoreCase(scheme) && port == 443) ||
                ("http".equalsIgnoreCase(scheme) && port == 80)) port = -1;
            return scheme.toLowerCase(Locale.ROOT) + "://" + uri.getHost().toLowerCase(Locale.ROOT) +
                (port < 0 ? "" : ":" + port);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static String noFragment(String url) {
        int position = url.indexOf('#');
        return position < 0 ? url : url.substring(0, position);
    }

    private Bitmap fromDisk(Context app, String url) {
        if (disk == null) return null;
        try {
            Object req = newRequest.newInstance(url, size, Collections.emptyList(), null, false, false);
            List<?> entries = (List<?>) diskResources.invoke(disk, app, req);
            for (int i = 0; entries != null && i < Math.min(entries.size(), MAX_RESOURCES); ++i) {
                if (Thread.currentThread().isInterrupted()) return null;
                byte[] blob = (byte[]) diskBytes.invoke(disk, app, entries.get(i));
                Bitmap result = decode(blob);
                if (result != null) return result;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Unsupported browser cache: retain the standard icon.
        }
        return null;
    }

    private static Bitmap decode(byte[] blob) {
        if (blob == null || blob.length == 0 || blob.length > MAX_BYTES) return null;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(blob, 0, blob.length, opts);
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;
        int longest = Math.max(opts.outWidth, opts.outHeight);
        opts.inSampleSize = 1;
        while (longest / opts.inSampleSize > MAX_SIDE) opts.inSampleSize *= 2;
        opts.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(blob, 0, blob.length, opts);
    }
}

