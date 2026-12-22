package com.nth.patches.extension.pairip

import android.content.Context
import android.util.Log

/**
 * Extension helper for redirecting PairIP VM file operations from the patched APK to the original APK.
 */
@Suppress("unused")
object PairipApkRedirector {
    private const val TAG = "PairipApkRedirector"

    @Volatile
    private var originalApkPath: String? = null

    /**
     * Sets the path to the clean/original APK file stored on the device.
     */
    @JvmStatic
    fun setOriginalApkPath(path: String) {
        originalApkPath = path
        Log.i(TAG, "Original APK path set to: $path")
    }

    /**
     * Gets the current original APK path.
     */
    @JvmStatic
    fun getOriginalApkPath(): String? {
        return originalApkPath
    }

    /**
     * Redirects a given file path to the original APK path if PairIP attempts to open or verify the APK file.
     *
     * @param requestedPath The file path requested by PairIP VM or application integrity check.
     * @return The original APK path if redirection applies; otherwise, the original requestedPath.
     */
    @JvmStatic
    fun redirectApkPath(requestedPath: String?): String? {
        if (requestedPath == null) return null
        val orig = originalApkPath ?: return requestedPath

        // If PairIP VM or integrity check attempts to open an APK file path
        if (requestedPath.endsWith(".apk", ignoreCase = true) || requestedPath.contains("/base.apk")) {
            Log.d(TAG, "Redirecting APK path: '$requestedPath' -> '$orig'")
            return orig
        }

        return requestedPath
    }

    /**
     * Helper to initialize context and automatically locate original APK if stored in custom path.
     */
    @JvmStatic
    fun init(context: Context) {
        Log.i(TAG, "PairipApkRedirector initialized for package: ${context.packageName}")
    }
}
