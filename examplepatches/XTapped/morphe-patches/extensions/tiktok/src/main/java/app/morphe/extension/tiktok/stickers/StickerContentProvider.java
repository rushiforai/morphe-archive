package app.morphe.extension.tiktok.stickers;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import android.util.Log;

import java.io.File;

/**
 * Serves the active sticker generation to regular WhatsApp. Every read checks the caller UID,
 * writes and non-read modes are rejected, and only files listed by an immutable generation
 * manifest can be opened. {@link #onCreate()} deliberately touches no TikTok service or account.
 */
public class StickerContentProvider extends ContentProvider {
    private static final String TAG = "MorpheStickers";

    public static final String METADATA = "metadata";
    public static final String STICKERS = "stickers";
    public static final String STICKERS_ASSET = "stickers_asset";

    private static final String COL_PACK_ID = "sticker_pack_identifier";
    private static final String COL_PACK_NAME = "sticker_pack_name";
    private static final String COL_PUBLISHER = "sticker_pack_publisher";
    private static final String COL_ICON = "sticker_pack_icon";
    private static final String COL_EMAIL = "sticker_pack_publisher_email";
    private static final String COL_WEBSITE = "sticker_pack_publisher_website";
    private static final String COL_PRIVACY = "sticker_pack_privacy_policy_website";
    private static final String COL_LICENSE = "sticker_pack_license_agreement_website";
    private static final String COL_VERSION = "image_data_version";
    private static final String COL_ANDROID_LINK = "android_play_store_link";
    private static final String COL_IOS_LINK = "ios_app_download_link";
    private static final String COL_ANIMATED = "animated_sticker_pack";
    private static final String COL_AVOID_CACHE = "whatsapp_will_not_cache_stickers";
    private static final String COL_STICKER_FILE = "sticker_file_name";
    private static final String COL_STICKER_EMOJI = "sticker_emoji";
    private static final String COL_STICKER_A11Y = "sticker_accessibility_text";
    private static final String COL_STICKER_SOUND = "sticker_sound_file_name";

    private static final String[] METADATA_COLUMNS = {
            COL_PACK_ID,
            COL_PACK_NAME,
            COL_PUBLISHER,
            COL_ICON,
            COL_EMAIL,
            COL_WEBSITE,
            COL_PRIVACY,
            COL_LICENSE,
            COL_VERSION,
            COL_ANDROID_LINK,
            COL_IOS_LINK,
            COL_ANIMATED,
            COL_AVOID_CACHE,
    };
    private static final String[] STICKER_COLUMNS = {
            COL_STICKER_FILE,
            COL_STICKER_EMOJI,
            COL_STICKER_A11Y,
            COL_STICKER_SOUND,
    };
    private static final String PLAY_STORE_LINK =
            "https://play.google.com/store/apps/details?id=" + StickerContract.PACKAGE_TIKTOK;

    @Override
    public boolean onCreate() {
        return true;
    }

    private void verifyCaller() {
        int uid = Binder.getCallingUid();
        if (uid == Process.myUid()) {
            throw new SecurityException("Caller is not WhatsApp");
        }
        Context context = getContext();
        if (context == null) throw new SecurityException("No provider context");
        PackageManager pm = context.getPackageManager();
        String[] packages = null;
        try {
            packages = pm.getPackagesForUid(uid);
        } catch (Throwable ignored) {
            // Treated as unauthorized below.
            throw new SecurityException("Caller is not WhatsApp");
        }
        if (packages == null || packages.length == 0) {
            throw new SecurityException("Caller is not WhatsApp");
        }
        for (String packageName : packages) {
            if (!StickerContract.PACKAGE_WHATSAPP.equals(packageName)) {
                throw new SecurityException("Caller is not WhatsApp");
            }
        }
        try {
            if (pm.getPackageUid(StickerContract.PACKAGE_WHATSAPP, 0) != uid) {
                throw new SecurityException("Caller is not WhatsApp");
            }
        } catch (PackageManager.NameNotFoundException error) {
            throw new SecurityException("Caller is not WhatsApp");
        }
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        verifyCaller();
        Context context = getContext();
        if (context == null) return emptyMetadataCursor();
        String[] segments = pathSegments(uri);
        if (segments.length == 1 && METADATA.equals(segments[0])) {
            StickerStore.Generation generation = StickerStore.readActiveGeneration(context);
            MatrixCursor cursor = new MatrixCursor(METADATA_COLUMNS);
            if (generation != null) {
                for (StickerStore.Pack pack : generation.packs) addMetadataRow(cursor, pack);
            }
            return cursor;
        }
        if (segments.length == 2 && METADATA.equals(segments[0])) {
            MatrixCursor cursor = new MatrixCursor(METADATA_COLUMNS);
            StickerStore.Pack pack = findPack(context, segments[1]);
            if (pack != null) addMetadataRow(cursor, pack);
            return cursor;
        }
        if (segments.length == 2 && STICKERS.equals(segments[0])) {
            MatrixCursor cursor = new MatrixCursor(STICKER_COLUMNS);
            StickerStore.Pack pack = findPack(context, segments[1]);
            if (pack != null) {
                for (StickerStore.StickerRow row : pack.stickers) {
                    String emoji = row.emoji == null || row.emoji.isEmpty()
                            ? StickerContract.DEFAULT_EMOJI : row.emoji;
                    String accessibility = row.accessibility == null ? "" : row.accessibility;
                    if (accessibility.length() > 250) accessibility = accessibility.substring(0, 250);
                    cursor.addRow(new Object[]{row.fileName, emoji, accessibility, null});
                }
            }
            return cursor;
        }
        return emptyMetadataCursor();
    }

    private static String[] pathSegments(Uri uri) {
        if (uri == null) return new String[0];
        java.util.List<String> list = uri.getPathSegments();
        if (list == null) return new String[0];
        return list.toArray(new String[0]);
    }

    private static MatrixCursor emptyMetadataCursor() {
        return new MatrixCursor(METADATA_COLUMNS);
    }

    private static void addMetadataRow(MatrixCursor cursor, StickerStore.Pack pack) {
        MatrixCursor.RowBuilder row = cursor.newRow();
        row.add(pack.id);
        row.add(pack.name);
        row.add(StickerContract.PUBLISHER);
        row.add(pack.trayFile);
        row.add("");
        row.add("");
        row.add("");
        row.add("");
        row.add(pack.version);
        row.add(PLAY_STORE_LINK);
        row.add("");
        row.add(pack.animated ? 1 : 0);
        row.add(0);
    }

    private static StickerStore.Generation active(Context context) {
        return StickerStore.readActiveGeneration(context);
    }

    private static StickerStore.Pack findPack(Context context, String id) {
        if (id == null || id.isEmpty()) return null;
        StickerStore.Generation generation = active(context);
        if (generation == null) return null;
        for (StickerStore.Pack pack : generation.packs) {
            if (id.equals(pack.id)) return pack;
        }
        return null;
    }

    private static File resolveAsset(Context context, Uri uri) {
        if (context == null || uri == null) return null;
        String[] segments = pathSegments(uri);
        if (segments.length != 3 || !STICKERS_ASSET.equals(segments[0])) return null;
        String packId = segments[1];
        String fileName = segments[2];
        if (packId == null || packId.isEmpty() || !StickerStore.isSafeFileName(fileName)) return null;
        StickerStore.Generation generation = active(context);
        if (generation == null) return null;
        StickerStore.Pack pack = null;
        for (StickerStore.Pack candidate : generation.packs) {
            if (candidate.id.equals(packId)) {
                pack = candidate;
                break;
            }
        }
        if (pack == null) return null;
        boolean allowed = fileName.equals(pack.trayFile);
        if (!allowed) {
            for (StickerStore.StickerRow row : pack.stickers) {
                if (row.fileName.equals(fileName)) {
                    allowed = true;
                    break;
                }
            }
        }
        if (!allowed) return null;
        try {
            File base = generation.directory.getCanonicalFile();
            File file = new File(base, fileName).getCanonicalFile();
            String prefix = base.getPath() + File.separator;
            if (!file.getPath().startsWith(prefix)) return null;
            if (!file.isFile()) return null;
            return file;
        } catch (Throwable error) {
            return null;
        }
    }

    @Override
    public AssetFileDescriptor openAssetFile(Uri uri, String mode) {
        verifyCaller();
        if (!"r".equals(mode)) return null;
        File file = resolveAsset(getContext(), uri);
        if (file == null) return null;
        try {
            ParcelFileDescriptor pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            return new AssetFileDescriptor(pfd, 0, AssetFileDescriptor.UNKNOWN_LENGTH);
        } catch (Throwable error) {
            Log.w(TAG, "Unable to open sticker asset: " + error.getClass().getSimpleName());
            return null;
        }
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) {
        verifyCaller();
        if (!"r".equals(mode)) return null;
        File file = resolveAsset(getContext(), uri);
        if (file == null) return null;
        try {
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
        } catch (Throwable error) {
            Log.w(TAG, "Unable to open sticker asset: " + error.getClass().getSimpleName());
            return null;
        }
    }

    @Override
    public String getType(Uri uri) {
        verifyCaller();
        Context context = getContext();
        String authority = context == null
                ? StickerContract.FALLBACK_AUTHORITY : StickerContract.authority(context);
        String[] segments = pathSegments(uri);
        if (segments.length == 1 && METADATA.equals(segments[0])) {
            return "vnd.android.cursor.dir/vnd." + authority + "." + METADATA;
        }
        if (segments.length == 2 && METADATA.equals(segments[0])) {
            return "vnd.android.cursor.item/vnd." + authority + "." + METADATA;
        }
        if (segments.length == 2 && STICKERS.equals(segments[0])) {
            return "vnd.android.cursor.dir/vnd." + authority + "." + STICKERS;
        }
        if (segments.length == 3 && STICKERS_ASSET.equals(segments[0])) {
            if (resolveAsset(context, uri) == null) return null;
            String name = segments[2];
            if (name.endsWith(".png")) return "image/png";
            if (name.endsWith(".webp")) return "image/webp";
        }
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Stickers are read-only");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Stickers are read-only");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Stickers are read-only");
    }
}
