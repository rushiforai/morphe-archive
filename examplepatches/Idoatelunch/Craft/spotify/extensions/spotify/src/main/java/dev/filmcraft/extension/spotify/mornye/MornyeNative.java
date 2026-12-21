package dev.filmcraft.extension.spotify.mornye;

import android.util.Log;
import org.json.JSONObject;

/**
 * Thin JNI facade over libfilmcraft_mornye.so, which links Mornye's Rust crates
 * (mornye-core, mornye-network, mornye-providers, mornye-extensions).
 */
public final class MornyeNative {
    private static final String TAG = "FilmCraftMornye";
    private static final String LIB_NAME = "filmcraft_mornye";

    private static volatile boolean loadAttempted;
    private static volatile boolean loaded;
    private static volatile String loadError;

    private MornyeNative() {}

    public static synchronized boolean ensureLoaded() {
        if (loadAttempted) return loaded;
        loadAttempted = true;
        try {
            System.loadLibrary(LIB_NAME);
            loaded = true;
            loadError = null;
        } catch (Throwable t) {
            loaded = false;
            loadError = t.getClass().getSimpleName() + ": " + t.getMessage();
            Log.e(TAG, "Failed to load native library lib" + LIB_NAME + ".so", t);
        }
        return loaded;
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static String getLoadError() {
        return loadError;
    }

    private static String notLoadedJson() {
        try {
            return new JSONObject()
                    .put("ok", false)
                    .put("error", "Native engine unavailable: " + (loadError != null ? loadError : "not loaded"))
                    .toString();
        } catch (Exception e) {
            return "{\"ok\":false,\"error\":\"Native engine unavailable\"}";
        }
    }

    public static String init(
            String sourcesDir,
            String dataDir,
            String cacheDir,
            String masterKey,
            String appVersion,
            String allowedDirsJson,
            boolean allowPrivateNetwork,
            boolean allowHttpFallback
    ) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeInit(sourcesDir, dataDir, cacheDir, masterKey, appVersion,
                allowedDirsJson, allowPrivateNetwork, allowHttpFallback);
    }

    public static String setAllowedDirectories(String allowedDirsJson) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeSetAllowedDirectories(allowedDirsJson);
    }

    public static String setNetworkOptions(boolean allowPrivateNetwork, boolean allowHttpFallback) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeSetNetworkOptions(allowPrivateNetwork, allowHttpFallback);
    }

    public static String setRegistryUrls(String urlsJson) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeSetRegistryUrls(urlsJson);
    }

    public static String fetchCatalog(boolean forceRefresh) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeFetchCatalog(forceRefresh);
    }

    public static String downloadExtension(String extensionId, String destDir, String registryUrl) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeDownloadExtension(extensionId, destDir, registryUrl);
    }

    public static String installExtension(String packagePath) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeInstallExtension(packagePath);
    }

    public static String upgradeExtension(String packagePath) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeUpgradeExtension(packagePath);
    }

    public static String removeExtension(String extensionId) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeRemoveExtension(extensionId);
    }

    public static String listInstalled() {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeListInstalled();
    }

    public static String setExtensionEnabled(String extensionId, boolean enabled) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeSetExtensionEnabled(extensionId, enabled);
    }

    public static String updateExtensionSettings(String extensionId, String settingsJson) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeUpdateExtensionSettings(extensionId, settingsJson);
    }

    public static String getExtensionDetails(String extensionId) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeGetExtensionDetails(extensionId);
    }

    public static String checkExtensionHealth(String extensionId) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeCheckExtensionHealth(extensionId);
    }

    public static String setProviderPriority(String kind, String idsJson) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeSetProviderPriority(kind, idsJson);
    }

    public static String downloadByStrategy(String requestJson) {
        if (!ensureLoaded()) {
            try {
                return new JSONObject()
                        .put("success", false)
                        .put("error", "Native engine unavailable: " + (loadError != null ? loadError : "not loaded"))
                        .toString();
            } catch (Exception e) {
                return "{\"success\":false,\"error\":\"Native engine unavailable\"}";
            }
        }
        return nativeDownloadByStrategy(requestJson);
    }

    public static String cancelDownload(String itemId) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeCancelDownload(itemId);
    }

    public static String resetDownloadCancel(String itemId) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeResetDownloadCancel(itemId);
    }

    public static String allProgress() {
        if (!ensureLoaded()) return "{\"items\":{}}";
        return nativeAllProgress();
    }

    public static String editFileMetadata(String filePath, String metadataJson) {
        if (!ensureLoaded()) return "{\"success\":false,\"error\":\"Native engine unavailable\"}";
        return nativeEditFileMetadata(filePath, metadataJson);
    }

    public static String buildFilename(String template, String metadataJson) {
        if (!ensureLoaded()) return "";
        return nativeBuildFilename(template, metadataJson);
    }

    public static String sanitizeFilename(String filename) {
        if (!ensureLoaded()) return filename;
        return nativeSanitizeFilename(filename);
    }

    public static String releaseMemory(boolean underPressure) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeReleaseMemory(underPressure);
    }

    public static String exchangeOAuthToken(String accessToken, String deviceId, String endpointsJson) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeExchangeOAuthToken(accessToken, deviceId, endpointsJson);
    }

    public static String resolveRegistryUrl(String url) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeResolveRegistryUrl(url);
    }

    public static String getExtensionPendingAuth(String extensionId) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeGetExtensionPendingAuth(extensionId);
    }

    public static String completeAuthCallback(
            String expectedExtensionId,
            String state,
            String codeOrGrant,
            boolean isSessionGrant
    ) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeCompleteAuthCallback(expectedExtensionId, state, codeOrGrant, isSessionGrant);
    }

    public static String finalizeMedia(String inputPath, String outputDir, String decryptionKey) {
        if (!ensureLoaded()) return notLoadedJson();
        return nativeFinalizeMedia(inputPath, outputDir, decryptionKey != null ? decryptionKey : "");
    }

    public static void shutdown() {
        if (loaded) {
            nativeShutdown();
        }
    }

    private static native String nativeInit(
            String sourcesDir,
            String dataDir,
            String cacheDir,
            String masterKey,
            String appVersion,
            String allowedDirsJson,
            boolean allowPrivateNetwork,
            boolean allowHttpFallback
    );

    private static native String nativeSetAllowedDirectories(String allowedDirsJson);
    private static native String nativeSetNetworkOptions(boolean allowPrivateNetwork, boolean allowHttpFallback);
    private static native String nativeSetRegistryUrls(String urlsJson);
    private static native String nativeFetchCatalog(boolean forceRefresh);
    private static native String nativeDownloadExtension(String extensionId, String destDir, String registryUrl);
    private static native String nativeInstallExtension(String packagePath);
    private static native String nativeUpgradeExtension(String packagePath);
    private static native String nativeRemoveExtension(String extensionId);
    private static native String nativeListInstalled();
    private static native String nativeSetExtensionEnabled(String extensionId, boolean enabled);
    private static native String nativeUpdateExtensionSettings(String extensionId, String settingsJson);
    private static native String nativeGetExtensionDetails(String extensionId);
    private static native String nativeCheckExtensionHealth(String extensionId);
    private static native String nativeSetProviderPriority(String kind, String idsJson);
    private static native String nativeDownloadByStrategy(String requestJson);
    private static native String nativeCancelDownload(String itemId);
    private static native String nativeResetDownloadCancel(String itemId);
    private static native String nativeAllProgress();
    private static native String nativeEditFileMetadata(String filePath, String metadataJson);
    private static native String nativeBuildFilename(String template, String metadataJson);
    private static native String nativeSanitizeFilename(String filename);
    private static native String nativeReleaseMemory(boolean underPressure);
    private static native String nativeExchangeOAuthToken(String accessToken, String deviceId, String endpointsJson);
    private static native String nativeResolveRegistryUrl(String url);
    private static native String nativeGetExtensionPendingAuth(String extensionId);
    private static native String nativeCompleteAuthCallback(
            String expectedExtensionId,
            String state,
            String codeOrGrant,
            boolean isSessionGrant
    );
    private static native String nativeFinalizeMedia(String inputPath, String outputDir, String decryptionKey);
    private static native void nativeShutdown();
}
