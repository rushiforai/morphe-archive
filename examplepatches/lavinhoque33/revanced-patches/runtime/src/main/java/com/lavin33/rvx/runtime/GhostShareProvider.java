/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.util.UUID;

import app.morphe.extension.shared.runtime.GhostProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** A new share supersedes any earlier pending share. Nothing survives process death or goes to disk. */
public final class GhostShareProvider extends ContentProvider {
    private static final long TTL_MS = 30_000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable EXPIRE = GhostShareProvider::clear;
    private static String id;
    private static Bundle pending;
    private static long deadline;

    static synchronized String offer(String link, boolean self) {
        clear();
        id = UUID.randomUUID().toString();
        pending = new Bundle(2);
        pending.putString(GhostProtocol.EXTRA_LINK, link);
        pending.putBoolean(GhostProtocol.EXTRA_SELF_SHARE, self);
        deadline = SystemClock.elapsedRealtime() + TTL_MS;
        MAIN.postDelayed(EXPIRE, TTL_MS);
        return id;
    }

    private static synchronized void clear() {
        MAIN.removeCallbacks(EXPIRE);
        pending = null;
        id = null;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (!GhostProtocol.TAKE.equals(method) || arg == null || arg.length() != 36
                || !RuntimeProtocol.caller(getContext(), RuntimeProtocol.YOUTUBE)) return null;
        synchronized (GhostShareProvider.class) {
            if (!arg.equals(id)) return null;
            Bundle share = SystemClock.elapsedRealtime() < deadline ? pending : null;
            clear();
            return share;
        }
    }

    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Cursor query(Uri uri, String[] fields, String filter, String[] args, String sort) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String filter, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String filter, String[] args) {
        throw new UnsupportedOperationException();
    }
}
