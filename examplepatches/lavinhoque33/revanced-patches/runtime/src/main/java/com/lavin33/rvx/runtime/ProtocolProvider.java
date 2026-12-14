/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** Only this one row is shared. No app data or commands are exposed through the provider. */
public final class ProtocolProvider extends ContentProvider {
    static final Uri VERSION_URI = Uri.parse("content://" + RuntimeProtocol.PACKAGE + ".protocol/version");

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public String getType(Uri uri) {
        return VERSION_URI.equals(uri) ? "vnd.android.cursor.item/vnd.lavin33.rvx.version" : null;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) {
        if (!VERSION_URI.equals(uri)) throw new IllegalArgumentException("Unknown protocol URI");
        // Keep the v1 version column first for existing consumers of the visibility grant.
        MatrixCursor result = new MatrixCursor(new String[]{"version", "capabilities"}, 1);
        result.addRow(new Object[]{RuntimeProtocol.VERSION, RuntimeService.CAPABILITIES});
        return result;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read only");
    }

    @Override
    public int delete(Uri uri, String where, String[] args) {
        throw new UnsupportedOperationException("Read only");
    }

    @Override
    public int update(Uri uri, ContentValues values, String where, String[] args) {
        throw new UnsupportedOperationException("Read only");
    }
}
