package android.content;

import android.content.res.AssetFileDescriptor;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

public abstract class ContentResolver {
    public ContentResolver(Context context) {
    }

    public abstract Cursor query(
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder
    );

    public Cursor query(
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder,
            CancellationSignal cancellationSignal
    ) {
        return query(uri, projection, selection, selectionArgs, sortOrder);
    }

    public Cursor query(
            Uri uri,
            String[] projection,
            Bundle queryArgs,
            CancellationSignal cancellationSignal
    ) {
        String sel = queryArgs != null ? queryArgs.getString("android:query-arg-sql-selection") : null;
        String[] selArgs = queryArgs != null ? queryArgs.getStringArray("android:query-arg-sql-selection-args") : null;
        String sort = queryArgs != null ? queryArgs.getString("android:query-arg-sql-sort-order") : null;
        return query(uri, projection, sel, selArgs, sort);
    }

    public abstract InputStream openInputStream(Uri uri) throws FileNotFoundException;

    public abstract ParcelFileDescriptor openFileDescriptor(Uri uri, String mode) throws FileNotFoundException;

    public ParcelFileDescriptor openFileDescriptor(
            Uri uri,
            String mode,
            CancellationSignal cancellationSignal
    ) throws FileNotFoundException {
        return openFileDescriptor(uri, mode);
    }

    public AssetFileDescriptor openAssetFileDescriptor(Uri uri, String mode) throws FileNotFoundException {
        ParcelFileDescriptor pfd = openFileDescriptor(uri, mode);
        return pfd != null ? new AssetFileDescriptor(pfd, 0, AssetFileDescriptor.UNKNOWN_LENGTH) : null;
    }

    public AssetFileDescriptor openAssetFileDescriptor(
            Uri uri,
            String mode,
            CancellationSignal cancellationSignal
    ) throws FileNotFoundException {
        return openAssetFileDescriptor(uri, mode);
    }

    public abstract String getType(Uri uri);

    public List<UriPermission> getPersistedUriPermissions() {
        return Collections.emptyList();
    }

    public void notifyChange(Uri uri, ContentObserver observer) {
    }
}
