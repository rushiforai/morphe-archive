package com.xiaomi.micloudsdk.sync.utils;

import android.content.Context;

/** Sync bookkeeping that lives in the MIUI micloud-sdk library. Here: no pause, no stored results. */
public final class SyncContentUtils {
    private SyncContentUtils() {}

    public static void recordSyncResult(Context context, String authority, int result) {}

    /** 0 = no pause window active. */
    public static long loadResumeTime(Context context, String authority) {
        return 0L;
    }

    public static boolean isPauseExceptAuthority(Context context, String authority) {
        return false;
    }
}
