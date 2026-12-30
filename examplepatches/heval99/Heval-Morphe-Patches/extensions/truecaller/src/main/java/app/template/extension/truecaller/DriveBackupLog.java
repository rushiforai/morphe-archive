package app.template.extension.truecaller;

import android.util.Log;

import java.security.cert.CertPath;
import java.security.cert.CertPathValidatorException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;

/**
 * Writes a failed Google Drive backup to logcat for a bug report (#268). Truecaller shows every such failure as
 * "check your internet connection". The Drive client puts the request address in its messages, and the address
 * of an upload works without signing in, so addresses, mail addresses and long ids are left out.
 * A refused secure connection also names the certificates it got, which tells whose they are: Google's or a filter's.
 */
@SuppressWarnings("unused")
public final class DriveBackupLog {
    static final String TAG = "Morphe-DriveBackup";
    private static final int MAX_CAUSES = 5, MAX_FRAMES = 12, MAX_MESSAGE = 600, MAX_CERTIFICATES = 5;

    private DriveBackupLog() {
    }

    /** Patched into the start of the code that turns a Drive error into a message. Never throws. */
    public static void failed(Throwable error) {
        try {
            Log.w(TAG, describe(error));
        } catch (Throwable ignored) {
            // Only a log line.
        }
    }

    static String describe(Throwable error) {
        StringBuilder text = new StringBuilder();
        Throwable current = error;
        for (int depth = 0; current != null && depth < MAX_CAUSES; depth++) {
            if (depth > 0) text.append("\nCaused by: ");
            text.append(current.getClass().getName());
            String message = current.getMessage();
            if (message != null) text.append(": ").append(redact(message));
            if (current instanceof CertPathValidatorException) {
                text.append(certificates(((CertPathValidatorException) current).getCertPath()));
            }
            StackTraceElement[] frames = current.getStackTrace();
            for (int i = 0; i < frames.length && i < MAX_FRAMES; i++) text.append("\n    at ").append(frames[i]);
            Throwable cause = current.getCause();
            current = cause == current ? null : cause;
        }
        return text.toString();
    }

    /** One line per certificate of a refused connection: whose it is and who signed it. */
    static String certificates(CertPath path) {
        StringBuilder text = new StringBuilder();
        if (path == null) return "";
        try {
            int count = 0;
            for (Certificate each : path.getCertificates()) {
                if (!(each instanceof X509Certificate) || count++ == MAX_CERTIFICATES) break;
                X509Certificate certificate = (X509Certificate) each;
                text.append("\n    certificate: ").append(redact(certificate.getSubjectX500Principal().getName()))
                        .append(" / signed by: ").append(redact(certificate.getIssuerX500Principal().getName()));
            }
        } catch (RuntimeException unreadable) {
            text.append("\n    certificate: unreadable"); // The error itself must still reach the log.
        }
        return text.toString();
    }

    /** The message without what only the user should have: addresses keep their host. */
    static String redact(String message) {
        String clean = message.replaceAll("(?i)\\b(https?://[^/\\s?#\"']+)[^\\s\"']*", "$1/...")
                .replaceAll("[\\w.+-]+@[\\w.-]+", "<mail>")
                .replaceAll("[A-Za-z0-9_-]{24,}", "<id>");
        return clean.length() <= MAX_MESSAGE ? clean : clean.substring(0, MAX_MESSAGE) + "...";
    }
}
