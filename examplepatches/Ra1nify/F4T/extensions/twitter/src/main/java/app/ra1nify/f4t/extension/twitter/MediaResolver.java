package app.ra1nify.f4t.extension.twitter;

import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.widget.ImageView;

import java.io.File;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Single source of truth for classifying and routing Image, GIF, and Video media across
 * GraphQL feeds, host captures, DM attachments, and MediaViewerActivity.
 */
final class MediaResolver {

    enum Kind {
        IMAGE,
        GIF,
        VIDEO
    }

    enum ViewerRoute {
        IMAGE,
        GIF_IMAGE,
        GIF_VIDEO,
        VIDEO
    }

    private static final ExecutorService GIF_POOL = Executors.newFixedThreadPool(2);

    private MediaResolver() { }

    /** Parses an explicit upstream kind token; returns null if unrecognized/empty. */
    static Kind fromExplicit(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        if ("gif".equals(lower) || "animated_gif".equals(lower) || "gifasvideo".equals(lower)) {
            return Kind.GIF;
        }
        if ("video".equals(lower)) return Kind.VIDEO;
        if ("image".equals(lower) || "photo".equals(lower)) return Kind.IMAGE;
        return null;
    }

    /** Wire string ("image" / "gif" / "video") used by TweetModel and Intent extras. */
    static String toWireKind(Kind kind) {
        if (kind == Kind.GIF) return "gif";
        if (kind == Kind.VIDEO) return "video";
        return "image";
    }

    /**
     * Classifies a single URL/path with strict priority:
     * thumbnails -> IMAGE, Twitter /tweet_video/ & .gif -> GIF, playable video -> VIDEO.
     */
    static Kind classifyUrl(String url) {
        if (url == null || url.isEmpty()) return Kind.IMAGE;
        String lower = url.toLowerCase(Locale.ROOT);
        int query = lower.indexOf('?');
        String path = query >= 0 ? lower.substring(0, query) : lower;
        if (path.contains("_thumb") || path.contains("/thumb/")) return Kind.IMAGE;
        if (path.contains("/tweet_video/") || path.contains("/dm_gif/")
                || path.contains("/gif/") || path.endsWith(".gif")
                || path.contains("tweet_gif") || lower.contains("format=gif")) {
            return Kind.GIF;
        }
        if (isPlayableVideoUrl(url)) return Kind.VIDEO;
        return Kind.IMAGE;
    }

    /** Resolves final Kind; strong GIF URL/path markers cannot be downgraded by a stale "video" label. */
    static Kind resolve(String explicitKind, String playbackUrl, String previewUrl) {
        if (playbackUrl != null && !playbackUrl.isEmpty()
                && classifyUrl(playbackUrl) == Kind.GIF) {
            return Kind.GIF;
        }
        if (previewUrl != null && !previewUrl.isEmpty()) {
            String lower = previewUrl.toLowerCase(Locale.ROOT);
            if (lower.contains("tweet_video_thumb") || lower.contains("dm_gif_thumb")
                    || classifyUrl(previewUrl) == Kind.GIF) {
                return Kind.GIF;
            }
        }
        Kind explicit = fromExplicit(explicitKind);
        if (explicit != null) return explicit;
        if (playbackUrl != null && !playbackUrl.isEmpty()) {
            Kind fromPlay = classifyUrl(playbackUrl);
            if (fromPlay != Kind.IMAGE) return fromPlay;
        }
        if (previewUrl != null && !previewUrl.isEmpty()) {
            return classifyUrl(previewUrl);
        }
        return Kind.IMAGE;
    }

    /** True only for URLs VideoView may play; excludes image thumbnails & native .gif files. */
    static boolean isPlayableVideoUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        int query = lower.indexOf('?');
        String path = query >= 0 ? lower.substring(0, query) : lower;
        if (path.contains("_thumb") || path.contains("/thumb/")) return false;
        if (path.endsWith(".gif") || lower.contains("format=gif")) return false;
        if (lower.contains("//video.twimg.com/")) return true;
        return path.endsWith(".mp4") || path.endsWith(".m3u8")
                || path.endsWith(".webm") || path.endsWith(".mov");
    }

    /** True for looping MP4-backed GIFs (Twitter /tweet_video/*.mp4) or native .gif URLs. */
    static boolean isGifPlaybackUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        int query = lower.indexOf('?');
        String path = query >= 0 ? lower.substring(0, query) : lower;
        if (path.contains("_thumb") || path.contains("/thumb/")) return false;
        return path.contains("/tweet_video/") || path.contains("/dm_gif/")
                || path.contains("tweet_gif")
                || path.endsWith(".gif") || lower.contains("format=gif");
    }

    /** Derives Twitter's canonical /tweet_video/<id>.mp4 playback URL from a tweet_video_thumb preview. */
    static String deriveGifPlaybackUrl(String previewUrl) {
        if (previewUrl == null || previewUrl.isEmpty()) return "";
        int marker = previewUrl.indexOf("/tweet_video_thumb/");
        if (marker < 0) return "";
        String tail = previewUrl.substring(marker + "/tweet_video_thumb/".length());
        int q = tail.indexOf('?');
        if (q >= 0) tail = tail.substring(0, q);
        int dot = tail.lastIndexOf('.');
        String id = dot > 0 ? tail.substring(0, dot) : tail;
        if (id.isEmpty() || id.contains("/")) return "";
        return "https://video.twimg.com/tweet_video/" + id + ".mp4";
    }

    private static boolean isLocalFileUrl(String url) {
        return url != null && (url.startsWith("file://") || url.startsWith("/"));
    }

    private static boolean isThumbnailUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        int query = lower.indexOf('?');
        String path = query >= 0 ? lower.substring(0, query) : lower;
        return path.contains("_thumb") || path.contains("/thumb/");
    }

    private static boolean isPotentialVideoEndpoint(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.contains("/dm_gif/") || lower.contains("/dm_video/")
                || lower.contains("ton.x.com/") || lower.contains("ton.twitter.com/");
    }

    /** Determines exact viewer rendering route using explicit kind, URL format, and local magic bytes. */
    static ViewerRoute routeForViewer(String url, String explicitKind) {
        if (url == null || url.isEmpty()) return ViewerRoute.IMAGE;
        Kind kind = resolve(explicitKind, url, null);
        if (isLocalFileUrl(url)) {
            String path = url.startsWith("file://") ? Uri.parse(url).getPath() : url;
            if (path != null && !path.isEmpty()) {
                String magic = sniffMagicKind(new File(path));
                if ("mp4".equals(magic) || "hls".equals(magic)) {
                    return kind == Kind.GIF ? ViewerRoute.GIF_VIDEO : ViewerRoute.VIDEO;
                }
                if ("gif".equals(magic) || "webp".equals(magic)) {
                    return ViewerRoute.GIF_IMAGE;
                }
            }
        }
        boolean playableVideo = isPlayableVideoUrl(url);
        boolean animatedImage = isAnimatedImageUrl(url);
        boolean thumbnail = isThumbnailUrl(url);
        boolean videoEndpoint = isPotentialVideoEndpoint(url);
        if (kind == Kind.GIF) {
            if (animatedImage) return ViewerRoute.GIF_IMAGE;
            if (!thumbnail && (playableVideo || isLocalFileUrl(url) || videoEndpoint)) {
                return ViewerRoute.GIF_VIDEO;
            }
            return ViewerRoute.GIF_IMAGE;
        }
        if (kind == Kind.VIDEO) {
            if (!thumbnail && (playableVideo || isLocalFileUrl(url) || videoEndpoint)) {
                return ViewerRoute.VIDEO;
            }
            return ViewerRoute.IMAGE;
        }
        if (playableVideo) {
            return isGifPlaybackUrl(url) ? ViewerRoute.GIF_VIDEO : ViewerRoute.VIDEO;
        }
        if (!thumbnail) {
            String lower = url.toLowerCase(Locale.ROOT);
            if (lower.contains("/dm_video/")) {
                return ViewerRoute.VIDEO;
            }
            if (lower.contains("/dm_gif/")) {
                return animatedImage ? ViewerRoute.GIF_IMAGE : ViewerRoute.GIF_VIDEO;
            }
        }
        return ViewerRoute.IMAGE;
    }

    /** True when the URL points directly to an animated image (GIF/WebP), not a static JPG thumbnail. */
    static boolean isAnimatedImageUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        int query = lower.indexOf('?');
        String path = query >= 0 ? lower.substring(0, query) : lower;
        if (path.contains("_thumb") || path.contains("/thumb/")) return false;
        return path.endsWith(".gif") || lower.contains("format=gif")
                || path.endsWith(".webp") || lower.contains("format=webp");
    }

    /** Sniffs leading bytes of a media file ("gif", "webp", "mp4", "hls", "error", or ""). */
    static String sniffMagicKind(File file) {
        if (file == null || !file.isFile() || file.length() < 4L) return "error";
        byte[] head = new byte[16];
        int n = 0;
        java.io.FileInputStream fis = null;
        try {
            fis = new java.io.FileInputStream(file);
            n = fis.read(head);
        } catch (Throwable ignored) {
            return "error";
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (Throwable ignored) {
                }
            }
        }
        if (n < 4) return "error";
        if (head[0] == 'G' && head[1] == 'I' && head[2] == 'F' && head[3] == '8') {
            return "gif";
        }
        if (n >= 12 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
            return "webp";
        }
        if (n >= 8 && head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p') {
            return "mp4";
        }
        String textHead = new String(head, 0, Math.min(n, 16)).trim().toLowerCase(Locale.ROOT);
        if (textHead.startsWith("#extm3u")) {
            return "hls";
        }
        if (textHead.startsWith("<html") || textHead.startsWith("<!doc")
                || textHead.startsWith("<?xml") || textHead.startsWith("{")) {
            return "error";
        }
        return "";
    }

    /**
     * Loads a true .gif image as an AnimatedImageDrawable, falling back cleanly
     * to ImageLoader.loadFull on decode failures without blocking the UI thread.
     */
    static void loadAnimatedGif(final String url, final ImageView target) {
        if (target == null || url == null || url.isEmpty()) return;
        final String tag = "gif@" + url;
        target.setTag(tag);
        final WeakReference<ImageView> targetRef = new WeakReference<ImageView>(target);
        GIF_POOL.execute(new Runnable() {
            @Override
            public void run() {
                Drawable decoded = null;
                try {
                    ImageDecoder.Source source = null;
                    if (url.startsWith("file://")) {
                        String p = Uri.parse(url).getPath();
                        if (p != null) {
                            File f = new File(p);
                            if (f.isFile()) source = ImageDecoder.createSource(f);
                        }
                    } else if (app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()) {
                        byte[] gifBytes = app.ra1nify.f4t.extension.twitter.backend.HarpyBackend
                                .get().media().fetchBytesSync(url);
                        if (gifBytes != null && gifBytes.length > 0
                                && gifBytes.length <= 16 * 1024 * 1024) {
                            source = ImageDecoder.createSource(ByteBuffer.wrap(gifBytes));
                        }
                    }
                    if (source != null) {
                        decoded = ImageDecoder.decodeDrawable(source);
                    }
                } catch (Throwable t) {
                    android.util.Log.w("F4THarpy", "loadAnimatedGif failed url=" + url, t);
                }
                final Drawable finalDrawable = decoded;
                ImageView view = targetRef.get();
                if (view == null) return;
                view.post(new Runnable() {
                    @Override
                    public void run() {
                        ImageView v = targetRef.get();
                        if (v == null || !tag.equals(v.getTag())) return;
                        if (finalDrawable != null) {
                            v.setImageDrawable(finalDrawable);
                            if (finalDrawable instanceof AnimatedImageDrawable) {
                                ((AnimatedImageDrawable) finalDrawable).start();
                            }
                        } else {
                            // Never call setImageURI synchronously on UI thread; decode safely on background pool.
                            ImageLoader.loadFull(url, v);
                        }
                    }
                });
            }
        });
    }
}
