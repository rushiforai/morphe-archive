package app.lowmist.extension.telegramx.messages;

import java.util.concurrent.TimeUnit;

import app.lowmist.extension.telegramx.settings.Settings;
import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class MessageSecondsPatch {

    private MessageSecondsPatch() {
    }

    /**
     * Injection point. Called instead of the method of the app that formats the time of a message.
     *
     * @param time Since 1970.
     */
    public static String formatTime(long time, TimeUnit unit) {
        String formatted = formatOriginalTime(time, unit);
        if (!Settings.MESSAGE_SECONDS.get()) return formatted;
        try {
            return addSeconds(formatted, (int) (unit.toSeconds(time) % 60));
        } catch (Exception ex) {
            Logger.printException(() -> "formatTime failure", ex);
            return formatted;
        }
    }

    /**
     * The method of the app. It knows the language, and if the device uses 12 or 24 hours.
     */
    private static String formatOriginalTime(long time, TimeUnit unit) {
        throw new UnsupportedOperationException("Modified during patching");
    }

    /**
     * Adds the seconds after the minutes, which are the last number in every language. The text can end with "PM".
     */
    static String addSeconds(String time, int seconds) {
        int end = time.length();
        while (end > 0 && !Character.isDigit(time.charAt(end - 1))) end--;
        if (end == 0) return time;

        // Some languages have their own digits.
        char lastDigit = time.charAt(end - 1);
        char zero = (char) (lastDigit - Character.digit(lastDigit, 10));
        return time.substring(0, end)
                + ':' + (char) (zero + seconds / 10) + (char) (zero + seconds % 10)
                + time.substring(end);
    }
}
