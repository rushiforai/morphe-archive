package app.detox.extension;

/**
 * Compile-time / patch-time configuration for {@link LaunchDelay}.
 * Method bodies are replaced by LaunchDelayPatch according to user-selected patch options.
 */
@SuppressWarnings("unused")
public final class LaunchDelayConfig {

    private LaunchDelayConfig() {
    }

    public static int getDelaySeconds() {
        return 5;
    }

    public static int getCooldownSeconds() {
        return 60;
    }

    public static String getPromptText() {
        return "Take a breath before scrolling";
    }

    public static boolean getShowOpenCount() {
        return true;
    }

    public static boolean getSilenceAudio() {
        return true;
    }

    public static boolean getBlockNetwork() {
        return true;
    }
}
