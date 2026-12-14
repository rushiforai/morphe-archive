/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** Resolve only the existing app-local provider contract. No arbitrary service lookup or data access. */
public final class LocalProvider extends ContentProvider {
    @Override public boolean onCreate() { return true; }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        Context context = getContext();
        if (context == null || !"serviceIntentCall".equals(method) || extras == null) return null;
        if (!RuntimeProtocol.caller(context, RuntimeProtocol.YOUTUBE)
                && !RuntimeProtocol.caller(context, RuntimeProtocol.MUSIC)) return null;
        if (!RuntimeProtocol.PROVIDER_ACTION.equals(extras.getString("serviceActionBundleKey"))) return null;

        Bundle result = new Bundle(1);
        result.putParcelable("serviceResponseIntentKey",
                new Intent(context, LocalBrokerService.class).setAction(RuntimeProtocol.PROVIDER_ACTION));
        return result;
    }

    @Override public String getType(Uri uri) { return null; }
    @Override public Cursor query(Uri uri, String[] fields, String filter, String[] args, String sort) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String filter, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String filter, String[] args) {
        throw new UnsupportedOperationException();
    }
}
