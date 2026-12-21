package oto.artwork;

import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.ClipDescription;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ProviderInfo;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.UUID;

public final class SessionArtworkProvider extends ContentProvider {
    private static final String MIME = "image/png";
    private static final int READ = Intent.FLAG_GRANT_READ_URI_PERMISSION;
    private static final String[] CLIENTS = {
            "com.microsoft.appmanager", "com.samsung.android.mdx", "com.android.systemui"
    };
    private static volatile SessionArtworkProvider instance;
    private String authority;

    @Override public void attachInfo(Context context, ProviderInfo info) {
        authority = info.authority;
        super.attachInfo(context, info);
    }

    @Override public boolean onCreate() {
        instance = this;
        return true;
    }

    static Uri newCoverUri() {
        SessionArtworkProvider provider = instance;
        if (provider == null) return null;
        return new Uri.Builder().scheme(ContentResolver.SCHEME_CONTENT).authority(provider.authority)
                .appendPath(UUID.randomUUID() + ".png").build();
    }

    static void updateGrants(Uri previous, Uri next) {
        SessionArtworkProvider provider = instance;
        if (provider == null) return;
        Context context = provider.getContext();
        if (previous != null) context.revokeUriPermission(previous, READ);
        if (next == null) return;
        for (String packageName : CLIENTS) {
            try {
                context.grantUriPermission(packageName, next, READ);
            } catch (IllegalArgumentException | SecurityException unavailable) {
                // The client is optional and receives the bitmap metadata where supported.
            }
        }
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) throw new FileNotFoundException("Copertina in sola lettura");
        return openCover(uri, null);
    }

    @Override public AssetFileDescriptor openTypedAssetFile(Uri uri, String mime, Bundle options)
            throws FileNotFoundException {
        if (!ClipDescription.compareMimeTypes(MIME, mime)) {
            throw new FileNotFoundException("Formato copertina non disponibile");
        }
        Point size = options == null ? null : options.getParcelable(ContentResolver.EXTRA_SIZE);
        return new AssetFileDescriptor(openCover(uri, size), 0, AssetFileDescriptor.UNKNOWN_LENGTH);
    }

    private ParcelFileDescriptor openCover(Uri uri, Point size) throws FileNotFoundException {
        Bitmap bitmap = SessionArtwork.forUri(uri);
        if (bitmap == null) throw new FileNotFoundException("Copertina non disponibile");
        return openPipeHelper(uri, MIME, null, bitmap, (output, ignoredUri, mime, options, original) -> {
            try (ParcelFileDescriptor.AutoCloseOutputStream stream =
                         new ParcelFileDescriptor.AutoCloseOutputStream(output)) {
                Bitmap image = original;
                if (size != null && size.x > 0 && size.y > 0) {
                    float scale = Math.min((float) size.x / original.getWidth(), (float) size.y / original.getHeight());
                    if (scale < 1f) image = Bitmap.createScaledBitmap(original,
                            Math.max(1, Math.round(original.getWidth() * scale)),
                            Math.max(1, Math.round(original.getHeight() * scale)), true);
                }
                image.compress(Bitmap.CompressFormat.PNG, 100, stream);
            } catch (IOException ignored) {
                // The reader can close the pipe when the track changes.
            }
        });
    }

    @Override public String getType(Uri uri) { return MIME; }
    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        return null;
    }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) {
        throw new UnsupportedOperationException();
    }
}
