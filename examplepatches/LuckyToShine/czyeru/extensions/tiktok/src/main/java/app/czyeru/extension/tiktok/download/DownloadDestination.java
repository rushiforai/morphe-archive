/*
 * Copyright (c) 2026 Metra TikTok Patches
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.czyeru.extension.tiktok.download;

import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.util.Locale;
import app.czyeru.extension.tiktok.settings.L10n;

public final class DownloadDestination {
    public enum Kind {
        VIDEO,
        PHOTO,
        STICKER
    }

    public static final String DEFAULT_PATH = "DCIM/TikTok";

    private DownloadDestination() {
    }

    public static String validate(String path, Kind kind) {
        String normalized = normalize(path);
        String[] segments = normalized.split("/");
        for (String segment : segments) {
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) {
                throw new IllegalArgumentException("The destination contains an invalid folder name");
            }
        }

        String root = canonicalRoot(segments[0]);
        if (!isAllowedRoot(root, kind)) {
            throw new IllegalArgumentException(
                    kindLabel(kind) + " destinations must start with " + allowedRoots(kind)
            );
        }

        segments[0] = root;
        return join(segments);
    }

    public static String resolve(String path, Kind kind) {
        try {
            return validate(path, kind);
        } catch (IllegalArgumentException ignored) {
            return DEFAULT_PATH;
        }
    }

    public static String allowedRoots(Kind kind) {
        switch (kind) {
            case VIDEO:
                return "DCIM, Movies, Download, or Documents";
            case PHOTO:
                return "DCIM, Pictures, Download, or Documents";
            case STICKER:
                return "DCIM, Download, or Documents";
            default:
                throw new IllegalArgumentException("Unknown destination kind");
        }
    }

    public static Uri collectionUri(String path, boolean video) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return video
                    ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        }

        String root = firstSegment(path);
        if ("Download".equals(root) || "Documents".equals(root)) {
            return MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        }

        return video
                ? MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                : MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
    }

    private static String normalize(String path) {
        String normalized = path == null ? "" : path.trim().replace('\\', '/');
        String storagePrefix = "/storage/emulated/0/";
        if (normalized.startsWith(storagePrefix)) {
            normalized = normalized.substring(storagePrefix.length());
        }
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        while (normalized.contains("//")) {
            normalized = normalized.replace("//", "/");
        }
        if (normalized.isEmpty()) {
            return DEFAULT_PATH;
        }
        return normalized;
    }

    private static String canonicalRoot(String value) {
        String root = value.toLowerCase(Locale.ROOT);
        switch (root) {
            case "dcim":
                return "DCIM";
            case "movie":
            case "movies":
            case "video":
            case "videos":
                return "Movies";
            case "picture":
            case "pictures":
            case "photo":
            case "photos":
                return "Pictures";
            case "download":
            case "downloads":
                return "Download";
            case "document":
            case "documents":
                return "Documents";
            default:
                return value;
        }
    }

    private static boolean isAllowedRoot(String root, Kind kind) {
        if ("DCIM".equals(root) || "Download".equals(root) || "Documents".equals(root)) {
            return true;
        }
        if (kind == Kind.VIDEO) {
            return "Movies".equals(root);
        }
        if (kind == Kind.PHOTO) {
            return "Pictures".equals(root);
        }
        return false;
    }

    private static String firstSegment(String path) {
        String normalized = normalize(path);
        int slash = normalized.indexOf('/');
        return canonicalRoot(slash < 0 ? normalized : normalized.substring(0, slash));
    }

    private static String kindLabel(Kind kind) {
        switch (kind) {
            case VIDEO:
                return "Video";
            case PHOTO:
                return "Photo";
            case STICKER:
                return "Sticker";
            default:
                return "Media";
        }
    }

    private static String join(String[] segments) {
        StringBuilder result = new StringBuilder();
        for (String segment : segments) {
            if (result.length() > 0) result.append('/');
            result.append(segment);
        }
        return result.toString();
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * Where a file in a Download or Documents folder goes, and where a subtitle or a details
     * file goes in any folder. Android 10 refuses to rename a row of the Files collection
     * ("Movement of ... which isn't part of well-defined collection not allowed"), and a save
     * takes the reader's name at publish. Its Downloads collection allows that and takes any
     * kind of file under Download, so a save there goes in through it (#564).
     */
    static Uri sidecarCollectionUri(String path) {
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q && "Download".equals(firstSegment(path))) {
            return MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        }
        return MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
    }

    /**
     * The folder for a subtitle or a details file saved next to a post. Android 10 keeps a file
     * that isn't a picture, a video or a sound only under Download or Documents and refuses it
     * anywhere else, so next to a video in DCIM/TikTok it goes in Download/TikTok instead (#564).
     */
    static String sidecarPath(String path) {
        if (Build.VERSION.SDK_INT != Build.VERSION_CODES.Q) return path;
        String root = firstSegment(path);
        if ("Download".equals(root) || "Documents".equals(root)) return path;
        String normalized = normalize(path);
        int slash = normalized.indexOf('/');
        return slash < 0 ? "Download" : "Download" + normalized.substring(slash);
    }
}
