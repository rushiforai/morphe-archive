package app.laftel.extension.codepush;

import app.laftel.extension.shared.Utils;

/**
 * Keeps the app on the embedded (patched) JS bundle instead of a CodePush OTA bundle.
 */
@SuppressWarnings("unused")
public final class CodePushPin {

    private CodePushPin() {
    }

    /**
     * Injection point: start of {@code ExpoReactHostFactory.getDefaultReactHost(...)}.
     *
     * @param bundleFilePath OTA bundle file path chosen by the app, or null.
     * @return always null, so the embedded asset bundle is loaded.
     */
    public static String overrideBundleFilePath(String bundleFilePath) {
        try {
            if (bundleFilePath != null) {
                Utils.logInfo("Ignoring OTA bundle, loading the embedded bundle instead: " + bundleFilePath);
            }
        } catch (Throwable ex) {
            Utils.logException("overrideBundleFilePath failure", ex);
        }
        return null;
    }
}
