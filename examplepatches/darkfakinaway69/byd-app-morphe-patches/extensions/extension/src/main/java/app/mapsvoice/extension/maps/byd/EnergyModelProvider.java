package app.mapsvoice.extension.maps.byd;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

/**
 * Owner of the authority Maps' energy-model listener is given (Maps' package + {@link EnergyFeed#AUTHORITY_SUFFIX}). Watching or notifying an
 * authority no installed provider serves throws on Android 8+, and Maps watches it at start; so this exists only for the
 * authority to resolve. It serves nothing: Maps reads the model through {@link EnergyFeed#openEnergyModel}.
 */
public final class EnergyModelProvider extends ContentProvider {
    @Override
    public boolean onCreate() {
        try {
            ArrivalRows.start(getContext());   // before Maps' first screen
        } catch (Throwable ignored) {
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
