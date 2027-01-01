/*
 * [INPUT]: Android Log
 * [OUTPUT]: 雙字幕警告與例外訊息
 * [POS]: 橋接層與下載器的日誌入口
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.util.Log;

/**
 * Safe logging wrapper that tolerates JVM unit test environments where android.util.Log may be stubbed.
 */
final class DualSubsLog {
    static final String TAG = "NetflixDualSubs";

    private DualSubsLog() {}

    static void w(String message) {
        try {
            Log.w(TAG, message);
        } catch (Throwable ignored) {
        }
    }

    static void w(String message, Throwable error) {
        try {
            Log.w(TAG, message + (error != null && error.getMessage() != null ? ": " + error.getMessage() : ""));
        } catch (Throwable ignored) {
        }
    }
}
