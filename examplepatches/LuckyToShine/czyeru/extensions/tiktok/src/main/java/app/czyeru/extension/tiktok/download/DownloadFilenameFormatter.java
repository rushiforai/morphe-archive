/*
 * Copyright (c) 2026 Metra TikTok Patches
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.czyeru.extension.tiktok.download;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.settings.BaseSettings;
import app.czyeru.extension.tiktok.settings.Settings;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.nio.charset.StandardCharsets;

public final class DownloadFilenameFormatter {
    private static final int MAX_BASENAME_LENGTH = 160;
    private static final long PENDING_NAME_TTL_MS = 10 * 60 * 1000L;
    private static final Map<String, ArrayDeque<PendingName>> PENDING_NAMES =
            new LinkedHashMap<String, ArrayDeque<PendingName>>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ArrayDeque<PendingName>> eldest) {
            return size() > 64;
        }
    };

    private DownloadFilenameFormatter() {
    }

    public static void registerDownloadedMediaName(String originalPath, Object aweme) {
        if (originalPath == null || originalPath.trim().isEmpty() || aweme == null) {
            return;
        }

        try {
            File original = new File(originalPath);
            if (!original.isFile()) {
                return;
            }

            String extension = extensionOf(original.getName());
            boolean photo = isPhotoAweme(aweme) || isImageExtension(extension);
            boolean story = isStoryAweme(aweme);
            String template = photo
                    ? Settings.DOWNLOAD_PHOTO_FILENAME_TEMPLATE.get()
                    : Settings.DOWNLOAD_VIDEO_FILENAME_TEMPLATE.get();

            long createdAt = readCreateTime(aweme);
            String aid = firstNonBlank(invokeString(aweme, "getAid"), readStringField(aweme, "aid"));
            if (aid.isEmpty()) {
                aid = story ? "created_" + createdAt : "unknown";
            }
            if (story) {
                template = ensureStoryIdentityTemplate(template);
            }
            Object author = firstNonNull(invoke(aweme, "getAuthor"), readField(aweme, "author"));
            String creator = firstNonBlank(
                    invokeString(author, "getUniqueId"),
                    readStringField(author, "uniqueId"),
                    invokeString(author, "getNickname"),
                    readStringField(author, "nickname"),
                    invokeString(author, "getUid"),
                    readStringField(author, "uid"),
                    "unknown"
            );

            File target = resolveTarget(
                    original,
                    template,
                    extension,
                    sanitizeToken(creator),
                    formatDate(createdAt),
                    sanitizeToken(aid),
                    null
            );
            if (target.equals(original)) {
                return;
            }
            synchronized (PENDING_NAMES) {
                ArrayDeque<PendingName> pendingNames = PENDING_NAMES.get(original.getName());
                if (pendingNames == null) {
                    pendingNames = new ArrayDeque<>();
                    PENDING_NAMES.put(original.getName(), pendingNames);
                }
                pendingNames.addLast(new PendingName(target.getName(), System.currentTimeMillis()));
            }
            debug("prepared type=" + (story ? "story-" : "")
                    + (photo ? "photo" : "video") + " file=" + target.getName());
        } catch (Throwable ex) {
            if (BaseSettings.DEBUG.get()) {
                Logger.printException(() -> "[Morphe Downloads] filename formatting failed", ex);
            }
        }
    }

    public static String resolveDestinationName(String originalName) {
        return resolveDestinationName(originalName, false);
    }

    public static String consumeDestinationName(String originalName) {
        return resolveDestinationName(originalName, true);
    }

    private static String resolveDestinationName(String originalName, boolean consume) {
        if (originalName == null || originalName.trim().isEmpty()) return originalName;
        synchronized (PENDING_NAMES) {
            ArrayDeque<PendingName> pendingNames = PENDING_NAMES.get(originalName);
            if (pendingNames == null) return originalName;
            long now = System.currentTimeMillis();
            while (!pendingNames.isEmpty()
                    && now - pendingNames.peekFirst().createdAt > PENDING_NAME_TTL_MS) {
                pendingNames.removeFirst();
            }
            if (pendingNames.isEmpty()) {
                PENDING_NAMES.remove(originalName);
                return originalName;
            }
            PendingName pending = pendingNames.peekFirst();
            if (consume) {
                pendingNames.removeFirst();
                if (pendingNames.isEmpty()) {
                    PENDING_NAMES.remove(originalName);
                }
            }
            return pending.name;
        }
    }

    public static String formatCommentMediaName(String extension, String mediaId) {
        String template = Settings.DOWNLOAD_COMMENT_MEDIA_FILENAME_TEMPLATE.get();
        String normalizedExtension = sanitizeExtension(extension);
        File placeholder = new File(".", "comment." + normalizedExtension);
        File result = resolveTarget(
                placeholder,
                template,
                normalizedExtension,
                null,
                formatDate(System.currentTimeMillis()),
                null,
                sanitizeToken(mediaId)
        );
        return result.getName();
    }

    private static File resolveTarget(
            File original,
            String template,
            String extension,
            String creator,
            String date,
            String videoId,
            String mediaId
    ) {
        String source = template == null ? "" : template.trim();
        if (source.isEmpty()) {
            return original;
        }

        String originalBase = stripExtension(original.getName());
        boolean hasIndexToken = source.contains("{index}");
        int index = 1;
        while (true) {
            String base = source
                    .replace("{creator}", safeToken(creator))
                    .replace("{date}", safeToken(date))
                    .replace("{video_id}", safeToken(videoId))
                    .replace("{story_id}", safeToken(videoId))
                    .replace("{media_id}", safeToken(mediaId))
                    .replace("{index}", String.valueOf(index))
                    .replace("{original}", sanitizeToken(originalBase));
            base = sanitizeBaseName(base);
            if (base.isEmpty()) {
                return original;
            }

            String suffix = !hasIndexToken && index > 1 ? "_" + index : "";
            String boundedBase = trimToLength(base, Math.max(1, MAX_BASENAME_LENGTH - suffix.length()));
            File target = new File(original.getParentFile(), boundedBase + suffix + "." + sanitizeExtension(extension));
            if (target.equals(original) || !target.exists()) {
                return target;
            }
            index++;
        }
    }

    private static boolean isPhotoAweme(Object aweme) {
        Object imageInfos = invoke(aweme, "getImageInfos");
        if (imageInfos instanceof List && !((List<?>) imageInfos).isEmpty()) {
            return true;
        }
        return invoke(aweme, "getPhotoModeImageInfo") != null || readField(aweme, "photoModeImageInfo") != null;
    }

    private static boolean isStoryAweme(Object aweme) {
        Object value = firstNonNull(invoke(aweme, "getIsTikTokStory"), readField(aweme, "isTikTokStory"));
        return value instanceof Boolean && (Boolean) value;
    }

    private static String ensureStoryIdentityTemplate(String template) {
        String source = template == null ? "" : template.trim();
        if (source.isEmpty() || source.contains("{video_id}") || source.contains("{story_id}")) {
            return template;
        }
        return source + "_story_{story_id}";
    }

    private static boolean isImageExtension(String extension) {
        String value = extension.toLowerCase(Locale.ROOT);
        return value.equals("jpg") || value.equals("jpeg") || value.equals("png")
                || value.equals("webp") || value.equals("gif") || value.equals("heic") || value.equals("heif");
    }

    private static long readCreateTime(Object aweme) {
        Object value = firstNonNull(invoke(aweme, "getCreateTime"), readField(aweme, "createTime"));
        if (!(value instanceof Number)) {
            return System.currentTimeMillis();
        }
        long timestamp = ((Number) value).longValue();
        return timestamp > 0 && timestamp < 100_000_000_000L ? timestamp * 1000L : timestamp;
    }

    private static String formatDate(long timestamp) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(timestamp));
    }

    private static Object invoke(Object target, String methodName) {
        if (target == null) return null;
        try {
            Method method = target.getClass().getMethod(methodName);
            method.setAccessible(true);
            return method.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String invokeString(Object target, String methodName) {
        Object value = invoke(target, methodName);
        return value instanceof String ? (String) value : null;
    }

    private static Object readField(Object target, String fieldName) {
        if (target == null) return null;
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (Throwable ignored) {
                type = type.getSuperclass();
            }
        }
        return null;
    }

    private static String readStringField(Object target, String fieldName) {
        Object value = readField(target, fieldName);
        return value instanceof String ? (String) value : null;
    }

    private static Object firstNonNull(Object... values) {
        for (Object value : values) {
            if (value != null) return value;
        }
        return null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) return value.trim();
        }
        return "";
    }

    private static String safeToken(String value) {
        return value == null || value.trim().isEmpty() ? "unknown" : value;
    }

    private static String sanitizeToken(String value) {
        return sanitizeBaseName(value == null ? "" : value);
    }

    private static String sanitizeBaseName(String value) {
        String cleaned = value.replace('/', '_').replace('\\', '_');
        cleaned = cleaned.replaceAll("[\\p{Cntrl}]", "_").replaceAll("\\s+", " ").trim();
        while (cleaned.startsWith(".")) cleaned = cleaned.substring(1);
        while (cleaned.endsWith(".") || cleaned.endsWith(" ")) cleaned = cleaned.substring(0, cleaned.length() - 1);
        return cleaned;
    }

    private static String sanitizeExtension(String extension) {
        String cleaned = extension == null ? "bin" : extension.replaceAll("[^A-Za-z0-9]", "").toLowerCase(Locale.ROOT);
        return cleaned.isEmpty() ? "bin" : cleaned;
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 && dot < name.length() - 1 ? name.substring(dot + 1) : "mp4";
    }

    private static String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    private static String trimToLength(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength).trim();
    }

    private static void debug(String message) {
        if (BaseSettings.DEBUG.get()) {
            Logger.printInfo(() -> "[Morphe Downloads] " + message);
        }
    }

    private static final class PendingName {
        final String name;
        final long createdAt;

        PendingName(String name, long createdAt) {
            this.name = name;
            this.createdAt = createdAt;
        }
    }

    // Merged from Hushfeed at b05529fe9.
    static String destinationPath(Object aweme, boolean photo) {
        String root = photo ? DownloadsPatch.getPhotoDownloadPath() : DownloadsPatch.getVideoDownloadPath();
        String template = photo ? Settings.DOWNLOAD_PHOTO_FILENAME_TEMPLATE.get() : Settings.DOWNLOAD_VIDEO_FILENAME_TEMPLATE.get();
        if (!hasCreatorFolder(template)) return root;
        Object author = firstNonNull(invoke(aweme, "getAuthor"), readField(aweme, "author"));
        String creator = firstNonBlank(invokeString(author, "getUniqueId"), readStringField(author, "uniqueId"),
                invokeString(author, "getNickname"), readStringField(author, "nickname"),
                invokeString(author, "getUid"), readStringField(author, "uid"), "unknown");
        return root + "/" + creatorFolder(creator);
    }

    static String creatorFolder(String creator) {
        String folder = trimToLength(sanitizeToken(creator), MAX_BASENAME_LENGTH);
        return folder.isEmpty() ? "unknown" : folder;
    }

    static String formatOriginalPhotoName(Object aweme, int index, String extension) {
        return formatSourceName(aweme, index, extension, true);
    }

    /**
     * One photo post's details file: the post's own name without a photo number, so it sorts just
     * ahead of {@code <post>_1.jpg} and stays the same however many of the photos a save took.
     */
    static String formatPhotoDetailsName(Object aweme, String extension) {
        return formatSourceName(aweme, 1, extension, false);
    }

    static String formatSelectedVideoName(Object aweme) {
        return formatSourceName(aweme, 1, "mp4", false);
    }

    /** The sound takes the video's own name, so the pair sorts together. */
    static String formatSelectedAudioName(Object aweme) {
        return formatSelectedAudioName(aweme, "m4a");
    }

    /**
     * The same name for a sound whose container is only known once its bytes arrive. The muxed
     * track beside a video is always m4a; a sound fetched from its own address is not.
     */
    static String formatSelectedAudioName(Object aweme, String extension) {
        return formatSourceName(aweme, 1, extension, false);
    }

    /**
     * The original sound is named after itself. The video template's tokens are all about the
     * post, and the same sound saved from two posts should be the same file, not two.
     *
     * <p>The extension comes from the fetched bytes rather than from here, because TikTok serves
     * a sound entry in more than one container.
     */
    static String formatSoundName(String title, String extension) {
        String base = trimToLength(sanitizeBaseName(sanitizeToken(title)), MAX_BASENAME_LENGTH);
        if (base.isEmpty()) base = "sound";
        return base + "." + sanitizeExtension(extension);
    }

    /**
     * A profile picture is named after the account rather than by the video template, whose
     * tokens have nothing to fill them here.
     */
    static String formatProfilePictureName(String handle) {
        String base = trimToLength(sanitizeBaseName(sanitizeToken(handle)), MAX_BASENAME_LENGTH);
        if (base.isEmpty()) base = "profile";
        return base + "_profile.jpg";
    }

    /**
     * A cover takes its video's own name, so it sorts beside the video and its frames:
     * {@code <video name>_cover.<extension>}. The extension is the one the fetched bytes end up as.
     */
    static String formatCoverName(Object aweme, String extension) {
        String video = stripExtension(formatSourceName(aweme, 1, "jpg", false));
        return boundTemplatedName(sanitizeBaseName(video + "_cover"), MAX_BASENAME_LENGTH, "cover")
                + "." + sanitizeExtension(extension);
    }

    // Merged from Hushfeed at b05529fe9.
    static boolean hasCreatorFolder(String template) {
        return template != null && template.trim().replace('\\', '/').startsWith("{creator}/");
    }

    private static String formatSourceName(Object aweme, int index, String extension, boolean photo) {
        Object author = invoke(aweme, "getAuthor");
        String creator = firstNonBlank(invokeString(author, "getUniqueId"), invokeString(author, "getNickname"), "unknown");
        String id = firstNonBlank(invokeString(aweme, "getAid"), "unknown");
        return formatSourceName(
                photo ? Settings.DOWNLOAD_PHOTO_FILENAME_TEMPLATE.get() : Settings.DOWNLOAD_VIDEO_FILENAME_TEMPLATE.get(),
                creator, id, readCreateTime(aweme), index, extension, photo);
    }

    static String formatSourceName(String rawTemplate, String creator, String id, long createdAt, int index,
                                   String extension, boolean photo) {
        String template = filenameTemplate(rawTemplate);
        if (template == null || template.trim().isEmpty()) template = "{creator}_{date}_{video_id}" + (photo ? "_{index}" : "");
        String base = template.replace("{creator}", sanitizeToken(creator))
                .replace("{date}", formatDate(createdAt))
                .replace("{video_id}", sanitizeToken(id)).replace("{index}", String.valueOf(index));
        if (photo && !template.contains("{index}")) base += "_" + index;
        // Every photo of a slideshow comes through here with its own number, so that number has
        // to survive the length cap or they all end up named the same.
        boolean carriesOrdinal = photo || template.contains("{index}");
        String sanitized = sanitizeBaseName(base);
        base = carriesOrdinal
                ? boundTemplatedName(sanitized, MAX_BASENAME_LENGTH, String.valueOf(index))
                : trimToLength(sanitized, MAX_BASENAME_LENGTH);
        if (base.isEmpty()) base = photo ? "original_photo_" + index : "video";
        return base + "." + sanitizeExtension(extension);
    }

    /**
     * Keeps a filled-in template inside the length limits without losing its counter. A creator
     * name long enough to reach the cut would otherwise take {@code index} with it, leaving every
     * photo of a slideshow with one name and the collision search with nothing to advance, so a
     * name that had to be shortened carries the counter on its end instead.
     */
    private static String boundTemplatedName(String base, int limit, String counter) {
        int room = Math.max(1, limit);
        String bounded = trimToLength(base, room);
        if (bounded.equals(base)) {
            return bounded;
        }

        int reserved = counter.length() + 1;
        String stem = trimToLength(base, Math.max(1, room - reserved), Math.max(1, MAX_BASENAME_BYTES - reserved));
        return sanitizeBaseName(stem + "_" + counter);
    }

    // Merged from Hushfeed at b05529fe9.
    /** What is left of a 255 byte filename once an extension and a collision suffix fit too. */
    private static final int MAX_BASENAME_BYTES = 200;

    private static String filenameTemplate(String template) {
        return hasCreatorFolder(template) ? template.trim().substring("{creator}/".length()) : template;
    }

    // Merged from Hushfeed at b05529fe9.
    private static String trimToLength(String value, int maxLength, int maxBytes) {
        String trimmed = value;
        if (trimmed.codePointCount(0, trimmed.length()) > maxLength) {
            trimmed = trimmed.substring(0, trimmed.offsetByCodePoints(0, maxLength));
        }
        while (!trimmed.isEmpty() && trimmed.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
            trimmed = trimmed.substring(0, trimmed.offsetByCodePoints(trimmed.length(), -1));
        }
        return trimmed.trim();
    }
}
