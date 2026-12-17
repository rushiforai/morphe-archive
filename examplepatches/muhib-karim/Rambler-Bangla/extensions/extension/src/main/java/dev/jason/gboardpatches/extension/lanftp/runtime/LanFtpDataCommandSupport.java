package dev.jason.gboardpatches.extension.lanftp.runtime;

/** Shared passive data-command setup, replies, error text, and fail-closed cleanup. */
final class LanFtpDataCommandSupport {
    private LanFtpDataCommandSupport() {
    }

    static boolean hasPassiveEndpoint(LanFtpSession session) {
        return session.hasPassiveEndpoint();
    }

    static LanFtpDataConnection openPassiveConnection(LanFtpSession session, String command) {
        session.writeReply(150, "Opening passive data connection for " + command + ".");
        try {
            return session.openDataConnection();
        } catch (Exception exception) {
            reply(session, 425, "Could not open the passive data connection.");
            return null;
        }
    }

    static void reply(LanFtpSession session, int code, String message) {
        session.writeReply(code, message);
    }

    static String safeReason(Throwable throwable) {
        String message = throwable.getMessage();
        return message == null || message.isBlank()
                ? throwable.getClass().getSimpleName()
                : message.replace('\r', ' ').replace('\n', ' ');
    }

    static void finish(LanFtpSession session) {
        try {
            session.resetState();
        } catch (Throwable ignored) {
            // A broken session state must not skip authoritative data-socket cleanup.
        } finally {
            try {
                session.closeDataConnection();
            } catch (Throwable ignored) {
                // Command completion remains fail-closed.
            }
        }
    }
}
