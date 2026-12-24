// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.mlkit.messages;

/**
 * What Sync tells the user when Google's ML Kit can't detect a text's language or read text from an image, and when
 * Translate all ends. Sync's language detection and text recognition run in modules that Google Play services
 * supplies, so a phone without working Play services fails both; its translation library is bundled, and downloads
 * each language's model itself. Each message names the cause: Play services' status, then ML Kit's error.
 */
public final class MlKitMessages {
    /** Google Play services' {@code ConnectionResult} codes. */
    public static final int SUCCESS = 0;

    public static final int SERVICE_MISSING = 1;
    public static final int SERVICE_VERSION_UPDATE_REQUIRED = 2;
    public static final int SERVICE_DISABLED = 3;
    public static final int SERVICE_UPDATING = 18;

    /** {@code MlKitException.UNAVAILABLE}: a module is missing or still downloading. */
    public static final int UNAVAILABLE = 14;

    /** The error code of a failure that isn't an {@code MlKitException}. */
    public static final int NOT_ML_KIT = -1;

    /** What ML Kit says when the text recognition module Play services supplies doesn't load. */
    static final String MODULE_NOT_LOADED = "Failed to load deprecated vision dynamite module.";

    private MlKitMessages() {}

    /**
     * Why automatic language detection failed. Sync then offers to choose the language, so the message says only what
     * went wrong.
     */
    public static String languageDetectionFailed(int playServices, int errorCode, String message) {
        String cause = playServices(playServices, "the language can't be detected");
        if (cause != null) return cause;
        if (errorCode == UNAVAILABLE) return waiting(message, "Language detection isn't available yet. Try again later");
        return withMessage("Couldn't detect the language", message);
    }

    /** Why Extract text failed. Sync closes the sheet and shows this. */
    public static String textRecognitionFailed(int playServices, int errorCode, String message) {
        String cause = playServices(playServices, "text can't be extracted");
        if (cause != null) return cause;
        if (MODULE_NOT_LOADED.equals(message)) return "The text recognition module didn't load. Try again later";
        if (errorCode == UNAVAILABLE) return waiting(message, "Text recognition isn't available yet. Try again later");
        return withMessage("Error extracting text", message);
    }

    /**
     * How Translate all ended, once it has tried every comment and post: Sync's own message when it translated any,
     * else why it translated none.
     */
    public static String translateAllFinished(int translated, int playServices) {
        if (translated > 0) return "Translation complete";
        String cause = playServices(playServices, "the language can't be detected");
        return cause != null ? cause : "No new translations";
    }

    /** What keeps Play services from running ML Kit's modules, or null when it can. */
    static String playServices(int status, String consequence) {
        switch (status) {
            case SUCCESS:
                return null;
            case SERVICE_MISSING:
                return "Google Play services is missing, so " + consequence;
            case SERVICE_VERSION_UPDATE_REQUIRED:
                return "Google Play services needs an update, so " + consequence;
            case SERVICE_DISABLED:
                return "Google Play services is disabled, so " + consequence;
            case SERVICE_UPDATING:
                return "Google Play services is updating, so " + consequence + " yet";
            default:
                // Also what a device without the Play Store reports (SERVICE_INVALID).
                return "Google Play services is unavailable, so " + consequence;
        }
    }

    /** ML Kit's own message while Play services downloads a module, which says to wait; else {@code fallback}. */
    private static String waiting(String message, String fallback) {
        return message != null && message.startsWith("Waiting for ") && message.endsWith(" to be downloaded. Please wait.")
                ? message
                : fallback;
    }

    private static String withMessage(String failure, String message) {
        return message == null || message.trim().isEmpty() ? failure : failure + ": " + message.trim();
    }
}
