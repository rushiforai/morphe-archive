package app.hagiahaya.extension.shared;

import android.util.Log;

import androidx.annotation.Nullable;

/**
 * Logs of the patches, under the tag {@link #TAG} and the name of the class that logs.
 * <p>
 * Debug messages are only logged when debug logging is turned on for the tag, with
 * {@code adb shell setprop log.tag.HagiaHaya DEBUG}, so they cost nothing otherwise.
 * <p>
 * All methods are thread safe and can be called before the app has a context.
 */
@SuppressWarnings("unused")
public final class Logger {

    /**
     * Tag of all logs of the patches.
     */
    public static final String TAG = "HagiaHaya";

    /**
     * Builds the message only when it is logged, so a message that is not logged costs nothing.
     */
    @FunctionalInterface
    public interface LogMessage {
        String buildMessageString();
    }

    private Logger() {
    }

    /**
     * @return Whether debug messages are logged.
     */
    public static boolean isDebugEnabled() {
        return Log.isLoggable(TAG, Log.DEBUG);
    }

    public static void printDebug(LogMessage message) {
        printDebug(message, null);
    }

    public static void printDebug(LogMessage message, @Nullable Throwable ex) {
        if (isDebugEnabled()) {
            Log.d(TAG, format(message), ex);
        }
    }

    public static void printInfo(LogMessage message) {
        printInfo(message, null);
    }

    public static void printInfo(LogMessage message, @Nullable Throwable ex) {
        Log.i(TAG, format(message), ex);
    }

    /**
     * Logs a problem that does not stop the patch from working, such as a failed network request.
     */
    public static void printWarning(LogMessage message) {
        printWarning(message, null);
    }

    public static void printWarning(LogMessage message, @Nullable Throwable ex) {
        Log.w(TAG, format(message), ex);
    }

    public static void printException(LogMessage message) {
        printException(message, null);
    }

    /**
     * Logs an exception that stopped a patch from working. Injection points, the methods that patch
     * code calls, catch their exceptions and log them with this method, so the app keeps running.
     */
    public static void printException(LogMessage message, @Nullable Throwable ex) {
        Log.e(TAG, format(message), ex);
    }

    private static String format(LogMessage message) {
        String messageString;
        try {
            messageString = message.buildMessageString();
        } catch (Exception ex) {
            messageString = "Could not build the log message: " + ex;
        }
        return outerClassSimpleName(message.getClass()) + ": " + messageString;
    }

    /**
     * @return The simple name of the class that declares the message lambda, without the names
     * the compiler gives lambdas and inner classes, such as "Settings" for "Settings$$Lambda0".
     */
    private static String outerClassSimpleName(Class<?> logClass) {
        String fullClassName = logClass.getName();
        final int dollarSignIndex = fullClassName.indexOf('$');
        final int simpleClassNameStartIndex = fullClassName.lastIndexOf('.', dollarSignIndex < 0
                ? fullClassName.length() : dollarSignIndex) + 1;
        return dollarSignIndex < 0
                ? fullClassName.substring(simpleClassNameStartIndex)
                : fullClassName.substring(simpleClassNameStartIndex, dollarSignIndex);
    }
}
