package app.dabrogost.extension.twitch.emotes;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.Log;
import android.util.LruCache;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Two-tier (in-memory LRU + persistent disk LRU) image loader and cache for third-party emotes,
 * provider badges, and composited zero-width overlay emotes.
 */
public final class EmoteImageCache {
    private static final int MEMORY_CACHE_BYTES = 16 * 1024 * 1024;
    private static final long DISK_CACHE_MAX_BYTES = 64L * 1024 * 1024;
    private static final String DISK_DIR_NAME = "morphe_emotes";

    private static final LruCache<String, CachedImage> MEMORY_CACHE =
            new LruCache<String, CachedImage>(MEMORY_CACHE_BYTES) {
                @Override
                protected int sizeOf(String key, CachedImage value) {
                    return value != null && value.bytes != null ? Math.max(1, value.bytes.length) : 1;
                }
            };

    private EmoteImageCache() {
    }

    public static final class CachedImage {
        public final byte[] bytes;
        public final String contentType;

        public CachedImage(byte[] bytes, String contentType) {
            this.bytes = bytes;
            this.contentType = contentType;
        }
    }

    public static final class ParsedEmoteUrl {
        public final String emoteId;
        public final boolean wantAnimated;
        public final String theme;
        public final int scale;

        ParsedEmoteUrl(String emoteId, boolean wantAnimated, String theme, int scale) {
            this.emoteId = emoteId;
            this.wantAnimated = wantAnimated;
            this.theme = theme;
            this.scale = scale;
        }
    }

    /**
     * Parses a Twitch emote CDN URL ({@code https://static-cdn.jtvnw.net/emoticons/v2/<id>/<format>/<theme>/<scale>})
     * if {@code <id>} belongs to our synthetic third-party emote, zero-width composite, or provider icon namespace.
     */
    public static ParsedEmoteUrl parseSyntheticEmoteUrl(String urlString) {
        if (urlString == null || !urlString.contains("/emoticons/v2/")) {
            return null;
        }
        try {
            URI uri = URI.create(urlString);
            String host = uri.getHost();
            if (host == null || !"static-cdn.jtvnw.net".equalsIgnoreCase(host.trim())) {
                return null;
            }
            String path = uri.getPath();
            if (path == null || !path.startsWith("/emoticons/v2/")) {
                return null;
            }
            String rest = path.substring("/emoticons/v2/".length());
            String[] parts = rest.split("/");
            if (parts.length < 4) {
                return null;
            }
            String emoteId = parts[0];
            if (!ThirdPartyEmote.isSyntheticId(emoteId)) {
                return null;
            }
            boolean wantAnimated = !"static".equalsIgnoreCase(parts[1]);
            String theme = parts[2].isEmpty() ? "dark" : parts[2];
            int scale = 2;
            if (parts[3].startsWith("1")) scale = 1;
            else if (parts[3].startsWith("3") || parts[3].startsWith("4")) scale = 3;
            return new ParsedEmoteUrl(emoteId, wantAnimated, theme, scale);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    /**
     * Resolves a synthetic Twitch emote URL from memory cache, disk cache, or remote CDN
     * (compositing zero-width layers when needed).
     */
    public static CachedImage resolveSyntheticEmote(ParsedEmoteUrl parsed) {
        if (parsed == null) {
            return null;
        }
        if (parsed.emoteId.startsWith(ThirdPartyEmote.ICON_PREFIX)) {
            return getOrCreateProviderIcon(parsed.emoteId);
        }
        boolean effectiveAnimated = parsed.wantAnimated && ThirdPartyEmoteConfig.isEffectiveAnimatedEnabled();
        String cacheKey = parsed.emoteId + "|" + (effectiveAnimated ? "anim" : "static")
                + "|" + parsed.theme + "|" + parsed.scale;

        CachedImage mem = MEMORY_CACHE.get(cacheKey);
        if (mem != null) {
            return mem;
        }
        CachedImage disk = readFromDisk(cacheKey);
        if (disk != null) {
            MEMORY_CACHE.put(cacheKey, disk);
            return disk;
        }

        CachedImage loaded;
        if (parsed.emoteId.startsWith(ThirdPartyEmote.ZERO_WIDTH_PREFIX)) {
            loaded = loadZeroWidthComposite(parsed, effectiveAnimated);
        } else {
            loaded = loadSingleThirdPartyEmote(parsed.emoteId, parsed.scale, effectiveAnimated);
        }
        if (loaded != null && loaded.bytes != null && loaded.bytes.length > 0) {
            MEMORY_CACHE.put(cacheKey, loaded);
            writeToDisk(cacheKey, loaded);
        }
        return loaded;
    }

    private static CachedImage loadSingleThirdPartyEmote(
            String syntheticId,
            int scale,
            boolean wantAnimated
    ) {
        ThirdPartyEmote emote = ThirdPartyEmoteStore.getBySyntheticId(syntheticId);
        if (emote == null) {
            return null;
        }
        String url = emote.urlFor(scale, wantAnimated);
        if (url == null || url.isEmpty()) {
            return null;
        }
        byte[] raw = ThirdPartyEmoteStore.httpGetBytes(url);
        if (raw == null || raw.length == 0) {
            // Fallback to static URL if animated GIF rendition 404s on CDN
            if (wantAnimated) {
                String fallback = emote.urlFor(scale, false);
                if (fallback != null && !fallback.equals(url)) {
                    raw = ThirdPartyEmoteStore.httpGetBytes(fallback);
                }
            }
        }
        if (raw == null || raw.length == 0) {
            return null;
        }

        if (!wantAnimated && (GifCompositor.isGif(raw) || GifCompositor.isAnimatedWebP(raw))) {
            CachedImage staticPng = GifCompositor.toStaticPng(raw);
            if (staticPng != null) {
                return staticPng;
            }
        }
        if (GifCompositor.isGif(raw)) {
            return new CachedImage(raw, "image/gif");
        }
        if (GifCompositor.isPng(raw)) {
            return new CachedImage(raw, "image/png");
        }
        if (GifCompositor.isAnimatedWebP(raw)) {
            // Fresco in Twitch ships GifImageDecoder without animated WebP decoder; decode safely.
            CachedImage fallback = GifCompositor.decodeAnimatedWebpFallback(raw);
            if (fallback != null) {
                return fallback;
            }
            return new CachedImage(raw, "image/webp");
        }
        if (GifCompositor.isWebP(raw)) {
            return new CachedImage(raw, "image/webp");
        }
        return new CachedImage(raw, "image/png");
    }

    private static CachedImage loadZeroWidthComposite(ParsedEmoteUrl parsed, boolean allowAnimated) {
        String spec = parsed.emoteId.substring(ThirdPartyEmote.ZERO_WIDTH_PREFIX.length());
        String[] parts = spec.split("~");
        if (parts.length < 2) {
            return null;
        }
        byte[] baseBytes = fetchLayerBytes(parts[0], parsed.scale, parsed.theme, allowAnimated);
        if (baseBytes == null || baseBytes.length == 0) {
            return null;
        }
        List<byte[]> overlayList = new ArrayList<>(parts.length - 1);
        for (int i = 1; i < parts.length; i++) {
            byte[] ov = fetchLayerBytes(parts[i], parsed.scale, parsed.theme, allowAnimated);
            if (ov != null && ov.length > 0) {
                overlayList.add(ov);
            }
        }
        if (overlayList.isEmpty()) {
            return new CachedImage(baseBytes, detectContentType(baseBytes));
        }
        CachedImage composed = GifCompositor.compositeZeroWidth(baseBytes, overlayList, allowAnimated);
        if (composed != null) {
            return composed;
        }
        return new CachedImage(baseBytes, detectContentType(baseBytes));
    }

    private static byte[] fetchLayerBytes(String layerId, int scale, String theme, boolean allowAnimated) {
        if (layerId == null || layerId.isEmpty()) {
            return null;
        }
        if (layerId.startsWith("tw_")) {
            String nativeId = layerId.substring(3);
            String fmt = allowAnimated ? "default" : "static";
            String nativeUrl = "https://static-cdn.jtvnw.net/emoticons/v2/"
                    + nativeId + "/" + fmt + "/" + theme + "/" + scale + ".0";
            return ThirdPartyEmoteStore.httpGetBytes(nativeUrl);
        }
        CachedImage img = loadSingleThirdPartyEmote(layerId, scale, allowAnimated);
        return img != null ? img.bytes : null;
    }

    private static String detectContentType(byte[] raw) {
        if (GifCompositor.isGif(raw)) return "image/gif";
        if (GifCompositor.isPng(raw)) return "image/png";
        if (GifCompositor.isWebP(raw)) return "image/webp";
        return "image/png";
    }

    private static CachedImage getOrCreateProviderIcon(String iconId) {
        CachedImage cached = MEMORY_CACHE.get(iconId);
        if (cached != null) {
            return cached;
        }
        String label;
        int bgColor;
        if (iconId.endsWith("_7tv")) {
            label = "7TV";
            bgColor = Color.rgb(41, 182, 246);
        } else if (iconId.endsWith("_bttv")) {
            label = "BTTV";
            bgColor = Color.rgb(213, 0, 20);
        } else {
            label = "FFZ";
            bgColor = Color.rgb(92, 107, 192);
        }
        int size = 72;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(bmp);
            Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bg.setColor(bgColor);
            canvas.drawCircle(size / 2f, size / 2f, size / 2f - 2f, bg);

            Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
            text.setColor(Color.WHITE);
            text.setTypeface(Typeface.DEFAULT_BOLD);
            text.setTextAlign(Paint.Align.CENTER);
            text.setTextSize(label.length() >= 4 ? 20f : 24f);
            Paint.FontMetrics fm = text.getFontMetrics();
            float y = size / 2f - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(label, size / 2f, y, text);

            ByteArrayOutputStream out = new ByteArrayOutputStream(2048);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
            CachedImage img = new CachedImage(out.toByteArray(), "image/png");
            MEMORY_CACHE.put(iconId, img);
            return img;
        } finally {
            bmp.recycle();
        }
    }

    // -------------------------------------------------------------------------
    // Disk Cache Helpers
    // -------------------------------------------------------------------------

    private static File getDiskDir() {
        Context ctx = ThirdPartyEmoteConfig.getAppContext();
        if (ctx == null) {
            return null;
        }
        File dir = new File(ctx.getCacheDir(), DISK_DIR_NAME);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir.isDirectory() ? dir : null;
    }

    private static String hashKey(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(key.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(32);
            for (int i = 0; i < 16; i++) {
                sb.append(String.format(Locale.ROOT, "%02x", dig[i] & 0xFF));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(key.hashCode());
        }
    }

    private static CachedImage readFromDisk(String cacheKey) {
        File dir = getDiskDir();
        if (dir == null) {
            return null;
        }
        String base = hashKey(cacheKey);
        for (String[] pair : new String[][]{
                {".gif", "image/gif"}, {".png", "image/png"}, {".webp", "image/webp"}}) {
            File f = new File(dir, base + pair[0]);
            if (f.isFile() && f.length() > 0) {
                try (FileInputStream in = new FileInputStream(f);
                     ByteArrayOutputStream out = new ByteArrayOutputStream((int) f.length())) {
                    byte[] buf = new byte[8192];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        out.write(buf, 0, read);
                    }
                    // Touch mtime for LRU
                    //noinspection ResultOfMethodCallIgnored
                    f.setLastModified(System.currentTimeMillis());
                    return new CachedImage(out.toByteArray(), pair[1]);
                } catch (IOException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static void writeToDisk(String cacheKey, CachedImage img) {
        File dir = getDiskDir();
        if (dir == null || img == null || img.bytes == null) {
            return;
        }
        String ext = ".png";
        if ("image/gif".equals(img.contentType)) ext = ".gif";
        else if ("image/webp".equals(img.contentType)) ext = ".webp";

        File out = new File(dir, hashKey(cacheKey) + ext);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(img.bytes);
        } catch (IOException e) {
            Log.w(ThirdPartyEmoteConfig.TAG, "Failed writing emote cache file", e);
        }
        trimDiskCacheIfNeeded(dir);
    }

    private static void trimDiskCacheIfNeeded(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }
        long total = 0;
        for (File f : files) {
            total += f.length();
        }
        if (total <= DISK_CACHE_MAX_BYTES) {
            return;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        long target = (DISK_CACHE_MAX_BYTES * 3L) / 4L;
        for (File f : files) {
            if (total <= target) break;
            long len = f.length();
            if (f.delete()) {
                total -= len;
            }
        }
    }

    public static void clearCache() {
        MEMORY_CACHE.evictAll();
        File dir = getDiskDir();
        if (dir != null) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
        }
    }

    public static String getStatsSummary() {
        long memKb = MEMORY_CACHE.size() / 1024L;
        long diskBytes = 0;
        int diskFiles = 0;
        File dir = getDiskDir();
        if (dir != null) {
            File[] files = dir.listFiles();
            if (files != null) {
                diskFiles = files.length;
                for (File f : files) {
                    diskBytes += f.length();
                }
            }
        }
        double diskMb = diskBytes / (1024.0 * 1024.0);
        return String.format(
                Locale.ROOT,
                "Loaded: %d emotes (%d channels) • Memory: %d KB • Disk: %.1f MB (%d files)",
                ThirdPartyEmoteStore.getLoadedEmoteCount(),
                ThirdPartyEmoteStore.getLoadedChannelCount(),
                memKb,
                diskMb,
                diskFiles
        );
    }
}
